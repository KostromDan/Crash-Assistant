package dev.kostromdan.mods.crash_assistant.app.gui;

import dev.kostromdan.mods.crash_assistant.app.utils.SwingEDT;
import dev.kostromdan.mods.crash_assistant.common_config.config.CrashAssistantConfig;
import dev.kostromdan.mods.crash_assistant.common_config.lang.LanguageProvider;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/** Bottom help card with three compact, numbered support steps in an inset table. */
public final class SupportChecklistPanel extends JPanel {
    static final int DEFAULT_CONTENT_WIDTH = 624;
    static final int CONTROL_MIN_WIDTH = 112;
    static final int CONTROL_DEFAULT_WIDTH = 132;
    static final int CONTROL_MAX_WIDTH = 220;
    private static final int ROW_MIN_HEIGHT = 42;

    private final JComponent requestHelpButton;
    private final JComponent uploadRow;
    private final JButton uploadButton;
    private final JComponent showLogsButton;

    private final JPanel joinStepRow;
    private final JPanel uploadStepRow;
    private final JPanel pasteStepRow;
    private final JLabel joinNumberLabel;
    private final JLabel uploadNumberLabel;
    private final JLabel pasteNumberLabel;
    private final JTextArea joinDescriptionArea;
    private final JTextArea uploadDescriptionArea;
    private final JTextArea pasteInstructionArea;
    private final JPanel showLogsRow;
    private final JPanel tablePanel;
    private final int controlColumnWidth;
    private final String defaultUploadDescription;

    public SupportChecklistPanel(JComponent requestHelpButton,
                                 JComponent uploadRow,
                                 JButton uploadButton,
                                 JComponent showLogsButton) {
        this.requestHelpButton = requestHelpButton;
        this.uploadRow = uploadRow;
        this.uploadButton = uploadButton;
        this.showLogsButton = showLogsButton;

        Color background = GuiThemeColors.supportBackground();
        Color foreground = GuiThemeColors.foreground();
        Color surface = GuiThemeColors.surfaceBackground();
        Color border = GuiThemeColors.neutralBorder();
        Color accent = GuiThemeColors.accentText();

        setOpaque(true);
        setBackground(background);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, border),
                new EmptyBorder(18, 16, 16, 16)));

        styleUploadButton();
        styleShowLogsButton(accent);

        controlColumnWidth = computeControlColumnWidth();

        JLabel titleLabel = new JLabel(LanguageProvider.get("gui.support_checklist.title"));
        titleLabel.setForeground(foreground);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String defaultJoinDescription = getJoinDescriptionText();
        defaultUploadDescription = getUploadDefaultDescription();

        int descWidth = computeDescriptionWidth();
        joinDescriptionArea = createWrappedTextArea(defaultJoinDescription, descWidth, foreground);
        uploadDescriptionArea = createWrappedTextArea(defaultUploadDescription, descWidth, foreground);
        pasteInstructionArea = createWrappedTextArea("", computePasteTextWidth(), foreground);

        tablePanel = new TablePanel();
        tablePanel.setOpaque(true);
        tablePanel.setBackground(surface);
        tablePanel.setBorder(BorderFactory.createLineBorder(border, 1));
        tablePanel.setLayout(new javax.swing.BoxLayout(tablePanel, javax.swing.BoxLayout.Y_AXIS));
        tablePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        joinNumberLabel = createNumberLabel("1.", accent);
        uploadNumberLabel = createNumberLabel("2.", accent);
        pasteNumberLabel = createNumberLabel("3.", accent);

        joinStepRow = createButtonStepRow(joinNumberLabel, requestHelpButton, joinDescriptionArea, surface);
        uploadStepRow = createButtonStepRow(uploadNumberLabel, uploadRow, uploadDescriptionArea, surface);
        pasteStepRow = createPasteStepRow(pasteNumberLabel, surface);

        tablePanel.add(joinStepRow);
        tablePanel.add(uploadStepRow);
        tablePanel.add(pasteStepRow);

        add(titleLabel);
        add(javax.swing.Box.createVerticalStrut(14));
        add(tablePanel);

        if (showLogsButton != null) {
            showLogsRow = new MaxHeightPanel();
            showLogsRow.setOpaque(false);
            showLogsRow.setLayout(new BorderLayout());
            showLogsRow.setBorder(new EmptyBorder(12, 0, 0, 0));
            showLogsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            showLogsRow.add(showLogsButton, BorderLayout.WEST);
            showLogsRow.setVisible(showLogsButton.isVisible());
            add(showLogsRow);
        } else {
            showLogsRow = null;
        }

        joinStepRow.setVisible(requestHelpButton == null || requestHelpButton.isVisible());
        boolean uploadStepVisible = uploadRow == null || uploadRow.isVisible();
        uploadStepRow.setVisible(uploadStepVisible);

        joinDescriptionArea.setVisible(joinDescriptionArea.getText() != null
                && !joinDescriptionArea.getText().isEmpty());
        uploadDescriptionArea.setVisible(uploadDescriptionArea.getText() != null
                && !uploadDescriptionArea.getText().isEmpty());

        updateStepNumberingAndBorders();
        updatePasteInstruction();
    }

    private int computeControlColumnWidth() {
        boolean legacyLabels = !hasLocalizedJoinKeys() || !hasLocalizedUploadKeys();
        if (legacyLabels) {
            return CONTROL_MAX_WIDTH;
        }
        int joinWidth = requestHelpButton == null ? 0 : requestHelpButton.getPreferredSize().width;
        int uploadWidth = uploadButton != null
                ? uploadButton.getPreferredSize().width
                : (uploadRow == null ? 0 : uploadRow.getPreferredSize().width);
        int finishedWidth = 0;
        if (uploadButton != null) {
            String finishedText = getUploadFinishedButtonText();
            if (finishedText != null && !finishedText.startsWith("<html>")) {
                FontMetrics metrics = uploadButton.getFontMetrics(uploadButton.getFont());
                finishedWidth = metrics.stringWidth(finishedText) + 24;
            }
        }
        int uploadWithBrowser = Math.max(uploadWidth, finishedWidth + 4 + 28);
        int width = Math.max(CONTROL_DEFAULT_WIDTH, Math.max(joinWidth, uploadWithBrowser));
        return Math.max(CONTROL_MIN_WIDTH, Math.min(CONTROL_MAX_WIDTH, width));
    }

    private int computeDescriptionWidth() {
        return Math.max(120, getCurrentContentWidth() - 108 - controlColumnWidth);
    }

    private int computePasteTextWidth() {
        return Math.max(160, getCurrentContentWidth() - 124);
    }

    private int getCurrentContentWidth() {
        int width = getWidth();
        if (width > 0) {
            return width;
        }
        int frameWidth = CrashAssistantGUI.getFrame() != null
                ? CrashAssistantGUI.getFrame().getWidth()
                : 0;
        if (frameWidth > 0) {
            return Math.max(560, frameWidth - 16);
        }
        return DEFAULT_CONTENT_WIDTH;
    }

    private void styleUploadButton() {
        if (uploadButton == null) {
            return;
        }
        int fontSize = Math.max(1, Math.round(uploadButton.getFont().getSize2D()));
        GuiStyle.stylePrimaryButton(uploadButton, fontSize,
                ControlPanel.getConfiguredCustomColor("upload_all"));
    }

    private void styleShowLogsButton(Color accent) {
        if (!(showLogsButton instanceof JButton)) {
            return;
        }
        JButton button = (JButton) showLogsButton;
        button.setIcon(GuiIcons.triangle(false));
        button.setText(LanguageProvider.get("gui.simple_mode.button"));
        Color custom = ControlPanel.getConfiguredButtonColor("simple_mode");
        Color linkColor = custom != null ? custom : accent;
        GuiStyle.styleLinkButton(button, linkColor, false);
    }

    public void setJoinStepVisible(boolean visible) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingEDT.runAndWait(() -> setJoinStepVisible(visible));
            return;
        }
        applyJoinStepVisible(visible);
        updateStepNumberingAndBorders();
        revalidate();
        repaint();
    }

    private void applyJoinStepVisible(boolean visible) {
        if (joinStepRow != null) {
            joinStepRow.setVisible(visible);
        }
        if (requestHelpButton != null) {
            requestHelpButton.setVisible(visible);
        }
    }

    public void setSimpleModeButtonVisible(boolean visible) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingEDT.runAndWait(() -> setSimpleModeButtonVisible(visible));
            return;
        }
        if (showLogsButton != null) {
            showLogsButton.setVisible(visible);
        }
        if (showLogsRow != null) {
            showLogsRow.setVisible(visible);
        }
        revalidate();
        repaint();
    }

    /** Shows a transient status sentence in step 2; pass null/empty to restore the default description. */
    public void setUploadStatusText(String statusText) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingEDT.runAndWait(() -> setUploadStatusText(statusText));
            return;
        }
        String text = statusText;
        if (text == null || text.trim().isEmpty()) {
            text = defaultUploadDescription;
        }
        String displayText = text == null ? "" : text;
        boolean shouldBeVisible = !displayText.isEmpty();
        if (displayText.equals(uploadDescriptionArea.getText())
                && uploadDescriptionArea.isVisible() == shouldBeVisible) {
            return;
        }
        uploadDescriptionArea.setText(displayText);
        resizeWrappedTextArea(uploadDescriptionArea, computeDescriptionWidth());
        uploadDescriptionArea.setVisible(shouldBeVisible);
        revalidate();
        uploadDescriptionArea.repaint();
    }

    public void updatePasteInstruction() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingEDT.runAndWait(this::updatePasteInstruction);
            return;
        }
        if (pasteInstructionArea == null) {
            return;
        }
        String suffix = CrashAssistantGUI.getSupportFormulationSuffix();
        String text = LanguageProvider.get("gui.support_step.paste" + suffix);
        if (text == null) {
            text = LanguageProvider.get("gui.support_step.paste");
        }
        int oldHeight = pasteInstructionArea.getPreferredSize().height;
        pasteInstructionArea.setForeground(GuiThemeColors.foreground());
        pasteInstructionArea.setText(text == null ? "" : text);
        resizeWrappedTextArea(pasteInstructionArea, computePasteTextWidth());
        revalidate();
        repaint();
        int newHeight = pasteInstructionArea.getPreferredSize().height;
        if (oldHeight != newHeight) {
            SwingUtilities.invokeLater(CrashAssistantGUI::resize);
        }
    }

    /** Recomputes wrapped text widths after the window width is known. */
    public void refreshWrappedWidths() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingEDT.runAndWait(this::refreshWrappedWidths);
            return;
        }
        int descWidth = computeDescriptionWidth();
        int pasteWidth = computePasteTextWidth();
        int oldPasteHeight = pasteInstructionArea.getPreferredSize().height;
        resizeWrappedTextArea(joinDescriptionArea, descWidth);
        resizeWrappedTextArea(uploadDescriptionArea, descWidth);
        resizeWrappedTextArea(pasteInstructionArea, pasteWidth);
        revalidate();
        repaint();
        int newPasteHeight = pasteInstructionArea.getPreferredSize().height;
        if (oldPasteHeight != newPasteHeight
                && CrashAssistantGUI.getFrame() != null
                && CrashAssistantGUI.getFrame().isDisplayable()) {
            SwingUtilities.invokeLater(CrashAssistantGUI::resize);
        }
    }

    private void updateStepNumberingAndBorders() {
        List<JPanel> rows = new ArrayList<>();
        int number = 1;
        if (joinStepRow != null && joinStepRow.isVisible()) {
            joinNumberLabel.setText((number++) + ".");
            rows.add(joinStepRow);
        }
        if (uploadStepRow != null && uploadStepRow.isVisible()) {
            uploadNumberLabel.setText((number++) + ".");
            rows.add(uploadStepRow);
        }
        if (pasteStepRow != null && pasteStepRow.isVisible()) {
            pasteNumberLabel.setText((number++) + ".");
            rows.add(pasteStepRow);
        }
        Color separator = GuiThemeColors.rowSeparator();
        for (int i = 0; i < rows.size(); i++) {
            boolean last = i == rows.size() - 1;
            JPanel row = rows.get(i);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0,
                            last ? new Color(0, 0, 0, 0) : separator),
                    new EmptyBorder(3, 12, 3, 14)));
        }
        if (tablePanel != null) {
            tablePanel.revalidate();
            tablePanel.repaint();
        }
    }

    private JLabel createNumberLabel(String text, Color accent) {
        JLabel label = new JLabel(text);
        label.setForeground(accent);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
        label.setHorizontalAlignment(SwingConstants.LEFT);
        Dimension preferred = label.getPreferredSize();
        label.setPreferredSize(new Dimension(24, preferred.height));
        label.setMinimumSize(new Dimension(24, preferred.height));
        return label;
    }

    private JPanel createButtonStepRow(JLabel numberLabel, JComponent control, JComponent description, Color surface) {
        JPanel row = new StepRowPanel(ROW_MIN_HEIGHT);
        row.setOpaque(true);
        row.setBackground(surface);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setLayout(new GridBagLayout());

        GridBagConstraints numberConstraints = new GridBagConstraints();
        numberConstraints.gridx = 0;
        numberConstraints.gridy = 0;
        numberConstraints.anchor = GridBagConstraints.WEST;
        numberConstraints.insets = new Insets(0, 0, 0, 12);
        row.add(numberLabel, numberConstraints);

        if (control != null) {
            if (control == requestHelpButton) {
                int height = 28;
                if (control instanceof JButton && isHtmlLabel((JButton) control)) {
                    height = Math.max(height, control.getPreferredSize().height);
                }
                Dimension size = new Dimension(controlColumnWidth, height);
                control.setPreferredSize(size);
                control.setMinimumSize(new Dimension(Math.min(80, controlColumnWidth), height));
            } else if (control == uploadRow) {
                control.setOpaque(false);
                int height = Math.max(28, uploadButton != null ? uploadButton.getPreferredSize().height : 28);
                Dimension size = new Dimension(controlColumnWidth, height);
                control.setPreferredSize(size);
                control.setMinimumSize(size);
            }
            GridBagConstraints controlConstraints = new GridBagConstraints();
            controlConstraints.gridx = 1;
            controlConstraints.gridy = 0;
            controlConstraints.anchor = GridBagConstraints.WEST;
            controlConstraints.fill = GridBagConstraints.HORIZONTAL;
            controlConstraints.insets = new Insets(0, 0, 0, 12);
            row.add(control, controlConstraints);
        }

        GridBagConstraints descriptionConstraints = new GridBagConstraints();
        descriptionConstraints.gridx = 2;
        descriptionConstraints.gridy = 0;
        descriptionConstraints.weightx = 1.0;
        descriptionConstraints.fill = GridBagConstraints.HORIZONTAL;
        descriptionConstraints.anchor = GridBagConstraints.WEST;
        row.add(description, descriptionConstraints);
        return row;
    }

    private JPanel createPasteStepRow(JLabel numberLabel, Color surface) {
        JPanel row = new StepRowPanel(ROW_MIN_HEIGHT);
        row.setOpaque(true);
        row.setBackground(surface);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setLayout(new GridBagLayout());

        GridBagConstraints numberConstraints = new GridBagConstraints();
        numberConstraints.gridx = 0;
        numberConstraints.gridy = 0;
        numberConstraints.anchor = GridBagConstraints.WEST;
        numberConstraints.insets = new Insets(0, 0, 0, 12);
        row.add(numberLabel, numberConstraints);

        JPanel content = new JPanel(new BorderLayout(10, 0));
        content.setOpaque(false);
        JLabel clipboardLabel = new JLabel(GuiIcons.clipboard());
        clipboardLabel.setForeground(GuiThemeColors.foreground());
        clipboardLabel.setVerticalAlignment(SwingConstants.CENTER);
        clipboardLabel.setHorizontalAlignment(SwingConstants.LEFT);
        content.add(clipboardLabel, BorderLayout.WEST);
        content.add(pasteInstructionArea, BorderLayout.CENTER);

        GridBagConstraints contentConstraints = new GridBagConstraints();
        contentConstraints.gridx = 1;
        contentConstraints.gridy = 0;
        contentConstraints.gridwidth = 2;
        contentConstraints.weightx = 1.0;
        contentConstraints.fill = GridBagConstraints.HORIZONTAL;
        contentConstraints.anchor = GridBagConstraints.WEST;
        row.add(content, contentConstraints);
        return row;
    }

    private static JTextArea createWrappedTextArea(String text, int width, Color foreground) {
        JTextArea area = new JTextArea(text == null ? "" : text);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setBorder(new EmptyBorder(0, 0, 0, 0));
        area.setMargin(new Insets(0, 0, 0, 0));
        Font labelFont = UIManager.getFont("Label.font");
        if (labelFont != null) {
            area.setFont(labelFont.deriveFont(Font.PLAIN, 13f));
        } else {
            area.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        }
        area.setForeground(foreground);
        resizeWrappedTextArea(area, width);
        return area;
    }

    private static void resizeWrappedTextArea(JTextArea area, int width) {
        int safeWidth = Math.max(40, width);
        area.setSize(new Dimension(safeWidth, Short.MAX_VALUE));
        Dimension preferred = area.getPreferredSize();
        area.setPreferredSize(new Dimension(safeWidth, preferred.height));
    }

    static String getJoinButtonText() {
        String suffix = getJoinFormulationSuffix();
        if (hasLocalizedJoinKeys()) {
            return LanguageProvider.get("gui.support_step.join.button" + suffix);
        }
        return wrapLegacyButtonLabel(LanguageProvider.get("gui.request_help_button" + suffix));
    }

    static String getJoinDescriptionText() {
        if (!hasLocalizedJoinKeys()) {
            return "";
        }
        String suffix = getJoinFormulationSuffix();
        return LanguageProvider.get("gui.support_step.join.description" + suffix);
    }

    static String getUploadButtonText() {
        if (LanguageProvider.hasKeyForCurrentLanguage("gui.support_step.upload.button")) {
            return LanguageProvider.get("gui.support_step.upload.button");
        }
        return wrapLegacyButtonLabel(LanguageProvider.get("gui.upload_all_button"));
    }

    static String getUploadFinishedButtonText() {
        if (LanguageProvider.hasKeyForCurrentLanguage("gui.support_step.upload.finished_button")) {
            return LanguageProvider.get("gui.support_step.upload.finished_button");
        }
        return wrapLegacyButtonLabel(LanguageProvider.get("gui.upload_all_finished_button"));
    }

    private static String getUploadDefaultDescription() {
        if (hasLocalizedUploadKeys()) {
            return LanguageProvider.get("gui.support_step.upload.description");
        }
        return "";
    }

    private static boolean hasLocalizedJoinKeys() {
        String suffix = getJoinFormulationSuffix();
        return LanguageProvider.hasKeyForCurrentLanguage("gui.support_step.join.button" + suffix)
                && LanguageProvider.hasKeyForCurrentLanguage("gui.support_step.join.description" + suffix);
    }

    private static boolean hasLocalizedUploadKeys() {
        return LanguageProvider.hasKeyForCurrentLanguage("gui.support_step.upload.button")
                && LanguageProvider.hasKeyForCurrentLanguage("gui.support_step.upload.description");
    }

    private static String getJoinFormulationSuffix() {
        String formulationType = CrashAssistantConfig.get("general.formulation_type");
        return formulationType != null && formulationType.equalsIgnoreCase("GITHUB") ? ".github" : "";
    }

    private static String wrapLegacyButtonLabel(String text) {
        if (text == null) {
            return "";
        }
        return "<html><div style='width:156px; text-align:center;'>" + escapeHtml(text) + "</div></html>";
    }

    private static boolean isHtmlLabel(JButton button) {
        String text = button.getText();
        return text != null && text.startsWith("<html>");
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static final class StepRowPanel extends JPanel {
        private final int minHeight;

        private StepRowPanel(int minHeight) {
            this.minHeight = minHeight;
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension preferred = super.getPreferredSize();
            preferred.height = Math.max(preferred.height, minHeight);
            return preferred;
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    private static final class TablePanel extends JPanel {
        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    private static final class MaxHeightPanel extends JPanel {
        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }
}
