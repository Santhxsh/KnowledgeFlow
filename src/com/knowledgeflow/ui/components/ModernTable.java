package com.knowledgeflow.ui.components;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public class ModernTable extends JTable {

    public ModernTable(TableModel model) {
        super(model);
        init();
    }

    private void init() {
        setRowHeight(38);
        setBackground(DarkTheme.BG_CARD);
        setForeground(DarkTheme.TEXT_PRIMARY);
        setGridColor(DarkTheme.BORDER);
        setSelectionBackground(new Color(124, 58, 237, 40)); // Semi-transparent purple
        setSelectionForeground(DarkTheme.TEXT_PRIMARY);
        setFont(DarkTheme.FONT_BODY);
        setShowVerticalLines(false); // Only horizontal gridlines
        setFocusable(false);
        setIntercellSpacing(new Dimension(0, 1));
        
        // Header styling
        JTableHeader header = getTableHeader();
        header.setBackground(DarkTheme.BG_SIDEBAR);
        header.setForeground(DarkTheme.TEXT_PRIMARY);
        header.setFont(DarkTheme.FONT_SUBTITLE);
        header.setPreferredSize(new Dimension(100, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, DarkTheme.BORDER));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        // Grid cells rendering
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15)); // Padding left/right
                
                if (isSelected) {
                    setBackground(table.getSelectionBackground());
                    setForeground(table.getSelectionForeground());
                } else {
                    // Alternate row colors for clean list look
                    if (row % 2 == 0) {
                        setBackground(DarkTheme.BG_CARD);
                    } else {
                        setBackground(new Color(36, 36, 47));
                    }
                    setForeground(DarkTheme.TEXT_PRIMARY);
                }
                
                // If it's a status column or something with type, color code it!
                String strVal = (value != null) ? value.toString() : "";
                if (strVal.equals("Active") || strVal.equals("Expert") || strVal.equals("Completed")) {
                    setForeground(DarkTheme.ACCENT_GREEN);
                } else if (strVal.equals("Intermediate") || strVal.equals("Planned")) {
                    setForeground(DarkTheme.ACCENT_CYAN);
                } else if (strVal.equals("Beginner")) {
                    setForeground(DarkTheme.TEXT_SECONDARY);
                }
                
                return this;
            }
        });
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false; // Modern read-only table, user edits through action buttons
    }
}
