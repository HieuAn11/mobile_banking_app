package com.example.a52300005_52300286.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.Account;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.AccountViewModel;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Map;

public class CustomerTopupDetailsActivity extends AppCompatActivity {
    TextView tvDebitCard, tvBalance;
    EditText edtPhoneNumber;
    Button btnContinue;

    AccountViewModel accountViewModel;
    User user;

    long selectedAmount = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_topup_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initViews();
        initSessionAndAccount();
        setupAmountButtons();
        setupContinue();
        setupBack();
    }

    private void initViews() {
        tvDebitCard = findViewById(R.id.tvDebitCard);
        tvBalance = findViewById(R.id.tvBalance);
        edtPhoneNumber = findViewById(R.id.edtPhoneNumber);
        btnContinue = findViewById(R.id.btnContinue);
    }

    private void initSessionAndAccount() {
        SessionManager sessionManager = SessionManager.getInstance();
        user = sessionManager.getUser();

        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        accountViewModel.getAccounts().observe(this, accounts -> {
            Account checking = accountViewModel.getCheckingAccount();
            if (checking != null) {
                tvDebitCard.setText("Debit card " + maskCardNumber(checking.getAccountId()));
                tvBalance.setText(formatBalance(checking.getBalance()) + " VND");
            }
        });
    }

    private void setupAmountButtons() {
        int[] btnIds = {
                R.id.btn10000, R.id.btn20000, R.id.btn30000,
                R.id.btn50000, R.id.btn100000, R.id.btn200000,
                R.id.btn300000, R.id.btn500000
        };

        for (int id : btnIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> {
                resetButtons(btnIds);
                btn.setBackgroundTintList(getColorStateList(R.color.coral));

                String raw = btn.getText().toString().replaceAll("[^0-9]", "");
                selectedAmount = Long.parseLong(raw);
            });
        }
    }

    private void resetButtons(int[] ids) {
        for (int id : ids) {
            Button btn = findViewById(id);
            btn.setBackgroundTintList(getColorStateList(R.color.white));
        }
    }

    private void setupContinue() {
        btnContinue.setOnClickListener(v -> processTopup());
    }

    private void setupBack() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void processTopup() {
        if (selectedAmount == 0) {
            Toast.makeText(this, "Please select an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        Account checking = accountViewModel.getCheckingAccount();
        if (checking == null) {
            Toast.makeText(this, "No checking account found", Toast.LENGTH_SHORT).show();
            return;
        }

        submitTopup(checking);

        if (checking.getBalance() < selectedAmount) {
            new AlertDialog.Builder(this)
                    .setTitle("Insufficient balance")
                    .setMessage("Your balance is not enough for this top-up.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        // No real transaction — just simulate success
        showSuccessDialog();
    }

    private void showSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Success")
                .setMessage("The topup payment is successful.")
                .setCancelable(false)
                .setPositiveButton("OK", (dialog, which) -> {
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

    private String formatBalance(long balance) {
        return NumberFormat.getInstance().format(balance);
    }

    private String maskCardNumber(String accNumber) {
        if (accNumber.length() < 6) return accNumber;
        return accNumber.substring(0, 6) + "******" +
                accNumber.substring(accNumber.length() - 2);
    }

    //topup payment
    private void submitTopup(Account checking) {

        long balance = checking.getBalance();

        if (balance < selectedAmount) {
            new AlertDialog.Builder(this)
                    .setTitle("Invalid")
                    .setMessage("Your balance is insufficient for this transaction.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        long balanceAfter = balance - selectedAmount;

        Map<String, Object> data = new HashMap<>();
        data.put("accountNumber", checking.getAccountId());
        data.put("amount", selectedAmount);
        data.put("balanceAfter", balanceAfter);
        data.put("content", "MOBILE TOPUP");
        data.put(
                "counterAccount",
                edtPhoneNumber.getText().toString().trim().isEmpty()
                        ? "OWN_MOBILE"
                        : edtPhoneNumber.getText().toString().trim()
        );
        data.put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        data.put("direction", "OUT");
        data.put("receiverExists", true);
        data.put("status", "SUCCESS");
        data.put("type", "TOPUP");
        data.put("uid", user.getUid());

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Save transaction (same as transfer)
        db.collection("transactions")
                .add(data)
                .addOnSuccessListener(doc -> {

                    // Update balance (same pattern)
                    db.collection("accounts")
                            .document(checking.getAccountId())
                            .update("balance", balanceAfter)
                            .addOnSuccessListener(v -> showSuccessDialog())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Balance update failed", Toast.LENGTH_SHORT).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Transaction failed", Toast.LENGTH_SHORT).show()
                );
    }

}
