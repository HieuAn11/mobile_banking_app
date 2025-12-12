package com.example.a52300005_52300286.models;

import java.io.Serializable;

public class User implements Serializable {
    // --- Basic Info ---
    private String uid;
    private String fullName;
    private String phone;
    private String email;
    private String role;         // e.g., customer, bankofficer
    private String citizenID;


    // --- Constructors ---
    public User() {}

    public User(String uid, String fullName, String phone, String email,
                String citizenID, String role) {
        this.uid = uid;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.citizenID = citizenID;
        this.role = role;
    }

    // --- Getters ---
    public String getUid() { return uid; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getCitizenID() { return citizenID; }

    // --- Setters ---
    public void setUid(String uid) { this.uid = uid; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(String role) { this.role = role; }
    public void setCitizenID(String citizenID) { this.citizenID = citizenID; }

}
