package com.example.a52300005_52300286.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.a52300005_52300286.models.Request;
import com.example.a52300005_52300286.repository.RequestRepository;

import java.util.List;

public class RequestViewModel extends ViewModel {

    private RequestRepository repository = new RequestRepository();
    private MutableLiveData<List<Request>> requestLiveData = new MutableLiveData<>();

    public MutableLiveData<List<Request>> getRequestLiveData() {
        return requestLiveData;
    }

    private MutableLiveData<Boolean> createSuccess = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public MutableLiveData<Boolean> getCreateSuccess() {
        return createSuccess;
    }

    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }
    public void loadRequests() {
        repository.getAllRequests(new RequestRepository.RequestCallback() {
            @Override
            public void onSuccess(List<Request> list) {
                requestLiveData.setValue(list);
            }

            @Override
            public void onFailure(String error) {
                requestLiveData.setValue(null);
            }
        });
    }
    public void createRequest(String title, String description, String userId) {
        repository.createRequest(title, description, userId, new RequestRepository.RequestCallback() {
            @Override
            public void onSuccess(List<Request> list) {
                createSuccess.setValue(true);
            }

            @Override
            public void onFailure(String error) {
                createSuccess.setValue(false);
                errorMessage.setValue(error);
            }
        });
    }
}
