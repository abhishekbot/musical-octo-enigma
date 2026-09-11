package com.expensetracker.view.components;

import com.expensetracker.theme.AnimationUtils;
import com.expensetracker.theme.ThemeColors;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Custom-painted rounded card panel with multi-layered soft drop shadows,
 * subtle border glow, and smooth hover elevation lerp.
 */
public class CardPanel extends JPanel {
    private static final int CORNER_RADIUS = 18;
    private static final int SHADOW_SIZE = 8;
    private static final int SHADOW_Y_OFFSET = 3;

    private boolean hoverable = true;
    private double hoverProgress = 0.0; // [0.0 = resting, 1.0 = fully hovered]
    private Timer hoverTimer;
    private Color customBgTop = ThemeColors.CARD_BG_TOP;
    private Color customBgBottom = ThemeColors.CARD_BG_BOTTOM;

    public CardPanel() {
        this(new BorderLayout());
    }

    public CardPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        // Default inner padding so children don't touch the edges or shadows
        setBorder(new EmptyBorder(14 + SHADOW_SIZE, 16 + SHADOW_SIZE, 14 + SHADOW_SIZE, 16 + SHADOW_SIZE));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (hoverable) animateHover(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoverable) animateHover(false);
            }
        });
    }

    public void setHoverable(boolean hoverable) {
        this.hoverable = hoverable;
    }

    public void setCustomCardBackground(Color top, Color bottom) {
        this.customBgTop = top;
        this.customBgBottom = bottom;
        repaint();
    }

    private void animateHover(boolean entering) {
        if (hoverTimer != null && hoverTimer.isRunning()) {
            hoverTimer.stop();
        }

        final double startVal = hoverProgress;
        final double endVal = entering ? 1.0 : 0.0;
        final int durationMs = 180;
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
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int width = getWidth();
        int height = getHeight();

        int cardX = SHADOW_SIZE;
        int cardY = SHADOW_SIZE;
        int cardW = width - (SHADOW_SIZE * 2);
        int cardH = height - (SHADOW_SIZE * 2) - SHADOW_Y_OFFSET;

        // 1. Multi-layered soft drop shadow
        // Simulates realistic ambient occlusion and directional light
        for (int i = SHADOW_SIZE; i >= 1; i--) {
            float alpha = (float) (0.035 * (1.0 - (float) i / SHADOW_SIZE));
            // Slight purple tint in shadow when hovered
            int r = (int) AnimationUtils.lerp(0, 124, hoverProgress * 0.15);
            int gr = (int) AnimationUtils.lerp(0, 77, hoverProgress * 0.15);
            int b = (int) AnimationUtils.lerp(0, 255, hoverProgress * 0.15);
            g2d.setColor(new Color(r, gr, b, Math.min(255, (int) (alpha * 255))));

            int shadowOffset = (int) AnimationUtils.lerp(SHADOW_Y_OFFSET, SHADOW_Y_OFFSET + 2, hoverProgress);
            RoundRectangle2D shadowRect = new RoundRectangle2D.Float(
                cardX - i,
                cardY - i + shadowOffset,
                cardW + (i * 2),
                cardH + (i * 2),
                CORNER_RADIUS + (i * 2),
                CORNER_RADIUS + (i * 2)
            );
            g2d.fill(shadowRect);
        }

        // 2. Card Background Surface with subtle vertical gradient
        Color bgTop = AnimationUtils.lerpColor(customBgTop, ThemeColors.CARD_HOVER_BG, hoverProgress * 0.5);
        Color bgBottom = AnimationUtils.lerpColor(customBgBottom, ThemeColors.CARD_BG_TOP, hoverProgress * 0.3);
        RoundRectangle2D cardShape = new RoundRectangle2D.Float(cardX, cardY, cardW, cardH, CORNER_RADIUS, CORNER_RADIUS);

        java.awt.Paint gradient = new java.awt.GradientPaint(0, cardY, bgTop, 0, cardY + cardH, bgBottom);
        g2d.setPaint(gradient);
        g2d.fill(cardShape);

        // 3. Subtle Border with soft glow lerp
        Color borderColor = AnimationUtils.lerpColor(ThemeColors.CARD_BORDER, ThemeColors.CARD_BORDER_GLOW, hoverProgress);
        g2d.setColor(borderColor);
        g2d.draw(cardShape);

        g2d.dispose();
        super.paintComponent(g);
    }
}
