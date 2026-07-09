package com.knowledgeflow.ui;

import com.knowledgeflow.data.KnowledgeBase;
import com.knowledgeflow.model.*;
import com.knowledgeflow.ui.components.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DashboardView extends JPanel {
    private static final long serialVersionUID = 1L;

    private MainFrame mainFrame;
    private JLabel lblEmpCount;
    private JLabel lblSkillCount;
    private JLabel lblProjCount;
    private JLabel lblDocCount;
    
    private JLabel lblGraphNodes;
    private JLabel lblGraphEdges;
    private JLabel lblGraphDensity;
    
    private DefaultTableModel recentModel;
    private ModernTable recentTable;

    public DashboardView(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(DarkTheme.BG_MAIN);
        setLayout(new BorderLayout(0, 24));
        initLayout();
        refreshData();
    }

    private void initLayout() {
        // --- 1. Top Stat Cards ---
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setOpaque(false);

        lblEmpCount = new JLabel("0", JLabel.CENTER);
        lblSkillCount = new JLabel("0", JLabel.CENTER);
        lblProjCount = new JLabel("0", JLabel.CENTER);
        lblDocCount = new JLabel("0", JLabel.CENTER);

        statsPanel.add(createStatCard("Employees", lblEmpCount, DarkTheme.ACCENT_BLUE));
        statsPanel.add(createStatCard("Skills & Tech", lblSkillCount, DarkTheme.ACCENT_GREEN));
        statsPanel.add(createStatCard("Projects", lblProjCount, DarkTheme.ACCENT_ORANGE));
        statsPanel.add(createStatCard("Documents", lblDocCount, DarkTheme.ACCENT_CYAN));

        add(statsPanel, BorderLayout.NORTH);

        // --- 2. Center Grid (Recent Items + Graph Stats) ---
        JPanel gridPanel = new JPanel(new GridLayout(1, 2, 24, 0));
        gridPanel.setOpaque(false);

        // Left Panel: Recent Items Card
        RoundedPanel cardRecent = new RoundedPanel(20);
        cardRecent.setLayout(new BorderLayout(0, 15));
        cardRecent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblRecentTitle = new JLabel("Recent Entities Added");
        lblRecentTitle.setFont(DarkTheme.FONT_SUBTITLE);
        lblRecentTitle.setForeground(DarkTheme.TEXT_PRIMARY);
        cardRecent.add(lblRecentTitle, BorderLayout.NORTH);

        recentModel = new DefaultTableModel(new String[]{"ID", "Name", "Type"}, 0);
        recentTable = new ModernTable(recentModel);
        
        ModernScrollPane scrollRecent = new ModernScrollPane(recentTable);
        scrollRecent.setBorder(null);
        cardRecent.add(scrollRecent, BorderLayout.CENTER);

        gridPanel.add(cardRecent);

        // Right Panel: Graph Health & Quick Navigation
        RoundedPanel cardGraphStats = new RoundedPanel(20);
        cardGraphStats.setLayout(new GridBagLayout());
        cardGraphStats.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;

        // Title
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 15, 0);
        JLabel lblGraphTitle = new JLabel("Knowledge Graph Network Health");
        lblGraphTitle.setFont(DarkTheme.FONT_SUBTITLE);
        lblGraphTitle.setForeground(DarkTheme.TEXT_PRIMARY);
        cardGraphStats.add(lblGraphTitle, gbc);

        // Grid of Stats
        JPanel statsGrid = new JPanel(new GridLayout(3, 2, 10, 15));
        statsGrid.setOpaque(false);

        statsGrid.add(createGridLabel("Vertices (Nodes):", DarkTheme.TEXT_SECONDARY));
        lblGraphNodes = createGridLabel("0", DarkTheme.TEXT_PRIMARY);
        statsGrid.add(lblGraphNodes);

        statsGrid.add(createGridLabel("Edges (Connections):", DarkTheme.TEXT_SECONDARY));
        lblGraphEdges = createGridLabel("0", DarkTheme.TEXT_PRIMARY);
        statsGrid.add(lblGraphEdges);

        statsGrid.add(createGridLabel("Graph Connectivity:", DarkTheme.TEXT_SECONDARY));
        lblGraphDensity = createGridLabel("0.0%", DarkTheme.TEXT_PRIMARY);
        statsGrid.add(lblGraphDensity);

        gbc.gridy = 1;
        gbc.weighty = 0.5;
        cardGraphStats.add(statsGrid, gbc);

        // Quick Navigation Buttons
        gbc.gridy = 2;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(20, 0, 0, 0);
        JLabel lblQuickActions = new JLabel("Quick Navigation Actions");
        lblQuickActions.setFont(DarkTheme.FONT_SUBTITLE);
        lblQuickActions.setForeground(DarkTheme.TEXT_PRIMARY);
        cardGraphStats.add(lblQuickActions, gbc);

        JPanel actionPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        actionPanel.setOpaque(false);

        RoundedButton btnSearch = new RoundedButton("Intelligent Search", DarkTheme.ACCENT_PURPLE);
        btnSearch.addActionListener(e -> mainFrame.switchView("SEARCH", null));
        
        RoundedButton btnGraph = new RoundedButton("Graph Visualization", DarkTheme.ACCENT_CYAN);
        btnGraph.setTextColor(DarkTheme.BG_SIDEBAR); // Make it dark text on neon cyan
        btnGraph.addActionListener(e -> mainFrame.switchView("GRAPH", null));

        actionPanel.add(btnSearch);
        actionPanel.add(btnGraph);

        gbc.gridy = 3;
        gbc.insets = new Insets(10, 0, 0, 0);
        cardGraphStats.add(actionPanel, gbc);

        gridPanel.add(cardGraphStats);

        add(gridPanel, BorderLayout.CENTER);
    }

    private RoundedPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        RoundedPanel card = new RoundedPanel(20);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(DarkTheme.FONT_BODY);
        lblTitle.setForeground(DarkTheme.TEXT_SECONDARY);
        card.add(lblTitle, BorderLayout.NORTH);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(accentColor);
        card.add(valueLabel, BorderLayout.CENTER);

        // A tiny bar at the bottom with accent color
        JPanel bottomBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(accentColor);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
            }
        };
        bottomBar.setPreferredSize(new Dimension(0, 4));
        bottomBar.setOpaque(false);
        card.add(bottomBar, BorderLayout.SOUTH);

        return card;
    }

    private void animateCount(JLabel label, int target) {
        int start; try { start = Integer.parseInt(label.getText()); } catch (Exception ex) { start = 0; }
        final int from = start; final long started = System.currentTimeMillis();
        javax.swing.Timer timer = new javax.swing.Timer(16, null);
        timer.addActionListener(e -> { double t = Math.min(1.0, (System.currentTimeMillis()-started)/420.0); double eased = 1-Math.pow(1-t,3); label.setText(String.valueOf((int)Math.round(from+(target-from)*eased))); if(t>=1) timer.stop(); });
        timer.start();
    }

    private JLabel createGridLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(DarkTheme.FONT_BODY);
        label.setForeground(color);
        return label;
    }

    public void refreshData() {
        KnowledgeBase kb = KnowledgeBase.getInstance();
        
        // Count entities by type
        int emps = 0, skills = 0, projs = 0, docs = 0;
        for (Entity e : kb.getEntities().values()) {
            if (e instanceof Employee) emps++;
            else if (e instanceof Skill) skills++;
            else if (e instanceof Project) projs++;
            else if (e instanceof Document) docs++;
        }

        animateCount(lblEmpCount, emps);
        animateCount(lblSkillCount, skills);
        animateCount(lblProjCount, projs);
        animateCount(lblDocCount, docs);

        // Graph stats
        int vCount = kb.getGraph().getVertices().size();
        int eCount = 0;
        for (String v : kb.getGraph().getVertices()) {
            eCount += kb.getGraph().getEdges(v).size();
        }
        // Since it's stored as bidirectional edges, divide by 2
        eCount = eCount / 2;

        lblGraphNodes.setText(String.valueOf(vCount));
        lblGraphEdges.setText(String.valueOf(eCount));

        // Density = 2 * |E| / (|V| * (|V| - 1))
        double density = 0.0;
        if (vCount > 1) {
            density = (2.0 * eCount) / (vCount * (vCount - 1.0)) * 100.0;
        }
        lblGraphDensity.setText(String.format(Locale.US, "%.2f%%", density));

        // Recent items table (grab last 5 from values)
        recentModel.setRowCount(0);
        List<Entity> allEntities = new ArrayList<>(kb.getEntities().values());
        // Sort by ID reversed to show latest first
        allEntities.sort((a, b) -> b.getId().compareTo(a.getId()));
        
        int limit = Math.min(6, allEntities.size());
        for (int i = 0; i < limit; i++) {
            Entity e = allEntities.get(i);
            recentModel.addRow(new Object[]{e.getId(), e.getName(), e.getType()});
        }
    }
}
