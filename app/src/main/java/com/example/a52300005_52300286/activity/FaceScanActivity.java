package com.example.a52300005_52300286.activity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.ImageCapture;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.view.FaceOverlayView;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.IOException;

public class FaceScanActivity extends AppCompatActivity {

    private UserViewModel viewModel;
    private PreviewView previewView;
    private Button btnCapture;
    FaceOverlayView overlayView;
    private int faceErrorCount = 0;
    private static final int MAX_FACE_ERROR = 3;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_face_scan);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        previewView = findViewById(R.id.previewView);
        btnCapture = findViewById(R.id.btnCapture);
        overlayView = findViewById(R.id.faceOverlay);
        String uid = getIntent().getStringExtra("uid");
        boolean isTransaction =
                getIntent().getBooleanExtra("isTransaction", false);


        viewModel = new ViewModelProvider(this).get(UserViewModel.class);
        try {
            viewModel.initFaceService();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {

            startCameraIfPermitted();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    1001
            );
        }



        btnCapture.setOnClickListener(v -> {
            if (isTransaction) {
                viewModel.verifyFace(this, uid);
            } else {
                viewModel.captureFace(this, uid);
            }
        });


        viewModel.getFaceUploadSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this,
                        "Face registered successfully",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        viewModel.getFaceVerifySuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(this,
                        "Face verified successfully",
                        Toast.LENGTH_SHORT).show();

                setResult(RESULT_OK); // 🔥 QUAN TRỌNG
                finish();
            }
        });


        viewModel.getFaceError().observe(this, msg -> {
            faceErrorCount++;

            Toast.makeText(this,
                    msg + " (" + faceErrorCount + "/3)",
                    Toast.LENGTH_SHORT).show();

            if (faceErrorCount >= MAX_FACE_ERROR) {
                Toast.makeText(this,
                        "Too many failed attempts. Transaction canceled.",
                        Toast.LENGTH_LONG).show();

                setResult(RESULT_CANCELED);
                finish(); // 👈 tự out
            }
        });


        viewModel.isFaceInFrame().observe(this, isValid -> {

            if (Boolean.TRUE.equals(isValid)) {
                btnCapture.setEnabled(true);
                btnCapture.setAlpha(1f);
            } else {
                btnCapture.setEnabled(false);
                btnCapture.setAlpha(0.5f);
            }
        });


        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1001
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            startCameraIfPermitted();
        } else {
            Toast.makeText(this,
                    "Camera permission is required",
                    Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    private void startCameraIfPermitted() {
        viewModel.startCamera(
                this,
                this,
                previewView,
                overlayView,
                viewModel
        );    }

}