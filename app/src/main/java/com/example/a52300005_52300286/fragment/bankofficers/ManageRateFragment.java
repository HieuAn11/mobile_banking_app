package com.example.a52300005_52300286.fragment.bankofficers;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.viewmodel.AccountViewModel;


public class ManageRateFragment extends Fragment {
    private TextView txtRegularCurrent, txtRegularDelta;
    private EditText editRegularNew;
    private Button btnSaveRates;

    private double currentRate; // hiện tại 3.5%
    private double newRate = 0;
    private AccountViewModel accountViewModel;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_officer_manage_rate, container, false);
        // Bind views
        txtRegularCurrent = view.findViewById(R.id.txtRegularCurrent);
        editRegularNew = view.findViewById(R.id.editRegularNew);
        txtRegularDelta = view.findViewById(R.id.txtRegularDelta);
        btnSaveRates = view.findViewById(R.id.btnSaveRates);
        accountViewModel =
                new ViewModelProvider(this)
                        .get(AccountViewModel.class);
        accountViewModel.loadSavingRate();
        accountViewModel.getCurrentSavingRate().observe(
                getViewLifecycleOwner(),
                rate -> {
                    currentRate = rate;
                    txtRegularCurrent.setText("Current: " + currentRate + "%");
                }
        );

        editRegularNew.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String input = s.toString().trim();

                if (!input.isEmpty()) {
                    try {
                        newRate = Double.parseDouble(input);

                        double delta = newRate - currentRate;

                        txtRegularDelta.setText(
                                String.format("Change: %+.2f%%", delta)
                        );

                    } catch (NumberFormatException e) {
                        txtRegularDelta.setText("Change: 0%");
                    }
                } else {
                    txtRegularDelta.setText("Change: 0%");
                }
            }

        });

        accountViewModel.getUpdateSuccess().observe(
                getViewLifecycleOwner(),
                success -> {
                    if (Boolean.TRUE.equals(success)) {
                        Toast.makeText(
                                getContext(),
                                "Saving rate updated successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        accountViewModel.clearUpdateState();
                    }
                }
        );

        accountViewModel.getUpdateError().observe(
                getViewLifecycleOwner(),
                msg -> {
                    if (msg != null) {
                        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
                        accountViewModel.clearUpdateState();
                    }
                }
        );


        // Handle save button
        btnSaveRates.setOnClickListener(v -> {
            if (newRate <= 0) {
                Toast.makeText(getContext(), "Enter valid new rate", Toast.LENGTH_SHORT).show();
                return;
            }

            accountViewModel.updateSavingRate(newRate);

            currentRate = newRate;
            txtRegularCurrent.setText("Current: " + currentRate + "%");
            editRegularNew.setText("");
            txtRegularDelta.setText("Change: 0%");
        });


        return view;
    }
}