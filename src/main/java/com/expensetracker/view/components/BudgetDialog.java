package com.expensetracker.view.components;

import com.expensetracker.model.Category;
import com.expensetracker.theme.ThemeColors;
import com.expensetracker.theme.ThemeFonts;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Modern modal dialog for setting or editing monthly category budget limits.
 */
public class BudgetDialog extends JDialog {

    private final JComboBox<Category> categoryCombo;
    private final ModernTextField limitField;
    private boolean confirmed = false;
    private int selectedCategoryId;
    private double enteredLimit;

    public BudgetDialog(Frame owner, List<Category> categories, int preselectedCatId, double currentLimit) {
        super(owner, "Set Monthly Category Budget", true);
        setResizable(false);
        getContentPane().setBackground(ThemeColors.CARD_BG_TOP);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(ThemeColors.CARD_BG_TOP);
        mainPanel.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel titleLabel = new JLabel("Category Budget Limit");
        titleLabel.setFont(ThemeFonts.TITLE);
        titleLabel.setForeground(ThemeColors.TEXT_PRIMARY);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(ThemeColors.CARD_BG_TOP);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel catLabel = new JLabel("Category");
        catLabel.setFont(ThemeFonts.BODY_BOLD);
        catLabel.setForeground(ThemeColors.TEXT_MUTED);
        formPanel.add(catLabel, gbc);

        gbc.gridx = 1;
        categoryCombo = new JComboBox<>(new DefaultComboBoxModel<>(categories.toArray(new Category[0])));
        categoryCombo.setBackground(ThemeColors.INPUT_BG);
        categoryCombo.setForeground(ThemeColors.TEXT_PRIMARY);
        categoryCombo.setFont(ThemeFonts.BODY);
        categoryCombo.setPreferredSize(new Dimension(220, 38));
        categoryCombo.setBorder(BorderFactory.createLineBorder(ThemeColors.INPUT_BORDER, 1));
        for (Category c : categories) {
            if (c.getId() == preselectedCatId) {
                categoryCombo.setSelectedItem(c);
                break;
            }
        }
        formPanel.add(categoryCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel limLabel = new JLabel("Monthly Limit");
        limLabel.setFont(ThemeFonts.BODY_BOLD);
        limLabel.setForeground(ThemeColors.TEXT_MUTED);
        formPanel.add(limLabel, gbc);

        gbc.gridx = 1;
        limitField = new ModernTextField("0.00", 15);
        if (currentLimit > 0) {
            limitField.setText(String.format("%.2f", currentLimit));
        }
        formPanel.add(limitField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setBackground(ThemeColors.CARD_BG_TOP);

        GradientButton cancelBtn = new GradientButton("Cancel", GradientButton.ButtonStyle.SECONDARY_OUTLINE);
        cancelBtn.addActionListener(e -> dispose());

        GradientButton saveBtn = new GradientButton("Set Budget", GradientButton.ButtonStyle.PRIMARY_GRADIENT);
        saveBtn.addActionListener(e -> {
            try {
                double val = Double.parseDouble(limitField.getText().trim());
                if (val < 0) {
                    JOptionPane.showMessageDialog(this, "Limit cannot be negative.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Category cat = (Category) categoryCombo.getSelectedItem();
                if (cat == null) return;
                this.selectedCategoryId = cat.getId();
                this.enteredLimit = val;
                this.confirmed = true;
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric limit.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        getContentPane().add(mainPanel);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isConfirmed() { return confirmed; }
    public int getSelectedCategoryId() { return selectedCategoryId; }
    public double getEnteredLimit() { return enteredLimit; }
}
