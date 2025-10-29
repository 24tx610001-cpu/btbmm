package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Import đúng Toolbar
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddEditAddressActivity extends AppCompatActivity {

    private TextInputEditText editTextName, editTextPhone, editTextAddress;
    private Button buttonSave;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String editingAddressId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_address);

        // --- Thiết lập Toolbar ---
        Toolbar toolbar = findViewById(R.id.toolbar_add_edit_address);
        setSupportActionBar(toolbar); // Giờ sẽ không lỗi nữa
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        // --- Kết thúc thiết lập Toolbar ---

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        editTextName = findViewById(R.id.editTextAddressName);
        editTextPhone = findViewById(R.id.editTextAddressPhone);
        editTextAddress = findViewById(R.id.editTextAddressDetails);
        buttonSave = findViewById(R.id.buttonSaveAddress);

        if (getIntent().hasExtra("EDIT_ADDRESS_ID")) {
            editingAddressId = getIntent().getStringExtra("EDIT_ADDRESS_ID");
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Sửa địa chỉ");
            loadAddressData();
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Thêm địa chỉ mới");
        }

        buttonSave.setOnClickListener(v -> saveAddress());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadAddressData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null || editingAddressId == null) return;
        String userId = currentUser.getUid();

        db.collection("users").document(userId).collection("addresses").document(editingAddressId)
                .get().addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Address address = documentSnapshot.toObject(Address.class);
                        if (address != null) {
                            editTextName.setText(address.getName());
                            editTextPhone.setText(address.getPhone());
                            editTextAddress.setText(address.getAddress());
                        }
                    } else {
                        Toast.makeText(this, "Không tìm thấy địa chỉ.", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải địa chỉ.", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveAddress() {
        String name = editTextName.getText().toString().trim();
        String phone = editTextPhone.getText().toString().trim();
        String address = editTextAddress.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại.", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();

        Map<String, Object> addressData = new HashMap<>();
        addressData.put("name", name);
        addressData.put("phone", phone);
        addressData.put("address", address);

        if (editingAddressId != null) {
            db.collection("users").document(userId).collection("addresses").document(editingAddressId)
                    .set(addressData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Đã cập nhật địa chỉ", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } else {
            db.collection("users").document(userId).collection("addresses")
                    .add(addressData)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Đã lưu địa chỉ", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}