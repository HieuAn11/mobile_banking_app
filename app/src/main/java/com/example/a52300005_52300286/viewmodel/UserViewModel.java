package com.example.a52300005_52300286.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.repository.UserRepository;

public class UserViewModel extends ViewModel {

    private UserRepository repository;
    private MutableLiveData<User> userLiveData = new MutableLiveData<>();
    private MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public UserViewModel() {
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
}
