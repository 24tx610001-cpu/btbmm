package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Import Toolbar
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ScrollView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerViewSuggestions, recyclerViewNewProducts, recyclerViewBestsellers, searchRecyclerView;
    private BookAdapter suggestionsAdapter, newProductsAdapter, bestsellersAdapter, searchAdapter;
    private List<Book> suggestionsList, newProductsList, bestsellersList, searchResultList;
    private FirebaseFirestore db;
    private EditText searchEditText;
    private ScrollView defaultScrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // --- Setup Toolbar ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar); // Set the toolbar as the action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Hide default title if needed
        }
        // --- End Toolbar Setup ---

        db = FirebaseFirestore.getInstance();

        searchEditText = findViewById(R.id.searchEditText); // Find the EditText inside the Toolbar
        defaultScrollView = findViewById(R.id.defaultScrollView);

        setupRecyclerViews();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(getApplicationContext(), CartActivity.class));
                return true;
            } else if (itemId == R.id.nav_account) {
                startActivity(new Intent(getApplicationContext(), AccountActivity.class));
                return true;
            }
            // Add navigation for other items if necessary
            return false;
        });

        fetchBooks();
        setupSearch();
    }

    private void setupRecyclerViews() {
        // Gợi ý
        recyclerViewSuggestions = findViewById(R.id.recyclerViewSuggestions);
        recyclerViewSuggestions.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        suggestionsList = new ArrayList<>();
        suggestionsAdapter = new BookAdapter(this, suggestionsList);
        recyclerViewSuggestions.setAdapter(suggestionsAdapter);

        // Sản phẩm mới
        recyclerViewNewProducts = findViewById(R.id.recyclerViewNewProducts);
        recyclerViewNewProducts.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        newProductsList = new ArrayList<>();
        newProductsAdapter = new BookAdapter(this, newProductsList);
        recyclerViewNewProducts.setAdapter(newProductsAdapter);

        // Bán chạy
        recyclerViewBestsellers = findViewById(R.id.recyclerViewBestsellers);
        recyclerViewBestsellers.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        bestsellersList = new ArrayList<>();
        bestsellersAdapter = new BookAdapter(this, bestsellersList);
        recyclerViewBestsellers.setAdapter(bestsellersAdapter);

        // Tìm kiếm
        searchRecyclerView = findViewById(R.id.searchRecyclerView);
        searchRecyclerView.setLayoutManager(new LinearLayoutManager(this)); // Search results are vertical
        searchResultList = new ArrayList<>();
        searchAdapter = new BookAdapter(this, searchResultList); // Reuse BookAdapter for search results
        searchRecyclerView.setAdapter(searchAdapter);
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String searchText = s.toString().trim(); // Trim whitespace
                if (searchText.isEmpty()) {
                    searchRecyclerView.setVisibility(View.GONE);
                    defaultScrollView.setVisibility(View.VISIBLE);
                } else {
                    searchRecyclerView.setVisibility(View.VISIBLE);
                    defaultScrollView.setVisibility(View.GONE);
                    searchBooks(searchText);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void searchBooks(String searchText) {
        db.collection("books")
                .orderBy("title") // Order by the field you want to search
                // Use >= and < to perform prefix search (case-sensitive)
                .whereGreaterThanOrEqualTo("title", searchText)
                .whereLessThanOrEqualTo("title", searchText + '\uf8ff') // '\uf8ff' is a high Unicode character
                .limit(20) // Limit search results
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        searchResultList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Book book = document.toObject(Book.class);
                            book.setBookId(document.getId());
                            searchResultList.add(book);
                        }
                        searchAdapter.notifyDataSetChanged();
                    } else {
                        Log.w("HomeActivity", "Error getting search documents.", task.getException());
                    }
                });
    }

    private void fetchBooks() {
        // Gợi ý
        db.collection("books").limit(10).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                suggestionsList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Book book = document.toObject(Book.class);
                    book.setBookId(document.getId());
                    suggestionsList.add(book);
                }
                suggestionsAdapter.notifyDataSetChanged();
            } else {
                Log.w("HomeActivity", "Error getting suggestion documents.", task.getException());
            }
        });

        // Sản phẩm mới (Using limit for now, ideally order by a timestamp)
        db.collection("books").limit(10).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                newProductsList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Book book = document.toObject(Book.class);
                    book.setBookId(document.getId());
                    newProductsList.add(book);
                }
                newProductsAdapter.notifyDataSetChanged();
            } else {
                Log.w("HomeActivity", "Error getting new product documents.", task.getException());
            }
        });

        // Bán chạy (Order by rating)
        db.collection("books").orderBy("rating", Query.Direction.DESCENDING).limit(10).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                bestsellersList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Book book = document.toObject(Book.class);
                    book.setBookId(document.getId());
                    bestsellersList.add(book);
                }
                bestsellersAdapter.notifyDataSetChanged();
            } else {
                Log.w("HomeActivity", "Error getting bestseller documents.", task.getException());
            }
        });
    }
}