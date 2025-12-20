package com.example.a52300005_52300286.activity;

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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.adapter.SeatAdapter;
import com.example.a52300005_52300286.utils.GridSpacingItemDecoration;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerSeatSelectionActivity extends AppCompatActivity {

    RecyclerView rvSeats;
    Button btnContinue;
    TextView tvInfo;

    FirebaseFirestore db;
    SeatAdapter adapter;

    String movieTitle, theater, date, time;
    String docId;

    List<String> seatList = Arrays.asList(
            "A1","A2","A3",
            "B1","B2","B3",
            "C1","C2","C3"
    );

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_seat_selection);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rvSeats = findViewById(R.id.rvSeats);
        btnContinue = findViewById(R.id.btnContinue);
        tvInfo = findViewById(R.id.tvInfo);

        movieTitle = getIntent().getStringExtra("movieTitle");
        theater = getIntent().getStringExtra("theater");
        date = getIntent().getStringExtra("date");
        time = getIntent().getStringExtra("time");

        docId = movieTitle + "_" + theater + "_" + date + "_" + time;

        db = FirebaseFirestore.getInstance();

        rvSeats.setLayoutManager(new GridLayoutManager(this, 3));

        rvSeats.addItemDecoration(
                new GridSpacingItemDecoration(3, dpToPx(24), true)
        );

        loadSeats();

        btnContinue.setOnClickListener(v -> proceed());
    }

    private void loadSeats() {
        db.collection("movie_show_seats")
                .document(docId)
                .get()
                .addOnSuccessListener(doc -> {

                    Map<String, Boolean> seatStatus = new HashMap<>();

                    if (doc.exists()) {
                        for (String seat : seatList) {
                            seatStatus.put(seat, doc.getBoolean(seat));
                        }
                    } else {
                        for (String seat : seatList) {
                            seatStatus.put(seat, false);
                        }
                        db.collection("movie_show_seats").document(docId).set(seatStatus);
                    }

                    adapter = new SeatAdapter(seatList, seatStatus, seat -> {});
                    rvSeats.setAdapter(adapter);
                });
    }

    private void proceed() {
        String selectedSeat = adapter.getSelectedSeat();
        if (selectedSeat == null) {
            Toast.makeText(this, "Please select a seat", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("movie_show_seats")
                .document(docId)
                .update(selectedSeat, true)
                .addOnSuccessListener(v -> {
                    Intent intent = new Intent(this, CustomerMovieConfirmActivity.class);
                    intent.putExtra("movieTitle", movieTitle);
                    intent.putExtra("theater", theater);
                    intent.putExtra("date", date);
                    intent.putExtra("time", time);
                    intent.putExtra("seat", selectedSeat);
                    startActivity(intent);
                });
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

}
