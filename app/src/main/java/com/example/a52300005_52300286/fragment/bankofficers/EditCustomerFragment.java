package com.example.a52300005_52300286.fragment.bankofficers;

import androidx.fragment.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import com.example.a52300005_52300286.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;


public class EditCustomerFragment extends Fragment {
    private EditText edtName, edtPhone, edtCCCD, edtEmail;
    private TextInputEditText edtRequestContent;
    private TextInputLayout edtRequestTitle;
    private ImageView btnBack;
    private Button btnApprove, btnReject;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_edit_request, container, false);
        edtRequestContent = view.findViewById(R.id.edtRequestContent);
        edtRequestTitle = view.findViewById(R.id.edtRequestTitle);
        edtName = view.findViewById(R.id.editCustomerName);
        edtPhone = view.findViewById(R.id.editCustomerPhone);
        edtCCCD = view.findViewById(R.id.editCustomerID);
        edtEmail = view.findViewById(R.id.editCustomerEmail);

        btnBack = view.findViewById(R.id.btnBack_edit);
        btnApprove = view.findViewById(R.id.btnConfirmEdit);
        btnReject = view.findViewById(R.id.btnCancelEdit);


        btnBack.setOnClickListener(v -> {
            // Quay lại fragment trước trong back stack
            getParentFragmentManager().popBackStack();
        });

        Bundle bundle = getArguments();
        if (bundle != null) {
            edtRequestTitle.setHint(bundle.getString("requestTitle", ""));
            edtRequestContent.setText(bundle.getString("requestContent", ""));
            edtName.setText(bundle.getString("customerName", ""));
            edtPhone.setText(bundle.getString("phone", ""));
            edtCCCD.setText(bundle.getString("cccd", ""));
            edtEmail.setText(bundle.getString("email", ""));
        }

        return view;
    }
}
