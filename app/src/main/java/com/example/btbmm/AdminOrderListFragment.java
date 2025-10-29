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

    private static final String TAG = "AdminOrderListFrag"; // Tag for logging
    private static final String ARG_STATUS = "order_status";
    private String orderStatus;

    private RecyclerView recyclerView;
    private AdminOrderAdapter orderAdapter;
    private List<Order> orderList;
    private FirebaseFirestore db;

    // Factory method to create new instances of this fragment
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
        // Get the status argument, can be null for the "New Orders" tab
        if (getArguments() != null) {
            orderStatus = getArguments().getString(ARG_STATUS); // getString returns null if key doesn't exist
            Log.d(TAG, "Fragment created for status: " + orderStatus);
        } else {
            Log.e(TAG, "Fragment created without arguments bundle!");
            // Handle error case, maybe set a default status or show an error
        }
        db = FirebaseFirestore.getInstance();
        orderList = new ArrayList<>();
        // Initialize adapter here to ensure it's not null later
        // Make sure getContext() is not null before creating adapter
        if (getContext() != null) {
            orderAdapter = new AdminOrderAdapter(getContext(), orderList);
        } else {
            Log.e(TAG, "Context is null during onCreate, cannot initialize adapter yet.");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_order_list, container, false);
        recyclerView = view.findViewById(R.id.recyclerViewFragmentOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Ensure adapter is initialized before setting it
        if (orderAdapter == null && getContext() != null) {
            orderAdapter = new AdminOrderAdapter(getContext(), orderList);
            Log.d(TAG,"Adapter initialized in onCreateView");
        }

        if (orderAdapter != null) {
            recyclerView.setAdapter(orderAdapter);
            Log.d(TAG, "Adapter set to RecyclerView for status: " + orderStatus);
        } else {
            Log.e(TAG, "Adapter is null, cannot set adapter for RecyclerView!");
        }

        Log.d(TAG, "onCreateView completed for status: " + orderStatus);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called for status: " + orderStatus);
        // Fetch data every time the fragment becomes visible
        fetchOrdersByStatus();
    }


    private void fetchOrdersByStatus() {
        Log.d(TAG, "Fetching orders with status: " + orderStatus);

        Query query = db.collection("orders").orderBy("orderDate", Query.Direction.DESCENDING);

        if (orderStatus != null) {
            // Filter by specific status for other tabs
            Log.d(TAG, "Applying status filter: " + orderStatus);
            query = query.whereEqualTo("status", orderStatus);
        } else {
            // "New Orders" tab: Filter orders where 'status' field does NOT exist or is null
            // Firestore doesn't directly support checking if a field *doesn't* exist easily combined with orderBy.
            // A common workaround is to ensure new orders ALWAYS have a default status like "Chờ xác nhận" or just null.
            // If you ensure new orders have status=null, this works:
            Log.d(TAG, "Applying filter for new orders (status IS NULL)");
            query = query.whereEqualTo("status", null);
            // If new orders might have status="", you might need a different approach or combine results client-side.
            // For simplicity, we assume new orders have status=null.
        }


        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                orderList.clear();
                Log.d(TAG, "Fetch successful for status '" + orderStatus + "'. Found " + task.getResult().size() + " orders.");
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Order order = document.toObject(Order.class);
                    order.setOrderId(document.getId());
                    orderList.add(order);
                }
                // Check if adapter is not null before notifying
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