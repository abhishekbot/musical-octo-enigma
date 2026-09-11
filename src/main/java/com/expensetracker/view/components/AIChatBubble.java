package com.expensetracker.view.components;

import com.expensetracker.ai.AIChatMessage;
import com.expensetracker.theme.ThemeColors;
import com.expensetracker.theme.ThemeFonts;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.border.EmptyBorder;

/**
 * Modern chat bubble with dark fintech aesthetics, customized for User and AI messages.
 */
public class AIChatBubble extends JPanel {

    private final AIChatMessage message;

    public AIChatBubble(AIChatMessage message) {
        this.message = message;
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(8, 12, 8, 12));

        initUI();
    }

    private void initUI() {
        boolean isUser = message.isUser();

        JPanel bubbleWrapper = new JPanel(new FlowLayout(isUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        bubbleWrapper.setOpaque(false);

        BubbleCard card = new BubbleCard(isUser);
        card.setLayout(new BorderLayout(0, 6));

        // Header: Sender + Time
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);

        JLabel senderLabel = new JLabel(isUser ? "You" : "Helios AI");
        senderLabel.setFont(ThemeFonts.CAPTION_BOLD);
        senderLabel.setForeground(isUser ? Color.WHITE : ThemeColors.ACCENT_PURPLE);

        JLabel timeLabel = new JLabel(message.getTimestamp().format(DateTimeFormatter.ofPattern("hh:mm a")));
        timeLabel.setFont(ThemeFonts.CAPTION);
        timeLabel.setForeground(isUser ? new Color(255, 255, 255, 160) : ThemeColors.TEXT_MUTED);

        top.add(senderLabel, BorderLayout.WEST);
        top.add(timeLabel, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        // Content
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setEditable(false);
        textPane.setOpaque(false);
        textPane.setBorder(null);

        String html = formatMarkdownToHtml(message.getContent(), isUser);
        textPane.setText(html);

        card.add(textPane, BorderLayout.CENTER);
        bubbleWrapper.add(card);
        add(bubbleWrapper, BorderLayout.CENTER);
    }

    private String formatMarkdownToHtml(String text, boolean isUser) {
        String color = isUser ? "#FFFFFF" : "#E2DFEC";
        String accent = "#B565D8";

        String formatted = text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replaceAll("### (.*?)\n", "<h3 style='margin:4px 0; color:" + accent + "; font-size:14px;'>$1</h3>")
            .replaceAll("\\*\\*(.*?)\\*\\*", "<b>$1</b>")
            .replaceAll("\\*(.*?)\\*", "<i>$1</i>")
            .replaceAll("• (.*?)\n", "<div style='margin-left:8px;'>• $1</div>")
            .replaceAll("- (.*?)\n", "<div style='margin-left:8px;'>• $1</div>")
            .replace("\n", "<br>");

        return "<html><body style='font-family:Segoe UI, sans-serif; font-size:12px; color:" + color + "; margin:0; padding:0;'>" + formatted + "</body></html>";
    }

    private static class BubbleCard extends JPanel {
        private final boolean isUser;

        public BubbleCard(boolean isUser) {
            this.isUser = isUser;
            setOpaque(false);
            setBorder(new EmptyBorder(12, 16, 12, 16));
            setMaximumSize(new Dimension(650, Integer.MAX_VALUE));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (isUser) {
                // Purple-to-Magenta gradient for User
                g2.setPaint(new java.awt.GradientPaint(0, 0, ThemeColors.ACCENT_PURPLE, w, 0, ThemeColors.ACCENT_MAGENTA));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));
            } else {
                // Dark rounded surface with subtle glowing border for AI
                g2.setColor(new Color(0x18, 0x14, 0x24));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));

                g2.setColor(ThemeColors.CARD_BORDER_GLOW);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, 16, 16));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
