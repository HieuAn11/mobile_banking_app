package com.example.a52300005_52300286.models;

import java.util.Date;
// Đã loại bỏ import java.math.BigDecimal;

public class SavingAccount extends Account {

    private long balance; // Đã chuyển sang long
    private double profitableRate; // Tỷ lệ lãi suất (Đã chuyển sang double)
    private long profitPerMonth; // Lợi nhuận dự kiến (Đã chuyển sang long)
    private Date lastInterestDate;

    public SavingAccount(String accountId, String userId, String status, Date openDate, long balance, double profitableRate) {
        super(accountId, userId, "SAVING", status, openDate);
        this.balance = balance;
        this.profitableRate = profitableRate;
        // Gọi hàm tính toán
        this.profitPerMonth = calculateProfitPerMonth();
    }

    public SavingAccount() {
        super.setType("SAVING");
        this.balance = 0;
        this.profitableRate = 0.0;
        this.profitPerMonth = 0;
    }

    /**
     * Phương thức tính toán lợi nhuận dự kiến (Sử dụng long/double).
     * @return Lợi nhuận dự kiến mỗi tháng (long).
     */
    private long calculateProfitPerMonth() {
        // Công thức: (Balance * Rate) / 12
        // Chuyển sang long và đảm bảo toán tử double (12.0)
        // Lưu ý: Kết quả này cần được làm tròn/cắt bỏ phần thập phân
        if (balance > 0 && profitableRate > 0) {
            // Tính toán bằng double, sau đó ép kiểu về long
            double monthlyProfit = (double) balance * profitableRate / 12.0;
            return Math.round(monthlyProfit);
        }
        return 0;
    }

    // -------------------------------------------------------------------------
    // Triển khai các phương thức trừu tượng từ Account (Sử dụng long)

    @Override
    public void deposit(long amount) {
        if (amount > 0) {
            this.balance += amount;
            this.profitPerMonth = calculateProfitPerMonth(); // Cập nhật lợi nhuận
        }
    }

    @Override
    public void withdraw(long amount) throws Exception {
        if (this.balance >= amount) {
            this.balance -= amount;
            this.profitPerMonth = calculateProfitPerMonth(); // Cập nhật lợi nhuận
        } else {
            throw new Exception("Insufficient funds.");
        }
    }

    @Override
    public long getBalance() { return balance; } // Trả về long

    // -------------------------------------------------------------------------
    // Getters và Setters riêng (Sử dụng long/double)

    public void setBalance(long balance) {
        this.balance = balance;
        this.profitPerMonth = calculateProfitPerMonth();
    }

    public double getProfitableRate() { return profitableRate; }

    public void setProfitableRate(double profitableRate) {
        this.profitableRate = profitableRate;
        this.profitPerMonth = calculateProfitPerMonth(); // Cập nhật lợi nhuận
    }

    public long getProfitPerMonth() { return profitPerMonth; }

    public Date getLastInterestDate() { return lastInterestDate; }
    public void setLastInterestDate(Date lastInterestDate) { this.lastInterestDate = lastInterestDate; }
}