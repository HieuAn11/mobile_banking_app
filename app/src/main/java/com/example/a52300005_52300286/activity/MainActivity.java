package com.example.a52300005_52300286.activity;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.fragment.customers.AccountListFragment;
import com.example.a52300005_52300286.fragment.customers.CustomerDashboardFragment;
import com.example.a52300005_52300286.fragment.customers.CustomerProfileFragment;
import com.example.a52300005_52300286.fragment.customers.LocationFragment;
import com.example.a52300005_52300286.fragment.customers.TransactionHistoryFragment;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.AccountViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    //variable declaration
    AccountViewModel accountViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        //opening the relatable tabs for bottom nav
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        // Default Dashboard
        loadFragment(new CustomerDashboardFragment());
        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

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
    @Override
    public void onResume() {
        super.onResume();

        User user = SessionManager.getInstance().getUser();
        if (user != null) {
            accountViewModel.loadAccounts(user.getUid());
        }
    }

}