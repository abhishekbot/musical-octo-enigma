package com.expensetracker.view.components;

import com.expensetracker.theme.AnimationUtils;
import com.expensetracker.theme.ThemeColors;
import com.expensetracker.theme.ThemeFonts;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Modern pill-shaped button with purple-magenta gradient, soft ambient glow,
 * and smooth hover transition driven by javax.swing.Timer and cubic easing.
 */
public class GradientButton extends JButton {

    public enum ButtonStyle {
        PRIMARY_GRADIENT,
        SECONDARY_OUTLINE,
        DANGER
    }

    private ButtonStyle style = ButtonStyle.PRIMARY_GRADIENT;
    private double hoverProgress = 0.0;
    private boolean isPressed = false;
    private Timer hoverTimer;
    private int cornerRadius = 14;

    public GradientButton(String text) {
        this(text, ButtonStyle.PRIMARY_GRADIENT);
    }

    public GradientButton(String text, ButtonStyle style) {
        super(text);
        this.style = style;
        setFont(ThemeFonts.BODY_BOLD);
        setForeground(ThemeColors.TEXT_PRIMARY);
        setOpaque(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 20, 10, 20));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateHover(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animateHover(false);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    private void animateHover(boolean entering) {
        if (hoverTimer != null && hoverTimer.isRunning()) {
            hoverTimer.stop();
        }

        final double startVal = hoverProgress;
        final double endVal = entering ? 1.0 : 0.0;
        final int durationMs = 150;
        final long startTime = System.currentTimeMillis();

        hoverTimer = new Timer(15, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            double t = (double) elapsed / durationMs;
            if (t >= 1.0) {
                hoverProgress = endVal;
                ((Timer) e.getSource()).stop();
            } else {
                double eased = AnimationUtils.easeOutCubic(t);
                hoverProgress = AnimationUtils.lerp(startVal, endVal, eased);
            }
            repaint();
        });
        hoverTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Pressed displacement
        int yOffset = isPressed ? 1 : 0;

        if (style == ButtonStyle.PRIMARY_GRADIENT) {
            // Glow shadow when hovered
            if (hoverProgress > 0.05) {
                int glowAlpha = (int) (60 * hoverProgress);
                g2.setColor(new Color(124, 77, 255, glowAlpha));
                g2.fill(new RoundRectangle2D.Float(1, 2 + yOffset, w - 2, h - 2, cornerRadius + 2, cornerRadius + 2));
            }

            // Interpolate colors on hover
            Color c1 = AnimationUtils.lerpColor(ThemeColors.ACCENT_PURPLE, new Color(0x8D, 0x61, 0xFF), hoverProgress);
            Color c2 = AnimationUtils.lerpColor(ThemeColors.ACCENT_MAGENTA, new Color(0xC7, 0x7E, 0xE4), hoverProgress);
            if (isPressed) {
                c1 = c1.darker();
                c2 = c2.darker();
            }

            g2.setPaint(new java.awt.GradientPaint(0, 0, c1, w, 0, c2));
            g2.fill(new RoundRectangle2D.Float(0, yOffset, w, h - yOffset, cornerRadius, cornerRadius));

        } else if (style == ButtonStyle.SECONDARY_OUTLINE) {
            // Dark glass background + purple outline
            Color bg = new Color(30, 25, 42, (int) AnimationUtils.lerp(120, 220, hoverProgress));
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, yOffset, w, h - yOffset, cornerRadius, cornerRadius));

            Color border = AnimationUtils.lerpColor(ThemeColors.CARD_BORDER, ThemeColors.ACCENT_PURPLE, hoverProgress);
            g2.setColor(border);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f + yOffset, w - 1, h - 1 - yOffset, cornerRadius, cornerRadius));

        } else if (style == ButtonStyle.DANGER) {
            Color bg = AnimationUtils.lerpColor(new Color(255, 82, 82, 180), ThemeColors.DANGER_RED, hoverProgress);
            if (isPressed) bg = bg.darker();
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, yOffset, w, h - yOffset, cornerRadius, cornerRadius));
        }

        // Draw centered text
        g2.setFont(getFont());
        g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(getText());
        int textH = fm.getAscent();
        g2.drawString(getText(), (w - textW) / 2, (h + textH) / 2 - 2 + yOffset);

        g2.dispose();
    }
}
