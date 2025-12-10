package com.example.a52300005_52300286.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;

import java.util.ArrayList;
import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder> {

    private List<User> fullList; // full data
    private List<User> filteredList; // filtered data
    private OnCustomerClickListener listener;

    public interface OnCustomerClickListener {
        void onCustomerClick(User user);
    }

    public CustomerAdapter(List<User> users, OnCustomerClickListener listener) {
        this.fullList = users;
        this.filteredList = new ArrayList<>(users);
        this.listener = listener;
    }

    public void updateData(List<User> newList) {
        this.fullList = newList;
        this.filteredList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    // Filter
    public void filter(String query) {
        query = query.toLowerCase().trim();
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(fullList);
        } else {
            for (User user : fullList) {
                if (user.getFullName().toLowerCase().contains(query) ||
                        user.getPhone().toLowerCase().contains(query)) {
                    filteredList.add(user);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer, parent, false);
        return new CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        User user = filteredList.get(position);
        holder.bind(user, listener);
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    static class CustomerViewHolder extends RecyclerView.ViewHolder {

        TextView tvId, tvName, tvPhone;

        public CustomerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvCustomerId);
            tvName = itemView.findViewById(R.id.tvCustomerName);
            tvPhone = itemView.findViewById(R.id.tvCustomerPhone);
        }

        public void bind(User user, OnCustomerClickListener listener) {
            tvId.setText("#" + user.getUid());
            tvName.setText(user.getFullName());
            tvPhone.setText(user.getPhone());

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onCustomerClick(user);
            });
        }
    }
}
