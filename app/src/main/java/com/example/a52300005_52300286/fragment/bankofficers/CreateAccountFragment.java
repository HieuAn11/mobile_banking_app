package com.example.a52300005_52300286.fragment.bankofficers;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import android.accounts.Account;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.a52300005_52300286.R;

import java.util.ArrayList;
import java.util.List;


public class CreateAccountFragment extends Fragment {
    private TextView tvCustomerID, tvCustomerName, tvCustomerPhone;
    private Spinner spinnerAccountType;
    private EditText edtInitialBalance;
    private Button btnCreateAccount;
    private RecyclerView rvAccounts;
    private List<Account> accountList = new ArrayList<>();
//    private AccountAdapter adapter;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_officer_create_customer, container, false);
        // Bind views
        tvCustomerID = view.findViewById(R.id.tvCustomerID);
        tvCustomerName = view.findViewById(R.id.tvCustomerName);
        tvCustomerPhone = view.findViewById(R.id.tvCustomerPhone);
        spinnerAccountType = view.findViewById(R.id.spinnerAccountType);
        edtInitialBalance = view.findViewById(R.id.edtInitialBalance);
        btnCreateAccount = view.findViewById(R.id.btnCreateAccount);
        rvAccounts = view.findViewById(R.id.rvAccounts);

//        // Setup spinner
//        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
//                requireContext(),
//                R.array.account_types,
//                android.R.layout.simple_spinner_item
//        );
//        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        spinnerAccountType.setAdapter(spinnerAdapter);
//
//        // Setup RecyclerView
//        adapter = new AccountAdapter(accountList);
//        rvAccounts.setLayoutManager(new LinearLayoutManager(getContext()));
//        rvAccounts.setAdapter(adapter);
//
//        // Demo customer info
//        tvCustomerID.setText("ID: CUS12345");
//        tvCustomerName.setText("Name: Nguyễn Văn A");
//        tvCustomerPhone.setText("Phone: 09090909009");
//
//        // Handle create account click
//        btnCreateAccount.setOnClickListener(v -> {
//
//            String type = spinnerAccountType.getSelectedItem().toString();
//            String balanceText = edtInitialBalance.getText().toString().trim();
//
//            if(balanceText.isEmpty()) {
//                edtInitialBalance.setError("Enter balance");
//                return;
//            }
//
//            double balance = Double.parseDouble(balanceText);
//
//            // Generate fake account number
//            String accountNumber = "AC" + (1000 + accountList.size());
//
//            // Current date
//            String createdDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
//
//            // Add to list
//            Account account = new Account(accountNumber, type, balance, createdDate);
//            accountList.add(account);
//            adapter.notifyItemInserted(accountList.size() - 1);
//
//            // Clear input
//            edtInitialBalance.setText("");
//        });

        return view;
    }
}
