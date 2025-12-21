package com.example.a52300005_52300286.activity;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.AccountViewModel;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

import java.util.concurrent.Executor;

public class LoginActivity extends AppCompatActivity {

    Button btnLogin;
    private EditText edtPhone, edtPassword;

    private TextView tvWelcome;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnFingerprintLogin = findViewById(R.id.btnFingerprintLogin);

        btnLogin = findViewById(R.id.btnLogin);
        edtPhone = findViewById(R.id.edtPhone);
        edtPassword = findViewById(R.id.edtPassword);
        tvWelcome = findViewById(R.id.tvWelcome);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        SharedPreferences prefs = getSharedPreferences("login_prefs", MODE_PRIVATE);
        String savedName = prefs.getString("fullname", null);
        String savedPhone = prefs.getString("phone", null);
        String savedPassword = prefs.getString("password", null);
        boolean isFingerprintEnabled = prefs.getBoolean("fingerprint_enabled", false);

        if (savedPhone != null && savedPassword != null && isFingerprintEnabled) {
            tvWelcome.setText(String.format("Welcome, %s", savedName != null ? savedName : ""));
            btnFingerprintLogin.setVisibility(View.VISIBLE);
            btnFingerprintLogin.setOnClickListener(v -> showFingerprintPrompt());
        } else {
            btnFingerprintLogin.setVisibility(View.GONE);
        }

        AccountViewModel accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        userViewModel.getUserLiveData().observe(this, new Observer<User>() {
            boolean alreadyNavigated = false; // flag

            @Override
            public void onChanged(User user) {
                if (user != null && !alreadyNavigated) {
                    alreadyNavigated = true; // chỉ cho phép 1 lần
                    SessionManager.getInstance(LoginActivity.this).setUser(user);
                    accountViewModel.loadAccounts(user.getUid());

                    accountViewModel.getAccounts().observe(LoginActivity.this, accounts -> {
                        if (accounts != null) {
                            user.setAccounts(accounts);
                            Intent intent;
                            if ("bankofficer".equals(user.getRole())) {
                                intent = new Intent(LoginActivity.this, BankOfficersActivity.class);
                            } else {
                                intent = new Intent(LoginActivity.this, MainActivity.class);
                            }
                            startActivity(intent);
                            finish();
                        }
                    });
                }
            }
        });


        userViewModel.getErrorLiveData().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        btnLogin.setOnClickListener(v -> {
            String phone = edtPhone.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter your phone number and password", Toast.LENGTH_SHORT).show();
                return;
            }

            userViewModel.login(phone, password);


        });

    }
    // Hàm setup Fingerprint
    private void showFingerprintPrompt() {
        SharedPreferences prefs = getSharedPreferences("login_prefs", MODE_PRIVATE);
        String phone = prefs.getString("phone", null);
        String password = prefs.getString("password", null);

        if (phone == null || password == null) {
            Toast.makeText(this, "No saved credentials for fingerprint login", Toast.LENGTH_SHORT).show();
            return;
        }

        BiometricManager biometricManager = BiometricManager.from(this);
        if (biometricManager.canAuthenticate() != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this, "Device does not support fingerprint", Toast.LENGTH_SHORT).show();
            return;
        }

        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
//                Toast.makeText(LoginActivity.this, "Fingerprint success!", Toast.LENGTH_SHORT).show();
                userViewModel.login(phone, password);
            }

            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Toast.makeText(LoginActivity.this, "Authentication error: " + errString, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(LoginActivity.this, "Fingerprint failed", Toast.LENGTH_SHORT).show();
            }
        });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Login with Fingerprint")
                .setSubtitle("Authenticate to login")
                .setNegativeButtonText("Cancel")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }





}