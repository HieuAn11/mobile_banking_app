package com.example.a52300005_52300286.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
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

import com.example.a52300005_52300286.R;

import java.util.Calendar;

public class CustomerMovieBookingActivity extends AppCompatActivity {

    ImageView btnBack;
    TextView tvMovieName, tvDate;
    Spinner spinnerTheater, spinnerTime;
    Button btnContinue;

    String selectedDate = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_movie_booking);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        btnBack = findViewById(R.id.btnBack);
        tvMovieName = findViewById(R.id.tvMovieName);
        tvDate = findViewById(R.id.tvDate);
        spinnerTheater = findViewById(R.id.spinnerTheater);
        spinnerTime = findViewById(R.id.spinnerTime);
        btnContinue = findViewById(R.id.btnContinue);

        // Get movie title from Screen 1
        String movieTitle = getIntent().getStringExtra("movieTitle");
        tvMovieName.setText(movieTitle);

        // Theater dropdown
        String[] theaters = {"CGV", "Lotte Cinema", "Galaxy Cinema"};
        ArrayAdapter<String> theaterAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, theaters);
        theaterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTheater.setAdapter(theaterAdapter);

        // Time dropdown
        String[] times = {"10:00", "13:30", "16:00", "19:30", "22:00"};
        ArrayAdapter<String> timeAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, times);
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTime.setAdapter(timeAdapter);

        // Date picker
        tvDate.setOnClickListener(v -> showDatePicker());

        btnContinue.setOnClickListener(v -> openSeatSelection(movieTitle));

        btnBack.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    month += 1;
                    selectedDate = dayOfMonth + "/" + month + "/" + year;
                    tvDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void openSeatSelection(String movieTitle) {
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select date", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, CustomerSeatSelectionActivity.class);
        intent.putExtra("movieTitle", movieTitle);
        intent.putExtra("theater", spinnerTheater.getSelectedItem().toString());
        intent.putExtra("date", selectedDate);
        intent.putExtra("time", spinnerTime.getSelectedItem().toString());
        startActivity(intent);
    }
}
