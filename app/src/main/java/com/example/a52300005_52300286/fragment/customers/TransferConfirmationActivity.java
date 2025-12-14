package com.example.a52300005_52300286.fragment.customers;

import static com.google.firebase.auth.PhoneAuthProvider.verifyPhoneNumber;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.chaos.view.PinView;
import com.example.a52300005_52300286.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.FirebaseException;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public class TransferConfirmationActivity extends AppCompatActivity {

    Button btnConfirm;
    private ImageView btnBack;
    TextView tvTransferAccountNumber, tvReceipentAccountNumber;
    TextView tvReceipentName, receipentBank;

    TextView tvTransferContent, tvTransferAmount;

    private FirebaseAuth auth;
    private String verificationId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_transfer_confirmation);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        auth = FirebaseAuth.getInstance();

        tvTransferAccountNumber = findViewById(R.id.tvTransferAccountNumber);
        tvReceipentAccountNumber = findViewById(R.id.tvReceipentAccountNumber);
        tvTransferAmount = findViewById(R.id.tvTransferAmount);
        tvTransferContent = findViewById(R.id.tvTransferContent);
        tvReceipentName = findViewById(R.id.tvReceipentName);
        receipentBank = findViewById(R.id.receipentBank);

        btnConfirm = findViewById(R.id.btnConfirm);
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        String beneficiaryBank = getIntent().getStringExtra("beneficiaryBank");
        String beneficiaryAccount = getIntent().getStringExtra("beneficiaryAccount");
        String amount = getIntent().getStringExtra("amount");
        String content = getIntent().getStringExtra("content");
        String accNum = getIntent().getStringExtra("accountNumber");


        // Gán lên TextView
        receipentBank.setText(beneficiaryBank);
        tvReceipentAccountNumber.setText(beneficiaryAccount);
        tvTransferAccountNumber.setText(accNum);
        tvTransferAmount.setText(amount);
        tvTransferContent.setText(content);

        btnConfirm.setOnClickListener(v -> {

            showPinBottomSheet();
            sendOtp();

        });
    }

    private void sendOtp(){
        SharedPreferences prefs = getSharedPreferences("login_prefs", MODE_PRIVATE);
        String savedPhone = prefs.getString("phone", null);
        if (!savedPhone.startsWith("+")) {
            savedPhone = "+84" + savedPhone.substring(1);
        }

        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(auth)
                        .setPhoneNumber(savedPhone)       // Số điện thoại cần gửi OTP
                        .setTimeout(60L, TimeUnit.SECONDS) // Thời gian chờ OTP
                        .setActivity(this)                 // Activity hiện tại
                        .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                            @Override
                            public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                                // Tự động nhận OTP
                            }

                            @Override
                            public void onVerificationFailed(@NonNull FirebaseException e) {
                                Toast.makeText(TransferConfirmationActivity.this, "OTP delivery failed.: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onCodeSent(@NonNull String verId,
                                                   @NonNull PhoneAuthProvider.ForceResendingToken token) {
                                super.onCodeSent(verId, token);
                                // Lưu verificationId để xác thực OTP sau này
                                verificationId = verId;
                            }
                        })
                        .build();
        verifyPhoneNumber(options);
    }
    private void verifyOtp(String otpCode) {
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otpCode);
        auth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Verification successful", Toast.LENGTH_SHORT).show();
                        // Neu thanh cong -> kiem tra face neu giao dich tren 10tr
                    } else {
                        Toast.makeText(this, "OTP không đúng", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showPinBottomSheet() {

        String amountStr = tvTransferAmount.getText().toString();
        // Loại bỏ dấu chấm hoặc dấu phẩy
        amountStr = amountStr.replaceAll("[.,]", "");

        long amount = Long.parseLong(amountStr);
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_pin, null);
        dialog.setContentView(view);
        dialog.show();

        PinView pinView = view.findViewById(R.id.pinView);
        Button btnConfirm = view.findViewById(R.id.btnConfirm);

        btnConfirm.setOnClickListener(v -> {
            String pin = pinView.getText().toString();

            if (pin.length() < 6) {
                Toast.makeText(this, "Enter all 6 numbers", Toast.LENGTH_SHORT).show();
                return;
            }
            verifyOtp(pin);
        });
    }
}
