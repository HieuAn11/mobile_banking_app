package com.example.a52300005_52300286.viewmodel;

import static android.content.Context.MODE_PRIVATE;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.repository.UserRepository;

import java.util.List;

public class UserViewModel extends AndroidViewModel {

    private UserRepository repository;
    private MutableLiveData<User> userLiveData = new MutableLiveData<>();
    private MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private String userId;
    private User currentUser;
    private final MutableLiveData<List<User>> usersLiveData = new MutableLiveData<>();

    public LiveData<List<User>> getUsersLiveData() {
        return usersLiveData;
    }

    public void loadUsers() {
        repository.getAllUsers(usersLiveData);
    }
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }
    public void clearCurrentUser() {
        currentUser = null;
    }

    public void setUserId(String id) {
        this.userId = id;
    }

    public String getUserId() {
        return this.userId;
    }

    public UserViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository();
    }


    public LiveData<User> getUserLiveData() {
        return userLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void login(String phone, String password) {
        repository.login(phone, password, new UserRepository.OnLoginResultListener() {
            @Override
            public void onSuccess(User user) {
                userLiveData.setValue(user);

                // Lưu credentials để dùng vân tay
                saveLoginCredentials(user, password);
            }

            @Override
            public void onFailure(String message) {
                errorLiveData.setValue(message);
            }
        });
    }

    private void saveLoginCredentials(User user, String password) {
        SharedPreferences prefs = getApplication().getSharedPreferences("login_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("phone", user.getPhone());
        editor.putString("password", password); // bạn có thể mã hóa trước khi lưu
        editor.putString("fullname", user.getFullName());
        editor.apply();
    }


    public LiveData<Boolean> changePassword(String oldPass, String newPass) {
        return repository.changePassword(oldPass, newPass);
    }

    private MutableLiveData<String> changeEmailStatus = new MutableLiveData<>();
    public LiveData<String> getChangeEmailStatus() { return changeEmailStatus; }

    public void changeEmail(String newEmail) {
        repository.updateEmail(newEmail, new UserRepository.OnEmailChangeListener() {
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
    private MutableLiveData<String> avatarStatus = new MutableLiveData<>();
    public LiveData<String> getAvatarStatus() { return avatarStatus; }

    public void changeAvatar(Uri imageUri) {
        repository.updateAvatar(imageUri, new UserRepository.OnAvatarChangeListener() {
            @Override
            public void onSuccess(String url) {
                avatarStatus.postValue(url);
            }

            @Override
            public void onFailure(String message) {
                avatarStatus.postValue("error:" + message);
            }
        });
    }

    private final MutableLiveData<String> changePinStatus = new MutableLiveData<>();

    public LiveData<String> getChangePinStatus() {
        return changePinStatus;
    }

    public void changePin(String uid, String oldPin, String newPin, String confirmPin) {
        if (!newPin.equals(confirmPin)) {
            changePinStatus.setValue("New PIN and confirm PIN do not match");
            return;
        }

        repository.checkAndUpdatePin(uid, oldPin, newPin, (success, message) -> {
            changePinStatus.postValue(message);
        });
    }
}
