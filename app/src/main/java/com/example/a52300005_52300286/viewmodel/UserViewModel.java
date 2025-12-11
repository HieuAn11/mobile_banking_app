package com.example.a52300005_52300286.viewmodel;

import android.app.Application;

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
            }

            @Override
            public void onFailure(String message) {
                errorLiveData.setValue(message);
            }
        });
    }
    public LiveData<Boolean> changePassword(String oldPass, String newPass) {
        return repository.changePassword(oldPass, newPass);
    }
}
