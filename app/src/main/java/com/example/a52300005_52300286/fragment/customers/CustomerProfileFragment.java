package com.example.a52300005_52300286.fragment.customers;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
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
import com.chaos.view.PinView;
import com.example.a52300005_52300286.activity.ChangePasswordActivity;
import com.example.a52300005_52300286.activity.FaceScanActivity;
import com.example.a52300005_52300286.activity.LoginActivity;
import com.example.a52300005_52300286.activity.MainActivity;
import com.example.a52300005_52300286.activity.ManageEmailActivity;
import com.example.a52300005_52300286.activity.ManagePINActivity;
import com.example.a52300005_52300286.activity.SendRequestActivity;
import com.example.a52300005_52300286.R;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.SessionManager;
import com.example.a52300005_52300286.viewmodel.AccountViewModel;
import com.example.a52300005_52300286.viewmodel.UserViewModel;

import java.util.concurrent.Executor;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;

public class CustomerProfileFragment extends Fragment {

    private UserViewModel userViewModel;
    private TextView tvName, tvMaskedNumber, btnLogout;
    private ImageView imgProfile, btnChangeAvatar, btnPIN, btnFaceScan;
    private ActivityResultLauncher<String> pickImageLauncher;
    private ActivityResultLauncher<Uri> takePhotoLauncher;
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;

    private Uri cameraImageUri;
    private User user;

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
        btnFaceScan = view.findViewById(R.id.btnFaceScan);

        LinearLayout btnRequest = view.findViewById(R.id.btnRequestOfficer);
        LinearLayout btnChangePassword = view.findViewById(R.id.btnChangePassword);
        LinearLayout btnManageEmail = view.findViewById(R.id.btnManageEmail);
        Switch switchFingerprint = view.findViewById(R.id.switchFingerprint);

        // Lấy trạng thái đã lưu khi khởi tạo fragment
        SharedPreferences prefs = requireContext().getSharedPreferences("login_prefs", getContext().MODE_PRIVATE);
        boolean isFingerprintEnabled = prefs.getBoolean("fingerprint_enabled", false);
        String savedName = prefs.getString("fullname", null);
        String savedPhone = prefs.getString("phone", null);
        switchFingerprint.setChecked(isFingerprintEnabled);

        // ViewModel
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        AccountViewModel accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        // Session
        SessionManager session = SessionManager.getInstance(requireContext());
        String localAvatar = session.getAvatarUri();
        user = session.getUser();


        tvName.setText(savedName);
        tvMaskedNumber.setText(savedPhone);


        if (localAvatar != null) {
            Glide.with(this)
                    .load(localAvatar)
                    .apply(RequestOptions.circleCropTransform())
                    .into(imgProfile);
        }

        requestCameraPermissionLauncher =
                registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                        isGranted -> {
                            if (isGranted) {
                                openCamera();
                            } else {
                                Toast.makeText(getContext(),
                                        "Camera permission is required",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });

        // Avatar picker
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        saveAndShowAvatar(uri);
                    }
                }
        );
        // Take avatar photo
        takePhotoLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && cameraImageUri != null) {
                        saveAndShowAvatar(cameraImageUri);
                    }
                }
        );

        btnChangeAvatar.setOnClickListener(v -> showAvatarPicker());

        // Navigation
        btnRequest.setOnClickListener(v -> startActivity(new Intent(getActivity(), SendRequestActivity.class)));
        btnChangePassword.setOnClickListener(v -> startActivity(new Intent(getActivity(), ChangePasswordActivity.class)));
        btnManageEmail.setOnClickListener(v -> startActivity(new Intent(getActivity(), ManageEmailActivity.class)));
        btnPIN.setOnClickListener(v -> startActivity(new Intent(getActivity(), ManagePINActivity.class)));
        btnFaceScan.setOnClickListener(v -> {
            showPinBottomSheet();
        });

        // Logout
        btnLogout.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Log out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    SessionManager.getInstance().clearSession();
                    FirebaseAuth.getInstance().signOut();
                    prefs.edit().clear().apply();

                    userViewModel.reset();
                    accountViewModel.reset();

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
    private void showPinBottomSheet() {
        userViewModel.resetPinState();

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_pin, null);
        dialog.setContentView(view);
        dialog.show();

        PinView pinView = view.findViewById(R.id.pinView);
        Button btnConfirm = view.findViewById(R.id.btnConfirm);

        userViewModel.getPinValid().observe(getViewLifecycleOwner(), isValid -> {
            if (Boolean.TRUE.equals(isValid)) {
                dialog.dismiss();

                Intent intent = new Intent(getActivity(), FaceScanActivity.class);
                intent.putExtra("uid", user.getUid());
//                intent.putExtra("isTransaction", false);

                startActivity(intent);
            }
        });


        userViewModel.getFaceError().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.trim().isEmpty()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });


        btnConfirm.setOnClickListener(v -> {
            String pin = pinView.getText().toString();

            if (pin.length() < 6) {
                Toast.makeText(getContext(), "Enter all 6 numbers", Toast.LENGTH_SHORT).show();
                return;
            }


            if (user != null) {
                userViewModel.checkPin(user.getUid(), pin);
            } else {
                Toast.makeText(getContext(), "User not loaded yet", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveAndShowAvatar(Uri uri) {
        SessionManager.getInstance().saveAvatarUri(uri.toString());

        Glide.with(this)
                .load(uri)
                .apply(RequestOptions.circleCropTransform())
                .into(imgProfile);
    }
    private Uri createImageUri() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "avatar_" + System.currentTimeMillis());
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");

        return requireContext()
                .getContentResolver()
                .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
    }
    private void showAvatarPicker() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_avatar_picker, null);
        dialog.setContentView(view);
        dialog.show();

        view.findViewById(R.id.btnCamera).setOnClickListener(v -> {
            checkCameraPermissionAndOpen();
            dialog.dismiss();
        });

        view.findViewById(R.id.btnGallery).setOnClickListener(v -> {
            pickImageLauncher.launch("image/*");
            dialog.dismiss();
        });
    }


    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED) {

            openCamera();

        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }
    private void openCamera() {
        cameraImageUri = createImageUri();
        takePhotoLauncher.launch(cameraImageUri);
    }

}