package com.example.a52300005_52300286.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;
import com.google.firebase.firestore.DocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionHistoryAdapter extends RecyclerView.Adapter<TransactionHistoryAdapter.ViewHolder> {

    private final List<DocumentSnapshot> transactions;

    public TransactionHistoryAdapter(List<DocumentSnapshot> transactions) {
        this.transactions = transactions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        DocumentSnapshot doc = transactions.get(position);

        String type = doc.getString("type");
        String content = doc.getString("content");
        long amount = doc.getLong("amount") != null ? doc.getLong("amount") : 0;
        long balanceAfter = doc.getLong("balanceAfter") != null ? doc.getLong("balanceAfter") : 0;

        Date date = doc.getDate("createdAt");
        String dateStr = formatDate(date);

        holder.tvHistoryDate.setText(dateStr);

        holder.tvDetail.setText(
                "Type: " + type +
                        "\nTransaction amount: " + formatMoney(amount) + " VND" +
                        "\nCurrent balance: " + formatMoney(balanceAfter) + " VND" +
                        "\nContent: " + content
        );
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvHistoryDate, tvDetail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHistoryDate = itemView.findViewById(R.id.tvHistoryDate);
            tvDetail = itemView.findViewById(R.id.tvDetail);
        }
    }

    private String formatDate(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(date);
    }

    private String formatMoney(long value) {
        return String.format("%,d", value);
    }
}
