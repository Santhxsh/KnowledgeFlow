package com.knowledgeflow.ui;

import com.knowledgeflow.data.KnowledgeBase;
import com.knowledgeflow.ui.components.*;
import java.awt.*;
import javax.swing.*;

public class LoginView extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTextField txtUser;
    private JPasswordField txtPass;
    private RoundedButton btnLogin;
    private RoundedButton btnRegister;
    private JLabel lblStatus;

    public LoginView() {
        super("KnowledgeFlow - Secure Login");
        initWindow();
        initLayout();
    }

    private void initWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(DarkTheme.BG_MAIN);
    }

    private void initLayout() {
        setLayout(new BorderLayout());

        // Center card container
        JPanel cardWrapper = new JPanel(new GridBagLayout());
        cardWrapper.setBackground(DarkTheme.BG_MAIN);

        RoundedPanel loginCard = new RoundedPanel(24);
        loginCard.setPreferredSize(new Dimension(360, 420));
        loginCard.setLayout(new BorderLayout());
        loginCard.setBorder(BorderFactory.createEmptyBorder(30, 24, 30, 24));

        // Title Section
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel lblLogo = new JLabel("KNOWLEDGEFLOW");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblLogo.setForeground(DarkTheme.ACCENT_CYAN);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Knowledge Management Network");
        lblSub.setFont(DarkTheme.FONT_SMALL);
        lblSub.setForeground(DarkTheme.TEXT_SECONDARY);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(lblLogo);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(lblSub);

        // Inputs Section
        JPanel inputsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        inputsPanel.setOpaque(false);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(DarkTheme.FONT_SMALL);
        lblUser.setForeground(DarkTheme.TEXT_SECONDARY);
        
        txtUser = new JTextField("admin");
        txtUser.setBackground(DarkTheme.BG_INPUT);
        txtUser.setForeground(DarkTheme.TEXT_PRIMARY);
        txtUser.setCaretColor(DarkTheme.TEXT_PRIMARY);
        txtUser.setFont(DarkTheme.FONT_BODY);
        txtUser.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(DarkTheme.FONT_SMALL);
        lblPass.setForeground(DarkTheme.TEXT_SECONDARY);

        txtPass = new JPasswordField("admin");
        txtPass.setBackground(DarkTheme.BG_INPUT);
        txtPass.setForeground(DarkTheme.TEXT_PRIMARY);
        txtPass.setCaretColor(DarkTheme.TEXT_PRIMARY);
        txtPass.setFont(DarkTheme.FONT_BODY);
        txtPass.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DarkTheme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        inputsPanel.add(lblUser);
        inputsPanel.add(txtUser);
        inputsPanel.add(lblPass);
        inputsPanel.add(txtPass);

        // Buttons Section
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        buttonPanel.setOpaque(false);

        btnLogin = new RoundedButton("Login", DarkTheme.ACCENT_PURPLE);
        btnLogin.setPreferredSize(new Dimension(0, 42));
        btnLogin.addActionListener(e -> handleLogin());

        btnRegister = new RoundedButton("Create Account", true); // outline
        btnRegister.setPreferredSize(new Dimension(0, 42));
        btnRegister.addActionListener(e -> handleRegister());

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnRegister);

        // Status Label
        lblStatus = new JLabel(" ", JLabel.CENTER);
        lblStatus.setFont(DarkTheme.FONT_SMALL);
        lblStatus.setForeground(DarkTheme.ACCENT_PINK);

        // Assemble card
        loginCard.add(headerPanel, BorderLayout.NORTH);
        
        // Middle wrapper to group Inputs & Status
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        centerWrapper.add(inputsPanel, BorderLayout.CENTER);
        centerWrapper.add(lblStatus, BorderLayout.SOUTH);
        
        loginCard.add(centerWrapper, BorderLayout.CENTER);
        loginCard.add(buttonPanel, BorderLayout.SOUTH);

        cardWrapper.add(loginCard);
        add(cardWrapper, BorderLayout.CENTER);
    }

    private void handleLogin() {
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Username and password cannot be empty.");
            return;
        }

        boolean authenticated = KnowledgeBase.getInstance().authenticate(username, password);
        if (authenticated) {
            lblStatus.setForeground(DarkTheme.ACCENT_GREEN);
            lblStatus.setText("Login successful! Loading dashboard...");
            
            // Start the main dashboard after a tiny delay
            Timer timer = new Timer(500, e -> {
                dispose();
                SwingUtilities.invokeLater(() -> {
                    MainFrame mainFrame = new MainFrame(username);
                    mainFrame.setVisible(true);
                });
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            lblStatus.setForeground(DarkTheme.ACCENT_PINK);
            lblStatus.setText("Invalid username or password.");
        }
    }

    private void handleRegister() {
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setForeground(DarkTheme.ACCENT_PINK);
            lblStatus.setText("Username and password cannot be empty.");
            return;
        }

        if (username.length() < 3 || password.length() < 3) {
            lblStatus.setForeground(DarkTheme.ACCENT_PINK);
            lblStatus.setText("Length must be at least 3 characters.");
            return;
        }

        boolean registered = KnowledgeBase.getInstance().registerUser(username, password);
        if (registered) {
            lblStatus.setForeground(DarkTheme.ACCENT_GREEN);
            lblStatus.setText("Account registered! You can login now.");
        } else {
            lblStatus.setForeground(DarkTheme.ACCENT_PINK);
            lblStatus.setText("Username is already taken.");
        }
    }
}
