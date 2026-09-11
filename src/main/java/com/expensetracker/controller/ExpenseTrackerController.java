package com.expensetracker.controller;

import com.expensetracker.ai.AIService;
import com.expensetracker.dao.BudgetDAO;
import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.dao.DatabaseManager;
import com.expensetracker.dao.SettingsDAO;
import com.expensetracker.dao.TransactionDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.theme.FormatUtils;
import com.expensetracker.view.MainFrame;
import com.expensetracker.view.components.BudgetDialog;
import com.expensetracker.view.components.CategoryDialog;
import com.expensetracker.view.components.TransactionDialog;
import java.sql.Connection;
import java.time.YearMonth;
import java.util.List;
import javax.swing.SwingUtilities;

/**
 * Main Controller orchestrating MVC interactions, data persistence, and view updates.
 */
public class ExpenseTrackerController {

    private final TransactionDAO transactionDAO;
    private final CategoryDAO categoryDAO;
    private final BudgetDAO budgetDAO;
    private final SettingsDAO settingsDAO;
    private final AIService aiService;

    private MainFrame mainFrame;

    public ExpenseTrackerController() {
        this.transactionDAO = new TransactionDAO();
        this.categoryDAO = new CategoryDAO();
        this.budgetDAO = new BudgetDAO();
        this.settingsDAO = new SettingsDAO();
        this.aiService = new AIService(transactionDAO, budgetDAO, categoryDAO, settingsDAO);

        // Load persisted preferences
        String currency = settingsDAO.getSetting("currency_symbol", "$");
        FormatUtils.setCurrencySymbol(currency);
    }

    public void setMainFrame(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }

    public TransactionDAO getTransactionDAO() { return transactionDAO; }
    public CategoryDAO getCategoryDAO() { return categoryDAO; }
    public BudgetDAO getBudgetDAO() { return budgetDAO; }
    public SettingsDAO getSettingsDAO() { return settingsDAO; }
    public AIService getAIService() { return aiService; }

    public String getUserName() {
        return settingsDAO.getSetting("user_name", "Alex Vance");
    }

    public void saveUserSettings(String name, String currencySymbol) {
        settingsDAO.setSetting("user_name", name);
        settingsDAO.setSetting("currency_symbol", currencySymbol);
        FormatUtils.setCurrencySymbol(currencySymbol);

        if (mainFrame != null) {
            mainFrame.getTopBar().setUserName(name);
            mainFrame.refreshCurrentView();
        }
    }

    public void showAddTransactionDialog() {
        List<Category> categories = categoryDAO.getAllCategories();
        TransactionDialog dialog = new TransactionDialog(mainFrame, "Add New Transaction", null, categories);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Transaction tx = dialog.getTransaction();
            transactionDAO.addTransaction(tx);
            refreshAllViews();
        }
    }

    public void showEditTransactionDialog(Transaction tx) {
        List<Category> categories = categoryDAO.getAllCategories();
        TransactionDialog dialog = new TransactionDialog(mainFrame, "Edit Transaction", tx, categories);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            transactionDAO.updateTransaction(dialog.getTransaction());
            refreshAllViews();
        }
    }

    public void deleteTransaction(int txId) {
        transactionDAO.deleteTransaction(txId);
        refreshAllViews();
    }

    public void showAddCategoryDialog() {
        CategoryDialog dialog = new CategoryDialog(mainFrame);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            categoryDAO.addCategory(dialog.getCategory());
            refreshAllViews();
        }
    }

    public void deleteCategory(int catId) {
        categoryDAO.deleteCategory(catId);
        refreshAllViews();
    }

    public void showSetBudgetDialog(int preselectedCatId, double currentLimit) {
        List<Category> categories = categoryDAO.getCategoriesByType("EXPENSE");
        BudgetDialog dialog = new BudgetDialog(mainFrame, categories, preselectedCatId, currentLimit);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            String currentMonthYear = YearMonth.now().toString();
            budgetDAO.setBudget(dialog.getSelectedCategoryId(), dialog.getEnteredLimit(), currentMonthYear);
            refreshAllViews();
        }
    }

    public void quickAddWithAI(String text) {
        if (text == null || text.trim().isEmpty()) return;

        Transaction parsedTx = aiService.parseNaturalLanguageTransaction(text);
        if (parsedTx == null || parsedTx.getAmount() <= 0) {
            javax.swing.JOptionPane.showMessageDialog(mainFrame,
                "Could not extract a valid amount from: \"" + text + "\".\nTry: 'Spent $45 on groceries yesterday with credit card'",
                "AI Parser Notice", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        List<Category> categories = categoryDAO.getAllCategories();
        TransactionDialog dialog = new TransactionDialog(mainFrame, "AI Parsed Transaction Preview", parsedTx, categories);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            transactionDAO.addTransaction(dialog.getTransaction());
            refreshAllViews();
        }
    }

    public void reseedSampleData() {
        try (Connection conn = DatabaseManager.getInstance().getConnection()) {
            DatabaseManager.getInstance().seedRealisticTransactions(conn);
            refreshAllViews();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void refreshAllViews() {
        if (mainFrame != null) {
            SwingUtilities.invokeLater(() -> mainFrame.refreshAllViews());
        }
    }
}
