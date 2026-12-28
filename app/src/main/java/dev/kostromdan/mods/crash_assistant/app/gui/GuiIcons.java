package dev.kostromdan.mods.crash_assistant.app.gui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/** Small, crisp, theme-aware icons drawn with Java2D. */
final class GuiIcons {
    private GuiIcons() {
    }

    static Icon document() {
        return new DocumentIcon();
    }

    static Icon clipboard() {
        return new ClipboardIcon();
    }

    static Icon triangle(boolean expanded) {
        return new TriangleIcon(expanded);
    }

    private static Color iconColor(Component component) {
        if (component != null && component.isEnabled()) {
            return component.getForeground();
        }
        if (component != null) {
            return component.getForeground();
        }
        return GuiThemeColors.foreground();
    }

    private static final class DocumentIcon implements Icon {
        private static final int SIZE = 16;

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setColor(iconColor(component));
                g2.setStroke(new BasicStroke(1.2f));
                // Page body with a folded top-right corner.
                Path2D.Float page = new Path2D.Float();
                page.moveTo(x + 3.0, y + 1.5);
                page.lineTo(x + 9.5, y + 1.5);
                page.lineTo(x + 13.0, y + 5.0);
                page.lineTo(x + 13.0, y + 14.5);
                page.lineTo(x + 3.0, y + 14.5);
                page.closePath();
                g2.draw(page);
                g2.draw(new java.awt.geom.Line2D.Float(x + 9.5f, y + 1.5f, x + 9.5f, y + 5.0f));
                g2.draw(new java.awt.geom.Line2D.Float(x + 9.5f, y + 5.0f, x + 13.0f, y + 5.0f));
            } finally {
                g2.dispose();
            }
        }
    }

    private static final class ClipboardIcon implements Icon {
        private static final int SIZE = 18;

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setColor(iconColor(component));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(x + 3, y + 4, 12, 12, 3, 3);
                g2.fillRoundRect(x + 5, y + 2, 8, 5, 2, 2);
                g2.drawLine(x + 6, y + 9, x + 12, y + 9);
                g2.drawLine(x + 6, y + 12, x + 12, y + 12);
            } finally {
                g2.dispose();
            }
        }
    }

    private static final class TriangleIcon implements Icon {
        private static final int SIZE = 10;
        private final boolean expanded;

        private TriangleIcon(boolean expanded) {
            this.expanded = expanded;
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(iconColor(component));
                Path2D.Float triangle = new Path2D.Float();
                if (expanded) {
                    triangle.moveTo(x + 1.5, y + 2.5);
                    triangle.lineTo(x + 8.5, y + 2.5);
                    triangle.lineTo(x + 5.0, y + 7.5);
                } else {
                    triangle.moveTo(x + 2.5, y + 1.5);
                    triangle.lineTo(x + 2.5, y + 8.5);
                    triangle.lineTo(x + 7.5, y + 5.0);
                }
                triangle.closePath();
                g2.fill(triangle);
            } finally {
                g2.dispose();
            }
        }
    }
}
