package com.example.a52300005_52300286.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseUser;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputEditText edtOldPassword, edtNewPassword, edtConfirmPassword;
    private Button btnChangePassword;
    private UserViewModel userViewModel;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.change_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        edtOldPassword = findViewById(R.id.edtOldPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnChangePassword = findViewById(R.id.btnChangePassword);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);


        findViewById(R.id.btnBack_changePassword).setOnClickListener(v -> finish());

        btnChangePassword.setOnClickListener(v -> changePassword());
    }

    private void changePassword() {
        String oldPass = edtOldPassword.getText().toString().trim();
        String newPass = edtNewPassword.getText().toString().trim();
        String confirmPass = edtConfirmPassword.getText().toString().trim();

        // Validate input
        if (oldPass.isEmpty()) {
            edtOldPassword.setError("Enter current password");
            return;
        }
        if (newPass.isEmpty()) {
            edtNewPassword.setError("Enter new password");
            return;
        }
        if (!newPass.equals(confirmPass)) {
            edtConfirmPassword.setError("Passwords do not match");
            return;
        }
        if (!isStrongPassword(newPass)) {
            Toast.makeText(this, "Password is too weak", Toast.LENGTH_SHORT).show();
            return;
        }

        changePassword(oldPass, newPass);
    }

    // Kiểm tra độ mạnh mật khẩu
    private boolean isStrongPassword(String password) {
        return password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%^&+*=!?]).{8,}$");
    }
    private void changePassword(String oldPass, String newPass) {
        userViewModel.changePassword(oldPass, newPass).observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Password changed successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {

                Toast.makeText(this, "Incorrect old password or system error.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
