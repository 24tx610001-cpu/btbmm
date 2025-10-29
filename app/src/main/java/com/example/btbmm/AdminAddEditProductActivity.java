package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Import Toolbar
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AdminAddEditProductActivity extends AppCompatActivity {

    private TextInputEditText title, author, imageUrl, imageUrl2, imageUrl3, price, salePrice, rating, publisher, pubYear, pageCount, authorBio, description;
    private Button saveButton;
    private FirebaseFirestore db;
    private String editingBookId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_edit_product);

        // --- THIẾT LẬP TOOLBAR ---
        Toolbar toolbar = findViewById(R.id.toolbar_add_edit_product);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        // --- KẾT THÚC THIẾT LẬP TOOLBAR ---

        db = FirebaseFirestore.getInstance();

        // Ánh xạ views (dùng TextInputEditText)
        title = findViewById(R.id.edit_text_title);
        author = findViewById(R.id.edit_text_author);
        imageUrl = findViewById(R.id.edit_text_image_url);
        imageUrl2 = findViewById(R.id.edit_text_image_url2);
        imageUrl3 = findViewById(R.id.edit_text_image_url3);
        price = findViewById(R.id.edit_text_price);
        salePrice = findViewById(R.id.edit_text_sale_price);
        rating = findViewById(R.id.edit_text_rating);
        publisher = findViewById(R.id.edit_text_publisher);
        pubYear = findViewById(R.id.edit_text_publication_year);
        pageCount = findViewById(R.id.edit_text_page_count);
        authorBio = findViewById(R.id.edit_text_author_bio);
        description = findViewById(R.id.edit_text_description);
        saveButton = findViewById(R.id.button_save_product);

        if (getIntent().hasExtra("EDIT_BOOK_ID")) {
            editingBookId = getIntent().getStringExtra("EDIT_BOOK_ID");
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Sửa sản phẩm");
            loadBookData();
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Thêm sản phẩm mới");
        }

        saveButton.setOnClickListener(v -> saveDataToFirestore());
    }

    // --- THÊM HÀM XỬ LÝ NÚT QUAY LẠI ---
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    // --- KẾT THÚC HÀM XỬ LÝ ---

    private void loadBookData() {
        db.collection("books").document(editingBookId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Book book = documentSnapshot.toObject(Book.class);
                if (book != null) {
                    title.setText(book.getTitle());
                    author.setText(book.getAuthor());
                    imageUrl.setText(book.getImageUrl());
                    imageUrl2.setText(book.getImageUrl2());
                    imageUrl3.setText(book.getImageUrl3());
                    price.setText(String.valueOf(book.getPrice()));
                    salePrice.setText(String.valueOf(book.getSalePrice()));
                    rating.setText(String.valueOf(book.getRating()));
                    publisher.setText(book.getPublisher());
                    pubYear.setText(String.valueOf(book.getPublicationYear()));
                    pageCount.setText(String.valueOf(book.getPageCount()));
                    authorBio.setText(book.getAuthorBio());
                    description.setText(book.getDescription());
                }
            }
        });
    }

    private void saveDataToFirestore() {
        // --- Đảm bảo lấy text từ TextInputEditText ---
        String titleStr = title.getText().toString();
        String authorStr = author.getText().toString();
        String imgUrlStr = imageUrl.getText().toString();
        String imgUrl2Str = imageUrl2.getText().toString();
        String imgUrl3Str = imageUrl3.getText().toString();
        String priceStr = price.getText().toString();
        String salePriceStr = salePrice.getText().toString();
        String ratingStr = rating.getText().toString();
        String publisherStr = publisher.getText().toString();
        String pubYearStr = pubYear.getText().toString();
        String pageCountStr = pageCount.getText().toString();
        String authorBioStr = authorBio.getText().toString();
        String descriptionStr = description.getText().toString();

        // Kiểm tra các trường bắt buộc (có thể thêm các trường khác)
        if (TextUtils.isEmpty(titleStr) || TextUtils.isEmpty(imgUrlStr) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(salePriceStr)) {
            Toast.makeText(this, "Tên sách, URL ảnh 1, Giá gốc, Giá bán không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- Chuyển đổi dữ liệu và xử lý lỗi ---
        long priceLong, salePriceLong, pubYearLong, pageCountLong;
        double ratingDouble;
        try {
            priceLong = Long.parseLong(priceStr);
            salePriceLong = Long.parseLong(salePriceStr);
            pubYearLong = TextUtils.isEmpty(pubYearStr) ? 0 : Long.parseLong(pubYearStr); // Xử lý nếu trống
            pageCountLong = TextUtils.isEmpty(pageCountStr) ? 0 : Long.parseLong(pageCountStr);
            ratingDouble = TextUtils.isEmpty(ratingStr) ? 0.0 : Double.parseDouble(ratingStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Vui lòng nhập đúng định dạng số cho giá, năm, số trang, đánh giá", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> product = new HashMap<>();
        product.put("title", titleStr);
        product.put("author", authorStr);
        product.put("imageUrl", imgUrlStr);
        product.put("imageUrl2", imgUrl2Str);
        product.put("imageUrl3", imgUrl3Str);
        product.put("price", priceLong);
        product.put("salePrice", salePriceLong);
        product.put("rating", ratingDouble);
        product.put("publisher", publisherStr);
        product.put("publicationYear", pubYearLong);
        product.put("pageCount", pageCountLong);
        product.put("authorBio", authorBioStr);
        product.put("description", descriptionStr);

        if (editingBookId != null) { // Chế độ Sửa
            db.collection("books").document(editingBookId).set(product)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } else { // Chế độ Thêm mới
            db.collection("books").add(product)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Thêm sản phẩm thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi thêm mới: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}