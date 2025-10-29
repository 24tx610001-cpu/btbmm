package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore; // Import Firestore

public class AccountActivity extends AppCompatActivity {

    private TextView textViewUserEmail, textViewLoyaltyTier; // Thêm biến
    private Button buttonLogout, buttonOrderHistory, buttonAddressBook, buttonFavorites;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db; // Thêm biến db

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        // --- Toolbar Setup ---
        Toolbar toolbar = findViewById(R.id.toolbar_account);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        // --- End Toolbar Setup ---

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance(); // Khởi tạo db

        textViewUserEmail = findViewById(R.id.textViewUserEmail);
        textViewLoyaltyTier = findViewById(R.id.textViewLoyaltyTier); // Ánh xạ
        buttonLogout = findViewById(R.id.buttonLogout);
        buttonOrderHistory = findViewById(R.id.buttonOrderHistory);
        buttonAddressBook = findViewById(R.id.buttonAddressBook);
        buttonFavorites = findViewById(R.id.buttonFavorites);

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            textViewUserEmail.setText(currentUser.getEmail());
            loadUserProfile(currentUser.getUid()); // Gọi hàm tải profile
        }

        buttonLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(AccountActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        buttonOrderHistory.setOnClickListener(v -> {
            startActivity(new Intent(AccountActivity.this, OrderHistoryActivity.class));
        });

        buttonAddressBook.setOnClickListener(v -> {
            startActivity(new Intent(AccountActivity.this, AddressBookActivity.class));
        });

        buttonFavorites.setOnClickListener(v -> {
            startActivity(new Intent(AccountActivity.this, FavoriteProductsActivity.class));
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_account);
        bottomNavigationView.setSelectedItemId(R.id.nav_account);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                return true;
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(getApplicationContext(), CartActivity.class));
                return true;
            } else if (itemId == R.id.nav_account) {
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

    // --- HÀM MỚI ĐỂ TẢI THÔNG TIN USER ---
    private void loadUserProfile(String userId) {
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String tier = documentSnapshot.getString("loyaltyTier");
                        if (tier != null) {
                            textViewLoyaltyTier.setText(tier);
                        } else {
                            textViewLoyaltyTier.setText("Đồng"); // Mặc định
                        }
                    } else {
                        textViewLoyaltyTier.setText("Đồng"); // Mặc định
                    }
                })
                .addOnFailureListener(e -> {
                    textViewLoyaltyTier.setText("Không tải được");
                });
    }
}