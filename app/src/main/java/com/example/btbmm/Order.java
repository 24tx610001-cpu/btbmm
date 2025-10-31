package com.example.btbmm;

import com.google.firebase.firestore.Exclude;
import java.util.Date;
import java.util.List;

public class Order {
    @Exclude
    private String orderId;

    private String userId;
    private Date orderDate;
    private long totalAmount;
    private String shippingAddress;
    private List<CartItem> items;
    private String status;
    private long subtotal;
    private long discountAmount;
    private String voucherCode;
    private boolean reviewed = false; // Added for user review tracking
    private String failureReason; // Added for admin order management

    public Order() {}

    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getUserId() { return userId; }
    public Date getOrderDate() { return orderDate; }
    public long getTotalAmount() { return totalAmount; }
    public String getShippingAddress() { return shippingAddress; }
    public List<CartItem> getItems() { return items; }
    public String getStatus() { return status; }
    public long getSubtotal() { return subtotal; }
    public long getDiscountAmount() { return discountAmount; }
    public String getVoucherCode() { return voucherCode; }
    public boolean isReviewed() { return reviewed; }
    public String getFailureReason() { return failureReason; }
}