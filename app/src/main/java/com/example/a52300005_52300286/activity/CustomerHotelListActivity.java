package com.example.a52300005_52300286.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.adapter.HotelAdapter;
import com.example.a52300005_52300286.models.Hotel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class CustomerHotelListActivity extends AppCompatActivity {

    RecyclerView rvHotels;
    ImageView btnBack;
    FirebaseFirestore db;
    List<Hotel> hotelList = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_hotel_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rvHotels = findViewById(R.id.rvHotels);
        btnBack = findViewById(R.id.btnBack);

        rvHotels.setLayoutManager(new LinearLayoutManager(this));
        db = FirebaseFirestore.getInstance();

        HotelAdapter adapter = new HotelAdapter(this, hotelList, hotel -> {
            Intent intent = new Intent(this, CustomerHotelConfirmActivity.class);
            intent.putExtra("hotelName", hotel.getName());
            intent.putExtra("basePrice", hotel.getBasePrice());
            startActivity(intent);
        });

        rvHotels.setAdapter(adapter);

        // LOAD HOTELS FROM FIRESTORE
        db.collection("hotels")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(5)
                .get()
                .addOnSuccessListener(query -> {
                    hotelList.clear();
                    for (var doc : query) {
                        hotelList.add(doc.toObject(Hotel.class));
                    }
                    adapter.notifyDataSetChanged();
                });

        btnBack.setOnClickListener(v -> finish());
    }
}
