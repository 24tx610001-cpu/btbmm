package com.example.btbmm;

import androidx.appcompat.app.AlertDialog; // Import AlertDialog
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.DialogInterface; // Import DialogInterface
import android.os.Bundle;
import android.text.InputType; // Import InputType
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText; // Import EditText
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import android.view.LayoutInflater; // Import LayoutInflater
import com.google.android.material.textfield.TextInputEditText; // Import TextInputEditText

public class AdminOrderDetailActivity extends AppCompatActivity {

    private RecyclerView recyclerViewItems;
    private Spinner spinnerStatus;
    private Button buttonUpdate;
    private FirebaseFirestore db;
    private String orderId;
    private OrderDetailAdapter itemsAdapter;
    private List<CartItem> itemList;
    private TextView textViewSubtotal, textViewDiscount, textViewTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order_detail);

        // --- Toolbar Setup ---
        Toolbar toolbar = findViewById(R.id.toolbar_order_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            // Ensure the toolbar navigation icon color is white
            if (toolbar.getNavigationIcon() != null) {
                toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
            }
        }
        // --- End Toolbar Setup ---


        db = FirebaseFirestore.getInstance();
        orderId = getIntent().getStringExtra("ORDER_ID");

        spinnerStatus = findViewById(R.id.spinner_order_status);
        buttonUpdate = findViewById(R.id.button_update_status);
        recyclerViewItems = findViewById(R.id.recyclerViewOrderItems);
        textViewSubtotal = findViewById(R.id.detail_subtotal);
        textViewDiscount = findViewById(R.id.detail_discount);
        textViewTotal = findViewById(R.id.detail_total);

        setupSpinner();

        recyclerViewItems.setLayoutManager(new LinearLayoutManager(this));
        itemList = new ArrayList<>();
        itemsAdapter = new OrderDetailAdapter(this, itemList);
        recyclerViewItems.setAdapter(itemsAdapter);

        loadOrderDetails();

        buttonUpdate.setOnClickListener(v -> updateOrderStatus());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed(); // Handle back button press
        return true;
    }

    private void setupSpinner() {
        // Updated list of statuses
        List<String> statuses = Arrays.asList(
                "Chờ xác nhận",
                "Đang chuẩn bị",
                "Đang giao hàng",
                "Đã giao",
                "Đã huỷ",
                "Giao thất bại"
        );
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);
    }

    private void loadOrderDetails() {
        if (orderId == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID đơn hàng.", Toast.LENGTH_SHORT).show();
            finish(); // Close if no order ID
            return;
        }
        db.collection("orders").document(orderId).get().addOnSuccessListener(document -> {
            if (document.exists()) {
                Order order = document.toObject(Order.class);
                if (order != null) {
                    // Load items into RecyclerView
                    if (order.getItems() != null) {
                        itemList.clear();
                        itemList.addAll(order.getItems());
                        itemsAdapter.notifyDataSetChanged();
                    }

                    // Set current status in Spinner
                    if (order.getStatus() != null) {
                        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerStatus.getAdapter();
                        int position = adapter.getPosition(order.getStatus());
                        if (position >= 0) {
                            spinnerStatus.setSelection(position);
                        } else {
                            spinnerStatus.setSelection(0); // Default if status not found
                        }
                    } else {
                        spinnerStatus.setSelection(0); // Default if status is null
                    }

                    // Display order summary
                    NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
                    textViewSubtotal.setText("Tạm tính: " + formatter.format(order.getSubtotal()));
                    textViewTotal.setText("Tổng cộng: " + formatter.format(order.getTotalAmount()));

                    // Display discount info if available
                    if (order.getVoucherCode() != null && !order.getVoucherCode().isEmpty() && order.getDiscountAmount() > 0) {
                        textViewDiscount.setText("Giảm giá (" + order.getVoucherCode() + "): -" + formatter.format(order.getDiscountAmount()));
                        textViewDiscount.setVisibility(View.VISIBLE);
                    } else {
                        textViewDiscount.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(this, "Lỗi đọc dữ liệu đơn hàng.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Không tìm thấy đơn hàng.", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Lỗi tải chi tiết đơn hàng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void updateOrderStatus() {
        String newStatus = spinnerStatus.getSelectedItem().toString();

        // --- Check if status requires a reason ---
        if ("Giao thất bại".equals(newStatus) || "Đã huỷ".equals(newStatus)) {
            // Inflate custom layout for the dialog
            LayoutInflater inflater = this.getLayoutInflater();
            View dialogView = inflater.inflate(R.layout.dialog_input_reason, null);
            final TextInputEditText inputReason = dialogView.findViewById(R.id.editTextDialogReason);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(dialogView); // Set the custom layout
            builder.setTitle("Nhập lý do " + ("Đã huỷ".equals(newStatus) ? "hủy đơn" : "giao thất bại"));

            builder.setPositiveButton("Lưu", (dialog, which) -> {
                String reason = inputReason.getText().toString().trim();
                if (!reason.isEmpty()) {
                    saveStatusAndReason(newStatus, reason);
                } else {
                    Toast.makeText(this, "Vui lòng nhập lý do", Toast.LENGTH_SHORT).show();
                    // Optionally, keep the dialog open or call updateOrderStatus() again
                }
            });
            builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
            builder.show();
        } else {
            // Save status normally if no reason is needed
            saveStatusAndReason(newStatus, null);
        }
        // --- End check ---
    }

    private void saveStatusAndReason(String status, String reason) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);

        if (reason != null) {
            updates.put("failureReason", reason);
        } else {
            // Remove the reason if status is changed to something else
            updates.put("failureReason", null); // Or FieldValue.delete() if you prefer removing the field
        }

        if (orderId == null) {
            Toast.makeText(this, "Lỗi: ID đơn hàng không hợp lệ.", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("orders").document(orderId).update(updates)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}