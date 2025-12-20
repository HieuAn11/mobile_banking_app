package com.example.a52300005_52300286.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.a52300005_52300286.R;

public class CustomerUtilitiesListActivity extends AppCompatActivity {
    ImageView btnTopup, btnEcBill, btnWaterBill, btnBookFlight, btnBookBus, btnBookTrain, btnBookMovie, btnBookHotel, btnShopping;
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_utilities_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //variables
        btnTopup = findViewById(R.id.btnTopup);
        btnEcBill = findViewById(R.id.btnECBill);
        btnWaterBill = findViewById(R.id.btnWaterBill);
        btnBookFlight = findViewById(R.id.btnBookFlight);
        btnBookBus = findViewById(R.id.btnBookBus);
        btnBookTrain = findViewById(R.id.btnBookTrain);
        btnBookMovie = findViewById(R.id.btnBookMovie);
        btnBookHotel = findViewById(R.id.btnBookHotel);
        btnShopping = findViewById(R.id.btnShopping);

        btnTopup.setOnClickListener(v ->
                startActivity(new Intent(this, CustomerTopupDetailsActivity.class))
        );

        btnEcBill.setOnClickListener(v ->
                startActivity(new Intent(this, CustomerElectricityActivity.class))
        );

        btnWaterBill.setOnClickListener(v ->
                startActivity(new Intent(this, CustomerWaterActivity.class))
        );

        btnBookFlight.setOnClickListener(v ->
                startActivity(new Intent(this, CustomerFlightTicketActivity.class))
        );

        btnBookBus.setOnClickListener(v ->
                startActivity(new Intent(this, CustomerBusTicketActivity.class))
        );

        btnBookTrain.setOnClickListener(v ->
                startActivity(new Intent(this, CustomerTrainTicketActivity.class))
        );

        btnBookMovie.setOnClickListener(v ->
                startActivity(new Intent(this, CustomerMovieListActivity.class))
        );

        btnBookHotel.setOnClickListener(v ->
                startActivity(new Intent(this, CustomerHotelListActivity.class))
        );

        btnShopping.setOnClickListener(v -> showShoppingInfo());

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void showShoppingInfo() {
        if (this == null) return;

        new AlertDialog.Builder(this)
                .setIcon(R.drawable.info)
                .setTitle("Shopping service")
                .setMessage(
                        "Shopping services are provided by external platforms such as Shopee, Lazada, and TikTok Shop.\n\n" +
                                "Coral Bank only provides payment methods and is not responsible for shopping-related issues.\n\n" +
                                "Please contact the shopping platform for further support."
                )
                .setNegativeButton("Close", (d, w) -> d.dismiss())
                .show();
    }



}

