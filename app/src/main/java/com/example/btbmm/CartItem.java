package com.example.btbmm;

public class CartItem {
    private String bookId, title, imageUrl;
    private long salePrice, quantity;

    public CartItem() {}

    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getImageUrl() { return imageUrl; }
    public long getSalePrice() { return salePrice; }
    public long getQuantity() { return quantity; }
}