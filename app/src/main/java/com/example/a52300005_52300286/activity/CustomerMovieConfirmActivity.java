package com.example.a52300005_52300286.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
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

import java.util.HashMap;
import java.util.Map;

public class CustomerMovieConfirmActivity extends AppCompatActivity {

    TextView tvName, tvMovie, tvTheater, tvDate, tvTime, tvSeat, tvAmount, tvBalance;
    Button btnConfirm;

    AccountViewModel accountViewModel;
    User user;
    Account checking;

    final long MOVIE_PRICE = 120_000;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_movie_confirm);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initViews();
        loadAccount();
        loadData();

        btnConfirm.setOnClickListener(v -> submitMovieTicket());
    }

    // ================= INIT =================

    private void initViews() {
        tvName = findViewById(R.id.tvName);
        tvMovie = findViewById(R.id.tvMovie);
        tvTheater = findViewById(R.id.tvTheater);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        tvSeat = findViewById(R.id.tvSeat);
        tvAmount = findViewById(R.id.tvAmount);
        tvBalance = findViewById(R.id.tvBalance);
        btnConfirm = findViewById(R.id.btnConfirm);
    }

    // ================= ACCOUNT =================

    private void loadAccount() {
        user = SessionManager.getInstance().getUser();
        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        accountViewModel.getAccounts().observe(this, accounts -> {
            checking = accountViewModel.getCheckingAccount();
            if (checking != null) {
                tvBalance.setText("Balance: " + formatMoney(checking.getBalance()) + " VND");
            }
        });
    }

    // ================= DATA =================

    private void loadData() {
        String movie = getIntent().getStringExtra("movieTitle");
        String theater = getIntent().getStringExtra("theater");
        String date = getIntent().getStringExtra("date");
        String time = getIntent().getStringExtra("time");
        String seat = getIntent().getStringExtra("seat");

        tvName.setText("Name: " + user.getFullName());
        tvMovie.setText("Movie: " + movie);
        tvTheater.setText("Theater: " + theater);
        tvDate.setText("Date: " + date);
        tvTime.setText("Time: " + time);
        tvSeat.setText("Seat: " + seat);
        tvAmount.setText("Amount: " + formatMoney(MOVIE_PRICE) + " VND");
    }

    // ================= SUBMIT =================

    private void submitMovieTicket() {

        if (checking == null) return;

        if (checking.getBalance() < MOVIE_PRICE) {
            new AlertDialog.Builder(this)
                    .setTitle("Invalid")
                    .setMessage("Your balance is insufficient.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        long balanceAfter = checking.getBalance() - MOVIE_PRICE;

        Map<String, Object> data = new HashMap<>();
        data.put("accountNumber", checking.getAccountId());
        data.put("amount", MOVIE_PRICE);
        data.put("balanceAfter", balanceAfter);
        data.put(
                "content",
                "MOVIE TICKET: " + tvMovie.getText().toString().replace("Movie: ", "")
        );
        data.put("counterAccount", tvTheater.getText().toString().replace("Theater: ", ""));
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("direction", "OUT");
        data.put("receiverExists", true);
        data.put("status", "SUCCESS");
        data.put("type", "MOVIE");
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

    // ================= UI =================

    private void showSuccess() {
        new AlertDialog.Builder(this)
                .setTitle("Success")
                .setMessage("Movie ticket booking is successful 🎉")
                .setPositiveButton("OK", (d, w) -> {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .show();
    }

    private String formatMoney(long value) {
        return String.format("%,d", value);
    }
}
