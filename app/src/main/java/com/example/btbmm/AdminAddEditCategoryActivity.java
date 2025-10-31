package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminAddEditCategoryActivity extends AppCompatActivity {

    private TextInputEditText editTextCategoryName;
    private Button buttonSaveCategory;
    private FirebaseFirestore db;
    private String editingCategoryId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_edit_category);

        Toolbar toolbar = findViewById(R.id.toolbar_add_edit_category);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }

        db = FirebaseFirestore.getInstance();
        editTextCategoryName = findViewById(R.id.editTextCategoryName);
        buttonSaveCategory = findViewById(R.id.buttonSaveCategory);

        if (getIntent().hasExtra("EDIT_CATEGORY_ID")) {
            editingCategoryId = getIntent().getStringExtra("EDIT_CATEGORY_ID");
            if(getSupportActionBar() != null) getSupportActionBar().setTitle("Sửa Thể loại");
            buttonSaveCategory.setText("Cập nhật Thể loại");
            loadCategoryData();
        } else {
            if(getSupportActionBar() != null) getSupportActionBar().setTitle("Thêm Thể loại mới");
        }

        buttonSaveCategory.setOnClickListener(v -> saveCategory());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadCategoryData() {
        db.collection("categories").document(editingCategoryId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Category category = documentSnapshot.toObject(Category.class);
                        if (category != null) {
                            editTextCategoryName.setText(category.getName());
                        }
                    }
                });
    }

    private void saveCategory() {
        String name = editTextCategoryName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Tên thể loại không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        Category category = new Category(name);

        if (editingCategoryId != null) { // Sửa
            db.collection("categories").document(editingCategoryId).set(category)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Cập nhật thể loại thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    });
        } else { // Thêm mới
            db.collection("categories").add(category)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Thêm thể loại thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    });
        }
    }
}