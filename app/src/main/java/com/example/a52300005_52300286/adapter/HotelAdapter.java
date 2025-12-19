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
import com.example.a52300005_52300286.models.Hotel;

import java.util.List;

public class HotelAdapter extends RecyclerView.Adapter<HotelAdapter.ViewHolder> {

    public interface OnHotelClick {
        void onClick(Hotel hotel);
    }

    Context context;
    List<Hotel> list;
    OnHotelClick listener;

    public HotelAdapter(Context context, List<Hotel> list, OnHotelClick listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_hotel, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Hotel hotel = list.get(pos);

        h.tvName.setText(hotel.getName());
        h.tvPrice.setText(format(hotel.getBasePrice()) + " VND / night");

        int imgId = context.getResources()
                .getIdentifier(hotel.getImage(), "drawable", context.getPackageName());
        if (imgId != 0) {
            h.imgHotel.setImageResource(imgId);
        }

        h.btnBook.setOnClickListener(v -> listener.onClick(hotel));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgHotel;
        TextView tvName, tvPrice;
        Button btnBook;

        ViewHolder(View v) {
            super(v);
            imgHotel = v.findViewById(R.id.imgHotel);
            tvName = v.findViewById(R.id.tvHotelName);
            tvPrice = v.findViewById(R.id.tvPrice);
            btnBook = v.findViewById(R.id.btnBook);
        }
    }

    private String format(long v) {
        return String.format("%,d", v);
    }
}
