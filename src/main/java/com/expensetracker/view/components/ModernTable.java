package com.expensetracker.view.components;

import com.expensetracker.theme.FormatUtils;
import com.expensetracker.theme.ThemeColors;
import com.expensetracker.theme.ThemeFonts;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

/**
 * Premium dark-styled JTable with rounded category pills, colored amounts,
 * alternating row backgrounds, and anti-aliased typography.
 */
public class ModernTable extends JTable {

    public ModernTable(TableModel model) {
        super(model);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setRowHeight(44);
        setBackground(ThemeColors.CARD_BG_TOP);
        setForeground(ThemeColors.TEXT_PRIMARY);
        setSelectionBackground(ThemeColors.TABLE_SELECTION);
        setSelectionForeground(ThemeColors.TEXT_PRIMARY);
        setFont(ThemeFonts.BODY);

        // Configure modern header
        JTableHeader header = getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(100, 38));
        header.setBackground(new Color(0x13, 0x10, 0x1C));
        header.setForeground(ThemeColors.TEXT_MUTED);
        header.setFont(ThemeFonts.CAPTION_BOLD);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeColors.CARD_BORDER));

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBackground(new Color(0x13, 0x10, 0x1C));
                label.setForeground(ThemeColors.TEXT_MUTED);
                label.setFont(ThemeFonts.CAPTION_BOLD);
                label.setBorder(new EmptyBorder(0, 16, 0, 16));
                return label;
            }
        });
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);
        if (!isRowSelected(row)) {
            c.setBackground(row % 2 == 0 ? ThemeColors.CARD_BG_TOP : ThemeColors.TABLE_ROW_ALT);
        }
        return c;
    }

    /**
     * Renderer for Category Pill Badges.
     */
    public static class CategoryPillRenderer extends DefaultTableCellRenderer {
        private String categoryText = "";
        private Color categoryColor = ThemeColors.ACCENT_PURPLE;

        public CategoryPillRenderer() {
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setFont(ThemeFonts.CAPTION_BOLD);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            this.categoryText = value != null ? value.toString() : "";
            // Parse category color if available or default
            this.categoryColor = ThemeColors.ACCENT_PURPLE;
            return this;
        }

        public void setPillColor(Color color) {
            this.categoryColor = color;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int pillW = getFontMetrics(getFont()).stringWidth(categoryText) + 20;
            int pillH = 24;
            int pillX = 12;
            int pillY = (getHeight() - pillH) / 2;

            // Translucent pill background
            g2.setColor(new Color(categoryColor.getRed(), categoryColor.getGreen(), categoryColor.getBlue(), 35));
            g2.fill(new RoundRectangle2D.Float(pillX, pillY, pillW, pillH, 12, 12));

            // Dot
            g2.setColor(categoryColor);
            g2.fillOval(pillX + 8, pillY + (pillH - 6) / 2, 6, 6);

            // Text
            g2.setFont(getFont());
            g2.setColor(categoryColor.brighter());
            int textY = pillY + (pillH + getFontMetrics(getFont()).getAscent() - getFontMetrics(getFont()).getDescent()) / 2;
            g2.drawString(categoryText, pillX + 18, textY);

            g2.dispose();
        }
    }

    /**
     * Renderer for colored Currency Amount (+ for income, - for expense).
     */
    public static class AmountRenderer extends DefaultTableCellRenderer {
        public AmountRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
            setBorder(new EmptyBorder(0, 16, 0, 16));
            setFont(ThemeFonts.BODY_BOLD);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (value instanceof Double) {
                double val = (Double) value;
                if (val >= 0) {
                    setText("+" + FormatUtils.formatCurrency(val));
                    setForeground(ThemeColors.SUCCESS_GREEN);
                } else {
                    setText("-" + FormatUtils.formatCurrency(Math.abs(val)));
                    setForeground(ThemeColors.DANGER_RED);
                }
            } else if (value != null) {
                String str = value.toString();
                if (str.startsWith("+")) {
                    setForeground(ThemeColors.SUCCESS_GREEN);
                } else if (str.startsWith("-")) {
                    setForeground(ThemeColors.DANGER_RED);
                } else {
                    setForeground(ThemeColors.TEXT_PRIMARY);
                }
                setText(str);
            }
            return this;
        }
    }
}
