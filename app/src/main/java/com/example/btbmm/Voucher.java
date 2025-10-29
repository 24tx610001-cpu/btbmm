package com.example.btbmm;

import java.util.Date;

public class Voucher {
    private String code;
    private long discountPercentage;
    private Date expiryDate; // Thêm trường ngày hết hạn

    public Voucher() {}

    public Voucher(String code, long discountPercentage, Date expiryDate) {
        this.code = code;
        this.discountPercentage = discountPercentage;
        this.expiryDate = expiryDate;
    }

    public String getCode() { return code; }
    public long getDiscountPercentage() { return discountPercentage; }
    public Date getExpiryDate() { return expiryDate; } // Thêm getter
}