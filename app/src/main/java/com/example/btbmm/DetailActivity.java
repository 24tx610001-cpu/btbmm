package com.example.btbmm;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DetailActivity extends AppCompatActivity {

    private ImageView detailImageViewBook, thumbnail1, thumbnail2, thumbnail3;
    private TextView detailTextViewTitle, detailTextViewAuthor, detailTextViewRating, detailTextViewPrice, detailTextViewSalePrice, detailTextViewDiscount, textViewTabContent;
    private Button buttonAddToCart;
    private ImageButton buttonFavorite;
    private TabLayout tabLayout;
    private FrameLayout tabContentLayout;
    private FirebaseFirestore db;
    private String bookId;
    private FirebaseAuth mAuth;
    private RecyclerView recyclerViewReviews;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList;

    private boolean isFavorite = false;
    private Book currentBook;
    private String mainImageUrl, imageUrl2, imageUrl3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // --- Toolbar Setup ---
        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
            getSupportActionBar().setTitle("Chi tiết sản phẩm");
        }
        // --- End Toolbar Setup ---

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        bookId = getIntent().getStringExtra("BOOK_ID");

        // Ánh xạ views
        detailImageViewBook = findViewById(R.id.detailImageViewBook);
        thumbnail1 = findViewById(R.id.thumbnail1);
        thumbnail2 = findViewById(R.id.thumbnail2);
        thumbnail3 = findViewById(R.id.thumbnail3);
        detailTextViewTitle = findViewById(R.id.detailTextViewTitle);
        detailTextViewAuthor = findViewById(R.id.detailTextViewAuthor);
        detailTextViewRating = findViewById(R.id.detailTextViewRating);
        detailTextViewPrice = findViewById(R.id.detailTextViewPrice);
        detailTextViewSalePrice = findViewById(R.id.detailTextViewSalePrice);
        detailTextViewDiscount = findViewById(R.id.detailTextViewDiscount);
        buttonAddToCart = findViewById(R.id.buttonAddToCart);
        buttonFavorite = findViewById(R.id.buttonFavorite);
        tabLayout = findViewById(R.id.tabLayout);
        tabContentLayout = findViewById(R.id.tabContentLayout);
        textViewTabContent = findViewById(R.id.textViewTabContent);
        recyclerViewReviews = findViewById(R.id.recyclerViewReviews);

        // --- Setup RecyclerView Reviews ---
        setupRecyclerViews();
        // --- End Setup RecyclerView Reviews ---

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_detail);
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

        if (bookId != null && !bookId.isEmpty()) {
            loadBookDetails();
            checkIfFavorite();
            fetchReviews(); // Gọi hàm tải reviews
        } else {
            Toast.makeText(this, "Lỗi: Không có ID sách.", Toast.LENGTH_SHORT).show();
            finish();
        }

        buttonFavorite.setOnClickListener(v -> toggleFavorite());
        setupTabs();
    }

    // --- Hàm Setup RecyclerView Reviews ---
    private void setupRecyclerViews() {
        recyclerViewReviews.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewReviews.setNestedScrollingEnabled(false); // Quan trọng: Tắt cuộn lồng nhau
        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(this, reviewList);
        recyclerViewReviews.setAdapter(reviewAdapter);
    }
    // --- End Hàm Setup ---

    // --- Hàm Tải Reviews ---
    private void fetchReviews() {
        if (bookId == null) return;
        db.collection("books").document(bookId).collection("reviews")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        reviewList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Review review = document.toObject(Review.class);
                            reviewList.add(review);
                        }
                        reviewAdapter.notifyDataSetChanged();
                        if (reviewList.isEmpty()) {
                            Log.d("ReviewDebug", "No reviews found for book " + bookId);
                        } else {
                            Log.d("ReviewDebug", "Fetched " + reviewList.size() + " reviews.");
                        }
                    } else {
                        Log.e("ReviewDebug", "Error getting reviews for book " + bookId, task.getException());
                    }
                });
    }
    // --- End Hàm Tải Reviews ---


    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadBookDetails() {
        DocumentReference docRef = db.collection("books").document(bookId);
        docRef.get().addOnSuccessListener(document -> {
            if (document.exists()) {
                currentBook = document.toObject(Book.class);
                if (currentBook != null) {
                    detailTextViewTitle.setText(currentBook.getTitle());
                    detailTextViewAuthor.setText(currentBook.getAuthor());
                    detailTextViewRating.setText(currentBook.getRating() + " ★");

                    NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
                    detailTextViewSalePrice.setText(formatter.format(currentBook.getSalePrice()));

                    if (currentBook.getPrice() > currentBook.getSalePrice()) {
                        detailTextViewPrice.setVisibility(View.VISIBLE);
                        detailTextViewDiscount.setVisibility(View.VISIBLE);
                        detailTextViewPrice.setText(formatter.format(currentBook.getPrice()));
                        detailTextViewPrice.setPaintFlags(detailTextViewPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                        long discountPercent = 100 - (currentBook.getSalePrice() * 100 / currentBook.getPrice());
                        detailTextViewDiscount.setText("-" + discountPercent + "%");
                    } else {
                        detailTextViewPrice.setVisibility(View.GONE);
                        detailTextViewDiscount.setVisibility(View.GONE);
                    }

                    mainImageUrl = currentBook.getImageUrl();
                    imageUrl2 = currentBook.getImageUrl2();
                    imageUrl3 = currentBook.getImageUrl3();
                    Glide.with(DetailActivity.this).load(mainImageUrl).into(detailImageViewBook);
                    Glide.with(DetailActivity.this).load(mainImageUrl).into(thumbnail1);
                    Glide.with(DetailActivity.this).load(imageUrl2).into(thumbnail2);
                    Glide.with(DetailActivity.this).load(imageUrl3).into(thumbnail3);

                    thumbnail1.setOnClickListener(v -> updateMainImage(mainImageUrl, thumbnail1));
                    thumbnail2.setOnClickListener(v -> updateMainImage(imageUrl2, thumbnail2));
                    thumbnail3.setOnClickListener(v -> updateMainImage(imageUrl3, thumbnail3));
                    updateMainImage(mainImageUrl, thumbnail1); // Set border default

                    textViewTabContent.setText(currentBook.getDescription()); // Set default tab content

                    detailTextViewAuthor.setOnClickListener(v -> {
                        Intent intent = new Intent(DetailActivity.this, AuthorBooksActivity.class);
                        intent.putExtra("AUTHOR_NAME", currentBook.getAuthor());
                        startActivity(intent);
                    });

                    buttonAddToCart.setOnClickListener(v -> addToCart(currentBook));
                }
            }
        });
    }

    private void updateMainImage(String imageUrl, ImageView clickedThumbnail) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this).load(imageUrl).into(detailImageViewBook);

            thumbnail1.setBackgroundResource(R.drawable.thumbnail_border_normal);
            thumbnail2.setBackgroundResource(R.drawable.thumbnail_border_normal);
            thumbnail3.setBackgroundResource(R.drawable.thumbnail_border_normal);
            clickedThumbnail.setBackgroundResource(R.drawable.thumbnail_border_selected);
        }
    }

    private void setupTabs() {
        tabLayout.removeAllTabs();
        tabLayout.addTab(tabLayout.newTab().setText("Mô tả"));
        tabLayout.addTab(tabLayout.newTab().setText("Tác giả"));

        tabLayout.clearOnTabSelectedListeners();
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (currentBook == null) return;
                if (tab.getPosition() == 0) {
                    textViewTabContent.setText(currentBook.getDescription());
                } else if (tab.getPosition() == 1) {
                    textViewTabContent.setText(currentBook.getAuthorBio());
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void checkIfFavorite() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || bookId == null) return;
        String userId = user.getUid();

        db.collection("users").document(userId).collection("favorites").document(bookId)
                .get().addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        isFavorite = true;
                        buttonFavorite.setImageResource(R.drawable.ic_favorite);
                    } else {
                        isFavorite = false;
                        buttonFavorite.setImageResource(R.drawable.ic_favorite_border);
                    }
                });
    }

    private void toggleFavorite() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }
        if (bookId == null) return;
        String userId = user.getUid();
        DocumentReference favoriteRef = db.collection("users").document(userId).collection("favorites").document(bookId);

        if (isFavorite) { // Unfavorite
            favoriteRef.delete().addOnSuccessListener(aVoid -> {
                isFavorite = false;
                buttonFavorite.setImageResource(R.drawable.ic_favorite_border);
                Toast.makeText(this, "Đã bỏ yêu thích", Toast.LENGTH_SHORT).show();
            });
        } else { // Favorite
            Map<String, Object> favData = new HashMap<>();
            favData.put("addedAt", FieldValue.serverTimestamp());
            if (currentBook != null) {
                favData.put("title", currentBook.getTitle());
                favData.put("imageUrl", currentBook.getImageUrl());
            }
            favoriteRef.set(favData).addOnSuccessListener(aVoid -> {
                isFavorite = true;
                buttonFavorite.setImageResource(R.drawable.ic_favorite);
                Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void addToCart(Book book) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }
        if (bookId == null) return;
        String userId = currentUser.getUid();
        Map<String, Object> cartItem = new HashMap<>();
        cartItem.put("bookId", bookId);
        cartItem.put("title", book.getTitle());
        cartItem.put("imageUrl", book.getImageUrl());
        cartItem.put("salePrice", book.getSalePrice());
        cartItem.put("quantity", 1);

        db.collection("users").document(userId).collection("cart").document(bookId)
                .set(cartItem)
                .addOnSuccessListener(aVoid -> Toast.makeText(DetailActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show());
    }
}