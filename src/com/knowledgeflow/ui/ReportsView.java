package com.knowledgeflow.ui;

import com.knowledgeflow.data.*;
import com.knowledgeflow.model.*;
import com.knowledgeflow.ui.components.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ReportsView extends JPanel {
    private static final long serialVersionUID = 1L;

    private DefaultTableModel modelSkills;
    private DefaultTableModel modelCollab;
    private DefaultTableModel modelProjects;
    private DefaultTableModel modelOrphans;

    public ReportsView() {
        setBackground(DarkTheme.BG_MAIN);
        setLayout(new GridLayout(2, 2, 24, 24));
        initLayout();
        refreshReports();
    }

    private void initLayout() {
        // 1. Top Skills Panel
        add(createReportCard("Top Skills (Held by most employees)", 
                             new String[]{"Skill ID", "Skill Name", "Count"}, 
                             modelSkills = new DefaultTableModel(new String[]{"Skill ID", "Skill Name", "Count"}, 0)));

        // 2. Collaborative Employees
        add(createReportCard("Most Connected Employees (Roles + Tech)", 
                             new String[]{"Employee ID", "Name", "Total Links"}, 
                             modelCollab = new DefaultTableModel(new String[]{"Employee ID", "Name", "Total Links"}, 0)));

        // 3. Project Headcount
        add(createReportCard("Project Headcount (Staff Size)", 
                             new String[]{"Project ID", "Project Name", "Staff Count"}, 
                             modelProjects = new DefaultTableModel(new String[]{"Project ID", "Project Name", "Staff Count"}, 0)));

        // 4. Orphan Documents
        add(createReportCard("Orphan Documents (Needs Review)", 
                             new String[]{"Doc ID", "Title", "File Format"}, 
                             modelOrphans = new DefaultTableModel(new String[]{"Doc ID", "Title", "File Format"}, 0)));
    }

    private RoundedPanel createReportCard(String title, String[] headers, DefaultTableModel model) {
        RoundedPanel card = new RoundedPanel(16);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(DarkTheme.FONT_SUBTITLE);
        lblTitle.setForeground(DarkTheme.TEXT_PRIMARY);
        card.add(lblTitle, BorderLayout.NORTH);

        ModernTable table = new ModernTable(model);
        ModernScrollPane scrollPane = new ModernScrollPane(table);
        scrollPane.setBorder(null);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    public void refreshReports() {
        KnowledgeBase kb = KnowledgeBase.getInstance();
        Graph graph = kb.getGraph();
        Map<String, Entity> entities = kb.getEntities();

        // --- 1. Top Skills ---
        modelSkills.setRowCount(0);
        Map<String, Integer> skillCounts = new HashMap<>();
        for (Entity e : entities.values()) {
            if (e instanceof Skill) {
                skillCounts.put(e.getId(), 0);
            }
        }
        for (Entity e : entities.values()) {
            if (e instanceof Employee) {
                for (Edge edge : graph.getEdges(e.getId())) {
                    if (edge.getRelationshipType().equals("HAS_SKILL")) {
                        skillCounts.put(edge.getTargetId(), skillCounts.getOrDefault(edge.getTargetId(), 0) + 1);
                    }
                }
            }
        }
        List<Map.Entry<String, Integer>> sortedSkills = new ArrayList<>(skillCounts.entrySet());
        sortedSkills.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        int count = 0;
        for (Map.Entry<String, Integer> entry : sortedSkills) {
            if (count++ >= 5) break;
            Entity sk = entities.get(entry.getKey());
            if (sk != null) {
                modelSkills.addRow(new Object[]{sk.getId(), sk.getName(), entry.getValue()});
            }
        }

        // --- 2. Collaborative Employees ---
        modelCollab.setRowCount(0);
        Map<String, Integer> collabCounts = new HashMap<>();
        for (Entity e : entities.values()) {
            if (e instanceof Employee) {
                collabCounts.put(e.getId(), graph.getEdges(e.getId()).size());
            }
        }
        List<Map.Entry<String, Integer>> sortedCollab = new ArrayList<>(collabCounts.entrySet());
        sortedCollab.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        count = 0;
        for (Map.Entry<String, Integer> entry : sortedCollab) {
            if (count++ >= 5) break;
            Entity emp = entities.get(entry.getKey());
            if (emp != null) {
                modelCollab.addRow(new Object[]{emp.getId(), emp.getName(), entry.getValue()});
            }
        }

        // --- 3. Project Headcount ---
        modelProjects.setRowCount(0);
        Map<String, Integer> projHeadcount = new HashMap<>();
        for (Entity e : entities.values()) {
            if (e instanceof Project) {
                projHeadcount.put(e.getId(), 0);
            }
        }
        for (Entity e : entities.values()) {
            if (e instanceof Employee) {
                for (Edge edge : graph.getEdges(e.getId())) {
                    if (edge.getRelationshipType().equals("MEMBER_OF")) {
                        projHeadcount.put(edge.getTargetId(), projHeadcount.getOrDefault(edge.getTargetId(), 0) + 1);
                    }
                }
            }
        }
        List<Map.Entry<String, Integer>> sortedProjects = new ArrayList<>(projHeadcount.entrySet());
        sortedProjects.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        count = 0;
        for (Map.Entry<String, Integer> entry : sortedProjects) {
            if (count++ >= 5) break;
            Entity pr = entities.get(entry.getKey());
            if (pr != null) {
                modelProjects.addRow(new Object[]{pr.getId(), pr.getName(), entry.getValue()});
            }
        }

        // --- 4. Orphan Documents ---
        modelOrphans.setRowCount(0);
        for (Entity e : entities.values()) {
            if (e instanceof Document) {
                // If this document has NO edges, it is an orphan
                List<Edge> edges = graph.getEdges(e.getId());
                if (edges.isEmpty()) {
                    Document doc = (Document) e;
                    modelOrphans.addRow(new Object[]{doc.getId(), doc.getName(), doc.getFileType()});
                }
            }
        }
    }
}
