package com.example.btbmm;

import java.util.Date;

public class Review {
    private String userId;
    private double rating;
    private String comment;
    private Date timestamp;

    public Review() {}

    public String getUserId() { return userId; }
    public double getRating() { return rating; }
    public String getComment() { return comment; }
    public Date getTimestamp() { return timestamp; }
}