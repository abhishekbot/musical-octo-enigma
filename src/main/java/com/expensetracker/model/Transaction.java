package com.expensetracker.model;

import java.time.LocalDate;

/**
 * Represents a single financial income or expense entry.
 */
public class Transaction {
    private int id;
    private double amount;
    private String type; // "EXPENSE" or "INCOME"
    private int categoryId;
    private String categoryName;
    private String categoryColor;
    private LocalDate date;
    private String note;
    private String paymentMethod; // "Credit Card", "Debit Card", "Cash", "Bank Transfer", "UPI/Digital"

    public Transaction() {
        this.date = LocalDate.now();
        this.type = "EXPENSE";
        this.paymentMethod = "Credit Card";
    }

    public Transaction(int id, double amount, String type, int categoryId, String categoryName, 
                       String categoryColor, LocalDate date, String note, String paymentMethod) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.categoryColor = categoryColor;
        this.date = date;
        this.note = note;
        this.paymentMethod = paymentMethod;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getCategoryColor() { return categoryColor; }
    public void setCategoryColor(String categoryColor) { this.categoryColor = categoryColor; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public boolean isExpense() {
        return "EXPENSE".equalsIgnoreCase(type);
    }

    public boolean isIncome() {
        return "INCOME".equalsIgnoreCase(type);
    }
}
