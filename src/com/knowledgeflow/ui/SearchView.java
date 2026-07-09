package com.knowledgeflow.ui;

import com.knowledgeflow.data.*;
import com.knowledgeflow.model.*;
import com.knowledgeflow.ui.components.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SearchView extends JPanel {
    private static final long serialVersionUID = 1L;

    private SearchField txtSearch;
    private JLabel lblName;
    private JLabel lblIdType;
    private JTextArea txtDescription;
    private JPanel customFieldsPanel;
    private DefaultTableModel connectedModel;
    private ModernTable connectedTable;
    private RoundedButton btnInspectSelected;
    
    private Entity currentlyInspectedEntity = null;

    public SearchView() {
        setBackground(DarkTheme.BG_MAIN);
        setLayout(new BorderLayout(0, 24));
        initLayout();
        showPlaceholderState();
    }

    private void initLayout() {
        // --- 1. Top Search Header ---
        RoundedPanel searchCard = new RoundedPanel(16);
        searchCard.setLayout(new BorderLayout(15, 0));
        searchCard.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblSearchIcon = new JLabel("Search Network: ");
        lblSearchIcon.setFont(DarkTheme.FONT_SUBTITLE);
        lblSearchIcon.setForeground(DarkTheme.TEXT_SECONDARY);

        txtSearch = new SearchField("Search names, IDs, departments, skills (e.g. Java, Cloud Migration)...");
        txtSearch.setOnSearchSelected(e -> {
            performSearch(e.getActionCommand());
        });

        searchCard.add(lblSearchIcon, BorderLayout.WEST);
        searchCard.add(txtSearch, BorderLayout.CENTER);
        add(searchCard, BorderLayout.NORTH);

        // --- 2. Lower Main Details Pane ---
        JPanel detailsPane = new JPanel(new GridLayout(1, 2, 24, 0));
        detailsPane.setOpaque(false);

        // Left Panel: Entity Detail Card
        RoundedPanel detailCard = new RoundedPanel(20);
        detailCard.setLayout(new BorderLayout(0, 15));
        detailCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 5));
        headerPanel.setOpaque(false);

        lblName = new JLabel("Search Knowledge Base");
        lblName.setFont(DarkTheme.FONT_TITLE);
        lblName.setForeground(DarkTheme.TEXT_PRIMARY);

        lblIdType = new JLabel("Enter a search term above to find skills, projects, and experts");
        lblIdType.setFont(DarkTheme.FONT_BODY);
        lblIdType.setForeground(DarkTheme.TEXT_SECONDARY);

        headerPanel.add(lblName, BorderLayout.NORTH);
        headerPanel.add(lblIdType, BorderLayout.CENTER);
        detailCard.add(headerPanel, BorderLayout.NORTH);

        // Description/Bio Text Box
        txtDescription = new JTextArea();
        txtDescription.setBackground(DarkTheme.BG_CARD);
        txtDescription.setForeground(DarkTheme.TEXT_PRIMARY);
        txtDescription.setFont(DarkTheme.FONT_BODY);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setEditable(false);
        txtDescription.setBorder(null);

        // Custom Attributes Form
        customFieldsPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        customFieldsPanel.setOpaque(false);

        JPanel bioAndCustomWrapper = new JPanel(new BorderLayout(0, 15));
        bioAndCustomWrapper.setOpaque(false);
        bioAndCustomWrapper.add(txtDescription, BorderLayout.CENTER);
        bioAndCustomWrapper.add(customFieldsPanel, BorderLayout.SOUTH);

        detailCard.add(bioAndCustomWrapper, BorderLayout.CENTER);

        detailsPane.add(detailCard);

        // Right Panel: Connections List
        RoundedPanel relationsCard = new RoundedPanel(20);
        relationsCard.setLayout(new BorderLayout(0, 15));
        relationsCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel relHeader = new JPanel(new BorderLayout());
        relHeader.setOpaque(false);

        JLabel lblRelTitle = new JLabel("Direct Knowledge Connections (1-Hop)");
        lblRelTitle.setFont(DarkTheme.FONT_SUBTITLE);
        lblRelTitle.setForeground(DarkTheme.TEXT_PRIMARY);
        relHeader.add(lblRelTitle, BorderLayout.WEST);

        btnInspectSelected = new RoundedButton("Inspect Connection", DarkTheme.ACCENT_PURPLE);
        btnInspectSelected.setPreferredSize(new Dimension(160, 32));
        btnInspectSelected.setEnabled(false);
        btnInspectSelected.addActionListener(e -> inspectSelectedRelation());
        relHeader.add(btnInspectSelected, BorderLayout.EAST);

        relationsCard.add(relHeader, BorderLayout.NORTH);

        connectedModel = new DefaultTableModel(new String[]{"Connected ID", "Name", "Relationship", "Type"}, 0);
        connectedTable = new ModernTable(connectedModel);
        connectedTable.getSelectionModel().addListSelectionListener(e -> {
            btnInspectSelected.setEnabled(connectedTable.getSelectedRow() != -1);
        });

        ModernScrollPane scrollPane = new ModernScrollPane(connectedTable);
        scrollPane.setBorder(null);
        relationsCard.add(scrollPane, BorderLayout.CENTER);

        detailsPane.add(relationsCard);

        add(detailsPane, BorderLayout.CENTER);
    }

    public void refreshSearchData() {
        // Rebuild trie index in background and reset text fields
        KnowledgeBase.getInstance().rebuildTrie();
        if (currentlyInspectedEntity != null) {
            // Re-search to sync any changes
            Entity updated = KnowledgeBase.getInstance().getEntities().get(currentlyInspectedEntity.getId());
            if (updated != null) {
                displayEntityDetails(updated);
            } else {
                showPlaceholderState();
            }
        }
    }

    private void performSearch(String searchString) {
        if (searchString == null || searchString.trim().isEmpty()) {
            showPlaceholderState();
            return;
        }

        KnowledgeBase kb = KnowledgeBase.getInstance();
        
        // 1. Try direct ID lookup
        Entity match = kb.getEntities().get(searchString.trim());
        if (match != null) {
            displayEntityDetails(match);
            return;
        }

        // 2. Try Name lookup (case-insensitive)
        for (Entity e : kb.getEntities().values()) {
            if (e.getName().equalsIgnoreCase(searchString.trim())) {
                displayEntityDetails(e);
                return;
            }
        }

        // 3. Fallback: Search prefix / matches and inspect first match
        List<String> suggestions = kb.getTrie().getSuggestions(searchString);
        if (!suggestions.isEmpty()) {
            String bestMatch = suggestions.get(0);
            for (Entity e : kb.getEntities().values()) {
                if (e.getName().equals(bestMatch) || e.getId().equals(bestMatch)) {
                    displayEntityDetails(e);
                    return;
                }
            }
        }

        // No matches found
        lblName.setText("No Results Found");
        lblIdType.setText("Could not find matching entity for \"" + searchString + "\"");
        txtDescription.setText("Try searching for Java, Bob Smith, Cloud Migration, or skills indexed in your database.");
        customFieldsPanel.removeAll();
        connectedModel.setRowCount(0);
        currentlyInspectedEntity = null;
        btnInspectSelected.setEnabled(false);
        revalidate();
        repaint();
    }

    private void displayEntityDetails(Entity entity) {
        currentlyInspectedEntity = entity;
        
        // Set basic details
        lblName.setText(entity.getName());
        lblIdType.setText(entity.getType() + "  |  ID: " + entity.getId());
        txtDescription.setText(entity.getDescription() != null && !entity.getDescription().isEmpty() 
                               ? entity.getDescription() : "No description provided.");
        
        // Set type specific highlights
        if (entity instanceof Employee) {
            lblName.setForeground(DarkTheme.ACCENT_BLUE);
        } else if (entity instanceof Skill) {
            lblName.setForeground(DarkTheme.ACCENT_GREEN);
        } else if (entity instanceof Project) {
            lblName.setForeground(DarkTheme.ACCENT_ORANGE);
        } else if (entity instanceof Document) {
            lblName.setForeground(DarkTheme.ACCENT_CYAN);
        }

        // Populate custom fields panel
        customFieldsPanel.removeAll();
        if (entity instanceof Employee) {
            Employee emp = (Employee) entity;
            addDetailRow("Email:", emp.getEmail());
            addDetailRow("Department:", emp.getDepartment());
            addDetailRow("Job Title:", emp.getRole());
        } else if (entity instanceof Skill) {
            Skill sk = (Skill) entity;
            addDetailRow("Category:", sk.getCategory());
            addDetailRow("Proficiency Level:", sk.getProficiencyLevel());
        } else if (entity instanceof Project) {
            Project pr = (Project) entity;
            addDetailRow("Start Date:", pr.getStartDate());
            addDetailRow("End Date:", pr.getEndDate());
            addDetailRow("Project Status:", pr.getStatus());
        } else if (entity instanceof Document) {
            Document doc = (Document) entity;
            addDetailRow("File Type:", doc.getFileType());
            addDetailRow("Resource Location:", doc.getUrlOrPath());
        }

        // Populate direct graph connections
        connectedModel.setRowCount(0);
        KnowledgeBase kb = KnowledgeBase.getInstance();
        List<Edge> edges = kb.getGraph().getEdges(entity.getId());
        
        for (Edge edge : edges) {
            Entity neighbor = kb.getEntities().get(edge.getTargetId());
            if (neighbor != null) {
                connectedModel.addRow(new Object[]{
                    neighbor.getId(),
                    neighbor.getName(),
                    edge.getRelationshipType(),
                    neighbor.getType()
                });
            }
        }

        btnInspectSelected.setEnabled(false);
        revalidate();
        repaint();
    }

    private void addDetailRow(String attribute, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        JLabel lblAttr = new JLabel(attribute);
        lblAttr.setFont(DarkTheme.FONT_SMALL);
        lblAttr.setForeground(DarkTheme.TEXT_SECONDARY);
        lblAttr.setPreferredSize(new Dimension(120, 0));

        JLabel lblVal = new JLabel(value);
        lblVal.setFont(DarkTheme.FONT_BODY);
        lblVal.setForeground(DarkTheme.TEXT_PRIMARY);

        row.add(lblAttr, BorderLayout.WEST);
        row.add(lblVal, BorderLayout.CENTER);
        customFieldsPanel.add(row);
    }

    private void inspectSelectedRelation() {
        int row = connectedTable.getSelectedRow();
        if (row == -1) return;
        
        String id = connectedModel.getValueAt(row, 0).toString();
        Entity entity = KnowledgeBase.getInstance().getEntities().get(id);
        if (entity != null) {
            txtSearch.setText(entity.getName());
            displayEntityDetails(entity);
        }
    }

    private void showPlaceholderState() {
        lblName.setText("Search Knowledge Base");
        lblName.setForeground(DarkTheme.TEXT_PRIMARY);
        lblIdType.setText("Select or search for any entity name or tag above to visualize its profile");
        txtDescription.setText("Search results will display key details, metadata fields, and list all outgoing/incoming links in the active Knowledge Graph structure.");
        customFieldsPanel.removeAll();
        connectedModel.setRowCount(0);
        currentlyInspectedEntity = null;
        btnInspectSelected.setEnabled(false);
        revalidate();
        repaint();
    }
}
