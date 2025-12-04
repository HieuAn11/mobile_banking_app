package com.example.a52300005_52300286.fragment.customers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.UserViewModel;

public class CustomerProfileFragment extends Fragment {
    private UserViewModel userViewModel;
    private TextView tvName, tvMaskedNumber;

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_customer_profile, container, false);

        // Lấy ViewModel dùng chung với Activity
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);

        User user = SessionManager.getInstance().getUser();

        tvName = view.findViewById(R.id.tvName);
        tvMaskedNumber = view.findViewById(R.id.tvMaskedNumber);

        tvName.setText(user.getFullName());

        String masked = maskPhone(user.getPhone());
        tvMaskedNumber.setText(masked);

        return view;

    }
    String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;

        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 3);
    }

}
