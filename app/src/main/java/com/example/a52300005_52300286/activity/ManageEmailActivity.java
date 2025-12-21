package com.example.a52300005_52300286.activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.UserViewModel;

public class ManageEmailActivity extends AppCompatActivity {

    private EditText edtEmail, edtConfirmEmail;
    private Button btnChangeEmail;
    private ImageView btnBack;
    private UserViewModel viewModel;
    String userId;

    User user;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manage_email);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        SessionManager session = SessionManager.getInstance();
        user = session.getUser();
        userId = user.getUid();
        // Khởi tạo UI
        edtEmail = findViewById(R.id.edtEmail);
        edtConfirmEmail = findViewById(R.id.edtConfirmEmail);
        btnChangeEmail = findViewById(R.id.btnChangeEmail);
        btnBack = findViewById(R.id.btnBack);

        // ViewModel
        viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        btnBack.setOnClickListener(v -> finish());

        btnChangeEmail.setOnClickListener(v -> handleChangeEmail());

        observeViewModel();
    }

    private void handleChangeEmail() {
        String email = edtEmail.getText().toString().trim();
        String confirm = edtConfirmEmail.getText().toString().trim();

        if (email.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.equals(confirm)) {
            Toast.makeText(this, "Emails do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.changeEmail(email, userId);
    }

    private void observeViewModel() {
        viewModel.getChangeEmailStatus().observe(this, status -> {
            if (status == null) return;

            if (status.equals("success")) {
                Toast.makeText(this, "Email updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error: " + status, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
