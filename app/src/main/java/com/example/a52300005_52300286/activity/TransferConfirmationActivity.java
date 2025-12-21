package com.example.a52300005_52300286.activity;

import static com.google.firebase.auth.PhoneAuthProvider.verifyPhoneNumber;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.chaos.view.PinView;
import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.utils.SmartOtpUtil;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.FirebaseException;
import com.example.a52300005_52300286.models.User;


import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class TransferConfirmationActivity extends AppCompatActivity {

    Button btnConfirm;
    private ImageView btnBack;
    TextView tvTransferAccountNumber, tvReceipentAccountNumber;
    TextView tvReceipentName, receipentBank, receipentBankDetails;

    TextView tvTransferContent, tvTransferAmount;
    CheckBox btnCheckAuthenticaiton;
    private UserViewModel userViewModel;
    private User user;
    private FirebaseAuth auth;
    private String verificationId;
    private static final String SMART_OTP_SECRET = "BANK_APP_SECRET_2025";
    private CountDownTimer otpTimer;

    private String beneficiaryBank;
    private String beneficiaryBankDetails;
    private String beneficiaryAccount;
    private String beneficiaryName;
    private String amountNum;
    private String content;
    private String accNum;
    private String userId;

    private long balance, amount;
    public static final String TX_TYPE_TRANSFER = "TRANSFER";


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
        receipentBankDetails = findViewById(R.id.receipentBankDetails);

        btnCheckAuthenticaiton = findViewById(R.id.btnCheckAuthenticaiton);
        btnConfirm = findViewById(R.id.btnConfirm);
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        beneficiaryBank = getIntent().getStringExtra("beneficiaryBank");
        beneficiaryBankDetails = getIntent().getStringExtra("beneficiaryBankDetails");
        beneficiaryAccount = getIntent().getStringExtra("beneficiaryAccount");
        beneficiaryName = getIntent().getStringExtra("beneficiaryName");
        amountNum = getIntent().getStringExtra("amount");
        content = getIntent().getStringExtra("content");
        accNum = getIntent().getStringExtra("accountNumber");
        balance = getIntent().getLongExtra("balance", 0);
        // ViewModel
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Session
        SessionManager session = SessionManager.getInstance(this);
        user = session.getUser();
        userId = user.getUid();
        // Gán lên TextView
        receipentBankDetails.setText(beneficiaryBankDetails);
        receipentBank.setText(beneficiaryBank);
        tvReceipentAccountNumber.setText(beneficiaryAccount);
        tvTransferAccountNumber.setText(accNum);
        tvTransferAmount.setText(amountNum);
        tvTransferContent.setText(content);
        tvReceipentName.setText(beneficiaryName);

        btnConfirm.setOnClickListener(v -> {

            String amountStr = amountNum;
            // Loại bỏ dấu chấm hoặc dấu phẩy
            amountStr = Objects.requireNonNull(amountStr).replaceAll("[.,]", "");

            amount = Long.parseLong(amountStr);

            if (btnCheckAuthenticaiton.isChecked()) {
                showPinBottomSheet(amount);
            } else {
                showOtpDialog(amount);
            }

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
                        .setTimeout(30L, TimeUnit.SECONDS) // Thời gian chờ OTP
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
    private void verifyOtp(String otpCode, long amount) {

        PhoneAuthCredential credential =
                PhoneAuthProvider.getCredential(verificationId, otpCode);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUser.linkWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                        // UID KHÔNG ĐỔI
                        String uid = task.getResult().getUser().getUid();
                        Log.d("AUTH", "Linked phone, UID = " + uid);

                        Toast.makeText(this, "Verification successful", Toast.LENGTH_SHORT).show();

                        // ===== LOGIC CHUYỂN TIỀN =====
                        if (amount >= 10000000) {
                            Intent intent = new Intent(this, FaceScanActivity.class);
                            intent.putExtra("uid", uid);
                            intent.putExtra("isTransaction", true);
                            faceVerifyLauncher.launch(intent);
                        } else {
                            createTransaction();
                        }

                    } else {
                        Exception e = task.getException();

                        Toast.makeText(this,
                                "OTP verification failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }



    private void showSmartOtpDialog(long amount) {

        lastTimeStep = -1;
        View view = getLayoutInflater().inflate(R.layout.dialog_smart_otp, null);
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setView(view)
                .setCancelable(false);

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        TextView tvCountdown = view.findViewById(R.id.tvCountdown);
        PinView pinOtp = view.findViewById(R.id.pinOtp);
        Button btnConfirm = view.findViewById(R.id.btnVerifyOtp);
        ImageView btnClose = view.findViewById(R.id.btnClose);

        String secret = userId + "_BANK_2025_SECRET";

        updateOtp(pinOtp, tvCountdown, secret);

        CountDownTimer timer = new CountDownTimer(10000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long sec = millisUntilFinished / 1000;
                tvCountdown.setText("The OTP will expire in " + sec + "s");

                updateOtp(pinOtp, tvCountdown, secret);

            }

            @Override
            public void onFinish() {
                dialog.dismiss();
            }
        }.start();

        btnConfirm.setOnClickListener(v -> {

            String inputOtp = pinOtp.getText().toString();

            boolean valid = SmartOtpUtil.verifyTotp(secret, inputOtp);

            if (!valid) {
                Toast.makeText(this, "Smart OTP invalid", Toast.LENGTH_SHORT).show();
                return;
            }


            timer.cancel();
            dialog.dismiss();

            Toast.makeText(this, "Smart OTP hợp lệ", Toast.LENGTH_SHORT).show();

            // THỰC HIỆN CHUYỂN TIỀN
            if (amount >= 10000000) {
                Intent intent = new Intent(this, FaceScanActivity.class);
                intent.putExtra("uid", userId);
                intent.putExtra("isTransaction", true);

                faceVerifyLauncher.launch(intent);

            }else{
                createTransaction();
                finish();
            }

        });
        // ===== Close dialog =====
        btnClose.setOnClickListener(v -> {
            if (otpTimer != null) otpTimer.cancel();
            dialog.dismiss();
        });
    }

    private long lastTimeStep = -1;

    private void updateOtp(PinView pinOtp, TextView tvCountdown, String secret) {

        long now = System.currentTimeMillis() / 1000;
        long timeStep = now / 5;

        if (timeStep != lastTimeStep) {
            lastTimeStep = timeStep;

            String otp = SmartOtpUtil.generateTotp(secret);
            pinOtp.setText(otp);

        }

        long remain = 5 - (now % 5);
        tvCountdown.setText("The OTP expires after: " + remain + "s");
    }


    // Smart OTP
    private void showPinBottomSheet(long amount) {

        userViewModel.resetPinState();

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_pin, null);
        dialog.setContentView(view);
        dialog.show();

        PinView pinView = view.findViewById(R.id.pinView);
        Button btnConfirm = view.findViewById(R.id.btnConfirm);

        userViewModel.getPinValid().observe(this, isValid -> {
            if (Boolean.TRUE.equals(isValid)) {
                dialog.dismiss();

                //  PIN đúng → gọi Smart OTP
                showSmartOtpDialog(amount);
            }
        });

        userViewModel.getPinError().observe(this, message -> {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });

        btnConfirm.setOnClickListener(v -> {
            String pin = pinView.getText().toString();

            if (pin.length() < 6) {
                Toast.makeText(this, "Enter all 6 numbers", Toast.LENGTH_SHORT).show();
                return;
            }

            if (user != null) {
                userViewModel.checkPin(userId, pin);
            } else {
                Toast.makeText(this, "User not loaded yet", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showOtpDialog(long amount) {

        sendOtp(); //  gửi OTP SMS ngay khi mở dialog

        View view = getLayoutInflater().inflate(R.layout.dialog_otp, null);
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setView(view)
                .setCancelable(false);

        AlertDialog dialog = builder.create();
        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        PinView pinOtp = view.findViewById(R.id.pinOtp);
        Button btnVerifyOtp = view.findViewById(R.id.btnVerifyOtp);
        TextView tvCountdown = view.findViewById(R.id.tvCountdown);
        ImageView btnClose = view.findViewById(R.id.btnClose);

        // ===== Countdown 30s =====
        otpTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long sec = millisUntilFinished / 1000;
                tvCountdown.setText("The OTP can be resent after: " + sec + "s");
                tvCountdown.setEnabled(false);
            }

            @Override
            public void onFinish() {
                tvCountdown.setText("Resend OTP");
                tvCountdown.setEnabled(true);
            }
        }.start();

        // ===== Click resend OTP =====
        tvCountdown.setOnClickListener(v -> {
            if (tvCountdown.isEnabled()) {
                sendOtp();
                otpTimer.start();
            }
        });

        // ===== Verify OTP =====
        btnVerifyOtp.setOnClickListener(v -> {
            String otp = pinOtp.getText().toString();

            if (otp.length() < 6) {
                Toast.makeText(this, "Enter all 6 numbers", Toast.LENGTH_SHORT).show();
                return;
            }

            verifyOtp(otp, amount);
            otpTimer.cancel();
            dialog.dismiss();
        });

        // ===== Close dialog =====
        btnClose.setOnClickListener(v -> {
            if (otpTimer != null) otpTimer.cancel();
            dialog.dismiss();
        });
    }
    private ActivityResultLauncher<Intent> faceVerifyLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            // FACE VERIFY OK → TẠO TRANSACTION
                            createTransaction();
                        } else {
                            Toast.makeText(
                                    this,
                                    "Face verification failed",
                                    Toast.LENGTH_SHORT
                            ).show();
                            finish();
                        }
                    }
            );

    private void createTransaction() {

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        if (userId == null) return;

        long transferAmount =
                Long.parseLong(amountNum.replaceAll("[^0-9]", ""));

        DocumentReference senderAccountRef =
                db.collection("accounts").document(accNum);

        DocumentReference receiverAccountRef =
                db.collection("accounts").document(beneficiaryAccount);

        db.runTransaction(transaction -> {

            // 1️⃣ READ – LẤY TẤT CẢ DOCUMENT TRƯỚC
            DocumentSnapshot senderSnap =
                    transaction.get(senderAccountRef);

            DocumentSnapshot receiverSnap =
                    transaction.get(receiverAccountRef);

            if (!senderSnap.exists())
                throw new FirebaseFirestoreException(
                        "Sender account not found",
                        FirebaseFirestoreException.Code.ABORTED);

            boolean receiverExists = receiverSnap.exists();

            long senderBalance =
                    senderSnap.getLong("balance") != null
                            ? senderSnap.getLong("balance")
                            : 0;

            if (senderBalance < transferAmount)
                throw new FirebaseFirestoreException(
                        "Insufficient funds",
                        FirebaseFirestoreException.Code.ABORTED);

            long receiverBalance = 0;
            if (receiverExists) {
                receiverBalance =
                        receiverSnap.getLong("balance") != null
                                ? receiverSnap.getLong("balance")
                                : 0;
            }

            // 2️⃣ TÍNH TOÁN
            long senderNewBalance = senderBalance - transferAmount;
            long receiverNewBalance = receiverBalance + transferAmount;

            // 3️⃣ WRITE – UPDATE / SET
            transaction.update(senderAccountRef,
                    "balance", senderNewBalance);

            if (receiverExists) {
                transaction.update(receiverAccountRef,
                        "balance", receiverNewBalance);
            }

            // TX OUT
            Map<String, Object> txOut = new HashMap<>();
            txOut.put("uid", userId);
            txOut.put("accountNumber", accNum);
            txOut.put("direction", "OUT");
            txOut.put("type", TX_TYPE_TRANSFER);
            txOut.put("counterAccount", beneficiaryAccount);
            txOut.put("amount", transferAmount);
            txOut.put("balanceAfter", senderNewBalance);
            txOut.put("content", content);
            txOut.put("receiverExists", receiverExists);
            txOut.put("status", receiverExists ? "SUCCESS" : "SENT_NO_RECEIVER");
            txOut.put("createdAt", FieldValue.serverTimestamp());

            transaction.set(
                    db.collection("transactions").document(),
                    txOut
            );

            // TX IN
            if (receiverExists) {

                String receiverUid = receiverSnap.getString("userId");
                if (receiverUid == null)
                    throw new FirebaseFirestoreException(
                            "Receiver uid missing",
                            FirebaseFirestoreException.Code.ABORTED
                    );

                Map<String, Object> txIn = new HashMap<>();
                txIn.put("uid", receiverUid);
                txIn.put("accountNumber", beneficiaryAccount);
                txIn.put("direction", "IN");
                txIn.put("type", TX_TYPE_TRANSFER);
                txIn.put("counterAccount", accNum);
                txIn.put("amount", transferAmount);
                txIn.put("balanceAfter", receiverNewBalance);
                txIn.put("content", content);
                txIn.put("status", "SUCCESS");
                txIn.put("createdAt", FieldValue.serverTimestamp());

                transaction.set(
                        db.collection("transactions").document(),
                        txIn
                );
            }

            return null;
        }).addOnSuccessListener(v -> {

            Toast.makeText(this,
                    "Transfer successful",
                    Toast.LENGTH_SHORT).show();

            // 🔥 QUAY VỀ DASHBOARD
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );
            startActivity(intent);
            finish();
        }).addOnFailureListener(e -> {
            Log.e("TX_FAIL", "Transaction failed", e);

            Toast.makeText(
                    this,
                    e.getClass().getSimpleName() + ": " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        });

    }



}
