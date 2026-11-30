package bugreportingsystem.ui;

import bugreportingsystem.dao.CityDAO;
import bugreportingsystem.dao.ComplaintDAO;
import bugreportingsystem.dao.ComponentDAO;
import bugreportingsystem.dao.CustomerDAO;
import bugreportingsystem.dao.DispatchDAO;
import bugreportingsystem.dao.EquipmentRequestDAO;
import bugreportingsystem.dao.OrderDAO;
import bugreportingsystem.dao.ProductDAO;
import bugreportingsystem.dao.ProductCategoryDAO;
import bugreportingsystem.dao.ReportDAO;
import bugreportingsystem.dao.ServiceCenterDAO;
import bugreportingsystem.dao.RoleDAO;
import bugreportingsystem.dao.UserDAO;
import bugreportingsystem.model.Role;
import bugreportingsystem.model.City;
import bugreportingsystem.model.Complaint;
import bugreportingsystem.model.Component;
import bugreportingsystem.model.Customer;
import bugreportingsystem.model.Dispatch;
import bugreportingsystem.model.EquipmentRequest;
import bugreportingsystem.model.Order;
import bugreportingsystem.model.Product;
import bugreportingsystem.model.ProductCategory;
import bugreportingsystem.model.ServiceCenter;
import bugreportingsystem.model.User;

import bugreportingsystem.util.ExcelReaderUtil;
import java.io.File;
import java.util.ArrayList;
import javax.swing.JTabbedPane;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Main application dashboard containing role-based tabs and workflows.
 * Covers all specifications:
 * 1. Track complaints by Complaint No, Order No, Dispatch No
 * 2. Lodge complaints with sequential auto-number
 * 3. Warranty validation and fee estimation
 * 4. Help desk email reception handling (helpdesk@tele-comsupport.com)
 * 5. Update complaints / change status (strictly NO deletion)
 * 6. Admin turnaround metrics & service hours monitoring
 * 7. Order & Dispatch & Customer management
 */
public class MainDashboard extends JFrame {

    private final User currentUser;

    // DAOs
    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final DispatchDAO dispatchDAO = new DispatchDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final ProductCategoryDAO productCategoryDAO = new ProductCategoryDAO();
    private final UserDAO userDAO = new UserDAO();
    private final RoleDAO roleDAO = new RoleDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    private final CityDAO cityDAO = new CityDAO();
    private final ServiceCenterDAO serviceCenterDAO = new ServiceCenterDAO();
    private final EquipmentRequestDAO equipmentRequestDAO = new EquipmentRequestDAO();
    private final ComponentDAO componentDAO = new ComponentDAO();

    // Navigation and Cards
    private CardLayout cardLayout;
    private JPanel contentContainer;

    // Navigation buttons
    private UITheme.SidebarNavButton btnNavComplaints;
    private UITheme.SidebarNavButton btnNavLodge;
    private UITheme.SidebarNavButton btnNavOrders;
    private UITheme.SidebarNavButton btnNavProducts;
    private UITheme.SidebarNavButton btnNavDispatches;
    private UITheme.SidebarNavButton btnNavCustomers;
    private UITheme.SidebarNavButton btnNavComponents;
    private UITheme.SidebarNavButton btnNavRequisitions;
    private UITheme.SidebarNavButton btnNavCenters;
    private UITheme.SidebarNavButton btnNavAdmin;

    // Panel cache for Lazy Loading
    private final java.util.Map<String, JPanel> loadedPanels = new java.util.HashMap<>();
    private final java.util.Set<String> initializedPanels = new java.util.HashSet<>();

    public MainDashboard(User user) {
        this.currentUser = user;
        initComponents();
        applyRolePermissions();
    }

    private void initComponents() {
        setTitle("Telecom Support System — " + currentUser.getFullName() + " [" + currentUser.getRole() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 700));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());

        // Top Navigation Bar — Gradient
        JPanel topBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);
                java.awt.GradientPaint gp = new java.awt.GradientPaint(
                    0, 0, UITheme.PRIMARY,
                    getWidth(), 0, new Color(31, 41, 55)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JLabel appTitle = new JLabel("Telecom After-Sales Support System");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        appTitle.setForeground(Color.WHITE);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userPanel.setOpaque(false);

        JLabel lblUserInfo = new JLabel(currentUser.getFullName() + "  •  " + currentUser.getRole());
        lblUserInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUserInfo.setForeground(new Color(209, 213, 219));

        JButton btnLogout = UITheme.createButton("Logout", new Color(220, 38, 38));
        btnLogout.addActionListener(e -> {
            this.dispose();
            new LoginDialog().setVisible(true);
        });

        userPanel.add(lblUserInfo);
        userPanel.add(btnLogout);

        topBar.add(appTitle, BorderLayout.WEST);
        topBar.add(userPanel, BorderLayout.EAST);
        rootPanel.add(topBar, BorderLayout.NORTH);

        // Sidebar Navigation — Gradient background
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);
                java.awt.GradientPaint gp = new java.awt.GradientPaint(
                    0, 0, new Color(17, 24, 39),
                    0, getHeight(), new Color(31, 41, 55)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));

        JLabel menuTitle = new JLabel("  NAVIGATION");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuTitle.setForeground(new Color(107, 114, 128));
        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(14));

        btnNavComplaints = new UITheme.SidebarNavButton("Track Complaints", UITheme.ICON_COMPLAINTS);
        btnNavLodge = new UITheme.SidebarNavButton("Lodge New Complaint", UITheme.ICON_LODGE);
        btnNavOrders = new UITheme.SidebarNavButton("Order Management", UITheme.ICON_ORDERS);
        btnNavProducts = new UITheme.SidebarNavButton("Products & Categories", UITheme.ICON_PRODUCTS);
        btnNavDispatches = new UITheme.SidebarNavButton("Dispatch & Warranty", UITheme.ICON_DISPATCH);
        btnNavCustomers = new UITheme.SidebarNavButton("Customer Records", UITheme.ICON_CUSTOMERS);
        btnNavComponents = new UITheme.SidebarNavButton("Component Inventory", UITheme.ICON_COMPONENTS);
        btnNavRequisitions = new UITheme.SidebarNavButton("Equipment Requisitions", UITheme.ICON_REQUISITION);
        btnNavCenters = new UITheme.SidebarNavButton("City & Support Centers", UITheme.ICON_CENTERS);
        btnNavAdmin = new UITheme.SidebarNavButton("Admin Reports", UITheme.ICON_ADMIN);

        sidebar.add(btnNavComplaints);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnNavLodge);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnNavOrders);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnNavProducts);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnNavDispatches);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnNavCustomers);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnNavComponents);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnNavRequisitions);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnNavCenters);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(btnNavAdmin);

        sidebar.add(Box.createVerticalGlue());

        // Helpdesk info card in sidebar
        JPanel infoCard = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(55, 65, 81));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        infoCard.setOpaque(false);
        infoCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        infoCard.setMaximumSize(new Dimension(232, 70));
        JLabel lblHelpDesk = new JLabel("<html><span style='color:#a5b4fc; font-weight:bold;'>\u2709 Helpdesk Mail</span><br><span style='color:#d1d5db; font-size:11px;'>helpdesk@tele-comsupport.com</span></html>");
        infoCard.add(lblHelpDesk, BorderLayout.CENTER);
        sidebar.add(infoCard);

        rootPanel.add(sidebar, BorderLayout.WEST);

        // Center Content CardLayout
        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);
        contentContainer.setBackground(UITheme.BG_MAIN);

        rootPanel.add(contentContainer, BorderLayout.CENTER);

        // Connect navigation handlers
        btnNavComplaints.addActionListener(e -> showView("COMPLAINTS"));
        btnNavLodge.addActionListener(e -> showView("LODGE"));
        btnNavOrders.addActionListener(e -> showView("ORDERS"));
        btnNavProducts.addActionListener(e -> showView("PRODUCTS"));
        btnNavDispatches.addActionListener(e -> showView("DISPATCHES"));
        btnNavCustomers.addActionListener(e -> showView("CUSTOMERS"));
        btnNavComponents.addActionListener(e -> showView("COMPONENTS"));
        btnNavRequisitions.addActionListener(e -> showView("REQUISITIONS"));
        btnNavCenters.addActionListener(e -> showView("CENTERS"));
        btnNavAdmin.addActionListener(e -> showView("ADMIN"));

        setContentPane(rootPanel);
    }

    private void showView(String cardName) {
        ensurePanelLoaded(cardName);
        cardLayout.show(contentContainer, cardName);
        updateSidebarActiveState(cardName);
    }

    private void ensurePanelLoaded(String cardName) {
        if (!initializedPanels.contains(cardName)) {
            JPanel panel = null;
            switch (cardName) {
                case "COMPLAINTS" -> panel = createComplaintsPanel();
                case "LODGE" -> panel = createLodgeComplaintPanel();
                case "ORDERS" -> panel = createOrdersPanel();
                case "PRODUCTS" -> panel = createProductsPanel();
                case "DISPATCHES" -> panel = createDispatchesPanel();
                case "CUSTOMERS" -> panel = createCustomersPanel();
                case "COMPONENTS" -> panel = createComponentsPanel();
                case "REQUISITIONS" -> panel = createEquipmentRequestsPanel();
                case "CENTERS" -> panel = createCentersAndCitiesPanel();
                case "ADMIN" -> panel = createAdminReportsPanel();
            }
            if (panel != null) {
                contentContainer.add(panel, cardName);
                contentContainer.revalidate();
                contentContainer.repaint();
            }
            initializedPanels.add(cardName);
        }
    }

    private void updateSidebarActiveState(String cardName) {
        if (btnNavComplaints != null) btnNavComplaints.setActive("COMPLAINTS".equals(cardName));
        if (btnNavLodge != null) btnNavLodge.setActive("LODGE".equals(cardName));
        if (btnNavOrders != null) btnNavOrders.setActive("ORDERS".equals(cardName));
        if (btnNavProducts != null) btnNavProducts.setActive("PRODUCTS".equals(cardName));
        if (btnNavDispatches != null) btnNavDispatches.setActive("DISPATCHES".equals(cardName));
        if (btnNavCustomers != null) btnNavCustomers.setActive("CUSTOMERS".equals(cardName));
        if (btnNavComponents != null) btnNavComponents.setActive("COMPONENTS".equals(cardName));
        if (btnNavRequisitions != null) btnNavRequisitions.setActive("REQUISITIONS".equals(cardName));
        if (btnNavCenters != null) btnNavCenters.setActive("CENTERS".equals(cardName));
        if (btnNavAdmin != null) btnNavAdmin.setActive("ADMIN".equals(cardName));
    }

    private void applyRolePermissions() {
        String role = currentUser.getRole();
        // Reset all navigation buttons visibility and state
        btnNavComplaints.setVisible(false);
        btnNavLodge.setVisible(false);
        btnNavOrders.setVisible(false);
        btnNavProducts.setVisible(false);
        btnNavDispatches.setVisible(false);
        btnNavCustomers.setVisible(false);
        btnNavComponents.setVisible(false);
        btnNavRequisitions.setVisible(false);
        btnNavCenters.setVisible(false);
        btnNavAdmin.setVisible(false);

        btnNavComplaints.setEnabled(false);
        btnNavLodge.setEnabled(false);
        btnNavOrders.setEnabled(false);
        btnNavProducts.setEnabled(false);
        btnNavDispatches.setEnabled(false);
        btnNavCustomers.setEnabled(false);
        btnNavComponents.setEnabled(false);
        btnNavRequisitions.setEnabled(false);
        btnNavCenters.setEnabled(false);
        btnNavAdmin.setEnabled(false);

        if ("ADMIN".equals(role)) {
            // Admin: Full access to all modules and configurations
            btnNavComplaints.setVisible(true);   btnNavComplaints.setEnabled(true);
            btnNavLodge.setVisible(true);        btnNavLodge.setEnabled(true);
            btnNavOrders.setVisible(true);       btnNavOrders.setEnabled(true);
            btnNavProducts.setVisible(true);     btnNavProducts.setEnabled(true);
            btnNavDispatches.setVisible(true);   btnNavDispatches.setEnabled(true);
            btnNavCustomers.setVisible(true);    btnNavCustomers.setEnabled(true);
            btnNavComponents.setVisible(true);   btnNavComponents.setEnabled(true);
            btnNavRequisitions.setVisible(true); btnNavRequisitions.setEnabled(true);
            btnNavCenters.setVisible(true);      btnNavCenters.setEnabled(true);
            btnNavAdmin.setVisible(true);        btnNavAdmin.setEnabled(true);
            showView("ADMIN");
        } else if (role.startsWith("CALL_CENTER")) {
            // Form 2A - Call Center (Call Center 1/2/3 by Region):
            // UC 05 Manage Customers, UC 06 Receive Repair Requests (Lodge), UC 07 Track Repair Progress, UC 08 Assign Technician
            btnNavComplaints.setVisible(true);   btnNavComplaints.setEnabled(true);
            btnNavLodge.setVisible(true);        btnNavLodge.setEnabled(true);
            btnNavCustomers.setVisible(true);    btnNavCustomers.setEnabled(true);
            showView("LODGE");
        } else if (role.startsWith("TECH_SUPPORT")) {
            // Form 2A - Technical Support Team (Tech Support 1/2/3 by Region):
            // UC 07 Track Repair Progress (ONLY Track Complaints queue + Accept/Update status & REQ-EQ)
            btnNavComplaints.setVisible(true);   btnNavComplaints.setEnabled(true);
            btnNavRequisitions.setVisible(true); btnNavRequisitions.setEnabled(true);
            showView("COMPLAINTS");
        } else if (role.startsWith("DISPATCH_ORDER")) {
            // Form 2A - Dispatch & Order Dept (Dispatch 1/2/3 by Region):
            // UC 02 Manage Products, UC 03 Manage Categories, UC 04 Manage Invoices & Orders, UC 05 Manage Customers, Dispatch & Warranty
            btnNavOrders.setVisible(true);       btnNavOrders.setEnabled(true);
            btnNavProducts.setVisible(true);     btnNavProducts.setEnabled(true);
            btnNavDispatches.setVisible(true);   btnNavDispatches.setEnabled(true);
            btnNavCustomers.setVisible(true);    btnNavCustomers.setEnabled(true);
            showView("ORDERS");
        } else if (role.startsWith("ACCOUNTS")) {
            // Form 2A - Accounts Dept (Accounts 1/2/3 by Region):
            // UC 04 Manage Invoices & Orders, UC 10 Approve/Reject REQ-EQ, UC 12 Manage Suppliers, View Service Charges
            btnNavOrders.setVisible(true);       btnNavOrders.setEnabled(true);
            btnNavComplaints.setVisible(true);   btnNavComplaints.setEnabled(true);
            btnNavRequisitions.setVisible(true); btnNavRequisitions.setEnabled(true);
            showView("REQUISITIONS");
        } else if (role.startsWith("MAIL_TEAM")) {
            // Form 2A - Back End Mail Team (Mail Team 1/2/3 by Region):
            // UC 06 Receive Support Emails & Lodge, UC 07 Track Repair Progress, UC 08 Assign Technician
            btnNavComplaints.setVisible(true);   btnNavComplaints.setEnabled(true);
            btnNavLodge.setVisible(true);        btnNavLodge.setEnabled(true);
            showView("LODGE");
        } else {
            // Fallback: View complaints only
            btnNavComplaints.setVisible(true);   btnNavComplaints.setEnabled(true);
            showView("COMPLAINTS");
        }
    }

    // ==========================================
    // 1. COMPLAINT TRACKING & UPDATE PANEL
    // ==========================================
    private DefaultTableModel modelComplaints;
    private JTable tblComplaints;
    private JTextField txtSearchComplaintNo;
    private JTextField txtSearchOrderNo;
    private JTextField txtSearchDispatchNo;
    private JComboBox<String> comboFilterSource;

    // Complaint detail fields for update
    private JLabel lblDetailCompNo;
    private JLabel lblDetailCustomer;
    private JLabel lblDetailProduct;
    private JLabel lblDetailWarrantyState;
    private JCheckBox chkDetailWarrantyCard;
    private JComboBox<String> comboDetailStatus;
    private JComboBox<User> comboDetailTech;
    private JTextField txtDetailCost;
    private JTextArea txtDetailNotes;

    private Complaint selectedComplaint = null;

    private JPanel createComplaintsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));

        // 1. Search Header Card
        JPanel searchCard = UITheme.createCard("Search & Filter Complaints");
        searchCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));

        searchCard.add(UITheme.createCaptionLabel("Complaint No:"));
        txtSearchComplaintNo = UITheme.createTextField(10);
        txtSearchComplaintNo.addActionListener(e -> performComplaintSearch());
        searchCard.add(txtSearchComplaintNo);

        searchCard.add(UITheme.createCaptionLabel("Order No:"));
        txtSearchOrderNo = UITheme.createTextField(10);
        txtSearchOrderNo.addActionListener(e -> performComplaintSearch());
        searchCard.add(txtSearchOrderNo);

        searchCard.add(UITheme.createCaptionLabel("Dispatch No:"));
        txtSearchDispatchNo = UITheme.createTextField(10);
        txtSearchDispatchNo.addActionListener(e -> performComplaintSearch());
        searchCard.add(txtSearchDispatchNo);

        searchCard.add(UITheme.createCaptionLabel("Channel:"));
        comboFilterSource = new JComboBox<>(new String[]{"All Channels", "CALL_CENTER", "EMAIL_HELPDESK", "FRONT_OFFICE_VISIT"});
        comboFilterSource.setFont(UITheme.FONT_REGULAR);
        comboFilterSource.setBackground(Color.WHITE);
        comboFilterSource.addActionListener(e -> performComplaintSearch());
        searchCard.add(comboFilterSource);

        JButton btnSearch = UITheme.createPrimaryButton("Search");
        btnSearch.addActionListener(e -> performComplaintSearch());
        searchCard.add(btnSearch);

        JButton btnReset = UITheme.createButton("View All", new Color(100, 116, 139));
        btnReset.addActionListener(e -> {
            txtSearchComplaintNo.setText("");
            txtSearchOrderNo.setText("");
            txtSearchDispatchNo.setText("");
            comboFilterSource.setSelectedIndex(0);
            reloadComplaintsTable(null);
        });
        searchCard.add(btnReset);

        panel.add(searchCard, BorderLayout.NORTH);

        // Center Content: Vertical Box containing Table Card and Detail Card
        JPanel contentBox = new JPanel();
        contentBox.setLayout(new javax.swing.BoxLayout(contentBox, javax.swing.BoxLayout.Y_AXIS));
        contentBox.setBackground(UITheme.BG_MAIN);

        // 2. Complaints Table Card
        JPanel tableCard = UITheme.createCard("All Lodged Complaints (Select a row to review & update)");
        tableCard.setLayout(new BorderLayout(8, 8));

        String[] columns = {"Complaint #", "Order #", "Dispatch #", "Customer", "Product", "Source", "Fault Type", "Warranty?", "Charge ($)", "Status", "Assigned Tech", "Lodge Date"};
        modelComplaints = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblComplaints = new JTable(modelComplaints);
        UITheme.styleTable(tblComplaints);
        tblComplaints.getSelectionModel().addListSelectionListener(e -> {
            int row = tblComplaints.getSelectedRow();
            if (row >= 0) {
                String compNo = (String) modelComplaints.getValueAt(row, 0);
                loadComplaintDetail(compNo);
            }
        });

        JScrollPane scrollTable = new JScrollPane(tblComplaints);
        scrollTable.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollTable.getViewport().setBackground(Color.WHITE);
        scrollTable.setPreferredSize(new Dimension(800, 240));
        scrollTable.setMinimumSize(new Dimension(800, 180));
        tableCard.add(scrollTable, BorderLayout.CENTER);

        contentBox.add(tableCard);
        contentBox.add(Box.createVerticalStrut(12));

        // 3. Detail / Update Panel (Strictly UPDATE, NO DELETE)
        JPanel detailCard = UITheme.createCard("Complaint Details & Resolution Update");
        detailCard.setLayout(new BorderLayout(10, 10));

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formGrid.add(UITheme.createCaptionLabel("Complaint No:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        lblDetailCompNo = new JLabel("-");
        lblDetailCompNo.setFont(UITheme.FONT_BOLD);
        lblDetailCompNo.setForeground(UITheme.PRIMARY);
        formGrid.add(lblDetailCompNo, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(UITheme.createCaptionLabel("Customer:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        lblDetailCustomer = new JLabel("-");
        lblDetailCustomer.setFont(UITheme.FONT_BOLD);
        formGrid.add(lblDetailCustomer, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formGrid.add(UITheme.createCaptionLabel("Product:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        lblDetailProduct = new JLabel("-");
        formGrid.add(lblDetailProduct, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(UITheme.createCaptionLabel("Warranty Status:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        lblDetailWarrantyState = new JLabel("-");
        formGrid.add(lblDetailWarrantyState, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formGrid.add(UITheme.createCaptionLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        comboDetailStatus = new JComboBox<>(new String[]{"Open", "In Progress", "Resolved", "Closed"});
        comboDetailStatus.setFont(UITheme.FONT_REGULAR);
        comboDetailStatus.setBackground(Color.WHITE);
        formGrid.add(comboDetailStatus, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(UITheme.createCaptionLabel("Assigned Tech:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        comboDetailTech = new JComboBox<>();
        comboDetailTech.setFont(UITheme.FONT_REGULAR);
        comboDetailTech.setBackground(Color.WHITE);
        loadTechList();
        formGrid.add(comboDetailTech, gbc);

        // Row 3: Warranty Card Checkbox & Service Charge with Calculator Button
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        formGrid.add(UITheme.createCaptionLabel("Warranty Card:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        chkDetailWarrantyCard = new JCheckBox("Valid Card Presented");
        chkDetailWarrantyCard.setFont(UITheme.FONT_BOLD);
        chkDetailWarrantyCard.setBackground(Color.WHITE);
        chkDetailWarrantyCard.addActionListener(e -> updateWarrantyStateDisplay());
        formGrid.add(chkDetailWarrantyCard, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(UITheme.createCaptionLabel("Service Charges ($):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        JPanel costBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        costBox.setOpaque(false);
        txtDetailCost = UITheme.createTextField(8, JTextField.RIGHT);
        txtDetailCost.setText("0.00");
        costBox.add(txtDetailCost);

        JButton btnCalcCharges = UITheme.createButton("Calculate Charges", new Color(14, 116, 144));
        btnCalcCharges.setToolTipText("Open Service Charges Calculator (CRS 3.4.3 / Use Case 11)");
        btnCalcCharges.addActionListener(e -> openServiceChargeCalculator());
        costBox.add(btnCalcCharges);

        JButton btnCheckWarranty = UITheme.createButton("Check Warranty", new Color(79, 70, 229));
        btnCheckWarranty.setToolTipText("Check warranty period and card validity (CRS 3.2.3)");
        btnCheckWarranty.addActionListener(e -> openWarrantyCheckDialog());
        costBox.add(btnCheckWarranty);

        formGrid.add(costBox, gbc);

        // Row 4: Resolution Notes
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        formGrid.add(UITheme.createCaptionLabel("Resolution Notes:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        txtDetailNotes = new JTextArea(3, 30);
        txtDetailNotes.setFont(UITheme.FONT_REGULAR);
        txtDetailNotes.setLineWrap(true);
        txtDetailNotes.setWrapStyleWord(true);
        JScrollPane notesScroll = new JScrollPane(txtDetailNotes);
        notesScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        formGrid.add(notesScroll, gbc);

        detailCard.add(formGrid, BorderLayout.CENTER);

        // Action Buttons at bottom of card (2 rows, 3 buttons each)
        JPanel bottomActionPanel = new JPanel();
        bottomActionPanel.setLayout(new javax.swing.BoxLayout(bottomActionPanel, javax.swing.BoxLayout.Y_AXIS));
        bottomActionPanel.setBackground(Color.WHITE);
        bottomActionPanel.setBorder(BorderFactory.createEmptyBorder(6, 4, 4, 4));

        JPanel noticeRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        noticeRow.setBackground(Color.WHITE);
        JLabel lblNoDeleteNotice = new JLabel("<html><span style='color:#dc2626; font-size:11px;'>* Note: System policy strictly prohibits deleting lodged complaints.</span></html>");
        noticeRow.add(lblNoDeleteNotice);
        bottomActionPanel.add(noticeRow);

        // Row 1 of buttons: 3 buttons
        JPanel row1Buttons = new JPanel(new GridLayout(1, 3, 12, 0));
        row1Buttons.setBackground(Color.WHITE);

        JButton btnAcceptComplaint = UITheme.createButton("Accept / Take Repair Job", new Color(13, 148, 136));
        btnAcceptComplaint.setToolTipText("Technician accepts and takes this ticket (Status changes to In Progress)");
        btnAcceptComplaint.addActionListener(e -> acceptComplaintAction());
        row1Buttons.add(btnAcceptComplaint);

        JButton btnAssignTechModal = UITheme.createButton("Assign Technician", new Color(79, 70, 229));
        btnAssignTechModal.setToolTipText("Assign technical staff to resolve this complaint");
        btnAssignTechModal.addActionListener(e -> openAssignTechnicianDialog());
        row1Buttons.add(btnAssignTechModal);

        JButton btnRequestEq = UITheme.createButton("Request Equipment", new Color(217, 119, 6));
        btnRequestEq.setToolTipText("Create spare parts / equipment requisition for this repair");
        btnRequestEq.addActionListener(e -> openEquipmentRequestDialog());
        row1Buttons.add(btnRequestEq);

        bottomActionPanel.add(row1Buttons);
        bottomActionPanel.add(Box.createVerticalStrut(8));

        // Row 2 of buttons: 3 buttons
        JPanel row2Buttons = new JPanel(new GridLayout(1, 3, 12, 0));
        row2Buttons.setBackground(Color.WHITE);

        JButton btnViewEqList = UITheme.createButton("View Requested Equipment", new Color(100, 116, 139));
        btnViewEqList.setToolTipText("View requested spare parts and equipment list for this ticket");
        btnViewEqList.addActionListener(e -> openViewEquipmentRequestsDialog());
        row2Buttons.add(btnViewEqList);

        JButton btnDeleteBlocked = UITheme.createDangerButton("Delete (Disabled)");
        btnDeleteBlocked.setEnabled(false);
        btnDeleteBlocked.setToolTipText("System policy strictly prohibits deleting lodged complaints (Records can only be updated)");
        row2Buttons.add(btnDeleteBlocked);

        JButton btnUpdate = UITheme.createSuccessButton("Save Complaint Update");
        btnUpdate.addActionListener(e -> updateSelectedComplaint());
        row2Buttons.add(btnUpdate);

        bottomActionPanel.add(row2Buttons);

        detailCard.add(bottomActionPanel, BorderLayout.SOUTH);

        contentBox.add(detailCard);
        panel.add(contentBox, BorderLayout.CENTER);

        reloadComplaintsTable(null);
        return UITheme.createFormContainer(
                "Technical Support & Service Charge Processing Form",
                "TRACK & RESOLVE COMPLAINTS",
                panel
        );
    }

    private void loadTechList() {
        comboDetailTech.removeAllItems();
        try {
            List<User> techs = userDAO.getTechnicians();
            for (User u : techs) {
                comboDetailTech.addItem(u);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }



    private void reloadComplaintsTable(List<Complaint> list) {
        modelComplaints.setRowCount(0);
        try {
            if (list == null) {
                list = complaintDAO.getAll();
            }
            for (Complaint c : list) {
                String warrantyText = (c.isHasWarrantyCard() && c.isUnderWarranty()) ? "FREE (Under Warranty)" : "Chargeable";
                modelComplaints.addRow(new Object[]{
                    c.getComplaintNumber(),
                    c.getOrderNumber(),
                    c.getDispatchNumber() != null ? c.getDispatchNumber() : "N/A",
                    c.getCustomerName(),
                    c.getProductName(),
                    c.getSource(),
                    c.getFaultType(),
                    warrantyText,
                    c.getEstimatedCost(),
                    c.getStatus(),
                    c.getTechName() != null ? c.getTechName() : "Unassigned",
                    c.getLodgeDate()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading complaints: " + ex.getMessage());
        }
    }

    private void performComplaintSearch() {
        String compNo = txtSearchComplaintNo.getText().trim();
        String orderNo = txtSearchOrderNo.getText().trim();
        String dispNo = txtSearchDispatchNo.getText().trim();
        String channelFilter = (comboFilterSource != null && comboFilterSource.getSelectedIndex() > 0)
                ? (String) comboFilterSource.getSelectedItem() : null;

        try {
            List<Complaint> list;
            if (!compNo.isEmpty()) {
                Complaint c = complaintDAO.getByComplaintNumber(compNo);
                list = (c != null) ? List.of(c) : List.of();
            } else if (!orderNo.isEmpty()) {
                list = complaintDAO.getByOrderNumber(orderNo);
            } else if (!dispNo.isEmpty()) {
                list = complaintDAO.getByDispatchNumber(dispNo);
            } else {
                list = complaintDAO.getAll();
            }

            if (channelFilter != null) {
                list = list.stream()
                        .filter(c -> channelFilter.equalsIgnoreCase(c.getSource()))
                        .toList();
            }
            reloadComplaintsTable(list);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage());
        }
    }

    private void loadComplaintDetail(String compNo) {
        try {
            selectedComplaint = complaintDAO.getByComplaintNumber(compNo);
            if (selectedComplaint != null) {
                lblDetailCompNo.setText(selectedComplaint.getComplaintNumber());
                lblDetailCustomer.setText(selectedComplaint.getCustomerName() + " (" + selectedComplaint.getCustomerPhone() + ")");
                lblDetailProduct.setText(selectedComplaint.getProductName());

                chkDetailWarrantyCard.setSelected(selectedComplaint.isHasWarrantyCard());

                boolean isFree = selectedComplaint.isHasWarrantyCard() && selectedComplaint.isUnderWarranty();
                lblDetailWarrantyState.setText(isFree ? "VALID WARRANTY (Free Service)" : "OUT OF WARRANTY / NO CARD (Charges Apply)");
                lblDetailWarrantyState.setForeground(isFree ? UITheme.STATUS_RESOLVED : UITheme.STATUS_OPEN);

                comboDetailStatus.setSelectedItem(selectedComplaint.getStatus());

                // Set tech
                for (int i = 0; i < comboDetailTech.getItemCount(); i++) {
                    User u = comboDetailTech.getItemAt(i);
                    if (selectedComplaint.getAssignedTechId() != null && u.getUserId() == selectedComplaint.getAssignedTechId()) {
                        comboDetailTech.setSelectedIndex(i);
                        break;
                    }
                }

                txtDetailCost.setText(selectedComplaint.getEstimatedCost() != null ? selectedComplaint.getEstimatedCost().toString() : "0.00");
                txtDetailNotes.setText(selectedComplaint.getResolutionNotes() != null ? selectedComplaint.getResolutionNotes() : "");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }



    private void updateSelectedComplaint() {
        if (selectedComplaint == null) {
            JOptionPane.showMessageDialog(this, "Please select a complaint from the table first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String newStatus = (String) comboDetailStatus.getSelectedItem();
            selectedComplaint.setStatus(newStatus);
            selectedComplaint.setHasWarrantyCard(chkDetailWarrantyCard.isSelected());
            User selectedTech = (User) comboDetailTech.getSelectedItem();
            if (selectedTech != null) {
                selectedComplaint.setAssignedTechId(selectedTech.getUserId());
            }

            try {
                selectedComplaint.setEstimatedCost(new BigDecimal(txtDetailCost.getText().trim()));
            } catch (Exception e) {
                selectedComplaint.setEstimatedCost(BigDecimal.ZERO);
            }

            String notes = txtDetailNotes.getText().trim();
            selectedComplaint.setResolutionNotes(notes);

            // If new status is Resolved or Closed, update resolution timestamp
            if ("Resolved".equalsIgnoreCase(newStatus) || "Closed".equalsIgnoreCase(newStatus)) {
                if (selectedComplaint.getResolvedDate() == null) {
                    selectedComplaint.setResolvedDate(new java.sql.Timestamp(System.currentTimeMillis()));
                }
            } else {
                selectedComplaint.setResolvedDate(null);
            }

            complaintDAO.update(selectedComplaint);
            JOptionPane.showMessageDialog(this,
                    "Complaint ticket " + selectedComplaint.getComplaintNumber() + " updated successfully!\n"
                    + "New Status: " + newStatus + "\n"
                    + "Service Charge: $" + selectedComplaint.getEstimatedCost() + "\n"
                    + (selectedComplaint.getResolvedDate() != null ? "Resolution Timestamp: " + selectedComplaint.getResolvedDate() : ""),
                    "Status & Resolution Saved", JOptionPane.INFORMATION_MESSAGE);
            reloadComplaintsTable(null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void acceptComplaintAction() {
        if (selectedComplaint == null) {
            JOptionPane.showMessageDialog(this, "Please select a complaint to accept from the list.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm accepting complaint ticket " + selectedComplaint.getComplaintNumber() + "?\nStatus will be changed to 'In Progress'.",
                "Accept Repair Job",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            selectedComplaint.setStatus("In Progress");
            comboDetailStatus.setSelectedItem("In Progress");

            // If user is a technician and ticket has no tech or current tech wants to claim it
            if ("TECH_SUPPORT".equals(currentUser.getRole())) {
                selectedComplaint.setAssignedTechId(currentUser.getUserId());
                for (int i = 0; i < comboDetailTech.getItemCount(); i++) {
                    User u = comboDetailTech.getItemAt(i);
                    if (u.getUserId() == currentUser.getUserId()) {
                        comboDetailTech.setSelectedIndex(i);
                        break;
                    }
                }
            }

            complaintDAO.update(selectedComplaint);
            JOptionPane.showMessageDialog(this,
                    "Technician accepted the repair job successfully!\nTicket: " + selectedComplaint.getComplaintNumber() + " -> Status: In Progress",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            reloadComplaintsTable(null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error accepting complaint: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAssignTechnicianDialog() {
        if (selectedComplaint == null) {
            JOptionPane.showMessageDialog(this, "Please select a complaint from the table to assign a technician.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Assign Repair Technician - Ticket: " + selectedComplaint.getComplaintNumber(), true);
        dialog.setSize(480, 280);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(15, 15));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 15, 20));

        form.add(new JLabel("Complaint Number:"));
        JLabel lblCompNo = new JLabel(selectedComplaint.getComplaintNumber());
        lblCompNo.setFont(UITheme.FONT_BOLD);
        lblCompNo.setForeground(UITheme.PRIMARY);
        form.add(lblCompNo);

        form.add(new JLabel("Customer:"));
        form.add(new JLabel(selectedComplaint.getCustomerName() + " (" + selectedComplaint.getProductName() + ")"));

        form.add(new JLabel("Select Technician:"));
        JComboBox<User> cmbTech = new JComboBox<>();
        try {
            List<User> techs = userDAO.getTechnicians();
            for (User u : techs) {
                cmbTech.addItem(u);
                if (selectedComplaint.getAssignedTechId() != null && u.getUserId() == selectedComplaint.getAssignedTechId()) {
                    cmbTech.setSelectedItem(u);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        form.add(cmbTech);

        form.add(new JLabel("Transition Status:"));
        JComboBox<String> cmbNewStatus = new JComboBox<>(new String[]{"In Progress", "Open"});
        form.add(cmbNewStatus);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnConfirm = UITheme.createPrimaryButton("Confirm Assignment");
        btnConfirm.addActionListener(e -> {
            User chosen = (User) cmbTech.getSelectedItem();
            if (chosen == null) {
                JOptionPane.showMessageDialog(dialog, "Please select a technician.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                // Check Technician Availability (Form 7 - UC 08: Display Overload Warning)
                int activeCount = complaintDAO.countActiveTicketsByTech(chosen.getUserId());
                final int overloadThreshold = 5;
                if (activeCount >= overloadThreshold) {
                    int confirm = JOptionPane.showConfirmDialog(dialog,
                            "Overload Warning: Technician " + chosen.getFullName()
                            + " currently has " + activeCount + " active tickets (Open / In Progress).\n"
                            + "Do you still want to assign this ticket to them?",
                            "Overload Warning",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                selectedComplaint.setAssignedTechId(chosen.getUserId());
                selectedComplaint.setStatus((String) cmbNewStatus.getSelectedItem());
                complaintDAO.update(selectedComplaint);

                comboDetailStatus.setSelectedItem(selectedComplaint.getStatus());
                for (int i = 0; i < comboDetailTech.getItemCount(); i++) {
                    if (comboDetailTech.getItemAt(i).getUserId() == chosen.getUserId()) {
                        comboDetailTech.setSelectedIndex(i);
                        break;
                    }
                }

                dialog.dispose();
                JOptionPane.showMessageDialog(this,
                        "Successfully assigned to technician: " + chosen.getFullName()
                        + "\nTicket: " + selectedComplaint.getComplaintNumber()
                        + "\nStatus: " + selectedComplaint.getStatus(),
                        "Assignment Complete", JOptionPane.INFORMATION_MESSAGE);
                reloadComplaintsTable(null);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Assignment failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnClose = UITheme.createSecondaryButton("Cancel");
        btnClose.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnConfirm);
        btnPanel.add(btnClose);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void openEquipmentRequestDialog() {
        if (selectedComplaint == null) {
            JOptionPane.showMessageDialog(this, "Please select a complaint before creating an equipment request.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Equipment / Spare Parts Requisition - Ticket: " + selectedComplaint.getComplaintNumber(), true);
        dialog.setSize(540, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(12, 12));

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        form.add(new JLabel("Complaint No:"));
        JLabel lblComp = new JLabel(selectedComplaint.getComplaintNumber() + " - " + selectedComplaint.getProductName());
        lblComp.setFont(UITheme.FONT_BOLD);
        form.add(lblComp);

        form.add(new JLabel("Equipment / Part:"));
        JComboBox<Object> cmbEquipment = new JComboBox<>();
        try {
            List<Component> components = componentDAO.getAll();
            for (Component cp : components) {
                cmbEquipment.addItem(cp);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        cmbEquipment.addItem("Other (Custom Specification)");
        cmbEquipment.setEditable(true);
        form.add(cmbEquipment);

        form.add(new JLabel("Quantity:"));
        JTextField txtQty = new JTextField("1");
        form.add(txtQty);

        form.add(new JLabel("Unit Price ($):"));
        JTextField txtUnitCost = new JTextField("35.00");
        form.add(txtUnitCost);

        // Auto update unit cost when component is selected
        cmbEquipment.addActionListener(ev -> {
            Object sel = cmbEquipment.getSelectedItem();
            if (sel instanceof Component cp) {
                txtUnitCost.setText(cp.getUnitPrice().toString());
            }
        });
        if (cmbEquipment.getItemCount() > 0 && cmbEquipment.getItemAt(0) instanceof Component cp0) {
            txtUnitCost.setText(cp0.getUnitPrice().toString());
        }

        form.add(new JLabel("Urgency Level:"));
        JComboBox<String> cmbUrgency = new JComboBox<>(new String[]{"Medium", "Urgent", "Critical", "Low"});
        form.add(cmbUrgency);

        form.add(new JLabel("Requisition Reason:"));
        JTextField txtReason = new JTextField("Replace damaged internal circuit component");
        form.add(txtReason);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnSubmit = UITheme.createPrimaryButton("Submit Equipment Request");
        btnSubmit.addActionListener(e -> {
            String eqName = cmbEquipment.getSelectedItem() != null ? cmbEquipment.getSelectedItem().toString().trim() : "";
            if (eqName.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter equipment / part name.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int qty = 1;
            try {
                qty = Integer.parseInt(txtQty.getText().trim());
                if (qty <= 0) qty = 1;
            } catch (Exception ex) {
                qty = 1;
            }

            BigDecimal unitCost = BigDecimal.ZERO;
            try {
                unitCost = new BigDecimal(txtUnitCost.getText().trim());
            } catch (Exception ex) {
                unitCost = BigDecimal.ZERO;
            }
            BigDecimal totalCost = unitCost.multiply(BigDecimal.valueOf(qty));

            try {
                EquipmentRequest req = new EquipmentRequest();
                req.setComplaintId(selectedComplaint.getComplaintId());
                int techId = (selectedComplaint.getAssignedTechId() != null && selectedComplaint.getAssignedTechId() > 0)
                        ? selectedComplaint.getAssignedTechId() : currentUser.getUserId();
                req.setRequestedByTechId(techId);
                req.setEquipmentName(eqName);
                req.setQuantity(qty);
                req.setUnitCost(unitCost);
                req.setTotalCost(totalCost);
                req.setUrgency((String) cmbUrgency.getSelectedItem());
                req.setReason(txtReason.getText().trim());
                req.setStatus("Pending");

                equipmentRequestDAO.insert(req);

                dialog.dispose();
                JOptionPane.showMessageDialog(this,
                        "Equipment request created successfully!\nRequest Code: " + req.getRequestCode()
                        + "\nItem: " + req.getEquipmentName() + " (Qty: " + req.getQuantity() + ")"
                        + "\nTotal Cost: $" + totalCost,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Failed to create equipment request: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnClose = UITheme.createSecondaryButton("Close");
        btnClose.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnSubmit);
        btnPanel.add(btnClose);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void openViewEquipmentRequestsDialog() {
        if (selectedComplaint == null) {
            JOptionPane.showMessageDialog(this, "Please select a complaint to view equipment requests.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Requisition Requests for Ticket: " + selectedComplaint.getComplaintNumber(), true);
        dialog.setSize(750, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        String[] cols = {"ID", "Req Code", "Equipment / Part Name", "Quantity", "Unit Cost ($)", "Total Cost ($)", "Urgency", "Status", "Request Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);

        try {
            List<EquipmentRequest> list = equipmentRequestDAO.getByComplaintId(selectedComplaint.getComplaintId());
            for (EquipmentRequest r : list) {
                model.addRow(new Object[]{
                    r.getRequestId(),
                    r.getRequestCode(),
                    r.getEquipmentName(),
                    r.getQuantity(),
                    r.getUnitCost(),
                    r.getTotalCost(),
                    r.getUrgency(),
                    r.getStatus(),
                    r.getRequestDate()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topBar.setBackground(UITheme.BG_MAIN);
        JLabel lblInfo = new JLabel("Total equipment / parts requisitions: " + model.getRowCount());
        lblInfo.setFont(UITheme.FONT_BOLD);
        topBar.add(lblInfo);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton btnApprove = UITheme.createButton("Approve Equipment Requisition", new Color(16, 185, 129));
        btnApprove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Please select a request row to approve.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int reqId = (int) model.getValueAt(row, 0);
            String reqCode = (String) model.getValueAt(row, 1);
            try {
                equipmentRequestDAO.updateStatus(reqId, "Approved", currentUser.getUserId());
                model.setValueAt("Approved", row, 7);
                JOptionPane.showMessageDialog(dialog, "Requisition approved: " + reqCode, "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Approval error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnClose = UITheme.createSecondaryButton("Close");
        btnClose.addActionListener(e -> dialog.dispose());

        bottomBar.add(btnApprove);
        bottomBar.add(btnClose);

        dialog.add(topBar, BorderLayout.NORTH);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(bottomBar, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void updateWarrantyStateDisplay() {
        if (selectedComplaint == null) return;
        boolean hasCard = chkDetailWarrantyCard.isSelected();
        selectedComplaint.setHasWarrantyCard(hasCard);
        boolean isFree = hasCard && selectedComplaint.isUnderWarranty();
        lblDetailWarrantyState.setText(isFree ? "VALID WARRANTY (Free Service)" : "OUT OF WARRANTY / NO CARD (Charges Apply)");
        lblDetailWarrantyState.setForeground(isFree ? UITheme.STATUS_RESOLVED : UITheme.STATUS_OPEN);
    }

    private void openWarrantyCheckDialog() {
        if (selectedComplaint == null) {
            JOptionPane.showMessageDialog(this, "Please select a complaint from the table first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Dispatch d = null;
            if (selectedComplaint.getDispatchId() != null && selectedComplaint.getDispatchId() > 0) {
                d = dispatchDAO.getByDispatchNumber(selectedComplaint.getDispatchNumber());
            } else if (selectedComplaint.getOrderId() > 0) {
                d = dispatchDAO.getByOrderId(selectedComplaint.getOrderId());
            }

            StringBuilder msg = new StringBuilder();
            msg.append("=== WARRANTY VALIDATION DETAILS ===\n\n");
            msg.append("Complaint No: ").append(selectedComplaint.getComplaintNumber()).append("\n");
            msg.append("Customer: ").append(selectedComplaint.getCustomerName()).append("\n");
            msg.append("Product: ").append(selectedComplaint.getProductName()).append("\n");
            msg.append("Order No: ").append(selectedComplaint.getOrderNumber()).append("\n");

            boolean underWarr = false;
            if (d != null) {
                underWarr = d.isCurrentlyUnderWarranty();
                msg.append("Dispatch No: ").append(d.getDispatchNumber()).append("\n");
                msg.append("Warranty Card No: ").append(d.getWarrantyCardNo()).append("\n");
                msg.append("Warranty Duration: ").append(d.getWarrantyPeriodMonths()).append(" Months\n");
                msg.append("Start Date: ").append(d.getWarrantyStartDate()).append("\n");
                msg.append("End Date: ").append(d.getWarrantyEndDate()).append("\n");
                msg.append("Currently In Active Period: ").append(underWarr ? "YES" : "NO (Expired)").append("\n");
            } else {
                msg.append("Dispatch Record: NOT FOUND (Considered Out of Warranty)\n");
            }

            boolean hasCard = chkDetailWarrantyCard.isSelected();
            msg.append("Physical Warranty Card Presented: ").append(hasCard ? "YES (Verified)" : "NO (Missing / Not Presented)").append("\n\n");

            if (underWarr && hasCard) {
                msg.append("FINAL ASSESSMENT: Covered under 100% Free Warranty Service.\nService Charges: $0.00\n");
            } else {
                msg.append("FINAL ASSESSMENT: Out of Warranty / Missing Card Policy Applies.\nRepair & Part Replacement fees are CHARGEABLE.\n");
            }

            int choice = JOptionPane.showOptionDialog(this,
                    msg.toString(),
                    "Warranty & Card Inspection (CRS 3.2.3 & 3.4.3)",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    new Object[]{"Open Charge Calculator", "Close"},
                    "Close");

            if (choice == 0) {
                openServiceChargeCalculator();
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error checking warranty: " + ex.getMessage());
        }
    }

    private void openServiceChargeCalculator() {
        if (selectedComplaint == null) {
            JOptionPane.showMessageDialog(this, "Please select a complaint from the table first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean hasCard = chkDetailWarrantyCard.isSelected();
        boolean isUnderWarranty = selectedComplaint.isUnderWarranty();

        // Build interactive calculator dialog
        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Service Charge Calculator (Out of Warranty / No Card)", true);
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblDiagFee = new JLabel("Base Diagnostic Fee ($):");
        JTextField txtDiagFee = new JTextField("25.00");

        JLabel lblLaborFee = new JLabel("Technician Labor Fee ($):");
        JTextField txtLaborFee = new JTextField("30.00");

        JLabel lblPartsCost = new JLabel("Spare Parts Cost ($):");
        JTextField txtPartsCost = new JTextField("45.00");

        JLabel lblTax = new JLabel("GST / Service Tax (10%):");
        JTextField txtTax = new JTextField("10.00");
        txtTax.setEditable(false);

        JLabel lblTotal = new JLabel("Calculated Total ($):");
        JLabel lblTotalVal = new JLabel("$110.00");
        lblTotalVal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotalVal.setForeground(new Color(220, 38, 38));

        JComboBox<String> cmbFaultCategory = new JComboBox<>(new String[]{
            "IC / Motherboard Replacement ($45.00 parts)",
            "Speaker / Microphone Audio Repair ($20.00 parts)",
            "Keypad / Touchscreen Fault ($35.00 parts)",
            "Answering Machine / Memory Module ($55.00 parts)",
            "Power Adapter & Surge Damage ($25.00 parts)",
            "Firmware Reset & Inspection Only ($0.00 parts)"
        });

        cmbFaultCategory.addActionListener(e -> {
            int idx = cmbFaultCategory.getSelectedIndex();
            switch (idx) {
                case 0 -> txtPartsCost.setText("45.00");
                case 1 -> txtPartsCost.setText("20.00");
                case 2 -> txtPartsCost.setText("35.00");
                case 3 -> txtPartsCost.setText("55.00");
                case 4 -> txtPartsCost.setText("25.00");
                case 5 -> txtPartsCost.setText("0.00");
            }
        });

        java.awt.event.ActionListener recalc = ev -> {
            try {
                double diag = Double.parseDouble(txtDiagFee.getText().trim());
                double labor = Double.parseDouble(txtLaborFee.getText().trim());
                double parts = Double.parseDouble(txtPartsCost.getText().trim());
                double subtotal = diag + labor + parts;
                double tax = subtotal * 0.10;
                double total = subtotal + tax;
                txtTax.setText(String.format("%.2f", tax));
                lblTotalVal.setText(String.format("$%.2f", total));
                lblTotalVal.setForeground(new Color(220, 38, 38));
            } catch (Exception ex) {
                lblTotalVal.setText("Invalid input");
            }
        };

        javax.swing.event.DocumentListener docListener = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { recalc.actionPerformed(null); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { recalc.actionPerformed(null); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { recalc.actionPerformed(null); }
        };
        txtDiagFee.getDocument().addDocumentListener(docListener);
        txtLaborFee.getDocument().addDocumentListener(docListener);
        txtPartsCost.getDocument().addDocumentListener(docListener);

        txtDiagFee.addActionListener(recalc);
        txtLaborFee.addActionListener(recalc);
        txtPartsCost.addActionListener(recalc);
        cmbFaultCategory.addActionListener(recalc);

        form.add(new JLabel("Fault Category:"));
        form.add(cmbFaultCategory);
        form.add(lblDiagFee);
        form.add(txtDiagFee);
        form.add(lblLaborFee);
        form.add(txtLaborFee);
        form.add(lblPartsCost);
        form.add(txtPartsCost);
        form.add(lblTax);
        form.add(txtTax);
        form.add(lblTotal);
        form.add(lblTotalVal);

        // Pre-fill calculation
        recalc.actionPerformed(null);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnApply = UITheme.createPrimaryButton("Apply to Complaint Bill");
        btnApply.addActionListener(e -> {
            try {
                double diag = Double.parseDouble(txtDiagFee.getText().trim());
                double labor = Double.parseDouble(txtLaborFee.getText().trim());
                double parts = Double.parseDouble(txtPartsCost.getText().trim());
                if (diag < 0 || labor < 0 || parts < 0) {
                    JOptionPane.showMessageDialog(dialog, "Fees cannot be negative.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                double total = (diag + labor + parts) * 1.10;
                txtDetailCost.setText(String.format(java.util.Locale.US, "%.2f", total));
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Service charge updated to $" + txtDetailCost.getText() + "!\nClick 'Save Complaint Update' to save to database.", "Charge Applied", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numeric fees: " + ex.getMessage());
            }
        });

        JButton btnClose = UITheme.createSecondaryButton("Cancel");
        btnClose.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnApply);
        btnPanel.add(btnClose);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ==========================================
    // 2. LODGE NEW COMPLAINT PANEL
    // ==========================================
    // Controls matching Interface Design Document (IDD):
    // Labels: Complaint ID, Order No, Dispatch No, Customer ID, Fault Description
    // TextBoxes: txtComplaintID (Read-only/Auto-generated), txtOrderNo, txtDispatchNo, txtCustomerID
    // RichTextBox / TextArea: txtFaultDescription (Multi-line issue details)
    // Command Buttons: btnSave ('Save Ticket'), btnClear ('Clear')
    private JTextField txtComplaintID;
    private JTextField txtOrderNo;
    private JTextField txtDispatchNo;
    private JTextField txtCustomerID;
    private JTextArea txtFaultDescription;
    private JButton btnSave;
    private JButton btnClear;

    // Additional telecom support details
    private JLabel lblLodgeCustomer;
    private JLabel lblLodgeProduct;
    private JLabel lblLodgeWarrantyPeriod;
    private JLabel lblLodgeWarrantyStatus;
    private JCheckBox chkHasWarrantyCard;
    private JComboBox<String> comboSource;
    private JTextField txtLodgeFaultType;
    private JTextField txtLodgeEstimatedCost;
    private JComboBox<User> comboLodgeTech;

    private Order foundOrder = null;
    private Dispatch foundDispatch = null;
    private Customer foundCustomer = null;

    private JPanel createLodgeComplaintPanel() {
        JPanel rootPanel = new JPanel(new BorderLayout(15, 15));
        rootPanel.setBackground(UITheme.BG_MAIN);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Sub-Tab 1: Lodge Complaint Form (Wireframe)
        JPanel cardWrapper = new JPanel(new BorderLayout());
        cardWrapper.setBackground(Color.WHITE);
        cardWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(27, 43, 75), 3),
                BorderFactory.createEmptyBorder(0, 0, 15, 0)
        ));

        // Header matching Wireframe: "Call Center - Lodge Complaint & Track System"
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(27, 43, 75)); // Dark Navy
        headerPanel.setPreferredSize(new Dimension(800, 52));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblTitle = new JLabel("Call Center - Lodge Complaint & Track System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        cardWrapper.add(headerPanel, BorderLayout.NORTH);

        // Form Center Container
        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.setBackground(Color.WHITE);

        // Section Title: LODGE NEW COMPLAINT
        JLabel lblSectionTitle = new JLabel("LODGE NEW COMPLAINT", SwingConstants.CENTER);
        lblSectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblSectionTitle.setForeground(new Color(30, 41, 59));
        lblSectionTitle.setBorder(BorderFactory.createEmptyBorder(18, 10, 14, 10));
        centerContainer.add(lblSectionTitle, BorderLayout.NORTH);

        // Form Grid
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setBackground(Color.WHITE);
        formGrid.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Complaint ID (Col 0, 1) and Order No (Col 2, 3)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        JLabel lblComp = UITheme.createCaptionLabel("Complaint ID:");
        formGrid.add(lblComp, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        txtComplaintID = UITheme.createReadOnlyTextField(15, JTextField.CENTER);
        txtComplaintID.setName("txtComplaintID");
        txtComplaintID.setText(getPreviewComplaintID());
        formGrid.add(txtComplaintID, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        JLabel lblOrder = UITheme.createCaptionLabel("Order No:");
        formGrid.add(lblOrder, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        JPanel orderBox = new JPanel(new BorderLayout(5, 0));
        orderBox.setBackground(Color.WHITE);
        txtOrderNo = UITheme.createTextField(12, JTextField.CENTER);
        txtOrderNo.setName("txtOrderNo");
        txtOrderNo.setText("ORD-2026-001");
        JButton btnFindOrder = UITheme.createPrimaryButton("Lookup");
        btnFindOrder.setToolTipText("Lookup Order details");
        btnFindOrder.addActionListener(e -> verifyByOrderNo());
        orderBox.add(txtOrderNo, BorderLayout.CENTER);
        orderBox.add(btnFindOrder, BorderLayout.EAST);
        formGrid.add(orderBox, gbc);

        // Row 1: Dispatch No (Col 0, 1) and Customer ID (Col 2, 3)
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        JLabel lblDisp = UITheme.createCaptionLabel("Dispatch No:");
        formGrid.add(lblDisp, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JPanel dispBox = new JPanel(new BorderLayout(5, 0));
        dispBox.setBackground(Color.WHITE);
        txtDispatchNo = UITheme.createTextField(12, JTextField.CENTER);
        txtDispatchNo.setName("txtDispatchNo");
        txtDispatchNo.setText("DSP-2026-001");
        JButton btnFindDisp = UITheme.createPrimaryButton("Lookup");
        btnFindDisp.setToolTipText("Lookup Dispatch details");
        btnFindDisp.addActionListener(e -> verifyByDispatchNo());
        dispBox.add(txtDispatchNo, BorderLayout.CENTER);
        dispBox.add(btnFindDisp, BorderLayout.EAST);
        formGrid.add(dispBox, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        JLabel lblCust = UITheme.createCaptionLabel("Customer ID:");
        formGrid.add(lblCust, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        txtCustomerID = UITheme.createReadOnlyTextField(15, JTextField.CENTER);
        txtCustomerID.setName("txtCustomerID");
        txtCustomerID.setText("CUST-1001");
        formGrid.add(txtCustomerID, gbc);

        // Row 2: Customer info summary & Product info summary
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        JLabel lblCustDetailsTitle = new JLabel("Customer Info:");
        lblCustDetailsTitle.setFont(UITheme.FONT_SMALL);
        lblCustDetailsTitle.setForeground(UITheme.TEXT_MUTED);
        formGrid.add(lblCustDetailsTitle, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        lblLodgeCustomer = new JLabel("(Ready for verification)");
        lblLodgeCustomer.setFont(UITheme.FONT_BOLD);
        lblLodgeCustomer.setForeground(UITheme.PRIMARY);
        formGrid.add(lblLodgeCustomer, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        JLabel lblProdDetailsTitle = new JLabel("Product Info:");
        lblProdDetailsTitle.setFont(UITheme.FONT_SMALL);
        lblProdDetailsTitle.setForeground(UITheme.TEXT_MUTED);
        formGrid.add(lblProdDetailsTitle, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        lblLodgeProduct = new JLabel("(Ready for verification)");
        lblLodgeProduct.setFont(UITheme.FONT_BOLD);
        lblLodgeProduct.setForeground(UITheme.PRIMARY);
        formGrid.add(lblLodgeProduct, gbc);

        // Row 3: Warranty info & card checkbox
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        JLabel lblWarrCard = new JLabel("Warranty Card:");
        lblWarrCard.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        formGrid.add(lblWarrCard, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        chkHasWarrantyCard = new JCheckBox("Card presented by customer");
        chkHasWarrantyCard.setFont(UITheme.FONT_BOLD);
        chkHasWarrantyCard.setSelected(true);
        chkHasWarrantyCard.addActionListener(e -> evaluateWarrantyCharge());
        formGrid.add(chkHasWarrantyCard, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        JLabel lblWarrState = new JLabel("Warranty Status:");
        lblWarrState.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        formGrid.add(lblWarrState, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        lblLodgeWarrantyStatus = new JLabel("Checking warranty coverage...");
        lblLodgeWarrantyStatus.setFont(UITheme.FONT_BOLD);
        lblLodgeWarrantyStatus.setForeground(UITheme.STATUS_RESOLVED);
        formGrid.add(lblLodgeWarrantyStatus, gbc);

        // Row 4: Fault Type & Channel
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        JLabel lblFaultType = new JLabel("Fault Category:");
        lblFaultType.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        formGrid.add(lblFaultType, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        txtLodgeFaultType = UITheme.createTextField(15);
        txtLodgeFaultType.setText("Answering Machine Failure");
        formGrid.add(txtLodgeFaultType, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        JLabel lblSource = new JLabel("Intake Channel:");
        lblSource.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        formGrid.add(lblSource, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        comboSource = new JComboBox<>(new String[]{
            "CALL_CENTER (Customer Helpdesk Call)",
            "EMAIL_HELPDESK (helpdesk@tele-comsupport.com)",
            "FRONT_OFFICE_VISIT (Premises visit)"
        });
        comboSource.setFont(UITheme.FONT_REGULAR);
        formGrid.add(comboSource, gbc);

        // Row 5: Fault Description (Full Width Multi-line RichTextBox/TextArea)
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        JLabel lblDesc = new JLabel("Fault Description:");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        formGrid.add(lblDesc, gbc);

        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        txtFaultDescription = new JTextArea(4, 30);
        txtFaultDescription.setName("txtFaultDescription");
        txtFaultDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtFaultDescription.setLineWrap(true);
        txtFaultDescription.setWrapStyleWord(true);
        txtFaultDescription.setText("Answering machine voice recording feature fails to save messages after power interruption.");
        JScrollPane scrollDesc = new JScrollPane(txtFaultDescription);
        scrollDesc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(91, 142, 196), 2),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        formGrid.add(scrollDesc, gbc);

        // Row 6: Technician Assignment & Service Charge
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 1; gbc.weightx = 0.0;
        JLabel lblTech = new JLabel("Assign Tech:");
        lblTech.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        formGrid.add(lblTech, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        comboLodgeTech = new JComboBox<>();
        try {
            for (User u : userDAO.getTechnicians()) comboLodgeTech.addItem(u);
        } catch (Exception ex) { ex.printStackTrace(); }
        formGrid.add(comboLodgeTech, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        JLabel lblCost = UITheme.createCaptionLabel("Service Charge ($):");
        formGrid.add(lblCost, gbc);

        gbc.gridx = 3; gbc.weightx = 1.0;
        txtLodgeEstimatedCost = UITheme.createTextField(10, JTextField.RIGHT);
        txtLodgeEstimatedCost.setText("0.00");
        formGrid.add(txtLodgeEstimatedCost, gbc);

        centerContainer.add(formGrid, BorderLayout.CENTER);
        cardWrapper.add(centerContainer, BorderLayout.CENTER);

        // Command Buttons Panel: btnSave ('Save Ticket'), btnClear ('Clear')
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 12));
        btnPanel.setBackground(Color.WHITE);

        btnSave = UITheme.createPrimaryButton("Save Ticket");
        btnSave.setName("btnSave");
        btnSave.setPreferredSize(new Dimension(170, 38));
        btnSave.addActionListener(e -> submitNewComplaint());

        btnClear = UITheme.createSecondaryButton("Clear");
        btnClear.setName("btnClear");
        btnClear.setPreferredSize(new Dimension(150, 38));
        btnClear.addActionListener(e -> clearLodgeForm());

        btnPanel.add(btnSave);
        btnPanel.add(btnClear);

        // Dedicated helper button for Back End Mail Team: simulate/auto-fill incoming email from helpdesk@tele-comsupport.com
        JButton btnSimulateEmail = UITheme.createButton("Simulate Helpdesk Email Ticket", new Color(14, 116, 144));
        btnSimulateEmail.setToolTipText("Load email received at helpdesk@tele-comsupport.com into complaint ticket form");
        btnSimulateEmail.setPreferredSize(new Dimension(250, 38));
        btnSimulateEmail.addActionListener(e -> loadSampleHelpdeskEmail());
        btnPanel.add(btnSimulateEmail);

        cardWrapper.add(btnPanel, BorderLayout.SOUTH);

        // Pre-verify with sample order/dispatch on load
        verifyByOrderNo();

        // Integrate TabbedPane:
        // Tab 1: Lodge New Complaint (Form 5.2)
        // Tab 2: Thống kê & Báo cáo Hiệu suất Nhân viên theo tháng/kỳ (Technician Performance Analytics)
        JTabbedPane tabbedLodge = new JTabbedPane();
        tabbedLodge.setFont(UITheme.FONT_BOLD);
        tabbedLodge.addTab("Lodge Complaint Portal", UITheme.createScrollableTab(cardWrapper));
        tabbedLodge.addTab("Monthly Technician Performance Report", UITheme.createScrollableTab(createTechnicianPerformanceSubPanel()));

        rootPanel.add(tabbedLodge, BorderLayout.CENTER);
        return rootPanel;
    }

    private String getPreviewComplaintID() {
        try {
            return complaintDAO.getNextSequentialComplaintNumber() + " (Auto)";
        } catch (Exception ex) {
            return "CMP-00001 (Auto)";
        }
    }

    private void verifyByOrderNo() {
        String ordNum = txtOrderNo.getText().trim();
        if (ordNum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Order Number.", "Input Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            foundOrder = orderDAO.getByOrderNumber(ordNum);
            if (foundOrder != null) {
                foundDispatch = dispatchDAO.getByOrderId(foundOrder.getOrderId());
                foundCustomer = customerDAO.getById(foundOrder.getCustomerId());
                applyVerifiedData();
            } else {
                JOptionPane.showMessageDialog(this, "No order found matching: " + ordNum, "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lookup error: " + ex.getMessage());
        }
    }

    private void verifyByDispatchNo() {
        String dispNum = txtDispatchNo.getText().trim();
        if (dispNum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Dispatch Number.", "Input Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            foundDispatch = dispatchDAO.getByDispatchNumber(dispNum);
            if (foundDispatch != null) {
                foundOrder = orderDAO.getById(foundDispatch.getOrderId());
                foundCustomer = customerDAO.getById(foundOrder.getCustomerId());
                applyVerifiedData();
            } else {
                JOptionPane.showMessageDialog(this, "No dispatch found matching: " + dispNum, "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lookup error: " + ex.getMessage());
        }
    }

    private void applyVerifiedData() {
        if (foundOrder != null) {
            txtOrderNo.setText(foundOrder.getOrderNumber());
            txtCustomerID.setText("CUST-" + foundOrder.getCustomerId());
            lblLodgeCustomer.setText(foundOrder.getCustomerName() + " (" + foundOrder.getCustomerPhone() + ")");
            lblLodgeProduct.setText(foundOrder.getProductName() + " [" + foundOrder.getProductCode() + "]");
        }
        if (foundDispatch != null) {
            txtDispatchNo.setText(foundDispatch.getDispatchNumber());
        }
        evaluateWarrantyCharge();
    }

    private void clearLodgeForm() {
        txtFaultDescription.setText("");
        txtLodgeFaultType.setText("");
        txtOrderNo.setText("");
        txtDispatchNo.setText("");
        txtCustomerID.setText("");
        lblLodgeCustomer.setText("-");
        lblLodgeProduct.setText("-");
        lblLodgeWarrantyStatus.setText("Enter Order/Dispatch to check");
        txtLodgeEstimatedCost.setText("0.00");
        foundOrder = null;
        foundDispatch = null;
        foundCustomer = null;
        txtComplaintID.setText(getPreviewComplaintID());
    }

    private void loadSampleHelpdeskEmail() {
        comboSource.setSelectedIndex(1); // EMAIL_HELPDESK (helpdesk@tele-comsupport.com)
        txtOrderNo.setText("ORD-1002");
        verifyByOrderNo();
        txtLodgeFaultType.setText("PBX Call Disconnection Issue");
        txtFaultDescription.setText("[Email received via helpdesk@tele-comsupport.com]\nSender: techsupport@globaltelecom.com\nSubject: Urgent: PBX terminal drops calls after 30 seconds\nBody:\nDear Support Team, our office terminal is constantly disconnecting calls during transfers. Please dispatch technician to inspect hardware IC.");
        JOptionPane.showMessageDialog(this,
                "Email received at helpdesk@tele-comsupport.com has been parsed and loaded into the ticket form!\nReady to save complaint.",
                "Email Processed",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void evaluateWarrantyCharge() {
        if (foundDispatch == null) {
            lblLodgeWarrantyStatus.setText("Charges may apply (No dispatch / warranty record)");
            lblLodgeWarrantyStatus.setForeground(UITheme.STATUS_OPEN);
            return;
        }

        boolean underWarr = foundDispatch.isCurrentlyUnderWarranty();
        boolean hasCard = chkHasWarrantyCard.isSelected();

        if (underWarr && hasCard) {
            lblLodgeWarrantyStatus.setText("FREE SERVICE (Under warranty + card presented)");
            lblLodgeWarrantyStatus.setForeground(UITheme.STATUS_RESOLVED);
            txtLodgeEstimatedCost.setText("0.00");
        } else {
            lblLodgeWarrantyStatus.setText("CHARGEABLE SERVICE (" + (!underWarr ? "Warranty expired" : "No warranty card presented") + ")");
            lblLodgeWarrantyStatus.setForeground(UITheme.STATUS_OPEN);
            if ("0.00".equals(txtLodgeEstimatedCost.getText())) {
                txtLodgeEstimatedCost.setText("45.00"); // default diagnostic and repair fee
            }
        }
    }

    private void submitNewComplaint() {
        if (foundOrder == null) {
            // Attempt to look up by txtOrderNo or txtDispatchNo
            verifyByOrderNo();
            if (foundOrder == null) {
                JOptionPane.showMessageDialog(this, "Please verify a valid Order No or Dispatch No first.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        String fault = txtLodgeFaultType.getText().trim();
        String desc = txtFaultDescription.getText().trim();
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter fault description.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (fault.isEmpty()) {
            fault = "Telecom Equipment Fault";
        }

        try {
            Complaint cmp = new Complaint();
            cmp.setOrderId(foundOrder.getOrderId());
            if (foundDispatch != null) {
                cmp.setDispatchId(foundDispatch.getDispatchId());
            }
            cmp.setCustomerId(foundOrder.getCustomerId());

            String sourceStr = (String) comboSource.getSelectedItem();
            if (sourceStr != null && sourceStr.startsWith("EMAIL")) {
                cmp.setSource("EMAIL_HELPDESK");
            } else if (sourceStr != null && sourceStr.startsWith("CALL")) {
                cmp.setSource("CALL_CENTER");
            } else {
                cmp.setSource("FRONT_OFFICE");
            }

            cmp.setFaultType(fault);
            cmp.setDescription(desc);
            cmp.setHasWarrantyCard(chkHasWarrantyCard.isSelected());
            boolean underWarr = (foundDispatch != null && foundDispatch.isCurrentlyUnderWarranty());
            cmp.setUnderWarranty(underWarr);

            try {
                cmp.setEstimatedCost(new BigDecimal(txtLodgeEstimatedCost.getText().trim()));
            } catch (Exception e) {
                cmp.setEstimatedCost(BigDecimal.ZERO);
            }

            cmp.setStatus("Open");
            User tech = (User) comboLodgeTech.getSelectedItem();
            if (tech != null) cmp.setAssignedTechId(tech.getUserId());

            String assignedCompNo = complaintDAO.insert(cmp);

            JOptionPane.showMessageDialog(this,
                    "Complaint Lodged Successfully!\n\nGenerated Complaint Number: " + assignedCompNo
                    + "\nCustomer: " + foundOrder.getCustomerName()
                    + "\nProduct: " + foundOrder.getProductName()
                    + "\nWarranty: " + (cmp.isHasWarrantyCard() && cmp.isUnderWarranty() ? "Free of charge" : "Fee: $" + cmp.getEstimatedCost()),
                    "Complaint Registered",
                    JOptionPane.INFORMATION_MESSAGE);

            // Refresh ID preview & complaints table
            txtComplaintID.setText(getPreviewComplaintID());
            reloadComplaintsTable(null);
            showView("COMPLAINTS");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to lodge complaint: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // 3. ORDER MANAGEMENT PANEL
    // ==========================================
    private DefaultTableModel modelOrders;
    private JTable tblOrders;
    private JComboBox<Customer> comboOrderCustomer;
    private JComboBox<Product> comboOrderProduct;
    private JTextField txtOrderQty;
    private JTextField txtOrderNotes;

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form to add order
        JPanel formCard = UITheme.createCard("Add New Order (Dispatch & Order Dept)");
        formCard.setLayout(new BorderLayout(10, 8));

        JPanel orderInputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        orderInputs.setOpaque(false);

        comboOrderCustomer = new JComboBox<>();
        comboOrderProduct = new JComboBox<>();
        loadCustomerAndProductCombos();

        orderInputs.add(new JLabel("Customer:"));
        orderInputs.add(comboOrderCustomer);

        orderInputs.add(new JLabel("Product:"));
        orderInputs.add(comboOrderProduct);

        orderInputs.add(new JLabel("Qty:"));
        txtOrderQty = UITheme.createTextField(4, JTextField.RIGHT);
        txtOrderQty.setText("1");
        orderInputs.add(txtOrderQty);

        orderInputs.add(new JLabel("Notes:"));
        txtOrderNotes = UITheme.createTextField(12);
        orderInputs.add(txtOrderNotes);

        JPanel orderActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        orderActions.setOpaque(false);

        JButton btnAddOrder = UITheme.createPrimaryButton("+ Create Order");
        btnAddOrder.addActionListener(e -> addNewOrder());
        orderActions.add(btnAddOrder);

        JButton btnUpdateOrder = UITheme.createButton("Update Selected", new Color(13, 148, 136));
        btnUpdateOrder.addActionListener(e -> updateOrder());
        orderActions.add(btnUpdateOrder);

        JButton btnDeleteOrder = UITheme.createButton("Delete Selected", new Color(220, 38, 38));
        btnDeleteOrder.addActionListener(e -> deleteOrder());
        orderActions.add(btnDeleteOrder);

        JButton btnClearOrder = UITheme.createSecondaryButton("Clear");
        btnClearOrder.addActionListener(e -> {
            txtOrderQty.setText("1");
            txtOrderNotes.setText("");
            tblOrders.clearSelection();
        });
        orderActions.add(btnClearOrder);

        JButton btnImportExcel = UITheme.createButton("Import Excel", new Color(16, 185, 129)); // Emerald Green
        btnImportExcel.setToolTipText("Import orders from Excel (.xlsx) or CSV file");
        btnImportExcel.addActionListener(e -> importOrdersFromExcel());
        orderActions.add(btnImportExcel);

        formCard.add(orderInputs, BorderLayout.CENTER);
        formCard.add(orderActions, BorderLayout.SOUTH);

        panel.add(formCard, BorderLayout.NORTH);

        // Table
        String[] cols = {"Order ID", "Order #", "Customer Name", "Phone", "Product Name", "Product Code", "Quantity", "Order Date", "Status", "Notes"};
        modelOrders = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblOrders = new JTable(modelOrders);
        UITheme.styleTable(tblOrders);
        tblOrders.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblOrders.getSelectedRow() >= 0) {
                int row = tblOrders.getSelectedRow();
                txtOrderQty.setText(String.valueOf(modelOrders.getValueAt(row, 6)));
                Object notesVal = modelOrders.getValueAt(row, 9);
                txtOrderNotes.setText(notesVal != null ? notesVal.toString() : "");
            }
        });
        panel.add(new JScrollPane(tblOrders), BorderLayout.CENTER);

        reloadOrdersTable();
        return UITheme.createFormContainer(
                "Order & Invoice Management Form",
                "ORDER MANAGEMENT & INVOICING",
                panel
        );
    }

    private void loadCustomerAndProductCombos() {
        try {
            comboOrderCustomer.removeAllItems();
            for (Customer c : customerDAO.getAll()) comboOrderCustomer.addItem(c);

            comboOrderProduct.removeAllItems();
            for (Product p : productDAO.getAll()) comboOrderProduct.addItem(p);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void reloadOrdersTable() {
        modelOrders.setRowCount(0);
        try {
            List<Order> list = orderDAO.getAll();
            for (Order o : list) {
                modelOrders.addRow(new Object[]{
                    o.getOrderId(),
                    o.getOrderNumber(),
                    o.getCustomerName(),
                    o.getCustomerPhone(),
                    o.getProductName(),
                    o.getProductCode(),
                    o.getQuantity(),
                    o.getOrderDate(),
                    o.getOrderStatus(),
                    o.getOrderNotes()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }



    private void addNewOrder() {
        Customer c = (Customer) comboOrderCustomer.getSelectedItem();
        Product p = (Product) comboOrderProduct.getSelectedItem();
        if (c == null || p == null) {
            JOptionPane.showMessageDialog(this, "Please select both Customer and Product before proceeding.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String qtyStr = txtOrderQty.getText().trim();
        if (qtyStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Quantity cannot be empty. Please enter a valid number greater than 0.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtOrderQty.requestFocus();
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Order Quantity must be a positive integer greater than 0.", "Input Validation", JOptionPane.WARNING_MESSAGE);
                txtOrderQty.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Quantity format: '" + qtyStr + "'. Please enter an integer number.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtOrderQty.requestFocus();
            return;
        }

        try {
            Order o = new Order();
            o.setOrderNumber("ORD-" + (System.currentTimeMillis() % 100000));
            o.setCustomerId(c.getCustomerId());
            o.setProductId(p.getProductId());
            o.setQuantity(qty);
            o.setOrderStatus("Pending");
            o.setOrderNotes(txtOrderNotes.getText().trim());

            orderDAO.insert(o);
            JOptionPane.showMessageDialog(this, "Order " + o.getOrderNumber() + " created successfully!");
            reloadOrdersTable();
            loadOrderPickerInDispatch();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error creating order: " + ex.getMessage());
        }
    }

    private void updateOrder() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int orderId = (int) modelOrders.getValueAt(row, 0);
        Customer c = (Customer) comboOrderCustomer.getSelectedItem();
        Product p = (Product) comboOrderProduct.getSelectedItem();
        if (c == null || p == null) {
            JOptionPane.showMessageDialog(this, "Please select customer and product.");
            return;
        }

        String qtyStr = txtOrderQty.getText().trim();
        int qty;
        try {
            qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Order Quantity must be a positive integer greater than 0.", "Input Validation", JOptionPane.WARNING_MESSAGE);
                txtOrderQty.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Quantity format: '" + qtyStr + "'. Please enter an integer number.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtOrderQty.requestFocus();
            return;
        }

        try {
            Order existing = orderDAO.getById(orderId);
            if (existing != null) {
                existing.setCustomerId(c.getCustomerId());
                existing.setProductId(p.getProductId());
                existing.setQuantity(qty);
                existing.setOrderNotes(txtOrderNotes.getText().trim());
                orderDAO.update(existing);
                JOptionPane.showMessageDialog(this, "Order " + existing.getOrderNumber() + " updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                reloadOrdersTable();
                loadOrderPickerInDispatch();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteOrder() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int orderId = (int) modelOrders.getValueAt(row, 0);
        String orderNum = String.valueOf(modelOrders.getValueAt(row, 1));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete order: " + orderNum + "?\nNote: If this order has dispatches or complaints, deletion will be rejected.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                orderDAO.delete(orderId);
                JOptionPane.showMessageDialog(this, "Order deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                reloadOrdersTable();
                loadOrderPickerInDispatch();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Cannot delete order (dispatches/complaints reference it): " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importOrdersFromExcel() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("Select Excel or CSV File to Import Orders");
        chooser.setFileFilter(new FileNameExtensionFilter("Excel & CSV Files (*.xlsx, *.csv)", "xlsx", "csv", "txt"));

        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();
        if (selectedFile == null || !selectedFile.exists() || !selectedFile.isFile()) {
            JOptionPane.showMessageDialog(this,
                    "The selected file could not be found or is not a valid file:\n"
                    + (selectedFile != null ? selectedFile.getAbsolutePath() : "No file specified"),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            List<List<String>> rows = ExcelReaderUtil.readSheet(selectedFile);
            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "The selected file is empty.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Determine if the first row is header
            int startRow = 0;
            List<String> firstRow = rows.get(0);
            boolean isHeader = false;
            for (String col : firstRow) {
                String lower = col.toLowerCase();
                if (lower.contains("customer") || lower.contains("product") || lower.contains("qty") || lower.contains("khách") || lower.contains("sản phẩm")) {
                    isHeader = true;
                    break;
                }
            }
            if (isHeader) {
                startRow = 1;
            }

            int successCount = 0;
            int errorCount = 0;
            List<String> errorDetails = new ArrayList<>();

            for (int i = startRow; i < rows.size(); i++) {
                List<String> row = rows.get(i);
                if (row.isEmpty()) continue;

                // Expected columns format:
                // Col 0: Customer (Name or Phone or ID)
                // Col 1: Product (Code or Name or ID)
                // Col 2: Quantity (optional, default 1)
                // Col 3: Notes (optional)
                String custRaw = row.size() > 0 ? row.get(0).trim() : "";
                String prodRaw = row.size() > 1 ? row.get(1).trim() : "";
                String qtyRaw = row.size() > 2 ? row.get(2).trim() : "1";
                String notesRaw = row.size() > 3 ? row.get(3).trim() : "";

                if (custRaw.isEmpty() && prodRaw.isEmpty()) {
                    continue; // Skip blank lines
                }

                // 1. Resolve Customer
                Customer cust = null;
                try {
                    if (custRaw.matches("\\d+")) {
                        cust = customerDAO.getById(Integer.parseInt(custRaw));
                    }
                } catch (Exception ignored) {}
                if (cust == null) {
                    cust = customerDAO.getByNameOrPhone(custRaw, custRaw);
                }

                if (cust == null) {
                    errorCount++;
                    errorDetails.add("Row " + (i + 1) + ": Customer not found ('" + custRaw + "')");
                    continue;
                }

                // 2. Resolve Product
                Product prod = null;
                try {
                    if (prodRaw.matches("\\d+")) {
                        prod = productDAO.getById(Integer.parseInt(prodRaw));
                    }
                } catch (Exception ignored) {}
                if (prod == null) {
                    prod = productDAO.getByCodeOrName(prodRaw, prodRaw);
                }

                if (prod == null) {
                    errorCount++;
                    errorDetails.add("Row " + (i + 1) + ": Product not found ('" + prodRaw + "')");
                    continue;
                }

                // 3. Resolve Quantity
                int qty = 1;
                try {
                    if (!qtyRaw.isEmpty()) {
                        qty = (int) Math.round(Double.parseDouble(qtyRaw));
                        if (qty <= 0) qty = 1;
                    }
                } catch (Exception e) {
                    qty = 1;
                }

                // 4. Create and Insert Order
                Order o = new Order();
                o.setOrderNumber("ORD-" + (System.currentTimeMillis() % 1000000) + "-" + (i + 1));
                o.setCustomerId(cust.getCustomerId());
                o.setProductId(prod.getProductId());
                o.setQuantity(qty);
                o.setOrderStatus("Pending");
                o.setOrderNotes(notesRaw.isEmpty() ? "Imported from Excel" : notesRaw);

                try {
                    orderDAO.insert(o);
                    successCount++;
                } catch (Exception ex) {
                    errorCount++;
                    errorDetails.add("Row " + (i + 1) + ": Database insert error: " + ex.getMessage());
                }
            }

            // Refresh table & UI
            reloadOrdersTable();
            loadOrderPickerInDispatch();

            StringBuilder msg = new StringBuilder();
            msg.append("Import completed!\n")
               .append("Successfully imported: ").append(successCount).append(" orders.\n");
            if (errorCount > 0) {
                msg.append("Failed rows: ").append(errorCount).append("\n\nIssues encountered:\n");
                for (int eIdx = 0; eIdx < Math.min(errorDetails.size(), 10); eIdx++) {
                    msg.append("- ").append(errorDetails.get(eIdx)).append("\n");
                }
                if (errorDetails.size() > 10) {
                    msg.append("... and ").append(errorDetails.size() - 10).append(" more errors.");
                }
            }

            JOptionPane.showMessageDialog(this, msg.toString(), "Import Results",
                    errorCount == 0 ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to read or import file: " + ex.getMessage(), "Import Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // 4. DISPATCH & WARRANTY MANAGEMENT PANEL
    // ==========================================
    private DefaultTableModel modelDispatches;
    private JTable tblDispatches;
    private JComboBox<Order> comboDispatchOrder;
    private JTextField txtDispatchCarrier;
    private JTextField txtDispatchTracking;

    private JPanel createDispatchesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formCard = UITheme.createCard("Dispatch Order & Issue Warranty Card");
        formCard.setLayout(new BorderLayout(10, 8));

        JPanel dispInputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        dispInputs.setOpaque(false);

        comboDispatchOrder = new JComboBox<>();
        loadOrderPickerInDispatch();

        dispInputs.add(new JLabel("Pending Order:"));
        dispInputs.add(comboDispatchOrder);

        dispInputs.add(new JLabel("Carrier:"));
        txtDispatchCarrier = UITheme.createTextField(10);
        txtDispatchCarrier.setText("BlueDart");
        dispInputs.add(txtDispatchCarrier);

        dispInputs.add(new JLabel("Tracking #:"));
        txtDispatchTracking = UITheme.createTextField(10);
        dispInputs.add(txtDispatchTracking);

        JPanel dispActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        dispActions.setOpaque(false);

        JButton btnDispatch = UITheme.createPrimaryButton("+ Record Dispatch & Generate Warranty");
        btnDispatch.addActionListener(e -> recordNewDispatch());
        dispActions.add(btnDispatch);

        JButton btnUpdateDisp = UITheme.createButton("Update Selected", new Color(13, 148, 136));
        btnUpdateDisp.addActionListener(e -> updateDispatch());
        dispActions.add(btnUpdateDisp);

        JButton btnDeleteDisp = UITheme.createButton("Delete Selected", new Color(220, 38, 38));
        btnDeleteDisp.addActionListener(e -> deleteDispatch());
        dispActions.add(btnDeleteDisp);

        JButton btnClearDisp = UITheme.createSecondaryButton("Clear");
        btnClearDisp.addActionListener(e -> {
            txtDispatchCarrier.setText("BlueDart");
            txtDispatchTracking.setText("");
            tblDispatches.clearSelection();
        });
        dispActions.add(btnClearDisp);

        formCard.add(dispInputs, BorderLayout.CENTER);
        formCard.add(dispActions, BorderLayout.SOUTH);

        panel.add(formCard, BorderLayout.NORTH);

        String[] cols = {"Dispatch ID", "Dispatch #", "Order #", "Customer", "Product", "Dispatch Date", "Warranty (Mos)", "Start Date", "End Date", "Warranty Card #", "Carrier", "Tracking #"};
        modelDispatches = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDispatches = new JTable(modelDispatches);
        UITheme.styleTable(tblDispatches);
        tblDispatches.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblDispatches.getSelectedRow() >= 0) {
                int row = tblDispatches.getSelectedRow();
                Object carrierVal = modelDispatches.getValueAt(row, 10);
                txtDispatchCarrier.setText(carrierVal != null ? carrierVal.toString() : "");
                Object trackVal = modelDispatches.getValueAt(row, 11);
                txtDispatchTracking.setText(trackVal != null ? trackVal.toString() : "");
            }
        });
        panel.add(new JScrollPane(tblDispatches), BorderLayout.CENTER);

        reloadDispatchesTable();
        return UITheme.createFormContainer(
                "Dispatch & Warranty Management Form",
                "RECORD DISPATCH & ISSUE WARRANTY CARDS",
                panel
        );
    }

    private void loadOrderPickerInDispatch() {
        if (comboDispatchOrder == null) return;
        comboDispatchOrder.removeAllItems();
        try {
            for (Order o : orderDAO.getAll()) {
                if ("Pending".equalsIgnoreCase(o.getOrderStatus())) {
                    comboDispatchOrder.addItem(o);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }



    private void reloadDispatchesTable() {
        modelDispatches.setRowCount(0);
        try {
            List<Dispatch> list = dispatchDAO.getAll();
            for (Dispatch d : list) {
                modelDispatches.addRow(new Object[]{
                    d.getDispatchId(),
                    d.getDispatchNumber(),
                    d.getOrderNumber(),
                    d.getCustomerName(),
                    d.getProductName(),
                    d.getDispatchDate(),
                    d.getWarrantyPeriodMonths(),
                    d.getWarrantyStartDate(),
                    d.getWarrantyEndDate(),
                    d.getWarrantyCardNo(),
                    d.getCarrierName(),
                    d.getTrackingNo()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }


    }

    private void recordNewDispatch() {
        Order o = (Order) comboDispatchOrder.getSelectedItem();
        if (o == null) {
            JOptionPane.showMessageDialog(this, "Please select an Order to dispatch from the dropdown list.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String carrier = txtDispatchCarrier.getText().trim();
        if (carrier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Carrier Name is required. Please enter a valid shipping carrier.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtDispatchCarrier.requestFocus();
            return;
        }

        String tracking = txtDispatchTracking.getText().trim();
        if (tracking.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tracking Number is required. Please enter a valid tracking code.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtDispatchTracking.requestFocus();
            return;
        }

        try {
            Product prod = productDAO.getById(o.getProductId());
            int warrantyMos = prod != null ? prod.getWarrantyMonths() : 12;

            Dispatch d = new Dispatch();
            d.setDispatchNumber("DISP-" + (System.currentTimeMillis() % 100000));
            d.setOrderId(o.getOrderId());
            d.setWarrantyPeriodMonths(warrantyMos);

            long now = System.currentTimeMillis();
            Date startDate = new Date(now);
            // Calculate end date based on warranty months
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(startDate);
            cal.add(java.util.Calendar.MONTH, warrantyMos);
            Date endDate = new Date(cal.getTimeInMillis());

            d.setWarrantyStartDate(startDate);
            d.setWarrantyEndDate(endDate);
            d.setWarrantyCardNo("WARR-" + (1000 + (System.currentTimeMillis() % 9000)));
            d.setCarrierName(txtDispatchCarrier.getText().trim());
            d.setTrackingNo(txtDispatchTracking.getText().trim());
            d.setDispatchStatus("Delivered");

            dispatchDAO.insert(d);
            orderDAO.updateStatus(o.getOrderId(), "Dispatched");

            JOptionPane.showMessageDialog(this,
                    "Order Dispatched Successfully!\nDispatch Number: " + d.getDispatchNumber()
                    + "\nWarranty Card: " + d.getWarrantyCardNo()
                    + "\nValid Until: " + endDate,
                    "Dispatch Complete",
                    JOptionPane.INFORMATION_MESSAGE);

            reloadDispatchesTable();
            reloadOrdersTable();
            loadOrderPickerInDispatch();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Dispatch failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDispatch() {
        int row = tblDispatches.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a dispatch record from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int dispId = (int) modelDispatches.getValueAt(row, 0);
        String carrier = txtDispatchCarrier.getText().trim();
        String tracking = txtDispatchTracking.getText().trim();
        try {
            Dispatch d = dispatchDAO.getByDispatchNumber(String.valueOf(modelDispatches.getValueAt(row, 1)));
            if (d != null) {
                d.setCarrierName(carrier);
                d.setTrackingNo(tracking);
                dispatchDAO.update(d);
                JOptionPane.showMessageDialog(this, "Dispatch " + d.getDispatchNumber() + " updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                reloadDispatchesTable();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update dispatch: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteDispatch() {
        int row = tblDispatches.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a dispatch record from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int dispId = (int) modelDispatches.getValueAt(row, 0);
        String dispNum = String.valueOf(modelDispatches.getValueAt(row, 1));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete dispatch record: " + dispNum + "?\nNote: If any complaints are linked to this dispatch, deletion will be rejected.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dispatchDAO.delete(dispId);
                JOptionPane.showMessageDialog(this, "Dispatch record deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                reloadDispatchesTable();
                reloadOrdersTable();
                loadOrderPickerInDispatch();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Cannot delete dispatch (complaints reference it): " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==========================================
    // 5. CUSTOMER PANEL
    // ==========================================
    private DefaultTableModel modelCustomers;
    private JTable tblCustomers;
    private JTextField txtCustName;
    private JTextField txtCustPhone;
    private JTextField txtCustEmail;
    private JTextField txtCustAddress;

    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formCard = UITheme.createCard("Register New Customer");
        formCard.setLayout(new BorderLayout(10, 8));

        JPanel custInputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        custInputs.setOpaque(false);

        custInputs.add(new JLabel("Name:"));
        txtCustName = UITheme.createTextField(11);
        custInputs.add(txtCustName);

        custInputs.add(new JLabel("Phone:"));
        txtCustPhone = UITheme.createTextField(10);
        custInputs.add(txtCustPhone);

        custInputs.add(new JLabel("Email:"));
        txtCustEmail = UITheme.createTextField(11);
        custInputs.add(txtCustEmail);

        custInputs.add(new JLabel("Address:"));
        txtCustAddress = UITheme.createTextField(14);
        custInputs.add(txtCustAddress);

        JPanel custActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        custActions.setOpaque(false);

        JButton btnAddCustomer = UITheme.createPrimaryButton("+ Add Customer");
        btnAddCustomer.addActionListener(e -> registerCustomer());
        custActions.add(btnAddCustomer);

        JButton btnEditCustomer = UITheme.createButton("Update Selected", new Color(13, 148, 136));
        btnEditCustomer.addActionListener(e -> updateCustomer());
        custActions.add(btnEditCustomer);

        JButton btnDeleteCustomer = UITheme.createButton("Delete Selected", new Color(220, 38, 38));
        btnDeleteCustomer.addActionListener(e -> deleteCustomer());
        custActions.add(btnDeleteCustomer);

        JButton btnClearCustForm = UITheme.createSecondaryButton("Clear");
        btnClearCustForm.addActionListener(e -> {
            txtCustName.setText("");
            txtCustPhone.setText("");
            txtCustEmail.setText("");
            txtCustAddress.setText("");
            tblCustomers.clearSelection();
        });
        custActions.add(btnClearCustForm);

        formCard.add(custInputs, BorderLayout.CENTER);
        formCard.add(custActions, BorderLayout.SOUTH);

        panel.add(formCard, BorderLayout.NORTH);

        String[] cols = {"Customer ID", "Company / Customer Name", "Phone", "Email", "Address", "Registered Date"};
        modelCustomers = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCustomers = new JTable(modelCustomers);
        UITheme.styleTable(tblCustomers);
        tblCustomers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblCustomers.getSelectedRow() >= 0) {
                int row = tblCustomers.getSelectedRow();
                txtCustName.setText(String.valueOf(modelCustomers.getValueAt(row, 1)));
                txtCustPhone.setText(String.valueOf(modelCustomers.getValueAt(row, 2)));
                Object emailVal = modelCustomers.getValueAt(row, 3);
                txtCustEmail.setText(emailVal != null ? emailVal.toString() : "");
                Object addrVal = modelCustomers.getValueAt(row, 4);
                txtCustAddress.setText(addrVal != null ? addrVal.toString() : "");
            }
        });
        panel.add(new JScrollPane(tblCustomers), BorderLayout.CENTER);

        reloadCustomersTable();
        return UITheme.createFormContainer(
                "Customer Management Form",
                "CUSTOMER & CLIENT RECORDS",
                panel
        );
    }

    private void reloadCustomersTable() {
        modelCustomers.setRowCount(0);
        try {
            List<Customer> list = customerDAO.getAll();
            for (Customer c : list) {
                modelCustomers.addRow(new Object[]{
                    c.getCustomerId(),
                    c.getCustomerName(),
                    c.getPhone(),
                    c.getEmail(),
                    c.getAddress(),
                    c.getCreatedDate()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }



    private boolean isValidPhone(String phone) {
        if (phone == null || !phone.matches("^[0-9+\\-()\\s]{10,20}$")) {
            return false;
        }
        int digitCount = phone.replaceAll("[^0-9]", "").length();
        return digitCount >= 10 && digitCount <= 20;
    }

    private boolean isValidNameNoDigits(String name) {
        return name != null && !name.trim().isEmpty() && !name.matches(".*\\d.*");
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private void registerCustomer() {
        String name = txtCustName.getText().trim();
        String phone = txtCustPhone.getText().trim();
        String email = txtCustEmail.getText().trim();
        String address = txtCustAddress.getText().trim();

        if (!isValidNameNoDigits(name)) {
            JOptionPane.showMessageDialog(this, "Customer Name is required and must not contain numbers.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtCustName.requestFocus();
            return;
        }
        if (!isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Invalid Phone Number. Must contain 10-20 digits and no letters.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtCustPhone.requestFocus();
            return;
        }
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Address is required. Please enter customer address.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtCustAddress.requestFocus();
            return;
        }
        if (!email.isEmpty() && !isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid Email format: '" + email + "'. Please enter a valid email address (e.g., name@domain.com).", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtCustEmail.requestFocus();
            return;
        }

        try {
            Customer c = new Customer();
            c.setCustomerName(name);
            c.setPhone(phone);
            c.setEmail(txtCustEmail.getText().trim());
            c.setAddress(txtCustAddress.getText().trim());

            customerDAO.insert(c);
            JOptionPane.showMessageDialog(this, "Customer registered successfully!");
            txtCustName.setText("");
            txtCustPhone.setText("");
            txtCustEmail.setText("");
            txtCustAddress.setText("");
            reloadCustomersTable();
            loadCustomerAndProductCombos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to add customer: " + ex.getMessage());
        }
    }

    private void updateCustomer() {
        int row = tblCustomers.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int custId = (int) modelCustomers.getValueAt(row, 0);
        String name = txtCustName.getText().trim();
        String phone = txtCustPhone.getText().trim();
        String email = txtCustEmail.getText().trim();
        String address = txtCustAddress.getText().trim();
        if (!isValidNameNoDigits(name)) {
            JOptionPane.showMessageDialog(this, "Customer Name is required and must not contain numbers.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Invalid Phone Number. Must contain 10-20 digits and no letters.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Address is required. Please enter customer address.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.isEmpty() && !isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid Email format.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Customer c = new Customer();
            c.setCustomerId(custId);
            c.setCustomerName(name);
            c.setPhone(phone);
            c.setEmail(txtCustEmail.getText().trim());
            c.setAddress(txtCustAddress.getText().trim());
            customerDAO.update(c);
            JOptionPane.showMessageDialog(this, "Customer updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            reloadCustomersTable();
            loadCustomerAndProductCombos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update customer: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCustomer() {
        int row = tblCustomers.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int custId = (int) modelCustomers.getValueAt(row, 0);
        String name = String.valueOf(modelCustomers.getValueAt(row, 1));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete customer: " + name + " (ID: " + custId + ")?\nThis may fail if the customer already has linked orders or complaints.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                customerDAO.delete(custId);
                JOptionPane.showMessageDialog(this, "Customer deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                txtCustName.setText("");
                txtCustPhone.setText("");
                txtCustEmail.setText("");
                txtCustAddress.setText("");
                reloadCustomersTable();
                loadCustomerAndProductCombos();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Cannot delete customer (linked records exist): " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==========================================
    // 6. ADMIN TURNAROUND & MONITORING REPORTS PANEL
    // ==========================================
    private JLabel lblTotalComplaints;
    private JLabel lblOpenComplaints;
    private JLabel lblInProgressComplaints;
    private JLabel lblResolvedComplaints;
    private JLabel lblAvgHours;
    private DefaultTableModel modelTechPerf;
    private JTable tblTechPerf;

    // Technician Performance Analytics Chart Panel Controls (UC 17 / Task Sheet 27)
    private TechnicianPerformanceChartPanel techPerfChartComponent;
    private JComboBox<String> comboTechPerfPeriod;
    private JComboBox<Object> comboTechPerfTechnician;
    private JComboBox<String> comboTechPerfMetric;
    private JLabel lblTechChartTotalAssigned;
    private JLabel lblTechChartTotalResolved;
    private JLabel lblTechChartAvgHours;
    private DefaultTableModel modelTechPeriodStats;
    private JTable tblTechPeriodStats;

    private JPanel createAdminReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Metric KPI Cards (Requirement 12: Admin can check how often and how much time they have taken to service the customer)
        JPanel kpiContainer = new JPanel(new GridLayout(1, 5, 12, 12));
        kpiContainer.setOpaque(false);

        lblTotalComplaints = new JLabel("0", SwingConstants.CENTER);
        lblOpenComplaints = new JLabel("0", SwingConstants.CENTER);
        lblInProgressComplaints = new JLabel("0", SwingConstants.CENTER);
        lblResolvedComplaints = new JLabel("0", SwingConstants.CENTER);
        lblAvgHours = new JLabel("0.0 hrs", SwingConstants.CENTER);

        kpiContainer.add(UITheme.createKpiCard("TOTAL LODGED", lblTotalComplaints, UITheme.PRIMARY));
        kpiContainer.add(UITheme.createKpiCard("OPEN STATUS", lblOpenComplaints, UITheme.STATUS_OPEN));
        kpiContainer.add(UITheme.createKpiCard("IN PROGRESS", lblInProgressComplaints, UITheme.STATUS_PROGRESS));
        kpiContainer.add(UITheme.createKpiCard("RESOLVED / CLOSED", lblResolvedComplaints, UITheme.STATUS_RESOLVED));
        kpiContainer.add(UITheme.createKpiCard("AVG SERVICE TIME", lblAvgHours, new Color(99, 102, 241)));

        panel.add(kpiContainer, BorderLayout.NORTH);

        // Center: Technician Performance Table & Summary
        JPanel centerCard = UITheme.createCard("Back-End Technical Support Turnaround Performance");
        centerCard.setLayout(new BorderLayout(10, 10));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(Color.WHITE);
        JLabel lblHeader = new JLabel("Technician Service Metrics & Resolution Hours Tracked");
        lblHeader.setFont(UITheme.FONT_HEADER);
        topBar.add(lblHeader);

        JButton btnRefreshStats = UITheme.createPrimaryButton("Refresh Metrics");
        btnRefreshStats.addActionListener(e -> reloadAdminMetrics());
        topBar.add(btnRefreshStats);

        centerCard.add(topBar, BorderLayout.NORTH);

        String[] cols = {"Technician Name", "Complaints Assigned", "Complaints Resolved", "Avg Turnaround (Hours)"};
        modelTechPerf = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTechPerf = new JTable(modelTechPerf);
        UITheme.styleTable(tblTechPerf);
        centerCard.add(new JScrollPane(tblTechPerf), BorderLayout.CENTER);

        panel.add(centerCard, BorderLayout.CENTER);

        reloadAdminMetrics();

        // Activity Diagram 14: Manage Roles & Performance Analytics Tabbed Layout
        JTabbedPane tabbedAdmin = new JTabbedPane();
        tabbedAdmin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedAdmin.addTab("Service Performance and SLA Analytics", UITheme.createScrollableTab(panel));
        tabbedAdmin.addTab("Role Management & Permission Matrix", UITheme.createScrollableTab(createRoleManagementPanel()));
        tabbedAdmin.addTab("Regional & Center User Target Report", UITheme.createScrollableTab(createCenterUserAnalyticsSubPanel()));

        JPanel rootAdmin = new JPanel(new BorderLayout());
        rootAdmin.setBackground(UITheme.BG_MAIN);
        rootAdmin.add(tabbedAdmin, BorderLayout.CENTER);
        return UITheme.createFormContainer(
                "Admin Tracking, Analytics & System Management Dashboard",
                "ADMIN REPORTS & SYSTEM TRACKING",
                rootAdmin
        );
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.FONT_SMALL);
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // Regional & Center User Demographics Subpanel
    private CenterUserAnalyticsChartPanel centerUserChartPanel;
    private JComboBox<String> comboCenterChartMode;
    private JComboBox<String> comboCenterChartRegion;
    private JComboBox<Integer> comboCenterChartYear;
    private DefaultTableModel modelCenterUserStats;
    private JTable tblCenterUserStats;
    private JLabel lblTotalActualUsers;
    private JLabel lblTotalAnnualTarget;
    private JLabel lblAvgAchievementRate;

    private JPanel createCenterUserAnalyticsSubPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter Bar Card
        JPanel filterCard = UITheme.createCard("Filter Center & Regional Demographics");
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));

        filterCard.add(new JLabel("Mode:"));
        comboCenterChartMode = new JComboBox<>(new String[]{"Actual vs Annual Target", "Regional Distribution"});
        filterCard.add(comboCenterChartMode);

        filterCard.add(new JLabel("Target Year:"));
        comboCenterChartYear = new JComboBox<>(new Integer[]{2026, 2025, 2024});
        filterCard.add(comboCenterChartYear);

        filterCard.add(new JLabel("Region:"));
        comboCenterChartRegion = new JComboBox<>(new String[]{"All Regions", "North Region", "Central Region", "South Region"});
        filterCard.add(comboCenterChartRegion);

        JButton btnGenCenterChart = UITheme.createPrimaryButton("View Center Report");
        btnGenCenterChart.addActionListener(e -> refreshCenterUserAnalytics());
        filterCard.add(btnGenCenterChart);

        panel.add(filterCard, BorderLayout.NORTH);

        // Center: KPI Cards + Chart + Table
        JPanel centerContent = new JPanel(new BorderLayout(10, 10));
        centerContent.setOpaque(false);

        // KPI Summary Cards
        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiPanel.setOpaque(false);

        lblTotalActualUsers = new JLabel("0 users", SwingConstants.CENTER);
        lblTotalActualUsers.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalActualUsers.setForeground(new Color(37, 99, 235)); // Royal Blue

        lblTotalAnnualTarget = new JLabel("0 target", SwingConstants.CENTER);
        lblTotalAnnualTarget.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalAnnualTarget.setForeground(new Color(245, 158, 11)); // Amber

        lblAvgAchievementRate = new JLabel("0.0%", SwingConstants.CENTER);
        lblAvgAchievementRate.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblAvgAchievementRate.setForeground(new Color(16, 185, 129)); // Emerald

        kpiPanel.add(createKpiCard("ACTUAL USERS", lblTotalActualUsers, new Color(37, 99, 235)));
        kpiPanel.add(createKpiCard("ANNUAL TARGET", lblTotalAnnualTarget, new Color(245, 158, 11)));
        kpiPanel.add(createKpiCard("ACHIEVEMENT RATE", lblAvgAchievementRate, new Color(16, 185, 129)));

        JPanel chartAndCards = new JPanel(new BorderLayout(10, 10));
        chartAndCards.setOpaque(false);
        chartAndCards.add(kpiPanel, BorderLayout.NORTH);

        centerUserChartPanel = new CenterUserAnalyticsChartPanel();
        centerUserChartPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        chartAndCards.add(centerUserChartPanel, BorderLayout.CENTER);

        centerContent.add(chartAndCards, BorderLayout.NORTH);

        // Data Table
        String[] cols = {"Region", "City / Province", "Center Code", "Service Center Name", "Actual Users", "Annual Target", "Achievement Rate", "Complaints Processed"};
        modelCenterUserStats = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCenterUserStats = new JTable(modelCenterUserStats);
        UITheme.styleTable(tblCenterUserStats);

        JScrollPane scrollTable = new JScrollPane(tblCenterUserStats);
        scrollTable.setPreferredSize(new Dimension(650, 180));
        centerContent.add(scrollTable, BorderLayout.CENTER);

        panel.add(centerContent, BorderLayout.CENTER);

        refreshCenterUserAnalytics();
        return panel;
    }

    private void refreshCenterUserAnalytics() {
        if (centerUserChartPanel == null) return;
        int year = (comboCenterChartYear != null && comboCenterChartYear.getSelectedItem() != null)
                ? (Integer) comboCenterChartYear.getSelectedItem() : 2026;

        String regionFilter = (comboCenterChartRegion != null && comboCenterChartRegion.getSelectedIndex() > 0)
                ? (String) comboCenterChartRegion.getSelectedItem() : null;

        CenterUserAnalyticsChartPanel.DisplayMode mode = (comboCenterChartMode != null && comboCenterChartMode.getSelectedIndex() == 1)
                ? CenterUserAnalyticsChartPanel.DisplayMode.REGIONAL_DISTRIBUTION
                : CenterUserAnalyticsChartPanel.DisplayMode.ACTUAL_VS_TARGET;

        try {
            List<ReportDAO.CenterUserTargetStat> stats = reportDAO.getCenterUserTargetStats(year, regionFilter);
            centerUserChartPanel.setData(stats, mode);

            modelCenterUserStats.setRowCount(0);
            int totalActual = 0;
            int totalTarget = 0;
            for (ReportDAO.CenterUserTargetStat s : stats) {
                totalActual += s.getActualUsers();
                totalTarget += s.getAnnualTarget();
                modelCenterUserStats.addRow(new Object[]{
                    s.getRegion(),
                    s.getCityName(),
                    s.getCenterCode(),
                    s.getCenterName(),
                    s.getActualUsers() + " users",
                    s.getAnnualTarget() + " target",
                    String.format("%.1f%%", s.getAchievementRate()),
                    s.getComplaintsHandled() + " vụ"
                });
            }

            lblTotalActualUsers.setText(totalActual + " users");
            lblTotalAnnualTarget.setText(totalTarget + " target");
            double overallRate = totalTarget > 0 ? ((double) totalActual / totalTarget * 100.0) : 0.0;
            lblAvgAchievementRate.setText(String.format("%.1f%%", overallRate));

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void reloadAdminMetrics() {
        try {
            ReportDAO.AdminSummary summary = reportDAO.getAdminSummary();
            lblTotalComplaints.setText(String.valueOf(summary.totalComplaints));
            lblOpenComplaints.setText(String.valueOf(summary.openComplaints));
            lblInProgressComplaints.setText(String.valueOf(summary.inProgressComplaints));
            lblResolvedComplaints.setText(String.valueOf(summary.resolvedComplaints));
            lblAvgHours.setText(String.format("%.1f hrs", summary.avgResolutionHours));

            modelTechPerf.setRowCount(0);
            List<Map<String, Object>> list = reportDAO.getTechnicianPerformance();
            for (Map<String, Object> map : list) {
                modelTechPerf.addRow(new Object[]{
                    map.get("techName"),
                    map.get("assigned"),
                    map.get("resolved"),
                    map.get("avgHours") + " hrs"
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Sub-Tab: Technician Performance Analytics (Chart)
     * Form 5 IDD: Period (Monthly, Daily, Quarterly, Annual), Technician (All Technicians / Specific),
     * Metric (Assigned vs Resolved, Resolution Hours), KPI Cards & Interactive Chart.
     */
    private JPanel createTechnicianPerformanceSubPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter Bar Card
        JPanel filterCard = UITheme.createCard("Filter Technician Performance");
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));

        filterCard.add(new JLabel("Period:"));
        comboTechPerfPeriod = new JComboBox<>(new String[]{"Monthly", "Daily", "Quarterly", "Annual"});
        filterCard.add(comboTechPerfPeriod);

        filterCard.add(new JLabel("Technician:"));
        comboTechPerfTechnician = new JComboBox<>();
        comboTechPerfTechnician.addItem("All Technicians");
        try {
            for (User u : userDAO.getTechnicians()) {
                comboTechPerfTechnician.addItem(u);
            }
        } catch (Exception ignored) {}
        filterCard.add(comboTechPerfTechnician);

        filterCard.add(new JLabel("Metric:"));
        comboTechPerfMetric = new JComboBox<>(new String[]{"Assigned vs Resolved", "Average Turnaround Hours"});
        filterCard.add(comboTechPerfMetric);

        JButton btnGenTechChart = UITheme.createPrimaryButton("Generate Chart");
        btnGenTechChart.addActionListener(e -> refreshTechnicianPerformanceChart());
        filterCard.add(btnGenTechChart);

        panel.add(filterCard, BorderLayout.NORTH);

        // Center: KPI summary cards + Chart + Data Table
        JPanel centerContent = new JPanel(new BorderLayout(10, 10));
        centerContent.setOpaque(false);

        // Summary KPI cards
        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiPanel.setOpaque(false);

        lblTechChartTotalAssigned = new JLabel("0 tickets", SwingConstants.CENTER);
        lblTechChartTotalAssigned.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTechChartTotalAssigned.setForeground(UITheme.PRIMARY);

        lblTechChartTotalResolved = new JLabel("0 resolved", SwingConstants.CENTER);
        lblTechChartTotalResolved.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTechChartTotalResolved.setForeground(new Color(16, 185, 129)); // Green

        lblTechChartAvgHours = new JLabel("0.0 hrs", SwingConstants.CENTER);
        lblTechChartAvgHours.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTechChartAvgHours.setForeground(new Color(234, 88, 12)); // Orange

        kpiPanel.add(createKpiCard("TOTAL ASSIGNED", lblTechChartTotalAssigned, UITheme.PRIMARY));
        kpiPanel.add(createKpiCard("TOTAL RESOLVED", lblTechChartTotalResolved, new Color(16, 185, 129)));
        kpiPanel.add(createKpiCard("AVG TURNAROUND", lblTechChartAvgHours, new Color(234, 88, 12)));

        JPanel chartAndCards = new JPanel(new BorderLayout(10, 10));
        chartAndCards.setOpaque(false);
        chartAndCards.add(kpiPanel, BorderLayout.NORTH);

        techPerfChartComponent = new TechnicianPerformanceChartPanel();
        techPerfChartComponent.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        chartAndCards.add(techPerfChartComponent, BorderLayout.CENTER);

        centerContent.add(chartAndCards, BorderLayout.NORTH);

        // Data Table
        String[] cols = {"Period", "Technician ID", "Technician Name", "Assigned", "Resolved", "Pending / In Progress", "Avg Turnaround (Hrs)"};
        modelTechPeriodStats = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTechPeriodStats = new JTable(modelTechPeriodStats);
        UITheme.styleTable(tblTechPeriodStats);

        JScrollPane scrollTable = new JScrollPane(tblTechPeriodStats);
        scrollTable.setPreferredSize(new Dimension(650, 180));
        centerContent.add(scrollTable, BorderLayout.CENTER);

        panel.add(centerContent, BorderLayout.CENTER);

        refreshTechnicianPerformanceChart();
        return panel;
    }

    private void refreshTechnicianPerformanceChart() {
        if (techPerfChartComponent == null) return;
        String pIdx = (String) comboTechPerfPeriod.getSelectedItem();
        String periodType = "MONTH";
        if ("Daily".equals(pIdx)) periodType = "DAY";
        else if ("Quarterly".equals(pIdx)) periodType = "QUARTER";
        else if ("Annual".equals(pIdx)) periodType = "YEAR";

        Integer techIdFilter = null;
        Object selTech = comboTechPerfTechnician.getSelectedItem();
        if (selTech instanceof User u) {
            techIdFilter = u.getUserId();
        }

        TechnicianPerformanceChartPanel.ChartMetric metric = "Average Turnaround Hours".equals(comboTechPerfMetric.getSelectedItem())
                ? TechnicianPerformanceChartPanel.ChartMetric.RESOLUTION_HOURS
                : TechnicianPerformanceChartPanel.ChartMetric.ASSIGNED_VS_RESOLVED;

        try {
            List<ReportDAO.TechPerformanceStat> stats = reportDAO.getTechnicianPerformanceByPeriod(periodType, techIdFilter);
            techPerfChartComponent.setChartData(stats, metric);

            modelTechPeriodStats.setRowCount(0);
            int totalAssigned = 0;
            int totalResolved = 0;
            double weightedHoursSum = 0;
            int resolvedWithHoursCount = 0;

            for (ReportDAO.TechPerformanceStat s : stats) {
                totalAssigned += s.getAssignedCount();
                totalResolved += s.getResolvedCount();
                if (s.getAvgHours() > 0 && s.getResolvedCount() > 0) {
                    weightedHoursSum += s.getAvgHours() * s.getResolvedCount();
                    resolvedWithHoursCount += s.getResolvedCount();
                }

                modelTechPeriodStats.addRow(new Object[]{
                    s.getPeriodLabel(),
                    s.getTechnicianId(),
                    s.getTechnicianName(),
                    s.getAssignedCount(),
                    s.getResolvedCount(),
                    s.getOpenOrProgressCount(),
                    String.format("%.2f hrs", s.getAvgHours())
                });
            }

            lblTechChartTotalAssigned.setText(totalAssigned + " tickets");
            lblTechChartTotalResolved.setText(totalResolved + " resolved");
            double overallAvg = resolvedWithHoursCount > 0 ? (weightedHoursSum / resolvedWithHoursCount) : 0.0;
            lblTechChartAvgHours.setText(String.format("%.1f hrs", overallAvg));

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ==========================================
    // ACTIVITY DIAGRAM 14 (UC 14): MANAGE ROLES
    // ==========================================
    private DefaultTableModel modelRoleMatrix;
    private JTable tblRoleMatrix;
    private JTextField txtRoleCode;
    private JTextField txtRoleName;
    private JTextField txtRoleDesc;
    private javax.swing.JCheckBox chkPermUsers;
    private javax.swing.JCheckBox chkPermLodge;
    private javax.swing.JCheckBox chkPermUpdate;
    private javax.swing.JCheckBox chkPermDispatches;
    private javax.swing.JCheckBox chkPermOrders;
    private javax.swing.JCheckBox chkPermProducts;
    private javax.swing.JCheckBox chkPermReqEq;
    private javax.swing.JCheckBox chkPermReports;
    private JComboBox<String> comboRoleStatus;
    private JButton btnAddRole;
    private JButton btnUpdateRole;
    private JButton btnDeleteRole;
    private JButton btnClearRole;
    private int selectedRoleId = -1;

    private JPanel createRoleManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form Card: Role Details & Permissions
        JPanel formCard = UITheme.createCard("Role Configuration & Permission Assignment");
        formCard.setLayout(new BorderLayout(10, 10));

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Role Code & Role Name
        gbc.gridx = 0; gbc.gridy = 0;
        formGrid.add(new JLabel("Role Code:"), gbc);
        gbc.gridx = 1;
        txtRoleCode = UITheme.createTextField(14);
        formGrid.add(txtRoleCode, gbc);

        gbc.gridx = 2;
        formGrid.add(new JLabel("Role Name:"), gbc);
        gbc.gridx = 3;
        txtRoleName = UITheme.createTextField(20);
        formGrid.add(txtRoleName, gbc);

        // Row 1: Description & Status
        gbc.gridx = 0; gbc.gridy = 1;
        formGrid.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        txtRoleDesc = UITheme.createTextField(20);
        formGrid.add(txtRoleDesc, gbc);

        gbc.gridx = 2;
        formGrid.add(new JLabel("Status:"), gbc);
        gbc.gridx = 3;
        comboRoleStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        comboRoleStatus.setFont(UITheme.FONT_REGULAR);
        formGrid.add(comboRoleStatus, gbc);

        // Row 2: Permission Matrix Checklist Header
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 4;
        JLabel lblPermHeader = new JLabel("Role Permission Matrix (Check to Grant Access):");
        lblPermHeader.setFont(UITheme.FONT_BOLD);
        lblPermHeader.setForeground(UITheme.PRIMARY);
        formGrid.add(lblPermHeader, gbc);

        // Row 3: Checkboxes Grid 1
        gbc.gridy = 3;
        JPanel permGrid1 = new JPanel(new GridLayout(1, 4, 10, 5));
        permGrid1.setOpaque(false);
        chkPermUsers = new javax.swing.JCheckBox("User & Role Admin");
        chkPermLodge = new javax.swing.JCheckBox("Lodge Complaints");
        chkPermUpdate = new javax.swing.JCheckBox("Update Complaints");
        chkPermDispatches = new javax.swing.JCheckBox("Dispatch & Warranty");
        chkPermUsers.setOpaque(false);
        chkPermLodge.setOpaque(false);
        chkPermUpdate.setOpaque(false);
        chkPermDispatches.setOpaque(false);
        permGrid1.add(chkPermUsers);
        permGrid1.add(chkPermLodge);
        permGrid1.add(chkPermUpdate);
        permGrid1.add(chkPermDispatches);
        formGrid.add(permGrid1, gbc);

        // Row 4: Checkboxes Grid 2
        gbc.gridy = 4;
        JPanel permGrid2 = new JPanel(new GridLayout(1, 4, 10, 5));
        permGrid2.setOpaque(false);
        chkPermOrders = new javax.swing.JCheckBox("Order & Invoices");
        chkPermProducts = new javax.swing.JCheckBox("Product Catalog");
        chkPermReqEq = new javax.swing.JCheckBox("Approve REQ-EQ");
        chkPermReports = new javax.swing.JCheckBox("View Analytics Reports");
        chkPermOrders.setOpaque(false);
        chkPermProducts.setOpaque(false);
        chkPermReqEq.setOpaque(false);
        chkPermReports.setOpaque(false);
        permGrid2.add(chkPermOrders);
        permGrid2.add(chkPermProducts);
        permGrid2.add(chkPermReqEq);
        permGrid2.add(chkPermReports);
        formGrid.add(permGrid2, gbc);

        formCard.add(formGrid, BorderLayout.CENTER);

        // Action Buttons: Add, Update, Delete, Clear
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actionPanel.setBackground(Color.WHITE);

        btnAddRole = UITheme.createPrimaryButton("Add New Role");
        btnAddRole.setToolTipText("Insert Role Configuration");
        btnAddRole.addActionListener(e -> addRoleAction());

        btnUpdateRole = UITheme.createButton("Update Role Permissions", new Color(14, 116, 144));
        btnUpdateRole.setToolTipText("Update Role Configuration");
        btnUpdateRole.addActionListener(e -> updateRoleAction());

        btnDeleteRole = UITheme.createDangerButton("Delete Role");
        btnDeleteRole.setToolTipText("Check User Links & Delete Role");
        btnDeleteRole.addActionListener(e -> deleteRoleAction());

        btnClearRole = UITheme.createSecondaryButton("Clear Form");
        btnClearRole.addActionListener(e -> clearRoleForm());

        actionPanel.add(btnAddRole);
        actionPanel.add(btnUpdateRole);
        actionPanel.add(btnDeleteRole);
        actionPanel.add(btnClearRole);

        formCard.add(actionPanel, BorderLayout.SOUTH);

        // Table Card: View Updated Role Matrix
        JPanel tableCard = UITheme.createCard("View Updated Role Matrix");
        tableCard.setLayout(new BorderLayout(10, 10));

        String[] matrixCols = {
            "ID", "Role Code", "Role Name", "Active Users", "Users Admin", "Lodge", "Update",
            "Dispatch", "Orders", "Products", "REQ-EQ", "Reports", "Status", "Description"
        };
        modelRoleMatrix = new DefaultTableModel(matrixCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override
            public Class<?> getColumnClass(int col) {
                if (col >= 4 && col <= 11) return String.class;
                return Object.class;
            }
        };

        tblRoleMatrix = new JTable(modelRoleMatrix);
        UITheme.styleTable(tblRoleMatrix);
        tblRoleMatrix.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Customize column widths and renderers for clean matrix display
        int[] colWidths = {50, 130, 170, 95, 95, 80, 80, 95, 85, 95, 85, 90, 90, 240};
        for (int i = 0; i < colWidths.length && i < tblRoleMatrix.getColumnCount(); i++) {
            tblRoleMatrix.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        // Center ID, Active Users, Status
        javax.swing.table.DefaultTableCellRenderer centerRender = new javax.swing.table.DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(JLabel.CENTER);
        tblRoleMatrix.getColumnModel().getColumn(0).setCellRenderer(centerRender);
        tblRoleMatrix.getColumnModel().getColumn(3).setCellRenderer(centerRender);
        tblRoleMatrix.getColumnModel().getColumn(12).setCellRenderer(centerRender);

        // Distinct custom green/gray renderer for permission matrix columns (cols 4 to 11)
        javax.swing.table.DefaultTableCellRenderer permRender = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                String str = value != null ? value.toString() : "";
                if ("YES".equals(str)) {
                    setForeground(isSelected ? Color.WHITE : new Color(16, 185, 129)); // Emerald Green
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else {
                    setForeground(isSelected ? new Color(203, 213, 225) : new Color(148, 163, 184)); // Slate Muted
                    setFont(new Font("Segoe UI", Font.PLAIN, 12));
                }
                return c;
            }
        };
        for (int col = 4; col <= 11; col++) {
            tblRoleMatrix.getColumnModel().getColumn(col).setCellRenderer(permRender);
        }

        tblRoleMatrix.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblRoleMatrix.getSelectedRow() >= 0) {
                loadSelectedRoleToForm(tblRoleMatrix.getSelectedRow());
            }
        });

        tableCard.add(new JScrollPane(tblRoleMatrix), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formCard, tableCard);
        split.setResizeWeight(0.38);
        split.setDividerSize(6);
        split.setBorder(null);

        panel.add(split, BorderLayout.CENTER);

        reloadRoleMatrixTable();

        JTabbedPane roleUserTabs = new JTabbedPane();
        roleUserTabs.setFont(UITheme.FONT_BOLD);
        roleUserTabs.addTab("Role Permission Matrix", panel);
        roleUserTabs.addTab("User Accounts Management", UITheme.createScrollableTab(createUserAccountsSubPanel()));

        JPanel rootRoleUser = new JPanel(new BorderLayout());
        rootRoleUser.setBackground(UITheme.BG_MAIN);
        rootRoleUser.add(roleUserTabs, BorderLayout.CENTER);
        return rootRoleUser;
    }

    private JPanel createUserAccountsSubPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formCard = UITheme.createCard("Manage Staff User Accounts");
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtUUsername = UITheme.createTextField(16, JTextField.LEFT);
        JTextField txtUPassword = UITheme.createTextField(16, JTextField.LEFT);
        JTextField txtUFullName = UITheme.createTextField(20, JTextField.LEFT);
        JTextField txtUEmail = UITheme.createTextField(20, JTextField.LEFT);
        JComboBox<String> cmbURole = new JComboBox<>(new String[]{
            "ADMIN", "DISPATCH_ORDER", "CALL_CENTER", "MAIL_TEAM", "TECH_SUPPORT", "ACCOUNTS"
        });
        JComboBox<String> cmbURegion = new JComboBox<>(new String[]{"ALL", "NORTH", "CENTRAL", "SOUTH"});
        JComboBox<String> cmbUStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formCard.add(txtUUsername, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(new JLabel("Password:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; formCard.add(txtUPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formCard.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formCard.add(txtUFullName, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(new JLabel("Email: *"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; formCard.add(txtUEmail, gbc);

        // Real-time email validation visual feedback (border & tooltip)
        javax.swing.border.Border defaultEmailBorder = txtUEmail.getBorder();
        txtUEmail.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void validateInput() {
                String val = txtUEmail.getText().trim();
                if (val.isEmpty()) {
                    txtUEmail.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(239, 68, 68), 1),
                            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
                    txtUEmail.setToolTipText("Email is required (e.g., user@domain.com)");
                } else if (!isValidEmail(val)) {
                    txtUEmail.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(239, 68, 68), 1),
                            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
                    txtUEmail.setToolTipText("Invalid email format (e.g., user@domain.com)");
                } else {
                    txtUEmail.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(16, 185, 129), 1),
                            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
                    txtUEmail.setToolTipText("Valid email address");
                }
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { validateInput(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { validateInput(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { validateInput(); }
        });

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; formCard.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formCard.add(cmbURole, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(new JLabel("Region:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; formCard.add(cmbURegion, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; formCard.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formCard.add(cmbUStatus, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        btnPanel.setOpaque(false);
        JButton btnAdd = UITheme.createPrimaryButton("+ Add User");
        JButton btnUpdate = UITheme.createButton("Save Update", new Color(16, 185, 129));
        JButton btnDelete = UITheme.createButton("Delete User", new Color(239, 68, 68));
        JButton btnClear = UITheme.createSecondaryButton("Clear Form");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4;
        formCard.add(btnPanel, gbc);

        DefaultTableModel userModel = new DefaultTableModel(
                new String[]{"ID", "Username", "Password", "Full Name", "Role", "Email", "Region", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblUsers = new JTable(userModel);
        UITheme.styleTable(tblUsers);

        Runnable loadUsers = () -> {
            userModel.setRowCount(0);
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.Statement st = conn.createStatement();
                 java.sql.ResultSet rs = st.executeQuery(
                         "SELECT UserId, Username, Password, FullName, Role, Email, Region, Status FROM Users ORDER BY UserId DESC")) {
                while (rs.next()) {
                    userModel.addRow(new Object[]{
                        rs.getInt("UserId"), rs.getString("Username"),
                        rs.getString("Password"),
                        rs.getString("FullName"), rs.getString("Role"),
                        rs.getString("Email"), rs.getString("Region"),
                        rs.getString("Status")
                    });
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Error loading users: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        };

        tblUsers.getSelectionModel().addListSelectionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                txtUUsername.setText(String.valueOf(userModel.getValueAt(row, 1)));
                txtUUsername.setEditable(false);
                txtUPassword.setText(userModel.getValueAt(row, 2) != null ? String.valueOf(userModel.getValueAt(row, 2)) : "");
                txtUFullName.setText(String.valueOf(userModel.getValueAt(row, 3)));
                cmbURole.setSelectedItem(String.valueOf(userModel.getValueAt(row, 4)));
                txtUEmail.setText(userModel.getValueAt(row, 5) != null ? String.valueOf(userModel.getValueAt(row, 5)) : "");
                cmbURegion.setSelectedItem(userModel.getValueAt(row, 6) != null ? String.valueOf(userModel.getValueAt(row, 6)) : "ALL");
                cmbUStatus.setSelectedItem(userModel.getValueAt(row, 7) != null ? String.valueOf(userModel.getValueAt(row, 7)) : "ACTIVE");
            }
        });

        btnClear.addActionListener(e -> {
            txtUUsername.setText(""); txtUUsername.setEditable(true);
            txtUPassword.setText(""); txtUFullName.setText(""); txtUEmail.setText("");
            txtUEmail.setBorder(defaultEmailBorder);
            txtUEmail.setToolTipText(null);
            cmbURole.setSelectedIndex(0); cmbURegion.setSelectedIndex(0); cmbUStatus.setSelectedIndex(0);
            tblUsers.clearSelection();
        });

        btnAdd.addActionListener(e -> {
            String uname = txtUUsername.getText().trim();
            String pwd = txtUPassword.getText().trim();
            String fname = txtUFullName.getText().trim();
            String email = txtUEmail.getText().trim();
            if (uname.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Username and Password are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!isValidNameNoDigits(fname)) {
                JOptionPane.showMessageDialog(panel, "Full Name is required and must not contain numbers.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Email is required. Please enter an email address (e.g., user@domain.com).", "Validation", JOptionPane.WARNING_MESSAGE);
                txtUEmail.requestFocus();
                return;
            }
            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(panel, "Invalid Email format: '" + email + "'. Please enter a valid email address (e.g., user@domain.com).", "Validation", JOptionPane.WARNING_MESSAGE);
                txtUEmail.requestFocus();
                return;
            }
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO Users (Username, Password, FullName, Role, Email, Region, Status) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, uname);
                ps.setString(2, pwd);
                ps.setString(3, fname);
                ps.setString(4, (String) cmbURole.getSelectedItem());
                ps.setString(5, email);
                ps.setString(6, (String) cmbURegion.getSelectedItem());
                ps.setString(7, (String) cmbUStatus.getSelectedItem());
                ps.executeUpdate();
                loadUsers.run();
                reloadRoleMatrixTable();
                btnClear.doClick();
                JOptionPane.showMessageDialog(panel, "User account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Add user failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a user account to update.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int userId = (int) userModel.getValueAt(row, 0);
            String fname = txtUFullName.getText().trim();
            String email = txtUEmail.getText().trim();
            String pwd = txtUPassword.getText().trim();
            if (!isValidNameNoDigits(fname)) {
                JOptionPane.showMessageDialog(panel, "Full Name is required and must not contain numbers.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Email is required. Please enter an email address (e.g., user@domain.com).", "Validation", JOptionPane.WARNING_MESSAGE);
                txtUEmail.requestFocus();
                return;
            }
            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(panel, "Invalid Email format: '" + email + "'. Please enter a valid email address (e.g., user@domain.com).", "Validation", JOptionPane.WARNING_MESSAGE);
                txtUEmail.requestFocus();
                return;
            }
            String sql = pwd.isEmpty()
                    ? "UPDATE Users SET FullName=?, Role=?, Email=?, Region=?, Status=? WHERE UserId=?"
                    : "UPDATE Users SET FullName=?, Role=?, Email=?, Region=?, Status=?, Password=? WHERE UserId=?";
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, fname);
                ps.setString(2, (String) cmbURole.getSelectedItem());
                ps.setString(3, email);
                ps.setString(4, (String) cmbURegion.getSelectedItem());
                ps.setString(5, (String) cmbUStatus.getSelectedItem());
                if (pwd.isEmpty()) {
                    ps.setInt(6, userId);
                } else {
                    ps.setString(6, pwd);
                    ps.setInt(7, userId);
                }
                ps.executeUpdate();
                loadUsers.run();
                reloadRoleMatrixTable();
                JOptionPane.showMessageDialog(panel, "User account updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Update user failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a user account to delete.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int userId = (int) userModel.getValueAt(row, 0);
            String status = userModel.getValueAt(row, 7) != null ? userModel.getValueAt(row, 7).toString() : "";
            if ("ACTIVE".equalsIgnoreCase(status)) {
                JOptionPane.showMessageDialog(panel, 
                        "Cannot delete an ACTIVE account.\nPlease set status to INACTIVE before deleting.", 
                        "Action Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (currentUser != null && userId == currentUser.getUserId()) {
                JOptionPane.showMessageDialog(panel, "Cannot delete the currently logged-in account.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (JOptionPane.showConfirmDialog(panel, "Delete selected user account?", "Confirm Delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement("DELETE FROM Users WHERE UserId=?")) {
                ps.setInt(1, userId);
                ps.executeUpdate();
                loadUsers.run();
                reloadRoleMatrixTable();
                btnClear.doClick();
                JOptionPane.showMessageDialog(panel, "User account deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Delete user failed (user may have linked tickets/requests): " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        loadUsers.run();
        panel.add(formCard, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblUsers), BorderLayout.CENTER);
        return panel;
    }

    private void clearRoleForm() {
        selectedRoleId = -1;
        txtRoleCode.setText("");
        txtRoleCode.setEditable(true);
        txtRoleName.setText("");
        txtRoleDesc.setText("");
        comboRoleStatus.setSelectedIndex(0);
        chkPermUsers.setSelected(false);
        chkPermLodge.setSelected(false);
        chkPermUpdate.setSelected(false);
        chkPermDispatches.setSelected(false);
        chkPermOrders.setSelected(false);
        chkPermProducts.setSelected(false);
        chkPermReqEq.setSelected(false);
        chkPermReports.setSelected(false);
        tblRoleMatrix.clearSelection();
    }

    private void loadSelectedRoleToForm(int row) {
        try {
            selectedRoleId = (int) modelRoleMatrix.getValueAt(row, 0);
            String code = String.valueOf(modelRoleMatrix.getValueAt(row, 1));
            String name = String.valueOf(modelRoleMatrix.getValueAt(row, 2));

            txtRoleCode.setText(code);
            txtRoleCode.setEditable(false);
            txtRoleName.setText(name);

            chkPermUsers.setSelected("YES".equals(modelRoleMatrix.getValueAt(row, 4)));
            chkPermLodge.setSelected("YES".equals(modelRoleMatrix.getValueAt(row, 5)));
            chkPermUpdate.setSelected("YES".equals(modelRoleMatrix.getValueAt(row, 6)));
            chkPermDispatches.setSelected("YES".equals(modelRoleMatrix.getValueAt(row, 7)));
            chkPermOrders.setSelected("YES".equals(modelRoleMatrix.getValueAt(row, 8)));
            chkPermProducts.setSelected("YES".equals(modelRoleMatrix.getValueAt(row, 9)));
            chkPermReqEq.setSelected("YES".equals(modelRoleMatrix.getValueAt(row, 10)));
            chkPermReports.setSelected("YES".equals(modelRoleMatrix.getValueAt(row, 11)));

            comboRoleStatus.setSelectedItem(String.valueOf(modelRoleMatrix.getValueAt(row, 12)));
            txtRoleDesc.setText(String.valueOf(modelRoleMatrix.getValueAt(row, 13)));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void reloadRoleMatrixTable() {
        try {
            ensureDefaultRoleUsers();
            modelRoleMatrix.setRowCount(0);
            List<Role> roles = roleDAO.getAll();
            for (Role r : roles) {
                int userCount = roleDAO.countLinkedUsers(r.getRoleCode());
                modelRoleMatrix.addRow(new Object[]{
                    r.getRoleId(),
                    r.getRoleCode(),
                    r.getRoleName(),
                    userCount + " users",
                    r.isCanManageUsers() ? "YES" : "-",
                    r.isCanLodgeComplaints() ? "YES" : "-",
                    r.isCanUpdateComplaints() ? "YES" : "-",
                    r.isCanManageDispatches() ? "YES" : "-",
                    r.isCanManageOrders() ? "YES" : "-",
                    r.isCanManageProducts() ? "YES" : "-",
                    r.isCanApproveRequisitions() ? "YES" : "-",
                    r.isCanViewReports() ? "YES" : "-",
                    r.getStatus(),
                    r.getDescription() != null ? r.getDescription() : ""
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading role matrix: " + ex.getMessage());
        }
    }

    private static volatile boolean defaultRoleUsersEnsured = false;

    private void ensureDefaultRoleUsers() {
        if (defaultRoleUsersEnsured) return;
        try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
             java.sql.Statement st = conn.createStatement()) {
            st.execute("IF COL_LENGTH('Users', 'Region') IS NULL ALTER TABLE Users ADD Region NVARCHAR(50) NULL DEFAULT 'ALL'");
            
            Object[][] defaultUsers = {
                {"admin_an",    "admin123",    "Administrator An",              "ADMIN",          "admin_an@tele-comsupport.com",   "ALL"},
                {"admin",       "admin123",    "System Administrator",          "ADMIN",          "admin@tele-comsupport.com",      "ALL"},
                {"callcenter1", "call123",     "Mary FrontDesk (South)",        "CALL_CENTER",    "frontdesk1@tele-comsupport.com", "SOUTH"},
                {"callcenter2", "call123",     "Ha FrontDesk (North)",          "CALL_CENTER",    "frontdesk2@tele-comsupport.com", "NORTH"},
                {"callcenter3", "call123",     "Thao FrontDesk (Central)",      "CALL_CENTER",    "frontdesk3@tele-comsupport.com", "CENTRAL"},
                {"tech1",       "tech123",     "David Support Tech (South)",    "TECH_SUPPORT",   "tech1@tele-comsupport.com",      "SOUTH"},
                {"tech2",       "tech123",     "Tuan Support Tech (North)",     "TECH_SUPPORT",   "tech2@tele-comsupport.com",      "NORTH"},
                {"tech3",       "tech123",     "Bao Support Tech (Central)",    "TECH_SUPPORT",   "tech3@tele-comsupport.com",      "CENTRAL"},
                {"dispatch1",   "dispatch123", "John Dispatcher (South)",       "DISPATCH_ORDER", "dispatch1@tele-comsupport.com",  "SOUTH"},
                {"dispatch2",   "dispatch123", "Quang Dispatcher (North)",      "DISPATCH_ORDER", "dispatch2@tele-comsupport.com",  "NORTH"},
                {"dispatch3",   "dispatch123", "Phuong Dispatcher (Central)",   "DISPATCH_ORDER", "dispatch3@tele-comsupport.com",  "CENTRAL"},
                {"accountant",  "account123",  "Alice Accounts (South)",        "ACCOUNTS",       "accounts1@tele-comsupport.com",  "SOUTH"},
                {"accountant2", "account123",  "Linh Accounts (North)",         "ACCOUNTS",       "accounts2@tele-comsupport.com",  "NORTH"},
                {"accountant3", "account123",  "Hoang Accounts (Central)",      "ACCOUNTS",       "accounts3@tele-comsupport.com",  "CENTRAL"},
                {"mailteam1",   "mail123",     "Emma BackEnd Mail (South)",     "MAIL_TEAM",      "mail1@tele-comsupport.com",      "SOUTH"},
                {"mailteam2",   "mail123",     "Lan BackEnd Mail (North)",      "MAIL_TEAM",      "mail2@tele-comsupport.com",      "NORTH"},
                {"mailteam3",   "mail123",     "Minh BackEnd Mail (Central)",   "MAIL_TEAM",      "mail3@tele-comsupport.com",      "CENTRAL"}
            };

            for (Object[] u : defaultUsers) {
                String uname = (String) u[0];
                try (java.sql.PreparedStatement psCheck = conn.prepareStatement("SELECT COUNT(*) FROM Users WHERE Username = ?")) {
                    psCheck.setString(1, uname);
                    try (java.sql.ResultSet rs = psCheck.executeQuery()) {
                        if (rs.next() && rs.getInt(1) == 0) {
                            try (java.sql.PreparedStatement psIns = conn.prepareStatement(
                                    "INSERT INTO Users (Username, Password, FullName, Role, Email, Region, Status) VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')")) {
                                psIns.setString(1, (String) u[0]);
                                psIns.setString(2, (String) u[1]);
                                psIns.setString(3, (String) u[2]);
                                psIns.setString(4, (String) u[3]);
                                psIns.setString(5, (String) u[4]);
                                psIns.setString(6, (String) u[5]);
                                psIns.executeUpdate();
                            }
                        }
                    }
                }
            }
            defaultRoleUsersEnsured = true;
        } catch (Exception ignored) {
        }
    }

    private void addRoleAction() {
        String code = txtRoleCode.getText().trim().toUpperCase();
        String name = txtRoleName.getText().trim();
        String desc = txtRoleDesc.getText().trim();

        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Role Code and Role Name.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (roleDAO.getByCode(code) != null) {
                JOptionPane.showMessageDialog(this, "A role with code '" + code + "' already exists.", "Duplicate Role", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Role r = new Role(code, name, desc);
            r.setCanManageUsers(chkPermUsers.isSelected());
            r.setCanLodgeComplaints(chkPermLodge.isSelected());
            r.setCanUpdateComplaints(chkPermUpdate.isSelected());
            r.setCanManageDispatches(chkPermDispatches.isSelected());
            r.setCanManageOrders(chkPermOrders.isSelected());
            r.setCanManageProducts(chkPermProducts.isSelected());
            r.setCanApproveRequisitions(chkPermReqEq.isSelected());
            r.setCanViewReports(chkPermReports.isSelected());
            r.setStatus((String) comboRoleStatus.getSelectedItem());

            roleDAO.insert(r);
            JOptionPane.showMessageDialog(this, "Role configuration inserted successfully!", "Role Added", JOptionPane.INFORMATION_MESSAGE);
            clearRoleForm();
            reloadRoleMatrixTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error inserting role configuration: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRoleAction() {
        if (selectedRoleId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a role from the matrix table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = txtRoleName.getText().trim();
        String desc = txtRoleDesc.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Role Name cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Role r = roleDAO.getById(selectedRoleId);
            if (r == null) return;

            r.setRoleName(name);
            r.setDescription(desc);
            r.setCanManageUsers(chkPermUsers.isSelected());
            r.setCanLodgeComplaints(chkPermLodge.isSelected());
            r.setCanUpdateComplaints(chkPermUpdate.isSelected());
            r.setCanManageDispatches(chkPermDispatches.isSelected());
            r.setCanManageOrders(chkPermOrders.isSelected());
            r.setCanManageProducts(chkPermProducts.isSelected());
            r.setCanApproveRequisitions(chkPermReqEq.isSelected());
            r.setCanViewReports(chkPermReports.isSelected());
            r.setStatus((String) comboRoleStatus.getSelectedItem());

            roleDAO.update(r);
            JOptionPane.showMessageDialog(this, "Role configuration updated successfully!", "Role Updated", JOptionPane.INFORMATION_MESSAGE);
            reloadRoleMatrixTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating role configuration: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRoleAction() {
        if (selectedRoleId <= 0) {
            JOptionPane.showMessageDialog(this, "Please select a role from the matrix table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String roleCode = txtRoleCode.getText().trim();
        String roleName = txtRoleName.getText().trim();

        if ("ADMIN".equalsIgnoreCase(roleCode)) {
            JOptionPane.showMessageDialog(this, "The primary ADMIN role cannot be deleted.", "Protected System Role", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int linkedUsers = roleDAO.countLinkedUsers(roleCode);
            if (linkedUsers > 0) {
                JOptionPane.showMessageDialog(this,
                        "Cannot delete role '" + roleName + "' (" + roleCode + ") because it is assigned to " + linkedUsers + " active user account(s).\n"
                        + "Please reassign or remove linked users first before deleting this role.",
                        "User Links Conflict",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error checking user links: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete role: " + roleName + " (" + roleCode + ")?",
                "Confirm Delete Role",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                roleDAO.delete(selectedRoleId, roleCode);
                JOptionPane.showMessageDialog(this, "Role deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                clearRoleForm();
                reloadRoleMatrixTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting role: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==========================================
    // 7. CITY & SERVICE CENTER MANAGEMENT PANEL
    // ==========================================
    private DefaultTableModel modelCities;
    private JTable tblCities;
    private JTextField txtCityCode;
    private JTextField txtCityName;
    private JTextField txtCityRegion;

    private DefaultTableModel modelCenters;
    private JTable tblCenters;
    private JTextField txtCenterCode;
    private JTextField txtCenterName;
    private JComboBox<City> comboCenterCity;
    private JTextField txtCenterAddress;
    private JTextField txtCenterPhone;
    private JTextField txtCenterEmail;
    private JTextField txtCenterManager;

    private JPanel createCentersAndCitiesPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(UITheme.BG_MAIN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        javax.swing.JTabbedPane tabbedPane = new javax.swing.JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_BOLD);

        // Sub-Tab 1: Service Centers Panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(UITheme.BG_MAIN);

        JPanel centerFormCard = UITheme.createCard("Service Center Details");
        centerFormCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        centerFormCard.add(new JLabel("Center Code:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtCenterCode = UITheme.createTextField(10);
        txtCenterCode.setText("CTR-HN03");
        centerFormCard.add(txtCenterCode, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        centerFormCard.add(new JLabel("Center Name:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtCenterName = UITheme.createTextField(15);
        txtCenterName.setText("Ba Dinh Technical Center");
        centerFormCard.add(txtCenterName, gbc);

        gbc.gridx = 4; gbc.weightx = 0.0;
        centerFormCard.add(new JLabel("City:"), gbc);
        gbc.gridx = 5; gbc.weightx = 1.0;
        comboCenterCity = new JComboBox<>();
        centerFormCard.add(comboCenterCity, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        centerFormCard.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        txtCenterAddress = UITheme.createTextField(25);
        txtCenterAddress.setText("Số 15 Kim Mã, Q. Ba Đình, Hà Nội");
        centerFormCard.add(txtCenterAddress, gbc);

        gbc.gridx = 4; gbc.gridwidth = 1; gbc.weightx = 0.0;
        centerFormCard.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 5; gbc.weightx = 1.0;
        txtCenterPhone = UITheme.createTextField(12);
        txtCenterPhone.setText("024-38392005");
        centerFormCard.add(txtCenterPhone, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        centerFormCard.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtCenterEmail = UITheme.createTextField(15);
        txtCenterEmail.setText("center.hn03@tele-comsupport.com");
        centerFormCard.add(txtCenterEmail, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        centerFormCard.add(new JLabel("Manager Name:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        txtCenterManager = UITheme.createTextField(15);
        txtCenterManager.setText("Nguyễn Văn Hùng");
        centerFormCard.add(txtCenterManager, gbc);

        // Action Buttons
        gbc.gridx = 4; gbc.gridwidth = 2; gbc.weightx = 1.0;
        JPanel centerBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        centerBtnPanel.setOpaque(false);

        JButton btnAddCenter = UITheme.createPrimaryButton("+ Add Center");
        btnAddCenter.addActionListener(e -> addServiceCenter());
        centerBtnPanel.add(btnAddCenter);

        JButton btnUpdateCenter = UITheme.createButton("Update Selected", new Color(13, 148, 136));
        btnUpdateCenter.addActionListener(e -> updateServiceCenter());
        centerBtnPanel.add(btnUpdateCenter);

        JButton btnDeleteCenter = UITheme.createButton("Delete", new Color(220, 38, 38));
        btnDeleteCenter.addActionListener(e -> deleteServiceCenter());
        centerBtnPanel.add(btnDeleteCenter);

        centerFormCard.add(centerBtnPanel, gbc);

        centerPanel.add(centerFormCard, BorderLayout.NORTH);

        String[] centerCols = {"Center ID", "Code", "Center Name", "City", "Address", "Phone", "Email", "Manager", "Status"};
        modelCenters = new DefaultTableModel(centerCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCenters = new JTable(modelCenters);
        UITheme.styleTable(tblCenters);
        tblCenters.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Customize column widths for comfortable visibility without clipping
        int[] centerWidths = {75, 110, 240, 130, 260, 120, 230, 150, 90};
        for (int i = 0; i < centerWidths.length && i < tblCenters.getColumnCount(); i++) {
            tblCenters.getColumnModel().getColumn(i).setPreferredWidth(centerWidths[i]);
        }

        // Center Center ID, Code, Phone and Status columns
        javax.swing.table.DefaultTableCellRenderer centerAlignRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerAlignRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblCenters.getColumnModel().getColumn(0).setCellRenderer(centerAlignRenderer);
        tblCenters.getColumnModel().getColumn(1).setCellRenderer(centerAlignRenderer);
        tblCenters.getColumnModel().getColumn(5).setCellRenderer(centerAlignRenderer);
        tblCenters.getColumnModel().getColumn(8).setCellRenderer(centerAlignRenderer);

        tblCenters.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblCenters.getSelectedRow() >= 0) {
                int row = tblCenters.getSelectedRow();
                txtCenterCode.setText(String.valueOf(modelCenters.getValueAt(row, 1)));
                txtCenterName.setText(String.valueOf(modelCenters.getValueAt(row, 2)));
                txtCenterAddress.setText(String.valueOf(modelCenters.getValueAt(row, 4)));
                txtCenterPhone.setText(String.valueOf(modelCenters.getValueAt(row, 5)));
                Object em = modelCenters.getValueAt(row, 6);
                txtCenterEmail.setText(em != null ? em.toString() : "");
                Object mgr = modelCenters.getValueAt(row, 7);
                txtCenterManager.setText(mgr != null ? mgr.toString() : "");

                String cityName = String.valueOf(modelCenters.getValueAt(row, 3));
                for (int i = 0; i < comboCenterCity.getItemCount(); i++) {
                    City c = comboCenterCity.getItemAt(i);
                    if (c.getCityName().equalsIgnoreCase(cityName)) {
                        comboCenterCity.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
        centerPanel.add(new JScrollPane(tblCenters), BorderLayout.CENTER);

        // Sub-Tab 2: Cities Panel
        JPanel citiesPanel = new JPanel(new BorderLayout(10, 10));
        citiesPanel.setBackground(UITheme.BG_MAIN);

        JPanel cityFormCard = UITheme.createCard("City & Province Details");
        cityFormCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));

        cityFormCard.add(new JLabel("City Code:"));
        txtCityCode = UITheme.createTextField(8);
        txtCityCode.setText("QN");
        cityFormCard.add(txtCityCode);

        cityFormCard.add(new JLabel("City Name:"));
        txtCityName = UITheme.createTextField(15);
        txtCityName.setText("Quảng Ninh");
        cityFormCard.add(txtCityName);

        cityFormCard.add(new JLabel("Region:"));
        txtCityRegion = UITheme.createTextField(12);
        txtCityRegion.setText("Miền Bắc");
        cityFormCard.add(txtCityRegion);

        JButton btnAddCity = UITheme.createPrimaryButton("+ Add City");
        btnAddCity.addActionListener(e -> addCity());
        cityFormCard.add(btnAddCity);

        JButton btnUpdateCity = UITheme.createButton("Update Selected", new Color(13, 148, 136));
        btnUpdateCity.addActionListener(e -> updateCity());
        cityFormCard.add(btnUpdateCity);

        JButton btnDeleteCity = UITheme.createButton("Delete", new Color(220, 38, 38));
        btnDeleteCity.addActionListener(e -> deleteCity());
        cityFormCard.add(btnDeleteCity);

        citiesPanel.add(cityFormCard, BorderLayout.NORTH);

        String[] cityCols = {"City ID", "City Code", "City Name", "Region", "Status"};
        modelCities = new DefaultTableModel(cityCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCities = new JTable(modelCities);
        UITheme.styleTable(tblCities);
        tblCities.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblCities.getSelectedRow() >= 0) {
                int row = tblCities.getSelectedRow();
                txtCityCode.setText(String.valueOf(modelCities.getValueAt(row, 1)));
                txtCityName.setText(String.valueOf(modelCities.getValueAt(row, 2)));
                Object reg = modelCities.getValueAt(row, 3);
                txtCityRegion.setText(reg != null ? reg.toString() : "");
            }
        });
        citiesPanel.add(new JScrollPane(tblCities), BorderLayout.CENTER);

        tabbedPane.addTab("Service Centers by City", UITheme.createScrollableTab(centerPanel));
        tabbedPane.addTab("Cities & Provinces", UITheme.createScrollableTab(citiesPanel));

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        reloadCityCombosAndTables();
        return UITheme.createFormContainer(
                "Service Centers & Operational Regions Management Form",
                "CITY & SERVICE CENTERS NETWORK",
                mainPanel
        );
    }

    private void reloadCityCombosAndTables() {
        try {
            comboCenterCity.removeAllItems();
            List<City> cities = cityDAO.getAll();
            for (City c : cities) comboCenterCity.addItem(c);

            modelCities.setRowCount(0);
            for (City c : cities) {
                modelCities.addRow(new Object[]{
                    c.getCityId(),
                    c.getCityCode(),
                    c.getCityName(),
                    c.getRegion(),
                    c.getStatus()
                });
            }

            modelCenters.setRowCount(0);
            List<ServiceCenter> centers = serviceCenterDAO.getAll();
            for (ServiceCenter sc : centers) {
                modelCenters.addRow(new Object[]{
                    sc.getCenterId(),
                    sc.getCenterCode(),
                    sc.getCenterName(),
                    sc.getCityName(),
                    sc.getAddress(),
                    sc.getPhone(),
                    sc.getEmail(),
                    sc.getManagerName(),
                    sc.getStatus()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void addCity() {
        String code = txtCityCode.getText().trim();
        String name = txtCityName.getText().trim();
        String region = txtCityRegion.getText().trim();
        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter City Code and City Name.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            City c = new City(0, code, name, region, "ACTIVE");
            cityDAO.insert(c);
            JOptionPane.showMessageDialog(this, "City added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            reloadCityCombosAndTables();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to add city: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCity() {
        int row = tblCities.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a city to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cityId = (int) modelCities.getValueAt(row, 0);
        String code = txtCityCode.getText().trim();
        String name = txtCityName.getText().trim();
        String region = txtCityRegion.getText().trim();
        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter City Code and City Name.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            City c = new City(cityId, code, name, region, "ACTIVE");
            cityDAO.update(c);
            JOptionPane.showMessageDialog(this, "City updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            reloadCityCombosAndTables();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update city: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCity() {
        int row = tblCities.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a city to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cityId = (int) modelCities.getValueAt(row, 0);
        String cityName = String.valueOf(modelCities.getValueAt(row, 2));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete city: " + cityName + "?\nNote: Deletion will fail if service centers are registered in this city.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                cityDAO.delete(cityId);
                JOptionPane.showMessageDialog(this, "City deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                reloadCityCombosAndTables();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Cannot delete city (service centers exist): " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addServiceCenter() {
        String code = txtCenterCode.getText().trim();
        String name = txtCenterName.getText().trim();
        City city = (City) comboCenterCity.getSelectedItem();
        String addr = txtCenterAddress.getText().trim();
        String phone = txtCenterPhone.getText().trim();
        String email = txtCenterEmail.getText().trim();
        String manager = txtCenterManager.getText().trim();
        if (code.isEmpty() || name.isEmpty() || city == null || addr.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in Code, Name, City, Address, and Phone.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Invalid Phone Number. Must contain 7-20 digits and no letters.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!manager.isEmpty() && !isValidNameNoDigits(manager)) {
            JOptionPane.showMessageDialog(this, "Manager Name must not contain numbers.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.isEmpty() && !isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid Email format.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            ServiceCenter sc = new ServiceCenter();
            sc.setCenterCode(code);
            sc.setCenterName(name);
            sc.setCityId(city.getCityId());
            sc.setAddress(addr);
            sc.setPhone(phone);
            sc.setEmail(txtCenterEmail.getText().trim());
            sc.setManagerName(txtCenterManager.getText().trim());
            sc.setStatus("ACTIVE");

            serviceCenterDAO.insert(sc);
            JOptionPane.showMessageDialog(this, "Service Center created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            reloadCityCombosAndTables();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to add service center: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateServiceCenter() {
        int row = tblCenters.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a service center to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int centerId = (int) modelCenters.getValueAt(row, 0);
        String code = txtCenterCode.getText().trim();
        String name = txtCenterName.getText().trim();
        City city = (City) comboCenterCity.getSelectedItem();
        String addr = txtCenterAddress.getText().trim();
        String phone = txtCenterPhone.getText().trim();
        String email = txtCenterEmail.getText().trim();
        String manager = txtCenterManager.getText().trim();
        if (code.isEmpty() || name.isEmpty() || city == null || addr.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please provide Code, Name, City, Address, and Phone.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Invalid Phone Number. Must contain 10-20 digits and no letters.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!manager.isEmpty() && !isValidNameNoDigits(manager)) {
            JOptionPane.showMessageDialog(this, "Manager Name must not contain numbers.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.isEmpty() && !isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid Email format.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            ServiceCenter sc = new ServiceCenter();
            sc.setCenterId(centerId);
            sc.setCenterCode(code);
            sc.setCenterName(name);
            sc.setCityId(city.getCityId());
            sc.setAddress(addr);
            sc.setPhone(phone);
            sc.setEmail(txtCenterEmail.getText().trim());
            sc.setManagerName(txtCenterManager.getText().trim());
            sc.setStatus("ACTIVE");

            serviceCenterDAO.update(sc);
            JOptionPane.showMessageDialog(this, "Service Center updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            reloadCityCombosAndTables();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update service center: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteServiceCenter() {
        int row = tblCenters.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a service center to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int centerId = (int) modelCenters.getValueAt(row, 0);
        String centerName = String.valueOf(modelCenters.getValueAt(row, 2));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete service center: " + centerName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                serviceCenterDAO.delete(centerId);
                JOptionPane.showMessageDialog(this, "Service Center deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                reloadCityCombosAndTables();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Cannot delete service center: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==========================================
    // 7. COMPONENT & SPARE PARTS MANAGEMENT PANEL
    // ==========================================
    private DefaultTableModel modelComponents;
    private JTable tblComponents;
    private JTextField txtSearchCompKeyword;
    private JComboBox<String> comboFilterCompBrand;
    private JComboBox<String> comboFilterCompSupplier;

    private JTextField txtCompCode;
    private JTextField txtCompName;
    private JComboBox<String> comboCompCategory;
    private JComboBox<String> comboCompBrand;
    private JComboBox<String> comboCompSupplier;
    private JTextField txtCompQty;
    private JTextField txtCompPrice;
    private JTextField txtCompWarranty;
    private JComboBox<String> comboCompStatus;
    private JTextField txtCompDesc;

    // Component Analytics & Low-Stock Alert UI
    private ComponentInventoryChartPanel compUsageChartPanel;
    private JComboBox<String> comboCompAnalyticsMode;
    private JComboBox<String> comboCompAnalyticsPeriod;
    private JTextField txtCompAlertThreshold;
    private DefaultTableModel modelCompUsageTable;
    private JTable tblCompUsage;
    private JLabel lblTotalUsedParts;
    private JLabel lblCriticalStockCount;
    private JLabel lblTotalStockValue;

    private JPanel createComponentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form Card (Add / Update Component)
        JPanel formCard = UITheme.createCard("Component & Spare Part Details (Supplier & Brand)");
        formCard.setLayout(new BorderLayout(10, 10));

        JPanel formGrid = new JPanel(new GridLayout(6, 4, 10, 8));
        formGrid.setBackground(Color.WHITE);

        // Row 1
        formGrid.add(new JLabel("Component Code:"));
        txtCompCode = UITheme.createTextField(10);
        formGrid.add(txtCompCode);

        formGrid.add(new JLabel("Component Name:"));
        txtCompName = UITheme.createTextField(15);
        formGrid.add(txtCompName);

        // Row 2
        formGrid.add(new JLabel("Category:"));
        comboCompCategory = new JComboBox<>(new String[]{"Chipset", "IC", "Audio", "Display", "Power", "Cable", "Keypad", "Other"});
        comboCompCategory.setEditable(true);
        formGrid.add(comboCompCategory);

        formGrid.add(new JLabel("Brand:"));
        comboCompBrand = new JComboBox<>(new String[]{"Toshiba", "Sony", "Panasonic", "Samsung", "Texas Instruments", "Foxconn", "Intel", "Other"});
        comboCompBrand.setEditable(true);
        formGrid.add(comboCompBrand);

        // Row 3
        formGrid.add(new JLabel("Supplier:"));
        comboCompSupplier = new JComboBox<>(new String[]{"Hong Phat Store", "DigiKey Corp", "Minh Duc Electronics", "Global Tech Supplies", "Tan Phat Component", "Other"});
        comboCompSupplier.setEditable(true);
        formGrid.add(comboCompSupplier);

        formGrid.add(new JLabel("Stock Quantity:"));
        txtCompQty = UITheme.createTextField(6, JTextField.RIGHT);
        txtCompQty.setText("50");
        formGrid.add(txtCompQty);

        // Row 4
        formGrid.add(new JLabel("Unit Price ($):"));
        txtCompPrice = UITheme.createTextField(8, JTextField.RIGHT);
        txtCompPrice.setText("25.00");
        formGrid.add(txtCompPrice);

        formGrid.add(new JLabel("Warranty (Months):"));
        txtCompWarranty = UITheme.createTextField(4, JTextField.RIGHT);
        txtCompWarranty.setText("12");
        formGrid.add(txtCompWarranty);

        // Row 5
        formGrid.add(new JLabel("Status:"));
        comboCompStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        formGrid.add(comboCompStatus);

        formGrid.add(new JLabel("Description / Specs:"));
        txtCompDesc = UITheme.createTextField(15);
        formGrid.add(txtCompDesc);

        formCard.add(formGrid, BorderLayout.CENTER);

        // Action Buttons for Component
        JPanel formBtnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        formBtnBar.setBackground(Color.WHITE);

        JButton btnAddComp = UITheme.createPrimaryButton("+ Add Component");
        btnAddComp.addActionListener(e -> addComponentAction());

        JButton btnUpdateComp = UITheme.createSuccessButton("Save Update");
        btnUpdateComp.addActionListener(e -> updateComponentAction());

        JButton btnDeleteComp = UITheme.createButton("Delete Component", new Color(220, 38, 38));
        btnDeleteComp.addActionListener(e -> deleteComponentAction());

        JButton btnClearComp = UITheme.createSecondaryButton("Clear Form");
        btnClearComp.addActionListener(e -> clearComponentForm());

        formBtnBar.add(btnAddComp);
        formBtnBar.add(btnUpdateComp);
        formBtnBar.add(btnDeleteComp);
        formBtnBar.add(btnClearComp);

        formCard.add(formBtnBar, BorderLayout.SOUTH);

        // Search & Filter Panel
        JPanel filterCard = UITheme.createCard("Search & Filter Spare Parts");
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));

        filterCard.add(new JLabel("Keyword:"));
        txtSearchCompKeyword = UITheme.createTextField(12);
        filterCard.add(txtSearchCompKeyword);

        filterCard.add(new JLabel("Brand:"));
        comboFilterCompBrand = new JComboBox<>(new String[]{"All Brands", "Toshiba", "Sony", "Panasonic", "Samsung", "Texas Instruments", "Foxconn"});
        filterCard.add(comboFilterCompBrand);

        filterCard.add(new JLabel("Supplier:"));
        comboFilterCompSupplier = new JComboBox<>(new String[]{"All Suppliers", "Hong Phat Store", "DigiKey Corp", "Minh Duc Electronics", "Global Tech Supplies"});
        filterCard.add(comboFilterCompSupplier);

        JButton btnSearchComp = UITheme.createPrimaryButton("Search / Filter");
        btnSearchComp.addActionListener(e -> reloadComponentsTable());
        filterCard.add(btnSearchComp);

        JButton btnResetFilter = UITheme.createButton("Reset", new Color(100, 116, 139));
        btnResetFilter.addActionListener(e -> {
            txtSearchCompKeyword.setText("");
            comboFilterCompBrand.setSelectedIndex(0);
            comboFilterCompSupplier.setSelectedIndex(0);
            reloadComponentsTable();
        });
        filterCard.add(btnResetFilter);

        // Center Table Panel
        String[] cols = {"ID", "Code", "Component Name", "Category", "Brand", "Supplier", "Stock Qty", "Price ($)", "Warranty", "Status", "Description"};
        modelComponents = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblComponents = new JTable(modelComponents);
        UITheme.styleTable(tblComponents);

        tblComponents.getSelectionModel().addListSelectionListener(e -> {
            int row = tblComponents.getSelectedRow();
            if (row >= 0) {
                loadComponentToForm(row);
            }
        });

        JPanel topContainer = new JPanel(new BorderLayout(8, 8));
        topContainer.setOpaque(false);
        topContainer.add(filterCard, BorderLayout.NORTH);
        topContainer.add(formCard, BorderLayout.CENTER);

        panel.add(topContainer, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblComponents), BorderLayout.CENTER);

        reloadComponentsTable();

        // Sub-Tabbed Pane for Component Inventory
        JTabbedPane tabbedComponents = new JTabbedPane();
        tabbedComponents.setFont(UITheme.FONT_BOLD);
        tabbedComponents.addTab("Component & Supplier Catalog", UITheme.createScrollableTab(panel));
        tabbedComponents.addTab("Manage Suppliers", UITheme.createScrollableTab(createManageSuppliersSubPanel()));
        tabbedComponents.addTab("Manage Brands", UITheme.createScrollableTab(createManageBrandsSubPanel()));
        tabbedComponents.addTab("Stock Level Alert & Usage Report", UITheme.createScrollableTab(createComponentAnalyticsSubPanel()));

        JPanel rootCompPanel = new JPanel(new BorderLayout());
        rootCompPanel.setBackground(UITheme.BG_MAIN);
        rootCompPanel.add(tabbedComponents, BorderLayout.CENTER);

        return UITheme.createFormContainer(
                "Component, Supplier & Brand Inventory Form",
                "COMPONENT INVENTORY MANAGEMENT",
                rootCompPanel
        );
    }

    private JPanel createManageSuppliersSubPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formCard = UITheme.createCard("Manage Suppliers (UC 12)");
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtSupName = UITheme.createTextField(20, JTextField.LEFT);
        JTextField txtSupPhone = UITheme.createTextField(15, JTextField.LEFT);
        JTextField txtSupEmail = UITheme.createTextField(20, JTextField.LEFT);
        JTextField txtSupAddress = UITheme.createTextField(25, JTextField.LEFT);
        JComboBox<String> cmbSupStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel("Supplier Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formCard.add(txtSupName, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; formCard.add(txtSupPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formCard.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formCard.add(txtSupEmail, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(new JLabel("Status:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; formCard.add(cmbSupStatus, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; formCard.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1; formCard.add(txtSupAddress, gbc);
        gbc.gridwidth = 1;

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        btnPanel.setOpaque(false);
        JButton btnAdd = UITheme.createPrimaryButton("+ Add Supplier");
        JButton btnUpdate = UITheme.createButton("Save Update", new Color(16, 185, 129));
        JButton btnDelete = UITheme.createButton("Delete Supplier", new Color(239, 68, 68));
        JButton btnClear = UITheme.createSecondaryButton("Clear Form");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        formCard.add(btnPanel, gbc);

        DefaultTableModel supModel = new DefaultTableModel(
                new String[]{"ID", "Supplier Name", "Phone", "Email", "Address", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblSuppliers = new JTable(supModel);
        UITheme.styleTable(tblSuppliers);

        Runnable ensureAndLoad = () -> {
            supModel.setRowCount(0);
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.Statement st = conn.createStatement()) {
                st.execute("IF OBJECT_ID('Suppliers', 'U') IS NULL "
                        + "CREATE TABLE Suppliers ("
                        + "SupplierId INT IDENTITY(1,1) PRIMARY KEY, "
                        + "SupplierName NVARCHAR(100) NOT NULL UNIQUE, "
                        + "Phone NVARCHAR(30) NULL, "
                        + "Email NVARCHAR(100) NULL, "
                        + "Address NVARCHAR(255) NULL, "
                        + "Status NVARCHAR(20) DEFAULT 'ACTIVE')");
                try (java.sql.ResultSet cntRs = st.executeQuery("SELECT COUNT(*) FROM Suppliers")) {
                    if (cntRs.next() && cntRs.getInt(1) == 0) {
                        st.execute("INSERT INTO Suppliers (SupplierName, Phone, Email, Address, Status) VALUES "
                                + "('Hong Phat Store', '0292-3881122', 'sales@hongphat.vn', 'Can Tho, Vietnam', 'ACTIVE'),"
                                + "('Minh Duc Electronics', '028-39922334', 'contact@minhduc.vn', 'Ho Chi Minh City', 'ACTIVE'),"
                                + "('Global Tech Supply', '024-37744556', 'supply@globaltech.com', 'Ha Noi, Vietnam', 'ACTIVE')");
                    }
                }
                try (java.sql.ResultSet rs = st.executeQuery("SELECT SupplierId, SupplierName, Phone, Email, Address, Status FROM Suppliers ORDER BY SupplierId DESC")) {
                    while (rs.next()) {
                        supModel.addRow(new Object[]{
                            rs.getInt("SupplierId"), rs.getString("SupplierName"),
                            rs.getString("Phone"), rs.getString("Email"),
                            rs.getString("Address"), rs.getString("Status")
                        });
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Error loading suppliers: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        };

        tblSuppliers.getSelectionModel().addListSelectionListener(e -> {
            int row = tblSuppliers.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                txtSupName.setText(String.valueOf(supModel.getValueAt(row, 1)));
                txtSupPhone.setText(supModel.getValueAt(row, 2) != null ? String.valueOf(supModel.getValueAt(row, 2)) : "");
                txtSupEmail.setText(supModel.getValueAt(row, 3) != null ? String.valueOf(supModel.getValueAt(row, 3)) : "");
                txtSupAddress.setText(supModel.getValueAt(row, 4) != null ? String.valueOf(supModel.getValueAt(row, 4)) : "");
                cmbSupStatus.setSelectedItem(String.valueOf(supModel.getValueAt(row, 5)));
            }
        });

        btnClear.addActionListener(e -> {
            txtSupName.setText(""); txtSupPhone.setText(""); txtSupEmail.setText(""); txtSupAddress.setText("");
            cmbSupStatus.setSelectedIndex(0); tblSuppliers.clearSelection();
        });

        btnAdd.addActionListener(e -> {
            String name = txtSupName.getText().trim();
            String phone = txtSupPhone.getText().trim();
            String email = txtSupEmail.getText().trim();
            String address = txtSupAddress.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Supplier Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!isValidPhone(phone)) {
                JOptionPane.showMessageDialog(panel, "Invalid Phone Number. Must contain 10-20 digits and no letters.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (address.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Address is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (email.isEmpty() || !isValidEmail(email)) {
                JOptionPane.showMessageDialog(panel, "Valid Email is required (e.g., name@domain.com).", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO Suppliers (SupplierName, Phone, Email, Address, Status) VALUES (?, ?, ?, ?, ?)")) {
                ps.setString(1, name);
                ps.setString(2, txtSupPhone.getText().trim());
                ps.setString(3, txtSupEmail.getText().trim());
                ps.setString(4, txtSupAddress.getText().trim());
                ps.setString(5, (String) cmbSupStatus.getSelectedItem());
                ps.executeUpdate();
                ensureAndLoad.run();
                reloadSupplierCombo();
                btnClear.doClick();
                JOptionPane.showMessageDialog(panel, "Supplier added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Add supplier failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            int row = tblSuppliers.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a supplier to update.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String name = txtSupName.getText().trim();
            String phone = txtSupPhone.getText().trim();
            String email = txtSupEmail.getText().trim();
            String address = txtSupAddress.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Supplier Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!isValidPhone(phone)) {
                JOptionPane.showMessageDialog(panel, "Invalid Phone Number. Must contain 10-20 digits and no letters.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (address.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Address is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (email.isEmpty() || !isValidEmail(email)) {
                JOptionPane.showMessageDialog(panel, "Valid Email is required (e.g., name@domain.com).", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) supModel.getValueAt(row, 0);
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(
                         "UPDATE Suppliers SET SupplierName=?, Phone=?, Email=?, Address=?, Status=? WHERE SupplierId=?")) {
                ps.setString(1, txtSupName.getText().trim());
                ps.setString(2, txtSupPhone.getText().trim());
                ps.setString(3, txtSupEmail.getText().trim());
                ps.setString(4, txtSupAddress.getText().trim());
                ps.setString(5, (String) cmbSupStatus.getSelectedItem());
                ps.setInt(6, id);
                ps.executeUpdate();
                ensureAndLoad.run();
                reloadSupplierCombo();
                JOptionPane.showMessageDialog(panel, "Supplier updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Update supplier failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tblSuppliers.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a supplier to delete.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) supModel.getValueAt(row, 0);
            String supName = String.valueOf(supModel.getValueAt(row, 1));
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection()) {
                // Check if any component is linked to this supplier
                try (java.sql.PreparedStatement psCheck = conn.prepareStatement(
                        "SELECT COUNT(*) FROM Components WHERE Supplier = ?")) {
                    psCheck.setString(1, supName);
                    try (java.sql.ResultSet rsCheck = psCheck.executeQuery()) {
                        if (rsCheck.next() && rsCheck.getInt(1) > 0) {
                            int count = rsCheck.getInt(1);
                            JOptionPane.showMessageDialog(panel,
                                    "Cannot delete supplier '" + supName + "'.\n"
                                    + "There are " + count + " component(s) currently linked to this supplier in Component Inventory.\n"
                                    + "Please reassign or remove the components first.",
                                    "Constraint Violation",
                                    JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                }

                if (JOptionPane.showConfirmDialog(panel, "Delete selected supplier '" + supName + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }

                try (java.sql.PreparedStatement ps = conn.prepareStatement("DELETE FROM Suppliers WHERE SupplierId=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    ensureAndLoad.run();
                    reloadSupplierCombo();
                    btnClear.doClick();
                    JOptionPane.showMessageDialog(panel, "Supplier deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Delete supplier failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        ensureAndLoad.run();
        reloadBrandCombo();
        reloadSupplierCombo();
        panel.add(formCard, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblSuppliers), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createManageBrandsSubPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formCard = UITheme.createCard("Manage Brands (UC 13)");
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtBrandCode = UITheme.createTextField(15, JTextField.LEFT);
        JTextField txtBrandName = UITheme.createTextField(20, JTextField.LEFT);
        JTextField txtOrigin = UITheme.createTextField(18, JTextField.LEFT);
        JComboBox<String> cmbBrandStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel("Brand Code:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formCard.add(txtBrandCode, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(new JLabel("Brand Name:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; formCard.add(txtBrandName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formCard.add(new JLabel("Country / Origin:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; formCard.add(txtOrigin, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(new JLabel("Status:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1; formCard.add(cmbBrandStatus, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        btnPanel.setOpaque(false);
        JButton btnAdd = UITheme.createPrimaryButton("+ Add Brand");
        JButton btnUpdate = UITheme.createButton("Save Update", new Color(16, 185, 129));
        JButton btnDelete = UITheme.createButton("Delete Brand", new Color(239, 68, 68));
        JButton btnClear = UITheme.createSecondaryButton("Clear Form");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        formCard.add(btnPanel, gbc);

        DefaultTableModel brandModel = new DefaultTableModel(
                new String[]{"ID", "Brand Code", "Brand Name", "Country / Origin", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblBrands = new JTable(brandModel);
        UITheme.styleTable(tblBrands);

        Runnable ensureAndLoad = () -> {
            brandModel.setRowCount(0);
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.Statement st = conn.createStatement()) {
                st.execute("IF OBJECT_ID('Brands', 'U') IS NULL "
                        + "CREATE TABLE Brands ("
                        + "BrandId INT IDENTITY(1,1) PRIMARY KEY, "
                        + "BrandCode NVARCHAR(30) NOT NULL UNIQUE, "
                        + "BrandName NVARCHAR(100) NOT NULL, "
                        + "Origin NVARCHAR(100) NULL, "
                        + "Status NVARCHAR(20) DEFAULT 'ACTIVE')");
                try (java.sql.ResultSet cntRs = st.executeQuery("SELECT COUNT(*) FROM Brands")) {
                    if (cntRs.next() && cntRs.getInt(1) == 0) {
                        st.execute("INSERT INTO Brands (BrandCode, BrandName, Origin, Status) VALUES "
                                + "('BRD-TOSH', 'Toshiba', 'Japan', 'ACTIVE'),"
                                + "('BRD-SONY', 'Sony', 'Japan', 'ACTIVE'),"
                                + "('BRD-PANA', 'Panasonic', 'Japan', 'ACTIVE'),"
                                + "('BRD-FOXC', 'Foxconn', 'Taiwan', 'ACTIVE')");
                    }
                }
                try (java.sql.ResultSet rs = st.executeQuery("SELECT BrandId, BrandCode, BrandName, Origin, Status FROM Brands ORDER BY BrandId DESC")) {
                    while (rs.next()) {
                        brandModel.addRow(new Object[]{
                            rs.getInt("BrandId"), rs.getString("BrandCode"),
                            rs.getString("BrandName"), rs.getString("Origin"),
                            rs.getString("Status")
                        });
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Error loading brands: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        };

        tblBrands.getSelectionModel().addListSelectionListener(e -> {
            int row = tblBrands.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                txtBrandCode.setText(String.valueOf(brandModel.getValueAt(row, 1)));
                txtBrandName.setText(String.valueOf(brandModel.getValueAt(row, 2)));
                txtOrigin.setText(brandModel.getValueAt(row, 3) != null ? String.valueOf(brandModel.getValueAt(row, 3)) : "");
                cmbBrandStatus.setSelectedItem(String.valueOf(brandModel.getValueAt(row, 4)));
            }
        });

        btnClear.addActionListener(e -> {
            txtBrandCode.setText(""); txtBrandName.setText(""); txtOrigin.setText("");
            cmbBrandStatus.setSelectedIndex(0); tblBrands.clearSelection();
        });

        btnAdd.addActionListener(e -> {
            String code = txtBrandCode.getText().trim();
            String name = txtBrandName.getText().trim();
            if (code.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Brand Code and Brand Name are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO Brands (BrandCode, BrandName, Origin, Status) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, code);
                ps.setString(2, name);
                ps.setString(3, txtOrigin.getText().trim());
                ps.setString(4, (String) cmbBrandStatus.getSelectedItem());
                ps.executeUpdate();
                ensureAndLoad.run();
                reloadBrandCombo();
                btnClear.doClick();
                JOptionPane.showMessageDialog(panel, "Brand added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Add brand failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            int row = tblBrands.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a brand to update.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) brandModel.getValueAt(row, 0);
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(
                         "UPDATE Brands SET BrandCode=?, BrandName=?, Origin=?, Status=? WHERE BrandId=?")) {
                ps.setString(1, txtBrandCode.getText().trim());
                ps.setString(2, txtBrandName.getText().trim());
                ps.setString(3, txtOrigin.getText().trim());
                ps.setString(4, (String) cmbBrandStatus.getSelectedItem());
                ps.setInt(5, id);
                ps.executeUpdate();
                ensureAndLoad.run();
                reloadBrandCombo();
                JOptionPane.showMessageDialog(panel, "Brand updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Update brand failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tblBrands.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(panel, "Please select a brand to delete.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) brandModel.getValueAt(row, 0);
            String bName = String.valueOf(brandModel.getValueAt(row, 2));
            try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection()) {
                // Check if any component is linked to this brand
                try (java.sql.PreparedStatement psCheck = conn.prepareStatement(
                        "SELECT COUNT(*) FROM Components WHERE Brand = ?")) {
                    psCheck.setString(1, bName);
                    try (java.sql.ResultSet rsCheck = psCheck.executeQuery()) {
                        if (rsCheck.next() && rsCheck.getInt(1) > 0) {
                            int count = rsCheck.getInt(1);
                            JOptionPane.showMessageDialog(panel,
                                    "Cannot delete brand '" + bName + "'.\n"
                                    + "There are " + count + " component(s) currently linked to this brand in Component Inventory.\n"
                                    + "Please reassign or remove the components first.",
                                    "Constraint Violation",
                                    JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                }

                if (JOptionPane.showConfirmDialog(panel, "Delete selected brand '" + bName + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }

                try (java.sql.PreparedStatement ps = conn.prepareStatement("DELETE FROM Brands WHERE BrandId=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    ensureAndLoad.run();
                    reloadBrandCombo();
                    btnClear.doClick();
                    JOptionPane.showMessageDialog(panel, "Brand deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Delete brand failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        ensureAndLoad.run();
        reloadBrandCombo();
        reloadSupplierCombo();
        panel.add(formCard, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblBrands), BorderLayout.CENTER);
        return panel;
    }

    private void reloadBrandCombo() {
        if (comboCompBrand == null) return;
        Object current = comboCompBrand.getSelectedItem();
        try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
             java.sql.Statement st = conn.createStatement();
             java.sql.ResultSet rs = st.executeQuery(
                     "IF OBJECT_ID('Brands', 'U') IS NOT NULL "
                     + "SELECT BrandName FROM Brands WHERE Status = 'ACTIVE' ORDER BY BrandName")) {
            java.util.List<String> items = new java.util.ArrayList<>();
            while (rs.next()) {
                items.add(rs.getString("BrandName"));
            }
            if (!items.isEmpty()) {
                comboCompBrand.removeAllItems();
                for (String item : items) comboCompBrand.addItem(item);
                comboCompBrand.addItem("Other");
                if (current != null) comboCompBrand.setSelectedItem(current);
            }
        } catch (Exception ignored) {
        }
    }

    private void reloadSupplierCombo() {
        if (comboCompSupplier == null) return;
        Object current = comboCompSupplier.getSelectedItem();
        try (java.sql.Connection conn = bugreportingsystem.db.DBConnection.getConnection();
             java.sql.Statement st = conn.createStatement();
             java.sql.ResultSet rs = st.executeQuery(
                     "IF OBJECT_ID('Suppliers', 'U') IS NOT NULL "
                     + "SELECT SupplierName FROM Suppliers WHERE Status = 'ACTIVE' ORDER BY SupplierName")) {
            java.util.List<String> items = new java.util.ArrayList<>();
            while (rs.next()) {
                items.add(rs.getString("SupplierName"));
            }
            if (!items.isEmpty()) {
                comboCompSupplier.removeAllItems();
                for (String item : items) comboCompSupplier.addItem(item);
                comboCompSupplier.addItem("Other");
                if (current != null) comboCompSupplier.setSelectedItem(current);
            }
        } catch (Exception ignored) {
        }
    }

    private JPanel createComponentAnalyticsSubPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter Bar Card
        JPanel filterCard = UITheme.createCard("Filter Component Analytics & Stock Threshold");
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));

        filterCard.add(new JLabel("Mode:"));
        comboCompAnalyticsMode = new JComboBox<>(new String[]{"Component Usage Over Time", "Stock Level Alert"});
        filterCard.add(comboCompAnalyticsMode);

        filterCard.add(new JLabel("Period:"));
        comboCompAnalyticsPeriod = new JComboBox<>(new String[]{"Monthly", "Quarterly", "Annual"});
        filterCard.add(comboCompAnalyticsPeriod);

        filterCard.add(new JLabel("Alert Threshold \u2264 :"));
        txtCompAlertThreshold = UITheme.createTextField(4, JTextField.CENTER);
        txtCompAlertThreshold.setText("10");
        filterCard.add(txtCompAlertThreshold);

        JButton btnGenCompChart = UITheme.createPrimaryButton("View Analytics & Alerts");
        btnGenCompChart.addActionListener(e -> refreshComponentAnalytics());
        filterCard.add(btnGenCompChart);

        panel.add(filterCard, BorderLayout.NORTH);

        // Center Content: KPI Cards + Chart + Table
        JPanel centerContent = new JPanel(new BorderLayout(10, 10));
        centerContent.setOpaque(false);

        // KPI Summary Cards
        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiPanel.setOpaque(false);

        lblTotalUsedParts = new JLabel("0 items", SwingConstants.CENTER);
        lblTotalUsedParts.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalUsedParts.setForeground(UITheme.PRIMARY);

        lblCriticalStockCount = new JLabel("0 items", SwingConstants.CENTER);
        lblCriticalStockCount.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblCriticalStockCount.setForeground(new Color(239, 68, 68)); // Red

        lblTotalStockValue = new JLabel("$0.00", SwingConstants.CENTER);
        lblTotalStockValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalStockValue.setForeground(new Color(16, 185, 129)); // Green

        kpiPanel.add(createKpiCard("TOTAL PARTS USED", lblTotalUsedParts, UITheme.PRIMARY));
        kpiPanel.add(createKpiCard("LOW STOCK ALERTS", lblCriticalStockCount, new Color(239, 68, 68)));
        kpiPanel.add(createKpiCard("TOTAL INVENTORY VALUE", lblTotalStockValue, new Color(16, 185, 129)));

        JPanel chartAndCards = new JPanel(new BorderLayout(10, 10));
        chartAndCards.setOpaque(false);
        chartAndCards.add(kpiPanel, BorderLayout.NORTH);

        compUsageChartPanel = new ComponentInventoryChartPanel();
        compUsageChartPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        chartAndCards.add(compUsageChartPanel, BorderLayout.CENTER);

        centerContent.add(chartAndCards, BorderLayout.NORTH);

        // Table
        String[] cols = {"Period / Alert", "Component Code", "Component Name", "Quantity", "Total Cost / Price", "Status & Advisory"};
        modelCompUsageTable = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCompUsage = new JTable(modelCompUsageTable);
        UITheme.styleTable(tblCompUsage);

        JScrollPane scrollTable = new JScrollPane(tblCompUsage);
        scrollTable.setPreferredSize(new Dimension(650, 180));
        centerContent.add(scrollTable, BorderLayout.CENTER);

        panel.add(centerContent, BorderLayout.CENTER);

        refreshComponentAnalytics();
        return panel;
    }

    private void refreshComponentAnalytics() {
        if (compUsageChartPanel == null) return;
        boolean isAlertMode = comboCompAnalyticsMode != null && comboCompAnalyticsMode.getSelectedIndex() == 1;

        int threshold = 10;
        try {
            threshold = Integer.parseInt(txtCompAlertThreshold.getText().trim());
        } catch (Exception ignored) {}

        String pText = (comboCompAnalyticsPeriod != null) ? (String) comboCompAnalyticsPeriod.getSelectedItem() : "Monthly";
        String periodType = "MONTH";
        if (pText != null && pText.contains("quý")) periodType = "QUARTER";
        else if (pText != null && pText.contains("năm")) periodType = "YEAR";

        try {
            modelCompUsageTable.setRowCount(0);
            if (isAlertMode) {
                List<ReportDAO.ComponentStockAlert> alerts = reportDAO.getComponentStockAlerts(threshold);
                compUsageChartPanel.setStockAlertData(alerts);

                int lowStockCnt = 0;
                double totalVal = 0.0;
                for (ReportDAO.ComponentStockAlert a : alerts) {
                    if (!"NORMAL".equals(a.getAlertLevel())) lowStockCnt++;
                    modelCompUsageTable.addRow(new Object[]{
                        a.getAlertLevel(),
                        a.getComponentCode(),
                        a.getComponentName() + " (" + a.getBrand() + ")",
                        a.getQuantityInStock() + " (Ngưỡng: " + a.getThreshold() + ")",
                        "NCC: " + a.getSupplier(),
                        a.getAlertLevel()
                    });
                }
                lblCriticalStockCount.setText(lowStockCnt + " alert items");
                lblTotalUsedParts.setText(alerts.size() + " total items");

                // Get total stock value
                List<Component> allComps = componentDAO.getAll();
                for (Component c : allComps) {
                    if (c.getUnitPrice() != null) {
                        totalVal += c.getUnitPrice().doubleValue() * c.getQuantityInStock();
                    }
                }
                lblTotalStockValue.setText(String.format("$%.2f", totalVal));
            } else {
                List<ReportDAO.ComponentUsageStat> usage = reportDAO.getComponentUsageByPeriod(periodType, null);
                compUsageChartPanel.setUsageData(usage);

                int totalUsed = 0;
                double totalCost = 0.0;
                for (ReportDAO.ComponentUsageStat u : usage) {
                    totalUsed += u.getTotalQuantityUsed();
                    totalCost += u.getTotalCost();
                    modelCompUsageTable.addRow(new Object[]{
                        u.getPeriodLabel(),
                        "REQ",
                        u.getComponentName(),
                        u.getTotalQuantityUsed() + " units",
                        String.format("$%.2f (%d requests)", u.getTotalCost(), u.getRequestCount()),
                        "Approved / Dispatched"
                    });
                }
                lblTotalUsedParts.setText(totalUsed + " units");
                lblTotalStockValue.setText(String.format("$%.2f", totalCost));

                List<ReportDAO.ComponentStockAlert> alerts = reportDAO.getComponentStockAlerts(threshold);
                int lowStockCnt = 0;
                for (ReportDAO.ComponentStockAlert a : alerts) {
                    if (!"NORMAL".equals(a.getAlertLevel())) lowStockCnt++;
                }
                lblCriticalStockCount.setText(lowStockCnt + " items cảnh báo");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void reloadComponentsTable() {
        modelComponents.setRowCount(0);
        String kw = txtSearchCompKeyword != null ? txtSearchCompKeyword.getText().trim() : "";
        String brand = (comboFilterCompBrand != null && comboFilterCompBrand.getSelectedIndex() > 0)
                ? (String) comboFilterCompBrand.getSelectedItem() : null;
        String supplier = (comboFilterCompSupplier != null && comboFilterCompSupplier.getSelectedIndex() > 0)
                ? (String) comboFilterCompSupplier.getSelectedItem() : null;

        try {
            List<Component> list = componentDAO.search(kw, brand, supplier);
            for (Component c : list) {
                modelComponents.addRow(new Object[]{
                    c.getComponentId(),
                    c.getComponentCode(),
                    c.getComponentName(),
                    c.getCategory(),
                    c.getBrand(),
                    c.getSupplier(),
                    c.getQuantityInStock(),
                    c.getUnitPrice(),
                    c.getWarrantyMonths() + " Mos",
                    c.getStatus(),
                    c.getDescription()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadComponentToForm(int row) {
        int compId = (int) modelComponents.getValueAt(row, 0);
        try {
            Component c = componentDAO.getById(compId);
            if (c != null) {
                txtCompCode.setText(c.getComponentCode());
                txtCompName.setText(c.getComponentName());
                comboCompCategory.setSelectedItem(c.getCategory());
                comboCompBrand.setSelectedItem(c.getBrand());
                comboCompSupplier.setSelectedItem(c.getSupplier());
                txtCompQty.setText(String.valueOf(c.getQuantityInStock()));
                txtCompPrice.setText(c.getUnitPrice().toString());
                txtCompWarranty.setText(String.valueOf(c.getWarrantyMonths()));
                comboCompStatus.setSelectedItem(c.getStatus());
                txtCompDesc.setText(c.getDescription() != null ? c.getDescription() : "");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void clearComponentForm() {
        txtCompCode.setText("");
        txtCompName.setText("");
        txtCompQty.setText("50");
        txtCompPrice.setText("25.00");
        txtCompWarranty.setText("12");
        txtCompDesc.setText("");
        tblComponents.clearSelection();
    }

    private void addComponentAction() {
        String code = txtCompCode.getText().trim();
        String name = txtCompName.getText().trim();
        String brand = comboCompBrand.getSelectedItem() != null ? comboCompBrand.getSelectedItem().toString().trim() : "";
        String supplier = comboCompSupplier.getSelectedItem() != null ? comboCompSupplier.getSelectedItem().toString().trim() : "";
        String category = comboCompCategory.getSelectedItem() != null ? comboCompCategory.getSelectedItem().toString().trim() : "";

        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Component Code is required (e.g., COMP-SONY-001).", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtCompCode.requestFocus();
            return;
        }
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Component Name is required. Please enter a descriptive part name.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtCompName.requestFocus();
            return;
        }
        if (brand.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Brand is required. Please select or enter a manufacturer brand.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            comboCompBrand.requestFocus();
            return;
        }
        if (supplier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Supplier is required. Please select or enter an authorized supplier.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            comboCompSupplier.requestFocus();
            return;
        }

        String qtyStr = txtCompQty.getText().trim();
        int qty;
        try {
            qty = Integer.parseInt(qtyStr);
            if (qty < 0) {
                JOptionPane.showMessageDialog(this, "Stock Quantity cannot be negative.", "Input Validation", JOptionPane.WARNING_MESSAGE);
                txtCompQty.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Stock Quantity: '" + qtyStr + "'. Please enter an integer number.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtCompQty.requestFocus();
            return;
        }

        String priceStr = txtCompPrice.getText().trim();
        BigDecimal price;
        try {
            price = new BigDecimal(priceStr);
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "Unit Price cannot be negative.", "Input Validation", JOptionPane.WARNING_MESSAGE);
                txtCompPrice.requestFocus();
                return;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid Unit Price: '" + priceStr + "'. Please enter a valid decimal number.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtCompPrice.requestFocus();
            return;
        }

        String warStr = txtCompWarranty.getText().trim();
        int warranty;
        try {
            warranty = Integer.parseInt(warStr);
            if (warranty < 0) {
                JOptionPane.showMessageDialog(this, "Warranty period cannot be negative.", "Input Validation", JOptionPane.WARNING_MESSAGE);
                txtCompWarranty.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Warranty Months: '" + warStr + "'. Please enter an integer number.", "Input Validation", JOptionPane.WARNING_MESSAGE);
            txtCompWarranty.requestFocus();
            return;
        }

        try {
            Component c = new Component();
            c.setComponentCode(code);
            c.setComponentName(name);
            c.setCategory(category);
            c.setBrand(brand);
            c.setSupplier(supplier);
            c.setQuantityInStock(qty);
            c.setUnitPrice(price);
            c.setWarrantyMonths(warranty);
            c.setStatus((String) comboCompStatus.getSelectedItem());
            c.setDescription(txtCompDesc.getText().trim());

            componentDAO.insert(c);
            JOptionPane.showMessageDialog(this, "Component added successfully!\nBrand: " + brand + "\nSupplier: " + supplier, "Success", JOptionPane.INFORMATION_MESSAGE);
            clearComponentForm();
            reloadComponentsTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding component: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateComponentAction() {
        int row = tblComponents.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a component from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int compId = (int) modelComponents.getValueAt(row, 0);
        String code = txtCompCode.getText().trim();
        String name = txtCompName.getText().trim();
        String brand = comboCompBrand.getSelectedItem() != null ? comboCompBrand.getSelectedItem().toString().trim() : "";
        String supplier = comboCompSupplier.getSelectedItem() != null ? comboCompSupplier.getSelectedItem().toString().trim() : "";
        String category = comboCompCategory.getSelectedItem() != null ? comboCompCategory.getSelectedItem().toString().trim() : "";

        if (code.isEmpty() || name.isEmpty() || brand.isEmpty() || supplier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please provide Component Code, Name, Brand, and Supplier.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qty = 0;
        try { qty = Integer.parseInt(txtCompQty.getText().trim()); } catch (Exception e) { qty = 0; }

        BigDecimal price = BigDecimal.ZERO;
        try { price = new BigDecimal(txtCompPrice.getText().trim()); } catch (Exception e) { price = BigDecimal.ZERO; }

        int warranty = 12;
        try { warranty = Integer.parseInt(txtCompWarranty.getText().trim()); } catch (Exception e) { warranty = 12; }

        try {
            Component c = new Component();
            c.setComponentId(compId);
            c.setComponentCode(code);
            c.setComponentName(name);
            c.setCategory(category);
            c.setBrand(brand);
            c.setSupplier(supplier);
            c.setQuantityInStock(qty);
            c.setUnitPrice(price);
            c.setWarrantyMonths(warranty);
            c.setStatus((String) comboCompStatus.getSelectedItem());
            c.setDescription(txtCompDesc.getText().trim());

            componentDAO.update(c);
            JOptionPane.showMessageDialog(this, "Component updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            reloadComponentsTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating component: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteComponentAction() {
        int row = tblComponents.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a component to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int compId = (int) modelComponents.getValueAt(row, 0);
        String compName = String.valueOf(modelComponents.getValueAt(row, 2));

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete component: " + compName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                componentDAO.delete(compId);
                JOptionPane.showMessageDialog(this, "Component deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                clearComponentForm();
                reloadComponentsTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Cannot delete component: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =========================================================================
    // 9. PRODUCT & PRODUCT CATEGORY MANAGEMENT PANEL (UC 02, UC 03)
    // Purpose: Organizes devices into clear categories for streamlined order
    // management and repair reporting.
    // Inputs: Category Code, Category Name, Description.
    // Outputs: Category record created or updated in the database.
    // =========================================================================

    // Product Category Controls
    private DefaultTableModel modelProductCategories;
    private JTable tblProductCategories;
    private JTextField txtCatSearch;
    private JTextField txtCatCode;
    private JTextField txtCatName;
    private JTextField txtCatDesc;
    private JComboBox<String> comboCatStatus;
    private JButton btnAddCategory;
    private JButton btnUpdateCategory;
    private JButton btnDeleteCategory;
    private JButton btnClearCategory;

    // Product Controls
    private DefaultTableModel modelProducts;
    private JTable tblProducts;
    private JTextField txtProdSearch;
    private JTextField txtProdCode;
    private JTextField txtProdName;
    private JComboBox<String> comboProdCategory;
    private JComboBox<String> comboProdBrand;
    private JTextField txtProdWarranty;
    private JTextField txtProdUnitPrice;
    private JTextField txtProdFeatures;
    private JButton btnAddProduct;
    private JButton btnUpdateProduct;
    private JButton btnDeleteProduct;
    private JButton btnClearProduct;

    // Repair Frequency Chart inside Products & Categories
    private RepairFrequencyChartPanel prodRepairChartPanel;
    private JComboBox<String> comboProdChartPeriod;
    private JComboBox<String> comboProdChartProduct;
    private JComboBox<String> comboProdChartType;
    private DefaultTableModel modelProdRepairStats;
    private JTable tblProdRepairStats;
    private JLabel lblTotalRepairsCount;
    private JLabel lblTopRepairedProduct;

    private JPanel createProductsPanel() {
        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBackground(UITheme.BG_MAIN);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_BOLD);

        // Sub-Tab 1: Product Categories Management
        tabbedPane.addTab("Product Categories", UITheme.createScrollableTab(createProductCategorySubPanel()));

        // Sub-Tab 2: Product Catalog & Details
        tabbedPane.addTab("Product Catalog & Details", UITheme.createScrollableTab(createProductCatalogSubPanel()));

        // Sub-Tab 3: Repair Frequency Statistics
        tabbedPane.addTab("Repair Frequency Statistics", UITheme.createScrollableTab(createProductRepairStatsSubPanel()));

        rootPanel.add(tabbedPane, BorderLayout.CENTER);
        return UITheme.createFormContainer(
                "Product & Category Management Form",
                "PRODUCTS & CATEGORIES REPOSITORY",
                rootPanel
        );
    }

    /**
     * Sub-Tab 1: Product Category Management
     * Purpose: Organizes devices into clear categories for streamlined order management and repair reporting.
     * Inputs: Category Code, Category Name, Description.
     * Outputs: Category record created or updated in the database.
     */
    private JPanel createProductCategorySubPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form Card
        JPanel formCard = UITheme.createCard("Product Category Management");
        formCard.setLayout(new BorderLayout(10, 10));

        // Input Grid
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Category Code & Category Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Category Code:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        txtCatCode = UITheme.createTextField(12);
        txtCatCode.setToolTipText("e.g., CAT-MOB, CAT-LL, CAT-WL, CAT-VOIP");
        formGrid.add(txtCatCode, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Category Name:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        txtCatName = UITheme.createTextField(16);
        txtCatName.setToolTipText("e.g., Mobile, Landline, Wireless Phone, VoIP Terminal");
        formGrid.add(txtCatName, gbc);

        // Row 1: Description & Status
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        txtCatDesc = UITheme.createTextField(25);
        txtCatDesc.setToolTipText("Detailed description of devices in this category");
        formGrid.add(txtCatDesc, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Status:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        comboCatStatus = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        formGrid.add(comboCatStatus, gbc);

        formCard.add(formGrid, BorderLayout.CENTER);

        // Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actionPanel.setOpaque(false);

        btnAddCategory = UITheme.createPrimaryButton("+ Add Category");
        btnAddCategory.addActionListener(e -> addCategoryAction());
        actionPanel.add(btnAddCategory);

        btnUpdateCategory = UITheme.createButton("Update Selected", new Color(13, 148, 136));
        btnUpdateCategory.addActionListener(e -> updateCategoryAction());
        actionPanel.add(btnUpdateCategory);

        btnDeleteCategory = UITheme.createButton("Delete Selected", new Color(220, 38, 38));
        btnDeleteCategory.addActionListener(e -> deleteCategoryAction());
        actionPanel.add(btnDeleteCategory);

        btnClearCategory = UITheme.createSecondaryButton("Clear Form");
        btnClearCategory.addActionListener(e -> clearCategoryForm());
        actionPanel.add(btnClearCategory);

        formCard.add(actionPanel, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.NORTH);

        // Center: Search Toolbar and Table
        JPanel tableContainer = new JPanel(new BorderLayout(8, 8));
        tableContainer.setOpaque(false);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));
        searchBar.add(new JLabel("Search Category:"));
        txtCatSearch = UITheme.createTextField(18);
        searchBar.add(txtCatSearch);

        JButton btnSearchCat = UITheme.createButton("Search", UITheme.PRIMARY);
        btnSearchCat.addActionListener(e -> reloadProductCategoriesTable(txtCatSearch.getText().trim()));
        searchBar.add(btnSearchCat);

        JButton btnViewAllCat = UITheme.createSecondaryButton("View All");
        btnViewAllCat.addActionListener(e -> {
            txtCatSearch.setText("");
            reloadProductCategoriesTable(null);
        });
        searchBar.add(btnViewAllCat);

        tableContainer.add(searchBar, BorderLayout.NORTH);

        String[] cols = {"Category ID", "Category Code", "Category Name", "Description", "Created Date", "Status"};
        modelProductCategories = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProductCategories = new JTable(modelProductCategories);
        UITheme.styleTable(tblProductCategories);

        tblProductCategories.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblProductCategories.getSelectedRow() >= 0) {
                int row = tblProductCategories.getSelectedRow();
                txtCatCode.setText(String.valueOf(modelProductCategories.getValueAt(row, 1)));
                txtCatName.setText(String.valueOf(modelProductCategories.getValueAt(row, 2)));
                Object desc = modelProductCategories.getValueAt(row, 3);
                txtCatDesc.setText(desc != null ? desc.toString() : "");
                Object status = modelProductCategories.getValueAt(row, 5);
                if (status != null) {
                    comboCatStatus.setSelectedItem(status.toString());
                }
            }
        });

        tableContainer.add(new JScrollPane(tblProductCategories), BorderLayout.CENTER);
        panel.add(tableContainer, BorderLayout.CENTER);

        reloadProductCategoriesTable(null);
        return panel;
    }

    private void clearCategoryForm() {
        txtCatCode.setText("");
        txtCatName.setText("");
        txtCatDesc.setText("");
        comboCatStatus.setSelectedIndex(0);
        tblProductCategories.clearSelection();
    }

    private void reloadProductCategoriesTable(String keyword) {
        modelProductCategories.setRowCount(0);
        try {
            List<ProductCategory> list = (keyword != null && !keyword.isEmpty())
                    ? productCategoryDAO.search(keyword)
                    : productCategoryDAO.getAll();
            for (ProductCategory c : list) {
                modelProductCategories.addRow(new Object[]{
                    c.getCategoryId(),
                    c.getCategoryCode(),
                    c.getCategoryName(),
                    c.getDescription() != null ? c.getDescription() : "",
                    c.getCreatedDate() != null ? c.getCreatedDate().toString().replace("T", " ") : "-",
                    c.getStatus()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void addCategoryAction() {
        String code = txtCatCode.getText().trim();
        String name = txtCatName.getText().trim();
        String desc = txtCatDesc.getText().trim();
        String status = (String) comboCatStatus.getSelectedItem();

        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Category Code and Category Name are required inputs!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (productCategoryDAO.codeExists(code, 0)) {
                JOptionPane.showMessageDialog(this,
                        "Category Code '" + code + "' already exists! Please use a unique Category Code.",
                        "Duplicate Code", JOptionPane.WARNING_MESSAGE);
                return;
            }

            ProductCategory cat = new ProductCategory();
            cat.setCategoryCode(code);
            cat.setCategoryName(name);
            cat.setDescription(desc);
            cat.setStatus(status);

            int newId = productCategoryDAO.insert(cat);
            if (newId > 0) {
                JOptionPane.showMessageDialog(this,
                        "Product category record created in the database successfully!\nCategory ID: " + newId
                                + "\nCode: " + code + "\nName: " + name,
                        "Category Created", JOptionPane.INFORMATION_MESSAGE);
                clearCategoryForm();
                reloadProductCategoriesTable(null);
                refreshProductCategoryCombos();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving category: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCategoryAction() {
        int row = tblProductCategories.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a category from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int catId = (int) modelProductCategories.getValueAt(row, 0);
        String code = txtCatCode.getText().trim();
        String name = txtCatName.getText().trim();
        String desc = txtCatDesc.getText().trim();
        String status = (String) comboCatStatus.getSelectedItem();

        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Category Code and Category Name cannot be empty!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (productCategoryDAO.codeExists(code, catId)) {
                JOptionPane.showMessageDialog(this,
                        "Another category with Code '" + code + "' already exists!",
                        "Duplicate Code", JOptionPane.WARNING_MESSAGE);
                return;
            }

            ProductCategory cat = new ProductCategory();
            cat.setCategoryId(catId);
            cat.setCategoryCode(code);
            cat.setCategoryName(name);
            cat.setDescription(desc);
            cat.setStatus(status);

            boolean ok = productCategoryDAO.update(cat);
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "Product category record updated in the database successfully!\nID: " + catId + " (" + name + ")",
                        "Category Updated", JOptionPane.INFORMATION_MESSAGE);
                reloadProductCategoriesTable(null);
                refreshProductCategoryCombos();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating category: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCategoryAction() {
        int row = tblProductCategories.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a category from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int catId = (int) modelProductCategories.getValueAt(row, 0);
        String catName = String.valueOf(modelProductCategories.getValueAt(row, 2));

        try {
            int linkedProds = productCategoryDAO.countLinkedProducts(catName);
            if (linkedProds > 0) {
                JOptionPane.showMessageDialog(this,
                        "Cannot delete category '" + catName + "':\nIt currently contains " + linkedProds
                                + " registered product(s) in the system catalog.\nPlease reassign or delete linked products first.",
                        "Integrity Constraint", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete category: " + catName + " (ID: " + catId + ")?",
                    "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean ok = productCategoryDAO.delete(catId);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Category deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    clearCategoryForm();
                    reloadProductCategoriesTable(null);
                    refreshProductCategoryCombos();
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting category: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Sub-Tab 2: Product Catalog & Details (UC 02)
     */
    private JPanel createProductCatalogSubPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form Card (Add / Update Product)
        JPanel formCard = UITheme.createCard("Product Specifications & Catalog");
        formCard.setLayout(new BorderLayout(10, 10));

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Product Code:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        txtProdCode = UITheme.createTextField(12);
        txtProdCode.setToolTipText("e.g. TEL-MOB-01, TEL-LL-02");
        formGrid.add(txtProdCode, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Brand:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        comboProdBrand = new JComboBox<>(new String[]{"Toshiba", "Sony", "Panasonic", "Samsung", "Foxconn", "Other"});
        comboProdBrand.setEditable(true);
        formGrid.add(comboProdBrand, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Product Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        txtProdName = UITheme.createTextField(16);
        formGrid.add(txtProdName, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Warranty Months:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        txtProdWarranty = UITheme.createTextField(6, JTextField.RIGHT);
        txtProdWarranty.setText("12");
        formGrid.add(txtProdWarranty, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        comboProdCategory = new JComboBox<>();
        comboProdCategory.setEditable(true);
        refreshProductCategoryCombos();
        formGrid.add(comboProdCategory, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Unit Price ($):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        txtProdUnitPrice = UITheme.createTextField(8, JTextField.RIGHT);
        txtProdUnitPrice.setText("100.00");
        formGrid.add(txtProdUnitPrice, gbc);

        // Row 3: Features
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Features:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        txtProdFeatures = UITheme.createTextField(30);
        txtProdFeatures.setToolTipText("e.g. Speaker phone, Caller ID, Answering Machine, Voice Recording");
        formGrid.add(txtProdFeatures, gbc);

        formCard.add(formGrid, BorderLayout.CENTER);

        // Action Buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actions.setOpaque(false);

        btnAddProduct = UITheme.createPrimaryButton("+ Add Product");
        btnAddProduct.addActionListener(e -> addProductAction());
        actions.add(btnAddProduct);

        btnUpdateProduct = UITheme.createButton("Update Selected", new Color(13, 148, 136));
        btnUpdateProduct.addActionListener(e -> updateProductAction());
        actions.add(btnUpdateProduct);

        btnDeleteProduct = UITheme.createButton("Delete Selected", new Color(220, 38, 38));
        btnDeleteProduct.addActionListener(e -> deleteProductAction());
        actions.add(btnDeleteProduct);

        btnClearProduct = UITheme.createSecondaryButton("Clear Form");
        btnClearProduct.addActionListener(e -> clearProductForm());
        actions.add(btnClearProduct);

        formCard.add(actions, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.NORTH);

        // Table & Search
        JPanel tableContainer = new JPanel(new BorderLayout(8, 8));
        tableContainer.setOpaque(false);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));
        searchBar.add(new JLabel("Search Products:"));
        txtProdSearch = UITheme.createTextField(18);
        searchBar.add(txtProdSearch);

        JButton btnSearchProd = UITheme.createButton("Search", UITheme.PRIMARY);
        btnSearchProd.addActionListener(e -> reloadProductsTable(txtProdSearch.getText().trim()));
        searchBar.add(btnSearchProd);

        JButton btnViewAllProd = UITheme.createSecondaryButton("View All");
        btnViewAllProd.addActionListener(e -> {
            txtProdSearch.setText("");
            reloadProductsTable(null);
        });
        searchBar.add(btnViewAllProd);

        tableContainer.add(searchBar, BorderLayout.NORTH);

        String[] cols = {"Product ID", "Product Code", "Product Name", "Category", "Features", "Warranty (Mos)", "Unit Price ($)"};
        modelProducts = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProducts = new JTable(modelProducts);
        UITheme.styleTable(tblProducts);

        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblProducts.getSelectedRow() >= 0) {
                int row = tblProducts.getSelectedRow();
                txtProdCode.setText(String.valueOf(modelProducts.getValueAt(row, 1)));
                txtProdName.setText(String.valueOf(modelProducts.getValueAt(row, 2)));
                Object catObj = modelProducts.getValueAt(row, 3);
                if (catObj != null) {
                    comboProdCategory.setSelectedItem(catObj.toString());
                }
                Object featObj = modelProducts.getValueAt(row, 4);
                txtProdFeatures.setText(featObj != null ? featObj.toString() : "");
                txtProdWarranty.setText(String.valueOf(modelProducts.getValueAt(row, 5)));
                txtProdUnitPrice.setText(String.valueOf(modelProducts.getValueAt(row, 6)).replace("$", ""));
            }
        });

        tableContainer.add(new JScrollPane(tblProducts), BorderLayout.CENTER);
        panel.add(tableContainer, BorderLayout.CENTER);

        reloadProductsTable(null);
        return panel;
    }

    private void clearProductForm() {
        txtProdCode.setText("");
        txtProdName.setText("");
        txtProdFeatures.setText("");
        txtProdWarranty.setText("12");
        txtProdUnitPrice.setText("100.00");
        tblProducts.clearSelection();
    }

    private void refreshProductCategoryCombos() {
        if (comboProdCategory == null) return;
        comboProdCategory.removeAllItems();
        try {
            List<ProductCategory> cats = productCategoryDAO.getAll();
            if (cats.isEmpty()) {
                comboProdCategory.addItem("Mobile");
                comboProdCategory.addItem("Landline");
                comboProdCategory.addItem("Wireless Phone");
                comboProdCategory.addItem("VoIP Terminal");
            } else {
                for (ProductCategory pc : cats) {
                    comboProdCategory.addItem(pc.getCategoryName());
                }
            }
        } catch (Exception ex) {
            comboProdCategory.addItem("Mobile");
            comboProdCategory.addItem("Landline");
            comboProdCategory.addItem("Wireless Phone");
            comboProdCategory.addItem("VoIP Terminal");
        }
    }

    private void reloadProductsTable(String keyword) {
        modelProducts.setRowCount(0);
        try {
            List<Product> list = (keyword != null && !keyword.isEmpty())
                    ? productDAO.search(keyword)
                    : productDAO.getAll();
            for (Product p : list) {
                modelProducts.addRow(new Object[]{
                    p.getProductId(),
                    p.getProductCode(),
                    p.getProductName(),
                    p.getCategory(),
                    p.getFeatures() != null ? p.getFeatures() : "",
                    p.getWarrantyMonths(),
                    String.format("$%.2f", p.getUnitPrice() != null ? p.getUnitPrice() : java.math.BigDecimal.ZERO)
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void addProductAction() {
        String code = txtProdCode.getText().trim();
        String name = txtProdName.getText().trim();
        String cat = comboProdCategory.getSelectedItem() != null ? comboProdCategory.getSelectedItem().toString().trim() : "";
        String feat = txtProdFeatures.getText().trim();
        String warStr = txtProdWarranty.getText().trim();
        String priceStr = txtProdUnitPrice.getText().trim();

        if (code.isEmpty() || name.isEmpty() || cat.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Product Code, Product Name, and Category are required!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int warranty;
        try {
            warranty = Integer.parseInt(warStr);
            if (warranty < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Warranty Months must be a non-negative integer (e.g., 12, 24, 36).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.math.BigDecimal price;
        try {
            price = new java.math.BigDecimal(priceStr);
            if (price.compareTo(java.math.BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unit Price must be a valid positive amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (productDAO.codeExists(code, 0)) {
                JOptionPane.showMessageDialog(this, "Product Code '" + code + "' already exists! Please use a unique Code.", "Duplicate Code", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Product p = new Product();
            p.setProductCode(code);
            p.setProductName(name);
            p.setCategory(cat);
            p.setFeatures(feat);
            p.setWarrantyMonths(warranty);
            p.setUnitPrice(price);

            int newId = productDAO.insert(p);
            if (newId > 0) {
                JOptionPane.showMessageDialog(this,
                        "Product saved to database successfully!\nProduct ID: " + newId + "\nCode: " + code,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearProductForm();
                reloadProductsTable(null);
                loadCustomerAndProductCombos();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding product: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProductAction() {
        int row = tblProducts.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int prodId = (int) modelProducts.getValueAt(row, 0);
        String code = txtProdCode.getText().trim();
        String name = txtProdName.getText().trim();
        String cat = comboProdCategory.getSelectedItem() != null ? comboProdCategory.getSelectedItem().toString().trim() : "";
        String feat = txtProdFeatures.getText().trim();
        String warStr = txtProdWarranty.getText().trim();
        String priceStr = txtProdUnitPrice.getText().trim();

        if (code.isEmpty() || name.isEmpty() || cat.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Product Code, Product Name, and Category cannot be empty!",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int warranty;
        try {
            warranty = Integer.parseInt(warStr);
            if (warranty < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Warranty Months must be a non-negative integer.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.math.BigDecimal price;
        try {
            price = new java.math.BigDecimal(priceStr);
            if (price.compareTo(java.math.BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unit Price must be a valid positive amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (productDAO.codeExists(code, prodId)) {
                JOptionPane.showMessageDialog(this, "Product Code '" + code + "' already exists!", "Duplicate Code", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Product p = new Product();
            p.setProductId(prodId);
            p.setProductCode(code);
            p.setProductName(name);
            p.setCategory(cat);
            p.setFeatures(feat);
            p.setWarrantyMonths(warranty);
            p.setUnitPrice(price);

            boolean ok = productDAO.update(p);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Product updated successfully in the database!", "Success", JOptionPane.INFORMATION_MESSAGE);
                reloadProductsTable(null);
                loadCustomerAndProductCombos();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating product: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProductAction() {
        int row = tblProducts.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int prodId = (int) modelProducts.getValueAt(row, 0);
        String code = String.valueOf(modelProducts.getValueAt(row, 1));
        String name = String.valueOf(modelProducts.getValueAt(row, 2));

        try {
            int linkedOrders = productDAO.countLinkedOrders(prodId);
            if (linkedOrders > 0) {
                JOptionPane.showMessageDialog(this,
                        "Cannot delete product '" + name + "':\nIt currently has " + linkedOrders
                                + " order/invoice record(s) linked in the database.",
                        "Constraint Violation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete product: " + name + " [" + code + "]?",
                    "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean ok = productDAO.delete(prodId);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Product deleted successfully!", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    clearProductForm();
                    reloadProductsTable(null);
                    loadCustomerAndProductCombos();
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Sub-Tab 3: Repair Frequency Statistics (Chart) - As designed in Form 5.
     */
    private JPanel createProductRepairStatsSubPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter Bar Card
        JPanel filterCard = UITheme.createCard("Filter Repair Statistics");
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));

        filterCard.add(new JLabel("Period:"));
        comboProdChartPeriod = new JComboBox<>(new String[]{"Monthly", "Quarterly", "Annual"});
        filterCard.add(comboProdChartPeriod);

        filterCard.add(new JLabel("Product Code:"));
        comboProdChartProduct = new JComboBox<>();
        comboProdChartProduct.addItem("All Products");
        try {
            for (Product p : productDAO.getAll()) {
                comboProdChartProduct.addItem(p.getProductCode());
            }
        } catch (Exception ignored) {}
        filterCard.add(comboProdChartProduct);

        filterCard.add(new JLabel("Chart Type:"));
        comboProdChartType = new JComboBox<>(new String[]{"Bar Chart", "Line / Trend"});
        filterCard.add(comboProdChartType);

        JButton btnGenerateChart = UITheme.createPrimaryButton("Generate Chart");
        btnGenerateChart.addActionListener(e -> refreshProductRepairChart());
        filterCard.add(btnGenerateChart);

        panel.add(filterCard, BorderLayout.NORTH);

        // Center: KPI summary cards + Chart + Data Table
        JPanel centerContent = new JPanel(new BorderLayout(10, 10));
        centerContent.setOpaque(false);

        // Summary cards
        JPanel kpiPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        kpiPanel.setOpaque(false);
        lblTotalRepairsCount = new JLabel("0 repairs", SwingConstants.CENTER);
        lblTotalRepairsCount.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalRepairsCount.setForeground(UITheme.PRIMARY);

        lblTopRepairedProduct = new JLabel("None", SwingConstants.CENTER);
        lblTopRepairedProduct.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTopRepairedProduct.setForeground(new Color(220, 38, 38));

        kpiPanel.add(createKpiCard("TOTAL REPAIRS LOGGED", lblTotalRepairsCount, UITheme.PRIMARY));
        kpiPanel.add(createKpiCard("TOP REPAIRED PRODUCT", lblTopRepairedProduct, new Color(220, 38, 38)));

        JPanel chartAndCards = new JPanel(new BorderLayout(10, 10));
        chartAndCards.setOpaque(false);
        chartAndCards.add(kpiPanel, BorderLayout.NORTH);

        prodRepairChartPanel = new RepairFrequencyChartPanel();
        prodRepairChartPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        chartAndCards.add(prodRepairChartPanel, BorderLayout.CENTER);

        centerContent.add(chartAndCards, BorderLayout.NORTH);

        // Data Table
        String[] cols = {"Period", "Product Code", "Product Name", "Category", "Repair Count"};
        modelProdRepairStats = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProdRepairStats = new JTable(modelProdRepairStats);
        UITheme.styleTable(tblProdRepairStats);

        JScrollPane scrollTable = new JScrollPane(tblProdRepairStats);
        scrollTable.setPreferredSize(new Dimension(650, 160));
        centerContent.add(scrollTable, BorderLayout.CENTER);

        panel.add(centerContent, BorderLayout.CENTER);

        refreshProductRepairChart();
        return panel;
    }

    private void refreshProductRepairChart() {
        if (prodRepairChartPanel == null) return;
        String pIdx = (String) comboProdChartPeriod.getSelectedItem();
        String periodType = "MONTH";
        if ("Quarterly".equals(pIdx)) periodType = "QUARTER";
        else if ("Annual".equals(pIdx)) periodType = "YEAR";

        String selectedProd = (String) comboProdChartProduct.getSelectedItem();
        String prodFilter = ("All Products".equals(selectedProd) || selectedProd == null) ? null : selectedProd;

        RepairFrequencyChartPanel.ChartType chartType = "Line / Trend".equals(comboProdChartType.getSelectedItem())
                ? RepairFrequencyChartPanel.ChartType.LINE
                : RepairFrequencyChartPanel.ChartType.BAR;

        try {
            List<ReportDAO.RepairFrequencyStat> stats = reportDAO.getProductRepairFrequency(periodType, prodFilter);
            prodRepairChartPanel.setChartData(stats, chartType);

            modelProdRepairStats.setRowCount(0);
            int totalRepairs = 0;
            String topProduct = "None";
            int maxRepairs = 0;

            for (ReportDAO.RepairFrequencyStat s : stats) {
                totalRepairs += s.getRepairCount();
                if (s.getRepairCount() > maxRepairs) {
                    maxRepairs = s.getRepairCount();
                    topProduct = s.getProductCode() + " (" + s.getProductName() + ") [" + s.getRepairCount() + " repairs]";
                }
                modelProdRepairStats.addRow(new Object[]{
                    s.getPeriodLabel(),
                    s.getProductCode(),
                    s.getProductName(),
                    s.getCategory(),
                    s.getRepairCount()
                });
            }

            lblTotalRepairsCount.setText(totalRepairs + " repairs");
            lblTopRepairedProduct.setText(topProduct);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // =========================================================================
    // 10. EQUIPMENT & SPARE PART REQUISITION PORTAL (REQ-EQ - UC 10)
    // Purpose: Allows technicians to submit a formal equipment/spare part
    // requisition when component replacement is needed, and enables Accounts
    // Dept to review and approve it.
    // Inputs: Ticket ID, Component/Equipment Name, Quantity, Unit Cost, Urgency,
    // Reason; Approval Decision (by Accounts Dept).
    // Outputs: Sequential Equipment Request (REQ-EQ-XXXX) created and updated
    // with approval status (Pending -> Approved / Rejected).
    // =========================================================================

    private DefaultTableModel modelPortalEquipmentRequests;
    private JTable tblPortalEquipmentRequests;
    private JTextField txtReqPortalCode;
    private JComboBox<Complaint> comboReqPortalComplaint;
    private JComboBox<Object> comboReqPortalComponent;
    private JTextField txtReqPortalQty;
    private JTextField txtReqPortalUnitCost;
    private JComboBox<String> comboReqPortalUrgency;
    private JTextField txtReqPortalReason;
    private JTextField txtReqPortalSearch;
    private JComboBox<String> comboReqPortalStatusFilter;

    private JPanel createEquipmentRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form Card (Create / Edit Requisition)
        JPanel formCard = UITheme.createCard("Equipment & Spare Part Requisition Details");
        formCard.setLayout(new BorderLayout(10, 10));

        // Grid Inputs
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Request Code (Auto) & Unit Cost ($)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Request Code:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        txtReqPortalCode = UITheme.createTextField(14);
        txtReqPortalCode.setEditable(false);
        txtReqPortalCode.setBackground(new Color(243, 244, 246));
        updateReqPortalNextCode();
        formGrid.add(txtReqPortalCode, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Unit Cost ($):"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        txtReqPortalUnitCost = UITheme.createTextField(10, JTextField.RIGHT);
        txtReqPortalUnitCost.setText("30.00");
        formGrid.add(txtReqPortalUnitCost, gbc);

        // Row 1: Complaint ID / Ticket & Urgency
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Complaint ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        comboReqPortalComplaint = new JComboBox<>();
        loadReqPortalComplaintsCombo();
        formGrid.add(comboReqPortalComplaint, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Urgency:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        comboReqPortalUrgency = new JComboBox<>(new String[]{"Normal", "High", "Urgent"});
        formGrid.add(comboReqPortalUrgency, gbc);

        // Row 2: Component / Part & Reason
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Component / Part:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        comboReqPortalComponent = new JComboBox<>();
        loadReqPortalComponentsCombo();
        comboReqPortalComponent.addActionListener(e -> {
            Object sel = comboReqPortalComponent.getSelectedItem();
            if (sel instanceof Component cp) {
                txtReqPortalUnitCost.setText(cp.getUnitPrice().toString());
            }
        });
        formGrid.add(comboReqPortalComponent, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Reason for Replacement:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        txtReqPortalReason = UITheme.createTextField(25);
        txtReqPortalReason.setText("Replace damaged internal component during repair");
        formGrid.add(txtReqPortalReason, gbc);

        // Row 3: Quantity
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        formGrid.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        txtReqPortalQty = UITheme.createTextField(6, JTextField.RIGHT);
        txtReqPortalQty.setText("1");
        formGrid.add(txtReqPortalQty, gbc);

        formCard.add(formGrid, BorderLayout.CENTER);

        // Action Buttons (Submit, Approve, Reject, Clear)
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actionPanel.setOpaque(false);

        JButton btnSubmitReq = UITheme.createPrimaryButton("Submit Request");
        btnSubmitReq.setToolTipText("Submit new spare part requisition (Status: Pending)");
        btnSubmitReq.addActionListener(e -> submitReqPortalAction());
        actionPanel.add(btnSubmitReq);

        JButton btnApproveReq = UITheme.createButton("Approve (Accounts)", new Color(16, 185, 129));
        btnApproveReq.setToolTipText("Approve selected equipment requisition (Accounts / Admin)");
        btnApproveReq.addActionListener(e -> processReqPortalAction("Approved"));
        actionPanel.add(btnApproveReq);

        JButton btnRejectReq = UITheme.createButton("Reject (Accounts)", new Color(220, 38, 38));
        btnRejectReq.setToolTipText("Reject selected equipment requisition (Accounts / Admin)");
        btnRejectReq.addActionListener(e -> processReqPortalAction("Rejected"));
        actionPanel.add(btnRejectReq);

        JButton btnDeleteDraft = UITheme.createButton("Delete Draft", new Color(107, 114, 128));
        btnDeleteDraft.setToolTipText("Delete pending draft requisition if not yet approved");
        btnDeleteDraft.addActionListener(e -> deleteDraftReqAction());
        actionPanel.add(btnDeleteDraft);

        JButton btnClearReq = UITheme.createSecondaryButton("Clear");
        btnClearReq.addActionListener(e -> clearReqPortalForm());
        actionPanel.add(btnClearReq);

        formCard.add(actionPanel, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.NORTH);

        // Table & Search Filter
        JPanel tableContainer = new JPanel(new BorderLayout(8, 8));
        tableContainer.setOpaque(false);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchBar.setBackground(Color.WHITE);
        searchBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));

        searchBar.add(new JLabel("Search Requisitions:"));
        txtReqPortalSearch = UITheme.createTextField(18);
        searchBar.add(txtReqPortalSearch);

        searchBar.add(new JLabel("Status:"));
        comboReqPortalStatusFilter = new JComboBox<>(new String[]{"All Statuses", "Pending", "Approved", "Rejected"});
        searchBar.add(comboReqPortalStatusFilter);

        JButton btnSearchReq = UITheme.createButton("Filter / Search", UITheme.PRIMARY);
        btnSearchReq.addActionListener(e -> reloadReqPortalTable(txtReqPortalSearch.getText().trim()));
        searchBar.add(btnSearchReq);

        JButton btnViewAllReq = UITheme.createSecondaryButton("View All");
        btnViewAllReq.addActionListener(e -> {
            txtReqPortalSearch.setText("");
            comboReqPortalStatusFilter.setSelectedIndex(0);
            reloadReqPortalTable(null);
        });
        searchBar.add(btnViewAllReq);

        tableContainer.add(searchBar, BorderLayout.NORTH);

        String[] cols = {"Request Code", "Complaint ID", "Technician", "Equipment / Part", "Qty", "Total Cost", "Urgency", "Status", "Request Date"};
        modelPortalEquipmentRequests = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPortalEquipmentRequests = new JTable(modelPortalEquipmentRequests);
        UITheme.styleTable(tblPortalEquipmentRequests);

        tblPortalEquipmentRequests.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPortalEquipmentRequests.getSelectedRow() >= 0) {
                int row = tblPortalEquipmentRequests.getSelectedRow();
                txtReqPortalCode.setText(String.valueOf(modelPortalEquipmentRequests.getValueAt(row, 0)));
                Object part = modelPortalEquipmentRequests.getValueAt(row, 3);
                if (part != null) {
                    comboReqPortalComponent.setSelectedItem(part.toString());
                }
                txtReqPortalQty.setText(String.valueOf(modelPortalEquipmentRequests.getValueAt(row, 4)));
                Object urg = modelPortalEquipmentRequests.getValueAt(row, 6);
                if (urg != null) {
                    comboReqPortalUrgency.setSelectedItem(urg.toString());
                }
            }
        });

        tableContainer.add(new JScrollPane(tblPortalEquipmentRequests), BorderLayout.CENTER);
        panel.add(tableContainer, BorderLayout.CENTER);

        reloadReqPortalTable(null);
        return UITheme.createFormContainer(
                "Equipment & Spare Part Requisition Form",
                "EQUIPMENT & SPARE PART REQUISITION",
                panel
        );
    }

    private void updateReqPortalNextCode() {
        try {
            String nextCode = equipmentRequestDAO.peekNextCode();
            txtReqPortalCode.setText(nextCode + " (Auto)");
        } catch (Exception ex) {
            txtReqPortalCode.setText("REQ-EQ-AUTO");
        }
    }

    private void loadReqPortalComplaintsCombo() {
        if (comboReqPortalComplaint == null) return;
        comboReqPortalComplaint.removeAllItems();
        try {
            List<Complaint> list = complaintDAO.getAll();
            for (Complaint c : list) {
                comboReqPortalComplaint.addItem(c);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadReqPortalComponentsCombo() {
        if (comboReqPortalComponent == null) return;
        comboReqPortalComponent.removeAllItems();
        try {
            List<Component> components = componentDAO.getAll();
            for (Component cp : components) {
                comboReqPortalComponent.addItem(cp);
            }
            comboReqPortalComponent.addItem("Other (Custom Hardware Specification)");
            comboReqPortalComponent.setEditable(true);
            if (!components.isEmpty()) {
                txtReqPortalUnitCost.setText(components.get(0).getUnitPrice().toString());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void clearReqPortalForm() {
        updateReqPortalNextCode();
        txtReqPortalQty.setText("1");
        txtReqPortalUnitCost.setText("30.00");
        txtReqPortalReason.setText("Replace damaged internal component during repair");
        comboReqPortalUrgency.setSelectedIndex(0);
        tblPortalEquipmentRequests.clearSelection();
    }

    private void reloadReqPortalTable(String keyword) {
        modelPortalEquipmentRequests.setRowCount(0);
        try {
            List<EquipmentRequest> list = (keyword != null && !keyword.isEmpty())
                    ? equipmentRequestDAO.search(keyword)
                    : equipmentRequestDAO.getAll();

            String statusFilter = (comboReqPortalStatusFilter != null && comboReqPortalStatusFilter.getSelectedIndex() > 0)
                    ? (String) comboReqPortalStatusFilter.getSelectedItem() : null;

            for (EquipmentRequest r : list) {
                if (statusFilter != null && !statusFilter.equalsIgnoreCase(r.getStatus())) {
                    continue;
                }
                modelPortalEquipmentRequests.addRow(new Object[]{
                    r.getRequestCode(),
                    r.getComplaintNumber() != null ? r.getComplaintNumber() : ("CMP-" + r.getComplaintId()),
                    r.getTechName() != null ? r.getTechName() : ("Tech #" + r.getRequestedByTechId()),
                    r.getEquipmentName(),
                    r.getQuantity(),
                    String.format("$%.2f", r.getTotalCost() != null ? r.getTotalCost() : BigDecimal.ZERO),
                    r.getUrgency(),
                    r.getStatus(),
                    r.getRequestDate() != null ? r.getRequestDate().toString().replace("T", " ") : "-"
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void submitReqPortalAction() {
        Complaint c = (Complaint) comboReqPortalComplaint.getSelectedItem();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Please select an active complaint ticket for this requisition.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String partName = comboReqPortalComponent.getSelectedItem() != null ? comboReqPortalComponent.getSelectedItem().toString().trim() : "";
        if (partName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Component / Part name is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(txtReqPortalQty.getText().trim());
            if (qty <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a positive integer greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal unitCost;
        try {
            unitCost = new BigDecimal(txtReqPortalUnitCost.getText().trim());
            if (unitCost.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unit Cost must be a valid positive amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal totalCost = unitCost.multiply(BigDecimal.valueOf(qty));
        String urgency = (String) comboReqPortalUrgency.getSelectedItem();
        String reason = txtReqPortalReason.getText().trim();

        try {
            EquipmentRequest req = new EquipmentRequest();
            req.setComplaintId(c.getComplaintId());
            int techId = (c.getAssignedTechId() != null && c.getAssignedTechId() > 0)
                    ? c.getAssignedTechId() : currentUser.getUserId();
            req.setRequestedByTechId(techId);
            req.setEquipmentName(partName);
            req.setQuantity(qty);
            req.setUnitCost(unitCost);
            req.setTotalCost(totalCost);
            req.setUrgency(urgency);
            req.setReason(reason);
            req.setStatus("Pending");

            int newId = equipmentRequestDAO.insert(req);
            if (newId > 0) {
                JOptionPane.showMessageDialog(this,
                        "Equipment Request created successfully in database!\n"
                        + "Request Code: " + req.getRequestCode() + "\n"
                        + "Complaint: " + c.getComplaintNumber() + "\n"
                        + "Component: " + partName + " (Qty: " + qty + ")\n"
                        + "Total Cost: $" + totalCost + "\nStatus: Pending Accounts Approval",
                        "Requisition Created", JOptionPane.INFORMATION_MESSAGE);
                clearReqPortalForm();
                reloadReqPortalTable(null);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to submit request: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processReqPortalAction(String decision) {
        // Enforce permissions: Accounts Dept or Admin only
        String role = currentUser.getRole();
        if (!"ACCOUNTS".equals(role) && !"ADMIN".equals(role)) {
            JOptionPane.showMessageDialog(this,
                    "Access Denied: Only Accounts Department or Admin can approve/reject spare part requisitions.",
                    "Permission Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int row = tblPortalEquipmentRequests.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an equipment request row to " + decision.toLowerCase() + ".", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String reqCode = (String) modelPortalEquipmentRequests.getValueAt(row, 0);
        String curStatus = (String) modelPortalEquipmentRequests.getValueAt(row, 7);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm setting status of requisition " + reqCode + " to '" + decision + "'?",
                "Confirm " + decision, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            // Find RequestId from DB by requestCode
            List<EquipmentRequest> all = equipmentRequestDAO.getAll();
            int targetId = -1;
            EquipmentRequest targetReq = null;
            for (EquipmentRequest er : all) {
                if (reqCode.equalsIgnoreCase(er.getRequestCode())) {
                    targetId = er.getRequestId();
                    targetReq = er;
                    break;
                }
            }

            if (targetId <= 0) {
                JOptionPane.showMessageDialog(this, "Could not locate requisition ID for code: " + reqCode, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            equipmentRequestDAO.updateStatus(targetId, decision, currentUser.getUserId());

            // If approved, automatically deduct stock in Component inventory if matching component code exists
            if ("Approved".equalsIgnoreCase(decision) && targetReq != null) {
                try {
                    List<Component> comps = componentDAO.getAll();
                    for (Component cp : comps) {
                        if (targetReq.getEquipmentName().contains(cp.getComponentCode())
                                || targetReq.getEquipmentName().equalsIgnoreCase(cp.getComponentName())) {
                            int newStock = Math.max(0, cp.getQuantityInStock() - targetReq.getQuantity());
                            cp.setQuantityInStock(newStock);
                            componentDAO.update(cp);
                            reloadComponentsTable();
                            break;
                        }
                    }
                } catch (Exception stockEx) {
                    stockEx.printStackTrace();
                }
            }

            JOptionPane.showMessageDialog(this,
                    "Equipment Requisition " + reqCode + " has been marked as '" + decision + "'!\nProcessed by: " + currentUser.getFullName(),
                    "Decision Recorded", JOptionPane.INFORMATION_MESSAGE);
            reloadReqPortalTable(null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error processing decision: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteDraftReqAction() {
        int row = tblPortalEquipmentRequests.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an equipment request row to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String reqCode = (String) modelPortalEquipmentRequests.getValueAt(row, 0);
        String curStatus = (String) modelPortalEquipmentRequests.getValueAt(row, 7);

        if (!"Pending".equalsIgnoreCase(curStatus)) {
            JOptionPane.showMessageDialog(this,
                    "Only 'Pending' draft requisitions can be deleted.\nApproved or Rejected records are part of the audit trail.",
                    "Cannot Delete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete pending draft requisition: " + reqCode + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                List<EquipmentRequest> all = equipmentRequestDAO.getAll();
                int targetId = -1;
                for (EquipmentRequest er : all) {
                    if (reqCode.equalsIgnoreCase(er.getRequestCode())) {
                        targetId = er.getRequestId();
                        break;
                    }
                }
                if (targetId > 0) {
                    equipmentRequestDAO.delete(targetId);
                    JOptionPane.showMessageDialog(this, "Draft requisition " + reqCode + " deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    clearReqPortalForm();
                    reloadReqPortalTable(null);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting requisition: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
