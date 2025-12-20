package com.example.a52300005_52300286.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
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
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class CustomerElectricityActivity extends AppCompatActivity {

    TextView tvDebitCard, tvBalance;
    Spinner spProvider;
    EditText edtAmount;
    Button btnContinue;
    ImageView btnBack;

    AccountViewModel accountViewModel;
    User user;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_bill_payment);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        loadAccountInfo();
        setupProviders();
        setupActions();
    }

    private void initViews() {
        tvDebitCard = findViewById(R.id.tvDebitCard);
        tvBalance = findViewById(R.id.tvBalance);
        spProvider = findViewById(R.id.spProvider);
        edtAmount = findViewById(R.id.edtAmount);
        btnContinue = findViewById(R.id.btnContinue);
        btnBack = findViewById(R.id.btnBack);
    }

    private void loadAccountInfo() {
        user = SessionManager.getInstance().getUser();
        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        accountViewModel.getAccounts().observe(this, accounts -> {
            Account checking = accountViewModel.getCheckingAccount();
            if (checking != null) {
                tvDebitCard.setText("Debit card " + maskAccount(checking.getAccountId()));
                tvBalance.setText(formatMoney(checking.getBalance()) + " VND");
            }
        });
    }

    private void setupProviders() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList("EVN Hanoi", "EVN HCMC", "EVN Central")
        );
        spProvider.setAdapter(adapter);
    }

    private void setupActions() {
        btnBack.setOnClickListener(v -> finish());

        btnContinue.setOnClickListener(v -> processElectricityPayment());
    }

    private void processElectricityPayment() {

        String amountStr = edtAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        long amount = Long.parseLong(amountStr);
        Account checking = accountViewModel.getCheckingAccount();

        if (checking == null) return;

        if (checking.getBalance() < amount) {
            new AlertDialog.Builder(this)
                    .setTitle("Invalid")
                    .setMessage("Your balance is insufficient.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        long balanceAfter = checking.getBalance() - amount;

        Map<String, Object> data = new HashMap<>();
        data.put("accountNumber", checking.getAccountId());
        data.put("amount", amount);
        data.put("balanceAfter", balanceAfter);
        data.put("content", "ELECTRICITY BILL PAYMENT");
        data.put("counterAccount", spProvider.getSelectedItem().toString());
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("direction", "OUT");
        data.put("receiverExists", true);
        data.put("status", "SUCCESS");
        data.put("type", "ELECTRICITY");
        data.put("uid", user.getUid());

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("transactions")
                .add(data)
                .addOnSuccessListener(doc -> {
                    db.collection("accounts")
                            .document(checking.getAccountId())
                            .update("balance", balanceAfter)
                            .addOnSuccessListener(v -> showSuccess())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Balance update failed", Toast.LENGTH_SHORT).show()
                            );
                });
    }

    private void showSuccess() {
        new AlertDialog.Builder(this)
                .setTitle("Success")
                .setMessage("Electricity bill payment is successful.")
                .setPositiveButton("OK", (d, w) -> {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .show();
    }

    private String maskAccount(String acc) {
        return acc.substring(0, 6) + "******" + acc.substring(acc.length() - 2);
    }

    private String formatMoney(long value) {
        return String.format("%,d", value);
    }
}
