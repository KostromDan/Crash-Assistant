package dev.kostromdan.mods.crash_assistant.app.gui;

import javax.swing.UIManager;
import java.awt.Color;

/** Theme-aware colour helpers derived from the active Swing look and feel. */
public final class GuiThemeColors {
    private GuiThemeColors() {
    }

    public static Color panelBackground() {
        Color base = UIManager.getColor("Panel.background");
        if (base == null) {
            base = UIManager.getColor("control");
        }
        if (base == null) {
            base = new Color(238, 238, 238);
        }
        return base;
    }

    public static Color foreground() {
        Color foreground = UIManager.getColor("Label.foreground");
        if (foreground == null) {
            foreground = UIManager.getColor("textText");
        }
        if (foreground == null) {
            foreground = isDark() ? Color.WHITE : Color.BLACK;
        }
        return foreground;
    }

    public static boolean isDark() {
        return luminance(panelBackground()) < 128.0;
    }

    /** Accessible accent for titles, step numbers and links. */
    public static Color accentText() {
        Color accent = UIManager.getColor("Component.accentColor");
        if (isDark()) {
            Color token = new Color(0x9C, 0xC2, 0xF0);
            accent = accent == null ? token : blend(accent, token, 0.55);
        } else {
            Color token = new Color(0x1F, 0x66, 0xAD);
            accent = accent == null ? token : blend(accent, token, 0.35);
        }
        Color adjusted = ensureContrast(accent, panelBackground(), 4.5);
        Color support = supportBackground();
        if (contrastRatio(adjusted, support) < 4.5) {
            adjusted = ensureContrast(adjusted, support, 4.5);
        }
        return adjusted;
    }

    public static Color accent() {
        return accentText();
    }

    public static Color supportBackground() {
        Color base = panelBackground();
        if (isDark()) {
            return blend(base, new Color(108, 154, 209), 0.12);
        }
        return blend(base, new Color(120, 170, 235), 0.10);
    }

    public static Color supportBorder() {
        return neutralBorder();
    }

    public static Color neutralBorder() {
        return blend(panelBackground(), foreground(), isDark() ? 0.20 : 0.34);
    }

    public static Color surfaceBackground() {
        if (isDark()) {
            return blend(panelBackground(), Color.WHITE, 0.09);
        }
        Color surface = UIManager.getColor("List.background");
        if (surface == null) {
            surface = UIManager.getColor("TextField.background");
        }
        if (surface == null) {
            surface = blend(panelBackground(), Color.WHITE, 0.70);
        }
        return surface;
    }

    public static Color rowSeparator() {
        if (isDark()) {
            return blend(panelBackground(), Color.WHITE, 0.16);
        }
        return blend(surfaceBackground(), neutralBorder(), 0.30);
    }

    public static Color buttonBackground() {
        Color color = UIManager.getColor("Button.background");
        if (color == null) {
            color = panelBackground();
        }
        return color;
    }

    public static Color buttonForeground() {
        Color color = UIManager.getColor("Button.foreground");
        if (color == null) {
            color = foreground();
        }
        return color;
    }

    /** Solid primary action fill: accessible blue with white text (light) or light blue with dark text (dark). */
    public static Color primaryButtonBackground() {
        Color accent = UIManager.getColor("Component.accentColor");
        if (isDark()) {
            Color token = new Color(0x9C, 0xC2, 0xF0);
            Color base = accent == null ? token : blend(accent, token, 0.55);
            return ensureContrast(base, primaryButtonForeground(), 4.5);
        }
        Color token = new Color(0x1F, 0x66, 0xAD);
        Color base = accent == null ? token : blend(accent, token, 0.35);
        return ensureContrast(base, Color.WHITE, 4.5);
    }

    public static Color primaryButtonForeground() {
        return isDark() ? new Color(0x10, 0x1C, 0x2B) : Color.WHITE;
    }

    public static Color primaryButtonHoverBackground() {
        Color background = primaryButtonBackground();
        return isDark() ? blend(background, Color.WHITE, 0.14) : blend(background, Color.BLACK, 0.10);
    }

    public static Color primaryButtonPressedBackground() {
        Color background = primaryButtonBackground();
        return isDark() ? blend(background, Color.BLACK, 0.10) : blend(background, Color.BLACK, 0.22);
    }

    public static Color primaryButtonDisabledBackground() {
        return blend(primaryButtonBackground(), panelBackground(), 0.62);
    }

    public static Color primaryButtonDisabledForeground() {
        return ensureContrast(primaryButtonForeground(), primaryButtonDisabledBackground(), 4.5);
    }

    public static Color ensureContrast(Color fg, Color bg, double minRatio) {
        if (fg == null) {
            fg = foreground();
        }
        if (bg == null) {
            bg = panelBackground();
        }
        if (contrastRatio(fg, bg) >= minRatio) {
            return fg;
        }
        Color towardWhite = blend(fg, Color.WHITE, 1.0);
        Color towardBlack = blend(fg, Color.BLACK, 1.0);
        Color target;
        Color oppositeTarget;
        if (relativeLuminance(bg) < 0.5) {
            target = Color.WHITE;
            oppositeTarget = Color.BLACK;
        } else {
            target = Color.BLACK;
            oppositeTarget = Color.WHITE;
        }
        if (contrastRatio(blend(fg, target, 1.0), bg) < minRatio
                && contrastRatio(blend(fg, oppositeTarget, 1.0), bg) > contrastRatio(blend(fg, target, 1.0), bg)) {
            target = oppositeTarget;
        }
        Color extreme = blend(fg, target, 1.0);
        if (contrastRatio(extreme, bg) < minRatio) {
            return contrastRatio(towardWhite, bg) >= contrastRatio(towardBlack, bg) ? towardWhite : towardBlack;
        }
        double low = 0.0;
        double high = 1.0;
        for (int i = 0; i < 20; i++) {
            double mid = (low + high) / 2.0;
            if (contrastRatio(blend(fg, target, mid), bg) >= minRatio) {
                high = mid;
            } else {
                low = mid;
            }
        }
        return blend(fg, target, high);
    }

    public static double contrastRatio(Color first, Color second) {
        double l1 = relativeLuminance(first);
        double l2 = relativeLuminance(second);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    public static double relativeLuminance(Color color) {
        double r = linearize(color.getRed() / 255.0);
        double g = linearize(color.getGreen() / 255.0);
        double b = linearize(color.getBlue() / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double channel) {
        if (channel <= 0.03928) {
            return channel / 12.92;
        }
        return Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    public static Color blend(Color base, Color overlay, double overlayWeight) {
        double baseWeight = 1.0 - overlayWeight;
        return new Color(
                clamp((int) Math.round(base.getRed() * baseWeight + overlay.getRed() * overlayWeight)),
                clamp((int) Math.round(base.getGreen() * baseWeight + overlay.getGreen() * overlayWeight)),
                clamp((int) Math.round(base.getBlue() * baseWeight + overlay.getBlue() * overlayWeight)));
    }

    public static double luminance(Color color) {
        return 0.2126 * color.getRed() + 0.7152 * color.getGreen() + 0.0722 * color.getBlue();
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
