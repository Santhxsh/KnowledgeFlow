package com.knowledgeflow.ui;

import com.knowledgeflow.data.*;
import com.knowledgeflow.ui.components.*;
import java.awt.*;
import java.io.File;
import javax.swing.*;

public class ProfileView extends JPanel {
    private static final long serialVersionUID = 1L;

    private String username;
    private JLabel lblUser;
    private JLabel lblDbPath;
    private JLabel lblJavaVer;
    private JLabel lblOsName;
    private RoundedButton btnWipe;

    public ProfileView(String username) {
        this.username = username;
        setBackground(DarkTheme.BG_MAIN);
        setLayout(new GridBagLayout());
        initLayout();
    }

    private void initLayout() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(10, 0, 10, 0);

        // 1. Profile Details Card
        RoundedPanel profileCard = new RoundedPanel(20);
        profileCard.setPreferredSize(new Dimension(500, 320));
        profileCard.setLayout(new GridBagLayout());
        profileCard.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(0, 0, 15, 0);

        int y = 0;

        JLabel title = new JLabel("System Settings & User Session");
        title.setFont(DarkTheme.FONT_TITLE);
        title.setForeground(DarkTheme.TEXT_PRIMARY);
        g.gridy = y++;
        profileCard.add(title, g);

        // User info row
        g.gridy = y++;
        g.insets = new Insets(5, 0, 5, 0);
        profileCard.add(createPairPanel("Current Active User:", lblUser = new JLabel(username)), g);
        lblUser.setFont(DarkTheme.FONT_BODY);
        lblUser.setForeground(DarkTheme.ACCENT_CYAN);

        // Java version row
        g.gridy = y++;
        profileCard.add(createPairPanel("Java Runtime Version:", lblJavaVer = new JLabel(System.getProperty("java.version"))), g);
        lblJavaVer.setFont(DarkTheme.FONT_BODY);
        lblJavaVer.setForeground(DarkTheme.TEXT_PRIMARY);

        // OS
        g.gridy = y++;
        profileCard.add(createPairPanel("Operating System:", lblOsName = new JLabel(System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ")")), g);
        lblOsName.setFont(DarkTheme.FONT_BODY);
        lblOsName.setForeground(DarkTheme.TEXT_PRIMARY);

        // Database Location
        File dbFile = new File("knowledge_base.ser");
        g.gridy = y++;
        profileCard.add(createPairPanel("Local Storage DB File:", lblDbPath = new JLabel(dbFile.getAbsolutePath())), g);
        lblDbPath.setFont(DarkTheme.FONT_SMALL);
        lblDbPath.setForeground(DarkTheme.TEXT_SECONDARY);

        // Divider
        g.gridy = y++;
        g.insets = new Insets(15, 0, 15, 0);
        JSeparator sep = new JSeparator();
        sep.setBackground(DarkTheme.BORDER);
        sep.setForeground(DarkTheme.BORDER);
        profileCard.add(sep, g);

        // Wipe Data Button (Danger Zone)
        g.gridy = y++;
        g.insets = new Insets(0, 0, 0, 0);
        
        JPanel dangerPanel = new JPanel(new BorderLayout(15, 0));
        dangerPanel.setOpaque(false);
        
        JLabel lblDangerText = new JLabel("<html><b>Danger Zone:</b> Resetting database clears all connections and reloads sample mock data.</html>");
        lblDangerText.setFont(DarkTheme.FONT_SMALL);
        lblDangerText.setForeground(DarkTheme.TEXT_SECONDARY);

        btnWipe = new RoundedButton("Reset Database", DarkTheme.ACCENT_PINK);
        btnWipe.setPreferredSize(new Dimension(140, 36));
        btnWipe.addActionListener(e -> handleWipeDatabase());

        dangerPanel.add(lblDangerText, BorderLayout.CENTER);
        dangerPanel.add(btnWipe, BorderLayout.EAST);

        profileCard.add(dangerPanel, g);

        add(profileCard, gbc);
    }

    private JPanel createPairPanel(String labelText, JLabel valLabel) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(DarkTheme.FONT_BODY);
        lbl.setForeground(DarkTheme.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(160, 0));

        panel.add(lbl, BorderLayout.WEST);
        panel.add(valLabel, BorderLayout.CENTER);
        return panel;
    }

    private void handleWipeDatabase() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to WIPE the database? This deletes all custom entries and resets to mock data.",
            "Wipe Database Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            File file = new File("knowledge_base.ser");
            if (file.exists()) {
                boolean deleted = file.delete();
                if (deleted) {
                    System.out.println("Deleted knowledge_base.ser for wipe reset.");
                }
            }
            
            // Re-instantiate the KnowledgeBase instance
            JOptionPane.showMessageDialog(this, "Database wiped and reset to default mock data! Please restart the application for changes to take effect.", 
                                          "Database Reset Complete", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        }
    }
}
