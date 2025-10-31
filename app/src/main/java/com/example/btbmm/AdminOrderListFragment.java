package com.example.btbmm;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class AdminOrderListFragment extends Fragment {

    private static final String TAG = "AdminOrderListFrag";
    private static final String ARG_STATUS = "order_status";
    private String orderStatus;

    private RecyclerView recyclerView;
    private AdminOrderAdapter orderAdapter;
    private List<Order> orderList;
    private FirebaseFirestore db;

    // Factory method remains the same, it passes the status string
    public static AdminOrderListFragment newInstance(String status) {
        AdminOrderListFragment fragment = new AdminOrderListFragment();
        Bundle args = new Bundle();
        // Only put the argument if status is not null
        if (status != null) {
            args.putString(ARG_STATUS, status);
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            // Get the status, it will be "Chờ xác nhận" for the first tab now
            orderStatus = getArguments().getString(ARG_STATUS);
            Log.d(TAG, "Fragment created for status: " + orderStatus);
        } else {
            Log.e(TAG, "Fragment created without arguments bundle!");
        }
        db = FirebaseFirestore.getInstance();
        orderList = new ArrayList<>();
        if (getContext() != null) {
            orderAdapter = new AdminOrderAdapter(getContext(), orderList);
        } else {
            Log.e(TAG, "Context is null during onCreate");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_order_list, container, false);
        recyclerView = view.findViewById(R.id.recyclerViewFragmentOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        if (orderAdapter == null && getContext() != null) {
            orderAdapter = new AdminOrderAdapter(getContext(), orderList);
        }

        if (orderAdapter != null) {
            recyclerView.setAdapter(orderAdapter);
            Log.d(TAG, "Adapter set for status: " + orderStatus);
        } else {
            Log.e(TAG, "Adapter is null in onCreateView!");
        }

        Log.d(TAG, "onCreateView completed for status: " + orderStatus);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called for status: " + orderStatus);
        fetchOrdersByStatus();
    }


    private void fetchOrdersByStatus() {
        Log.d(TAG, "Fetching orders with status: " + orderStatus);

        Query query = db.collection("orders").orderBy("orderDate", Query.Direction.DESCENDING);

        // --- SỬA LẠI LOGIC LỌC ---
        // Luôn lọc theo trạng thái được truyền vào (kể cả "Chờ xác nhận")
        if (orderStatus != null && !orderStatus.isEmpty()) {
            Log.d(TAG, "Applying status filter: " + orderStatus);
            query = query.whereEqualTo("status", orderStatus);
        } else {
            // Trường hợp này không nên xảy ra nữa nếu PagerAdapter luôn truyền status
            Log.w(TAG, "Order status argument is missing, fetching all orders (unexpected).");
            // Có thể hiển thị tất cả đơn hàng hoặc không hiển thị gì cả
            // query = db.collection("orders").orderBy("orderDate", Query.Direction.DESCENDING); // Lấy tất cả
        }
        // --- KẾT THÚC SỬA LỌC ---


        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                orderList.clear();
                Log.d(TAG, "Fetch successful for status '" + orderStatus + "'. Found " + task.getResult().size() + " orders.");
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Order order = document.toObject(Order.class);
                    order.setOrderId(document.getId());
                    orderList.add(order);
                }
                if (orderAdapter != null) {
                    orderAdapter.notifyDataSetChanged();
                } else {
                    Log.e(TAG,"Adapter is null, cannot notify!");
                }
                if (orderList.isEmpty()) {
                    Log.d(TAG, "Order list is empty for status: " + orderStatus);
                }
            } else {
                Log.e(TAG, "Error fetching orders for status '" + orderStatus + "': ", task.getException());
                if(getContext() != null) {
                    Toast.makeText(getContext(), "Lỗi tải đơn hàng.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}