package com.example.btbmm;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class AdminManageProductsActivity extends AppCompatActivity implements AdminProductAdapter.AdminProductListener {

    private RecyclerView recyclerView;
    private AdminProductAdapter adapter;
    private List<Book> bookList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_products);

        // --- Toolbar Setup ---
        Toolbar toolbar = findViewById(R.id.toolbar_manage_products);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        // --- End Toolbar Setup ---

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // --- Ánh xạ ID từ layout XML ---
        recyclerView = findViewById(R.id.recyclerViewAdminProducts);
        FloatingActionButton fab = findViewById(R.id.fab_add_product);
        BottomNavigationView bottomNavigationView = findViewById(R.id.admin_bottom_navigation);
        // --- Kết thúc Ánh xạ ---

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookList = new ArrayList<>();
        adapter = new AdminProductAdapter(this, bookList, this);
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(view -> {
            startActivity(new Intent(this, AdminAddEditProductActivity.class));
        });

        bottomNavigationView.setSelectedItemId(R.id.admin_nav_products);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.admin_nav_home) {
                startActivity(new Intent(getApplicationContext(), AdminHomeActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_products) {
                return true; // Đang ở trang này
            } else if (itemId == R.id.admin_nav_orders) {
                startActivity(new Intent(getApplicationContext(), AdminManageOrdersActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_vouchers) {
                startActivity(new Intent(getApplicationContext(), AdminManageVouchersActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_account) {
                startActivity(new Intent(getApplicationContext(), AdminAccountActivity.class));
                return true;
            }
            return false;
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchProducts();
    }

    private void fetchProducts() {
        db.collection("books").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                bookList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Book book = document.toObject(Book.class);
                    book.setBookId(document.getId());
                    bookList.add(book);
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onEditClicked(Book book) {
        Intent intent = new Intent(this, AdminAddEditProductActivity.class);
        intent.putExtra("EDIT_BOOK_ID", book.getBookId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClicked(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa sản phẩm '" + book.getTitle() + "' không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    db.collection("books").document(book.getBookId()).delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();
                                fetchProducts();
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}