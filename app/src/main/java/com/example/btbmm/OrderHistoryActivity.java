package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private static final String TAG = "OrderHistoryActivity";

    private RecyclerView recyclerViewOrders;
    private OrderAdapter orderAdapter; // Tên biến đúng là orderAdapter
    private List<Order> orderList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);
        Log.d(TAG, "onCreate started");

        Toolbar toolbar = findViewById(R.id.toolbar_orders);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        Log.d(TAG, "Toolbar setup complete");

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        recyclerViewOrders = findViewById(R.id.recyclerViewOrders);
        if (recyclerViewOrders == null) {
            Log.e(TAG, "RecyclerView is null!");
            Toast.makeText(this, "Lỗi giao diện!", Toast.LENGTH_SHORT).show();
            return;
        }
        recyclerViewOrders.setLayoutManager(new LinearLayoutManager(this));
        orderList = new ArrayList<>();
        orderAdapter = new OrderAdapter(this, orderList); // Khởi tạo orderAdapter
        recyclerViewOrders.setAdapter(orderAdapter); // Sử dụng orderAdapter
        Log.d(TAG, "RecyclerView setup complete");

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_orders);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                return true;
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(getApplicationContext(), CartActivity.class));
                return true;
            } else if (itemId == R.id.nav_account) {
                startActivity(new Intent(getApplicationContext(), AccountActivity.class));
                return true;
            }
            return false;
        });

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
        fetchOrders();
    }

    private void fetchOrders() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Log.e(TAG, "User is null, cannot fetch orders.");
            Toast.makeText(this,"Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();
        Log.d(TAG, "Fetching orders for user: " + userId);

        db.collection("orders")
                .whereEqualTo("userId", userId)
                .orderBy("orderDate", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        orderList.clear();
                        Log.d(TAG, "Successfully fetched " + task.getResult().size() + " orders.");
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Order order = document.toObject(Order.class);
                            order.setOrderId(document.getId());
                            orderList.add(order);
                        }
                        orderAdapter.notifyDataSetChanged(); // Sử dụng orderAdapter
                        if (orderList.isEmpty()) {
                            Log.d(TAG, "Order list is empty.");
                            Toast.makeText(this, "Bạn chưa có đơn hàng nào.", Toast.LENGTH_SHORT).show(); // Sử dụng this
                        }
                    } else {
                        Log.e(TAG, "Error fetching orders: ", task.getException());
                        Toast.makeText(this, "Lỗi tải lịch sử đơn hàng.", Toast.LENGTH_SHORT).show(); // Sử dụng this
                    }
                });
    }
}