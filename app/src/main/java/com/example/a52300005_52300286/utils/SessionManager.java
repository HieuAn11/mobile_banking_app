package com.example.a52300005_52300286.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.a52300005_52300286.models.User;

public class SessionManager {

    private static SessionManager instance;
    private User currentUser;
    private SharedPreferences prefs;
    private static final String PREF_NAME = "app_session";

    private SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Khởi tạo singleton với context
    public static SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    // Nếu đã khởi tạo trước đó, dùng getInstance() không cần context
    public static SessionManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("SessionManager chưa được khởi tạo, gọi getInstance(context) trước");
        }
        return instance;
    }

    public void setUser(User user) {
        this.currentUser = user;
    }

    public User getUser() {
        return currentUser;
    }

    public void clearSession() {
        currentUser = null;
    }

    // Lưu URI avatar local
    public void saveAvatarUri(String uri) {
        prefs.edit().putString("local_avatar_uri", uri).apply();
    }

    // Lấy URI avatar local
    public String getAvatarUri() {
        return prefs.getString("local_avatar_uri", null);
    }
}
