package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class FavoriteProductsActivity extends AppCompatActivity {

    private static final String TAG = "FavoriteDebug";

    private RecyclerView recyclerView;
    private BookAdapter favoriteAdapter; // Tái sử dụng BookAdapter
    private List<Book> favoriteList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite_products);

        Toolbar toolbar = findViewById(R.id.toolbar_favorites);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.recyclerViewFavorites);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2)); // Grid 2 cột
        favoriteList = new ArrayList<>();
        favoriteAdapter = new BookAdapter(this, favoriteList);
        recyclerView.setAdapter(favoriteAdapter);

        fetchFavoriteProducts();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void fetchFavoriteProducts() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();
        Log.d(TAG, "Fetching favorites for user: " + userId);

        db.collection("users").document(userId).collection("favorites")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Successfully fetched favorite IDs: " + task.getResult().size());
                        favoriteList.clear();
                        if (task.getResult().isEmpty()) {
                            Toast.makeText(this, "Bạn chưa có sản phẩm yêu thích nào.", Toast.LENGTH_SHORT).show();
                            favoriteAdapter.notifyDataSetChanged(); // Cập nhật để hiển thị danh sách rỗng
                            return;
                        }

                        List<String> favoriteBookIds = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            favoriteBookIds.add(document.getId()); // ID của document chính là bookId
                        }

                        // Lấy chi tiết từng sách yêu thích
                        fetchBookDetails(favoriteBookIds);

                    } else {
                        Log.e(TAG, "Error fetching favorite IDs: ", task.getException());
                        Toast.makeText(this, "Lỗi tải danh sách yêu thích.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Hàm lấy chi tiết sách dựa trên danh sách ID
    private void fetchBookDetails(List<String> bookIds) {
        if (bookIds.isEmpty()) return;
        Log.d(TAG, "Fetching details for book IDs: " + bookIds);

        db.collection("books").whereIn(com.google.firebase.firestore.FieldPath.documentId(), bookIds)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Successfully fetched book details: " + task.getResult().size());
                        favoriteList.clear(); // Xóa trước khi thêm
                        for (DocumentSnapshot document : task.getResult()) {
                            Book book = document.toObject(Book.class);
                            if (book != null) {
                                book.setBookId(document.getId());
                                favoriteList.add(book);
                            }
                        }
                        favoriteAdapter.notifyDataSetChanged();
                    } else {
                        Log.e(TAG, "Error fetching book details: ", task.getException());
                        Toast.makeText(this, "Lỗi tải chi tiết sản phẩm yêu thích.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}