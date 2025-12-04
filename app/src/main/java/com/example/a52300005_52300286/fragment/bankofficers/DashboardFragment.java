package com.example.a52300005_52300286.fragment.bankofficers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.viewmodel.UserViewModel;

public class DashboardFragment extends Fragment {
    private UserViewModel userViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_officer_manage_rate, container, false);

        // Lấy ViewModel dùng chung với Activity
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);

        User user = userViewModel.getCurrentUser();


        return view;
    }
}
