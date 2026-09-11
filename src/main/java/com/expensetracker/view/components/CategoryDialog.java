package com.expensetracker.view.components;

import com.expensetracker.model.Category;
import com.expensetracker.theme.ThemeColors;
import com.expensetracker.theme.ThemeFonts;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Modal dialog for creating a custom category with color tag and icon.
 */
public class CategoryDialog extends JDialog {

    private final ModernTextField nameField;
    private final JComboBox<String> typeCombo;
    private final JComboBox<String> iconCombo;
    private final JComboBox<String> colorCombo;

    private boolean confirmed = false;
    private Category category;

    private static final String[] COLOR_NAMES = {
        "Neon Purple (#7C4DFF)", "Magenta (#B565D8)", "Emerald (#00E676)", 
        "Amber (#FFB74D)", "Coral (#FF5252)", "Cyan (#40C4FF)", "Orange (#FF7043)"
    };
    private static final String[] COLOR_HEXES = {
        "#7C4DFF", "#B565D8", "#00E676", 
        "#FFB74D", "#FF5252", "#40C4FF", "#FF7043"
    };

    public CategoryDialog(Frame owner) {
        super(owner, "Create Custom Category", true);
        setResizable(false);
        getContentPane().setBackground(ThemeColors.CARD_BG_TOP);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(ThemeColors.CARD_BG_TOP);
        mainPanel.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel titleLabel = new JLabel("New Category");
        titleLabel.setFont(ThemeFonts.TITLE);
        titleLabel.setForeground(ThemeColors.TEXT_PRIMARY);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(ThemeColors.CARD_BG_TOP);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("Category Name"), gbc);
        gbc.gridx = 1;
        nameField = new ModernTextField("e.g. Subscriptions, Gaming...", 15);
        formPanel.add(nameField, gbc);

        // Type
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Type"), gbc);
        gbc.gridx = 1;
        typeCombo = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
        styleBox(typeCombo);
        formPanel.add(typeCombo, gbc);

        // Icon
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Icon Shape"), gbc);
        gbc.gridx = 1;
        iconCombo = new JComboBox<>(new String[]{"tag", "star", "coffee", "gift", "book", "gamepad", "plane", "music"});
        styleBox(iconCombo);
        formPanel.add(iconCombo, gbc);

        // Color
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Color Tag"), gbc);
        gbc.gridx = 1;
        colorCombo = new JComboBox<>(COLOR_NAMES);
        styleBox(colorCombo);
        formPanel.add(colorCombo, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setBackground(ThemeColors.CARD_BG_TOP);

        GradientButton cancelBtn = new GradientButton("Cancel", GradientButton.ButtonStyle.SECONDARY_OUTLINE);
        cancelBtn.addActionListener(e -> dispose());

        GradientButton saveBtn = new GradientButton("Create Category", GradientButton.ButtonStyle.PRIMARY_GRADIENT);
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a category name.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int colorIdx = colorCombo.getSelectedIndex();
            String colorHex = COLOR_HEXES[colorIdx >= 0 ? colorIdx : 0];
            String icon = (String) iconCombo.getSelectedItem();
            String type = (String) typeCombo.getSelectedItem();

            category = new Category(0, name, icon != null ? icon : "tag", colorHex, false, type);
            confirmed = true;
            dispose();
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        getContentPane().add(mainPanel);
        pack();
        setLocationRelativeTo(owner);
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(ThemeFonts.BODY_BOLD);
        l.setForeground(ThemeColors.TEXT_MUTED);
        return l;
    }

    private void styleBox(JComboBox<?> box) {
        box.setBackground(ThemeColors.INPUT_BG);
        box.setForeground(ThemeColors.TEXT_PRIMARY);
        box.setFont(ThemeFonts.BODY);
        box.setPreferredSize(new Dimension(240, 38));
        box.setBorder(BorderFactory.createLineBorder(ThemeColors.INPUT_BORDER, 1));
    }

    public boolean isConfirmed() { return confirmed; }
    public Category getCategory() { return category; }
}
