package com.example.a52300005_52300286.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.fragment.bankofficers.ListCustomerFragment;
import com.example.a52300005_52300286.fragment.bankofficers.DashboardFragment;
import com.example.a52300005_52300286.fragment.bankofficers.ManageRateFragment;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class BankOfficersActivity extends AppCompatActivity {

    private UserViewModel userViewModel;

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
        BottomNavigationView bottomNavigationView = findViewById(R.id.officerBottomNav);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        View bottomNav = findViewById(R.id.officerBottomNav);

        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (v, insets) -> {
            // Không cho BottomNavigationView nhận padding theo navigation bar
            return WindowInsetsCompat.CONSUMED;
        });

        // Load mặc định Dashboard
        loadFragment(new DashboardFragment());

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            int id = item.getItemId();

            if (id == R.id.nav_dashboard) {
                fragment = new DashboardFragment();
            } else if (id == R.id.nav_rate) {
                fragment = new ManageRateFragment();
            } else if (id == R.id.nav_create) {
                fragment = new ListCustomerFragment();
            } else if (id == R.id.nav_logout) {
                new AlertDialog.Builder(this)
                        .setTitle("Log out")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            SessionManager.getInstance().clearSession();
                            FirebaseAuth.getInstance().signOut();

                            SharedPreferences prefs = getSharedPreferences("login_prefs", MODE_PRIVATE);
                            prefs.edit().clear().apply();

                            userViewModel.reset();

                            Intent intent = new Intent(BankOfficersActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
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