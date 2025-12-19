package com.example.a52300005_52300286.fragment.customers;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.a52300005_52300286.R;

public class CustomerDashboardFragment extends Fragment {

    TextView tvUsername;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_customer_dashboard, container, false);

        tvUsername = view.findViewById(R.id.tvUserName);

        SharedPreferences prefs = requireContext().getSharedPreferences("login_prefs", getContext().MODE_PRIVATE);
        String savedName = prefs.getString("fullname", null);
        tvUsername.setText(savedName);
        //open transaction history link
        TextView btnTransactionHistory = view.findViewById(R.id.btnTransactionHistory);
        btnTransactionHistory.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_customer_container, new TransactionHistoryFragment())
                    .addToBackStack(null)
                    .commit();

        });

        //open accounts and cards link
        TextView btnAccountsAndCards = view.findViewById(R.id.btnAccountsCards);
        btnAccountsAndCards.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_customer_container, new AccountListFragment())
                    .addToBackStack(null)
                    .commit();

        });

        // OPEN TRANSFER DETAIL PAGE
        ImageView btnTransfer = view.findViewById(R.id.btnTransfer);
        btnTransfer.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerTransferDetailActivity.class);
            startActivity(intent);
        });

        //open utilities list page
        TextView tvSeeAllUtilities = view.findViewById(R.id.tvSeeUtilities);
        tvSeeAllUtilities.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerUtilitiesListActivity.class);
            startActivity(intent);
        });

        //open topup mobile page
        ImageView btnTopup = view.findViewById(R.id.btnTopup);
        btnTopup.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerTopupDetailsActivity.class);
            startActivity(intent);
        });

        //open electricity page
        ImageView btnECBill = view.findViewById(R.id.btnECBill);
        btnECBill.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerElectricityActivity.class);
            startActivity(intent);
        });

        //open water bill page
        ImageView btnWaterBill = view.findViewById(R.id.btnWaterBill);
        btnWaterBill.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerWaterActivity.class);
            startActivity(intent);
        });

        //open flight ticket page
        ImageView btnBookFlight = view.findViewById(R.id.btnBookFlight);
        btnBookFlight.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerFlightTicketActivity.class);
            startActivity(intent);
        });

        //open movie ticket page
        ImageView btnBookMovie = view.findViewById(R.id.btnBookMovie);
        btnBookMovie.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerMovieListActivity.class);
            startActivity(intent);
        });

        //open book hotel page
        ImageView btnBookHotel = view.findViewById(R.id.btnBookHotel);
        btnBookHotel.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CustomerHotelListActivity.class);
            startActivity(intent);
        });

        ImageView btnShopping = view.findViewById(R.id.btnShopping);
        btnShopping.setOnClickListener(v -> showShoppingInfo());

        return view;
    }

    private void showShoppingInfo() {
        if (getActivity() == null) return;

        new AlertDialog.Builder(getActivity())
                .setIcon(R.drawable.info)
                .setTitle("Shopping service")
                .setMessage(
                        "Shopping services are provided by external platforms such as Shopee, Lazada, and TikTok Shop.\n\n" +
                                "Coral Bank only provides payment methods and is not responsible for shopping-related issues.\n\n" +
                                "Please contact the shopping platform for further support."
                )
                .setNegativeButton("Close", (d, w) -> d.dismiss())
                .show();
    }
}
