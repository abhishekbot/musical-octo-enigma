package com.expensetracker.view.components;

import com.expensetracker.theme.AnimationUtils;
import com.expensetracker.theme.ThemeColors;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Modern animated progress bar that smoothly shifts colors:
 * Green (0-70%) -> Amber (70-90%) -> Coral Red (90%+)
 * as spending approaches or exceeds the budget limit.
 */
public class CustomProgressBar extends JComponent {

    private double currentProgress = 0.0; // 0.0 to 1.0 (can exceed 1.0 for overbudget)
    private double targetProgress = 0.0;
    private Timer animTimer;
    private int barHeight = 10;

    public CustomProgressBar() {
        this(0.0);
    }

    public CustomProgressBar(double initialProgress) {
        this.currentProgress = initialProgress;
        this.targetProgress = initialProgress;
        setPreferredSize(new Dimension(100, 14));
        setMinimumSize(new Dimension(60, 14));
        setOpaque(false);
    }

    public void setBarHeight(int barHeight) {
        this.barHeight = barHeight;
        repaint();
    }

    public void setProgress(double newProgress) {
        setProgress(newProgress, true);
    }

    public void setProgress(double newProgress, boolean animate) {
        if (!animate) {
            if (animTimer != null && animTimer.isRunning()) animTimer.stop();
            this.currentProgress = newProgress;
            this.targetProgress = newProgress;
            repaint();
            return;
        }

        if (animTimer != null && animTimer.isRunning()) animTimer.stop();

        final double startVal = this.currentProgress;
        this.targetProgress = newProgress;
        final int durationMs = 650;
        final long startTime = System.currentTimeMillis();

        animTimer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            double t = (double) elapsed / durationMs;
            if (t >= 1.0) {
                currentProgress = targetProgress;
                repaint();
                ((Timer) e.getSource()).stop();
            } else {
                double eased = AnimationUtils.easeOutCubic(t);
                currentProgress = AnimationUtils.lerp(startVal, targetProgress, eased);
                repaint();
            }
        });
        animTimer.start();
    }

    public double getProgress() {
        return currentProgress;
    }

    private Color computeProgressColor(double progress) {
        if (progress < 0.70) {
            return ThemeColors.SUCCESS_GREEN;
        } else if (progress < 0.90) {
            // Lerp Green -> Amber
            double t = (progress - 0.70) / 0.20;
            return AnimationUtils.lerpColor(ThemeColors.SUCCESS_GREEN, ThemeColors.WARNING_AMBER, t);
        } else {
            // Lerp Amber -> Red
            double t = Math.min(1.0, (progress - 0.90) / 0.20);
            return AnimationUtils.lerpColor(ThemeColors.WARNING_AMBER, ThemeColors.DANGER_RED, t);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int y = (h - barHeight) / 2;

        // 1. Background Track
        g2.setColor(new Color(0x23, 0x1E, 0x2E));
        g2.fill(new RoundRectangle2D.Float(0, y, w, barHeight, barHeight, barHeight));

        // 2. Filled Progress with Dynamic Color Shift
        double clampedFillPct = Math.max(0.0, Math.min(1.0, currentProgress));
        int fillWidth = (int) (w * clampedFillPct);

        if (fillWidth > 0) {
            Color barColor = computeProgressColor(currentProgress);
            g2.setColor(barColor);
            g2.fill(new RoundRectangle2D.Float(0, y, Math.max(fillWidth, barHeight), barHeight, barHeight, barHeight));

            // Ambient subtle glow highlight on head of bar
            if (currentProgress > 0.90) {
                g2.setColor(new Color(255, 82, 82, 80));
                g2.fill(new RoundRectangle2D.Float(0, y, Math.max(fillWidth, barHeight), barHeight, barHeight, barHeight));
            }
        }

        g2.dispose();
    }
}
