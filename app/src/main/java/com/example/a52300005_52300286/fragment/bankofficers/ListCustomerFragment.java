package com.example.a52300005_52300286.fragment.bankofficers;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.adapter.CustomerAdapter;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.viewmodel.UserViewModel;

import java.util.ArrayList;

public class ListCustomerFragment extends Fragment {

    private RecyclerView recyclerView;
    private EditText edtSearch;
    private CustomerAdapter adapter;
    private UserViewModel userViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_officer_list_customer, container, false);

        recyclerView = view.findViewById(R.id.rcvCustomer);
        edtSearch = view.findViewById(R.id.edtSearch);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new CustomerAdapter(new ArrayList<>(), user -> {
            CreateAccountFragment fragment = new CreateAccountFragment();

            Bundle bundle = new Bundle();
            bundle.putSerializable("user", user);
            fragment.setArguments(bundle);

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.officer_fragment_container, fragment) // ID của frame layout chứa fragment
                    .addToBackStack(null)
                    .commit();
        });


        recyclerView.setAdapter(adapter);

        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);

        // Observe dữ liệu
        userViewModel.getUsersLiveData().observe(getViewLifecycleOwner(), users -> {
            adapter.updateData(users);
        });

        // Load user từ Firestore
        userViewModel.loadUsers();

        // Search
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) { }
        });

        return view;
    }
}
