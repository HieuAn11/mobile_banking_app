package com.example.a52300005_52300286.viewmodel;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.view.PreviewView;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.repository.UserRepository;

import com.example.a52300005_52300286.service.FaceScanService;
import com.example.a52300005_52300286.view.FaceOverlayView;

import java.io.IOException;
import java.util.List;

public class UserViewModel extends AndroidViewModel {

    // ================= CORE =================
    private final UserRepository userRepository;
    private FaceScanService faceScanService;

    // ================= USER =================
    private final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>();

    // ================= PIN =================
    private final MutableLiveData<Boolean> pinValid = new MutableLiveData<>();
    private final MutableLiveData<String> pinError = new MutableLiveData<>();
    private final MutableLiveData<String> changePinStatus = new MutableLiveData<>();

    // ================= FACE =================
    private final MutableLiveData<Boolean> faceUploadSuccess = new MutableLiveData<>();
    private final MutableLiveData<Boolean> faceVerifySuccess = new MutableLiveData<>();
    private final MutableLiveData<String> faceError = new MutableLiveData<>();
    private final MutableLiveData<Boolean> faceInFrame = new MutableLiveData<>(false);
    private int faceFailCount = 0;
    private static final int MAX_FAIL = 3;


    public UserViewModel(@NonNull Application application) throws IOException {
        super(application);

        userRepository = new UserRepository();
    }
    public void initFaceService() throws IOException {

        if (faceScanService == null) {
            faceScanService = new FaceScanService(getApplication());
        }
    }
    // ================= GETTERS =================

    public LiveData<User> getUserLiveData() { return userLiveData; }
    public LiveData<String> getErrorLiveData() { return errorLiveData; }
    public LiveData<List<User>> getUsersLiveData() { return usersLiveData; }

    public LiveData<Boolean> getPinValid() { return pinValid; }
    public LiveData<String> getPinError() { return pinError; }

    public LiveData<String> getChangePinStatus() {return changePinStatus;}

    public LiveData<Boolean> getFaceUploadSuccess() { return faceUploadSuccess; }
    public LiveData<Boolean> getFaceVerifySuccess() { return faceVerifySuccess; }
    public LiveData<String> getFaceError() { return faceError; }
    public LiveData<Boolean> isFaceInFrame() { return faceInFrame; }

    public void reset() {
        userLiveData.setValue(null);
        errorLiveData.setValue(null);
    }

    // ================= USER =================

    public void login(String phone, String password) {
        userRepository.login(phone, password, new UserRepository.OnLoginResultListener() {
            @Override
            public void onSuccess(User user) {
                userLiveData.postValue(user);
                saveLoginCredentials(user, password);
            }

            @Override
            public void onFailure(String message) {
                errorLiveData.postValue(message);
            }
        });
    }

    public void loadUsers() {
        userRepository.getAllUsers(usersLiveData);
    }

    private void saveLoginCredentials(User user, String password) {
        SharedPreferences prefs =
                getApplication().getSharedPreferences("login_prefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putString("phone", user.getPhone())
                .putString("password", password)
                .putString("fullname", user.getFullName())
                .apply();
    }

    public LiveData<Boolean> changePassword(String oldPass, String newPass) {
        return userRepository.changePassword(oldPass, newPass);
    }
    // ================= EMAIL =================

    private final MutableLiveData<String> changeEmailStatus = new MutableLiveData<>();
    public LiveData<String> getChangeEmailStatus() { return changeEmailStatus; }

    public void changeEmail(String newEmail, String uid) {
        userRepository.updateEmail(newEmail, uid, new UserRepository.OnEmailChangeListener() {
            @Override
            public void onSuccess() {
                changeEmailStatus.postValue("success");
            }

            @Override
            public void onFailure(String message) {
                changeEmailStatus.postValue(message);
            }
        });
    }

    // ================= PIN =================

    public void changePin(String uid, String oldPin, String newPin, String confirmPin) {
        if (!newPin.equals(confirmPin)) {
            changePinStatus.setValue("New PIN and confirm PIN do not match");
            return;
        }

        userRepository.checkAndUpdatePin(uid, oldPin, newPin, (success, message) -> {
            changePinStatus.postValue(message);
        });
    }
    public void checkPin(String uid, String inputPin) {
        userRepository.checkPin(uid, inputPin, (success, message) -> {
            if (success) {
                pinValid.postValue(true);
            } else {
                pinError.postValue(message);
            }
        });
    }

    public void resetPinState() {
        pinValid.setValue(null);
    }

    // ================= CAMERA =================

    @OptIn(markerClass = ExperimentalGetImage.class)
    public void startCamera(
            Context context,
            LifecycleOwner owner,
            PreviewView previewView,
            FaceOverlayView overlayView,
            UserViewModel viewModel) {
        previewView.post(() -> {
            faceScanService.startCamera(
                    context,
                    owner,
                    previewView,
                    overlayView,
                    this::setFaceInFrame
            );
        });
    }

    public void captureFace(Context context, String uid) {
        faceScanService.capture(
                context,
                bitmap -> faceScanService.registerFace(
                        bitmap,
                        uid,
                        () -> faceUploadSuccess.postValue(true),
                        err -> faceError.postValue(err)
                ),
                err -> faceError.postValue(err)
        );
    }

    public void verifyFace(Context context, String uid) {

        faceScanService.capture(
                context,
                bitmap -> faceScanService.verifyFace(
                        bitmap,
                        uid,
                        () -> {
                            faceFailCount = 0;
                            faceVerifySuccess.postValue(true);
                        },
                        error -> {
                            faceFailCount++;
                            faceError.postValue(error);

                            if (faceFailCount >= MAX_FAIL) {
                                faceError.postValue("Too many failed attempts");
                                faceVerifySuccess.postValue(false);
                            }
                        }
                ),
                error -> faceError.postValue(error)
        );
    }


    public void setFaceInFrame(boolean value) {
        faceInFrame.postValue(value);
    }


}

