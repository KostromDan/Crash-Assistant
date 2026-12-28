package dev.kostromdan.mods.crash_assistant.app.gui.modlist;

import dev.kostromdan.mods.crash_assistant.common_config.lang.LanguageProvider;
import dev.kostromdan.mods.crash_assistant.common_config.mod_list.ModListDiff;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;

/** State and aligned controls for one row in the combined mod-list overview. */
public final class ModListDiffWidget {
    private final JLabel sourceLabel;
    private final JLabel summaryLabel;
    private final JLabel addedLabel;
    private final JLabel addedCountLabel;
    private final JLabel firstSeparatorLabel;
    private final JLabel removedLabel;
    private final JLabel removedCountLabel;
    private final JLabel secondSeparatorLabel;
    private final JLabel updatedLabel;
    private final JLabel updatedCountLabel;
    private final Component[] countSummaryComponents;
    private final JButton diffButton;
    private ModListComparison comparison;
    private boolean rowVisible;

    public ModListDiffWidget(Runnable openDiff) {
        sourceLabel = new JLabel();
        sourceLabel.setFont(sourceLabel.getFont().deriveFont(Font.BOLD));

        summaryLabel = new JLabel(LanguageProvider.get("gui.modlist_loading"));
        summaryLabel.setHorizontalAlignment(JLabel.RIGHT);

        addedLabel = new JLabel(LanguageProvider.get("gui.modlist_changed_metric.added"));
        addedCountLabel = createCountLabel();
        firstSeparatorLabel = new JLabel("\u00B7");
        removedLabel = new JLabel(LanguageProvider.get("gui.modlist_changed_metric.removed"));
        removedCountLabel = createCountLabel();
        secondSeparatorLabel = new JLabel("\u00B7");
        updatedLabel = new JLabel(LanguageProvider.get("gui.modlist_changed_metric.updated"));
        updatedCountLabel = createCountLabel();
        countSummaryComponents = new Component[] {
                addedLabel,
                addedCountLabel,
                firstSeparatorLabel,
                removedLabel,
                removedCountLabel,
                secondSeparatorLabel,
                updatedLabel,
                updatedCountLabel
        };
        setCountSummaryVisible(false);

        diffButton = new JButton(LanguageProvider.get("gui.show_modlist_diff_button"));
        diffButton.setFont(diffButton.getFont().deriveFont(Font.PLAIN, 13f));
        diffButton.setMargin(new Insets(2, 10, 2, 10));
        Dimension buttonSize = diffButton.getPreferredSize();
        diffButton.setPreferredSize(new Dimension(Math.max(buttonSize.width, 74), 26));
        diffButton.setMinimumSize(new Dimension(Math.max(buttonSize.width, 74), 26));
        diffButton.setEnabled(false);
        diffButton.setToolTipText(LanguageProvider.get("gui.modlist_loading"));
        diffButton.addActionListener(event -> openDiff.run());
    }

    /** Adds this row to the shared GridBagLayout so every row uses the same columns. */
    public void addTo(JPanel container, int row) {
        int topInset = row == 0 ? 0 : 3;

        GridBagConstraints sourceConstraints = new GridBagConstraints();
        sourceConstraints.gridx = 0;
        sourceConstraints.gridy = row;
        sourceConstraints.weightx = 1.0;
        sourceConstraints.fill = GridBagConstraints.HORIZONTAL;
        sourceConstraints.anchor = GridBagConstraints.LINE_START;
        sourceConstraints.insets = new Insets(topInset, 0, 0, 12);
        container.add(sourceLabel, sourceConstraints);

        GridBagConstraints summaryConstraints = new GridBagConstraints();
        summaryConstraints.gridx = 1;
        summaryConstraints.gridy = row;
        summaryConstraints.gridwidth = 8;
        summaryConstraints.anchor = GridBagConstraints.LINE_END;
        summaryConstraints.insets = new Insets(topInset, 0, 0, 8);
        container.add(summaryLabel, summaryConstraints);

        addSummaryCell(container, addedLabel, 1, row, topInset, 0, 4);
        addSummaryCell(container, addedCountLabel, 2, row, topInset, 0, 0);
        addSummaryCell(container, firstSeparatorLabel, 3, row, topInset, 6, 6);
        addSummaryCell(container, removedLabel, 4, row, topInset, 0, 4);
        addSummaryCell(container, removedCountLabel, 5, row, topInset, 0, 0);
        addSummaryCell(container, secondSeparatorLabel, 6, row, topInset, 6, 6);
        addSummaryCell(container, updatedLabel, 7, row, topInset, 0, 4);
        addSummaryCell(container, updatedCountLabel, 8, row, topInset, 0, 8);

        GridBagConstraints buttonConstraints = new GridBagConstraints();
        buttonConstraints.gridx = 9;
        buttonConstraints.gridy = row;
        buttonConstraints.anchor = GridBagConstraints.LINE_END;
        buttonConstraints.insets = new Insets(topInset, 0, 0, 0);
        container.add(diffButton, buttonConstraints);
    }

    private static void addSummaryCell(JPanel container,
                                       Component component,
                                       int column,
                                       int row,
                                       int topInset,
                                       int leftInset,
                                       int rightInset) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.LINE_START;
        constraints.insets = new Insets(topInset, leftInset, 0, rightInset);
        container.add(component, constraints);
    }

    public ModListComparison getComparison() {
        return comparison;
    }

    /** Whether this compact row has useful state worth showing in the main view. */
    public boolean shouldShowRow() {
        return rowVisible;
    }

    public void setLoading(String title) {
        comparison = null;
        rowVisible = false;
        setSource(title);
        showStatus(LanguageProvider.get("gui.modlist_loading"));
        diffButton.setEnabled(false);
        diffButton.setToolTipText(LanguageProvider.get("gui.modlist_loading"));
    }

    public void setUnavailable(String title) {
        setUnavailable(title, LanguageProvider.get("gui.modlist_history.no_comparison_reference"));
    }

    public void setUnavailable(String title, String unavailable) {
        comparison = null;
        rowVisible = false;
        setSource(title);
        showStatus(unavailable);
        diffButton.setEnabled(false);
        diffButton.setToolTipText(unavailable);
    }

    public void setComparison(String title, ModListComparison comparison) {
        setComparison(title, comparison, comparison.createDiff());
    }

    public void setComparison(String title, ModListComparison comparison, ModListDiff diff) {
        this.comparison = comparison;
        setSource(title);

        if (diff.isEmpty()) {
            String unchanged = LanguageProvider.get("gui.modlist_history.unchanged");
            rowVisible = false;
            showStatus(unchanged);
            diffButton.setEnabled(false);
            diffButton.setToolTipText(unchanged);
            return;
        }

        rowVisible = true;
        summaryLabel.setVisible(false);
        addedCountLabel.setText(Integer.toString(diff.getAddedMods().size()));
        removedCountLabel.setText(Integer.toString(diff.getRemovedMods().size()));
        updatedCountLabel.setText(Integer.toString(diff.getUpdatedMods().size()));
        setCountSummaryVisible(true);
        diffButton.setEnabled(true);
        diffButton.setToolTipText(null);
    }

    private static JLabel createCountLabel() {
        JLabel label = new JLabel("0");
        label.setHorizontalAlignment(JLabel.LEADING);
        return label;
    }

    private void showStatus(String status) {
        setCountSummaryVisible(false);
        summaryLabel.setText(status);
        summaryLabel.setVisible(true);
    }

    private void setCountSummaryVisible(boolean visible) {
        for (Component component : countSummaryComponents) {
            component.setVisible(visible);
        }
    }

    private void setSource(String title) {
        sourceLabel.setText(title == null ? "" : title);
    }
}
