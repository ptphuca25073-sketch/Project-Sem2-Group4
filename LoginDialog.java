package bugreportingsystem.ui;

import bugreportingsystem.dao.UserDAO;
import bugreportingsystem.model.User;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Modern Login Screen v2.0 — Gradient background, glassmorphism card,
 * branded icon header, and auto-fill role picker.
 */
public class LoginDialog extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JButton btnLogin;
    private JButton btnCancel;
    private final UserDAO userDAO = new UserDAO();

    public LoginDialog() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Telecom Helpdesk Support System — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(540, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        // Root Background
        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(UITheme.BG_MAIN);

        // ── Form 5 Wireframe Box: Dark Navy 3px border ─────────────
        JPanel cardWrapper = new JPanel(new BorderLayout(0, 0));
        cardWrapper.setBackground(Color.WHITE);
        cardWrapper.setPreferredSize(new Dimension(460, 480));
        cardWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.NAVY_BORDER, 3),
                BorderFactory.createEmptyBorder(0, 0, 15, 0)
        ));

        // ── Top Brand Banner matching Form 5 Dark Navy Header ──────
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.NAVY_BORDER); // Dark Navy #1B2B4B
        headerPanel.setPreferredSize(new Dimension(460, 48));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblTitle = new JLabel("Helpdesk Support System - User Authentication");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        cardWrapper.add(headerPanel, BorderLayout.NORTH);

        // ── Center Container with Section Title ─────────────────────
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);

        JLabel lblSectionTitle = new JLabel("SYSTEM LOGIN", SwingConstants.CENTER);
        lblSectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblSectionTitle.setForeground(new Color(30, 41, 59));
        lblSectionTitle.setBorder(BorderFactory.createEmptyBorder(18, 10, 10, 10));
        centerPanel.add(lblSectionTitle, BorderLayout.NORTH);

        // ── Form Section ────────────────────────────────────────────
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBackground(Color.WHITE);
        formGrid.setBorder(BorderFactory.createEmptyBorder(10, 35, 10, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Username
        gbc.gridy = 0;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(55, 65, 81));
        formGrid.add(lblUser, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(2, 0, 10, 0);
        txtUsername = new JTextField(20);
        txtUsername.setName("txtUsername");
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setPreferredSize(new Dimension(360, 40));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        txtUsername.setText("admin_an");
        formGrid.add(txtUsername, gbc);

        // Password
        gbc.gridy = 2;
        gbc.insets = new Insets(6, 0, 6, 0);
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(new Color(55, 65, 81));
        formGrid.add(lblPass, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(2, 0, 10, 0);
        txtPassword = new JPasswordField(20);
        txtPassword.setName("txtPassword");
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setPreferredSize(new Dimension(360, 40));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        txtPassword.setText("admin123");
        formGrid.add(txtPassword, gbc);

        // Role
        gbc.gridy = 4;
        gbc.insets = new Insets(6, 0, 6, 0);
        JLabel lblRole = new JLabel("Select Role");
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRole.setForeground(new Color(55, 65, 81));
        formGrid.add(lblRole, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(2, 0, 10, 0);
        cmbRole = new JComboBox<>(new String[]{
            "Admin (Full Privileges)",
            "Call Center 1 - South Region (Mary)",
            "Call Center 2 - North Region (Ha)",
            "Call Center 3 - Central Region (Thao)",
            "Technical Support 1 - South Region (David)",
            "Technical Support 2 - North Region (Tuan)",
            "Technical Support 3 - Central Region (Bao)",
            "Dispatch & Order 1 - South Region (John)",
            "Dispatch & Order 2 - North Region (Quang)",
            "Dispatch & Order 3 - Central Region (Phuong)",
            "Accounts 1 - South Region (Alice)",
            "Accounts 2 - North Region (Linh)",
            "Accounts 3 - Central Region (Hoang)",
            "Back End Mail 1 - South Region (Emma)",
            "Back End Mail 2 - North Region (Lan)",
            "Back End Mail 3 - Central Region (Minh)"
        });
        cmbRole.setName("cmbRole");
        cmbRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbRole.setPreferredSize(new Dimension(360, 40));
        cmbRole.setBackground(Color.WHITE);
        cmbRole.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        cmbRole.addActionListener(e -> updatePresetForRole());
        formGrid.add(cmbRole, gbc);

        // Enter key
        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        };
        txtUsername.addKeyListener(enterListener);
        txtPassword.addKeyListener(enterListener);

        centerPanel.add(formGrid, BorderLayout.CENTER);
        cardWrapper.add(centerPanel, BorderLayout.CENTER);

        // ── Buttons ─────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        btnPanel.setBackground(Color.WHITE);

        btnLogin = UITheme.createPrimaryButton("Login");
        btnLogin.setName("btnLogin");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(180, 42));
        btnLogin.addActionListener(e -> performLogin());

        btnCancel = UITheme.createSecondaryButton("Cancel");
        btnCancel.setName("btnCancel");
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCancel.setPreferredSize(new Dimension(120, 42));
        btnCancel.addActionListener(e -> System.exit(0));

        btnPanel.add(btnLogin);
        btnPanel.add(btnCancel);

        cardWrapper.add(btnPanel, BorderLayout.SOUTH);

        // Add card to root
        rootPanel.add(cardWrapper);
        setContentPane(rootPanel);
    }

    private void updatePresetForRole() {
        int idx = cmbRole.getSelectedIndex();
        switch (idx) {
            case 0 -> { txtUsername.setText("admin_an");    txtPassword.setText("admin123"); }
            case 1 -> { txtUsername.setText("callcenter1");  txtPassword.setText("call123"); }
            case 2 -> { txtUsername.setText("callcenter2");  txtPassword.setText("call123"); }
            case 3 -> { txtUsername.setText("callcenter3");  txtPassword.setText("call123"); }
            case 4 -> { txtUsername.setText("tech1");        txtPassword.setText("tech123"); }
            case 5 -> { txtUsername.setText("tech2");        txtPassword.setText("tech123"); }
            case 6 -> { txtUsername.setText("tech3");        txtPassword.setText("tech123"); }
            case 7 -> { txtUsername.setText("dispatch1");    txtPassword.setText("dispatch123"); }
            case 8 -> { txtUsername.setText("dispatch2");    txtPassword.setText("dispatch123"); }
            case 9 -> { txtUsername.setText("dispatch3");    txtPassword.setText("dispatch123"); }
            case 10 -> { txtUsername.setText("accountant");  txtPassword.setText("account123"); }
            case 11 -> { txtUsername.setText("accountant2"); txtPassword.setText("account123"); }
            case 12 -> { txtUsername.setText("accountant3"); txtPassword.setText("account123"); }
            case 13 -> { txtUsername.setText("mailteam1");   txtPassword.setText("mail123"); }
            case 14 -> { txtUsername.setText("mailteam2");   txtPassword.setText("mail123"); }
            case 15 -> { txtUsername.setText("mailteam3");   txtPassword.setText("mail123"); }
            default -> {}
        }
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDAO.login(username, password);
            if (user != null) {
                this.dispose();
                MainDashboard dashboard = new MainDashboard(user);
                dashboard.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials. Please verify your login details.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database connection error:\n" + ex.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
