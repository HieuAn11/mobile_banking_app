package com.example.a52300005_52300286.models;

public class Hotel {

    private String name;
    private String image;
    private long basePrice;

    public Hotel() {} // Firestore needs this

    public String getName() {
        return name;
    }

    public String getImage() {
        return image;
    }

    public long getBasePrice() {
        return basePrice;
    }
}
