package com.example.a52300005_52300286.service;

import com.example.a52300005_52300286.models.*;
import java.util.Date;
import java.security.SecureRandom;

public class AccountService {
    // Độ dài mong muốn của số tài khoản (ví dụ: 10 chữ số)
    private static final int ACCOUNT_ID_LENGTH = 10;

    // Khởi tạo SecureRandom một lần
    private final SecureRandom random = new SecureRandom();
    public Account createNewAccount(String userId, String accountType) throws IllegalArgumentException {

        // Thiết lập các thuộc tính chung
        String newAccountId = generateUniqueId();
        Date currentDate = new Date();
        String defaultStatus = "ACTIVE";

        // Giá trị mặc định
        final long DEFAULT_BALANCE = 10000000L; // 10,000,000
        final long DEFAULT_LOAN_BALANCE = 7000000L; // 7,000,000
        final double SAVING_RATE = 0.035; // 3.5%
        final double MORTGAGE_RATE = 0.07; // 7.0%

        switch (accountType.toUpperCase()) {
            case "CHECKING":
                CheckingAccount checking = new CheckingAccount();
                checking.setAccountId(newAccountId);
                checking.setUserId(userId);
                checking.setStatus(defaultStatus);
                checking.setOpenDate(currentDate);
                // Sử dụng long cho Balance
                checking.setBalance(DEFAULT_BALANCE);
                return checking;

            case "SAVING":
                SavingAccount saving = new SavingAccount();
                saving.setAccountId(newAccountId);
                saving.setUserId(userId);
                saving.setStatus(defaultStatus);
                saving.setOpenDate(currentDate);
                // Sử dụng long cho Balance
                saving.setBalance(DEFAULT_BALANCE);
                // Sử dụng double cho ProfitableRate
                saving.setProfitableRate(SAVING_RATE);
                return saving;

            case "MORTGAGE":
                MortgageAccount mortgage = new MortgageAccount();
                mortgage.setAccountId(newAccountId);
                mortgage.setUserId(userId);
                mortgage.setStatus(defaultStatus);
                mortgage.setOpenDate(currentDate);

                // Sử dụng long cho các giá trị tiền tệ
                mortgage.setLoanAmount(DEFAULT_LOAN_BALANCE); // Giả định LoanAmount = OutstandingBalance lúc khởi tạo
                mortgage.setOutstandingBalance(DEFAULT_LOAN_BALANCE);

                // Sử dụng double cho lãi suất
                mortgage.setInterestRate(MORTGAGE_RATE);

                mortgage.setTermInYears(30);
                mortgage.setPaymentFrequency("MONTHLY");
                // Giả sử NextPaymentAmount được tính toán và đặt giá trị ban đầu là 0
                mortgage.setNextPaymentAmount(0L);
                return mortgage;

            default:
                throw new IllegalArgumentException("Invalid account type: " + accountType);
        }
    }


    private String generateUniqueId() {
        // Tạo một đối tượng StringBuilder để xây dựng chuỗi số
        StringBuilder sb = new StringBuilder(ACCOUNT_ID_LENGTH);

        // Đảm bảo chữ số đầu tiên không phải là 0
        sb.append(random.nextInt(9) + 1);

        // Thêm 9 chữ số còn lại (hoặc ACCOUNT_ID_LENGTH - 1)
        for (int i = 0; i < ACCOUNT_ID_LENGTH - 1; i++) {
            // random.nextInt(10) tạo ra số từ 0 đến 9
            sb.append(random.nextInt(10));
        }

        // Trong thực tế, bạn sẽ cần kiểm tra xem ID này đã tồn tại trong Firestore/Database chưa
        // Vòng lặp while (isAccountIdExists(sb.toString())) { regenerate }

        return sb.toString();
    }
}