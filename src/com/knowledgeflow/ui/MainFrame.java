package com.knowledgeflow.ui;

import com.knowledgeflow.ui.components.DarkTheme;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private String username;
    private JPanel sidebar;
    private JPanel mainContent;
    private CardLayout cardLayout;
    private JLabel lblViewTitle;
    private Map<String, SidebarButton> navigationButtons;
    private SidebarButton currentActiveButton;
    private float transitionAlpha = 0f;
    private Timer transitionTimer;

    public MainFrame(String username) {
        super("KnowledgeFlow - Knowledge Management Network");
        this.username = username;
        this.navigationButtons = new HashMap<>();
        
        initWindow();
        initLayout();
        
        // Show Dashboard first
        switchView("DASHBOARD", navigationButtons.get("DASHBOARD"));
    }

    private void initWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(DarkTheme.BG_MAIN);
    }

    private void initLayout() {
        setLayout(new BorderLayout());

        // 1. Sidebar Panel
        sidebar = new JPanel();
        sidebar.setBackground(DarkTheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, DarkTheme.BORDER));

        // Sidebar Header
        JPanel sbHeader = new JPanel();
        sbHeader.setOpaque(false);
        sbHeader.setLayout(new BoxLayout(sbHeader, BoxLayout.Y_AXIS));
        sbHeader.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));

        JLabel lblLogo = new JLabel("KnowledgeFlow");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLogo.setForeground(DarkTheme.ACCENT_CYAN);
        
        JLabel lblTag = new JLabel("Enterprise Network");
        lblTag.setFont(DarkTheme.FONT_SMALL);
        lblTag.setForeground(DarkTheme.TEXT_SECONDARY);

        sbHeader.add(lblLogo);
        sbHeader.add(Box.createVerticalStrut(2));
        sbHeader.add(lblTag);

        sidebar.add(sbHeader, BorderLayout.NORTH);

        // Sidebar Navigation Links
        JPanel sbNav = new JPanel();
        sbNav.setOpaque(false);
        sbNav.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(2, 10, 2, 10);

        int gridY = 0;
        
        addSidebarButton(sbNav, "DASHBOARD", "Dashboard", gbc, gridY++);
        addSidebarButton(sbNav, "ENTITIES", "Data Management", gbc, gridY++);
        addSidebarButton(sbNav, "MAPPING", "Relationship Mapping", gbc, gridY++);
        addSidebarButton(sbNav, "SEARCH", "Intelligent Search", gbc, gridY++);
        addSidebarButton(sbNav, "EXPERTISE", "Expertise Discovery", gbc, gridY++);
        addSidebarButton(sbNav, "GRAPH", "Graph Visualization", gbc, gridY++);
        addSidebarButton(sbNav, "REPORTS", "Reports", gbc, gridY++);
        addSidebarButton(sbNav, "PROFILE", "User Profile", gbc, gridY++);

        // Spacer to push logout button to bottom
        gbc.gridy = gridY++;
        gbc.weighty = 1.0;
        sbNav.add(Box.createGlue(), gbc);

        // Logout Button
        gbc.gridy = gridY++;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(15, 10, 15, 10);
        
        SidebarButton btnLogout = new SidebarButton("Logout");
        btnLogout.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleLogout();
            }
        });
        sbNav.add(btnLogout, gbc);

        sidebar.add(sbNav, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);

        // 2. Main Content Container
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(DarkTheme.BG_MAIN);

        // Top Navigation Header Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(DarkTheme.BG_MAIN);
        topBar.setPreferredSize(new Dimension(0, 70));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DarkTheme.BORDER));
        topBar.setBorder(BorderFactory.createCompoundBorder(
            topBar.getBorder(),
            BorderFactory.createEmptyBorder(0, 30, 0, 30)
        ));

        lblViewTitle = new JLabel("Dashboard");
        lblViewTitle.setFont(DarkTheme.FONT_TITLE);
        lblViewTitle.setForeground(DarkTheme.TEXT_PRIMARY);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 20));
        userPanel.setOpaque(false);
        JLabel lblUser = new JLabel("Welcome, " + username);
        lblUser.setFont(DarkTheme.FONT_BODY);
        lblUser.setForeground(DarkTheme.TEXT_SECONDARY);
        
        // Avatar circle indicator
        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                DarkTheme.applyQualityHints(g2);
                g2.setColor(DarkTheme.ACCENT_PURPLE);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(DarkTheme.TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString(username.substring(0, Math.min(2, username.length())).toUpperCase(), 5, 15);
            }
        };
        avatar.setPreferredSize(new Dimension(24, 24));
        avatar.setOpaque(false);

        userPanel.add(lblUser);
        userPanel.add(avatar);

        topBar.add(lblViewTitle, BorderLayout.WEST);
        topBar.add(userPanel, BorderLayout.EAST);

        centerPanel.add(topBar, BorderLayout.NORTH);

        // Subviews Card Layout Container
        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout) {
            @Override protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                if (transitionAlpha > 0f) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setComposite(AlphaComposite.SrcOver.derive(transitionAlpha));
                    g2.setColor(DarkTheme.BG_MAIN);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
            }
        };
        mainContent.setBackground(DarkTheme.BG_MAIN);
        mainContent.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        // Instantiate Subviews
        mainContent.add(new DashboardView(this), "DASHBOARD");
        mainContent.add(new EntityManagementView(), "ENTITIES");
        mainContent.add(new MappingView(), "MAPPING");
        mainContent.add(new SearchView(), "SEARCH");
        mainContent.add(new ExpertiseDiscoveryView(), "EXPERTISE");
        mainContent.add(new GraphVisualizerView(), "GRAPH");
        mainContent.add(new ReportsView(), "REPORTS");
        mainContent.add(new ProfileView(username), "PROFILE");

        centerPanel.add(mainContent, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void addSidebarButton(JPanel container, String viewKey, String label, GridBagConstraints gbc, int gridY) {
        gbc.gridy = gridY;
        SidebarButton btn = new SidebarButton(label);
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                switchView(viewKey, btn);
            }
        });
        container.add(btn, gbc);
        navigationButtons.put(viewKey, btn);
    }

    public void switchView(String viewKey, SidebarButton activeBtn) {
        if (currentActiveButton != null) {
            currentActiveButton.setActive(false);
        }
        if (activeBtn != null) {
            activeBtn.setActive(true);
            currentActiveButton = activeBtn;
        }

        // Set title text
        if (viewKey.equals("DASHBOARD")) lblViewTitle.setText("Dashboard Overview");
        else if (viewKey.equals("ENTITIES")) lblViewTitle.setText("Enterprise Data Management");
        else if (viewKey.equals("MAPPING")) lblViewTitle.setText("Knowledge Relationship Mapping");
        else if (viewKey.equals("SEARCH")) lblViewTitle.setText("Intelligent Search engine");
        else if (viewKey.equals("EXPERTISE")) lblViewTitle.setText("Expertise & Asset Discovery");
        else if (viewKey.equals("GRAPH")) lblViewTitle.setText("Interactive Knowledge Network Graph");
        else if (viewKey.equals("REPORTS")) lblViewTitle.setText("Analytics & Summary Reports");
        else if (viewKey.equals("PROFILE")) lblViewTitle.setText("My Profile Settings");

        cardLayout.show(mainContent, viewKey);
        animateViewTransition();
        
        // If switching to Graph View, Dashboard, or search, refresh them to load latest entities
        Component currentComp = getVisibleCard();
        if (currentComp instanceof DashboardView) {
            ((DashboardView) currentComp).refreshData();
        } else if (currentComp instanceof EntityManagementView) {
            ((EntityManagementView) currentComp).refreshAllTables();
        } else if (currentComp instanceof MappingView) {
            ((MappingView) currentComp).refreshMappingPanel();
        } else if (currentComp instanceof GraphVisualizerView) {
            ((GraphVisualizerView) currentComp).refreshGraphData();
        } else if (currentComp instanceof ReportsView) {
            ((ReportsView) currentComp).refreshReports();
        } else if (currentComp instanceof SearchView) {
            ((SearchView) currentComp).refreshSearchData();
        } else if (currentComp instanceof ExpertiseDiscoveryView) {
            ((ExpertiseDiscoveryView) currentComp).refreshDiscoveryPanel();
        }
    }


    private void animateViewTransition() {
        if (transitionTimer != null && transitionTimer.isRunning()) transitionTimer.stop();
        transitionAlpha = 0.82f;
        mainContent.setVisible(true);
        transitionTimer = new Timer(16, e -> {
            transitionAlpha -= 0.055f;
            if (transitionAlpha <= 0f) { transitionAlpha = 0f; transitionTimer.stop(); }
            mainContent.repaint();
        });
        transitionTimer.start();
    }

    private Component getVisibleCard() {
        for (Component comp : mainContent.getComponents()) {
            if (comp.isVisible()) {
                return comp;
            }
        }
        return null;
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out?",
            "Logout Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginView login = new LoginView();
                login.setVisible(true);
            });
        }
    }

    /**
     * Helper subclass for Sidebar Navigation buttons.
     */
    private static class SidebarButton extends JPanel {
        private static final long serialVersionUID = 1L;
        private String label;
        private boolean isActive = false;
        private boolean isHovered = false;

        public SidebarButton(String label) {
            this.label = label;
            setPreferredSize(new Dimension(0, 44));
            setOpaque(false);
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
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.isActive = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            DarkTheme.applyQualityHints(g2);

            int w = getWidth();
            int h = getHeight();

            // Background highlight if hovered or active
            if (isActive) {
                g2.setColor(new Color(124, 58, 237, 30)); // 12% opacity purple
                g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
                
                // Left active vertical strip
                g2.setColor(DarkTheme.ACCENT_CYAN);
                g2.fillRect(0, 8, 4, h - 16);
            } else if (isHovered) {
                g2.setColor(new Color(255, 255, 255, 10)); // 4% opacity white
                g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            }

            // Draw text
            g2.setFont(isActive ? DarkTheme.FONT_SUBTITLE : DarkTheme.FONT_BODY);
            g2.setColor(isActive ? DarkTheme.ACCENT_CYAN : (isHovered ? DarkTheme.TEXT_PRIMARY : DarkTheme.TEXT_SECONDARY));
            
            FontMetrics fm = g2.getFontMetrics();
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(label, 20, y);
        }
    }
}
