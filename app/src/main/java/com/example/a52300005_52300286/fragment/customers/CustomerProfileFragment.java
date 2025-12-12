package com.example.a52300005_52300286.fragment.customers;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.a52300005_52300286.activity.ChangePasswordActivity;
import com.example.a52300005_52300286.activity.LoginActivity;
import com.example.a52300005_52300286.activity.MainActivity;
import com.example.a52300005_52300286.activity.ManageEmailActivity;
import com.example.a52300005_52300286.activity.ManagePINActivity;
import com.example.a52300005_52300286.activity.SendRequestActivity;
import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.UserViewModel;

import java.util.concurrent.Executor;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.google.firebase.auth.FirebaseAuth;

public class CustomerProfileFragment extends Fragment {

    private UserViewModel userViewModel;
    private TextView tvName, tvMaskedNumber, btnLogout;
    private ImageView imgProfile, btnChangeAvatar, btnPIN;
    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_customer_profile, container, false);

        // Views
        imgProfile = view.findViewById(R.id.imgProfile);
        btnChangeAvatar = view.findViewById(R.id.btnChangeAvatar);
        tvName = view.findViewById(R.id.tvName);
        tvMaskedNumber = view.findViewById(R.id.tvMaskedNumber);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnPIN = view.findViewById(R.id.btnPIN);

        LinearLayout btnRequest = view.findViewById(R.id.btnRequestOfficer);
        LinearLayout btnChangePassword = view.findViewById(R.id.btnChangePassword);
        LinearLayout btnManageEmail = view.findViewById(R.id.btnManageEmail);
        Switch switchFingerprint = view.findViewById(R.id.switchFingerprint);

        // Lấy trạng thái đã lưu khi khởi tạo fragment
        SharedPreferences prefs = requireContext().getSharedPreferences("login_prefs", getContext().MODE_PRIVATE);
        boolean isFingerprintEnabled = prefs.getBoolean("fingerprint_enabled", false);
        switchFingerprint.setChecked(isFingerprintEnabled);

        // ViewModel
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);

        // Session
        SessionManager session = SessionManager.getInstance(requireContext());
        User user = session.getUser();
        String localAvatar = session.getAvatarUri();

        tvName.setText(user.getFullName());
        tvMaskedNumber.setText(maskPhone(user.getPhone()));

        if (localAvatar != null) {
            Glide.with(this)
                    .load(localAvatar)
                    .apply(RequestOptions.circleCropTransform())
                    .into(imgProfile);
        }

        // Avatar picker
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        SessionManager.getInstance().saveAvatarUri(uri.toString());
                        Glide.with(this)
                                .load(uri)
                                .apply(RequestOptions.circleCropTransform())
                                .into(imgProfile);
                    }
                }
        );

        btnChangeAvatar.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        // Navigation
        btnRequest.setOnClickListener(v -> startActivity(new Intent(getActivity(), SendRequestActivity.class)));
        btnChangePassword.setOnClickListener(v -> startActivity(new Intent(getActivity(), ChangePasswordActivity.class)));
        btnManageEmail.setOnClickListener(v -> startActivity(new Intent(getActivity(), ManageEmailActivity.class)));
        btnPIN.setOnClickListener(v -> startActivity(new Intent(getActivity(), ManagePINActivity.class)));

        // Logout
        btnLogout.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Log out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();
                    userViewModel.clearCurrentUser();
                    prefs.edit().clear().apply();
                    startActivity(new Intent(requireActivity(), LoginActivity.class));
                    requireActivity().finish();
                })
                .setNegativeButton("Cancel", null)
                .show());

        switchFingerprint.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Lưu trạng thái vào SharedPreferences
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("fingerprint_enabled", isChecked);
            editor.apply();

            if (isChecked) {
                Toast.makeText(requireContext(), "Fingerprint login enabled", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "Fingerprint login disabled", Toast.LENGTH_SHORT).show();
            }
        });


        return view;
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 3);
    }
}