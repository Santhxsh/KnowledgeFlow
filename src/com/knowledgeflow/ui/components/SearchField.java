package com.knowledgeflow.ui.components;

import com.knowledgeflow.data.KnowledgeBase;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class SearchField extends JTextField {
    private static final long serialVersionUID = 1L;

    private String placeholder = "Search for employees, skills, projects...";
    private JPopupMenu suggestionPopup;
    private JList<String> suggestionList;
    private DefaultListModel<String> listModel;
    private ActionListener onSearchSelected;

    public SearchField() {
        init();
    }

    public SearchField(String placeholder) {
        this.placeholder = placeholder;
        init();
    }

    private void init() {
        setBackground(DarkTheme.BG_INPUT);
        setForeground(DarkTheme.TEXT_PRIMARY);
        setCaretColor(DarkTheme.TEXT_PRIMARY);
        setFont(DarkTheme.FONT_BODY);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        // Create autocomplete popup
        suggestionPopup = new JPopupMenu();
        suggestionPopup.setBackground(DarkTheme.BG_SIDEBAR);
        suggestionPopup.setBorder(BorderFactory.createLineBorder(DarkTheme.BORDER, 1));
        suggestionPopup.setFocusable(false);

        listModel = new DefaultListModel<>();
        suggestionList = new JList<>(listModel);
        suggestionList.setBackground(DarkTheme.BG_SIDEBAR);
        suggestionList.setForeground(DarkTheme.TEXT_PRIMARY);
        suggestionList.setFont(DarkTheme.FONT_BODY);
        suggestionList.setSelectionBackground(DarkTheme.ACCENT_PURPLE);
        suggestionList.setSelectionForeground(DarkTheme.TEXT_PRIMARY);
        suggestionList.setFixedCellHeight(32);
        
        // Add padding inside cells
        suggestionList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, 
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    label.setBackground(DarkTheme.ACCENT_PURPLE);
                    label.setForeground(DarkTheme.TEXT_PRIMARY);
                } else {
                    label.setBackground(DarkTheme.BG_SIDEBAR);
                    label.setForeground(DarkTheme.TEXT_PRIMARY);
                }
                return label;
            }
        });

        ModernScrollPane scrollPane = new ModernScrollPane(suggestionList);
        scrollPane.setBorder(null);
        suggestionPopup.add(scrollPane);

        // Document Listener to monitor typing
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateSuggestions(); }
        });

        // Mouse click on suggestions list
        suggestionList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    selectSuggestion();
                }
            }
        });

        // Key bindings for navigating the popup
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    if (suggestionPopup.isVisible()) {
                        int index = suggestionList.getSelectedIndex() + 1;
                        if (index < listModel.size()) {
                            suggestionList.setSelectedIndex(index);
                            suggestionList.ensureIndexIsVisible(index);
                        }
                        e.consume();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    if (suggestionPopup.isVisible()) {
                        int index = suggestionList.getSelectedIndex() - 1;
                        if (index >= 0) {
                            suggestionList.setSelectedIndex(index);
                            suggestionList.ensureIndexIsVisible(index);
                        }
                        e.consume();
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (suggestionPopup.isVisible() && suggestionList.getSelectedIndex() != -1) {
                        selectSuggestion();
                        e.consume();
                    } else if (onSearchSelected != null) {
                        onSearchSelected.actionPerformed(new ActionEvent(SearchField.this, ActionEvent.ACTION_PERFORMED, getText()));
                    }
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    suggestionPopup.setVisible(false);
                }
            }
        });

        // Hide popup on component move or focus loss
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                suggestionPopup.setVisible(false);
            }
        });
        
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                // Delayed hide to allow clicks on list
                Timer timer = new Timer(200, ex -> suggestionPopup.setVisible(false));
                timer.setRepeats(false);
                timer.start();
            }
        });
    }

    private void updateSuggestions() {
        if (!isFocusOwner()) {
            suggestionPopup.setVisible(false);
            return;
        }

        String text = getText().trim();
        if (text.isEmpty()) {
            suggestionPopup.setVisible(false);
            return;
        }

        List<String> suggestions = KnowledgeBase.getInstance().getTrie().getSuggestions(text);
        if (suggestions.isEmpty()) {
            suggestionPopup.setVisible(false);
            return;
        }

        listModel.clear();
        for (String suggestion : suggestions) {
            listModel.addElement(suggestion);
        }

        suggestionList.setSelectedIndex(0);

        // Adjust dimensions of the popup to match search field
        int width = getWidth();
        int itemHeight = 32;
        int height = Math.min(6, suggestions.size()) * itemHeight + 2;
        suggestionPopup.setPreferredSize(new Dimension(width, height));
        
        // Show below the textfield
        suggestionPopup.show(this, 0, getHeight());
        
        // Regain focus so user typing isn't interrupted
        requestFocus();
    }

    private void selectSuggestion() {
        String value = suggestionList.getSelectedValue();
        if (value != null) {
            setText(value);
            suggestionPopup.setVisible(false);
            if (onSearchSelected != null) {
                onSearchSelected.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, value));
            }
        }
    }

    public void setOnSearchSelected(ActionListener listener) {
        this.onSearchSelected = listener;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Draw placeholder text if empty
        if (getText().isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g;
            DarkTheme.applyQualityHints(g2);
            g2.setColor(DarkTheme.TEXT_SECONDARY);
            g2.setFont(DarkTheme.FONT_BODY);
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholder, 15, y);
        }
    }
}
