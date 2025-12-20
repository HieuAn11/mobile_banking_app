package com.example.a52300005_52300286.activity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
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
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerFlightTicketActivity extends AppCompatActivity {

    // UI
    TextView tvTitle, tvDebitCard, tvBalance, edtAmount, tvDate;
    Spinner spProvider, spFrom, spTo;
    Button btnContinue;
    ImageView btnBack;

    // Data
    AccountViewModel accountViewModel;
    User user;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_transport_tickets);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initViews();
        setupHeader();
        loadAccountInfo();
        setupProviders();
        setupLocations();
        setupActions();
        setupDatePicker();
    }

    // ================= INIT =================

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        tvDebitCard = findViewById(R.id.tvDebitCard);
        tvBalance = findViewById(R.id.tvBalance);
        edtAmount = findViewById(R.id.edtAmount);
        tvDate = findViewById(R.id.tvDate);

        spProvider = findViewById(R.id.spProvider);
        spFrom = findViewById(R.id.spFrom);
        spTo = findViewById(R.id.spTo);

        btnContinue = findViewById(R.id.btnContinue);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupHeader() {
        tvTitle.setText("Flight Ticket");
        btnBack.setOnClickListener(v -> finish());
    }

    // ================= ACCOUNT =================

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

    // ================= PROVIDERS =================

    private void setupProviders() {
        List<String> providers = Arrays.asList(
                "Vietnam Airlines",
                "VietJet Air",
                "Bamboo Airways"
        );

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                providers
        );
        spProvider.setAdapter(adapter);
    }

    // ================= LOCATIONS =================

    private void setupLocations() {
        List<String> cities = Arrays.asList(
                "Hanoi",
                "Ho Chi Minh City",
                "Da Nang"
        );

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                cities
        );

        spFrom.setAdapter(cityAdapter);
        spTo.setAdapter(cityAdapter);

        AdapterView.OnItemSelectedListener routeListener =
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                        calculateFlightPrice();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                };

        spFrom.setOnItemSelectedListener(routeListener);
        spTo.setOnItemSelectedListener(routeListener);
    }

    // ================= PRICE LOGIC =================

    private void calculateFlightPrice() {

        String from = spFrom.getSelectedItem().toString();
        String to = spTo.getSelectedItem().toString();

        if (from.equals(to)) {
            edtAmount.setText("");
            return;
        }

        long price;

        if (from.equals("Hanoi") && to.equals("Ho Chi Minh City")) {
            price = 2_500_000;
        } else if (from.equals("Ho Chi Minh City") && to.equals("Hanoi")) {
            price = 2_500_000;
        } else if (from.equals("Hanoi") && to.equals("Da Nang")) {
            price = 2_100_000;
        } else if (from.equals("Da Nang") && to.equals("Hanoi")) {
            price = 2_100_000;
        } else if (from.equals("Ho Chi Minh City") && to.equals("Da Nang")) {
            price = 2_200_000;
        } else if (from.equals("Da Nang") && to.equals("Ho Chi Minh City")) {
            price = 2_200_000;
        } else {
            price = 1_000_000;
        }

        edtAmount.setText(String.valueOf(price));
    }

    // ================= ACTIONS =================

    private void setupActions() {
        btnContinue.setOnClickListener(v -> submitFlightTicket());
    }

    private void submitFlightTicket() {

        String amountStr = edtAmount.getText().toString().trim();
        Account checking = accountViewModel.getCheckingAccount();

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please select route", Toast.LENGTH_SHORT).show();
            return;
        }

        if (checking == null) return;

        long amount = Long.parseLong(amountStr);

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
        data.put(
                "content",
                "FLIGHT TICKET: " +
                        spFrom.getSelectedItem() + " → " +
                        spTo.getSelectedItem()
        );
        data.put("counterAccount", spProvider.getSelectedItem().toString());
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("direction", "OUT");
        data.put("receiverExists", true);
        data.put("status", "SUCCESS");
        data.put("type", "FLIGHT");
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

    // ================= UI HELPERS =================

    private void showSuccess() {
        new AlertDialog.Builder(this)
                .setTitle("Success")
                .setMessage("Flight ticket purchase is successful.")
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

    private void setupDatePicker() {
        tvDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, y, m, d) -> {
                        String date = d + "/" + (m + 1) + "/" + y;
                        tvDate.setText(date);
                    },
                    year, month, day
            );

            dialog.show();
        });
    }
}
