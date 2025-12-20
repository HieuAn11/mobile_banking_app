package com.example.a52300005_52300286.activity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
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

import java.util.*;

public class CustomerHotelConfirmActivity extends AppCompatActivity {

    TextView tvDebitCard, tvBalance, tvHotelName, tvCheckIn, tvCheckOut, tvNights, tvTotalAmount;
    Spinner spRoomType;
    Button btnConfirm;
    ImageView btnBack;

    AccountViewModel accountViewModel;
    User user;

    Calendar checkInCal, checkOutCal;
    long basePrice, totalAmount;
    String hotelName;

    Map<String, Double> roomMultiplier = Map.of(
            "Single Room", 1.0,
            "Double Room", 1.5,
            "Family Room", 2.2,
            "Suite", 3.0
    );

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_hotel_confirm);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupRoomSpinner();
        loadAccount();
        loadHotelInfo();
        setupDatePickers();

        btnBack.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> submitBooking());
    }

    private void initViews() {
        tvDebitCard = findViewById(R.id.tvDebitCard);
        tvBalance = findViewById(R.id.tvBalance);
        tvHotelName = findViewById(R.id.tvHotelName);
        tvCheckIn = findViewById(R.id.tvCheckIn);
        tvCheckOut = findViewById(R.id.tvCheckOut);
        tvNights = findViewById(R.id.tvNights);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        spRoomType = findViewById(R.id.spRoomType);
        btnConfirm = findViewById(R.id.btnConfirm);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupRoomSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new ArrayList<>(roomMultiplier.keySet())
        );
        spRoomType.setAdapter(adapter);

        spRoomType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, android.view.View v, int i, long l) {
                calculateTotal();
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void loadAccount() {
        user = SessionManager.getInstance().getUser();
        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        accountViewModel.getAccounts().observe(this, accs -> {
            Account acc = accountViewModel.getCheckingAccount();
            if (acc != null) {
                tvDebitCard.setText("Debit card " + mask(acc.getAccountId()));
                tvBalance.setText(format(acc.getBalance()) + " VND");
            }
        });
    }

    private void loadHotelInfo() {
        Intent i = getIntent();
        hotelName = i.getStringExtra("hotelName");
        basePrice = i.getLongExtra("basePrice", 0);
        tvHotelName.setText(hotelName);
    }

    private void setupDatePickers() {
        tvCheckIn.setOnClickListener(v -> pickDate(true));
        tvCheckOut.setOnClickListener(v -> pickDate(false));
    }

    private void pickDate(boolean isCheckIn) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(y, m, d);
            if (isCheckIn) {
                checkInCal = cal;
                tvCheckIn.setText(d + "/" + (m + 1) + "/" + y);
            } else {
                checkOutCal = cal;
                tvCheckOut.setText(d + "/" + (m + 1) + "/" + y);
            }
            calculateTotal();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void calculateTotal() {
        if (checkInCal == null || checkOutCal == null) return;

        long diff = checkOutCal.getTimeInMillis() - checkInCal.getTimeInMillis();
        int nights = (int) (diff / (1000 * 60 * 60 * 24));

        if (nights <= 0) {
            tvNights.setText("");
            tvTotalAmount.setText("");
            return;
        }

        String room = spRoomType.getSelectedItem().toString();
        double multiplier = roomMultiplier.get(room);

        totalAmount = (long) (basePrice * multiplier * nights);

        tvNights.setText("Nights: " + nights);
        tvTotalAmount.setText("Total: " + format(totalAmount) + " VND");
    }

    private void submitBooking() {
        Account acc = accountViewModel.getCheckingAccount();
        if (acc == null || totalAmount <= 0) return;

        if (acc.getBalance() < totalAmount) {
            new AlertDialog.Builder(this)
                    .setTitle("Invalid")
                    .setMessage("Insufficient balance.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        long balanceAfter = acc.getBalance() - totalAmount;

        Map<String, Object> data = new HashMap<>();
        data.put("accountNumber", acc.getAccountId());
        data.put("amount", totalAmount);
        data.put("balanceAfter", balanceAfter);
        data.put("content", "HOTEL BOOKING - " + hotelName);
        data.put("counterAccount", hotelName);
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("direction", "OUT");
        data.put("receiverExists", true);
        data.put("status", "SUCCESS");
        data.put("type", "HOTEL");
        data.put("uid", user.getUid());

        FirebaseFirestore.getInstance()
                .collection("transactions")
                .add(data)
                .addOnSuccessListener(doc ->
                        FirebaseFirestore.getInstance()
                                .collection("accounts")
                                .document(acc.getAccountId())
                                .update("balance", balanceAfter)
                                .addOnSuccessListener(v -> showSuccess())
                );
    }

    private void showSuccess() {
        new AlertDialog.Builder(this)
                .setTitle("Success")
                .setMessage("Hotel booking successful.")
                .setPositiveButton("OK", (d, w) -> {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .show();
    }

    private String mask(String acc) {
        return acc.substring(0, 6) + "******" + acc.substring(acc.length() - 2);
    }

    private String format(long v) {
        return String.format("%,d", v);
    }
}
