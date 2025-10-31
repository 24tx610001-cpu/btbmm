package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log; // Import Log
import android.widget.ArrayAdapter; // Import ArrayAdapter
import android.widget.Button;
import android.widget.Spinner; // Import Spinner
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot; // Import QueryDocumentSnapshot
import java.util.ArrayList; // Import ArrayList
import java.util.HashMap;
import java.util.List; // Import List
import java.util.Map;

public class AdminAddEditProductActivity extends AppCompatActivity {

    private static final String TAG = "AddEditProduct"; // Tag for logging

    private TextInputEditText title, author, imageUrl, imageUrl2, imageUrl3, price, salePrice, rating, publisher, pubYear, pageCount, authorBio, description;
    private Spinner spinnerCategory; // Khai báo Spinner
    private Button saveButton;
    private FirebaseFirestore db;
    private String editingBookId = null;
    private Book currentBook = null; // Biến lưu sách hiện tại (dùng khi sửa)

    // Biến cho Spinner
    private List<Category> categoryList;
    private ArrayAdapter<String> categoryAdapter;
    private List<String> categoryNames;
    private String defaultCategoryId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_edit_product);
        Log.d(TAG, "onCreate started");

        // --- Toolbar Setup ---
        Toolbar toolbar = findViewById(R.id.toolbar_add_edit_product);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        // --- End Toolbar Setup ---

        db = FirebaseFirestore.getInstance();

        // Ánh xạ views
        title = findViewById(R.id.edit_text_title);
        author = findViewById(R.id.edit_text_author);
        imageUrl = findViewById(R.id.edit_text_image_url);
        imageUrl2 = findViewById(R.id.edit_text_image_url2);
        imageUrl3 = findViewById(R.id.edit_text_image_url3);
        spinnerCategory = findViewById(R.id.spinnerCategory); // Ánh xạ Spinner
        price = findViewById(R.id.edit_text_price);
        salePrice = findViewById(R.id.edit_text_sale_price);
        rating = findViewById(R.id.edit_text_rating);
        publisher = findViewById(R.id.edit_text_publisher);
        pubYear = findViewById(R.id.edit_text_publication_year);
        pageCount = findViewById(R.id.edit_text_page_count);
        authorBio = findViewById(R.id.edit_text_author_bio);
        description = findViewById(R.id.edit_text_description);
        saveButton = findViewById(R.id.button_save_product);
        Log.d(TAG, "Views mapped");

        // Khởi tạo Spinner
        categoryList = new ArrayList<>();
        categoryNames = new ArrayList<>();
        // Thêm mục mặc định vào đầu danh sách tên
        categoryNames.add("Chọn thể loại...");
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
        Log.d(TAG, "Spinner adapter initialized");

        // Lấy categoryId mặc định nếu thêm từ trang category
        if (getIntent().hasExtra("DEFAULT_CATEGORY_ID")) {
            defaultCategoryId = getIntent().getStringExtra("DEFAULT_CATEGORY_ID");
            Log.d(TAG, "Received default category ID: " + defaultCategoryId);
        }

        // Kiểm tra chế độ Sửa/Thêm
        if (getIntent().hasExtra("EDIT_BOOK_ID")) {
            editingBookId = getIntent().getStringExtra("EDIT_BOOK_ID");
            Log.d(TAG, "Edit mode for book ID: " + editingBookId);
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Sửa sản phẩm");
            loadBookData(); // Tải dữ liệu sách (sẽ gọi loadCategories sau)
        } else {
            Log.d(TAG, "Add mode");
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Thêm sản phẩm mới");
            loadCategories(); // Tải category cho spinner khi thêm mới
        }

        saveButton.setOnClickListener(v -> saveDataToFirestore());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadCategories() {
        Log.d(TAG, "Loading categories...");
        db.collection("categories").orderBy("name").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        categoryList.clear();
                        categoryNames.clear();
                        categoryNames.add("Chọn thể loại..."); // Luôn có mục mặc định
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Category category = document.toObject(Category.class);
                            category.setCategoryId(document.getId());
                            categoryList.add(category);
                            categoryNames.add(category.getName());
                        }
                        categoryAdapter.notifyDataSetChanged();
                        Log.d(TAG, "Categories loaded successfully: " + categoryNames.size());

                        // Chọn mục trong spinner nếu đang sửa hoặc thêm từ category
                        if (currentBook != null && currentBook.getCategoryId() != null) {
                            Log.d(TAG, "Setting spinner for editing book with category ID: " + currentBook.getCategoryId());
                            setSpinnerToCategory(currentBook.getCategoryId());
                        } else if (defaultCategoryId != null) {
                            Log.d(TAG, "Setting spinner for default category ID: " + defaultCategoryId);
                            setSpinnerToCategory(defaultCategoryId);
                        } else {
                            Log.d(TAG, "Setting spinner to default position 0");
                            spinnerCategory.setSelection(0);
                        }
                    } else {
                        Log.e(TAG, "Error loading categories: ", task.getException());
                        Toast.makeText(this, "Lỗi tải thể loại", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Hàm chọn mục trong Spinner dựa trên Category ID
    private void setSpinnerToCategory(String categoryIdToSelect) {
        if (categoryIdToSelect == null) {
            spinnerCategory.setSelection(0);
            return;
        }
        // Duyệt qua categoryList (không phải categoryNames) để tìm ID
        for (int i = 0; i < categoryList.size(); i++) {
            if (categoryIdToSelect.equals(categoryList.get(i).getCategoryId())) {
                // Vị trí trong Spinner = vị trí trong list + 1 (do có mục "Chọn...")
                spinnerCategory.setSelection(i + 1);
                Log.d(TAG, "Spinner set to position " + (i+1) + " for category ID: " + categoryIdToSelect);
                return;
            }
        }
        Log.w(TAG, "Category ID " + categoryIdToSelect + " not found in list, setting spinner to 0");
        spinnerCategory.setSelection(0); // Chọn mặc định nếu không tìm thấy
    }

    private void loadBookData() {
        Log.d(TAG, "Loading book data for ID: " + editingBookId);
        db.collection("books").document(editingBookId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Log.d(TAG, "Book document found");
                currentBook = documentSnapshot.toObject(Book.class); // Lưu sách hiện tại
                if (currentBook != null) {
                    title.setText(currentBook.getTitle());
                    author.setText(currentBook.getAuthor());
                    imageUrl.setText(currentBook.getImageUrl());
                    imageUrl2.setText(currentBook.getImageUrl2());
                    imageUrl3.setText(currentBook.getImageUrl3());
                    price.setText(String.valueOf(currentBook.getPrice()));
                    salePrice.setText(String.valueOf(currentBook.getSalePrice()));
                    rating.setText(String.valueOf(currentBook.getRating()));
                    publisher.setText(currentBook.getPublisher());
                    pubYear.setText(String.valueOf(currentBook.getPublicationYear()));
                    pageCount.setText(String.valueOf(currentBook.getPageCount()));
                    authorBio.setText(currentBook.getAuthorBio());
                    description.setText(currentBook.getDescription());

                    // Tải danh sách thể loại SAU KHI đã có thông tin sách
                    loadCategories();
                } else {
                    Log.e(TAG, "Failed to convert document to Book object");
                    Toast.makeText(this, "Lỗi đọc dữ liệu sách", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } else {
                Log.e(TAG, "Book document not found for ID: " + editingBookId);
                Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
                finish();
            }
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error loading book data: ", e);
            Toast.makeText(this, "Lỗi tải dữ liệu sách", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void saveDataToFirestore() {
        Log.d(TAG, "Attempting to save product...");
        String titleStr = title.getText().toString().trim();
        String authorStr = author.getText().toString().trim();
        String imgUrlStr = imageUrl.getText().toString().trim();
        String imgUrl2Str = imageUrl2.getText().toString().trim();
        String imgUrl3Str = imageUrl3.getText().toString().trim();
        String priceStr = price.getText().toString().trim();
        String salePriceStr = salePrice.getText().toString().trim();
        String ratingStr = rating.getText().toString().trim();
        String publisherStr = publisher.getText().toString().trim();
        String pubYearStr = pubYear.getText().toString().trim();
        String pageCountStr = pageCount.getText().toString().trim();
        String authorBioStr = authorBio.getText().toString().trim();
        String descriptionStr = description.getText().toString().trim();

        // Kiểm tra trường bắt buộc
        if (TextUtils.isEmpty(titleStr) || TextUtils.isEmpty(imgUrlStr) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(salePriceStr)) {
            Toast.makeText(this, "Vui lòng nhập đủ Tên sách, URL ảnh 1, Giá gốc, Giá bán", Toast.LENGTH_LONG).show();
            return;
        }

        // Lấy categoryId từ Spinner
        int selectedCategoryPosition = spinnerCategory.getSelectedItemPosition();
        String selectedCategoryId = null;
        // Kiểm tra vị trí hợp lệ (lớn hơn 0 và nhỏ hơn hoặc bằng size của categoryList)
        if (selectedCategoryPosition > 0 && selectedCategoryPosition <= categoryList.size()) {
            // Vị trí trong list = vị trí spinner - 1
            selectedCategoryId = categoryList.get(selectedCategoryPosition - 1).getCategoryId();
            Log.d(TAG, "Selected category ID: " + selectedCategoryId);
        }

        if (selectedCategoryId == null) {
            Log.w(TAG, "No category selected");
            Toast.makeText(this, "Vui lòng chọn thể loại", Toast.LENGTH_SHORT).show();
            return;
        }

        // Chuyển đổi số và xử lý lỗi
        long priceLong, salePriceLong, pubYearLong, pageCountLong;
        double ratingDouble;
        try {
            priceLong = Long.parseLong(priceStr);
            salePriceLong = Long.parseLong(salePriceStr);
            pubYearLong = TextUtils.isEmpty(pubYearStr) ? 0 : Long.parseLong(pubYearStr);
            pageCountLong = TextUtils.isEmpty(pageCountStr) ? 0 : Long.parseLong(pageCountStr);
            ratingDouble = TextUtils.isEmpty(ratingStr) ? 0.0 : Double.parseDouble(ratingStr);
        } catch (NumberFormatException e) {
            Log.e(TAG, "Number format exception: ", e);
            Toast.makeText(this, "Lỗi định dạng số ở Giá, Năm, Số trang hoặc Đánh giá", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> product = new HashMap<>();
        product.put("title", titleStr);
        product.put("author", authorStr);
        product.put("imageUrl", imgUrlStr);
        product.put("imageUrl2", imgUrl2Str);
        product.put("imageUrl3", imgUrl3Str);
        product.put("categoryId", selectedCategoryId); // Lưu categoryId
        product.put("price", priceLong);
        product.put("salePrice", salePriceLong);
        product.put("rating", ratingDouble);
        product.put("publisher", publisherStr);
        product.put("publicationYear", pubYearLong);
        product.put("pageCount", pageCountLong);
        product.put("authorBio", authorBioStr);
        product.put("description", descriptionStr);
        // Có thể thêm timestamp ngày thêm/sửa ở đây
        // product.put("lastUpdated", FieldValue.serverTimestamp());

        if (editingBookId != null) { // Chế độ Sửa
            Log.d(TAG, "Saving updates for book ID: " + editingBookId);
            db.collection("books").document(editingBookId).set(product) // Dùng set để ghi đè
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Book updated successfully");
                        Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error updating book: ", e);
                        Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else { // Chế độ Thêm mới
            Log.d(TAG, "Adding new book");
            db.collection("books").add(product)
                    .addOnSuccessListener(documentReference -> {
                        Log.d(TAG, "New book added successfully with ID: " + documentReference.getId());
                        Toast.makeText(this, "Thêm sản phẩm thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error adding new book: ", e);
                        Toast.makeText(this, "Lỗi thêm mới: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }
}