package com.knowledgeflow.ui.components;

import java.awt.*;
import javax.swing.*;

public class RoundedPanel extends JPanel {
    private int cornerRadius = 16;
    private Color backgroundColor;
    private Color borderColor;
    private boolean drawBorder = false;

    public RoundedPanel(int radius) {
        this.cornerRadius = radius;
        setOpaque(false);
        this.backgroundColor = DarkTheme.BG_CARD;
        this.borderColor = DarkTheme.BORDER;
    }

    public RoundedPanel(int radius, Color bg) {
        this.cornerRadius = radius;
        setOpaque(false);
        this.backgroundColor = bg;
        this.borderColor = DarkTheme.BORDER;
    }

    public RoundedPanel(int radius, Color bg, Color border) {
        this.cornerRadius = radius;
        setOpaque(false);
        this.backgroundColor = bg;
        this.borderColor = border;
        this.drawBorder = true;
    }

    public void setBackgroundColor(Color bg) {
        this.backgroundColor = bg;
        repaint();
    }

    public void setBorderColor(Color border) {
        this.borderColor = border;
        this.drawBorder = true;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        int width = getWidth();
        int height = getHeight();
        Graphics2D graphics = (Graphics2D) g;
        DarkTheme.applyQualityHints(graphics);

        // Draw shadow/background
        graphics.setColor(backgroundColor);
        graphics.fillRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);

        // Draw border if requested
        if (drawBorder) {
            graphics.setColor(borderColor);
            graphics.setStroke(new BasicStroke(1.5f));
            graphics.drawRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);
        }
    }
}
