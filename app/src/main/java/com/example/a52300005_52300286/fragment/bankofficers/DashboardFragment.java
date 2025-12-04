package com.example.a52300005_52300286.fragment.bankofficers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_officer_dashboard, container, false);

        // 1. Setup RecyclerView
        recyclerView = view.findViewById(R.id.requestList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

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

        return view;
    }
}
