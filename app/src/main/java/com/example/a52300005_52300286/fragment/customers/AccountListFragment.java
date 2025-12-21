package com.example.a52300005_52300286.fragment.customers;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.activity.SendRequestActivity;
import com.example.a52300005_52300286.models.Account;
import com.example.a52300005_52300286.models.CheckingAccount;
import com.example.a52300005_52300286.models.MortgageAccount;
import com.example.a52300005_52300286.models.SavingAccount;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class AccountListFragment extends Fragment {

    // Firebase
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    // Checking
    private View cardChecking;
    private TextView tvCheckingNumber, tvCheckingBalance;
    private ImageView btnCheckingVisible;
    private boolean isCheckingVisible = false;

    // Saving
    private View cardSaving;
    private TextView tvSavingNumber, tvSavingBalance;
    private ImageView btnSavingVisible;
    private boolean isSavingVisible = false;

    // Mortgage
    private View cardMortgage;
    private TextView tvMortgageNumber, tvMortgageBalance;
    private ImageView btnMortgageVisible;
    private boolean isMortgageVisible = false;

    private String userId;
    private User user;
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_account_list, container, false);

        // Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        SessionManager session = SessionManager.getInstance();
        user = session.getUser();
        userId = user.getUid();

        // Back button
        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        initViews(view);
        loadAccounts();

        //add account
        ImageView addAccountArea = view.findViewById(R.id.btnAddAccount);
        TextView tvAddAccount = view.findViewById(R.id.tvAddAccount);

        addAccountArea.setOnClickListener(v -> showAddAccountInfo());
        tvAddAccount.setOnClickListener(v -> showAddAccountInfo());

        return view;
    }

    // ---------------------------------------------------------------------
    // INIT UI
    // ---------------------------------------------------------------------
    private void initViews(View view) {

        // CHECKING
        cardChecking = view.findViewById(R.id.cardChecking);
        tvCheckingNumber = view.findViewById(R.id.tvAccountNumber);
        tvCheckingBalance = view.findViewById(R.id.tvBalance);
        btnCheckingVisible = view.findViewById(R.id.btnVisible);

        // SAVING
        cardSaving = view.findViewById(R.id.cardSaving);
        tvSavingNumber = view.findViewById(R.id.tvSavingAccountNumber);
        tvSavingBalance = view.findViewById(R.id.tvSavingBalance);
        btnSavingVisible = view.findViewById(R.id.btnSavingVisible);

        // MORTGAGE
        cardMortgage = view.findViewById(R.id.cardMortage);
        tvMortgageNumber = view.findViewById(R.id.tvMortageAccountNumber);
        tvMortgageBalance = view.findViewById(R.id.tvMortageBalance);
        btnMortgageVisible = view.findViewById(R.id.btnMortageVisible);

        // Hide all cards initially
        cardChecking.setVisibility(View.GONE);
        cardSaving.setVisibility(View.GONE);
        cardMortgage.setVisibility(View.GONE);


    }

    // ---------------------------------------------------------------------
    // LOAD ACCOUNTS FROM FIRESTORE
    // ---------------------------------------------------------------------
    private void loadAccounts() {
        if (auth.getCurrentUser() == null) return;

        String uid = userId;

        db.collection("accounts")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(query -> {

                    List<DocumentSnapshot> docs = query.getDocuments();

                    for (DocumentSnapshot doc : docs) {
                        String type = doc.getString("type");

                        if ("CHECKING".equalsIgnoreCase(type)) {
                            CheckingAccount acc = doc.toObject(CheckingAccount.class);
                            if (acc != null) {
                                acc.setAccountId(doc.getId());
                                bindChecking(acc);
                            }
                        }

                        else if ("SAVING".equalsIgnoreCase(type)) {
                            SavingAccount acc = doc.toObject(SavingAccount.class);
                            if (acc != null) {
                                acc.setAccountId(doc.getId());
                                bindSaving(acc);
                            }
                        }

                        else if ("MORTGAGE".equalsIgnoreCase(type)) {
                            MortgageAccount acc = doc.toObject(MortgageAccount.class);
                            if (acc != null) {
                                acc.setAccountId(doc.getId());
                                bindMortgage(acc);
                            }
                        }
                    }
                });
    }

    // ---------------------------------------------------------------------
    // BIND CHECKING
    // ---------------------------------------------------------------------
    private void bindChecking(CheckingAccount acc) {
        cardChecking.setVisibility(View.VISIBLE);
        tvCheckingNumber.setText(maskAccount(acc.getAccountId()));
        tvCheckingBalance.setText("************");

        btnCheckingVisible.setOnClickListener(v -> {
            if (isCheckingVisible) {
                tvCheckingBalance.setText("************");
                btnCheckingVisible.setImageResource(R.drawable.icon_openeyes_white);
                isCheckingVisible = false;
            } else {
                tvCheckingBalance.setText(formatMoney(acc.getBalance()));
                btnCheckingVisible.setImageResource(R.drawable.icon_closeeys_white);
                isCheckingVisible = true;
            }
        });

        cardChecking.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_customer_container, new CustomerDashboardFragment())
                        .addToBackStack(null)
                        .commit()
        );

    }

    // ---------------------------------------------------------------------
    // BIND SAVING
    // ---------------------------------------------------------------------
    private void bindSaving(SavingAccount acc) {
        cardSaving.setVisibility(View.VISIBLE);
        tvSavingNumber.setText(maskAccount(acc.getAccountId()));
        tvSavingBalance.setText("************");

        btnSavingVisible.setOnClickListener(v -> {
            if (isSavingVisible) {
                tvSavingBalance.setText("************");
                btnSavingVisible.setImageResource(R.drawable.icon_openeyes_white);
                isSavingVisible = false;
            } else {
                tvSavingBalance.setText(formatMoney(acc.getBalance()));
                btnSavingVisible.setImageResource(R.drawable.icon_closeeys_white);
                isSavingVisible = true;
            }
        });

        cardSaving.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("accountId", acc.getAccountId());

            SavingAccountDetailFragment fragment = new SavingAccountDetailFragment();
            fragment.setArguments(bundle);

            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_customer_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

    }

    // ---------------------------------------------------------------------
    // BIND MORTGAGE
    // ---------------------------------------------------------------------
    private void bindMortgage(MortgageAccount acc) {
        cardMortgage.setVisibility(View.VISIBLE);
        tvMortgageNumber.setText(maskAccount(acc.getAccountId()));
        tvMortgageBalance.setText("************");

        btnMortgageVisible.setOnClickListener(v -> {
            if (isMortgageVisible) {
                tvMortgageBalance.setText("************");
                btnMortgageVisible.setImageResource(R.drawable.icon_openeyes_white);
                isMortgageVisible = false;
            } else {
                tvMortgageBalance.setText(formatMoney(acc.getBalance()));
                btnMortgageVisible.setImageResource(R.drawable.icon_closeeys_white);
                isMortgageVisible = true;
            }
        });

        cardMortgage.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("accountId", acc.getAccountId());

            MortageDetailFragment fragment = new MortageDetailFragment();
            fragment.setArguments(bundle);

            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_customer_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    //add accounts
    private void showAddAccountInfo() {
        if (!isAdded()) return;

        new AlertDialog.Builder(requireContext())
                .setIcon(R.drawable.info)
                .setTitle("Account Creation")
                .setMessage(
                        "For security and compliance reasons, customers cannot create new bank accounts directly in the app.\n\n" +
                                "To open a new account, please submit a request to a Coral Bank officer.\n\n" +
                                "Our staff will review your request and assist you accordingly."
                )
                .setPositiveButton("Send Request", (dialog, which) -> {
                    Intent intent = new Intent(requireActivity(), SendRequestActivity.class);
                    intent.putExtra("requestType", "ACCOUNT_CREATION"); // optional but useful
                    startActivity(intent);
                })
                .setNegativeButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }


    // ---------------------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------------------
    private String formatMoney(long amount) {
        return String.format("%,d VND", amount);
    }

    private String maskAccount(String accountId) {
        if (accountId == null || accountId.length() < 4) return "****";
        return "......." + accountId.substring(accountId.length() - 4);
    }
}
