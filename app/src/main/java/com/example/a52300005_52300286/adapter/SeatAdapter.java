package com.example.a52300005_52300286.adapter;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;

import java.util.List;
import java.util.Map;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {

    public interface OnSeatClickListener {
        void onSeatClick(String seat);
    }

    private final List<String> seats;
    private final Map<String, Boolean> seatStatus;
    private String selectedSeat = null;
    private final OnSeatClickListener listener;

    public SeatAdapter(List<String> seats, Map<String, Boolean> seatStatus, OnSeatClickListener listener) {
        this.seats = seats;
        this.seatStatus = seatStatus;
        this.listener = listener;
    }

    public String getSelectedSeat() {
        return selectedSeat;
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView tv = new TextView(parent.getContext());
        tv.setLayoutParams(new ViewGroup.LayoutParams(120, 120));
        tv.setGravity(android.view.Gravity.CENTER);
        tv.setTextColor(android.graphics.Color.WHITE);
        tv.setTextSize(16);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        return new SeatViewHolder(tv);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        String seat = seats.get(position);
        boolean taken = seatStatus.get(seat);

        holder.tvSeat.setText(seat);

        if (taken) {
            holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_taken);
        } else if (seat.equals(selectedSeat)) {
            holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_selected);
        } else {
            holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_available);
        }

        holder.tvSeat.setOnClickListener(v -> {
            if (taken) return;
            selectedSeat = seat;
            listener.onSeatClick(seat);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return seats.size();
    }

    static class SeatViewHolder extends RecyclerView.ViewHolder {
        TextView tvSeat;
        SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeat = (TextView) itemView;
        }
    }
}
