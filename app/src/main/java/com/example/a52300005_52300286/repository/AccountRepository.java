package com.example.a52300005_52300286.repository;

import androidx.annotation.NonNull;
import com.example.a52300005_52300286.models.Account;
import com.example.a52300005_52300286.models.CheckingAccount;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AccountRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface AccountCallback {
        void onSuccess(List<Account> accounts);
        void onFailure(String error);
    }

    public void loadAccountsByUserId(String userId, AccountCallback callback) {
        db.collection("accounts")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Account> accounts = new ArrayList<>();
                        for (var doc : task.getResult()) {
                            String accountId = doc.getString("accountId");
                            String type = doc.getString("type");
                            String status = doc.getString("status");
                            long balance = doc.getLong("balance") != null ? doc.getLong("balance") : 0;

                            if ("CHECKING".equalsIgnoreCase(type)) {
                                accounts.add(new CheckingAccount(accountId, userId, status, doc.getDate("openDate"), balance));
                            }
                            // Có thể thêm SavingsAccount, CreditAccount, v.v...
                        }
                        callback.onSuccess(accounts);
                    } else {
                        callback.onFailure(task.getException() != null ? task.getException().getMessage() : "Unknown error");
                    }
                });
    }
    public void updateSavingRate(double newRate, RateCallback callback) {
        //  Cập nhật settings
        db.collection("settings")
                .document("saving_rate")
                .update("regular", newRate)
                .addOnSuccessListener(v -> {
                    // Sau khi update thành công, update tất cả SavingAccount
                    db.collection("accounts")
                            .whereEqualTo("type", "SAVING")
                            .get()
                            .addOnSuccessListener(querySnapshot -> {
                                WriteBatch batch = db.batch();

                                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                                    batch.update(doc.getReference(), "profitableRate", newRate);
                                }

                                batch.commit()
                                        .addOnSuccessListener(batchResult -> callback.onSuccess(newRate))
                                        .addOnFailureListener(batchError -> callback.onFailure(batchError.getMessage()));
                            })
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }


    public void loadSavingRate(RateCallback callback) {
        db.collection("settings")
                .document("saving_rate")
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Double rate = doc.getDouble("regular");
                        callback.onSuccess(rate != null ? rate : 0);
                    } else {
                        callback.onFailure("Rate config not found");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }
    public interface RateCallback {
        void onSuccess(double rate);
        void onFailure(String error);
    }


}
