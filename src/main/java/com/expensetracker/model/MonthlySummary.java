package com.expensetracker.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated statistics and analytics for a specific month.
 */
public class MonthlySummary {
    private String monthYear;
    private double totalIncome;
    private double totalExpense;
    private double netSavings;
    private double savingsRate;
    private double totalBudget;
    private double budgetAdherence; // Percentage of budget adhered to
    private double previousMonthExpense;
    private double expenseChangePercentage;
    private List<CategorySpend> topCategories = new ArrayList<>();

    public static class CategorySpend {
        private String categoryName;
        private String categoryColor;
        private double amount;
        private double percentageOfTotal;

        public CategorySpend(String categoryName, String categoryColor, double amount, double percentageOfTotal) {
            this.categoryName = categoryName;
            this.categoryColor = categoryColor;
            this.amount = amount;
            this.percentageOfTotal = percentageOfTotal;
        }

        public String getCategoryName() { return categoryName; }
        public String getCategoryColor() { return categoryColor; }
        public double getAmount() { return amount; }
        public double getPercentageOfTotal() { return percentageOfTotal; }
    }

    public MonthlySummary() {}

    public String getMonthYear() { return monthYear; }
    public void setMonthYear(String monthYear) { this.monthYear = monthYear; }

    public double getTotalIncome() { return totalIncome; }
    public void setTotalIncome(double totalIncome) { this.totalIncome = totalIncome; }

    public double getTotalExpense() { return totalExpense; }
    public void setTotalExpense(double totalExpense) { this.totalExpense = totalExpense; }

    public double getNetSavings() { return netSavings; }
    public void setNetSavings(double netSavings) { this.netSavings = netSavings; }

    public double getSavingsRate() { return savingsRate; }
    public void setSavingsRate(double savingsRate) { this.savingsRate = savingsRate; }

    public double getTotalBudget() { return totalBudget; }
    public void setTotalBudget(double totalBudget) { this.totalBudget = totalBudget; }

    public double getBudgetAdherence() { return budgetAdherence; }
    public void setBudgetAdherence(double budgetAdherence) { this.budgetAdherence = budgetAdherence; }

    public double getPreviousMonthExpense() { return previousMonthExpense; }
    public void setPreviousMonthExpense(double previousMonthExpense) { this.previousMonthExpense = previousMonthExpense; }

    public double getExpenseChangePercentage() { return expenseChangePercentage; }
    public void setExpenseChangePercentage(double expenseChangePercentage) { this.expenseChangePercentage = expenseChangePercentage; }

    public List<CategorySpend> getTopCategories() { return topCategories; }
    public void setTopCategories(List<CategorySpend> topCategories) { this.topCategories = topCategories; }
}
