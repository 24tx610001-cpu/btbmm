package com.example.btbmm;

import com.google.firebase.firestore.Exclude;

public class Address {
    @Exclude
    private String addressId;
    private String name;
    private String phone;
    private String address;

    public Address() {}

    public String getAddressId() { return addressId; }
    public void setAddressId(String addressId) { this.addressId = addressId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
}