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
import com.example.a52300005_52300286.adapter.RequestAdapter;
import com.example.a52300005_52300286.models.Request;
import com.example.a52300005_52300286.viewmodel.RequestViewModel;

import java.util.ArrayList;

public class DashboardFragment extends Fragment {

    private RequestViewModel requestViewModel;
    private RequestAdapter adapter;
    private RecyclerView recyclerView;
    private EditText edtSearch;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_officer_dashboard, container, false);

        // 1. Setup RecyclerView
        recyclerView = view.findViewById(R.id.requestList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        edtSearch = view.findViewById(R.id.edtSearchRequest);

        // 2. Adapter (có listener)
        adapter = new RequestAdapter(new ArrayList<>(), new RequestAdapter.OnRequestClickListener() {
            @Override
            public void onEditClick(Request req) {
                Bundle bundle = new Bundle();
                bundle.putString("requestTitle", req.getTitle());
                bundle.putString("requestContent", req.getDescription());
                bundle.putString("customerName", req.getCustomerName());
                bundle.putString("phone", req.getCustomerPhone());
                bundle.putString("cccd", req.getCustomerCCCD());
                bundle.putString("email", req.getCustomerEmail());

                bundle.putString("userId", req.getUserId());
                bundle.putString("requestId", req.getId());

                EditCustomerFragment fragment = new EditCustomerFragment();
                fragment.setArguments(bundle);

                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.officer_fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            }
        });

        recyclerView.setAdapter(adapter);

        // 3. ViewModel
        requestViewModel = new ViewModelProvider(requireActivity()).get(RequestViewModel.class);

        // 4. Lắng nghe dữ liệu Request
        requestViewModel.getRequestLiveData().observe(getViewLifecycleOwner(), list -> {
            if (list != null) {
                adapter.updateData(list);
            }
        });

        // 5. Load Firestore
        requestViewModel.loadRequests();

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
