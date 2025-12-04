package com.example.a52300005_52300286.models;

public class User {
    private String uid;
    private String fullName;
    private String phone;
    private String email; // email FirebaseAuth
    private String role;
    public String address;
    public String CCCD;

    public User() {}

    public User(String uid, String fullName, String phone, String email, String address, String CCCD, String role) {
        this.uid = uid;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.CCCD = CCCD;
        this.address = address;
        this.role = role;
    }

    // getter và setter
    public String getUid() { return uid; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getCCCD() { return CCCD; }
    public String getAddress() { return address; }

    public String getRole() { return role; }
}
