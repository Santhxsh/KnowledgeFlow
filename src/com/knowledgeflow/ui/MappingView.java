package com.knowledgeflow.ui;

import com.knowledgeflow.data.Edge;
import com.knowledgeflow.data.KnowledgeBase;
import com.knowledgeflow.model.Entity;
import com.knowledgeflow.ui.components.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MappingView extends JPanel {
    private static final long serialVersionUID = 1L;

    private JComboBox<EntityComboItem> cmbSource;
    private JComboBox<String> cmbRelType;
    private JComboBox<EntityComboItem> cmbTarget;
    private DefaultTableModel tableModel;
    private ModernTable relationTable;
    private RoundedButton btnConnect;
    private RoundedButton btnDisconnect;

    public MappingView() {
        setBackground(DarkTheme.BG_MAIN);
        setLayout(new BorderLayout(0, 20));
        initLayout();
        refreshMappingPanel();
    }

    private void initLayout() {
        // Left Column / Upper Section: Create Connection Panel
        RoundedPanel createCard = new RoundedPanel(16);
        createCard.setLayout(new GridBagLayout());
        createCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.gridx = 0;
        g.insets = new Insets(0, 0, 10, 0);

        int y = 0;

        JLabel title = new JLabel("Establish New Knowledge Link");
        title.setFont(DarkTheme.FONT_SUBTITLE);
        title.setForeground(DarkTheme.TEXT_PRIMARY);
        g.gridy = y++;
        createCard.add(title, g);

        // Grid of combo boxes
        JPanel comboPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        comboPanel.setOpaque(false);

        // Source Combo Box Wrapper
        JPanel sourceBox = new JPanel(new BorderLayout(0, 5));
        sourceBox.setOpaque(false);
        JLabel lblSrc = new JLabel("Source Entity");
        lblSrc.setFont(DarkTheme.FONT_SMALL);
        lblSrc.setForeground(DarkTheme.TEXT_SECONDARY);
        cmbSource = new JComboBox<>();
        cmbSource.setBackground(DarkTheme.BG_INPUT);
        cmbSource.setForeground(DarkTheme.TEXT_PRIMARY);
        cmbSource.setFont(DarkTheme.FONT_BODY);
        sourceBox.add(lblSrc, BorderLayout.NORTH);
        sourceBox.add(cmbSource, BorderLayout.CENTER);

        // Relationship Combo Box Wrapper
        JPanel relBox = new JPanel(new BorderLayout(0, 5));
        relBox.setOpaque(false);
        JLabel lblRel = new JLabel("Relationship Link");
        lblRel.setFont(DarkTheme.FONT_SMALL);
        lblRel.setForeground(DarkTheme.TEXT_SECONDARY);
        cmbRelType = new JComboBox<>(new String[]{"HAS_SKILL", "MEMBER_OF", "USES_TECH", "REFERS_TO"});
        cmbRelType.setBackground(DarkTheme.BG_INPUT);
        cmbRelType.setForeground(DarkTheme.TEXT_PRIMARY);
        cmbRelType.setFont(DarkTheme.FONT_BODY);
        relBox.add(lblRel, BorderLayout.NORTH);
        relBox.add(cmbRelType, BorderLayout.CENTER);

        // Target Combo Box Wrapper
        JPanel targetBox = new JPanel(new BorderLayout(0, 5));
        targetBox.setOpaque(false);
        JLabel lblTarget = new JLabel("Target Entity");
        lblTarget.setFont(DarkTheme.FONT_SMALL);
        lblTarget.setForeground(DarkTheme.TEXT_SECONDARY);
        cmbTarget = new JComboBox<>();
        cmbTarget.setBackground(DarkTheme.BG_INPUT);
        cmbTarget.setForeground(DarkTheme.TEXT_PRIMARY);
        cmbTarget.setFont(DarkTheme.FONT_BODY);
        targetBox.add(lblTarget, BorderLayout.NORTH);
        targetBox.add(cmbTarget, BorderLayout.CENTER);

        comboPanel.add(sourceBox);
        comboPanel.add(relBox);
        comboPanel.add(targetBox);

        g.gridy = y++;
        g.insets = new Insets(10, 0, 15, 0);
        createCard.add(comboPanel, g);

        // Button Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        btnConnect = new RoundedButton("Connect Entities", DarkTheme.ACCENT_PURPLE);
        btnConnect.setPreferredSize(new Dimension(180, 38));
        btnConnect.addActionListener(e -> establishConnection());

        btnPanel.add(btnConnect);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 0, 0);
        createCard.add(btnPanel, g);

        add(createCard, BorderLayout.NORTH);

        // Bottom Section: Table of current connections
        RoundedPanel tableCard = new RoundedPanel(16);
        tableCard.setLayout(new BorderLayout(0, 15));
        tableCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Active Knowledge Relationships Graph Edges");
        lblTableTitle.setFont(DarkTheme.FONT_SUBTITLE);
        lblTableTitle.setForeground(DarkTheme.TEXT_PRIMARY);
        tableHeader.add(lblTableTitle, BorderLayout.WEST);

        btnDisconnect = new RoundedButton("Delete Connection", DarkTheme.ACCENT_PINK);
        btnDisconnect.setPreferredSize(new Dimension(160, 34));
        btnDisconnect.setEnabled(false);
        btnDisconnect.addActionListener(e -> removeConnection());
        tableHeader.add(btnDisconnect, BorderLayout.EAST);

        tableCard.add(tableHeader, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Source ID", "Source Name", "Relationship Type", "Target ID", "Target Name"}, 0);
        relationTable = new ModernTable(tableModel);
        relationTable.getSelectionModel().addListSelectionListener(e -> {
            btnDisconnect.setEnabled(relationTable.getSelectedRow() != -1);
        });

        ModernScrollPane scrollPane = new ModernScrollPane(relationTable);
        scrollPane.setBorder(null);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshMappingPanel() {
        KnowledgeBase kb = KnowledgeBase.getInstance();
        Map<String, Entity> entities = kb.getEntities();

        // 1. Populate Dropdowns
        cmbSource.removeAllItems();
        cmbTarget.removeAllItems();

        List<Entity> list = new ArrayList<>(entities.values());
        list.sort(Comparator.comparing(Entity::getId));

        for (Entity e : list) {
            EntityComboItem item = new EntityComboItem(e);
            cmbSource.addItem(item);
            cmbTarget.addItem(item);
        }

        // 2. Populate Relationship Table
        tableModel.setRowCount(0);
        
        Set<Edge> uniqueEdges = new HashSet<>();
        for (String v : kb.getGraph().getVertices()) {
            for (Edge edge : kb.getGraph().getEdges(v)) {
                // Since our edges are bidirectional (e.g. A->B HAS_SKILL, and B->A SKILL_OF), 
                // we only show the forward direction in this table to prevent duplicates.
                if (edge.getRelationshipType().equals("HAS_SKILL") ||
                    edge.getRelationshipType().equals("MEMBER_OF") ||
                    edge.getRelationshipType().equals("USES_TECH") ||
                    edge.getRelationshipType().equals("REFERS_TO")) {
                    uniqueEdges.add(edge);
                }
            }
        }

        List<Edge> sortedEdges = new ArrayList<>(uniqueEdges);
        sortedEdges.sort(Comparator.comparing(Edge::getSourceId).thenComparing(Edge::getTargetId));

        for (Edge edge : sortedEdges) {
            Entity src = entities.get(edge.getSourceId());
            Entity target = entities.get(edge.getTargetId());
            
            String srcName = src != null ? src.getName() : "Unknown";
            String targetName = target != null ? target.getName() : "Unknown";

            tableModel.addRow(new Object[]{
                edge.getSourceId(),
                srcName,
                edge.getRelationshipType(),
                edge.getTargetId(),
                targetName
            });
        }
        
        btnDisconnect.setEnabled(false);
    }

    private void establishConnection() {
        EntityComboItem srcItem = (EntityComboItem) cmbSource.getSelectedItem();
        EntityComboItem targetItem = (EntityComboItem) cmbTarget.getSelectedItem();
        String rel = cmbRelType.getSelectedItem().toString();

        if (srcItem == null || targetItem == null) return;

        String srcId = srcItem.entity.getId();
        String targetId = targetItem.entity.getId();

        if (srcId.equals(targetId)) {
            JOptionPane.showMessageDialog(this, "Cannot connect an entity to itself.", "Mapping Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validation for meaningful relationships
        String srcType = srcItem.entity.getType();
        String targetType = targetItem.entity.getType();

        boolean isValid = false;
        if (rel.equals("HAS_SKILL") && srcType.equals("Employee") && targetType.equals("Skill")) isValid = true;
        else if (rel.equals("MEMBER_OF") && srcType.equals("Employee") && targetType.equals("Project")) isValid = true;
        else if (rel.equals("USES_TECH") && srcType.equals("Project") && targetType.equals("Skill")) isValid = true;
        else if (rel.equals("REFERS_TO") && srcType.equals("Project") && targetType.equals("Document")) isValid = true;

        if (!isValid) {
            String errorMsg = String.format("Invalid mapping: '%s' cannot have relationship '%s' to '%s'.\n" +
                                            "Allowed links:\n" +
                                            "- Employee --HAS_SKILL--> Skill\n" +
                                            "- Employee --MEMBER_OF--> Project\n" +
                                            "- Project --USES_TECH--> Skill\n" +
                                            "- Project --REFERS_TO--> Document", srcType, rel, targetType);
            JOptionPane.showMessageDialog(this, errorMsg, "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        KnowledgeBase.getInstance().addRelationship(srcId, targetId, rel);
        JOptionPane.showMessageDialog(this, "Knowledge connection added to graph!", "Success", JOptionPane.INFORMATION_MESSAGE);
        refreshMappingPanel();
    }

    private void removeConnection() {
        int row = relationTable.getSelectedRow();
        if (row == -1) return;

        String srcId = tableModel.getValueAt(row, 0).toString();
        String relType = tableModel.getValueAt(row, 2).toString();
        String targetId = tableModel.getValueAt(row, 3).toString();

        int confirm = JOptionPane.showConfirmDialog(this, String.format("Remove edge: %s --(%s)--> %s?", srcId, relType, targetId), 
                                                    "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            KnowledgeBase.getInstance().removeRelationship(srcId, targetId, relType);
            JOptionPane.showMessageDialog(this, "Connection removed from graph.", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshMappingPanel();
        }
    }

    // Helper wrapper for JComboBox display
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
