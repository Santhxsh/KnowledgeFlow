package com.knowledgeflow.ui;

import com.knowledgeflow.data.KnowledgeBase;
import com.knowledgeflow.model.*;
import com.knowledgeflow.ui.components.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class EntityManagementView extends JPanel {
    private static final long serialVersionUID = 1L;

    private JPanel cardContainer;
    private CardLayout cardLayout;
    
    // Tab header buttons
    private RoundedButton btnTabEmp;
    private RoundedButton btnTabSkill;
    private RoundedButton btnTabProj;
    private RoundedButton btnTabDoc;
    private RoundedButton currentActiveTab;

    // Sub-panels
    private EmployeePanel panelEmp;
    private SkillPanel panelSkill;
    private ProjectPanel panelProj;
    private DocumentPanel panelDoc;

    public EntityManagementView() {
        setBackground(DarkTheme.BG_MAIN);
        setLayout(new BorderLayout(0, 15));
        initLayout();
    }

    private void initLayout() {
        // --- 1. Custom Tab Navigation Top Bar ---
        JPanel tabHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        tabHeader.setOpaque(false);
        tabHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        btnTabEmp = new RoundedButton("Employees", DarkTheme.ACCENT_PURPLE);
        btnTabEmp.setPreferredSize(new Dimension(130, 38));
        btnTabEmp.addActionListener(e -> switchTab("EMPLOYEES", btnTabEmp));

        btnTabSkill = new RoundedButton("Skills & Tech", true);
        btnTabSkill.setPreferredSize(new Dimension(130, 38));
        btnTabSkill.addActionListener(e -> switchTab("SKILLS", btnTabSkill));

        btnTabProj = new RoundedButton("Projects", true);
        btnTabProj.setPreferredSize(new Dimension(130, 38));
        btnTabProj.addActionListener(e -> switchTab("PROJECTS", btnTabProj));

        btnTabDoc = new RoundedButton("Documents", true);
        btnTabDoc.setPreferredSize(new Dimension(130, 38));
        btnTabDoc.addActionListener(e -> switchTab("DOCUMENTS", btnTabDoc));

        tabHeader.add(btnTabEmp);
        tabHeader.add(btnTabSkill);
        tabHeader.add(btnTabProj);
        tabHeader.add(btnTabDoc);

        add(tabHeader, BorderLayout.NORTH);

        currentActiveTab = btnTabEmp;

        // --- 2. Card Layout container for actual panels ---
        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        cardContainer.setOpaque(false);

        panelEmp = new EmployeePanel();
        panelSkill = new SkillPanel();
        panelProj = new ProjectPanel();
        panelDoc = new DocumentPanel();

        cardContainer.add(panelEmp, "EMPLOYEES");
        cardContainer.add(panelSkill, "SKILLS");
        cardContainer.add(panelProj, "PROJECTS");
        cardContainer.add(panelDoc, "DOCUMENTS");

        add(cardContainer, BorderLayout.CENTER);
    }

    private void switchTab(String tabKey, RoundedButton clickedTab) {
        if (currentActiveTab == clickedTab) return;
        
        currentActiveTab.setBaseColor(new Color(0, 0, 0, 0));
        currentActiveTab.setForeground(DarkTheme.TEXT_PRIMARY);
        currentActiveTab.repaint();

        clickedTab.setBaseColor(DarkTheme.ACCENT_PURPLE);
        clickedTab.setForeground(DarkTheme.TEXT_PRIMARY);
        clickedTab.repaint();

        currentActiveTab = clickedTab;
        cardLayout.show(cardContainer, tabKey);
        
        // Refresh tables on switch
        refreshAllTables();
    }

    public void refreshAllTables() {
        panelEmp.loadTableData();
        panelSkill.loadTableData();
        panelProj.loadTableData();
        panelDoc.loadTableData();
    }

    // ==========================================
    // 1. EMPLOYEE MANAGEMENT SUBPANEL
    // ==========================================
    private static class EmployeePanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private DefaultTableModel model;
        private ModernTable table;
        private JTextField txtId, txtName, txtEmail, txtDept, txtRole;
        private JTextArea txtDesc;
        private RoundedButton btnSave, btnClear, btnDelete;
        private boolean isEditing = false;

        public EmployeePanel() {
            setOpaque(false);
            setLayout(new BorderLayout(15, 0));
            initSubLayout();
            loadTableData();
        }

        private void initSubLayout() {
            // Left Table Card
            RoundedPanel tableCard = new RoundedPanel(16);
            tableCard.setLayout(new BorderLayout());
            tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            model = new DefaultTableModel(new String[]{"ID", "Name", "Role", "Department"}, 0);
            table = new ModernTable(model);
            table.getSelectionModel().addListSelectionListener(e -> {
                int row = table.getSelectedRow();
                if (row != -1 && !e.getValueIsAdjusting()) {
                    populateForm(row);
                }
            });

            ModernScrollPane scrollPane = new ModernScrollPane(table);
            scrollPane.setBorder(null);
            tableCard.add(scrollPane, BorderLayout.CENTER);
            add(tableCard, BorderLayout.CENTER);

            // Right Form Card
            RoundedPanel formCard = new RoundedPanel(16);
            formCard.setPreferredSize(new Dimension(340, 0));
            formCard.setLayout(new GridBagLayout());
            formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;
            g.gridx = 0;
            g.insets = new Insets(0, 0, 8, 0);

            int y = 0;

            JLabel title = new JLabel("Manage Employee");
            title.setFont(DarkTheme.FONT_SUBTITLE);
            title.setForeground(DarkTheme.TEXT_PRIMARY);
            g.gridy = y++;
            formCard.add(title, g);

            // Form inputs
            g.gridy = y++;
            formCard.add(createFieldLabel("Employee ID (Unique)"), g);
            txtId = createTextField();
            g.gridy = y++;
            formCard.add(txtId, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Full Name"), g);
            txtName = createTextField();
            g.gridy = y++;
            formCard.add(txtName, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Email Address"), g);
            txtEmail = createTextField();
            g.gridy = y++;
            formCard.add(txtEmail, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Department"), g);
            txtDept = createTextField();
            g.gridy = y++;
            formCard.add(txtDept, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Role"), g);
            txtRole = createTextField();
            g.gridy = y++;
            formCard.add(txtRole, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Bio / Short Description"), g);
            txtDesc = new JTextArea(4, 0);
            txtDesc.setBackground(DarkTheme.BG_INPUT);
            txtDesc.setForeground(DarkTheme.TEXT_PRIMARY);
            txtDesc.setCaretColor(DarkTheme.TEXT_PRIMARY);
            txtDesc.setFont(DarkTheme.FONT_BODY);
            txtDesc.setLineWrap(true);
            txtDesc.setWrapStyleWord(true);
            txtDesc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
            g.gridy = y++;
            g.fill = GridBagConstraints.BOTH;
            g.weighty = 0.3;
            formCard.add(txtDesc, g);

            // Action Buttons
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weighty = 0;
            g.insets = new Insets(10, 0, 0, 0);

            JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
            btnPanel.setOpaque(false);
            btnSave = new RoundedButton("Save", DarkTheme.ACCENT_PURPLE);
            btnSave.addActionListener(e -> saveEmployee());
            btnClear = new RoundedButton("Clear", true);
            btnClear.addActionListener(e -> clearForm());
            btnPanel.add(btnSave);
            btnPanel.add(btnClear);

            g.gridy = y++;
            formCard.add(btnPanel, g);

            btnDelete = new RoundedButton("Delete Employee", DarkTheme.ACCENT_PINK);
            btnDelete.setEnabled(false);
            btnDelete.addActionListener(e -> deleteEmployee());
            g.gridy = y++;
            g.insets = new Insets(8, 0, 0, 0);
            formCard.add(btnDelete, g);

            add(formCard, BorderLayout.EAST);
        }

        private JLabel createFieldLabel(String text) {
            JLabel label = new JLabel(text);
            label.setFont(DarkTheme.FONT_SMALL);
            label.setForeground(DarkTheme.TEXT_SECONDARY);
            return label;
        }

        private JTextField createTextField() {
            JTextField tf = new JTextField();
            tf.setBackground(DarkTheme.BG_INPUT);
            tf.setForeground(DarkTheme.TEXT_PRIMARY);
            tf.setCaretColor(DarkTheme.TEXT_PRIMARY);
            tf.setFont(DarkTheme.FONT_BODY);
            tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
            return tf;
        }

        private void loadTableData() {
            model.setRowCount(0);
            for (Entity e : KnowledgeBase.getInstance().getEntities().values()) {
                if (e instanceof Employee) {
                    Employee emp = (Employee) e;
                    model.addRow(new Object[]{emp.getId(), emp.getName(), emp.getRole(), emp.getDepartment()});
                }
            }
        }

        private void populateForm(int row) {
            String id = model.getValueAt(row, 0).toString();
            Employee emp = (Employee) KnowledgeBase.getInstance().getEntities().get(id);
            if (emp != null) {
                txtId.setText(emp.getId());
                txtId.setEditable(false);
                txtName.setText(emp.getName());
                txtEmail.setText(emp.getEmail());
                txtDept.setText(emp.getDepartment());
                txtRole.setText(emp.getRole());
                txtDesc.setText(emp.getDescription());
                isEditing = true;
                btnDelete.setEnabled(true);
            }
        }

        private void clearForm() {
            txtId.setText("");
            txtId.setEditable(true);
            txtName.setText("");
            txtEmail.setText("");
            txtDept.setText("");
            txtRole.setText("");
            txtDesc.setText("");
            table.clearSelection();
            isEditing = false;
            btnDelete.setEnabled(false);
        }

        private void saveEmployee() {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String dept = txtDept.getText().trim();
            String role = txtRole.getText().trim();
            String desc = txtDesc.getText().trim();

            if (id.isEmpty() || name.isEmpty() || email.isEmpty() || dept.isEmpty() || role.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all mandatory fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            KnowledgeBase kb = KnowledgeBase.getInstance();
            if (!isEditing && kb.getEntities().containsKey(id)) {
                JOptionPane.showMessageDialog(this, "Employee ID already exists. Use a unique ID.", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Employee emp = new Employee(id, name, desc, email, dept, role);
            kb.addEntity(emp);
            
            JOptionPane.showMessageDialog(this, "Employee saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTableData();
        }

        private void deleteEmployee() {
            String id = txtId.getText().trim();
            int confirm = JOptionPane.showConfirmDialog(this, "Delete Employee: " + id + "? This will remove all their graph relations.", 
                                                        "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                KnowledgeBase.getInstance().deleteEntity(id);
                JOptionPane.showMessageDialog(this, "Employee deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTableData();
            }
        }
    }

    // ==========================================
    // 2. SKILL MANAGEMENT SUBPANEL
    // ==========================================
    private static class SkillPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private DefaultTableModel model;
        private ModernTable table;
        private JTextField txtId, txtName, txtCategory;
        private JComboBox<String> cmbLevel;
        private JTextArea txtDesc;
        private RoundedButton btnSave, btnClear, btnDelete;
        private boolean isEditing = false;

        public SkillPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(15, 0));
            initSubLayout();
            loadTableData();
        }

        private void initSubLayout() {
            RoundedPanel tableCard = new RoundedPanel(16);
            tableCard.setLayout(new BorderLayout());
            tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            model = new DefaultTableModel(new String[]{"ID", "Skill Name", "Category", "Proficiency"}, 0);
            table = new ModernTable(model);
            table.getSelectionModel().addListSelectionListener(e -> {
                int row = table.getSelectedRow();
                if (row != -1 && !e.getValueIsAdjusting()) {
                    populateForm(row);
                }
            });

            ModernScrollPane scrollPane = new ModernScrollPane(table);
            scrollPane.setBorder(null);
            tableCard.add(scrollPane, BorderLayout.CENTER);
            add(tableCard, BorderLayout.CENTER);

            // Form
            RoundedPanel formCard = new RoundedPanel(16);
            formCard.setPreferredSize(new Dimension(340, 0));
            formCard.setLayout(new GridBagLayout());
            formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;
            g.gridx = 0;
            g.insets = new Insets(0, 0, 8, 0);

            int y = 0;

            JLabel title = new JLabel("Manage Skill / Technology");
            title.setFont(DarkTheme.FONT_SUBTITLE);
            title.setForeground(DarkTheme.TEXT_PRIMARY);
            g.gridy = y++;
            formCard.add(title, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Skill ID (Unique)"), g);
            txtId = createTextField();
            g.gridy = y++;
            formCard.add(txtId, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Skill Name"), g);
            txtName = createTextField();
            g.gridy = y++;
            formCard.add(txtName, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Category (e.g. Programming, DevOps)"), g);
            txtCategory = createTextField();
            g.gridy = y++;
            formCard.add(txtCategory, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Proficiency Level"), g);
            cmbLevel = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Expert"});
            cmbLevel.setBackground(DarkTheme.BG_INPUT);
            cmbLevel.setForeground(DarkTheme.TEXT_PRIMARY);
            cmbLevel.setFont(DarkTheme.FONT_BODY);
            g.gridy = y++;
            formCard.add(cmbLevel, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Description"), g);
            txtDesc = new JTextArea(5, 0);
            txtDesc.setBackground(DarkTheme.BG_INPUT);
            txtDesc.setForeground(DarkTheme.TEXT_PRIMARY);
            txtDesc.setCaretColor(DarkTheme.TEXT_PRIMARY);
            txtDesc.setFont(DarkTheme.FONT_BODY);
            txtDesc.setLineWrap(true);
            txtDesc.setWrapStyleWord(true);
            txtDesc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
            g.gridy = y++;
            g.fill = GridBagConstraints.BOTH;
            g.weighty = 0.3;
            formCard.add(txtDesc, g);

            g.fill = GridBagConstraints.HORIZONTAL;
            g.weighty = 0;
            g.insets = new Insets(10, 0, 0, 0);

            JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
            btnPanel.setOpaque(false);
            btnSave = new RoundedButton("Save", DarkTheme.ACCENT_PURPLE);
            btnSave.addActionListener(e -> saveSkill());
            btnClear = new RoundedButton("Clear", true);
            btnClear.addActionListener(e -> clearForm());
            btnPanel.add(btnSave);
            btnPanel.add(btnClear);

            g.gridy = y++;
            formCard.add(btnPanel, g);

            btnDelete = new RoundedButton("Delete Skill", DarkTheme.ACCENT_PINK);
            btnDelete.setEnabled(false);
            btnDelete.addActionListener(e -> deleteSkill());
            g.gridy = y++;
            g.insets = new Insets(8, 0, 0, 0);
            formCard.add(btnDelete, g);

            add(formCard, BorderLayout.EAST);
        }

        private JLabel createFieldLabel(String text) {
            JLabel label = new JLabel(text);
            label.setFont(DarkTheme.FONT_SMALL);
            label.setForeground(DarkTheme.TEXT_SECONDARY);
            return label;
        }

        private JTextField createTextField() {
            JTextField tf = new JTextField();
            tf.setBackground(DarkTheme.BG_INPUT);
            tf.setForeground(DarkTheme.TEXT_PRIMARY);
            tf.setCaretColor(DarkTheme.TEXT_PRIMARY);
            tf.setFont(DarkTheme.FONT_BODY);
            tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
            return tf;
        }

        private void loadTableData() {
            model.setRowCount(0);
            for (Entity e : KnowledgeBase.getInstance().getEntities().values()) {
                if (e instanceof Skill) {
                    Skill sk = (Skill) e;
                    model.addRow(new Object[]{sk.getId(), sk.getName(), sk.getCategory(), sk.getProficiencyLevel()});
                }
            }
        }

        private void populateForm(int row) {
            String id = model.getValueAt(row, 0).toString();
            Skill sk = (Skill) KnowledgeBase.getInstance().getEntities().get(id);
            if (sk != null) {
                txtId.setText(sk.getId());
                txtId.setEditable(false);
                txtName.setText(sk.getName());
                txtCategory.setText(sk.getCategory());
                cmbLevel.setSelectedItem(sk.getProficiencyLevel());
                txtDesc.setText(sk.getDescription());
                isEditing = true;
                btnDelete.setEnabled(true);
            }
        }

        private void clearForm() {
            txtId.setText("");
            txtId.setEditable(true);
            txtName.setText("");
            txtCategory.setText("");
            cmbLevel.setSelectedIndex(0);
            txtDesc.setText("");
            table.clearSelection();
            isEditing = false;
            btnDelete.setEnabled(false);
        }

        private void saveSkill() {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String category = txtCategory.getText().trim();
            String level = cmbLevel.getSelectedItem().toString();
            String desc = txtDesc.getText().trim();

            if (id.isEmpty() || name.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all mandatory fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            KnowledgeBase kb = KnowledgeBase.getInstance();
            if (!isEditing && kb.getEntities().containsKey(id)) {
                JOptionPane.showMessageDialog(this, "Skill ID already exists.", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Skill sk = new Skill(id, name, desc, category, level);
            kb.addEntity(sk);

            JOptionPane.showMessageDialog(this, "Skill saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTableData();
        }

        private void deleteSkill() {
            String id = txtId.getText().trim();
            int confirm = JOptionPane.showConfirmDialog(this, "Delete Skill: " + id + "? This will sever all graph relationships.", 
                                                        "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                KnowledgeBase.getInstance().deleteEntity(id);
                JOptionPane.showMessageDialog(this, "Skill deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTableData();
            }
        }
    }

    // ==========================================
    // 3. PROJECT MANAGEMENT SUBPANEL
    // ==========================================
    private static class ProjectPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private DefaultTableModel model;
        private ModernTable table;
        private JTextField txtId, txtName, txtStart, txtEnd;
        private JComboBox<String> cmbStatus;
        private JTextArea txtDesc;
        private RoundedButton btnSave, btnClear, btnDelete;
        private boolean isEditing = false;

        public ProjectPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(15, 0));
            initSubLayout();
            loadTableData();
        }

        private void initSubLayout() {
            RoundedPanel tableCard = new RoundedPanel(16);
            tableCard.setLayout(new BorderLayout());
            tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            model = new DefaultTableModel(new String[]{"ID", "Project Name", "Status", "Duration"}, 0);
            table = new ModernTable(model);
            table.getSelectionModel().addListSelectionListener(e -> {
                int row = table.getSelectedRow();
                if (row != -1 && !e.getValueIsAdjusting()) {
                    populateForm(row);
                }
            });

            ModernScrollPane scrollPane = new ModernScrollPane(table);
            scrollPane.setBorder(null);
            tableCard.add(scrollPane, BorderLayout.CENTER);
            add(tableCard, BorderLayout.CENTER);

            // Form
            RoundedPanel formCard = new RoundedPanel(16);
            formCard.setPreferredSize(new Dimension(340, 0));
            formCard.setLayout(new GridBagLayout());
            formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;
            g.gridx = 0;
            g.insets = new Insets(0, 0, 8, 0);

            int y = 0;

            JLabel title = new JLabel("Manage Project");
            title.setFont(DarkTheme.FONT_SUBTITLE);
            title.setForeground(DarkTheme.TEXT_PRIMARY);
            g.gridy = y++;
            formCard.add(title, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Project ID (Unique)"), g);
            txtId = createTextField();
            g.gridy = y++;
            formCard.add(txtId, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Project Name"), g);
            txtName = createTextField();
            g.gridy = y++;
            formCard.add(txtName, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Start Date (YYYY-MM-DD)"), g);
            txtStart = createTextField();
            g.gridy = y++;
            formCard.add(txtStart, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("End Date (YYYY-MM-DD)"), g);
            txtEnd = createTextField();
            g.gridy = y++;
            formCard.add(txtEnd, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Project Status"), g);
            cmbStatus = new JComboBox<>(new String[]{"Active", "Completed", "Planned"});
            cmbStatus.setBackground(DarkTheme.BG_INPUT);
            cmbStatus.setForeground(DarkTheme.TEXT_PRIMARY);
            cmbStatus.setFont(DarkTheme.FONT_BODY);
            g.gridy = y++;
            formCard.add(cmbStatus, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Description"), g);
            txtDesc = new JTextArea(4, 0);
            txtDesc.setBackground(DarkTheme.BG_INPUT);
            txtDesc.setForeground(DarkTheme.TEXT_PRIMARY);
            txtDesc.setCaretColor(DarkTheme.TEXT_PRIMARY);
            txtDesc.setFont(DarkTheme.FONT_BODY);
            txtDesc.setLineWrap(true);
            txtDesc.setWrapStyleWord(true);
            txtDesc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
            g.gridy = y++;
            g.fill = GridBagConstraints.BOTH;
            g.weighty = 0.3;
            formCard.add(txtDesc, g);

            g.fill = GridBagConstraints.HORIZONTAL;
            g.weighty = 0;
            g.insets = new Insets(10, 0, 0, 0);

            JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
            btnPanel.setOpaque(false);
            btnSave = new RoundedButton("Save", DarkTheme.ACCENT_PURPLE);
            btnSave.addActionListener(e -> saveProject());
            btnClear = new RoundedButton("Clear", true);
            btnClear.addActionListener(e -> clearForm());
            btnPanel.add(btnSave);
            btnPanel.add(btnClear);

            g.gridy = y++;
            formCard.add(btnPanel, g);

            btnDelete = new RoundedButton("Delete Project", DarkTheme.ACCENT_PINK);
            btnDelete.setEnabled(false);
            btnDelete.addActionListener(e -> deleteProject());
            g.gridy = y++;
            g.insets = new Insets(8, 0, 0, 0);
            formCard.add(btnDelete, g);

            add(formCard, BorderLayout.EAST);
        }

        private JLabel createFieldLabel(String text) {
            JLabel label = new JLabel(text);
            label.setFont(DarkTheme.FONT_SMALL);
            label.setForeground(DarkTheme.TEXT_SECONDARY);
            return label;
        }

        private JTextField createTextField() {
            JTextField tf = new JTextField();
            tf.setBackground(DarkTheme.BG_INPUT);
            tf.setForeground(DarkTheme.TEXT_PRIMARY);
            tf.setCaretColor(DarkTheme.TEXT_PRIMARY);
            tf.setFont(DarkTheme.FONT_BODY);
            tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
            return tf;
        }

        private void loadTableData() {
            model.setRowCount(0);
            for (Entity e : KnowledgeBase.getInstance().getEntities().values()) {
                if (e instanceof Project) {
                    Project pr = (Project) e;
                    String duration = pr.getStartDate() + " to " + pr.getEndDate();
                    model.addRow(new Object[]{pr.getId(), pr.getName(), pr.getStatus(), duration});
                }
            }
        }

        private void populateForm(int row) {
            String id = model.getValueAt(row, 0).toString();
            Project pr = (Project) KnowledgeBase.getInstance().getEntities().get(id);
            if (pr != null) {
                txtId.setText(pr.getId());
                txtId.setEditable(false);
                txtName.setText(pr.getName());
                txtStart.setText(pr.getStartDate());
                txtEnd.setText(pr.getEndDate());
                cmbStatus.setSelectedItem(pr.getStatus());
                txtDesc.setText(pr.getDescription());
                isEditing = true;
                btnDelete.setEnabled(true);
            }
        }

        private void clearForm() {
            txtId.setText("");
            txtId.setEditable(true);
            txtName.setText("");
            txtStart.setText("");
            txtEnd.setText("");
            cmbStatus.setSelectedIndex(0);
            txtDesc.setText("");
            table.clearSelection();
            isEditing = false;
            btnDelete.setEnabled(false);
        }

        private void saveProject() {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String start = txtStart.getText().trim();
            String end = txtEnd.getText().trim();
            String status = cmbStatus.getSelectedItem().toString();
            String desc = txtDesc.getText().trim();

            if (id.isEmpty() || name.isEmpty() || start.isEmpty() || end.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all mandatory fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            KnowledgeBase kb = KnowledgeBase.getInstance();
            if (!isEditing && kb.getEntities().containsKey(id)) {
                JOptionPane.showMessageDialog(this, "Project ID already exists.", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Project pr = new Project(id, name, desc, start, end, status);
            kb.addEntity(pr);

            JOptionPane.showMessageDialog(this, "Project saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTableData();
        }

        private void deleteProject() {
            String id = txtId.getText().trim();
            int confirm = JOptionPane.showConfirmDialog(this, "Delete Project: " + id + "? This removes all members and documents associations.", 
                                                        "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                KnowledgeBase.getInstance().deleteEntity(id);
                JOptionPane.showMessageDialog(this, "Project deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTableData();
            }
        }
    }

    // ==========================================
    // 4. DOCUMENT MANAGEMENT SUBPANEL
    // ==========================================
    private static class DocumentPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private DefaultTableModel model;
        private ModernTable table;
        private JTextField txtId, txtName, txtUrl;
        private JComboBox<String> cmbType;
        private JTextArea txtDesc;
        private RoundedButton btnSave, btnClear, btnDelete;
        private boolean isEditing = false;

        public DocumentPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(15, 0));
            initSubLayout();
            loadTableData();
        }

        private void initSubLayout() {
            RoundedPanel tableCard = new RoundedPanel(16);
            tableCard.setLayout(new BorderLayout());
            tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            model = new DefaultTableModel(new String[]{"ID", "Doc Title", "Format", "Storage Path / URL"}, 0);
            table = new ModernTable(model);
            table.getSelectionModel().addListSelectionListener(e -> {
                int row = table.getSelectedRow();
                if (row != -1 && !e.getValueIsAdjusting()) {
                    populateForm(row);
                }
            });

            ModernScrollPane scrollPane = new ModernScrollPane(table);
            scrollPane.setBorder(null);
            tableCard.add(scrollPane, BorderLayout.CENTER);
            add(tableCard, BorderLayout.CENTER);

            // Form
            RoundedPanel formCard = new RoundedPanel(16);
            formCard.setPreferredSize(new Dimension(340, 0));
            formCard.setLayout(new GridBagLayout());
            formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;
            g.gridx = 0;
            g.insets = new Insets(0, 0, 8, 0);

            int y = 0;

            JLabel title = new JLabel("Manage Document");
            title.setFont(DarkTheme.FONT_SUBTITLE);
            title.setForeground(DarkTheme.TEXT_PRIMARY);
            g.gridy = y++;
            formCard.add(title, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Document ID (Unique)"), g);
            txtId = createTextField();
            g.gridy = y++;
            formCard.add(txtId, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Document Title"), g);
            txtName = createTextField();
            g.gridy = y++;
            formCard.add(txtName, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Document Format"), g);
            cmbType = new JComboBox<>(new String[]{"PDF", "Word", "Excel", "Markdown", "Text", "Link"});
            cmbType.setBackground(DarkTheme.BG_INPUT);
            cmbType.setForeground(DarkTheme.TEXT_PRIMARY);
            cmbType.setFont(DarkTheme.FONT_BODY);
            g.gridy = y++;
            formCard.add(cmbType, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Storage Path / URL"), g);
            txtUrl = createTextField();
            g.gridy = y++;
            formCard.add(txtUrl, g);

            g.gridy = y++;
            formCard.add(createFieldLabel("Description / Metadata"), g);
            txtDesc = new JTextArea(5, 0);
            txtDesc.setBackground(DarkTheme.BG_INPUT);
            txtDesc.setForeground(DarkTheme.TEXT_PRIMARY);
            txtDesc.setCaretColor(DarkTheme.TEXT_PRIMARY);
            txtDesc.setFont(DarkTheme.FONT_BODY);
            txtDesc.setLineWrap(true);
            txtDesc.setWrapStyleWord(true);
            txtDesc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
            g.gridy = y++;
            g.fill = GridBagConstraints.BOTH;
            g.weighty = 0.3;
            formCard.add(txtDesc, g);

            g.fill = GridBagConstraints.HORIZONTAL;
            g.weighty = 0;
            g.insets = new Insets(10, 0, 0, 0);

            JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
            btnPanel.setOpaque(false);
            btnSave = new RoundedButton("Save", DarkTheme.ACCENT_PURPLE);
            btnSave.addActionListener(e -> saveDocument());
            btnClear = new RoundedButton("Clear", true);
            btnClear.addActionListener(e -> clearForm());
            btnPanel.add(btnSave);
            btnPanel.add(btnClear);

            g.gridy = y++;
            formCard.add(btnPanel, g);

            btnDelete = new RoundedButton("Delete Document", DarkTheme.ACCENT_PINK);
            btnDelete.setEnabled(false);
            btnDelete.addActionListener(e -> deleteDocument());
            g.gridy = y++;
            g.insets = new Insets(8, 0, 0, 0);
            formCard.add(btnDelete, g);

            add(formCard, BorderLayout.EAST);
        }

        private JLabel createFieldLabel(String text) {
            JLabel label = new JLabel(text);
            label.setFont(DarkTheme.FONT_SMALL);
            label.setForeground(DarkTheme.TEXT_SECONDARY);
            return label;
        }

        private JTextField createTextField() {
            JTextField tf = new JTextField();
            tf.setBackground(DarkTheme.BG_INPUT);
            tf.setForeground(DarkTheme.TEXT_PRIMARY);
            tf.setCaretColor(DarkTheme.TEXT_PRIMARY);
            tf.setFont(DarkTheme.FONT_BODY);
            tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
            return tf;
        }

        private void loadTableData() {
            model.setRowCount(0);
            for (Entity e : KnowledgeBase.getInstance().getEntities().values()) {
                if (e instanceof Document) {
                    Document doc = (Document) e;
                    model.addRow(new Object[]{doc.getId(), doc.getName(), doc.getFileType(), doc.getUrlOrPath()});
                }
            }
        }

        private void populateForm(int row) {
            String id = model.getValueAt(row, 0).toString();
            Document doc = (Document) KnowledgeBase.getInstance().getEntities().get(id);
            if (doc != null) {
                txtId.setText(doc.getId());
                txtId.setEditable(false);
                txtName.setText(doc.getName());
                cmbType.setSelectedItem(doc.getFileType());
                txtUrl.setText(doc.getUrlOrPath());
                txtDesc.setText(doc.getDescription());
                isEditing = true;
                btnDelete.setEnabled(true);
            }
        }

        private void clearForm() {
            txtId.setText("");
            txtId.setEditable(true);
            txtName.setText("");
            txtUrl.setText("");
            cmbType.setSelectedIndex(0);
            txtDesc.setText("");
            table.clearSelection();
            isEditing = false;
            btnDelete.setEnabled(false);
        }

        private void saveDocument() {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String type = cmbType.getSelectedItem().toString();
            String url = txtUrl.getText().trim();
            String desc = txtDesc.getText().trim();

            if (id.isEmpty() || name.isEmpty() || url.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all mandatory fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            KnowledgeBase kb = KnowledgeBase.getInstance();
            if (!isEditing && kb.getEntities().containsKey(id)) {
                JOptionPane.showMessageDialog(this, "Document ID already exists.", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Document doc = new Document(id, name, desc, type, url);
            kb.addEntity(doc);

            JOptionPane.showMessageDialog(this, "Document saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTableData();
        }

        private void deleteDocument() {
            String id = txtId.getText().trim();
            int confirm = JOptionPane.showConfirmDialog(this, "Delete Document: " + id + "? This will remove all project associations.", 
                                                        "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                KnowledgeBase.getInstance().deleteEntity(id);
                JOptionPane.showMessageDialog(this, "Document deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTableData();
            }
        }
    }
}
