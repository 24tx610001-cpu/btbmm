package com.example.btbmm;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class AdminProductsInCategoryActivity extends AppCompatActivity implements AdminProductAdapter.AdminProductListener {

    private static final String TAG = "AdminProductsInCategory";

    private RecyclerView recyclerView;
    private AdminProductAdapter adapter;
    private List<Book> bookList;
    private FirebaseFirestore db;
    private String categoryId;
    private String categoryName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_products_in_category);

        categoryId = getIntent().getStringExtra("CATEGORY_ID");
        categoryName = getIntent().getStringExtra("CATEGORY_NAME");

        Toolbar toolbar = findViewById(R.id.toolbar_products_in_category);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
            if (categoryName != null) {
                getSupportActionBar().setTitle(categoryName);
            } else {
                getSupportActionBar().setTitle("Sản phẩm");
            }
        }

        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.recyclerViewProductsInCategory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookList = new ArrayList<>();
        adapter = new AdminProductAdapter(this, bookList, this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab_add_product_in_category);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(this, AdminAddEditProductActivity.class);
            // Gửi categoryId sang để trang AddEdit biết thể loại mặc định
            if (categoryId != null) {
                intent.putExtra("DEFAULT_CATEGORY_ID", categoryId);
            }
            startActivity(intent);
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
        fetchProductsByCategory();
    }

    private void fetchProductsByCategory() {
        if (categoryId == null) {
            Log.e(TAG, "Category ID is null, cannot fetch products.");
            Toast.makeText(this, "Lỗi: Không có ID thể loại", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d(TAG, "Fetching products for category ID: " + categoryId);

        db.collection("books")
                .whereEqualTo("categoryId", categoryId) // Lọc theo categoryId
                .orderBy("title") // Sắp xếp theo tên (tùy chọn)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        bookList.clear();
                        Log.d(TAG, "Found " + task.getResult().size() + " products in category " + categoryId);
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Book book = document.toObject(Book.class);
                            book.setBookId(document.getId());
                            bookList.add(book);
                        }
                        adapter.notifyDataSetChanged();
                        if (bookList.isEmpty()) {
                            Toast.makeText(this, "Chưa có sản phẩm nào trong thể loại này.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e(TAG, "Error fetching products for category " + categoryId, task.getException());
                        Toast.makeText(this, "Lỗi tải sản phẩm", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onEditClicked(Book book) {
        Intent intent = new Intent(this, AdminAddEditProductActivity.class);
        intent.putExtra("EDIT_BOOK_ID", book.getBookId());
        // Gửi cả categoryId để trang AddEdit biết thể loại hiện tại
        intent.putExtra("DEFAULT_CATEGORY_ID", categoryId);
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
                                fetchProductsByCategory(); // Tải lại danh sách
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error deleting book " + book.getBookId(), e);
                                Toast.makeText(this, "Lỗi xóa sản phẩm: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}