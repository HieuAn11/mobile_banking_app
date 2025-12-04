package com.example.a52300005_52300286.repository;

import com.example.a52300005_52300286.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserRepository {

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private FirebaseAuth auth = FirebaseAuth.getInstance();

    public void login(String phone, String password, OnLoginResultListener listener) {
        // Tìm email từ số điện thoại
        db.collection("users")
                .whereEqualTo("phone", phone)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                        String email = doc.getString("email");
                        String role = doc.getString("role");
                        String fullName = doc.getString("fullName");
                        String uid = doc.getId();
                        String address = doc.getString("address");
                        String cccd = doc.getString("CCCD");


                        // Đăng nhập FirebaseAuth
                        auth.signInWithEmailAndPassword(phone + "@coralbank.com", password)
                                .addOnSuccessListener(authResult -> {
                                    User user = new User(uid, fullName, phone, email, address, cccd, role);
                                    listener.onSuccess(user);
                                })
                                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
                    } else {
                        listener.onFailure("Unregistered users");
                    }
                })
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public interface OnLoginResultListener {
        void onSuccess(User user);
        void onFailure(String message);
    }
}
