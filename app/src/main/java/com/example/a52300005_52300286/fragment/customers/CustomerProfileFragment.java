package com.example.a52300005_52300286.fragment.customers;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.BankOfficersActivity;
import com.example.a52300005_52300286.LoginActivity;
import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.firebase.auth.FirebaseAuth;

public class CustomerProfileFragment extends Fragment {
    private UserViewModel userViewModel;
    private TextView tvName, tvMaskedNumber, btnLogout;

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_customer_profile, container, false);

        // Lấy ViewModel dùng chung với Activity
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);

        User user = SessionManager.getInstance().getUser();

        tvName = view.findViewById(R.id.tvName);
        tvMaskedNumber = view.findViewById(R.id.tvMaskedNumber);
        btnLogout = view.findViewById(R.id.btnLogout);

        tvName.setText(user.getFullName());

        String masked = maskPhone(user.getPhone());
        tvMaskedNumber.setText(masked);

        btnLogout.setOnClickListener(v ->{
            new AlertDialog.Builder(requireContext())
                    .setTitle("Log out")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        FirebaseAuth.getInstance().signOut();
                        userViewModel.clearCurrentUser();

                        // Điều hướng về LoginActivity
                        startActivity(new Intent(requireActivity(), LoginActivity.class));
                        requireActivity().finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
                }
        );
        return view;

    }
    String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;

        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 3);
    }

}
