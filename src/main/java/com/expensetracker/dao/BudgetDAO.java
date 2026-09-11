package com.expensetracker.dao;

import com.expensetracker.model.Budget;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for monthly category budgets and spend tracking.
 */
public class BudgetDAO {
    private final DatabaseManager dbManager;

    public BudgetDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public List<Budget> getBudgetsForMonth(String monthYear) {
        List<Budget> list = new ArrayList<>();
        YearMonth ym = YearMonth.parse(monthYear);
        String startDate = ym.atDay(1).format(DateTimeFormatter.ISO_LOCAL_DATE);
        String endDate = ym.atEndOfMonth().format(DateTimeFormatter.ISO_LOCAL_DATE);

        String sql = """
            SELECT c.id AS category_id, c.name AS category_name, c.color_hex AS category_color,
                   COALESCE(b.id, 0) AS budget_id,
                   COALESCE(b.monthly_limit, 0.0) AS monthly_limit,
                   COALESCE(spent_sub.spent, 0.0) AS current_spent
            FROM categories c
            LEFT JOIN budgets b ON c.id = b.category_id AND b.month_year = ?
            LEFT JOIN (
                SELECT category_id, SUM(amount) AS spent
                FROM transactions
                WHERE type = 'EXPENSE' AND date >= ? AND date <= ?
                GROUP BY category_id
            ) spent_sub ON c.id = spent_sub.category_id
            WHERE c.type = 'EXPENSE'
            ORDER BY monthly_limit DESC, c.name ASC;
        """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, monthYear);
            ps.setString(2, startDate);
            ps.setString(3, endDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Budget budget = new Budget(
                        rs.getInt("budget_id"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("category_color"),
                        rs.getDouble("monthly_limit"),
                        monthYear
                    );
                    budget.setCurrentSpent(rs.getDouble("current_spent"));
                    list.add(budget);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean setBudget(int categoryId, double limit, String monthYear) {
        String sql = """
            INSERT INTO budgets (category_id, monthly_limit, month_year)
            VALUES (?, ?, ?)
            ON CONFLICT(category_id, month_year) DO UPDATE SET monthly_limit = excluded.monthly_limit;
        """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            ps.setDouble(2, limit);
            ps.setString(3, monthYear);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteBudget(int id) {
        String sql = "DELETE FROM budgets WHERE id = ?;";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public double getTotalBudgetForMonth(String monthYear) {
        String sql = "SELECT SUM(monthly_limit) FROM budgets WHERE month_year = ?;";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, monthYear);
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
}
