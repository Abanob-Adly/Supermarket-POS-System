package com.pos.models;
import java.util.Date;

public class Sale {

    private int saleId;
    private Date saleDate;
    private double totalAmount;
    private int userId;

    public Sale(int saleId, Date saleDate, int userId, double totalAmount) {
        this.saleId = saleId;
        this.saleDate = saleDate;
        this.userId = userId;
        this.totalAmount = totalAmount;
    }

    public int getSaleId() {
        return saleId;
    }

    public Date getSaleDate() {
        return saleDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public int getUserId() {
        return userId;
    }
}
