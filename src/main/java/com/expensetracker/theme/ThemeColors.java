package com.expensetracker.theme;

import java.awt.Color;
import java.awt.LinearGradientPaint;
import java.awt.MultipleGradientPaint.CycleMethod;
import java.awt.geom.Point2D;

/**
 * Defines the premium dark fintech palette for Helios Expense Tracker.
 * Theme characteristics:
 * - Deep charcoal/black gradient background (#0D0B10 to #1A1720)
 * - Soft purple and magenta accent glows (#7C4DFF, #B565D8)
 * - Layered card surfaces with subtle border glows
 * - High-contrast text hierarchy for financial readability
 */
public final class ThemeColors {

    private ThemeColors() {}

    // Main background gradient bounds
    public static final Color BG_DARK = new Color(0x0D, 0x0B, 0x10);          // #0D0B10
    public static final Color BG_LIGHT = new Color(0x1A, 0x17, 0x20);         // #1A1720

    // Accent Purples & Magentas (Glows & Highlights)
    public static final Color ACCENT_PURPLE = new Color(0x7C, 0x4D, 0xFF);    // #7C4DFF
    public static final Color ACCENT_MAGENTA = new Color(0xB5, 0x65, 0xD8);   // #B565D8
    public static final Color ACCENT_VIOLET = new Color(0x9D, 0x4E, 0xDD);    // #9D4EDD
    public static final Color ACCENT_GLOW_LIGHT = new Color(0xCE, 0x93, 0xD8); // #CE93D8

    // Surface / Card Colors
    public static final Color CARD_BG_TOP = new Color(0x18, 0x14, 0x24);      // Top card surface
    public static final Color CARD_BG_BOTTOM = new Color(0x13, 0x10, 0x1C);   // Bottom card surface
    public static final Color CARD_HOVER_BG = new Color(0x1F, 0x1A, 0x2D);    // On hover
    public static final Color CARD_BORDER = new Color(0x2E, 0x26, 0x3F);      // Resting border
    public static final Color CARD_BORDER_GLOW = new Color(0x5A, 0x3B, 0x8A); // Hovered glowing border

    // Sidebar & Navigation
    public static final Color SIDEBAR_BG = new Color(0x10, 0x0E, 0x16);
    public static final Color NAV_ACTIVE_BG_START = new Color(0x7C, 0x4D, 0xFF, 180);
    public static final Color NAV_ACTIVE_BG_END = new Color(0xB5, 0x65, 0xD8, 180);
    public static final Color NAV_HOVER_BG = new Color(0x7C, 0x4D, 0xFF, 40);

    // Top Bar
    public static final Color TOPBAR_BG = new Color(0x12, 0x10, 0x19);
    public static final Color TOPBAR_BORDER = new Color(0x23, 0x1D, 0x30);

    // Typography
    public static final Color TEXT_PRIMARY = new Color(0xF8, 0xF7, 0xFA);     // Headers, values
    public static final Color TEXT_SECONDARY = new Color(0xC3, 0xC0, 0xD0);   // Body text
    public static final Color TEXT_MUTED = new Color(0x7E, 0x79, 0x93);       // Labels, subtitles
    public static final Color TEXT_HINT = new Color(0x5A, 0x55, 0x6E);        // Placeholders

    // Financial Status Indicators
    public static final Color SUCCESS_GREEN = new Color(0x00, 0xE6, 0x76);    // Income, Under budget
    public static final Color SUCCESS_GREEN_BG = new Color(0x00, 0xE6, 0x76, 35);
    public static final Color WARNING_AMBER = new Color(0xFF, 0xB7, 0x4D);    // Budget 70-90%
    public static final Color WARNING_AMBER_BG = new Color(0xFF, 0xB7, 0x4D, 35);
    public static final Color DANGER_RED = new Color(0xFF, 0x52, 0x52);       // Expenses, Over budget
    public static final Color DANGER_RED_BG = new Color(0xFF, 0x52, 0x52, 35);
    public static final Color INFO_BLUE = new Color(0x40, 0xC4, 0xFF);
    public static final Color INFO_BLUE_BG = new Color(0x40, 0xC4, 0xFF, 35);

    // Table & Inputs
    public static final Color INPUT_BG = new Color(0x16, 0x13, 0x20);
    public static final Color INPUT_BORDER = new Color(0x2E, 0x27, 0x3E);
    public static final Color INPUT_FOCUS_BORDER = new Color(0x7C, 0x4D, 0xFF);
    public static final Color TABLE_ROW_ALT = new Color(0x14, 0x11, 0x1B);
    public static final Color TABLE_SELECTION = new Color(0x7C, 0x4D, 0xFF, 60);

    // Predefined Category Colors (Vibrant pastel-neon palette)
    public static final Color[] CATEGORY_PALETTE = {
        new Color(0xFF, 0x70, 0x43), // Orange (Food & Dining)
        new Color(0x42, 0xA5, 0xF5), // Blue (Transportation)
        new Color(0xAB, 0x47, 0xBC), // Purple (Housing & Bills)
        new Color(0x26, 0xA6, 0x9A), // Teal (Shopping)
        new Color(0xEC, 0x40, 0x7A), // Pink (Entertainment)
        new Color(0x26, 0xC6, 0xDA), // Cyan (Healthcare)
        new Color(0xFF, 0xCA, 0x28), // Amber (Travel)
        new Color(0x66, 0xBB, 0x6A), // Green (Salary/Income)
        new Color(0x7E, 0x57, 0xC2)  // Deep Purple (Investments)
    };

    /**
     * Creates a vertical LinearGradientPaint for the main application background.
     */
    public static LinearGradientPaint createBackgroundGradient(float width, float height) {
        return new LinearGradientPaint(
            new Point2D.Float(0, 0),
            new Point2D.Float(0, height),
            new float[]{0.0f, 1.0f},
            new Color[]{BG_DARK, BG_LIGHT},
            CycleMethod.NO_CYCLE
        );
    }

    /**
     * Creates a primary purple-magenta accent gradient for buttons and active pills.
     */
    public static LinearGradientPaint createAccentGradient(float x1, float y1, float x2, float y2) {
        return new LinearGradientPaint(
            new Point2D.Float(x1, y1),
            new Point2D.Float(x2, y2),
            new float[]{0.0f, 1.0f},
            new Color[]{ACCENT_PURPLE, ACCENT_MAGENTA},
            CycleMethod.NO_CYCLE
        );
    }

    /**
     * Linearly interpolates between two colors.
     * @param c1 Source color
     * @param c2 Target color
     * @param t Progress factor [0.0, 1.0]
     */
    public static Color lerp(Color c1, Color c2, double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * t);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * t);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * t);
        int a = (int) (c1.getAlpha() + (c2.getAlpha() - c1.getAlpha()) * t);
        return new Color(r, g, b, a);
    }
}
