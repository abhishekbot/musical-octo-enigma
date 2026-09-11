package com.expensetracker;

import com.expensetracker.controller.ExpenseTrackerController;
import com.expensetracker.dao.DatabaseManager;
import com.expensetracker.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for Helios Desktop Expense Tracker.
 */
public class Main {

    public static void main(String[] args) {
        // Enable high-DPI subpixel text rendering on Windows
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        System.setProperty("sun.java2d.opengl", "true");

        try {
            // Set standard cross-platform look and feel before applying custom UI delegates
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Initialize SQLite database and tables
        DatabaseManager.getInstance();

        // Launch UI on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            ExpenseTrackerController controller = new ExpenseTrackerController();
            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }
}
