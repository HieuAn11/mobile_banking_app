package com.example.a52300005_52300286.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a52300005_52300286.models.User;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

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
                    String cccd = doc.getString("citizenID");

                    // Email giả dùng để login Auth
                    String authEmail = phone + "@coralbank.com";

                    // Bước 2: Đăng nhập FirebaseAuth
                    auth.signInWithEmailAndPassword(authEmail, password)
                            .addOnSuccessListener(authResult -> {
                                // Tạo User object để trả về ViewModel
                                User user = new User(uid, fullName, phone, email, cccd, role);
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

    // Load tất cả user từ Firestore
    public void getAllUsers(MutableLiveData<List<User>> userLiveData) {
        db.collection("users")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<User> users = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        User user = doc.toObject(User.class);
                        user.setUid(doc.getId()); // dùng document ID làm UID
                        if (!"bankofficer".equals(user.getRole())) {
                            users.add(user);
                        }
                    }
                    userLiveData.setValue(users);
                })
                .addOnFailureListener(e -> {
                    // Trả về list rỗng nếu có lỗi
                    userLiveData.setValue(new ArrayList<>());
                });
    }

    // Re-authenticate và đổi mật khẩu
    public LiveData<Boolean> changePassword(String oldPassword, String newPassword) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.getPhoneNumber() == null) {
            result.setValue(false);
            return result;
        }

        String authEmail = user.getPhoneNumber() + "@coralbank.com";

        AuthCredential credential =
                EmailAuthProvider.getCredential(authEmail, oldPassword);

        // Bước 1: Re-authenticate
        user.reauthenticate(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                        // Bước 2: Đổi mật khẩu
                        user.updatePassword(newPassword)
                                .addOnCompleteListener(updateTask -> {
                                    result.setValue(updateTask.isSuccessful());
                                });

                    } else {
                        // Sai mật khẩu cũ
                        result.setValue(false);
                    }
                });

        return result;
    }
}
