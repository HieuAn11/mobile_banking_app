package com.example.a52300005_52300286.fragment.customers;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.adapter.TransactionHistoryAdapter;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class TransactionHistoryFragment extends Fragment {

    RecyclerView rvHistory;
    TransactionHistoryAdapter adapter;
    List<com.google.firebase.firestore.DocumentSnapshot> historyList;

    FirebaseFirestore db;
    User user;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(
                R.layout.fragment_customer_history,
                container,
                false
        );

        rvHistory = view.findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));

        historyList = new ArrayList<>();
        adapter = new TransactionHistoryAdapter(historyList);
        rvHistory.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        user = SessionManager.getInstance().getUser();

        loadTransactions();

        return view;
    }

    private void loadTransactions() {

        db.collection("transactions")
                .whereEqualTo("uid", user.getUid())
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> {
                    historyList.clear();
                    historyList.addAll(query.getDocuments());
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                getContext(),
                                "Failed to load transaction history",
                                Toast.LENGTH_SHORT
                        ).show()
                );
    }
}
