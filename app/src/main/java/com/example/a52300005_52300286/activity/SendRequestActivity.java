package com.example.a52300005_52300286.activity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.viewmodel.RequestViewModel;
import com.google.firebase.auth.FirebaseAuth;

public class SendRequestActivity extends AppCompatActivity {

    private RequestViewModel requestViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.send_request);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Spinner spinnerType = findViewById(R.id.spinnerRequestType);
        EditText edtDesc = findViewById(R.id.edtRequestDescription);
        Button btnSubmit = findViewById(R.id.btnSubmitRequest);
        ImageView btnBack = findViewById(R.id.btnBack_sendRequest);

        // ViewModel
        requestViewModel = new ViewModelProvider(this).get(RequestViewModel.class);

        // Back
        btnBack.setOnClickListener(v -> finish());

        // Submit
        btnSubmit.setOnClickListener(v -> {
            String type = spinnerType.getSelectedItem().toString();
            String desc = edtDesc.getText().toString().trim();

            if (desc.isEmpty()) {
                edtDesc.setError("Please enter description");
                return;
            }

            String userId = FirebaseAuth.getInstance().getUid();

            requestViewModel.createRequest(type, desc, userId);

            Toast.makeText(this, "Request sent!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
