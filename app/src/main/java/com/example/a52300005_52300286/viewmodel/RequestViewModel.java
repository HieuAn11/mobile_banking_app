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
}
