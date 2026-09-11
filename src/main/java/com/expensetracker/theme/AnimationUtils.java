package com.expensetracker.theme;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Consumer;
import javax.swing.Timer;

/**
 * Utility class providing mathematical easing functions and animation drivers
 * powered by javax.swing.Timer.
 *
 * Easing Formulas:
 * 1. Linear: f(t) = t
 * 2. Ease-Out Cubic: f(t) = 1 - (1 - t)^3
 *    Decelerates to zero velocity as it reaches completion, creating a natural,
 *    friction-damped mechanical feel.
 * 3. Ease-In-Out Cubic:
 *    f(t) = 4 * t^3 for t < 0.5
 *    f(t) = 1 - (-2 * t + 2)^3 / 2 for t >= 0.5
 */
public final class AnimationUtils {

    private AnimationUtils() {}

    /**
     * Standard ease-out cubic curve.
     * Starts briskly and gently glides to a stop at t = 1.0.
     *
     * @param t Normalized time progress in [0.0, 1.0]
     * @return Eased factor in [0.0, 1.0]
     */
    public static double easeOutCubic(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        double inv = 1.0 - t;
        return 1.0 - (inv * inv * inv);
    }

    /**
     * Ease-in-out cubic curve for symmetric acceleration and deceleration.
     */
    public static double easeInOutCubic(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t < 0.5 
            ? 4.0 * t * t * t 
            : 1.0 - Math.pow(-2.0 * t + 2.0, 3.0) / 2.0;
    }

    /**
     * Linear interpolation between start and end.
     */
    public static double lerp(double start, double end, double t) {
        return start + (end - start) * t;
    }

    /**
     * Linear interpolation between two RGB/RGBA colors.
     */
    public static Color lerpColor(Color c1, Color c2, double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        int r = (int) Math.round(c1.getRed() + (c2.getRed() - c1.getRed()) * t);
        int g = (int) Math.round(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t);
        int b = (int) Math.round(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * t);
        int a = (int) Math.round(c1.getAlpha() + (c2.getAlpha() - c1.getAlpha()) * t);
        return new Color(r, g, b, a);
    }

    /**
     * Convenience method to start an eased animation using javax.swing.Timer.
     * Runs smoothly on the Swing Event Dispatch Thread (EDT) at ~60 FPS (16ms frame interval).
     *
     * @param durationMs Total animation duration in milliseconds
     * @param onFrame Callback receiving the eased progress factor [0.0 -> 1.0]
     * @param onComplete Optional completion callback (can be null)
     * @return The running Timer, allowing caller to cancel if needed
     */
    public static Timer animate(int durationMs, Consumer<Double> onFrame, Runnable onComplete) {
        final int intervalMs = 16; // ~60 FPS
        final long startTime = System.currentTimeMillis();

        Timer timer = new Timer(intervalMs, null);
        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long elapsed = System.currentTimeMillis() - startTime;
                double linearProgress = (double) elapsed / (double) durationMs;

                if (linearProgress >= 1.0) {
                    timer.stop();
                    onFrame.accept(1.0);
                    if (onComplete != null) {
                        onComplete.run();
                    }
                } else {
                    double eased = easeOutCubic(linearProgress);
                    onFrame.accept(eased);
                }
            }
        });
        timer.start();
        return timer;
    }
}
