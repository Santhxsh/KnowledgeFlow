package com.knowledgeflow.ui.components;

import java.awt.*;
import javax.swing.*;

public class DarkTheme {
    public static final Color BG_MAIN = new Color(15, 18, 28);       // Deep charcoal
    public static final Color BG_SIDEBAR = new Color(9, 12, 20);    // Darkest charcoal
    public static final Color BG_CARD = new Color(24, 29, 43);       // Slightly lighter card container
    public static final Color BG_INPUT = new Color(32, 39, 56);      // Textfields
    
    public static final Color ACCENT_PURPLE = new Color(124, 58, 237); // Premium purple
    public static final Color ACCENT_CYAN = new Color(6, 182, 212);    // Neon Cyan
    public static final Color ACCENT_PINK = new Color(244, 63, 94);    // Neon Pink for delete/danger
    public static final Color ACCENT_GREEN = new Color(16, 185, 129);  // Neon Green for success/skill
    public static final Color ACCENT_ORANGE = new Color(249, 115, 22); // Orange for project
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);   // Blue for employee
    
    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);   // Off white
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184); // Slate grey
    public static final Color BORDER = new Color(52, 62, 82);            // Border color
    
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    
    public static void applyQualityHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }
}
