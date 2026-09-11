package com.expensetracker.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles SQLite database initialization, table creation, and demo data seeding.
 */
public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static String dbUrl;
    private static DatabaseManager instance;

    private static synchronized String getDbUrl() {
        if (dbUrl == null) {
            dbUrl = resolveDatabaseUrl();
            LOGGER.info("Using SQLite database at: " + dbUrl);
        }
        return dbUrl;
    }

    private static String resolveDatabaseUrl() {
        try {
            java.security.CodeSource cs = DatabaseManager.class.getProtectionDomain().getCodeSource();
            if (cs != null) {
                java.io.File location = new java.io.File(cs.getLocation().toURI());
                java.io.File dir = location.isDirectory() ? location : location.getParentFile();
                if (dir != null && "target".equalsIgnoreCase(dir.getName())) {
                    dir = dir.getParentFile();
                }
                if (dir != null && "classes".equalsIgnoreCase(dir.getName()) && dir.getParentFile() != null && "target".equalsIgnoreCase(dir.getParentFile().getName())) {
                    dir = dir.getParentFile().getParentFile();
                }
                if (dir != null && dir.exists()) {
                    java.io.File db = new java.io.File(dir, "expense_tracker.db");
                    return "jdbc:sqlite:" + db.getAbsolutePath();
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not resolve code location, falling back to local file", e);
        }
        return "jdbc:sqlite:expense_tracker.db";
    }

    private DatabaseManager() {
        initialize();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(getDbUrl());
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    private void initialize() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // 1. Categories Table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS categories (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    icon_name TEXT NOT NULL,
                    color_hex TEXT NOT NULL,
                    is_default INTEGER DEFAULT 0,
                    type TEXT NOT NULL DEFAULT 'EXPENSE'
                );
            """);

            // 2. Transactions Table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    amount REAL NOT NULL,
                    type TEXT NOT NULL,
                    category_id INTEGER,
                    date TEXT NOT NULL,
                    note TEXT,
                    payment_method TEXT,
                    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
                );
            """);

            // 3. Budgets Table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS budgets (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    category_id INTEGER NOT NULL,
                    monthly_limit REAL NOT NULL,
                    month_year TEXT NOT NULL,
                    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
                    UNIQUE(category_id, month_year)
                );
            """);

            // 4. Settings Table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS settings (
                    key TEXT PRIMARY KEY,
                    value TEXT NOT NULL
                );
            """);

            // Check if default categories exist
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM categories;");
            if (rs.next() && rs.getInt(1) == 0) {
                seedInitialData(conn);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database initialization failed", e);
        }
    }

    private void seedInitialData(Connection conn) throws SQLException {
        LOGGER.info("Seeding default categories, budgets, and sample transactions...");

        // Insert standard categories
        String insertCat = "INSERT INTO categories (name, icon_name, color_hex, is_default, type) VALUES (?, ?, ?, 1, ?);";
        try (PreparedStatement ps = conn.prepareStatement(insertCat)) {
            // Expense Categories
            addCategoryBatch(ps, "Food & Dining", "utensils", "#FF7043", "EXPENSE");
            addCategoryBatch(ps, "Transportation", "car", "#42A5F5", "EXPENSE");
            addCategoryBatch(ps, "Housing & Bills", "home", "#AB47BC", "EXPENSE");
            addCategoryBatch(ps, "Shopping", "shopping-bag", "#26A69A", "EXPENSE");
            addCategoryBatch(ps, "Entertainment", "film", "#EC407A", "EXPENSE");
            addCategoryBatch(ps, "Healthcare", "heart-pulse", "#26C6DA", "EXPENSE");
            addCategoryBatch(ps, "Investments", "trending-up", "#7E57C2", "EXPENSE");
            // Income Categories
            addCategoryBatch(ps, "Salary & Wages", "briefcase", "#66BB6A", "INCOME");
            addCategoryBatch(ps, "Freelance & Consulting", "laptop", "#FFCA28", "INCOME");
            ps.executeBatch();
        }

        // Insert initial settings
        String insertSetting = "INSERT OR REPLACE INTO settings (key, value) VALUES (?, ?);";
        try (PreparedStatement ps = conn.prepareStatement(insertSetting)) {
            ps.setString(1, "currency_symbol");
            ps.setString(2, "$");
            ps.executeUpdate();

            ps.setString(1, "user_name");
            ps.setString(2, "Alex Vance");
            ps.executeUpdate();
        }

        // Seed sample transactions for current month and previous month
        seedRealisticTransactions(conn);
    }

    private void addCategoryBatch(PreparedStatement ps, String name, String icon, String color, String type) throws SQLException {
        ps.setString(1, name);
        ps.setString(2, icon);
        ps.setString(3, color);
        ps.setString(4, type);
        ps.addBatch();
    }

    public void seedRealisticTransactions(Connection conn) throws SQLException {
        LocalDate today = LocalDate.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String curMonthYear = today.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String prevMonthYear = today.minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"));

        // Setup default budgets for current month
        String budgetSql = "INSERT OR IGNORE INTO budgets (category_id, monthly_limit, month_year) VALUES (?, ?, ?);";
        try (PreparedStatement ps = conn.prepareStatement(budgetSql)) {
            ps.setInt(1, 1); ps.setDouble(2, 650.0); ps.setString(3, curMonthYear); ps.addBatch(); // Food
            ps.setInt(1, 2); ps.setDouble(2, 350.0); ps.setString(3, curMonthYear); ps.addBatch(); // Transport
            ps.setInt(1, 3); ps.setDouble(2, 1400.0); ps.setString(3, curMonthYear); ps.addBatch(); // Housing
            ps.setInt(1, 4); ps.setDouble(2, 500.0); ps.setString(3, curMonthYear); ps.addBatch(); // Shopping
            ps.setInt(1, 5); ps.setDouble(2, 200.0); ps.setString(3, curMonthYear); ps.addBatch(); // Entertainment
            ps.setInt(1, 6); ps.setDouble(2, 180.0); ps.setString(3, curMonthYear); ps.addBatch(); // Healthcare
            ps.setInt(1, 7); ps.setDouble(2, 800.0); ps.setString(3, curMonthYear); ps.addBatch(); // Investments
            ps.executeBatch();
        }

        // Setup sample transactions
        String txSql = "INSERT INTO transactions (amount, type, category_id, date, note, payment_method) VALUES (?, ?, ?, ?, ?, ?);";
        try (PreparedStatement ps = conn.prepareStatement(txSql)) {
            // Income this month
            addTxBatch(ps, 5400.0, "INCOME", 8, today.withDayOfMonth(1).format(dtf), "Monthly Tech Salary", "Bank Transfer");
            addTxBatch(ps, 850.0, "INCOME", 9, today.withDayOfMonth(Math.min(5, today.lengthOfMonth())).format(dtf), "UI Design Consulting", "UPI/Digital");

            // Expenses this month
            addTxBatch(ps, 1350.0, "EXPENSE", 3, today.withDayOfMonth(2).format(dtf), "Highland Lofts Apartment Rent", "Bank Transfer");
            addTxBatch(ps, 82.50, "EXPENSE", 1, today.withDayOfMonth(3).format(dtf), "Artisan Grocery Market", "Credit Card");
            addTxBatch(ps, 45.00, "EXPENSE", 2, today.withDayOfMonth(4).format(dtf), "Shell Fuel Refill", "Debit Card");
            addTxBatch(ps, 29.99, "EXPENSE", 5, today.withDayOfMonth(5).format(dtf), "Cinema & Snacks", "Credit Card");
            addTxBatch(ps, 140.00, "EXPENSE", 4, today.withDayOfMonth(6).format(dtf), "Nordstrom Summer Apparel", "Credit Card");
            addTxBatch(ps, 500.00, "EXPENSE", 7, today.withDayOfMonth(7).format(dtf), "S&P 500 ETF Contribution", "Bank Transfer");
            addTxBatch(ps, 64.20, "EXPENSE", 1, today.withDayOfMonth(Math.min(8, today.lengthOfMonth())).format(dtf), "Dinner at Bistro Verde", "Credit Card");
            addTxBatch(ps, 32.00, "EXPENSE", 2, today.withDayOfMonth(Math.min(today.getDayOfMonth(), 9)).format(dtf), "Uber Ride Downtown", "Credit Card");
            addTxBatch(ps, 75.00, "EXPENSE", 6, today.withDayOfMonth(Math.min(today.getDayOfMonth(), 10)).format(dtf), "Annual Dental Checkup", "Credit Card");

            // Previous month expenses for comparison
            LocalDate prevMonth = today.minusMonths(1);
            addTxBatch(ps, 5400.0, "INCOME", 8, prevMonth.withDayOfMonth(1).format(dtf), "Monthly Tech Salary", "Bank Transfer");
            addTxBatch(ps, 1350.0, "EXPENSE", 3, prevMonth.withDayOfMonth(2).format(dtf), "Highland Lofts Apartment Rent", "Bank Transfer");
            addTxBatch(ps, 520.0, "EXPENSE", 1, prevMonth.withDayOfMonth(12).format(dtf), "Monthly Grocery & Dinners", "Credit Card");
            addTxBatch(ps, 280.0, "EXPENSE", 2, prevMonth.withDayOfMonth(15).format(dtf), "Commute & Transit Pass", "Debit Card");
            addTxBatch(ps, 420.0, "EXPENSE", 4, prevMonth.withDayOfMonth(18).format(dtf), "Electronics & Gadgets", "Credit Card");
            addTxBatch(ps, 190.0, "EXPENSE", 5, prevMonth.withDayOfMonth(22).format(dtf), "Concert Tickets & Lounge", "Credit Card");
            addTxBatch(ps, 600.0, "EXPENSE", 7, prevMonth.withDayOfMonth(25).format(dtf), "Monthly Crypto & ETF Buy", "Bank Transfer");

            ps.executeBatch();
        }
    }

    private void addTxBatch(PreparedStatement ps, double amount, String type, int catId, String date, String note, String method) throws SQLException {
        ps.setDouble(1, amount);
        ps.setString(2, type);
        ps.setInt(3, catId);
        ps.setString(4, date);
        ps.setString(5, note);
        ps.setString(6, method);
        ps.addBatch();
    }
}
