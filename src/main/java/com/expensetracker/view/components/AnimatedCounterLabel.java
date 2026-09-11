package com.expensetracker.view.components;

import com.expensetracker.theme.AnimationUtils;
import com.expensetracker.theme.FormatUtils;
import com.expensetracker.theme.ThemeColors;
import com.expensetracker.theme.ThemeFonts;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Function;
import javax.swing.JLabel;
import javax.swing.Timer;

/**
 * Animated JLabel that smoothly counts up or down to target values using
 * an ease-out cubic interpolation curve powered by javax.swing.Timer.
 */
public class AnimatedCounterLabel extends JLabel {

    public enum DisplayType {
        CURRENCY,
        PERCENTAGE,
        CUSTOM
    }

    private double currentValue = 0.0;
    private double targetValue = 0.0;
    private DisplayType displayType = DisplayType.CURRENCY;
    private Function<Double, String> customFormatter;
    private Timer countTimer;
    private int durationMs = 750;

    public AnimatedCounterLabel() {
        this(0.0, DisplayType.CURRENCY);
    }

    public AnimatedCounterLabel(double initialValue, DisplayType displayType) {
        super();
        this.displayType = displayType;
        this.currentValue = initialValue;
        this.targetValue = initialValue;
        setFont(ThemeFonts.DISPLAY);
        setForeground(ThemeColors.TEXT_PRIMARY);
        updateText(initialValue);
    }

    public void setDisplayType(DisplayType displayType) {
        this.displayType = displayType;
        updateText(currentValue);
    }

    public void setCustomFormatter(Function<Double, String> formatter) {
        this.customFormatter = formatter;
        this.displayType = DisplayType.CUSTOM;
        updateText(currentValue);
    }

    public void setDurationMs(int durationMs) {
        this.durationMs = durationMs;
    }

    /**
     * Animate to the new target value.
     */
    public void setTargetValue(double newTarget) {
        setTargetValue(newTarget, true);
    }

    public void setTargetValue(double newTarget, boolean animate) {
        if (!animate) {
            if (countTimer != null && countTimer.isRunning()) {
                countTimer.stop();
            }
            this.currentValue = newTarget;
            this.targetValue = newTarget;
            updateText(newTarget);
            return;
        }

        if (countTimer != null && countTimer.isRunning()) {
            countTimer.stop();
        }

        final double startVal = this.currentValue;
        this.targetValue = newTarget;
        final long startTime = System.currentTimeMillis();

        countTimer = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long elapsed = System.currentTimeMillis() - startTime;
                double linearT = (double) elapsed / (double) durationMs;

                if (linearT >= 1.0) {
                    currentValue = targetValue;
                    updateText(targetValue);
                    countTimer.stop();
                } else {
                    // Apply Ease-Out Cubic interpolation
                    double easedT = AnimationUtils.easeOutCubic(linearT);
                    currentValue = AnimationUtils.lerp(startVal, targetValue, easedT);
                    updateText(currentValue);
                }
            }
        });
        countTimer.start();
    }

    private void updateText(double val) {
        switch (displayType) {
            case CURRENCY:
                setText(FormatUtils.formatCurrency(val));
                break;
            case PERCENTAGE:
                setText(FormatUtils.formatPercentage(val));
                break;
            case CUSTOM:
                if (customFormatter != null) {
                    setText(customFormatter.apply(val));
                } else {
                    setText(String.format("%.2f", val));
                }
                break;
        }
    }

    public double getTargetValue() {
        return targetValue;
    }
}
