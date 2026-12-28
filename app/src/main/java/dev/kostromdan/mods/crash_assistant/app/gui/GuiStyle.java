package dev.kostromdan.mods.crash_assistant.app.gui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;

/** Shared lightweight Swing styling helpers. */
final class GuiStyle {
    private GuiStyle() {
    }

    /**
     * Styles a JButton as an accessible link: borderless/fill-less, hand cursor,
     * and a focus ring that keeps the same border insets so the layout never jumps.
     */
    static void styleLinkButton(JButton button, Color foreground, boolean bold) {
        button.setContentAreaFilled(false);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setForeground(foreground);
        if (bold) {
            button.setFont(button.getFont().deriveFont(Font.BOLD));
        }
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setIconTextGap(6);
        installFocusRing(button, GuiThemeColors.accentText());
    }

    static void installFocusRing(JButton button, Color focusColor) {
        final Insets padding = new Insets(2, 0, 2, 0);
        final Border normal = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 0, 0, 0), 1),
                BorderFactory.createEmptyBorder(padding.top, padding.left, padding.bottom, padding.right));
        final Border focused = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(focusColor, 1),
                BorderFactory.createEmptyBorder(padding.top, padding.left, padding.bottom, padding.right));
        button.setBorder(normal);
        button.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                button.setBorder(focused);
            }

            @Override
            public void focusLost(FocusEvent e) {
                button.setBorder(normal);
            }
        });
    }

    /**
     * Filled primary CTA styling shared by the main GUI and warning dialogs.
     * customForeground may be null to inherit the accessible primary foreground.
     */
    static void stylePrimaryButton(JButton button, int fontSize, Color customForeground) {
        button.setFont(button.getFont().deriveFont(Font.BOLD, (float) fontSize));
        Color background = GuiThemeColors.primaryButtonBackground();
        Color foreground = customForeground == null
                ? GuiThemeColors.primaryButtonForeground()
                : GuiThemeColors.ensureContrast(customForeground, background, 4.5);
        Color hover = GuiThemeColors.primaryButtonHoverBackground();
        Color pressed = GuiThemeColors.primaryButtonPressedBackground();
        Color disabledBackground = GuiThemeColors.primaryButtonDisabledBackground();
        Color hoverForeground = GuiThemeColors.ensureContrast(foreground, hover, 4.5);
        Color pressedForeground = GuiThemeColors.ensureContrast(foreground, pressed, 4.5);
        Color disabledForeground = GuiThemeColors.ensureContrast(foreground, disabledBackground, 4.5);

        String style = "arc: 5; margin: 4,12,4,12;"
                + "background: " + toHex(background) + ";"
                + "foreground: " + toHex(foreground) + ";"
                + "focusedBackground: " + toHex(background) + ";"
                + "focusedForeground: " + toHex(foreground) + ";"
                + "hoverBackground: " + toHex(hover) + ";"
                + "hoverForeground: " + toHex(hoverForeground) + ";"
                + "pressedBackground: " + toHex(pressed) + ";"
                + "pressedForeground: " + toHex(pressedForeground) + ";"
                + "disabledBackground: " + toHex(disabledBackground) + ";"
                + "disabledText: " + toHex(disabledForeground) + ";";
        button.putClientProperty("FlatLaf.style", style);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setMargin(new Insets(4, 12, 4, 12));
    }

    /**
     * Neutral secondary button styling. customForeground may be null to inherit the
     * theme Button.foreground; explicit colors are contrast-protected.
     */
    static void styleNeutralButton(JButton button, int fontSize, Color customForeground) {
        button.setFont(button.getFont().deriveFont(Font.PLAIN, (float) fontSize));
        StringBuilder style = new StringBuilder("arc: 5; margin: 4,12,4,12;");
        if (customForeground != null) {
            Color background = GuiThemeColors.buttonBackground();
            Color foreground = GuiThemeColors.ensureContrast(customForeground, background, 4.5);
            button.setForeground(foreground);
            style.append(" foreground: ").append(toHex(foreground)).append(';')
                    .append(" focusedForeground: ").append(toHex(foreground)).append(';')
                    .append(" hoverForeground: ").append(toHex(foreground)).append(';')
                    .append(" pressedForeground: ").append(toHex(foreground)).append(';')
                    .append(" disabledText: ").append(toHex(foreground)).append(';');
        }
        button.putClientProperty("FlatLaf.style", style.toString());
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setMargin(new Insets(4, 12, 4, 12));
    }

    /**
     * Keeps dialog actions compact: caps width, wraps overly long labels to two lines,
     * and gives single-line buttons a 28px preferred height.
     */
    static void configureCompactActionButton(JButton button, int maxWidth) {
        String original = button.getText();
        if (original != null && !original.startsWith("<html>")) {
            FontMetrics metrics = button.getFontMetrics(button.getFont());
            int textWidth = Math.max(80, maxWidth - 28);
            if (metrics.stringWidth(original) > textWidth) {
                button.setText(wrapTextToTwoLines(original, metrics, textWidth));
                button.setToolTipText(original);
            }
        }
        button.setPreferredSize(null);
        Dimension preferred = button.getPreferredSize();
        int width = Math.min(Math.max(preferred.width, 56), maxWidth);
        int height = Math.max(28, preferred.height);
        Dimension size = new Dimension(width, height);
        button.setPreferredSize(size);
        button.setMinimumSize(new Dimension(Math.min(width, 56), height));
        button.setMaximumSize(size);
    }

    /** Sets a compact preferred size while ensuring a minimum width/height. */
    static void setCompactButtonSize(JButton button, int minWidth, int minHeight) {
        button.setPreferredSize(null);
        Dimension preferred = button.getPreferredSize();
        Dimension size = new Dimension(Math.max(preferred.width, minWidth),
                Math.max(preferred.height, minHeight));
        button.setPreferredSize(size);
        button.setMinimumSize(new Dimension(minWidth, minHeight));
        button.revalidate();
    }

    /**
     * Lays out action buttons in a left-aligned vertical stack. All buttons share
     * the same width: the widest preferred width after wrapping, clamped to [minWidth, maxWidth].
     */
    static void layoutLeftAlignedUniformStack(JPanel container, List<JButton> buttons,
                                              int minWidth, int maxWidth, int gap) {
        container.removeAll();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);
        container.setAlignmentX(Component.LEFT_ALIGNMENT);

        int uniformWidth = minWidth;
        for (JButton button : buttons) {
            uniformWidth = Math.max(uniformWidth, button.getPreferredSize().width);
        }
        uniformWidth = Math.min(maxWidth, Math.max(minWidth, uniformWidth));

        boolean first = true;
        for (JButton button : buttons) {
            if (!first) {
                container.add(Box.createVerticalStrut(gap));
            }
            first = false;
            Dimension preferred = button.getPreferredSize();
            Dimension size = new Dimension(uniformWidth, Math.max(28, preferred.height));
            button.setPreferredSize(size);
            button.setMinimumSize(size);
            button.setMaximumSize(size);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            container.add(button);
        }
        container.invalidate();
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, container.getPreferredSize().height));
        container.revalidate();
        container.repaint();
    }

    /**
     * Standard dialog footer: optional checkbox at the left edge and OK/Close at the
     * right edge. If the checkbox does not fit in the available width, it is stacked
     * above the right-aligned button with an 8px gap.
     */
    static JPanel createDialogBottomRow(JCheckBox checkbox, JButton actionButton, int availableWidth) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        boolean stack = false;
        if (checkbox != null) {
            int checkboxWidth = checkbox.getPreferredSize().width;
            int buttonWidth = actionButton.getPreferredSize().width;
            int neededWidth = checkboxWidth + 16 + buttonWidth;
            stack = availableWidth > 0 && neededWidth > availableWidth;
        }

        if (checkbox != null) {
            GridBagConstraints checkboxConstraints = new GridBagConstraints();
            checkboxConstraints.gridx = 0;
            checkboxConstraints.gridy = 0;
            checkboxConstraints.weightx = 1.0;
            checkboxConstraints.anchor = GridBagConstraints.WEST;
            if (stack) {
                checkboxConstraints.gridwidth = 2;
            }
            panel.add(checkbox, checkboxConstraints);
        }

        GridBagConstraints buttonConstraints = new GridBagConstraints();
        buttonConstraints.anchor = GridBagConstraints.EAST;
        if (checkbox == null) {
            buttonConstraints.gridx = 0;
            buttonConstraints.gridy = 0;
            buttonConstraints.weightx = 1.0;
        } else if (!stack) {
            buttonConstraints.gridx = 1;
            buttonConstraints.gridy = 0;
        } else {
            buttonConstraints.gridx = 0;
            buttonConstraints.gridy = 1;
            buttonConstraints.gridwidth = 2;
            buttonConstraints.weightx = 1.0;
            buttonConstraints.insets = new Insets(8, 0, 0, 0);
        }
        panel.add(actionButton, buttonConstraints);
        return panel;
    }

    private static String wrapTextToTwoLines(String text, FontMetrics metrics, int maxWidth) {
        int bestSplit = -1;
        int bestMaxWidth = Integer.MAX_VALUE;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) != ' ') {
                continue;
            }
            String first = text.substring(0, i).trim();
            String second = text.substring(i + 1).trim();
            if (first.isEmpty() || second.isEmpty()) {
                continue;
            }
            int firstWidth = metrics.stringWidth(first);
            int secondWidth = metrics.stringWidth(second);
            if (firstWidth <= maxWidth && secondWidth <= maxWidth) {
                int candidateMax = Math.max(firstWidth, secondWidth);
                if (candidateMax < bestMaxWidth) {
                    bestMaxWidth = candidateMax;
                    bestSplit = i;
                }
            }
        }
        if (bestSplit >= 0) {
            return "<html><center>" + escapeHtml(text.substring(0, bestSplit).trim())
                    + "<br>" + escapeHtml(text.substring(bestSplit + 1).trim()) + "</center></html>";
        }
        return "<html><div style='width:" + maxWidth + "px; text-align:center;'>"
                + escapeHtml(text) + "</div></html>";
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static String toHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }
}
