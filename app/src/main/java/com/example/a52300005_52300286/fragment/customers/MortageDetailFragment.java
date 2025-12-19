package com.example.a52300005_52300286.fragment.customers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.MortgageAccount;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Locale;

import javax.annotation.Nullable;

public class MortageDetailFragment extends Fragment {
    private FirebaseFirestore db;

    private TextView tvAccountNumber;
    private TextView tvOutstandingBalance;
    private TextView tvLoanAmount;
    private TextView tvInterestRate;
    private TextView tvPaymentFrequency;
    private TextView tvNextPaymentAmount;
    private TextView tvNextPaymentDate;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_mortage_account_detail, container, false);

        db = FirebaseFirestore.getInstance();

        tvAccountNumber = view.findViewById(R.id.tvAccountNumber);
        tvOutstandingBalance = view.findViewById(R.id.tvOutstandingBalance);
        tvLoanAmount = view.findViewById(R.id.tvLoanAmount);
        tvInterestRate = view.findViewById(R.id.tvInterestRate);
        tvPaymentFrequency = view.findViewById(R.id.tvPaymentFrequency);
        tvNextPaymentAmount = view.findViewById(R.id.tvNextPaymentAmount);
        tvNextPaymentDate = view.findViewById(R.id.tvNextPaymentDate);

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        if (getArguments() != null) {
            String accountId = getArguments().getString("accountId");
            loadMortgageAccount(accountId);
        }

        return view;
    }

    // ---------------------------------------------------------------------
    // LOAD MORTGAGE ACCOUNT
    // ---------------------------------------------------------------------
    private void loadMortgageAccount(String accountId) {
        if (accountId == null) return;

        db.collection("accounts")
                .document(accountId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    MortgageAccount acc = doc.toObject(MortgageAccount.class);
                    if (acc == null) return;

                    tvAccountNumber.setText(accountId);
                    tvOutstandingBalance.setText(formatMoney(acc.getOutstandingBalance()));
                    tvLoanAmount.setText("Loan amount: " + formatMoney(acc.getLoanAmount()));
                    tvInterestRate.setText(formatInterestRate(acc.getInterestRate()));
                    tvPaymentFrequency.setText(
                            "Payment frequency: " + formatFrequency(acc.getPaymentFrequency())
                    );

                    if (acc.getNextPaymentAmount() > 0) {
                        tvNextPaymentAmount.setText(
                                "Next payment: " + formatMoney(acc.getNextPaymentAmount())
                        );
                    } else {
                        tvNextPaymentAmount.setText("Next payment: Not calculated yet");
                    }

                    if (acc.getNextPaymentDate() != null) {
                        SimpleDateFormat sdf =
                                new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                        tvNextPaymentDate.setText(
                                "Next payment date: " + sdf.format(acc.getNextPaymentDate())
                        );
                    } else {
                        tvNextPaymentDate.setText("Next payment date: Not scheduled");
                    }
                });
    }

    // ---------------------------------------------------------------------
    // FORMATTERS
    // ---------------------------------------------------------------------
    private String formatMoney(long amount) {
        return String.format("%,d VND", amount);
    }

    private String formatInterestRate(double rate) {
        return String.format("Interest rate: %.2f%% per year", rate * 100);
    }

    private String formatFrequency(String frequency) {
        if ("MONTHLY".equalsIgnoreCase(frequency)) return "Monthly";
        if ("BIWEEKLY".equalsIgnoreCase(frequency)) return "Bi-weekly";
        return frequency;
    }

    private String maskAccount(String accountId) {
        if (accountId == null || accountId.length() < 4) return "****";
        return "•••• " + accountId.substring(accountId.length() - 4);
    }
}
