package com.expensetracker.ai;

import com.expensetracker.dao.BudgetDAO;
import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.dao.SettingsDAO;
import com.expensetracker.dao.TransactionDAO;
import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.theme.FormatUtils;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.swing.SwingUtilities;

/**
 * Orchestrates AI features, automatically choosing between live Google Gemini Cloud API
 * and the built-in Offline Intelligence Advisor.
 */
public class AIService {

    private final TransactionDAO transactionDAO;
    private final BudgetDAO budgetDAO;
    private final CategoryDAO categoryDAO;
    private final SettingsDAO settingsDAO;

    private final GeminiClient geminiClient;
    private final OfflineFinancialAdvisor offlineAdvisor;

    public AIService(TransactionDAO transactionDAO, BudgetDAO budgetDAO, 
                     CategoryDAO categoryDAO, SettingsDAO settingsDAO) {
        this.transactionDAO = transactionDAO;
        this.budgetDAO = budgetDAO;
        this.categoryDAO = categoryDAO;
        this.settingsDAO = settingsDAO;

        this.geminiClient = new GeminiClient();
        this.offlineAdvisor = new OfflineFinancialAdvisor(transactionDAO, budgetDAO);
    }

    public String getGeminiApiKey() {
        String key = settingsDAO.getSetting("gemini_api_key", "");
        if (key.isEmpty()) {
            key = System.getenv("GEMINI_API_KEY");
        }
        if (key == null || key.isEmpty()) {
            key = System.getenv("GOOGLE_API_KEY");
        }
        return key != null ? key.trim() : "";
    }

    public void setGeminiApiKey(String apiKey) {
        settingsDAO.setSetting("gemini_api_key", apiKey != null ? apiKey.trim() : "");
    }

    public boolean isGeminiConfigured() {
        String key = getGeminiApiKey();
        return key != null && !key.isEmpty();
    }

    public String getAIStatus() {
        return isGeminiConfigured() ? "Gemini 1.5 Flash (Cloud)" : "Helios Offline Intelligence";
    }

    public Transaction parseNaturalLanguageTransaction(String text) {
        List<Category> categories = categoryDAO.getAllCategories();
        return NaturalLanguageParser.parseTransaction(text, categories);
    }

    public String generateReportAudit(String monthYear) {
        return offlineAdvisor.generateExecutiveReportAudit(monthYear);
    }

    /**
     * Dispatches AI advisor requests asynchronously to prevent freezing the Swing EDT.
     */
    public CompletableFuture<String> askAdvisorAsync(String userQuery) {
        return CompletableFuture.supplyAsync(() -> {
            String apiKey = getGeminiApiKey();

            if (!apiKey.isEmpty()) {
                try {
                    String contextPrompt = buildFinancialPrompt(userQuery);
                    return geminiClient.generateContent(apiKey, contextPrompt);
                } catch (Exception e) {
                    // Fall back to offline advisor if network fails
                    String fallback = offlineAdvisor.generateAdvice(userQuery);
                    return fallback + "\n\n*(Note: Cloud Gemini API was unreachable; answered via Helios Offline Core)*";
                }
            } else {
                return offlineAdvisor.generateAdvice(userQuery);
            }
        });
    }

    private String buildFinancialPrompt(String userQuery) {
        YearMonth ym = YearMonth.now();
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        double income = transactionDAO.getTotalAmount("INCOME", start, end);
        double expense = transactionDAO.getTotalAmount("EXPENSE", start, end);
        double balance = transactionDAO.getLifetimeBalance();
        Map<String, Double> categoryExpenses = transactionDAO.getCategoryExpenses(start, end);
        List<Budget> budgets = budgetDAO.getBudgetsForMonth(ym.toString());

        StringBuilder sb = new StringBuilder();
        sb.append("You are Helios AI, an elite fintech personal financial advisor in a premium dark dashboard. ");
        sb.append("Answer the user's inquiry concisely using clean markdown with bold highlights, bullets, and clear dollar amounts. ");
        sb.append("Here is the user's live financial context:\n");
        sb.append(String.format("- Total Net Worth / Balance: %s\n", FormatUtils.formatCurrency(balance)));
        sb.append(String.format("- This Month (%s) Income: %s\n", ym, FormatUtils.formatCurrency(income)));
        sb.append(String.format("- This Month (%s) Expenses: %s\n", ym, FormatUtils.formatCurrency(expense)));
        sb.append(String.format("- Net Savings: %s\n", FormatUtils.formatCurrency(income - expense)));

        sb.append("- Category Expenses this month:\n");
        for (Map.Entry<String, Double> entry : categoryExpenses.entrySet()) {
            sb.append(String.format("  * %s: %s\n", entry.getKey(), FormatUtils.formatCurrency(entry.getValue())));
        }

        sb.append("- Category Budgets & Utilization:\n");
        for (Budget b : budgets) {
            if (b.getMonthlyLimit() > 0) {
                sb.append(String.format("  * %s: Spent %s of limit %s (%.1f%% used)\n",
                    b.getCategoryName(), FormatUtils.formatCurrency(b.getCurrentSpent()),
                    FormatUtils.formatCurrency(b.getMonthlyLimit()), b.getUsagePercentage()));
            }
        }

        sb.append("\nUser Question: ").append(userQuery);
        return sb.toString();
    }
}
