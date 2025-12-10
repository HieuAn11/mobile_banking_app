package com.example.a52300005_52300286.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.Account;
import com.example.a52300005_52300286.models.CheckingAccount;
import com.example.a52300005_52300286.models.SavingAccount;
import com.example.a52300005_52300286.models.MortgageAccount;

import java.text.DecimalFormat;
import java.util.List;

public class OfficerAccountAdapter extends RecyclerView.Adapter<OfficerAccountAdapter.AccountViewHolder> {

    private List<Account> accountList;
    // DecimalFormat hoạt động tốt với long và double
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,###");
    // Format này hiển thị số nguyên lớn (long) tốt hơn cho tiền tệ (VNĐ)

    public OfficerAccountAdapter(List<Account> accountList) {
        this.accountList = accountList;
    }

    // Phương thức cập nhật dữ liệu... (giữ nguyên)
    public void setAccountList(List<Account> newList) {
        this.accountList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AccountViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_officer_account, parent, false);
        return new AccountViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AccountViewHolder holder, int position) {
        Account account = accountList.get(position);
        holder.bind(account);
    }

    @Override
    public int getItemCount() {
        return accountList != null ? accountList.size() : 0;
    }

    // =======================================================
    // VIEW HOLDER CLASS
    // =======================================================
    public static class AccountViewHolder extends RecyclerView.ViewHolder {

        // Các TextView chung... (giữ nguyên)
        private final TextView tvAccountId, tvAccountType, tvBalanceLabel, tvBalanceValue;
        private final TextView tvDetail1Label, tvDetail1Value;
        private final TextView tvDetail2Label, tvDetail2Value;

        public AccountViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ các View... (giữ nguyên)
            tvAccountId = itemView.findViewById(R.id.tvAccountId);
            tvAccountType = itemView.findViewById(R.id.tvAccountType);
            tvBalanceLabel = itemView.findViewById(R.id.tvBalanceLabel);
            tvBalanceValue = itemView.findViewById(R.id.tvBalanceValue);
            tvDetail1Label = itemView.findViewById(R.id.tvDetail1Label);
            tvDetail1Value = itemView.findViewById(R.id.tvDetail1Value);
            tvDetail2Label = itemView.findViewById(R.id.tvDetail2Label);
            tvDetail2Value = itemView.findViewById(R.id.tvDetail2Value);
        }

        public void bind(Account account) {

            // --- 1. Thiết lập thông tin chung ---
            tvAccountId.setText("ID: " + account.getAccountId());
            tvAccountType.setText(account.getType());

            // Reset chi tiết phụ
            tvDetail1Label.setVisibility(View.GONE);
            tvDetail1Value.setVisibility(View.GONE);
            tvDetail2Label.setVisibility(View.GONE);
            tvDetail2Value.setVisibility(View.GONE);

            // --- 2. Thiết lập thông tin theo loại tài khoản ---
            String type = account.getType();

            if (type.equals("CHECKING") && account instanceof CheckingAccount) {
                CheckingAccount checking = (CheckingAccount) account;

                tvBalanceLabel.setText("Số dư hiện tại:");
                // Dùng long getBalance()
                tvBalanceValue.setText(CURRENCY_FORMAT.format(checking.getBalance()));
                // Không có chi tiết 1/2 vì đã bỏ OverdraftLimit

            } else if (type.equals("SAVING") && account instanceof SavingAccount) {
                SavingAccount saving = (SavingAccount) account;

                tvBalanceLabel.setText("Số dư tiết kiệm:");
                // Dùng long getBalance()
                tvBalanceValue.setText(CURRENCY_FORMAT.format(saving.getBalance()));

                // Chi tiết 1: Lãi suất
                tvDetail1Label.setText("Lãi suất (%/năm):");
                // Dùng double getProfitableRate(), nhân 100 để hiển thị phần trăm
                double ratePercent = saving.getProfitableRate() * 100.0;
                tvDetail1Value.setText(String.format("%.2f %%", ratePercent));
                tvDetail1Label.setVisibility(View.VISIBLE);
                tvDetail1Value.setVisibility(View.VISIBLE);

                // Chi tiết 2: Lợi nhuận dự kiến/tháng
                tvDetail2Label.setText("Lợi nhuận dự kiến/tháng:");
                // Dùng long getProfitPerMonth()
                tvDetail2Value.setText(CURRENCY_FORMAT.format(saving.getProfitPerMonth()));
                tvDetail2Label.setVisibility(View.VISIBLE);
                tvDetail2Value.setVisibility(View.VISIBLE);

            } else if (type.equals("MORTGAGE") && account instanceof MortgageAccount) {
                MortgageAccount mortgage = (MortgageAccount) account;

                tvBalanceLabel.setText("Dư nợ còn lại:");
                // Dùng long getOutstandingBalance()
                tvBalanceValue.setText(CURRENCY_FORMAT.format(mortgage.getOutstandingBalance()));
                tvBalanceValue.setTextColor(itemView.getContext().getResources().getColor(android.R.color.holo_red_dark));

                // Chi tiết 1: Số tiền trả kỳ tới
                tvDetail1Label.setText("Kỳ trả tiếp theo:");
                // Dùng long getNextPaymentAmount()
                String paymentDetails = CURRENCY_FORMAT.format(mortgage.getNextPaymentAmount()) + " (" + mortgage.getPaymentFrequency() + ")";
                tvDetail1Value.setText(paymentDetails);
                tvDetail1Label.setVisibility(View.VISIBLE);
                tvDetail1Value.setVisibility(View.VISIBLE);

                // Chi tiết 2: Lãi suất
                tvDetail2Label.setText("Lãi suất vay (%/năm):");
                // Dùng double getInterestRate(), nhân 100 để hiển thị phần trăm
                double ratePercent = mortgage.getInterestRate() * 100.0;
                tvDetail2Value.setText(String.format("%.2f %%", ratePercent));
                tvDetail2Label.setVisibility(View.VISIBLE);
                tvDetail2Value.setVisibility(View.VISIBLE);
            }
        }
    }
}