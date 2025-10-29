package com.example.btbmm;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class AdminManageVouchersActivity extends AppCompatActivity implements VoucherAdapter.VoucherListener {

    private RecyclerView recyclerView;
    private VoucherAdapter adapter;
    private List<Voucher> voucherList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_vouchers);

        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.recyclerViewVouchers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        voucherList = new ArrayList<>();
        adapter = new VoucherAdapter(this, voucherList, this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab_add_voucher);
        fab.setOnClickListener(view -> startActivity(new Intent(this, AdminAddVoucherActivity.class)));

        BottomNavigationView bottomNavigationView = findViewById(R.id.admin_bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.admin_nav_vouchers);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.admin_nav_home) {
                startActivity(new Intent(getApplicationContext(), AdminHomeActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_products) {
                startActivity(new Intent(getApplicationContext(), AdminManageProductsActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_orders) {
                startActivity(new Intent(getApplicationContext(), AdminManageOrdersActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_vouchers) {
                return true;
            } else if (itemId == R.id.admin_nav_account) {
                startActivity(new Intent(getApplicationContext(), AdminAccountActivity.class));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchVouchers();
    }

    private void fetchVouchers() {
        db.collection("vouchers").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                voucherList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Voucher voucher = document.toObject(Voucher.class);
                    voucherList.add(voucher);
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onDeleteClicked(Voucher voucher) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa voucher '" + voucher.getCode() + "'?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    db.collection("vouchers").document(voucher.getCode()).delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Đã xóa voucher", Toast.LENGTH_SHORT).show();
                                fetchVouchers();
                            });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onEditClicked(Voucher voucher) {
        Intent intent = new Intent(this, AdminAddVoucherActivity.class);
        intent.putExtra("EDIT_VOUCHER_CODE", voucher.getCode());
        startActivity(intent);
    }
}