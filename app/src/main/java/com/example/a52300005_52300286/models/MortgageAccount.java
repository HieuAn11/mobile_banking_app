package com.example.a52300005_52300286.models;

import java.util.Date;

public class MortgageAccount extends Account {

    private long loanAmount; // Đã chuyển sang long
    private long outstandingBalance; // Đã chuyển sang long
    private double interestRate; // Đã chuyển sang double
    private int termInYears;
    private String paymentFrequency;
    private long nextPaymentAmount; // Đã chuyển sang long
    private Date nextPaymentDate;

    public MortgageAccount() {
        super.setType("MORTGAGE");
        this.outstandingBalance = 0; // Giá trị 0 tương đương với BigDecimal.ZERO
    }

    // Constructor đã được cập nhật
    public MortgageAccount(String accountId, String userId, String status, Date openDate, long loanAmount, long outstandingBalance, double interestRate, int termInYears, String paymentFrequency, long nextPaymentAmount, Date nextPaymentDate) {
        super(accountId, userId, "MORTGAGE", status, openDate);
        this.loanAmount = loanAmount;
        this.outstandingBalance = outstandingBalance;
        this.interestRate = interestRate;
        this.termInYears = termInYears;
        this.paymentFrequency = paymentFrequency;
        this.nextPaymentAmount = nextPaymentAmount;
        this.nextPaymentDate = nextPaymentDate;
    }

    // -------------------------------------------------------------------------
    // Triển khai các phương thức trừu tượng từ Account (Sử dụng long)

    @Override
    public void deposit(long amount) {
        // Trả nợ (Deposit)
        if (amount > 0) {
            this.outstandingBalance -= amount; // Trừ nợ
            // Logic tạo Transaction (LOAN_PAYMENT)
        }
    }

    @Override
    public void withdraw(long amount) throws Exception {
        // Thường không cho phép rút tiền từ tài khoản thế chấp theo nghĩa thông thường
        throw new Exception("Withdrawal is not allowed from a Mortgage Account.");
    }

    @Override
    public long getBalance() { return outstandingBalance; } // Trả về long

    // -------------------------------------------------------------------------
    // Getters và Setters riêng (Đã được cập nhật)

    public long getLoanAmount() { return loanAmount; }
    public void setLoanAmount(long loanAmount) { this.loanAmount = loanAmount; }

    public long getOutstandingBalance() { return outstandingBalance; }
    public void setOutstandingBalance(long outstandingBalance) { this.outstandingBalance = outstandingBalance; }

    public double getInterestRate() { return interestRate; }
    public void setInterestRate(double interestRate) { this.interestRate = interestRate; }

    public int getTermInYears() { return termInYears; }
    public void setTermInYears(int termInYears) { this.termInYears = termInYears; }

    public String getPaymentFrequency() { return paymentFrequency; }
    public void setPaymentFrequency(String paymentFrequency) { this.paymentFrequency = paymentFrequency; }

    public long getNextPaymentAmount() { return nextPaymentAmount; }
    public void setNextPaymentAmount(long nextPaymentAmount) { this.nextPaymentAmount = nextPaymentAmount; }

    public Date getNextPaymentDate() { return nextPaymentDate; }
    public void setNextPaymentDate(Date nextPaymentDate) { this.nextPaymentDate = nextPaymentDate; }
}