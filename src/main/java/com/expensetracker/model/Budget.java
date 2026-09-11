package com.expensetracker.model;

/**
 * Represents a monthly budget limit set for a category.
 */
public class Budget {
    private int id;
    private int categoryId;
    private String categoryName;
    private String categoryColor;
    private double monthlyLimit;
    private String monthYear; // Format: "YYYY-MM"
    private double currentSpent; // Evaluated at query time

    public Budget() {}

    public Budget(int id, int categoryId, String categoryName, String categoryColor, double monthlyLimit, String monthYear) {
        this.id = id;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.categoryColor = categoryColor;
        this.monthlyLimit = monthlyLimit;
        this.monthYear = monthYear;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getCategoryColor() { return categoryColor; }
    public void setCategoryColor(String categoryColor) { this.categoryColor = categoryColor; }

    public double getMonthlyLimit() { return monthlyLimit; }
    public void setMonthlyLimit(double monthlyLimit) { this.monthlyLimit = monthlyLimit; }

    public String getMonthYear() { return monthYear; }
    public void setMonthYear(String monthYear) { this.monthYear = monthYear; }

    public double getCurrentSpent() { return currentSpent; }
    public void setCurrentSpent(double currentSpent) { this.currentSpent = currentSpent; }

    public double getRemaining() {
        return Math.max(0, monthlyLimit - currentSpent);
    }

    public double getUsagePercentage() {
        if (monthlyLimit <= 0) return 0.0;
        return (currentSpent / monthlyLimit) * 100.0;
    }

    public boolean isOverBudget() {
        return currentSpent > monthlyLimit;
    }
}
