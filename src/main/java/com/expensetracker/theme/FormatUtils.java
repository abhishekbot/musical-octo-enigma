package com.expensetracker.theme;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utility for consistent financial formatting with configurable currency symbols.
 */
public final class FormatUtils {

    private static String currencySymbol = "$";
    private static final DecimalFormat CURRENCY_FORMAT;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter MONTH_YEAR_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy");

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        CURRENCY_FORMAT = new DecimalFormat("#,##0.00", symbols);
    }

    private FormatUtils() {}

    public static synchronized String getCurrencySymbol() {
        return currencySymbol;
    }

    public static synchronized void setCurrencySymbol(String symbol) {
        currencySymbol = symbol;
    }

    public static synchronized String formatCurrency(double amount) {
        return currencySymbol + CURRENCY_FORMAT.format(amount);
    }

    public static synchronized String formatCurrencyWithoutDecimals(double amount) {
        return currencySymbol + new DecimalFormat("#,##0").format(amount);
    }

    public static String formatDate(LocalDate date) {
        if (date == null) return "";
        return date.format(DATE_FORMAT);
    }

    public static String formatMonthYear(LocalDate date) {
        if (date == null) return "";
        return date.format(MONTH_YEAR_FORMAT);
    }

    public static String formatPercentage(double pct) {
        return String.format(Locale.US, "%.1f%%", pct);
    }
}
