package com.example.a52300005_52300286.fragment.customers;

import static com.google.firebase.auth.PhoneAuthProvider.*;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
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
import androidx.lifecycle.ViewModelProvider;

import com.chaos.view.PinView;
import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.activity.FaceScanActivity;
import com.example.a52300005_52300286.models.Account;
import com.example.a52300005_52300286.models.CheckingAccount;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.AccountViewModel;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.text.NumberFormat;
import java.util.concurrent.TimeUnit;

public class CustomerTransferDetailActivity extends AppCompatActivity {

    ImageView btnBack;
    TextView txtAccountNumber, txtBalance;
    TextView txtBeneficiaryBank, txtBeneficiaryAccount;
    EditText edtAmount, edtContent;
    Button btnContinue;
    UserViewModel userViewModel;
    AccountViewModel accountViewModel;
    User user;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_transfer_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        txtAccountNumber = findViewById(R.id.txtAccountNumber);
        txtBalance = findViewById(R.id.txtBalance);

        txtBeneficiaryBank = findViewById(R.id.txtBeneficiaryBank);
        txtBeneficiaryAccount = findViewById(R.id.txtBeneficiaryAccount);
        edtAmount = findViewById(R.id.edtAmount);
        edtContent = findViewById(R.id.edtContent);

        btnContinue = findViewById(R.id.btnContinue);
        btnBack = findViewById(R.id.btnBack);


        edtAmount.setInputType(InputType.TYPE_CLASS_NUMBER);
        edtAmount.addTextChangedListener(new TextWatcher() {
            private String current = "";

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals(current)) {
                    edtAmount.removeTextChangedListener(this);

                    String cleanString = s.toString().replaceAll("[^\\d]", "");
                    if (!cleanString.isEmpty()) {
                        long parsed = Long.parseLong(cleanString);
                        String formatted = NumberFormat.getInstance().format(parsed);
                        current = formatted;
                        edtAmount.setText(formatted);
                        edtAmount.setSelection(formatted.length());
                    } else {
                        current = "";
                    }

                    edtAmount.addTextChangedListener(this);
                }
            }
        });

        // ViewModel
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Session
        SessionManager session = SessionManager.getInstance();
        user = session.getUser();

//        String accountNumber = txtAccountNumber.getText().toString();
//        String balance = txtBalance.getText().toString();
        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        accountViewModel.getAccounts().observe(this, accounts -> {
            Account checking = accountViewModel.getCheckingAccount();
            if (checking != null) {
                txtAccountNumber.setText(checking.getAccountId());
                txtBalance.setText(formatBalance(String.valueOf(checking.getBalance())) + " VND");
            }
        });

        accountViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());

        btnContinue.setOnClickListener(v -> openTransferConfirmation());

    }
    private String formatBalance(String balanceStr) {
        try {
            long balance = Long.parseLong(balanceStr);
            return String.format("%,d", balance);
        } catch (NumberFormatException e) {
            return balanceStr;
        }
    }

    public void openTransferConfirmation(){
        String beneficiaryBank = txtBeneficiaryBank.getText().toString();
        String beneficiaryAccount = txtBeneficiaryAccount.getText().toString();

        String amount = edtAmount.getText().toString();
        String content = edtContent.getText().toString();
        String accNum = txtAccountNumber.getText().toString();


        // Kiểm tra dữ liệu trước khi submit
//        if(amount.isEmpty() || beneficiaryBank.isEmpty() || beneficiaryAccount.isEmpty() || content.isEmpty()) {
//            Toast.makeText(this, "Add enough information to continue.", Toast.LENGTH_SHORT).show();
//            return;
//        }

        // Tạo intent và gửi data
        Intent intent = new Intent(this, TransferConfirmationActivity.class);
        intent.putExtra("beneficiaryBank", beneficiaryBank);
        intent.putExtra("beneficiaryAccount", beneficiaryAccount);
        intent.putExtra("amount", amount);
        intent.putExtra("content", content);
        intent.putExtra("accountNumber", accNum);


        startActivity(intent);
    }


}
