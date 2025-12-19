package com.example.a52300005_52300286.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.Movie;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    public interface OnBookClickListener {
        void onBook(Movie movie);
    }

    private final Context context;
    private final List<Movie> movieList;
    private final OnBookClickListener listener;

    public MovieAdapter(Context context, List<Movie> movieList, OnBookClickListener listener) {
        this.context = context;
        this.movieList = movieList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.tvTitle.setText(movie.getTitle());
        holder.tvDuration.setText("Duration: " + movie.getDuration());
        holder.tvGenre.setText("Genre: " + movie.getGenre());

        int posterId = context.getResources()
                .getIdentifier(movie.getPoster(), "drawable", context.getPackageName());
        if (posterId != 0) {
            holder.imgPoster.setImageResource(posterId);
        }

        holder.btnBook.setOnClickListener(v -> listener.onBook(movie));
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {

        ImageView imgPoster;
        TextView tvTitle, tvDuration, tvGenre;
        Button btnBook;

        MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPoster = itemView.findViewById(R.id.imgPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            btnBook = itemView.findViewById(R.id.btnBook);
        }
    }
}
