package com.example.a52300005_52300286.fragment.customers;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.activity.CustomerElectricityActivity;
import com.example.a52300005_52300286.activity.CustomerFlightTicketActivity;
import com.example.a52300005_52300286.activity.CustomerHotelListActivity;
import com.example.a52300005_52300286.activity.CustomerMovieListActivity;
import com.example.a52300005_52300286.activity.CustomerTopupDetailsActivity;
import com.example.a52300005_52300286.activity.CustomerTransferDetailActivity;
import com.example.a52300005_52300286.activity.CustomerUtilitiesListActivity;
import com.example.a52300005_52300286.activity.CustomerWaterActivity;
import com.example.a52300005_52300286.models.Account;
import com.example.a52300005_52300286.models.CheckingAccount;
import com.example.a52300005_52300286.models.MortgageAccount;
import com.example.a52300005_52300286.models.SavingAccount;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.AccountViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class CustomerDashboardFragment extends Fragment {

    // UI
    private TextView tvUsername;
    private TextView tvBalance, tvSeeAllUtilities;
    private TextView tvAccountNumber, btnTransactionHistory, btnAccountCards;
    private ImageView btnTopup, btnTransfer, btnWithdraw, btnBookFlight, btnBookHotel, btnBookMovie, btnShopping, btnECbill, btnWaterbill, btnToggle;

    // Firebase
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    // State
    private boolean isBalanceVisible = false;
    private Account primaryAccount;
    private AccountViewModel accountViewModel;

    private String userId;
    private User user;
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_customer_dashboard, container, false);

        // ===== UI INIT =====
        tvUsername = view.findViewById(R.id.tvUserName);
        tvBalance = view.findViewById(R.id.tvBalance);
        tvAccountNumber = view.findViewById(R.id.tvAccountNumber);
        btnToggle = view.findViewById(R.id.btnToggleBalance);
        btnTransactionHistory = view.findViewById(R.id.btnTransactionHistory);
        btnAccountCards = view.findViewById(R.id.btnAccountsCards);
        tvSeeAllUtilities = view.findViewById(R.id.tvSeeUtilities);
        btnTopup = view.findViewById(R.id.btnTopup);
        btnTransfer = view.findViewById(R.id.btnTransfer);
        btnWithdraw = view.findViewById(R.id.btnWithdraw);
        btnECbill = view.findViewById(R.id.btnECBill);
        btnWaterbill = view.findViewById(R.id.btnWaterBill);
        btnBookFlight = view.findViewById(R.id.btnBookFlight);
        btnBookHotel = view.findViewById(R.id.btnBookHotel);
        btnBookMovie = view.findViewById(R.id.btnBookMovie);
        btnShopping = view.findViewById(R.id.btnShopping);


        // Default state
        tvBalance.setText("************");
        btnToggle.setImageResource(R.drawable.icon_openeyes_white);

        // ===== USER NAME =====
        SharedPreferences prefs = requireContext()
                .getSharedPreferences("login_prefs", Context.MODE_PRIVATE);
        String fullName = prefs.getString("fullname", "Customer");
        tvUsername.setText(fullName);

        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        accountViewModel.getAccounts().observe(requireActivity(), accounts -> {
            Account checking = accountViewModel.getCheckingAccount();
            if (checking != null) {
                tvAccountNumber.setText(checking.getAccountId());
            }
        });
        SessionManager session = SessionManager.getInstance(requireContext());
        user = session.getUser();
        userId = user.getUid();
        // ===== FIREBASE =====
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // ===== SET TOGGLE LISTENER (ONCE) =====
        setupBalanceToggle();

        // ===== LOAD DATA =====
        loadUserAccounts();

        //navigation
        btnTransactionHistory.setOnClickListener(v ->
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_customer_container, new TransactionHistoryFragment())
                        .addToBackStack(null)
                        .commit()
        );

        btnAccountCards.setOnClickListener(v ->
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_customer_container, new AccountListFragment())
                        .addToBackStack(null)
                        .commit()
        );

        btnTransfer.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CustomerTransferDetailActivity.class))
        );

        tvSeeAllUtilities.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CustomerUtilitiesListActivity.class))
        );

        btnTopup.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CustomerTopupDetailsActivity.class))
        );

        btnECbill.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CustomerElectricityActivity.class))
        );

        btnWaterbill.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CustomerWaterActivity.class))
        );

        btnBookFlight.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CustomerFlightTicketActivity.class))
        );

        btnBookMovie.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CustomerMovieListActivity.class))
        );

        btnBookHotel.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CustomerHotelListActivity.class))
        );

        btnShopping.setOnClickListener(v -> showShoppingInfo());
        btnWithdraw.setOnClickListener(v -> showWithdrawInfo());


        return view;
    }

    // ---------------------------------------------------------------------
    // LOAD USER ACCOUNTS FROM FIRESTORE
    // ---------------------------------------------------------------------
    private void loadUserAccounts() {
        if (auth.getCurrentUser() == null) return;

        String uid = userId;

        db.collection("accounts")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(query -> {
                    List<Account> accounts = new ArrayList<>();

                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String type = doc.getString("type");
                        Account acc = null;

                        if ("CHECKING".equalsIgnoreCase(type)) {
                            acc = doc.toObject(CheckingAccount.class);
                        } else if ("SAVING".equalsIgnoreCase(type)) {
                            acc = doc.toObject(SavingAccount.class);
                        } else if ("MORTGAGE".equalsIgnoreCase(type)) {
                            acc = doc.toObject(MortgageAccount.class);
                        }

                        if (acc != null) {
                            acc.setAccountId(doc.getId()); // document ID = account number
                            accounts.add(acc);
                        }
                    }

                    primaryAccount = choosePrimaryAccount(accounts);

                    if (primaryAccount != null) {
                        tvAccountNumber.setText(primaryAccount.getAccountId());
                    }
                });
    }

    // ---------------------------------------------------------------------
    // SELECT PRIMARY ACCOUNT (CHECKING FIRST)
    // ---------------------------------------------------------------------
    private Account choosePrimaryAccount(List<Account> accounts) {
        for (Account acc : accounts) {
            if ("CHECKING".equalsIgnoreCase(acc.getType())) {
                return acc;
            }
        }
        return accounts.isEmpty() ? null : accounts.get(0);
    }

    // ---------------------------------------------------------------------
    // BALANCE TOGGLE
    // ---------------------------------------------------------------------
    private void setupBalanceToggle() {
        btnToggle.setOnClickListener(v -> {
            if (primaryAccount == null) return;

            if (isBalanceVisible) {
                tvBalance.setText("************");
                btnToggle.setImageResource(R.drawable.icon_openeyes_white);
                isBalanceVisible = false;
            } else {
                tvBalance.setText(formatBalance(primaryAccount));
                btnToggle.setImageResource(R.drawable.icon_closeeys_white);
                isBalanceVisible = true;
            }
        });
    }

    // ---------------------------------------------------------------------
    // FORMAT BALANCE
    // ---------------------------------------------------------------------
    private String formatBalance(Account account) {
        return String.format("%,d VND", account.getBalance());
    }

    // ---------------------------------------------------------------------
    // SHOPPING INFO
    // ---------------------------------------------------------------------
    private void showShoppingInfo() {
        if (getActivity() == null) return;

        new AlertDialog.Builder(getActivity())
                .setIcon(R.drawable.info)
                .setTitle("Shopping service")
                .setMessage(
                        "Shopping services are provided by external platforms.\n\n" +
                                "Coral Bank only provides payment services.\n\n" +
                                "Please contact the shopping platform for support."
                )
                .setNegativeButton("Close", (d, w) -> d.dismiss())
                .show();
    }

    //cash withdrawal
    private void showWithdrawInfo() {
        if (!isAdded()) return;

        new AlertDialog.Builder(requireContext())
                .setIcon(R.drawable.info)
                .setTitle("Cash Withdrawal")
                .setMessage(
                        "Cash withdrawals are available through Coral Bank ATMs.\n\n" +
                                "To withdraw physical cash, please visit the nearest Coral Bank ATM using the location service."
                )
                .setPositiveButton("Find nearest ATM", (dialog, which) -> {
                    // Navigate to Location / Map Fragment
                    requireActivity()
                            .getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragment_customer_container, new LocationFragment())
                            .addToBackStack(null)
                            .commit();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

}
