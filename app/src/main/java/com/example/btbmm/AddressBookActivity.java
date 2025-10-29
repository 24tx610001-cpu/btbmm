package com.example.btbmm;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log; // Import Log
import android.widget.Button;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser; // Import FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class AddressBookActivity extends AppCompatActivity implements AddressAdapter.AddressInteractionListener {

    private static final String TAG = "AddressBookDebug"; // Tag for logging

    private RecyclerView recyclerView;
    private AddressAdapter adapter;
    private List<Address> addressList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private Button buttonAddAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");
        setContentView(R.layout.activity_address_book);
        Log.d(TAG, "setContentView successful");

        Toolbar toolbar = findViewById(R.id.toolbar_address_book);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        Log.d(TAG, "Toolbar setup complete");

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.recyclerViewAddresses);
        if (recyclerView == null) {
            Log.e(TAG, "RecyclerView is null!");
            Toast.makeText(this, "Lỗi giao diện!", Toast.LENGTH_SHORT).show();
            return;
        }
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        addressList = new ArrayList<>();
        adapter = new AddressAdapter(this, addressList, this);
        recyclerView.setAdapter(adapter);
        Log.d(TAG, "RecyclerView setup complete");

        buttonAddAddress = findViewById(R.id.buttonAddAddress);
        if (buttonAddAddress == null) {
            Log.e(TAG, "Add Address Button is null!");
            Toast.makeText(this, "Lỗi giao diện!", Toast.LENGTH_SHORT).show();
            return;
        }
        buttonAddAddress.setOnClickListener(v -> startActivity(new Intent(this, AddEditAddressActivity.class)));
        Log.d(TAG, "onCreate finished");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called");
        fetchAddresses();
    }

    private void fetchAddresses() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Log.e(TAG, "User is null, cannot fetch addresses.");
            Toast.makeText(this,"Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();
        Log.d(TAG, "Fetching addresses for user: " + userId);

        db.collection("users").document(userId).collection("addresses").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        addressList.clear();
                        Log.d(TAG, "Successfully fetched " + task.getResult().size() + " addresses.");
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Address address = document.toObject(Address.class);
                            address.setAddressId(document.getId());
                            addressList.add(address);
                        }
                        adapter.notifyDataSetChanged();
                        if (addressList.isEmpty()) {
                            Log.d(TAG, "Address list is empty.");
                        }
                    } else {
                        Log.e(TAG, "Error fetching addresses: ", task.getException());
                        Toast.makeText(this, "Lỗi tải địa chỉ.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDeleteClicked(Address address) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;
        String userId = currentUser.getUid();

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa địa chỉ này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    db.collection("users").document(userId).collection("addresses").document(address.getAddressId())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Đã xóa địa chỉ", Toast.LENGTH_SHORT).show();
                                fetchAddresses();
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error deleting address: ", e);
                                Toast.makeText(this, "Lỗi khi xóa địa chỉ.", Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onEditClicked(Address address) {
        Intent intent = new Intent(this, AddEditAddressActivity.class);
        intent.putExtra("EDIT_ADDRESS_ID", address.getAddressId());
        startActivity(intent);
    }
}