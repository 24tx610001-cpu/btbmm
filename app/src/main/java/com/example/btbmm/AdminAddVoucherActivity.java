package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AdminAddVoucherActivity extends AppCompatActivity {

    private TextInputEditText editTextCode, editTextPercentage, editTextExpiryDate;
    private Button buttonSave;
    private FirebaseFirestore db;
    private Calendar expiryCalendar;
    private String editingVoucherCode = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_voucher);

        // --- SỬA LẠI ID TOOLBAR Ở ĐÂY ---
        Toolbar toolbar = findViewById(R.id.toolbar_add_voucher);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        // --- KẾT THÚC SỬA ---


        db = FirebaseFirestore.getInstance();
        expiryCalendar = Calendar.getInstance();

        editTextCode = findViewById(R.id.editTextVoucherCode);
        editTextPercentage = findViewById(R.id.editTextDiscountPercentage);
        editTextExpiryDate = findViewById(R.id.editTextExpiryDate);
        buttonSave = findViewById(R.id.buttonSaveVoucher);

        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            expiryCalendar.set(Calendar.YEAR, year);
            expiryCalendar.set(Calendar.MONTH, month);
            expiryCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateExpiryDateLabel();
        };

        editTextExpiryDate.setOnClickListener(v -> {
            new DatePickerDialog(AdminAddVoucherActivity.this, R.style.MyDatePickerDialogTheme, dateSetListener,
                    expiryCalendar.get(Calendar.YEAR),
                    expiryCalendar.get(Calendar.MONTH),
                    expiryCalendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        if (getIntent().hasExtra("EDIT_VOUCHER_CODE")) {
            editingVoucherCode = getIntent().getStringExtra("EDIT_VOUCHER_CODE");
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Sửa Voucher");
            buttonSave.setText("Cập nhật Voucher");
            editTextCode.setEnabled(false);
            loadVoucherData();
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Thêm Voucher mới");
        }

        buttonSave.setOnClickListener(v -> saveVoucher());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadVoucherData() {
        db.collection("vouchers").document(editingVoucherCode).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Voucher voucher = documentSnapshot.toObject(Voucher.class);
                        if (voucher != null) {
                            editTextCode.setText(voucher.getCode());
                            editTextPercentage.setText(String.valueOf(voucher.getDiscountPercentage()));
                            if (voucher.getExpiryDate() != null) {
                                expiryCalendar.setTime(voucher.getExpiryDate());
                                updateExpiryDateLabel();
                            }
                        }
                    }
                });
    }

    private void updateExpiryDateLabel() {
        String format = "dd/MM/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.getDefault());
        editTextExpiryDate.setText(sdf.format(expiryCalendar.getTime()));
    }

    private void saveVoucher() {
        String code = editTextCode.getText().toString().toUpperCase().trim();
        String percentageStr = editTextPercentage.getText().toString().trim();
        String dateStr = editTextExpiryDate.getText().toString().trim();

        if (code.isEmpty() || percentageStr.isEmpty() || dateStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        long percentage = Long.parseLong(percentageStr);
        // Đảm bảo thời gian hết hạn là cuối ngày
        expiryCalendar.set(Calendar.HOUR_OF_DAY, 23);
        expiryCalendar.set(Calendar.MINUTE, 59);
        expiryCalendar.set(Calendar.SECOND, 59);
        Date expiryDate = expiryCalendar.getTime();

        Voucher voucher = new Voucher(code, percentage, expiryDate);

        db.collection("vouchers").document(code).set(voucher)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, (editingVoucherCode != null ? "Cập nhật" : "Thêm") + " voucher thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}