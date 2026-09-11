package com.expensetracker.dao;

import com.expensetracker.model.MonthlySummary;
import com.expensetracker.model.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for financial transactions.
 */
public class TransactionDAO {
    private final DatabaseManager dbManager;
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    public TransactionDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public int addTransaction(Transaction tx) {
        String sql = """
            INSERT INTO transactions (amount, type, category_id, date, note, payment_method)
            VALUES (?, ?, ?, ?, ?, ?);
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDouble(1, tx.getAmount());
            ps.setString(2, tx.getType());
            ps.setInt(3, tx.getCategoryId());
            ps.setString(4, tx.getDate().format(ISO_DATE));
            ps.setString(5, tx.getNote());
            ps.setString(6, tx.getPaymentMethod());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    tx.setId(keys.getInt(1));
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean updateTransaction(Transaction tx) {
        String sql = """
            UPDATE transactions 
            SET amount = ?, type = ?, category_id = ?, date = ?, note = ?, payment_method = ?
            WHERE id = ?;
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, tx.getAmount());
            ps.setString(2, tx.getType());
            ps.setInt(3, tx.getCategoryId());
            ps.setString(4, tx.getDate().format(ISO_DATE));
            ps.setString(5, tx.getNote());
            ps.setString(6, tx.getPaymentMethod());
            ps.setInt(7, tx.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteTransaction(int id) {
        String sql = "DELETE FROM transactions WHERE id = ?;";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Transaction> getAllTransactions() {
        return filterTransactions(null, null, null, null, null);
    }

    public List<Transaction> getRecentTransactions(int limit) {
        List<Transaction> list = new ArrayList<>();
        String sql = """
            SELECT t.id, t.amount, t.type, t.category_id, t.date, t.note, t.payment_method,
                   c.name AS category_name, c.color_hex AS category_color
            FROM transactions t
            LEFT JOIN categories c ON t.category_id = c.id
            ORDER BY t.date DESC, t.id DESC
            LIMIT ?;
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransaction(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Transaction> filterTransactions(String query, Integer categoryId, String type, 
                                               LocalDate startDate, LocalDate endDate) {
        List<Transaction> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT t.id, t.amount, t.type, t.category_id, t.date, t.note, t.payment_method,
                   c.name AS category_name, c.color_hex AS category_color
            FROM transactions t
            LEFT JOIN categories c ON t.category_id = c.id
            WHERE 1=1
        """);

        List<Object> params = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            sql.append(" AND (t.note LIKE ? OR c.name LIKE ? OR t.payment_method LIKE ?)");
            String pattern = "%" + query.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (categoryId != null && categoryId > 0) {
            sql.append(" AND t.category_id = ?");
            params.add(categoryId);
        }

        if (type != null && !type.equals("ALL") && !type.trim().isEmpty()) {
            sql.append(" AND t.type = ?");
            params.add(type);
        }

        if (startDate != null) {
            sql.append(" AND t.date >= ?");
            params.add(startDate.format(ISO_DATE));
        }

        if (endDate != null) {
            sql.append(" AND t.date <= ?");
            params.add(endDate.format(ISO_DATE));
        }

        sql.append(" ORDER BY t.date DESC, t.id DESC;");

        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTransaction(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public double getTotalAmount(String type, LocalDate start, LocalDate end) {
        String sql = "SELECT SUM(amount) FROM transactions WHERE type = ? AND date >= ? AND date <= ?;";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, start.format(ISO_DATE));
            ps.setString(3, end.format(ISO_DATE));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public double getLifetimeBalance() {
        String sql = """
            SELECT 
                COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END), 0) -
                COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END), 0)
            FROM transactions;
        """;
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public Map<String, Double> getCategoryExpenses(LocalDate start, LocalDate end) {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = """
            SELECT COALESCE(c.name, 'Uncategorized') AS cat_name, SUM(t.amount) AS total
            FROM transactions t
            LEFT JOIN categories c ON t.category_id = c.id
            WHERE t.type = 'EXPENSE' AND t.date >= ? AND t.date <= ?
            GROUP BY c.name
            ORDER BY total DESC;
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, start.format(ISO_DATE));
            ps.setString(2, end.format(ISO_DATE));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("cat_name"), rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public Map<String, double[]> getMonthlyComparison(int monthsCount) {
        // Returns map of "YYYY-MM" -> [income, expense]
        Map<String, double[]> result = new LinkedHashMap<>();
        YearMonth current = YearMonth.now();

        for (int i = monthsCount - 1; i >= 0; i--) {
            YearMonth ym = current.minusMonths(i);
            String ymStr = ym.toString();
            result.put(ymStr, new double[]{0.0, 0.0});
        }

        String sql = """
            SELECT strftime('%Y-%m', date) as ym, type, SUM(amount) as total
            FROM transactions
            WHERE date >= ?
            GROUP BY ym, type
            ORDER BY ym ASC;
        """;
        LocalDate earliest = current.minusMonths(monthsCount - 1).atDay(1);
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, earliest.format(ISO_DATE));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ym = rs.getString("ym");
                    String type = rs.getString("type");
                    double total = rs.getDouble("total");
                    if (result.containsKey(ym)) {
                        if ("INCOME".equalsIgnoreCase(type)) {
                            result.get(ym)[0] = total;
                        } else {
                            result.get(ym)[1] = total;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public MonthlySummary getMonthlySummary(String monthYear) {
        MonthlySummary summary = new MonthlySummary();
        summary.setMonthYear(monthYear);

        YearMonth ym = YearMonth.parse(monthYear);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        double income = getTotalAmount("INCOME", start, end);
        double expense = getTotalAmount("EXPENSE", start, end);
        summary.setTotalIncome(income);
        summary.setTotalExpense(expense);
        summary.setNetSavings(income - expense);
        summary.setSavingsRate(income > 0 ? ((income - expense) / income) * 100.0 : 0.0);

        // Previous month expense comparison
        YearMonth prevYm = ym.minusMonths(1);
        double prevExpense = getTotalAmount("EXPENSE", prevYm.atDay(1), prevYm.atEndOfMonth());
        summary.setPreviousMonthExpense(prevExpense);
        if (prevExpense > 0) {
            double change = ((expense - prevExpense) / prevExpense) * 100.0;
            summary.setExpenseChangePercentage(change);
        }

        // Top categories
        Map<String, Double> catExpenses = getCategoryExpenses(start, end);
        List<MonthlySummary.CategorySpend> topCats = new ArrayList<>();
        int count = 0;
        for (Map.Entry<String, Double> entry : catExpenses.entrySet()) {
            if (count++ >= 3) break;
            double pct = expense > 0 ? (entry.getValue() / expense) * 100.0 : 0.0;
            topCats.add(new MonthlySummary.CategorySpend(entry.getKey(), "#7C4DFF", entry.getValue(), pct));
        }
        summary.setTopCategories(topCats);

        return summary;
    }

    private Transaction mapTransaction(ResultSet rs) throws SQLException {
        return new Transaction(
            rs.getInt("id"),
            rs.getDouble("amount"),
            rs.getString("type"),
            rs.getInt("category_id"),
            rs.getString("category_name") != null ? rs.getString("category_name") : "Uncategorized",
            rs.getString("category_color") != null ? rs.getString("category_color") : "#7C4DFF",
            LocalDate.parse(rs.getString("date")),
            rs.getString("note") != null ? rs.getString("note") : "",
            rs.getString("payment_method") != null ? rs.getString("payment_method") : "Other"
        );
    }
}
