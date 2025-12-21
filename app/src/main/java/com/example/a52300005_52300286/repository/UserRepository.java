package com.example.a52300005_52300286.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserInfo;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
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

        Log.e("PROVIDER_CHECK", "START");

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Log.e("PROVIDER_CHECK", "USER = NULL");
        } else {
            Log.e("PROVIDER_CHECK", "UID = " + user.getUid());

            for (UserInfo info : user.getProviderData()) {
                Log.e("PROVIDER_CHECK",
                        "provider=" + info.getProviderId()
                                + " | email=" + info.getEmail()
                                + " | phone=" + info.getPhoneNumber());
            }
        }
        if (user == null) {
            result.setValue(false);
            return result;
        }

        String phone = SessionManager.getInstance().getUser().getPhone();

        String authEmail = phone + "@coralbank.com";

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

    public void updateEmail(String newEmail, String uid, OnEmailChangeListener listener) {

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .update("email", newEmail)
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public interface OnEmailChangeListener {
        void onSuccess();
        void onFailure(String message);
    }


    public interface PinCallback {
        void onResult(boolean success, String message);
    }

    // Kiểm tra PIN trên Firestore
    public void checkAndUpdatePin(String uid, String oldPin, String newPin, PinCallback callback) {
        db.collection("users").document(uid).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot doc = task.getResult();
                        if (doc.exists()) {
                            String storedPinHash = doc.getString("pinHash");
                            String oldPinHash = oldPin;

                            if (!oldPinHash.equals(storedPinHash)) {
                                callback.onResult(false, "Old PIN is incorrect");
                                return;
                            }

                            // Lưu PIN mới (hash)
                            String newPinHash = newPin;
                            db.collection("users").document(uid)
                                    .update("pinHash", newPinHash)
                                    .addOnCompleteListener(updateTask -> {
                                        if (updateTask.isSuccessful()) {
                                            callback.onResult(true, "PIN changed successfully");
                                        } else {
                                            callback.onResult(false, "Failed to update PIN");
                                        }
                                    });

                        } else {
                            callback.onResult(false, "User not found");
                        }
                    } else {
                        callback.onResult(false, "Failed to read Firestore");
                    }
                });
    }

    public void checkPin(String uid, String inputPin, PinCallback callback) {
        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        callback.onResult(false, "User not found");
                        return;
                    }

                    String storedPinHash = doc.getString("pinHash");

                    if (storedPinHash == null) {
                        callback.onResult(false, "PIN not set");
                        return;
                    }

                    if (inputPin.equals(storedPinHash)) {
                        callback.onResult(true, "PIN correct");
                    } else {
                        callback.onResult(false, "PIN incorrect");
                    }
                })
                .addOnFailureListener(e ->
                        callback.onResult(false, "Firestore error")
                );
    }

    // Hàm hash PIN bằng SHA-256
    private String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(pin.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return pin; // fallback (không nên dùng trong production)
        }
    }

}
