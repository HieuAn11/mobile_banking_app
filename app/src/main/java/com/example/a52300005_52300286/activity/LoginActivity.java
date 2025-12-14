package com.example.a52300005_52300286.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.AccountViewModel;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.android.material.textfield.TextInputLayout;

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

        userViewModel.getUserLiveData().observe(this, user -> {
            if (user != null) {

                // Lưu tạm user vào session
                SessionManager.getInstance(this).setUser(user);

                // Load accounts
                accountViewModel.loadAccounts(user.getUid());

                // Quan sát account load xong
                accountViewModel.getAccounts().observe(this, accounts -> {
                    if (accounts != null) {
                        // Gán luôn vào user và session
                        user.setAccounts(accounts);

                        // Chuyển màn hình
                        Intent intent;
                        if ("bankofficer".equals(user.getRole())) {
                            intent = new Intent(this, BankOfficersActivity.class);
                        } else {
                            intent = new Intent(this, MainActivity.class);
                        }

                        startActivity(intent);
                        finish();
                    }
                });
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
            Toast.makeText(LoginActivity.this, "Login bth!", Toast.LENGTH_SHORT).show();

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
                Toast.makeText(LoginActivity.this, "Fingerprint success!", Toast.LENGTH_SHORT).show();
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

//    public class UserData {
//        public String email;
//        public String password;
//        public String fullName;
//        public String phone;
//        public String address;
//        public String CCCD;
//        public String role;
//
//        public UserData(String email, String password, String fullName, String phone,
//                        String address, String CCCD, String role) {
//            this.email = email;
//            this.password = password;
//            this.fullName = fullName;
//            this.phone = phone;
//            this.address = address;
//            this.CCCD = CCCD;
//            this.role = role;
//        }
//    }
//    List<UserData> sampleAccounts = Arrays.asList(
//            new UserData(
//                    "trleehan02@gmail.com", "user123", "Trương Lê Hiếu An",
//                    "0828828176", "HCM", "083412345678", "customer"
//            ),
//            new UserData(
//                    "tlebe@gmail.com", "user123", "Trần Lệ B",
//                    "0909556677", "Hà Nội", "024823456789", "customer"
//            ),
//            new UserData(
//                    "bankofficer@gmail.com", "admin123", "Phạm Quốc C",
//                    "0988112233", "Đà Nẵng", "079945612345", "bankofficer"
//            )
//    );
//    public void createAccountsSequentially(List<UserData> accounts) {
//        FirebaseAuth auth = FirebaseAuth.getInstance();
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//
//        createNext(0, accounts, auth, db);
//    }
//
//    private void createNext(int index, List<UserData> accounts,
//                            FirebaseAuth auth, FirebaseFirestore db) {
//
//        if (index >= accounts.size()) {
//            Log.d("CREATE", "Tất cả tài khoản đã tạo xong!");
//            return;
//        }
//
//        UserData user = accounts.get(index);
//
//        auth.createUserWithEmailAndPassword(user.phone + "@coralbank.com", user.password)
//                .addOnSuccessListener(result -> {
//                    String uid = result.getUser().getUid();
//
//                    Map<String, Object> data = new HashMap<>();
//                    data.put("fullName", user.fullName);
//                    data.put("email", user.email);
//                    data.put("phone", user.phone);
//                    data.put("address", user.address);
//                    data.put("CCCD", user.CCCD);
//                    data.put("create_at", System.currentTimeMillis());
//                    data.put("role", user.role);
//
//                    // Lưu Firestore
//                    db.collection("users").document(uid)
//                            .set(data)
//                            .addOnSuccessListener(aVoid -> {
//                                Log.d("CREATE", "Tạo user thành công: " + user.email);
//
//                                // Tạo user tiếp theo mà không cần signOut
//                                createNext(index + 1, accounts, auth, db);
//                            })
//                            .addOnFailureListener(e ->
//                                    Log.e("CREATE", "Lỗi lưu Firestore: " + e.getMessage())
//                            );
//
//                })
//                .addOnFailureListener(e ->
//                        Log.e("CREATE", "Lỗi tạo tài khoản: " + e.getMessage())
//                );
//    }

}