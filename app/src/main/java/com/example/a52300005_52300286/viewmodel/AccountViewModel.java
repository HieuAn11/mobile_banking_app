package com.example.a52300005_52300286.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a52300005_52300286.models.Account;
import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.repository.AccountRepository;
import com.example.a52300005_52300286.utils.SessionManager;

import java.util.List;

public class AccountViewModel extends AndroidViewModel {

    private final MutableLiveData<User> currentUserLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Account>> accountsLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> currentSavingRate = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> updateError = new MutableLiveData<>();

    public LiveData<Double> getCurrentSavingRate() {
        return currentSavingRate;
    }

    public LiveData<Boolean> getUpdateSuccess() {
        return updateSuccess;
    }

    public LiveData<String> getUpdateError() {
        return updateError;
    }

    public void clearUpdateState() {
        updateSuccess.setValue(false);
        updateError.setValue(null);
    }
    public void reset() {
        currentUserLiveData.setValue(null);
    }


    private final AccountRepository accountRepository = new AccountRepository();

    public AccountViewModel(@NonNull Application application) {
        super(application);

        // Nếu session đã có user thì load luôn
        try {
            User sessionUser = SessionManager.getInstance().getUser();
            if (sessionUser != null) {
                currentUserLiveData.setValue(sessionUser);
                accountsLiveData.setValue(sessionUser.getAccounts());
            }
        } catch (IllegalStateException ignored) {
            // Chưa khởi tạo session
        }
    }

    public LiveData<List<Account>> getAccounts() {
        return accountsLiveData;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }



    /** Load danh sách account của user */
    public void loadAccounts(String userId) {
        accountRepository.loadAccountsByUserId(userId, new AccountRepository.AccountCallback() {
            @Override
            public void onSuccess(List<Account> accounts) {
                accountsLiveData.setValue(accounts);

                // Gán vào user luôn
                User user = currentUserLiveData.getValue();
                if (user != null) {
                    user.setAccounts(accounts);
                    currentUserLiveData.postValue(user);
                    SessionManager.getInstance().setUser(user);
                }
            }

            @Override
            public void onFailure(String error) {
                errorLiveData.setValue(error);
            }
        });
    }

    /** Helper: lấy account checking mặc định */
    public Account getCheckingAccount() {
        User user = currentUserLiveData.getValue();
        if (user != null && user.getAccounts() != null) {
            for (Account acc : user.getAccounts()) {
                if ("CHECKING".equalsIgnoreCase(acc.getType())) {
                    return acc;
                }
            }
        }
        return null;
    }


    public void loadSavingRate() {
        accountRepository.loadSavingRate(new AccountRepository.RateCallback() {
            @Override
            public void onSuccess(double rate) {
                currentSavingRate.setValue(rate);
            }

            @Override
            public void onFailure(String error) {
                updateError.setValue(error);
            }
        });
    }

    public void updateSavingRate(double newRate) {
        accountRepository.updateSavingRate(newRate, new AccountRepository.RateCallback() {
            @Override
            public void onSuccess(double rate) {
                currentSavingRate.setValue(rate);
                updateSuccess.setValue(true);
            }

            @Override
            public void onFailure(String error) {
                updateError.setValue(error);
            }
        });
    }

}
