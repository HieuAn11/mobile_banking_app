package com.example.a52300005_52300286.models;

public class Movie {

    private String title;
    private String duration;
    private String genre;
    private String poster;

    public Movie() {
        // Required for Firestore
    }

    public String getTitle() {
        return title;
    }

    public String getDuration() {
        return duration;
    }

    public String getGenre() {
        return genre;
    }

    public String getPoster() {
        return poster;
    }
}
