package com.example.a52300005_52300286.models;

import java.util.Date; // Don't forget to import java.util.Date

public class Request {
    // Private Instance Variables (Fields)
    private String id;
    private String userId;
    private String title;
    private String status;
    private String description;
    private Date createAt; // Note: java.util.Date is typically used

    // chi dung de display

    private transient String customerName;
    private transient String customerPhone;
    private transient String customerCCCD;
    private transient String customerEmail;

    // Getter & Setter
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerCCCD() { return customerCCCD; }
    public void setCustomerCCCD(String customerCCCD) { this.customerCCCD = customerCCCD; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    // 1. Constructors

    public Request() {
    }

    public Request(String id, String userId, String title, String status, String description, Date createAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.status = status;
        this.description = description;
        this.createAt = createAt;
    }

    // 2. Getter Methods (Accessors)

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public Date getCreateAt() {
        return createAt;
    }

    // 3. Setter Methods (Mutators)

    public void setId(String id) {
        this.id = id;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCreateAt(Date createAt) {
        this.createAt = createAt;
    }
}
