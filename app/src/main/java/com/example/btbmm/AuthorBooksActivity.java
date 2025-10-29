package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager; // Import GridLayoutManager
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class AuthorBooksActivity extends AppCompatActivity {

    private static final String TAG = "AuthorBooksDebug";

    private RecyclerView recyclerView;
    private BookAdapter bookAdapter;
    private List<Book> bookList;
    private FirebaseFirestore db;
    private String authorName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");

        setContentView(R.layout.activity_author_books);
        Log.d(TAG, "setContentView successful");

        Toolbar toolbar = findViewById(R.id.toolbar_author_books);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        Log.d(TAG, "Toolbar setup complete");

        db = FirebaseFirestore.getInstance();
        authorName = getIntent().getStringExtra("AUTHOR_NAME");
        Log.d(TAG, "Received author name: " + authorName);

        if (getSupportActionBar() != null && authorName != null && !authorName.isEmpty()) {
            getSupportActionBar().setTitle("Sách của " + authorName);
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Sách cùng tác giả");
            Log.e(TAG, "Author name is null or empty!");
            Toast.makeText(this, "Không nhận được tên tác giả", Toast.LENGTH_SHORT).show();
        }

        recyclerView = findViewById(R.id.recyclerViewAuthorBooks);
        if (recyclerView == null) {
            Log.e(TAG, "RecyclerView is null!");
            return;
        }

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        bookList = new ArrayList<>();
        bookAdapter = new BookAdapter(this, bookList);
        recyclerView.setAdapter(bookAdapter);
        Log.d(TAG, "RecyclerView setup complete");

        fetchBooksByAuthor();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void fetchBooksByAuthor() {
        if (authorName == null || authorName.isEmpty()) {
            Log.e(TAG, "Cannot fetch books without author name.");
            return;
        }
        Log.d(TAG, "Starting to fetch books by author: " + authorName);

        db.collection("books")
                .whereEqualTo("author", authorName)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        bookList.clear();
                        Log.d(TAG, "Successfully fetched " + task.getResult().size() + " books.");
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Book book = document.toObject(Book.class);
                            book.setBookId(document.getId());
                            bookList.add(book);
                        }
                        bookAdapter.notifyDataSetChanged();
                        if (bookList.isEmpty()) {
                            Log.w(TAG, "No books found for this author.");
                            Toast.makeText(this, "Không tìm thấy sách nào của tác giả này.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e(TAG, "Error fetching books: ", task.getException());
                        Toast.makeText(this, "Lỗi khi tải sách.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}