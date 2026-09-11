package com.expensetracker.ai;

import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Natural Language Processing parser that extracts structured financial transaction data
 * (amount, category, type, date, payment method, clean note) from unstructured user text.
 */
public class NaturalLanguageParser {

    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(?:[$€£₹¥]\\s*|\\b)(\\d{1,3}(?:,\\d{3})*(?:\\.\\d{1,2})?|\\d+(?:\\.\\d{1,2})?)(?:\\s*[$€£₹¥])?");
    private static final Pattern YESTERDAY_PATTERN = Pattern.compile("\\byesterday\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern TODAY_PATTERN = Pattern.compile("\\btoday\\b", Pattern.CASE_INSENSITIVE);

    public static Transaction parseTransaction(String input, List<Category> availableCategories) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }

        String raw = input.trim();
        Transaction tx = new Transaction();

        // 1. Extract Amount
        double amount = 0.0;
        Matcher amountMatcher = AMOUNT_PATTERN.matcher(raw);
        String matchedAmountStr = null;
        while (amountMatcher.find()) {
            String valStr = amountMatcher.group(1).replace(",", "");
            try {
                double parsed = Double.parseDouble(valStr);
                if (parsed > 0) {
                    amount = parsed;
                    matchedAmountStr = amountMatcher.group(0);
                    break;
                }
            } catch (NumberFormatException ignored) {}
        }
        tx.setAmount(amount);

        // 2. Extract Type (EXPENSE vs INCOME)
        String lower = raw.toLowerCase();
        boolean isIncome = lower.contains("salary") || lower.contains("received") || 
                           lower.contains("income") || lower.contains("bonus") || 
                           lower.contains("earned") || lower.contains("freelance") ||
                           lower.contains("dividend") || lower.contains("refund");
        tx.setType(isIncome ? "INCOME" : "EXPENSE");

        // 3. Extract Date
        if (YESTERDAY_PATTERN.matcher(raw).find()) {
            tx.setDate(LocalDate.now().minusDays(1));
        } else {
            tx.setDate(LocalDate.now());
        }

        // 4. Extract Payment Method
        if (lower.contains("credit") || lower.contains("visa") || lower.contains("mastercard") || lower.contains("amex")) {
            tx.setPaymentMethod("Credit Card");
        } else if (lower.contains("debit")) {
            tx.setPaymentMethod("Debit Card");
        } else if (lower.contains("cash")) {
            tx.setPaymentMethod("Cash");
        } else if (lower.contains("transfer") || lower.contains("wire") || lower.contains("bank") || lower.contains("ach")) {
            tx.setPaymentMethod("Bank Transfer");
        } else if (lower.contains("upi") || lower.contains("paypal") || lower.contains("venmo") || lower.contains("apple pay") || lower.contains("gpay")) {
            tx.setPaymentMethod("UPI/Digital");
        } else {
            tx.setPaymentMethod("Credit Card");
        }

        // 5. Match Category
        Category bestCategory = matchCategory(lower, isIncome, availableCategories);
        if (bestCategory != null) {
            tx.setCategoryId(bestCategory.getId());
            tx.setCategoryName(bestCategory.getName());
            tx.setCategoryColor(bestCategory.getColorHex());
        } else if (availableCategories != null && !availableCategories.isEmpty()) {
            Category fallback = availableCategories.get(0);
            tx.setCategoryId(fallback.getId());
            tx.setCategoryName(fallback.getName());
            tx.setCategoryColor(fallback.getColorHex());
        }

        // 6. Clean and format Note
        String cleanNote = extractCleanNote(raw, matchedAmountStr);
        tx.setNote(cleanNote);

        return tx;
    }

    private static Category matchCategory(String lower, boolean isIncome, List<Category> categories) {
        if (categories == null) return null;

        // Direct name match
        for (Category c : categories) {
            if (lower.contains(c.getName().toLowerCase())) {
                return c;
            }
        }

        if (isIncome) {
            for (Category c : categories) {
                if ("INCOME".equalsIgnoreCase(c.getType())) {
                    if (lower.contains("freelance") && c.getName().toLowerCase().contains("freelance")) return c;
                    if (lower.contains("salary") && c.getName().toLowerCase().contains("salary")) return c;
                    return c;
                }
            }
        }

        // Heuristic keyword associations for expenses
        if (containsAny(lower, "food", "dining", "dinner", "lunch", "breakfast", "groceries", "grocery", 
                               "restaurant", "pizza", "burger", "cafe", "market", "bistro", "coffee", "starbucks", "snack", "eat")) {
            return findCategoryByKeyword(categories, "Food", "Dining");
        }
        if (containsAny(lower, "uber", "lyft", "gas", "fuel", "shell", "transit", "train", "bus", 
                               "flight", "metro", "commute", "cab", "taxi", "parking", "car")) {
            return findCategoryByKeyword(categories, "Transport", "Travel");
        }
        if (containsAny(lower, "rent", "mortgage", "electric", "electricity", "water", "wifi", 
                               "internet", "utility", "utilities", "power", "bill", "apartment", "house")) {
            return findCategoryByKeyword(categories, "Housing", "Bills");
        }
        if (containsAny(lower, "amazon", "shopping", "shoes", "clothes", "apparel", "gadget", 
                               "electronics", "store", "mall", "nordstrom", "bought")) {
            return findCategoryByKeyword(categories, "Shopping");
        }
        if (containsAny(lower, "cinema", "movie", "movies", "netflix", "spotify", "concert", 
                               "game", "steam", "theatre", "club", "party", "drinks", "bar")) {
            return findCategoryByKeyword(categories, "Entertainment");
        }
        if (containsAny(lower, "doctor", "dental", "dentist", "medicine", "pharmacy", "hospital", 
                               "gym", "fitness", "health", "clinic")) {
            return findCategoryByKeyword(categories, "Healthcare");
        }
        if (containsAny(lower, "stock", "stocks", "crypto", "etf", "bitcoin", "share", 
                               "investment", "invest", "401k", "fund")) {
            return findCategoryByKeyword(categories, "Investment");
        }

        return null;
    }

    private static boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    private static Category findCategoryByKeyword(List<Category> categories, String... terms) {
        for (Category c : categories) {
            String nameLower = c.getName().toLowerCase();
            for (String t : terms) {
                if (nameLower.contains(t.toLowerCase())) return c;
            }
        }
        return null;
    }

    private static String extractCleanNote(String raw, String matchedAmountStr) {
        String note = raw;
        if (matchedAmountStr != null) {
            note = note.replace(matchedAmountStr, "");
        }
        // Remove payment method and relative date words from note
        note = note.replaceAll("(?i)\\b(on|using|via|with|by)?\\s*(credit card|debit card|cash|bank transfer|upi|digital)\\b", "");
        note = note.replaceAll("(?i)\\b(yesterday|today|tomorrow)\\b", "");
        note = note.replaceAll("(?i)^\\s*(spent|paid|bought|received|got|for|on)\\s*", "");
        note = note.replaceAll("(?i)\\s+(for|on|at)\\s*$", "");
        note = note.replaceAll("\\s{2,}", " ").trim();

        if (note.isEmpty()) {
            note = "Transaction Entry";
        } else {
            // Capitalize first letter
            note = Character.toUpperCase(note.charAt(0)) + note.substring(1);
        }
        return note;
    }
}
