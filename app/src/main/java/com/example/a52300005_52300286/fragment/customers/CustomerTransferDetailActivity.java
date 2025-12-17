package com.example.a52300005_52300286.fragment.customers;

import static com.google.firebase.auth.PhoneAuthProvider.*;

import android.app.AlertDialog;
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
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chaos.view.PinView;
import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.activity.FaceScanActivity;
import com.example.a52300005_52300286.adapter.BankAdapter;
import com.example.a52300005_52300286.models.Account;
import com.example.a52300005_52300286.models.Bank;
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
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class CustomerTransferDetailActivity extends AppCompatActivity {

    ImageView btnBack, btnBank1, imgBankLogo;
    TextView txtAccountNumber, txtBalance;
    TextView txtBeneficiaryBankCode, txtBeneficiaryBankName;
    LinearLayout btnBank2;
    EditText edtAmount, edtContent, edtBeneficiaryAccount;
    LinearLayout layoutReceipent;
    EditText tvReceipentName;

    Button btnContinue;
    UserViewModel userViewModel;
    AccountViewModel accountViewModel;
    User user;
    FirebaseFirestore db;

    Bank selectedBank = null;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_transfer_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        db = FirebaseFirestore.getInstance();
        txtAccountNumber = findViewById(R.id.txtAccountNumber);
        txtBalance = findViewById(R.id.txtBalance);

        txtBeneficiaryBankCode = findViewById(R.id.txtBeneficiaryBankCode);
        txtBeneficiaryBankName = findViewById(R.id.txtBeneficiaryBankName);

        edtBeneficiaryAccount = findViewById(R.id.edtBeneficiaryAccount);
        edtAmount = findViewById(R.id.edtAmount);
        edtContent = findViewById(R.id.edtContent);
        imgBankLogo = findViewById(R.id.imgBankLogo);

        btnContinue = findViewById(R.id.btnContinue);
        btnBack = findViewById(R.id.btnBack);
        btnBank1 = findViewById(R.id.btnSelectBank);
        btnBank2 = findViewById(R.id.btnBeneficiaryBank);
        layoutReceipent = findViewById(R.id.layoutReceipent);
        tvReceipentName = findViewById(R.id.tvReceipentName);

        tvReceipentName.setEnabled(false);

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

        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        accountViewModel.getAccounts().observe(this, accounts -> {
            Account checking = accountViewModel.getCheckingAccount();
            if (checking != null) {
                txtAccountNumber.setText(checking.getAccountId());
                txtBalance.setText(formatBalance(String.valueOf(checking.getBalance())) + " VND");
            }
        });
        edtContent.setText(user.getFullName().toUpperCase() + " TRANSFER");

        accountViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        edtBeneficiaryAccount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (selectedBank == null || s.length() < 8) {
                    layoutReceipent.setVisibility(View.GONE);
                    tvReceipentName.setText("");
                    return;
                }
                String receiverAcc = s.toString().trim();
                String senderAcc = txtAccountNumber.getText().toString();

                if (receiverAcc.equals(senderAcc)) {

                    new AlertDialog.Builder(CustomerTransferDetailActivity.this)
                            .setTitle("Invalid")
                            .setMessage("The receiving account must not be the same as the sending account.")
                            .setPositiveButton("OK", null)
                            .show();

                    layoutReceipent.setVisibility(View.GONE);
                    tvReceipentName.setText("");
                    edtBeneficiaryAccount.setText("");
                    return;
                }

                db.collection("banks")
                        .document(selectedBank.code)
                        .collection("accounts")
                        .document(s.toString())
                        .get()
                        .addOnSuccessListener(doc -> {

                            if (doc.exists()) {

                                String ownerName = doc.getString("ownerName");

                                tvReceipentName.setText(ownerName);
                                layoutReceipent.setVisibility(View.VISIBLE);
                            } else {
                                layoutReceipent.setVisibility(View.GONE);
                            }
                        });
            }

            @Override public void afterTextChanged(Editable s) {}
        });



        btnBank1.setOnClickListener(v -> showBankBottomSheet());
        btnBank2.setOnClickListener(v -> showBankBottomSheet());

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
        String beneficiaryBankCode = txtBeneficiaryBankCode.getText().toString();
        String beneficiaryBankName = txtBeneficiaryBankName.getText().toString();
        String beneficiaryAccount = edtBeneficiaryAccount.getText().toString();

        String amountText = edtAmount.getText().toString();
        String content = edtContent.getText().toString();
        String accNum = txtAccountNumber.getText().toString();
        String receipentName = tvReceipentName.getText().toString();
        String balanceText =
                txtBalance.getText().toString()
                        .replaceAll("[^0-9]", "");

        long balance = balanceText.isEmpty()
                ? 0
                : Long.parseLong(balanceText);
        String raw =
                amountText.replaceAll("[^0-9]", "");

        long amount = raw.isEmpty() ? 0 : Long.parseLong(raw);


        // Kiểm tra dữ liệu trước khi submit
        if(amountText.isEmpty() || beneficiaryBankCode.isEmpty() || beneficiaryAccount.isEmpty() || content.isEmpty() || receipentName.isEmpty()) {
            Toast.makeText(this, "Add enough information to continue.", Toast.LENGTH_SHORT).show();
            return;
        }

        if(balance < amount){
            new AlertDialog.Builder(CustomerTransferDetailActivity.this)
                    .setTitle("Invalid")
                    .setMessage("Your balance is insufficient for this transaction.")
                    .setPositiveButton("OK", null)
                    .show();

            layoutReceipent.setVisibility(View.GONE);
            tvReceipentName.setText("");
            edtBeneficiaryAccount.setText("");
            return;
        }
        // Tạo intent và gửi data
        Intent intent = new Intent(this, TransferConfirmationActivity.class);
        intent.putExtra("beneficiaryBank", beneficiaryBankCode);
        intent.putExtra("beneficiaryBankDetails", beneficiaryBankName);
        intent.putExtra("beneficiaryAccount", beneficiaryAccount);
        intent.putExtra("beneficiaryName", receipentName);
        intent.putExtra("balance", balance);
        intent.putExtra("amount", amountText);
        intent.putExtra("content", content);
        intent.putExtra("accountNumber", accNum);


        startActivity(intent);
    }

    private void showBankBottomSheet() {

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_bank, null);
        dialog.setContentView(view);

        RecyclerView rvBanks = view.findViewById(R.id.rvBanks);
        rvBanks.setLayoutManager(new LinearLayoutManager(this));

        List<Bank> banks = new ArrayList<>();

        BankAdapter adapter = new BankAdapter( this, banks, bank -> {

            //  Gán ngân hàng được chọn
            selectedBank = bank;

            // Reset dữ liệu cũ (RẤT QUAN TRỌNG)
            edtBeneficiaryAccount.setText("");
            tvReceipentName.setText("");
            layoutReceipent.setVisibility(View.GONE);

            // Hiển thị tên ngân hàng
            txtBeneficiaryBankCode.setText( bank.code );
            txtBeneficiaryBankName.setText(bank.name );
            // Hiển thị logo
            int logoId = getResources()
                    .getIdentifier(bank.logo, "drawable", getPackageName());

            if (logoId != 0) {
                imgBankLogo.setImageResource(logoId);
                imgBankLogo.setVisibility(View.VISIBLE);
            }

            dialog.dismiss();
        });


        rvBanks.setAdapter(adapter);

        // Load từ Firestore
        db.collection("banks")
                .get()
                .addOnSuccessListener(query -> {
                    banks.clear();
                    for (DocumentSnapshot doc : query) {
                        banks.add(doc.toObject(Bank.class));
                    }
                    adapter.notifyDataSetChanged();
                });

        dialog.show();
    }


    private void seedBanksToFirestore() {
        // CoralBank
        Map<String, Object> crb = new HashMap<>();
        crb.put("code", "CoralBank");
        crb.put("name", "Ngân hàng dưới rạn san hô");
        crb.put("logo", "logo");
        db.collection("banks").document("CoralBank").set(crb);

        Map<String, Object> crbAcc1 = new HashMap<>();
        crbAcc1.put("accountNumber", "5746789951");
        crbAcc1.put("ownerName", "Trương Lê Hiếu An");

        Map<String, Object> crbAcc2 = new HashMap<>();
        crbAcc2.put("accountNumber", "1668133221");
        crbAcc2.put("ownerName", "Trần Lệ B");

        db.collection("banks")
                .document("CoralBank")
                .collection("accounts")
                .document("5746789951")
                .set(crbAcc1);

        db.collection("banks")
                .document("CoralBank")
                .collection("accounts")
                .document("1668133221")
                .set(crbAcc2);


//        // Vietcombank
//        Map<String, Object> vcb = new HashMap<>();
//        vcb.put("code", "Vietcombank");
//        vcb.put("name", "Ngân hàng TMCP Ngoại thương Việt Nam");
//        vcb.put("logo", "ic_vcb");
//
//// BIDV
//        Map<String, Object> bidv = new HashMap<>();
//        bidv.put("code", "BIDV");
//        bidv.put("name", "Ngân hàng TMCP Đầu tư và Phát triển Việt Nam");
//        bidv.put("logo", "ic_bidv");
//
//// ACB
//        Map<String, Object> acb = new HashMap<>();
//        acb.put("code", "ACB");
//        acb.put("name", "Ngân hàng Á Châu");
//        acb.put("logo", "ic_acb");
//
//// Techcombank
//        Map<String, Object> tcb = new HashMap<>();
//        tcb.put("code", "Techcombank");
//        tcb.put("name", "Ngân hàng Kỹ thương Việt Nam");
//        tcb.put("logo", "ic_tcb");
//
//// Agribank
//        Map<String, Object> agr = new HashMap<>();
//        agr.put("code", "Agribank");
//        agr.put("name", "Ngân hàng Nông nghiệp và Phát triển Nông thôn Việt Nam");
//        agr.put("logo", "ic_agribank");
//
//// TPBank
//        Map<String, Object> tpb = new HashMap<>();
//        tpb.put("code", "TPBank");
//        tpb.put("name", "Ngân hàng Tiên Phong");
//        tpb.put("logo", "ic_tpbank");
//
//// MB Bank
//        Map<String, Object> mb = new HashMap<>();
//        mb.put("code", "MB");
//        mb.put("name", "Ngân hàng Quân đội");
//        mb.put("logo", "ic_mb");
//
//// VPBank
//        Map<String, Object> vpb = new HashMap<>();
//        vpb.put("code", "VPBank");
//        vpb.put("name", "Ngân hàng Việt Nam Thịnh Vượng");
//        vpb.put("logo", "ic_vpbank");
//
//// VIB
//        Map<String, Object> vib = new HashMap<>();
//        vib.put("code", "VIB");
//        vib.put("name", "Ngân hàng Quốc tế");
//        vib.put("logo", "ic_vib");
//
//
//
//        db.collection("banks").document("Vietcombank").set(vcb);
//        db.collection("banks").document("BIDV").set(bidv);
//        db.collection("banks").document("ACB").set(acb);
//        db.collection("banks").document("Techcombank").set(tcb);
//        db.collection("banks").document("Agribank").set(agr);
//        db.collection("banks").document("TPBank").set(tpb);
//        db.collection("banks").document("MB").set(mb);
//        db.collection("banks").document("VPBank").set(vpb);
//        db.collection("banks").document("VIB").set(vib);
//
//
//
//        Toast.makeText(this, "Seed banks success", Toast.LENGTH_SHORT).show();
//
//
//        /* ================= VIETCOMBANK ================= */
//        Map<String, Object> vcbAcc1 = new HashMap<>();
//        vcbAcc1.put("accountNumber", "0123456789");
//        vcbAcc1.put("ownerName", "Trương Lê Hiếu An");
//
//        Map<String, Object> vcbAcc2 = new HashMap<>();
//        vcbAcc2.put("accountNumber", "0123444444");
//        vcbAcc2.put("ownerName", "Nguyễn Văn Minh");
//
//        db.collection("banks")
//                .document("Vietcombank")
//                .collection("accounts")
//                .document("0123456789")
//                .set(vcbAcc1);
//
//        db.collection("banks")
//                .document("Vietcombank")
//                .collection("accounts")
//                .document("0123444444")
//                .set(vcbAcc2);
//
//
//        /* ================= BIDV ================= */
//        Map<String, Object> bidvAcc = new HashMap<>();
//        bidvAcc.put("accountNumber", "111122223333");
//        bidvAcc.put("ownerName", "Lê Thị Ngọc");
//
//        db.collection("banks")
//                .document("BIDV")
//                .collection("accounts")
//                .document("111122223333")
//                .set(bidvAcc);
//
//
//        /* ================= ACB ================= */
//        Map<String, Object> acbAcc = new HashMap<>();
//        acbAcc.put("accountNumber", "222233334444");
//        acbAcc.put("ownerName", "Phạm Quốc Bảo");
//
//        db.collection("banks")
//                .document("ACB")
//                .collection("accounts")
//                .document("222233334444")
//                .set(acbAcc);
//
//
//        /* ================= MB BANK ================= */
//        Map<String, Object> mbAcc = new HashMap<>();
//        mbAcc.put("accountNumber", "999988887777");
//        mbAcc.put("ownerName", "Trần Hoàng Nam");
//
//        db.collection("banks")
//                .document("MB")
//                .collection("accounts")
//                .document("999988887777")
//                .set(mbAcc);
    }

}
