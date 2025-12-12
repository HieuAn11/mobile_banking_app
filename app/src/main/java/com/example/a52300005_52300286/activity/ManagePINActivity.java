package com.example.a52300005_52300286.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.android.material.textfield.TextInputEditText;

public class ManagePINActivity extends AppCompatActivity {

    private UserViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.manage_pinactivity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextInputEditText edtOld = findViewById(R.id.edtOldPIN);
        TextInputEditText edtNew = findViewById(R.id.edtNewPIN);
        TextInputEditText edtConfirm = findViewById(R.id.edtConfirmPIN);
        Button btnSubmit = findViewById(R.id.btnChangePIN);
        TextView tvRules = findViewById(R.id.tvPINRules);
        ImageView btnBack = findViewById(R.id.btnBack);

        viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Observe status
        viewModel.getChangePinStatus().observe(this, status -> {
            Toast.makeText(this, status, Toast.LENGTH_SHORT).show();
        });

        btnBack.setOnClickListener(v -> finish());
        // Click submit
        btnSubmit.setOnClickListener(v -> {
            String oldPin = edtOld.getText().toString();
            String newPin = edtNew.getText().toString();
            String confirmPin = edtConfirm.getText().toString();

            SessionManager session = SessionManager.getInstance(this);
            User user = session.getUser();

            if (newPin.length() != 6 || !newPin.matches("\\d{6}")) {
                Toast.makeText(this, "PIN must be exactly 6 digits", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.changePin(user.getUid(), oldPin, newPin, confirmPin);
        });
    }
}