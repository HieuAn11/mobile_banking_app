package com.example.a52300005_52300286;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.a52300005_52300286.fragment.bankofficers.CreateCustomerFragment;
import com.example.a52300005_52300286.fragment.bankofficers.DashboardFragment;
import com.example.a52300005_52300286.fragment.bankofficers.ManageRateFragment;
import com.example.a52300005_52300286.fragment.bankofficers.ModifyCustomerFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BankOfficersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bank_officers);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        BottomNavigationView bottomNav = findViewById(R.id.officerBottomNav);

        // Load mặc định Dashboard
        loadFragment(new DashboardFragment());

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            int id = item.getItemId();

            if (id == R.id.nav_dashboard) {
                fragment = new DashboardFragment();
            } else if (id == R.id.nav_rate) {
                fragment = new ManageRateFragment();
            } else if (id == R.id.nav_request) {
                fragment = new ModifyCustomerFragment();
            } else if (id == R.id.nav_create) {
                fragment = new CreateCustomerFragment();
            }

            return loadFragment(fragment);
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.officer_fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }

}