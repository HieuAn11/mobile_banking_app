package com.example.a52300005_52300286.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.Request;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    private List<Request> fullList;
    private List<Request> requestList;
    private OnRequestClickListener listener;

    public interface OnRequestClickListener {
        void onEditClick(Request req);
    }

    public RequestAdapter(List<Request> requestList, OnRequestClickListener listener) {
        this.requestList = requestList;
        this.fullList = new ArrayList<>(requestList);
        this.listener = listener;
    }

    public void updateData(List<Request> newList) {
        this.requestList = newList;
        this.fullList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Request req = requestList.get(position);
        holder.bind(req, listener);
    }

    @Override
    public int getItemCount() {
        return requestList != null ? requestList.size() : 0;
    }
    public void filter(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            requestList = new ArrayList<>(fullList);
            notifyDataSetChanged();
            return;
        }

        keyword = keyword.toLowerCase().trim();
        List<Request> filtered = new ArrayList<>();

        for (Request r : fullList) {

            boolean match =
                    (r.getCustomerName() != null && r.getCustomerName().toLowerCase().contains(keyword)) ||
                            (r.getCustomerPhone() != null && r.getCustomerPhone().toLowerCase().contains(keyword)) ||
                            (r.getStatus() != null && r.getStatus().toLowerCase().contains(keyword)) ||
                            (r.getTitle() != null && r.getTitle().toLowerCase().contains(keyword)) ||
                            (r.getId() != null && r.getId().toLowerCase().contains(keyword));

            if (match) filtered.add(r);
        }

        requestList = filtered;
        notifyDataSetChanged();
    }

    // ================== VIEW HOLDER ==================
    public static class RequestViewHolder extends RecyclerView.ViewHolder {

        TextView tvRequestId, tvDate, txtCustomerName, txtCustomerPhone,
                txtRequestTitle, tvStatus;
        ImageView btnEdit;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRequestId = itemView.findViewById(R.id.tvRequestId);
            tvDate = itemView.findViewById(R.id.tvDate);
            txtCustomerName = itemView.findViewById(R.id.txtCustomerName);
            txtCustomerPhone = itemView.findViewById(R.id.txtCustomerPhone);
            txtRequestTitle = itemView.findViewById(R.id.txtRequestTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }

        public void bind(Request req, OnRequestClickListener listener) {

            // ID
            tvRequestId.setText("#" + req.getId());

            // Format date
            if (req.getCreateAt() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                tvDate.setText(sdf.format(req.getCreateAt()));
            }

            // Customer Name & Phone (do repo fill sẵn)
            txtCustomerName.setText(req.getCustomerName());
            txtCustomerPhone.setText(req.getCustomerPhone());

            // Title
            txtRequestTitle.setText(req.getTitle());

            // Status
            tvStatus.setText(req.getStatus());

            // Set màu + background theo status
            setStatusStyle(req.getStatus(), tvStatus);

            // Edit button click
            if ("Approved".equalsIgnoreCase(req.getStatus()) || "Rejected".equalsIgnoreCase(req.getStatus()) ) {
                btnEdit.setVisibility(View.GONE);
            }else {
                btnEdit.setVisibility(View.VISIBLE);
                btnEdit.setOnClickListener(v -> {
                    if (listener != null) listener.onEditClick(req);
                });
            }
        }

        private void setStatusStyle(String status, TextView tv) {
            if (status == null) return;

            switch (status) {
                case "Pending":
                    tv.setTextColor(Color.parseColor("#FF8800"));
                    tv.setBackgroundResource(R.drawable.bg_status_pending);
                    break;

                case "Approved":
                    tv.setTextColor(Color.parseColor("#008000"));
                    tv.setBackgroundResource(R.drawable.bg_status_approved);
                    break;

                case "Rejected":
                    tv.setTextColor(Color.parseColor("#CC0000"));
                    tv.setBackgroundResource(R.drawable.bg_status_rejected);
                    break;

                default:
                    tv.setTextColor(Color.GRAY);
            }
        }

    }
}
