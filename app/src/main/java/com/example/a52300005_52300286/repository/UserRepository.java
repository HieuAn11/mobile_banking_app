package com.example.a52300005_52300286.repository;

import androidx.lifecycle.LiveData;

import com.example.a52300005_52300286.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserRepository {

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private FirebaseAuth auth = FirebaseAuth.getInstance();

    public void login(String phone, String password, OnLoginResultListener listener) {
        // Bước 1: tìm user theo số điện thoại trong Firestore
        db.collection("users")
                .whereEqualTo("phone", phone)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        listener.onFailure("Unregistered users");
                        return;
                    }

                    DocumentSnapshot doc = querySnapshot.getDocuments().get(0);

                    String uid = doc.getId();
                    String email = doc.getString("email");
                    String role = doc.getString("role");
                    String fullName = doc.getString("fullName");
                    String address = doc.getString("address");
                    String cccd = doc.getString("citizenID");

                    // Email giả dùng để login Auth
                    String authEmail = phone + "@coralbank.com";

                    // Bước 2: Đăng nhập FirebaseAuth
                    auth.signInWithEmailAndPassword(authEmail, password)
                            .addOnSuccessListener(authResult -> {
                                // Tạo User object để trả về ViewModel
                                User user = new User(uid, fullName, phone, email, address, cccd, role);
                                listener.onSuccess(user);
                            })
                            .addOnFailureListener(e -> {
                                // Nếu Firebase báo sai mật khẩu
                                if (e.getMessage() != null && e.getMessage().contains("password")) {
                                    listener.onFailure("Wrong password");
                                } else {
                                    listener.onFailure("Login failed: " + e.getMessage());
                                }
                            });

                })
                .addOnFailureListener(e -> listener.onFailure("Error: " + e.getMessage()));
    }


    public interface OnLoginResultListener {
        void onSuccess(User user);
        void onFailure(String message);
    }
}
