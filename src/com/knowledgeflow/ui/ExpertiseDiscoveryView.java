package com.knowledgeflow.ui;

import com.knowledgeflow.data.*;
import com.knowledgeflow.model.Entity;
import com.knowledgeflow.ui.components.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class ExpertiseDiscoveryView extends JPanel {
    private static final long serialVersionUID = 1L;

    private JComboBox<EntityComboItem> cmbStartNode;
    private JComboBox<EntityComboItem> cmbEndNode;
    private JComboBox<String> cmbAlgo;
    private JSpinner spinDepth;
    private JTextArea txtSteps;
    private JTextArea txtPathResult;
    private RoundedButton btnRunTraversal;
    private RoundedButton btnFindPath;

    public ExpertiseDiscoveryView() {
        setBackground(DarkTheme.BG_MAIN);
        setLayout(new BorderLayout(0, 20));
        initLayout();
        refreshDiscoveryPanel();
    }

    private void initLayout() {
        // --- 1. Top Panel: Parameter Settings Card ---
        RoundedPanel settingsCard = new RoundedPanel(16);
        settingsCard.setLayout(new GridBagLayout());
        settingsCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx = 0;
        g.insets = new Insets(0, 0, 10, 0);

        int y = 0;

        JLabel title = new JLabel("Expertise Discovery & Traversal Settings");
        title.setFont(DarkTheme.FONT_SUBTITLE);
        title.setForeground(DarkTheme.TEXT_PRIMARY);
        g.gridy = y++;
        settingsCard.add(title, g);

        // Inputs row
        JPanel inputsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        inputsPanel.setOpaque(false);

        // Start Node
        JPanel p1 = new JPanel(new BorderLayout(0, 4));
        p1.setOpaque(false);
        p1.add(createFieldLabel("Starting Entity"), BorderLayout.NORTH);
        cmbStartNode = new JComboBox<>();
        cmbStartNode.setBackground(DarkTheme.BG_INPUT);
        cmbStartNode.setForeground(DarkTheme.TEXT_PRIMARY);
        cmbStartNode.setFont(DarkTheme.FONT_BODY);
        p1.add(cmbStartNode, BorderLayout.CENTER);

        // End Node
        JPanel p2 = new JPanel(new BorderLayout(0, 4));
        p2.setOpaque(false);
        p2.add(createFieldLabel("Target Entity (Optional)"), BorderLayout.NORTH);
        cmbEndNode = new JComboBox<>();
        cmbEndNode.setBackground(DarkTheme.BG_INPUT);
        cmbEndNode.setForeground(DarkTheme.TEXT_PRIMARY);
        cmbEndNode.setFont(DarkTheme.FONT_BODY);
        p2.add(cmbEndNode, BorderLayout.CENTER);

        // Algorithm Selection
        JPanel p3 = new JPanel(new BorderLayout(0, 4));
        p3.setOpaque(false);
        p3.add(createFieldLabel("Graph Algorithm"), BorderLayout.NORTH);
        cmbAlgo = new JComboBox<>(new String[]{"Breadth-First Search (BFS)", "Depth-First Search (DFS)"});
        cmbAlgo.setBackground(DarkTheme.BG_INPUT);
        cmbAlgo.setForeground(DarkTheme.TEXT_PRIMARY);
        cmbAlgo.setFont(DarkTheme.FONT_BODY);
        p3.add(cmbAlgo, BorderLayout.CENTER);

        // Max Search Depth (for path discovery)
        JPanel p4 = new JPanel(new BorderLayout(0, 4));
        p4.setOpaque(false);
        p4.add(createFieldLabel("DFS Depth Limit"), BorderLayout.NORTH);
        spinDepth = new JSpinner(new SpinnerNumberModel(4, 1, 10, 1));
        spinDepth.setBackground(DarkTheme.BG_INPUT);
        spinDepth.getEditor().getComponent(0).setBackground(DarkTheme.BG_INPUT);
        spinDepth.getEditor().getComponent(0).setForeground(DarkTheme.TEXT_PRIMARY);
        spinDepth.setFont(DarkTheme.FONT_BODY);
        p4.add(spinDepth, BorderLayout.CENTER);

        inputsPanel.add(p1);
        inputsPanel.add(p2);
        inputsPanel.add(p3);
        inputsPanel.add(p4);

        g.gridy = y++;
        g.insets = new Insets(10, 0, 15, 0);
        settingsCard.add(inputsPanel, g);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        btnRunTraversal = new RoundedButton("Run Traversal", DarkTheme.ACCENT_PURPLE);
        btnRunTraversal.setPreferredSize(new Dimension(150, 38));
        btnRunTraversal.addActionListener(e -> runTraversal());

        btnFindPath = new RoundedButton("Find Connection Paths", DarkTheme.ACCENT_CYAN);
        btnFindPath.setTextColor(DarkTheme.BG_SIDEBAR);
        btnFindPath.setPreferredSize(new Dimension(180, 38));
        btnFindPath.addActionListener(e -> findPaths());

        btnPanel.add(btnFindPath);
        btnPanel.add(btnRunTraversal);

        g.gridy = y++;
        g.insets = new Insets(0, 0, 0, 0);
        settingsCard.add(btnPanel, g);

        add(settingsCard, BorderLayout.NORTH);

        // --- 2. Bottom Panel: Output Display Card ---
        JPanel resultsGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        resultsGrid.setOpaque(false);

        // Traversal Trace Logs
        RoundedPanel traceCard = new RoundedPanel(16);
        traceCard.setLayout(new BorderLayout(0, 10));
        traceCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel lblTrace = new JLabel("Graph Node Traversal Logs");
        lblTrace.setFont(DarkTheme.FONT_SUBTITLE);
        lblTrace.setForeground(DarkTheme.TEXT_PRIMARY);
        traceCard.add(lblTrace, BorderLayout.NORTH);

        txtSteps = new JTextArea();
        txtSteps.setBackground(DarkTheme.BG_INPUT);
        txtSteps.setForeground(DarkTheme.TEXT_PRIMARY);
        txtSteps.setCaretColor(DarkTheme.TEXT_PRIMARY);
        txtSteps.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtSteps.setEditable(false);
        txtSteps.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.BORDER, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        ModernScrollPane scrollTrace = new ModernScrollPane(txtSteps);
        scrollTrace.setBorder(null);
        traceCard.add(scrollTrace, BorderLayout.CENTER);

        resultsGrid.add(traceCard);

        // Path Discovery output
        RoundedPanel pathCard = new RoundedPanel(16);
        pathCard.setLayout(new BorderLayout(0, 10));
        pathCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblPath = new JLabel("Expertise Discovery Paths");
        lblPath.setFont(DarkTheme.FONT_SUBTITLE);
        lblPath.setForeground(DarkTheme.TEXT_PRIMARY);
        pathCard.add(lblPath, BorderLayout.NORTH);

        txtPathResult = new JTextArea();
        txtPathResult.setBackground(DarkTheme.BG_INPUT);
        txtPathResult.setForeground(DarkTheme.TEXT_PRIMARY);
        txtPathResult.setCaretColor(DarkTheme.TEXT_PRIMARY);
        txtPathResult.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtPathResult.setEditable(false);
        txtPathResult.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.BORDER, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        ModernScrollPane scrollPath = new ModernScrollPane(txtPathResult);
        scrollPath.setBorder(null);
        pathCard.add(scrollPath, BorderLayout.CENTER);

        resultsGrid.add(pathCard);

        add(resultsGrid, BorderLayout.CENTER);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(DarkTheme.FONT_SMALL);
        label.setForeground(DarkTheme.TEXT_SECONDARY);
        return label;
    }

    public void refreshDiscoveryPanel() {
        KnowledgeBase kb = KnowledgeBase.getInstance();
        
        cmbStartNode.removeAllItems();
        cmbEndNode.removeAllItems();

        List<Entity> list = new ArrayList<>(kb.getEntities().values());
        list.sort(Comparator.comparing(Entity::getId));

        for (Entity e : list) {
            EntityComboItem item = new EntityComboItem(e);
            cmbStartNode.addItem(item);
            cmbEndNode.addItem(item);
        }
        
        if (cmbEndNode.getItemCount() > 1) {
            cmbEndNode.setSelectedIndex(1);
        }
    }

    private void runTraversal() {
        EntityComboItem startItem = (EntityComboItem) cmbStartNode.getSelectedItem();
        if (startItem == null) return;
        
        String startId = startItem.entity.getId();
        boolean isBfs = cmbAlgo.getSelectedItem().toString().startsWith("Breadth");

        txtSteps.setText("Initializing traversal...\n");
        txtSteps.append("Algorithm: " + (isBfs ? "BFS" : "DFS") + "\n");
        txtSteps.append("Start Node: [" + startId + "] " + startItem.entity.getName() + " (" + startItem.entity.getType() + ")\n");
        txtSteps.append("=========================================\n\n");

        Graph graph = KnowledgeBase.getInstance().getGraph();
        Map<String, Entity> entities = KnowledgeBase.getInstance().getEntities();
        
        List<String> visitedOrder;
        if (isBfs) {
            visitedOrder = graph.bfsTraversal(startId);
        } else {
            visitedOrder = graph.dfsTraversal(startId);
        }

        int step = 1;
        for (String id : visitedOrder) {
            Entity entity = entities.get(id);
            if (entity != null) {
                txtSteps.append(String.format("Step %2d: [%-7s] %-20s (Type: %s)\n", 
                                              step++, entity.getId(), entity.getName(), entity.getType()));
                
                // Show neighbors list
                List<Edge> neighbors = graph.getEdges(id);
                if (!neighbors.isEmpty()) {
                    txtSteps.append("        Connections: ");
                    StringBuilder sb = new StringBuilder();
                    for (Edge edge : neighbors) {
                        sb.append(edge.getTargetId()).append(" (").append(edge.getRelationshipType()).append("), ");
                    }
                    // Remove last comma
                    if (sb.length() > 2) sb.setLength(sb.length() - 2);
                    txtSteps.append(sb.toString());
                    txtSteps.append("\n");
                }
                txtSteps.append("-------------------------------------------------\n");
            }
        }
        
        txtSteps.append("\nTraversal complete. Total nodes discovered: " + visitedOrder.size());
    }

    private void findPaths() {
        EntityComboItem startItem = (EntityComboItem) cmbStartNode.getSelectedItem();
        EntityComboItem endItem = (EntityComboItem) cmbEndNode.getSelectedItem();
        
        if (startItem == null || endItem == null) return;

        String startId = startItem.entity.getId();
        String endId = endItem.entity.getId();

        if (startId.equals(endId)) {
            txtPathResult.setText("Starting entity and target entity are the same.");
            return;
        }

        txtPathResult.setText("Calculating paths from [" + startId + "] to [" + endId + "]...\n");
        txtPathResult.append("==================================================\n\n");

        KnowledgeBase kb = KnowledgeBase.getInstance();
        Graph graph = kb.getGraph();
        Map<String, Entity> entities = kb.getEntities();

        // 1. Shortest Path (BFS)
        List<String> shortestPath = graph.getShortestPath(startId, endId);
        txtPathResult.append("### Shortest Connection Path (via BFS):\n");
        if (shortestPath.isEmpty()) {
            txtPathResult.append("NO CONNECTION PATH FOUND.\n\n");
        } else {
            txtPathResult.append("Length: " + (shortestPath.size() - 1) + " hops\n");
            for (int i = 0; i < shortestPath.size(); i++) {
                String nodeVal = shortestPath.get(i);
                Entity ent = entities.get(nodeVal);
                String name = ent != null ? ent.getName() : "Unknown";
                String type = ent != null ? ent.getType() : "Unknown";
                
                txtPathResult.append(String.format("  [%s] %s (%s)", nodeVal, name, type));
                if (i < shortestPath.size() - 1) {
                    // Try to find the relationship text
                    String relText = "connected to";
                    for (Edge edge : graph.getEdges(nodeVal)) {
                        if (edge.getTargetId().equals(shortestPath.get(i+1))) {
                            relText = edge.getRelationshipType();
                            break;
                        }
                    }
                    txtPathResult.append("\n      --(" + relText + ")-->\n");
                }
            }
            txtPathResult.append("\n\n");
        }

        // 2. All Paths (DFS with Depth Limit)
        int depthLimit = (int) spinDepth.getValue();
        txtPathResult.append(String.format("### All Simple Paths (via DFS, Limit: %d):\n", depthLimit));
        
        List<List<String>> allPaths = graph.getAllPaths(startId, endId, depthLimit);
        if (allPaths.isEmpty()) {
            txtPathResult.append("NO SIMPLE PATHS FOUND WITHIN DEPTH LIMIT.\n");
        } else {
            txtPathResult.append("Total paths discovered: " + allPaths.size() + "\n\n");
            int pathIdx = 1;
            for (List<String> path : allPaths) {
                txtPathResult.append("Path " + pathIdx++ + ": ");
                for (int i = 0; i < path.size(); i++) {
                    txtPathResult.append(path.get(i));
                    if (i < path.size() - 1) {
                        txtPathResult.append(" -> ");
                    }
                }
                txtPathResult.append("\n");
            }
        }
    }

    private static class EntityComboItem {
        Entity entity;

        public EntityComboItem(Entity entity) {
            this.entity = entity;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s (%s)", entity.getId(), entity.getName(), entity.getType());
        }
    }
}
