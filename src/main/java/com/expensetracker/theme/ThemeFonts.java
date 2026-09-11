package com.expensetracker.theme;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Provides clean sans-serif typography hierarchy for the application.
 * Prefers "Segoe UI" (native Windows standard) or "Inter", falling back to "SansSerif".
 */
public final class ThemeFonts {

    private ThemeFonts() {}

    private static final String FONT_FAMILY;

    static {
        Set<String> available = new HashSet<>(
            Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
        );

        if (available.contains("Segoe UI")) {
            FONT_FAMILY = "Segoe UI";
        } else if (available.contains("Inter")) {
            FONT_FAMILY = "Inter";
        } else if (available.contains("Helvetica Neue")) {
            FONT_FAMILY = "Helvetica Neue";
        } else {
            FONT_FAMILY = Font.SANS_SERIF;
        }
    }

    // Typography hierarchy
    public static final Font DISPLAY = new Font(FONT_FAMILY, Font.BOLD, 26);
    public static final Font TITLE = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font CAPTION = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font CAPTION_BOLD = new Font(FONT_FAMILY, Font.BOLD, 11);

    public static Font getFont(int style, float size) {
        return new Font(FONT_FAMILY, style, (int) size);
    }
}
