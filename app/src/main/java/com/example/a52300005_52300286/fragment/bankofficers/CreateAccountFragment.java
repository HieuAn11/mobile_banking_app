package com.example.a52300005_52300286.fragment.bankofficers;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ArrayAdapter;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.adapter.OfficerAccountAdapter;
import com.example.a52300005_52300286.models.Account;
import com.example.a52300005_52300286.models.CheckingAccount;
import com.example.a52300005_52300286.models.MortgageAccount;
import com.example.a52300005_52300286.models.SavingAccount;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.service.AccountService;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;


public class CreateAccountFragment extends Fragment {
    private static final String TAG = "CreateAccountFragment";
    private User user;
    private TextView tvCustomerID, tvCustomerName, tvCustomerPhone, tvCustomerCCCD, tvCustomerEmail;
    private Spinner spinnerAccountType;
    private ImageView btnBack;
    private Button btnCreateAccount;
    private RecyclerView rvAccounts;
    private List<Account> accountList = new ArrayList<>();
    private ArrayAdapter<String> accountTypeAdapter;
    private List<String> accountTypeNames = new ArrayList<>();

    // Khai báo các đối tượng Service và Firebase
    private AccountService accountService;
    private FirebaseFirestore db;

    private OfficerAccountAdapter adapter;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_officer_create_customer, container, false);

        // --- 1. Khởi tạo Service và Firestore ---
        accountService = new AccountService();
        db = FirebaseFirestore.getInstance();
        // Bind views
        tvCustomerID = view.findViewById(R.id.tvCustomerID);
        tvCustomerName = view.findViewById(R.id.tvCustomerName);
        tvCustomerPhone = view.findViewById(R.id.tvCustomerPhone);
        tvCustomerCCCD = view.findViewById(R.id.tvCustomerCCCD);
        tvCustomerEmail = view.findViewById(R.id.tvCustomerEmail);

        spinnerAccountType = view.findViewById(R.id.spinnerAccountType);
        btnCreateAccount = view.findViewById(R.id.btnCreateAccount);
        btnBack = view.findViewById(R.id.btnBack_create);
        rvAccounts = view.findViewById(R.id.rvAccounts);
        rvAccounts.setLayoutManager(new LinearLayoutManager(getContext()));

        // Khởi tạo Adapter với danh sách rỗng ban đầu
        adapter = new OfficerAccountAdapter(accountList);
        rvAccounts.setAdapter(adapter);

        setupSpinnerAdapter();

        btnBack.setOnClickListener(v -> {
            // Quay lại fragment trước trong back stack
            getParentFragmentManager().popBackStack();
        });
        if (getArguments() != null) {
            user = (User) getArguments().getSerializable("user");

            tvCustomerID.setText(user.getUid());
            tvCustomerName.setText(user.getFullName());
            tvCustomerPhone.setText(user.getPhone());
            tvCustomerCCCD.setText(user.getCitizenID());
            tvCustomerEmail.setText(user.getEmail());
            fetchCustomerAccounts(user.getUid());
        }

        // Nhấn tạo account
        btnCreateAccount.setOnClickListener(v -> createAccountAndSaveToFirestore());
        return view;
    }

    private void fetchCustomerAccounts(String userId) {
        if (userId == null) return;

        db.collection("accounts")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Account> newList = new ArrayList<>();
                        boolean hasChecking = false; // Flag kiểm tra Checking Account

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String type = document.getString("type");
                            Account account = null;

                            try {
                                // Logic giải tuần tự hóa
                                if ("CHECKING".equals(type)) {
                                    account = document.toObject(CheckingAccount.class);
                                    hasChecking = true; // Đặt cờ nếu tìm thấy
                                } else if ("SAVING".equals(type)) {
                                    account = document.toObject(SavingAccount.class);
                                } else if ("MORTGAGE".equals(type)) {
                                    account = document.toObject(MortgageAccount.class);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error mapping document to object: " + document.getId(), e);
                                continue;
                            }

                            if (account != null) {
                                newList.add(account);
                            }
                        }

                        // --- Áp dụng ràng buộc hiển thị ---
                        updateSpinnerVisibility(hasChecking);

                        // Cập nhật Adapter RecyclerView
                        accountList.clear();
                        accountList.addAll(newList);
                        adapter.setAccountList(accountList);

                    } else {
                        Log.w(TAG, "Error getting documents.", task.getException());
                        Toast.makeText(getContext(), "Lỗi tải danh sách tài khoản.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void updateSpinnerVisibility(boolean hasCheckingAccount) {
        final String CHECKING_ACCOUNT_NAME = "Checking Account";

        // Kiểm tra xem tùy chọn Checking đã tồn tại trong danh sách hiển thị chưa
        boolean isPresent = accountTypeNames.contains(CHECKING_ACCOUNT_NAME);

        if (hasCheckingAccount && isPresent) {
            // Đã có tài khoản và tùy chọn đang hiển thị -> Ẩn đi
            accountTypeNames.remove(CHECKING_ACCOUNT_NAME);
            accountTypeAdapter.notifyDataSetChanged();

        } else if (!hasCheckingAccount && !isPresent) {
            // Trường hợp nếu tài khoản Checking đã bị xóa, ta phải thêm lại tùy chọn vào danh sách
            // Tuy nhiên, logic này phức tạp và thường không cần thiết trừ khi bạn cho phép xóa tài khoản.
            // Ta sẽ bỏ qua logic thêm lại để giữ code đơn giản.
            // Nếu bạn muốn thêm lại, bạn sẽ cần logic để thêm CHECKING_ACCOUNT_NAME vào accountTypeNames.
        }
    }
    private void setupSpinnerAdapter() {
        // Khởi tạo danh sách các loại tài khoản (tên hiển thị)
        accountTypeNames.add("Checking Account");
        accountTypeNames.add("Saving Account");
        accountTypeNames.add("Mortgage Account");

        // Tạo ArrayAdapter
        accountTypeAdapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                accountTypeNames
        );
        accountTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Gán Adapter cho Spinner
        spinnerAccountType.setAdapter(accountTypeAdapter);
    }
    private void createAccountAndSaveToFirestore() {
        if (user == null || user.getUid() == null) {
            Toast.makeText(getContext(), "Error: Customer information not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy loại tài khoản đã chọn từ Spinner
        String selectedType = spinnerAccountType.getSelectedItem().toString();

        // Chuyển tên hiển thị (VD: "Saving Account") thành key (VD: "SAVING")
        String accountTypeKey = selectedType.toUpperCase().split(" ")[0];

        try {
            // 1. Tạo đối tượng Account (sử dụng AccountService)
            Account newAccount = accountService.createNewAccount(user.getUid(), accountTypeKey);

            // 2. Lưu đối tượng vào Firestore
            saveAccountToFirestore(newAccount);


        } catch (IllegalArgumentException e) {
            Toast.makeText(getContext(), "Lỗi loại tài khoản: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e(TAG, "Invalid account type selected: " + selectedType, e);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Lỗi trong quá trình tạo tài khoản.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "General error during account creation: ", e);
        }
    }

    /**
     * Lưu đối tượng Account đã tạo vào collection "accounts" trên Firestore.
     * @param account Đối tượng Account cần lưu.
     */
    private void saveAccountToFirestore(Account account) {

        // Sử dụng accountId làm document ID để dễ dàng truy vấn sau này
        String documentId = account.getAccountId();

        db.collection("accounts")
                .document(documentId)
                .set(account)
                .addOnSuccessListener(aVoid -> {
                    // Thành công
                    Toast.makeText(getContext(), "Account created and saved successfully.", Toast.LENGTH_LONG).show();
                    Log.d(TAG, "DocumentSnapshot added with ID: " + documentId);

                    fetchCustomerAccounts(user.getUid());
                })
                .addOnFailureListener(e -> {
                    // Thất bại
                    Toast.makeText(getContext(), "Error: Không thể lưu tài khoản vào Firestore.", Toast.LENGTH_LONG).show();
                    Log.w(TAG, "Error adding document", e);
                });
    }
}
