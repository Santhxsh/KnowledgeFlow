package com.knowledgeflow.ui.components;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class RoundedButton extends JButton {
    private Color normalColor;
    private Color hoverColor;
    private Color pressedColor;
    private Color textColor = DarkTheme.TEXT_PRIMARY;
    private int cornerRadius = 12;
    private boolean isHovered = false;
    private boolean isPressed = false;
    private boolean isOutline = false;
    private float hoverProgress = 0f;
    private Timer animationTimer;

    public RoundedButton(String text) {
        super(text);
        this.normalColor = DarkTheme.ACCENT_PURPLE;
        this.hoverColor = DarkTheme.ACCENT_PURPLE.brighter();
        this.pressedColor = DarkTheme.ACCENT_PURPLE.darker();
        init();
    }

    public RoundedButton(String text, Color baseColor) {
        super(text);
        this.normalColor = baseColor;
        this.hoverColor = brightenColor(baseColor, 20);
        this.pressedColor = baseColor.darker();
        init();
    }

    public RoundedButton(String text, boolean isOutline) {
        super(text);
        this.isOutline = isOutline;
        this.normalColor = new Color(0, 0, 0, 0);
        this.hoverColor = new Color(255, 255, 255, 20);
        this.pressedColor = new Color(255, 255, 255, 40);
        this.textColor = DarkTheme.TEXT_PRIMARY;
        init();
    }

    public void setTextColor(Color color) {
        this.textColor = color;
        setForeground(color);
        repaint();
    }

    private void init() {
        animationTimer = new Timer(16, e -> { float target = isHovered ? 1f : 0f; hoverProgress += (target-hoverProgress)*0.24f; if(Math.abs(target-hoverProgress)<0.02f){hoverProgress=target; animationTimer.stop();} repaint(); });
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setFont(DarkTheme.FONT_BODY);
        setForeground(textColor);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    isPressed = false;
                    repaint();
                }
            }
        });
    }

    public void setBaseColor(Color color) {
        this.normalColor = color;
        this.hoverColor = brightenColor(color, 20);
        this.pressedColor = color.darker();
        repaint();
    }

    private Color brightenColor(Color color, int amount) {
        int r = Math.min(255, color.getRed() + amount);
        int g = Math.min(255, color.getGreen() + amount);
        int b = Math.min(255, color.getBlue() + amount);
        return new Color(r, g, b, color.getAlpha());
    }

    private Color blend(Color a, Color b, float t){ int r=(int)(a.getRed()+(b.getRed()-a.getRed())*t), g=(int)(a.getGreen()+(b.getGreen()-a.getGreen())*t), bl=(int)(a.getBlue()+(b.getBlue()-a.getBlue())*t), al=(int)(a.getAlpha()+(b.getAlpha()-a.getAlpha())*t); return new Color(r,g,bl,al);}

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        DarkTheme.applyQualityHints(g2);
        
        int width = getWidth();
        int height = getHeight();

        // Background
        if (isOutline) {
            g2.setColor(isPressed ? pressedColor : (isHovered ? hoverColor : new Color(0,0,0,0)));
            g2.fillRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
            
            g2.setColor(DarkTheme.BORDER);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        } else {
            g2.setColor(isPressed ? pressedColor : blend(normalColor, hoverColor, hoverProgress));
            g2.fillRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        }

        // Text
        FontMetrics fm = g2.getFontMetrics();
        Rectangle r = fm.getStringBounds(getText(), g2).getBounds();
        int x = (width - r.width) / 2;
        int y = (height - r.height) / 2 + fm.getAscent();
        
        g2.setColor(textColor);
        g2.setFont(getFont());
        g2.drawString(getText(), x, y);
    }
}
