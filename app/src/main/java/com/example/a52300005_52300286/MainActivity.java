package com.example.a52300005_52300286;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.fragment.bankofficers.CreateAccountFragment;
import com.example.a52300005_52300286.fragment.bankofficers.DashboardFragment;
import com.example.a52300005_52300286.fragment.bankofficers.ManageRateFragment;
import com.example.a52300005_52300286.fragment.customers.AccountListFragment;
import com.example.a52300005_52300286.fragment.customers.CustomerDashboardFragment;
import com.example.a52300005_52300286.fragment.customers.CustomerProfileFragment;
import com.example.a52300005_52300286.fragment.customers.LocationFragment;
import com.example.a52300005_52300286.fragment.customers.TransactionHistoryFragment;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    //variable declaration
    private UserViewModel userViewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        User currentUser = userViewModel.getCurrentUser();

        //opening the relatable tabs for bottom nav
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        // Default Dashboard
        loadFragment(new CustomerDashboardFragment());

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                fragment = new CustomerDashboardFragment();
            } else if (id == R.id.nav_accounts) {
                fragment = new AccountListFragment();
            } else if (id == R.id.nav_history) {
                fragment = new TransactionHistoryFragment();
            } else if (id == R.id.nav_location) {
                fragment = new LocationFragment();
            }else if (id == R.id.nav_profile) {
                fragment = new CustomerProfileFragment();
            }

            return loadFragment(fragment);
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_customer_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }



}