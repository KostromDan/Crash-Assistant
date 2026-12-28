package dev.kostromdan.mods.crash_assistant.app.gui;

import dev.kostromdan.mods.crash_assistant.app.logs_analyser.Log;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.Color;
import java.awt.Dimension;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class FileListPanel {
    private static final int MAX_VISIBLE_LIST_HEIGHT = 200;

    public final Set<FilePanel> filePanelList = Collections.synchronizedSet(new LinkedHashSet<>());
    public final List<File> fileListPanelFilesDragAndDrop = new ArrayList<>();
    public static JDialog currentLogSelectionDialog = null;
    private final JPanel fileListPanel;
    private final JScrollPane scrollPane;

    public FileListPanel() {
        Color surface = GuiThemeColors.surfaceBackground();
        fileListPanel = new JPanel();
        fileListPanel.setLayout(new BoxLayout(fileListPanel, BoxLayout.Y_AXIS));
        fileListPanel.setOpaque(true);
        fileListPanel.setBackground(surface);

        scrollPane = new JScrollPane(fileListPanel) {
            @Override
            public Dimension getPreferredSize() {
                Dimension preferred = super.getPreferredSize();
                if (preferred.height > MAX_VISIBLE_LIST_HEIGHT) {
                    preferred.height = MAX_VISIBLE_LIST_HEIGHT;
                }
                return preferred;
            }
        };
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createLineBorder(GuiThemeColors.neutralBorder(), 1));
        scrollPane.setOpaque(true);
        scrollPane.setBackground(surface);
        scrollPane.getViewport().setBackground(surface);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    }

    public JScrollPane getScrollPane() {
        return scrollPane;
    }

    public JPanel getFileListPanel() {
        return fileListPanel;
    }

    public Set<FilePanel> getFilePanelList(){
        synchronized (filePanelList) {
            return new LinkedHashSet<>(filePanelList);
        }
    }

    public void addLog(Log log) {
        FilePanel filePanel = new FilePanel(log);
        filePanelList.add(filePanel);

        fileListPanel.add(filePanel.getPanel());
        fileListPanelFilesDragAndDrop.add(log.getFile());
        fileListPanel.revalidate();
        scrollPane.revalidate();
        scrollPane.repaint();
    }
}
