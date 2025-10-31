package com.example.btbmm;

import com.google.firebase.firestore.Exclude;
import java.util.Date;

public class Book {
    @Exclude
    private String bookId;

    private String title;
    private String author;
    private String imageUrl;
    private String imageUrl2;
    private String imageUrl3;
    private String description;
    private String publisher;
    private String authorBio;
    private String categoryId; // <-- Đảm bảo bạn có trường này
    private double rating;
    private long price;
    private long salePrice;
    private long publicationYear;
    private long pageCount;
    // private Date addedDate;

    public Book() {}

    // Getters and Setters
    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getImageUrl() { return imageUrl; }
    public String getImageUrl2() { return imageUrl2; }
    public String getImageUrl3() { return imageUrl3; }
    public String getDescription() { return description; }
    public String getPublisher() { return publisher; }
    public String getAuthorBio() { return authorBio; }
    public String getCategoryId() { return categoryId; } // <-- Đảm bảo bạn có hàm này
    public double getRating() { return rating; }
    public long getPrice() { return price; }
    public long getSalePrice() { return salePrice; }
    public long getPublicationYear() { return publicationYear; }
    public long getPageCount() { return pageCount; }
    // public Date getAddedDate() { return addedDate; }
}