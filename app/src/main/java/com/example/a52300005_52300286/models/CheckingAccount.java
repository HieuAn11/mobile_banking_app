package com.example.a52300005_52300286.models;

import java.util.Date;

public class CheckingAccount extends Account {

    private long balance; // Đã chuyển sang long

    public CheckingAccount(String accountId, String userId, String status, Date openDate, long balance) {
        super(accountId, userId, "CHECKING", status, openDate);
        this.balance = balance;
    }

    public CheckingAccount() {
        super.setType("CHECKING");
        this.balance = 0;
    }

    // -------------------------------------------------------------------------
    // Triển khai các phương thức trừu tượng từ Account

    // Đã thay đổi tham số đầu vào và logic sử dụng kiểu long
    @Override
    public void deposit(long amount) {
        // So sánh long: Dùng > 0 (thay vì compareTo(BigDecimal.ZERO) > 0)
        if (amount > 0) {
            // Cộng long: Dùng toán tử + (thay vì add(amount))
            this.balance += amount;
            // Logic tạo Transaction cần được thêm vào service
        }
    }

    // Đã thay đổi tham số đầu vào và logic sử dụng kiểu long
    @Override
    public void withdraw(long amount) throws Exception {
        // So sánh long: Dùng >= 0 (thay vì compareTo(amount) >= 0)
        if (this.balance >= amount) {
            // Trừ long: Dùng toán tử - (thay vì subtract(amount))
            this.balance -= amount;
            // Logic tạo Transaction
        } else {
            // Chỉ thông báo lỗi thiếu tiền
            throw new Exception("Insufficient funds.");
        }
    }

    // Đã thay đổi kiểu trả về thành long (thay vì BigDecimal)
    @Override
    public long getBalance() { return balance; }


    // -------------------------------------------------------------------------
    // Getters và Setters riêng

    // Đã thay đổi tham số đầu vào thành long
    public void setBalance(long balance) { this.balance = balance; }
}