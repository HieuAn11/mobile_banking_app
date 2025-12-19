package com.example.a52300005_52300286.fragment.customers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.SavingAccount;
import com.google.firebase.firestore.FirebaseFirestore;

public class SavingAccountDetailFragment extends Fragment {

    private FirebaseFirestore db;

    private TextView tvAccountType;
    private TextView tvAccountNumber;
    private TextView tvBalance;
    private TextView tvInterestRate;
    private TextView tvMonthlyProfit;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_saving_account_detail, container, false);

        db = FirebaseFirestore.getInstance();

        tvAccountType = view.findViewById(R.id.tvAccountType);
        tvAccountNumber = view.findViewById(R.id.tvAccountNumber);
        tvBalance = view.findViewById(R.id.tvBalance);
        tvInterestRate = view.findViewById(R.id.tvInterestRate);
        tvMonthlyProfit = view.findViewById(R.id.tvMonthlyProfit);

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        if (getArguments() != null) {
            String accountId = getArguments().getString("accountId");
            loadSavingAccount(accountId);
        }

        return view;
    }

    // ---------------------------------------------------------------------
    // LOAD SAVING ACCOUNT
    // ---------------------------------------------------------------------
    private void loadSavingAccount(String accountId) {
        if (accountId == null) return;

        db.collection("accounts")
                .document(accountId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    SavingAccount acc = doc.toObject(SavingAccount.class);
                    if (acc == null) return;

                    tvAccountType.setText("Savings Account");
                    tvAccountNumber.setText(accountId);
                    tvBalance.setText(formatMoney(acc.getBalance()));
                    tvInterestRate.setText(formatInterestRate(acc.getProfitableRate()));
                    tvMonthlyProfit.setText(formatMonthlyProfit(acc.getProfitPerMonth()));
                });
    }

    // ---------------------------------------------------------------------
    // FORMATTERS
    // ---------------------------------------------------------------------
    private String formatMoney(long amount) {
        return String.format("%,d VND", amount);
    }

    private String formatInterestRate(double rate) {
        return String.format("%.2f%% per year", rate * 100);
    }

    private String formatMonthlyProfit(long amount) {
        return String.format("%,d VND / month", amount);
    }

    private String maskAccount(String accountId) {
        if (accountId == null || accountId.length() < 4) return "****";
        return "•••• " + accountId.substring(accountId.length() - 4);
    }
}
