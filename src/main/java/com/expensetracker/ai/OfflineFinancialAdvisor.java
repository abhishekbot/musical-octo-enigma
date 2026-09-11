package com.expensetracker.ai;

import com.expensetracker.dao.BudgetDAO;
import com.expensetracker.dao.TransactionDAO;
import com.expensetracker.model.Budget;
import com.expensetracker.model.MonthlySummary;
import com.expensetracker.theme.FormatUtils;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Built-in Intelligent Financial Advisor that analyzes SQLite transaction history,
 * detects spending anomalies, evaluates budget adherence, and provides actionable
 * wealth-building recommendations offline without requiring an API key.
 */
public class OfflineFinancialAdvisor {

    private final TransactionDAO transactionDAO;
    private final BudgetDAO budgetDAO;

    public OfflineFinancialAdvisor(TransactionDAO transactionDAO, BudgetDAO budgetDAO) {
        this.transactionDAO = transactionDAO;
        this.budgetDAO = budgetDAO;
    }

    public String generateAdvice(String query) {
        String q = query != null ? query.toLowerCase().trim() : "";
        YearMonth ym = YearMonth.now();
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        double income = transactionDAO.getTotalAmount("INCOME", start, end);
        double expense = transactionDAO.getTotalAmount("EXPENSE", start, end);
        double netSavings = income - expense;
        double savingsRate = income > 0 ? (netSavings / income) * 100.0 : 0.0;
        double lifetimeBalance = transactionDAO.getLifetimeBalance();

        Map<String, Double> categoryExpenses = transactionDAO.getCategoryExpenses(start, end);
        List<Budget> budgets = budgetDAO.getBudgetsForMonth(ym.toString());

        // Question Routing Heuristics

        // 1. Audit / Habit analysis
        if (q.contains("audit") || q.contains("habit") || q.contains("analysis") || q.contains("analyze") || q.contains("review")) {
            return generateComprehensiveAudit(income, expense, netSavings, savingsRate, categoryExpenses, budgets);
        }

        // 2. Budget adherence / Overspending check
        if (q.contains("budget") || q.contains("overspend") || q.contains("limit") || q.contains("threshold")) {
            return generateBudgetEvaluation(budgets, expense);
        }

        // 3. Saving opportunities ("how to save", "cut expense", "save $")
        if (q.contains("save") || q.contains("cut") || q.contains("reduce") || q.contains("frugal")) {
            return generateSavingsRecommendations(categoryExpenses, expense, netSavings);
        }

        // 4. Highest category / where is money going
        if (q.contains("highest") || q.contains("biggest") || q.contains("most") || q.contains("where")) {
            return generateCategoryBreakdownInsight(categoryExpenses, expense);
        }

        // 5. Total Balance / Net Worth
        if (q.contains("balance") || q.contains("net worth") || q.contains("total")) {
            return String.format(
                "### 💼 Financial Position Summary\n\n" +
                "- **Current Lifetime Net Balance**: **%s**\n" +
                "- **This Month's Inflows**: %s\n" +
                "- **This Month's Outflows**: %s\n" +
                "- **Net Monthly Retained Savings**: %s (%.1f%% of revenue)\n\n" +
                "💡 *Insight*: %s",
                FormatUtils.formatCurrency(lifetimeBalance),
                FormatUtils.formatCurrency(income),
                FormatUtils.formatCurrency(expense),
                FormatUtils.formatCurrency(netSavings),
                savingsRate,
                netSavings > 0 ? "You are running a positive cash surplus this period." : "Expenditures currently surpass active inflows. Review discretionary outlays."
            );
        }

        // Default: Executive Snapshot with Quick Guidance
        return generateExecutiveSnapshot(income, expense, netSavings, savingsRate, categoryExpenses, budgets);
    }

    public String generateExecutiveReportAudit(String monthYear) {
        MonthlySummary summary = transactionDAO.getMonthlySummary(monthYear);
        List<Budget> budgets = budgetDAO.getBudgetsForMonth(monthYear);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("### ⚡ AI Executive Financial Audit (%s)\n\n", monthYear));

        double savingsRate = summary.getSavingsRate();
        if (savingsRate >= 25.0) {
            sb.append("• **Health Score**: **Grade A+ (Elite Wealth Accumulation)**. Your savings rate is exceptional, significantly exceeding institutional 20% benchmarks.\n");
        } else if (savingsRate >= 15.0) {
            sb.append("• **Health Score**: **Grade A (Optimal)**. Cash generation remains sound with steady capital retention.\n");
        } else if (savingsRate >= 0.0) {
            sb.append("• **Health Score**: **Grade B (Moderate)**. Cashflow is positive, but capital efficiency has room for improvement.\n");
        } else {
            sb.append("• **Health Score**: **Grade C- (Deficit Warning)**. Outflows exceeded inflows for this billing cycle.\n");
        }

        double change = summary.getExpenseChangePercentage();
        if (change != 0.0) {
            sb.append(String.format("• **Month-over-Month Velocity**: Expenditures changed by **%+.1f%%** compared to previous month.\n", change));
        }

        if (!summary.getTopCategories().isEmpty()) {
            MonthlySummary.CategorySpend top = summary.getTopCategories().get(0);
            sb.append(String.format("• **Primary Outflow Driver**: **%s** accounted for **%.1f%%** (%s) of all expenses.\n",
                top.getCategoryName(), top.getPercentageOfTotal(), FormatUtils.formatCurrency(top.getAmount())));
        }

        sb.append("\n**Strategic Recommendation**: Reallocate 10% of flexible category spending toward high-yield savings or diversified index assets to compound wealth.");
        return sb.toString();
    }

    private String generateComprehensiveAudit(double income, double expense, double netSavings, double savingsRate,
                                              Map<String, Double> categoryExpenses, List<Budget> budgets) {
        StringBuilder sb = new StringBuilder();
        sb.append("### 🔍 Helios Financial Health Audit\n\n");

        // 1. Savings Rate Analysis
        sb.append(String.format("**1. Cashflow & Velocity**: You have recognized **%s** in revenue and deployed **%s** in expenses, capturing a **%.1f%% savings rate** (%s net).\n\n",
            FormatUtils.formatCurrency(income), FormatUtils.formatCurrency(expense), savingsRate, FormatUtils.formatCurrency(netSavings)));

        if (savingsRate >= 20.0) {
            sb.append("✅ **Savings Rating**: **Excellent**. You satisfy institutional wealth preservation targets.\n\n");
        } else if (savingsRate >= 10.0) {
            sb.append("⚖️ **Savings Rating**: **Acceptable**. Consider tapering discretionary categories by 5% to boost emergency reserve velocity.\n\n");
        } else {
            sb.append("⚠️ **Savings Rating**: **Vulnerable**. Your operating cushion is narrow. Prioritize essential non-discretionary commitments.\n\n");
        }

        // 2. Category Concentration
        if (!categoryExpenses.isEmpty()) {
            Map.Entry<String, Double> top = categoryExpenses.entrySet().iterator().next();
            double topShare = expense > 0 ? (top.getValue() / expense) * 100.0 : 0.0;
            sb.append(String.format("**2. Capital Concentration**: Your single largest expenditure driver is **%s** at **%s** (%.1f%% of all outflows).\n\n",
                top.getKey(), FormatUtils.formatCurrency(top.getValue()), topShare));
        }

        // 3. Overspending risks
        List<String> overbudget = new ArrayList<>();
        for (Budget b : budgets) {
            if (b.getMonthlyLimit() > 0 && b.isOverBudget()) {
                overbudget.add(b.getCategoryName());
            }
        }
        if (!overbudget.isEmpty()) {
            sb.append(String.format("🚨 **Active Budget Alerts**: %s have exceeded established ceilings. Immediate discipline recommended.\n\n", String.join(", ", overbudget)));
        } else {
            sb.append("🛡️ **Budget Discipline**: All monitored categories are currently operating within established thresholds.\n\n");
        }

        sb.append("💡 *Next Action*: Ask me *\"Where can I save $200?\"* for an automated discretionary optimization plan.");
        return sb.toString();
    }

    private String generateBudgetEvaluation(List<Budget> budgets, double totalExpense) {
        if (budgets.isEmpty()) {
            return "### 📊 Budget Status\n\nYou have not yet defined category budgets. Navigate to the **Budget** tab to set monthly limits and activate automated monitoring.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("### 🎯 Category Budget Performance\n\n");

        int overCount = 0;
        for (Budget b : budgets) {
            if (b.getMonthlyLimit() <= 0) continue;
            double pct = b.getUsagePercentage();
            String icon = pct > 100.0 ? "🔴" : pct > 80.0 ? "🟡" : "🟢";
            sb.append(String.format("%s **%s**: %s / %s (**%.1f%%** used)\n",
                icon, b.getCategoryName(),
                FormatUtils.formatCurrency(b.getCurrentSpent()),
                FormatUtils.formatCurrency(b.getMonthlyLimit()),
                pct
            ));
            if (b.isOverBudget()) overCount++;
        }

        sb.append("\n");
        if (overCount > 0) {
            sb.append(String.format("⚠️ **Attention Required**: **%d categories** have breached their limit. Freeze discretionary card purchases in these sectors.", overCount));
        } else {
            sb.append("✨ **Flawless Execution**: All budgets are under control with healthy margin remaining for the cycle.");
        }
        return sb.toString();
    }

    private String generateSavingsRecommendations(Map<String, Double> categoryExpenses, double totalExpense, double netSavings) {
        StringBuilder sb = new StringBuilder();
        sb.append("### 💰 Targeted Capital Preservation Strategy\n\n");
        sb.append("Based on your transaction ledger, here is your customized plan to reclaim surplus capital:\n\n");

        double totalIdentified = 0.0;
        int count = 0;

        for (Map.Entry<String, Double> entry : categoryExpenses.entrySet()) {
            String cat = entry.getKey();
            double val = entry.getValue();

            // Target flexible/discretionary categories
            if (cat.contains("Food") || cat.contains("Dining") || cat.contains("Shopping") || 
                cat.contains("Entertainment") || cat.contains("Travel")) {
                double targetReduction = Math.min(val * 0.20, 150.0);
                if (targetReduction >= 20.0) {
                    sb.append(String.format("• **%s**: Current spend is %s. Implementing a 20%% optimization cap yields **+%s/month**.\n",
                        cat, FormatUtils.formatCurrency(val), FormatUtils.formatCurrency(targetReduction)));
                    totalIdentified += targetReduction;
                    count++;
                }
            }
        }

        if (count == 0) {
            sb.append("• **Recurring Review**: Audit monthly recurring software, streaming services, and utility subscription plans.\n");
            totalIdentified = 75.0;
        }

        sb.append(String.format("\n🎯 **Estimated Net Monthly Impact**: **+%s** redirected directly into retained savings or automated investments.",
            FormatUtils.formatCurrency(totalIdentified)));
        return sb.toString();
    }

    private String generateCategoryBreakdownInsight(Map<String, Double> categoryExpenses, double totalExpense) {
        StringBuilder sb = new StringBuilder();
        sb.append("### 📊 Expense Driver Breakdown\n\n");

        if (categoryExpenses.isEmpty()) {
            return "No expenses have been recorded for this period yet.";
        }

        int rank = 1;
        for (Map.Entry<String, Double> entry : categoryExpenses.entrySet()) {
            if (rank > 5) break;
            double share = totalExpense > 0 ? (entry.getValue() / totalExpense) * 100.0 : 0.0;
            sb.append(String.format("%d. **%s**: %s (%.1f%% share)\n", rank++, entry.getKey(), FormatUtils.formatCurrency(entry.getValue()), share));
        }

        return sb.toString();
    }

    private String generateExecutiveSnapshot(double income, double expense, double netSavings, double savingsRate,
                                            Map<String, Double> categoryExpenses, List<Budget> budgets) {
        return String.format(
            "### 🤖 Helios AI Advisor Online\n\n" +
            "I'm continuously monitoring your personal cashflow in real-time.\n\n" +
            "- **Monthly Inflows**: %s\n" +
            "- **Monthly Outflows**: %s\n" +
            "- **Retained Capital**: %s (%.1f%% savings rate)\n\n" +
            "How can I assist you today? You can ask:\n" +
            "• *\"Audit my spending habits\"*\n" +
            "• *\"Where can I save $200?\"*\n" +
            "• *\"Check my budget limits\"*\n" +
            "• Or type an expense: *\"Quick add $45 for groceries yesterday\"*",
            FormatUtils.formatCurrency(income),
            FormatUtils.formatCurrency(expense),
            FormatUtils.formatCurrency(netSavings),
            savingsRate
        );
    }
}
