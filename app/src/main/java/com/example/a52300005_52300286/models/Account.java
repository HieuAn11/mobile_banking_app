package com.example.a52300005_52300286.models;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Lớp cơ sở (Base Class) cho tất cả các loại tài khoản.
 */
public abstract class Account {

    private String accountId;
    private String userId;
    private String type; // Ví dụ: "CHECKING", "SAVING", "MORTGAGE"
    private String status; // Ví dụ: "ACTIVE", "CLOSED"
    private Date openDate;

//    // Quan hệ: Lịch sử giao dịch (cần class Transaction)
//    private List<Transaction> transactionHistory;

    public Account(String accountId, String userId, String type, String status, Date openDate) {
        this.accountId = accountId;
        this.userId = userId;
        this.type = type;
        this.status = status;
        this.openDate = openDate;
    }

    public Account() {}

    // -------------------------------------------------------------------------
    // Phương thức chung

    // Mặc định, mọi tài khoản đều có thể nạp/rút.
    public abstract void deposit(long amount);
    public abstract void withdraw(long amount) throws Exception;

    // Mọi tài khoản đều có thể xem số dư cơ bản (chỉ để đảm bảo tính nhất quán)
    public abstract long getBalance();

    // -------------------------------------------------------------------------
    // Getters và Setters cho các thuộc tính chung

    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getOpenDate() { return openDate; }
    public void setOpenDate(Date openDate) { this.openDate = openDate; }

//    public List<Transaction> getTransactionHistory() { return transactionHistory; }
//    public void setTransactionHistory(List<Transaction> transactionHistory) { this.transactionHistory = transactionHistory; }
}