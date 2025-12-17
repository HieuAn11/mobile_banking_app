package com.example.a52300005_52300286.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.Bank;

import java.util.List;

public class BankAdapter extends RecyclerView.Adapter<BankAdapter.BankViewHolder> {

    Context context;
    List<Bank> banks;
    OnBankClickListener listener;

    public BankAdapter(Context context, List<Bank> banks, OnBankClickListener listener) {
        this.context = context;
        this.banks = banks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BankViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_bank, parent, false);
        return new BankViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BankViewHolder holder, int position) {
        Bank bank = banks.get(position);

        holder.txtName.setText(bank.name);
        holder.txtCode.setText(bank.code);

        // ✅ SỬA Ở ĐÂY
        int logoId = context.getResources()
                .getIdentifier(bank.logo, "drawable", context.getPackageName());

        if (logoId != 0) {
            holder.imgLogo.setImageResource(logoId);
        } else {
            holder.imgLogo.setImageResource(R.drawable.ic_bank_default);
        }

        holder.itemView.setOnClickListener(v -> listener.onClick(bank));
    }

    @Override
    public int getItemCount() {
        return banks.size();
    }

    static class BankViewHolder extends RecyclerView.ViewHolder {

        ImageView imgLogo;
        TextView txtName, txtCode;

        public BankViewHolder(@NonNull View itemView) {
            super(itemView);
            imgLogo = itemView.findViewById(R.id.imgLogo);
            txtName = itemView.findViewById(R.id.txtName);
            txtCode = itemView.findViewById(R.id.txtCode);
        }
    }

    public interface OnBankClickListener {
        void onClick(Bank bank);
    }
}

