package com.example.a52300005_52300286.models;

public class User {
    private String uid;
    private String fullName;
    private String phone;
    private String email;
    private String role;
    private String address;
    private String citizenID;

    public User() {}

    public User(String uid, String fullName, String phone, String email, String address, String CCCD, String role) {
        this.uid = uid;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.citizenID = CCCD;
        this.role = role;
    }

    // --- GETTERS ---
    public String getUid() {
        return uid;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getAddress() {
        return address;
    }

    public String getCitizenID() {
        return citizenID;
    }

    // --- SETTERS ---
    public void setUid(String uid) {
        this.uid = uid;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCitizenID(String CCCD) {
        this.citizenID = CCCD;
    }
}
