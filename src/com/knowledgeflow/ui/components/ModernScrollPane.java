package com.knowledgeflow.ui.components;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class ModernScrollPane extends JScrollPane {
    private static final long serialVersionUID = 1L;

    public ModernScrollPane(Component view) {
        super(view);
        init();
    }

    public ModernScrollPane() {
        super();
        init();
    }

    private void init() {
        setBorder(BorderFactory.createLineBorder(DarkTheme.BORDER, 1));
        setBackground(DarkTheme.BG_MAIN);
        getViewport().setBackground(DarkTheme.BG_MAIN);
        
        getVerticalScrollBar().setUI(new ModernScrollBarUI());
        getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        
        getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
        
        getVerticalScrollBar().setBackground(DarkTheme.BG_MAIN);
        getHorizontalScrollBar().setBackground(DarkTheme.BG_MAIN);
    }

    private static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(DarkTheme.BG_SIDEBAR);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            Graphics2D g2 = (Graphics2D) g;
            DarkTheme.applyQualityHints(g2);
            
            g2.setColor(isThumbRollover() ? DarkTheme.ACCENT_PURPLE.brighter() : DarkTheme.BORDER);
            g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y + 1, thumbBounds.width - 2, thumbBounds.height - 2, 6, 6);
        }
    }
}
