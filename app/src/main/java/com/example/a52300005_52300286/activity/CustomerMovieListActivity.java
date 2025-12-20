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
import com.example.a52300005_52300286.adapter.MovieAdapter;
import com.example.a52300005_52300286.models.Movie;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class CustomerMovieListActivity extends AppCompatActivity {

    RecyclerView rvMovies;
    ImageView btnBack;
    FirebaseFirestore db;
    List<Movie> movieList = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_movie_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rvMovies = findViewById(R.id.rvMovies);
        btnBack = findViewById(R.id.btnBack);

        rvMovies.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();

        MovieAdapter adapter = new MovieAdapter(this, movieList, movie -> {
            Intent intent = new Intent(this, CustomerMovieBookingActivity.class);
            intent.putExtra("movieTitle", movie.getTitle());
            startActivity(intent);
        });

        rvMovies.setAdapter(adapter);

        db.collection("movies")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(query -> {
                    movieList.clear();
                    for (var doc : query) {
                        movieList.add(doc.toObject(Movie.class));
                    }
                    adapter.notifyDataSetChanged();
                });

        btnBack.setOnClickListener(v -> finish());
    }
}
