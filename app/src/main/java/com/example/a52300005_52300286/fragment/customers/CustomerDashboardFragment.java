package com.example.a52300005_52300286.fragment.customers;

import android.content.Intent;
import android.media.Image;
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

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_customer_dashboard, container, false);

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

        //open transfer confirmation
        Button btnContinue = view.findViewById(R.id.btnContinue);
        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), TransferConfirmationActivity.class);
            startActivity(intent);
        });

        return view;
    }
}
