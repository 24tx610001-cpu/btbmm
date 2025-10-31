package com.example.btbmm;

import com.google.firebase.firestore.Exclude;

public class Category {
    @Exclude
    private String categoryId;
    private String name;

    public Category() {}

    public Category(String name) { this.name = name; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public String getName() { return name; }
}