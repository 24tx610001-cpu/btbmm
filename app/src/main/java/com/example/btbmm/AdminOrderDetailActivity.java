package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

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

        // --- THIẾT LẬP TOOLBAR VÀ NÚT QUAY LẠI ---
        Toolbar toolbar = findViewById(R.id.toolbar_order_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            // Đổi màu mũi tên thành màu trắng
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        // --- KẾT THÚC PHẦN THIẾT LẬP TOOLBAR ---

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

    // --- HÀM XỬ LÝ SỰ KIỆN NHẤN NÚT QUAY LẠI ---
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void setupSpinner() {
        List<String> statuses = Arrays.asList("Đang chuẩn bị", "Đang giao hàng", "Giao hàng thành công", "Giao hàng thất bại");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);
    }

    private void loadOrderDetails() {
        if (orderId == null) return;
        db.collection("orders").document(orderId).get().addOnSuccessListener(document -> {
            if (document.exists()) {
                Order order = document.toObject(Order.class);
                if (order != null) {
                    if (order.getItems() != null) {
                        itemList.clear();
                        itemList.addAll(order.getItems());
                        itemsAdapter.notifyDataSetChanged();
                    }

                    if (order.getStatus() != null) {
                        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerStatus.getAdapter();
                        int position = adapter.getPosition(order.getStatus());
                        spinnerStatus.setSelection(position);
                    }

                    NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
                    textViewSubtotal.setText("Tạm tính: " + formatter.format(order.getSubtotal()));
                    textViewTotal.setText("Tổng cộng: " + formatter.format(order.getTotalAmount()));

                    if (order.getVoucherCode() != null && !order.getVoucherCode().isEmpty() && order.getDiscountAmount() > 0) {
                        textViewDiscount.setText("Giảm giá (" + order.getVoucherCode() + "): -" + formatter.format(order.getDiscountAmount()));
                        textViewDiscount.setVisibility(View.VISIBLE);
                    } else {
                        textViewDiscount.setVisibility(View.GONE);
                    }
                }
            }
        });
    }

    private void updateOrderStatus() {
        String newStatus = spinnerStatus.getSelectedItem().toString();
        db.collection("orders").document(orderId).update("status", newStatus)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}