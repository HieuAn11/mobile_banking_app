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
    public void updateSavingRateForAll(
            double newRate,
            Runnable onSuccess,
            Consumer<String> onError
    ) {
        db.collection("accounts")
                .whereEqualTo("type", "SAVING")
                .get()
                .addOnSuccessListener(query -> {

                    WriteBatch batch = db.batch();

                    for (DocumentSnapshot doc : query.getDocuments()) {
                        batch.update(
                                doc.getReference(),
                                "profitableRate",
                                newRate
                        );
                    }

                    batch.commit()
                            .addOnSuccessListener(v -> onSuccess.run())
                            .addOnFailureListener(e ->
                                    onError.accept("Update failed"));
                })
                .addOnFailureListener(e ->
                        onError.accept("Load accounts failed"));
    }

}
