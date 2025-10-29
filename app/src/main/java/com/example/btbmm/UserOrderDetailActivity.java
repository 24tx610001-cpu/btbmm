package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class UserOrderDetailActivity extends AppCompatActivity {

    private static final String TAG = "OrderDetailDebug";

    private TextView textViewOrderId, textViewOrderStatus, textViewOrderTotal;
    private RecyclerView recyclerViewItems;
    private LinearLayout reviewLayout;
    private RatingBar ratingBar;
    private EditText editTextComment;
    private Button buttonSubmitReview;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String orderId;
    private OrderDetailAdapter itemsAdapter;
    private List<CartItem> itemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_order_detail);

        // --- Toolbar Setup ---
        Toolbar toolbar = findViewById(R.id.toolbar_user_order_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        // --- End Toolbar Setup ---


        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        orderId = getIntent().getStringExtra("ORDER_ID");

        textViewOrderId = findViewById(R.id.userDetail_orderId);
        textViewOrderStatus = findViewById(R.id.userDetail_orderStatus);
        textViewOrderTotal = findViewById(R.id.userDetail_orderTotal);
        recyclerViewItems = findViewById(R.id.recyclerViewUserOrderItems);
        reviewLayout = findViewById(R.id.reviewLayout);
        ratingBar = findViewById(R.id.ratingBar);
        editTextComment = findViewById(R.id.editTextComment);
        buttonSubmitReview = findViewById(R.id.buttonSubmitReview);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_user_order_detail);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                return true;
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(getApplicationContext(), CartActivity.class));
                return true;
            }
            else if (itemId == R.id.nav_account) {
                startActivity(new Intent(getApplicationContext(), AccountActivity.class));
                return true;
            }
            return false;
        });

        recyclerViewItems.setLayoutManager(new LinearLayoutManager(this));
        itemList = new ArrayList<>();
        itemsAdapter = new OrderDetailAdapter(this, itemList);
        recyclerViewItems.setAdapter(itemsAdapter);

        loadOrderDetails();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadOrderDetails() {
        if (orderId == null) {
            Log.e(TAG, "Order ID is null!");
            Toast.makeText(this, "Lỗi: Không nhận được ID đơn hàng.", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d(TAG, "Loading details for order ID: " + orderId);

        db.collection("orders").document(orderId).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        Log.d(TAG, "Document found!");
                        Order order = document.toObject(Order.class);
                        if (order != null) {
                            textViewOrderId.setText("Mã đơn hàng: " + document.getId());
                            textViewOrderStatus.setText("Trạng thái: " + order.getStatus());

                            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
                            textViewOrderTotal.setText("Tổng cộng: " + formatter.format(order.getTotalAmount()));

                            if (order.getItems() != null && !order.getItems().isEmpty()) {
                                Log.d(TAG, "Found " + order.getItems().size() + " items in order.");
                                itemList.clear();
                                itemList.addAll(order.getItems());
                                itemsAdapter.notifyDataSetChanged();
                            } else {
                                Log.w(TAG, "Order items list is null or empty.");
                            }

                            if ("Giao hàng thành công".equals(order.getStatus()) && !order.isReviewed()) {
                                Log.d(TAG, "Order is successful and not reviewed, showing review layout.");
                                reviewLayout.setVisibility(View.VISIBLE);
                                buttonSubmitReview.setOnClickListener(v -> submitReview(order.getItems()));
                            } else {
                                Log.d(TAG, "Order status is not 'Giao hàng thành công' or already reviewed.");
                                reviewLayout.setVisibility(View.GONE);
                            }
                        } else {
                            Log.e(TAG, "Failed to convert document to Order object.");
                        }
                    } else {
                        Log.e(TAG, "No such document with ID: " + orderId);
                        Toast.makeText(this, "Không tìm thấy đơn hàng.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading order details", e);
                    Toast.makeText(this, "Lỗi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void submitReview(List<CartItem> items) {
        float rating = ratingBar.getRating();
        String comment = editTextComment.getText().toString();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại.", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();


        if (rating == 0) {
            Toast.makeText(this, "Vui lòng chọn số sao đánh giá", Toast.LENGTH_SHORT).show();
            return;
        }

        for (CartItem item : items) {
            Map<String, Object> review = new HashMap<>();
            review.put("userId", userId);
            review.put("rating", rating);
            review.put("comment", comment);
            review.put("timestamp", new java.util.Date());

            db.collection("books").document(item.getBookId()).collection("reviews").add(review)
                    .addOnFailureListener(e -> Log.e("ReviewError", "Failed to add review for book: "+ item.getBookId(), e)); // Log lỗi nếu không lưu được review
        }

        // Cập nhật trạng thái reviewed của đơn hàng
        db.collection("orders").document(orderId).update("reviewed", true)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cảm ơn bạn đã đánh giá!", Toast.LENGTH_SHORT).show();
                    reviewLayout.setVisibility(View.GONE); // Ẩn form sau khi gửi thành công
                })
                .addOnFailureListener(e -> Log.e("ReviewError", "Failed to update order reviewed status", e));
    }
}