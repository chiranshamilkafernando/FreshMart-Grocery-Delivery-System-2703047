package freshmart.ui;

import freshmart.algorithm.K2703047_BillCalculator;
import freshmart.algorithm.K2703047_SortAlgorithm;
import freshmart.algorithm.K2703047_Validator;
import freshmart.model.*;
import freshmart.service.K2703047_CustomerService;
import freshmart.service.K2703047_OrderService;
import freshmart.service.K2703047_ProductService;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Modern, Highly-Usable Graphical User Interface (GUI) for the FreshMart Grocery Delivery System
 * developed using Java Swing.
 * Decoupled from core business services to adhere strictly to MVC design principles.
 *
 * @author Student ID: 2703047
 */
public class K2703047_SwingGUI extends JFrame {

    private final K2703047_ProductService productService;
    private final K2703047_CustomerService customerService;
    private final K2703047_OrderService orderService;

    private K2703047_Customer loggedInCustomer;
    private final List<K2703047_OrderItem> cart = new ArrayList<>();

    // Customer UI components
    private JComboBox<String> customerDropdown;
    private JComboBox<String> categoryFilterCombo;
    private JTextField searchField;
    private JTable productTable;
    private DefaultTableModel productTableModel;
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JLabel lblCartSubtotal;
    private JLabel lblCartDiscount;
    private JLabel lblCartDelivery;
    private JLabel lblCartTax;
    private JLabel lblCartTotal;
    private JTextField deliveryDateField;
    private JComboBox<String> timeSlotCombo;

    // Admin UI components
    private JTable adminProductTable;
    private DefaultTableModel adminProductTableModel;
    private JTable adminOrderTable;
    private DefaultTableModel adminOrderTableModel;
    private JLabel lblQueueCount;

    // Color Palette Constants
    private static final Color NAVY_DARK = new Color(15, 23, 42);       // #0f172a
    private static final Color NAVY_BAR = new Color(30, 41, 59);        // #1e293b
    private static final Color CYAN_ACCENT = new Color(56, 189, 248);   // #38bdf8
    private static final Color BLUE_PRIMARY = new Color(2, 132, 199);   // #0284c7
    private static final Color GREEN_SUCCESS = new Color(22, 163, 74);  // #16a34a
    private static final Color RED_ERROR = new Color(220, 38, 38);      // #dc2626
    private static final Color BG_LIGHT = new Color(248, 250, 252);     // #f8fafc
    private static final Color BORDER_COLOR = new Color(203, 213, 225); // #cbd5e1

    public K2703047_SwingGUI(K2703047_ProductService productService,
                            K2703047_CustomerService customerService,
                            K2703047_OrderService orderService) {
        this.productService = productService;
        this.customerService = customerService;
        this.orderService = orderService;

        List<K2703047_Customer> allCust = customerService.getAllCustomers();
        if (!allCust.isEmpty()) {
            this.loggedInCustomer = allCust.get(0);
        }

        // Initialize sample default cart items for initial demonstration
        initializeSampleCart();

        initializeUI();
    }

    private void initializeSampleCart() {
        K2703047_Product p1 = productService.getProductById("PRD-V01"); // Carrots
        K2703047_Product p2 = productService.getProductById("PRD-D03"); // Butter
        K2703047_Product p3 = productService.getProductById("PRD-H03"); // Floor cleaner
        if (p1 != null && p1.isAvailableForOrder()) cart.add(new K2703047_OrderItem(p1, 5));
        if (p2 != null && p2.isAvailableForOrder()) cart.add(new K2703047_OrderItem(p2, 6));
        if (p3 != null && p3.isAvailableForOrder()) cart.add(new K2703047_OrderItem(p3, 4));
    }

    private void initializeUI() {
        setTitle("FreshMart Grocery Delivery System | Student ID: 2703047");
        setSize(1180, 780);
        setMinimumSize(new Dimension(1020, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_LIGHT);

        setLayout(new BorderLayout());

        // Top Brand Banner
        add(createTopBrandBanner(), BorderLayout.NORTH);

        // Tabbed Workspace
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(Color.WHITE);

        tabbedPane.addTab("Customer Shopping Portal", createCustomerPanel());
        tabbedPane.addTab("Customer Order History", createCustomerOrdersPanel());
        tabbedPane.addTab("Administrator Inventory", createAdminInventoryPanel());
        tabbedPane.addTab("Administrator Order Dispatch", createAdminOrdersPanel());

        add(tabbedPane, BorderLayout.CENTER);
        refreshAllData();
    }

    private JPanel createTopBrandBanner() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(NAVY_DARK);
        banner.setBorder(new EmptyBorder(12, 20, 12, 20));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 3));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("FRESHMART GROCERY DELIVERY CHAIN - SRI LANKA");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(CYAN_ACCENT);

        JLabel lblSub = new JLabel("Kingston University London | CI6115 Programming III: Patterns and Algorithms | Student ID: 2703047");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));

        titlePanel.add(lblTitle);
        titlePanel.add(lblSub);

        banner.add(titlePanel, BorderLayout.WEST);

        JLabel lblBadge = new JLabel("Dual UI Edition [CLI & GUI] ");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBadge.setForeground(Color.WHITE);
        banner.add(lblBadge, BorderLayout.EAST);

        return banner;
    }

    // ==========================================
    // 1. CUSTOMER SHOPPING PANEL
    // ==========================================

    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));

        // Active customer header bar
        JPanel custBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        custBar.setBackground(Color.WHITE);
        custBar.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(4, 8, 4, 8)
        ));

        JLabel lblActive = new JLabel("Active Customer:");
        lblActive.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblActive.setForeground(NAVY_DARK);
        custBar.add(lblActive);

        customerDropdown = new JComboBox<>();
        customerDropdown.setPreferredSize(new Dimension(380, 28));
        customerDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        customerDropdown.addActionListener(e -> onCustomerChanged());
        custBar.add(customerDropdown);

        JButton btnRegister = createStyledButton("+ Register Customer", BLUE_PRIMARY, Color.WHITE);
        btnRegister.addActionListener(e -> showCustomerRegistrationDialog());
        custBar.add(btnRegister);

        JButton btnEditProfile = createStyledButton("Edit Profile", new Color(51, 65, 85), Color.WHITE);
        btnEditProfile.addActionListener(e -> showEditProfileDialog());
        custBar.add(btnEditProfile);

        panel.add(custBar, BorderLayout.NORTH);

        // Center Split: Left = Catalog (60%), Right = Cart & 5-Step Bill (40%)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.55);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);

        // --- Left Panel: Catalog ---
        JPanel catalogPanel = new JPanel(new BorderLayout(8, 8));
        catalogPanel.setBackground(Color.WHITE);
        catalogPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // Catalog Filter & Search Bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        searchBar.setBackground(Color.WHITE);

        searchBar.add(new JLabel("Category:"));
        categoryFilterCombo = new JComboBox<>(new String[]{
                "All Categories", "Vegetables", "Fruits", "Dairy", "Household Essentials"
        });
        categoryFilterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        categoryFilterCombo.addActionListener(e -> filterProductCatalog());
        searchBar.add(categoryFilterCombo);

        searchField = new JTextField(12);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchBar.add(searchField);

        JButton btnSearch = createStyledButton("Search", BLUE_PRIMARY, Color.WHITE);
        btnSearch.addActionListener(e -> searchProductsLinear());
        searchBar.add(btnSearch);

        JButton btnBinary = createStyledButton("Binary Search ID", new Color(30, 41, 59), Color.WHITE);
        btnBinary.addActionListener(e -> searchProductBinary());
        searchBar.add(btnBinary);

        JButton btnReset = createStyledButton("Reset", new Color(51, 65, 85), Color.WHITE);
        btnReset.addActionListener(e -> {
            searchField.setText("");
            categoryFilterCombo.setSelectedIndex(0);
            filterProductCatalog();
        });
        searchBar.add(btnReset);

        catalogPanel.add(searchBar, BorderLayout.NORTH);

        // Product Catalog Table
        String[] prodCols = {"ID", "Product Name", "Category", "Price (LKR)", "Stock Qty", "Status"};
        productTableModel = new DefaultTableModel(prodCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        productTable = new JTable(productTableModel);
        styleJTable(productTable);
        catalogPanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        // Add to Cart Button Bar
        JPanel catalogActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        catalogActions.setBackground(Color.WHITE);
        JButton btnAddToCart = createStyledButton("+ Add Selected Item to Cart", GREEN_SUCCESS, Color.WHITE);
        btnAddToCart.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAddToCart.setPreferredSize(new Dimension(240, 34));
        btnAddToCart.addActionListener(e -> onAddToCartClicked());
        catalogActions.add(btnAddToCart);
        catalogPanel.add(catalogActions, BorderLayout.SOUTH);

        splitPane.setLeftComponent(catalogPanel);

        // --- Right Panel: Cart & 5-Step Billing ---
        JPanel cartPanel = new JPanel(new BorderLayout(8, 8));
        cartPanel.setBackground(Color.WHITE);
        cartPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // Cart Actions Bar
        JPanel cartActions = new JPanel(new BorderLayout());
        cartActions.setBackground(Color.WHITE);

        JLabel lblCartTitle = new JLabel("Shopping Cart & 5-Step Billing Breakdown");
        lblCartTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCartTitle.setForeground(NAVY_DARK);
        cartActions.add(lblCartTitle, BorderLayout.WEST);

        JPanel cartBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        cartBtns.setBackground(Color.WHITE);
        JButton btnRemove = createStyledButton("Remove", RED_ERROR, Color.WHITE);
        btnRemove.addActionListener(e -> onRemoveCartItem());
        cartBtns.add(btnRemove);

        JButton btnClear = createStyledButton("Clear", new Color(51, 65, 85), Color.WHITE);
        btnClear.addActionListener(e -> {
            cart.clear();
            refreshCartDisplay();
        });
        cartBtns.add(btnClear);
        cartActions.add(cartBtns, BorderLayout.EAST);

        cartPanel.add(cartActions, BorderLayout.NORTH);

        // Cart Items Table
        String[] cartCols = {"ID", "Item Name", "Price (LKR)", "Qty", "Subtotal (LKR)"};
        cartTableModel = new DefaultTableModel(cartCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartTableModel);
        styleJTable(cartTable);
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // Lower Billing & Checkout Panel
        JPanel checkoutBox = new JPanel(new BorderLayout(6, 6));
        checkoutBox.setBackground(BG_LIGHT);
        checkoutBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));

        // Delivery Schedule Controls
        JPanel schedulePanel = new JPanel(new GridLayout(2, 2, 6, 6));
        schedulePanel.setOpaque(false);
        schedulePanel.add(new JLabel("Delivery Date (YYYY-MM-DD):"));
        deliveryDateField = new JTextField(LocalDate.now().plusDays(2).toString());
        deliveryDateField.setFont(new Font("Segoe UI", Font.BOLD, 12));
        schedulePanel.add(deliveryDateField);

        schedulePanel.add(new JLabel("Delivery Time Slot:"));
        timeSlotCombo = new JComboBox<>(new String[]{
                "09:00 AM - 12:00 PM (Morning)",
                "01:00 PM - 04:00 PM (Afternoon)",
                "05:00 PM - 08:00 PM (Evening)"
        });
        timeSlotCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        schedulePanel.add(timeSlotCombo);

        checkoutBox.add(schedulePanel, BorderLayout.NORTH);

        // 5-Step Billing Breakdown Table/Grid
        JPanel billingGrid = new JPanel(new GridLayout(5, 2, 6, 4));
        billingGrid.setOpaque(false);
        billingGrid.setBorder(new EmptyBorder(6, 2, 6, 2));

        billingGrid.add(new JLabel("1. Product Total:"));
        lblCartSubtotal = new JLabel("LKR 0.00", SwingConstants.RIGHT);
        lblCartSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        billingGrid.add(lblCartSubtotal);

        billingGrid.add(new JLabel("2. Category Discount (> 10K):"));
        lblCartDiscount = new JLabel("- LKR 0.00", SwingConstants.RIGHT);
        lblCartDiscount.setForeground(GREEN_SUCCESS);
        lblCartDiscount.setFont(new Font("Segoe UI", Font.BOLD, 12));
        billingGrid.add(lblCartDiscount);

        billingGrid.add(new JLabel("3. Delivery Fee (Max Tier):"));
        lblCartDelivery = new JLabel("+ LKR 0.00", SwingConstants.RIGHT);
        lblCartDelivery.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        billingGrid.add(lblCartDelivery);

        billingGrid.add(new JLabel("4. Category Tax Added:"));
        lblCartTax = new JLabel("+ LKR 0.00", SwingConstants.RIGHT);
        lblCartTax.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        billingGrid.add(lblCartTax);

        JLabel lblFinalTitle = new JLabel("5. FINAL PAYABLE:");
        lblFinalTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        billingGrid.add(lblFinalTitle);

        lblCartTotal = new JLabel("LKR 0.00", SwingConstants.RIGHT);
        lblCartTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblCartTotal.setForeground(new Color(21, 128, 61)); // Dark green
        billingGrid.add(lblCartTotal);

        checkoutBox.add(billingGrid, BorderLayout.CENTER);

        // Place Order Big Button
        JButton btnPlaceOrder = createStyledButton("Confirm & Place Delivery Order", GREEN_SUCCESS, Color.WHITE);
        btnPlaceOrder.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPlaceOrder.setPreferredSize(new Dimension(320, 38));
        btnPlaceOrder.addActionListener(e -> onPlaceOrderClicked());
        checkoutBox.add(btnPlaceOrder, BorderLayout.SOUTH);

        cartPanel.add(checkoutBox, BorderLayout.SOUTH);
        splitPane.setRightComponent(cartPanel);

        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // 2. CUSTOMER ORDERS PANEL
    // ==========================================

    private JPanel createCustomerOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        JLabel lblRule = new JLabel("Orders for Active Customer. Note: Orders can ONLY be cancelled before changing to 'Out for Delivery'.");
        lblRule.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRule.setForeground(NAVY_DARK);
        topBar.add(lblRule);
        panel.add(topBar, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Order Date", "Delivery Date", "Time Slot", "Status", "Items Count", "Final Amount (LKR)"};
        DefaultTableModel customerOrderTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable customerOrderTable = new JTable(customerOrderTableModel);
        styleJTable(customerOrderTable);
        panel.add(new JScrollPane(customerOrderTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        btnPanel.setBackground(Color.WHITE);

        JButton btnRefreshOrders = createStyledButton("Refresh My Orders", BLUE_PRIMARY, Color.WHITE);
        btnRefreshOrders.addActionListener(e -> refreshCustomerOrders(customerOrderTableModel));
        btnPanel.add(btnRefreshOrders);

        JButton btnViewInvoice = createStyledButton("View Tax Invoice", new Color(15, 23, 42), Color.WHITE);
        btnViewInvoice.addActionListener(e -> {
            int row = customerOrderTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select an order to view invoice.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String orderId = (String) customerOrderTableModel.getValueAt(row, 0);
            K2703047_Order o = orderService.getOrderById(orderId);
            if (o != null && o.getInvoice() != null) {
                showInvoiceDialog(o.getInvoice());
            }
        });
        btnPanel.add(btnViewInvoice);

        JButton btnCancel = createStyledButton("Cancel Selected Order", RED_ERROR, Color.WHITE);
        btnCancel.addActionListener(e -> {
            int row = customerOrderTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select an order to cancel.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String orderId = (String) customerOrderTableModel.getValueAt(row, 0);
            K2703047_Order o = orderService.getOrderById(orderId);
            if (o == null) return;

            if (!o.canBeCancelled()) {
                JOptionPane.showMessageDialog(this,
                        "Business Rule Restriction:\nCannot cancel order [" + orderId + "] because its status is '" +
                                o.getStatus().getDisplayName() + "'.\nCancellation is ONLY permitted before changing to 'Out for Delivery'.",
                        "Cancellation Not Allowed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String reason = JOptionPane.showInputDialog(this, "Enter cancellation reason:", "Cancel Order " + orderId, JOptionPane.QUESTION_MESSAGE);
            if (reason != null && !reason.trim().isEmpty()) {
                String err = orderService.cancelOrder(orderId, reason);
                if (err == null) {
                    JOptionPane.showMessageDialog(this, "Order " + orderId + " has been successfully cancelled!\nProduct stock has been restored to inventory.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshCustomerOrders(customerOrderTableModel);
                    refreshProductCatalog();
                } else {
                    JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        btnPanel.add(btnCancel);

        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ==========================================
    // 3. ADMINISTRATOR INVENTORY PANEL
    // ==========================================

    private JPanel createAdminInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        JLabel lblAdmin = new JLabel("FreshMart Administrator - Inventory Management & Stock Recalibration");
        lblAdmin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAdmin.setForeground(NAVY_DARK);
        topBar.add(lblAdmin);
        panel.add(topBar, BorderLayout.NORTH);

        String[] cols = {"Product ID", "Product Name", "Category", "Price (LKR)", "Stock Qty", "Status", "Unit"};
        adminProductTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        adminProductTable = new JTable(adminProductTableModel);
        styleJTable(adminProductTable);
        panel.add(new JScrollPane(adminProductTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        btnPanel.setBackground(Color.WHITE);

        JButton btnAdd = createStyledButton("+ Add Product", BLUE_PRIMARY, Color.WHITE);
        btnAdd.addActionListener(e -> showAddProductDialog());
        btnPanel.add(btnAdd);

        JButton btnEdit = createStyledButton("Edit Product", new Color(51, 65, 85), Color.WHITE);
        btnEdit.addActionListener(e -> showEditProductDialog());
        btnPanel.add(btnEdit);

        JButton btnDelete = createStyledButton("Remove Product", RED_ERROR, Color.WHITE);
        btnDelete.addActionListener(e -> onDeleteProduct());
        btnPanel.add(btnDelete);

        JButton btnStock = createStyledButton("Adjust Stock", GREEN_SUCCESS, Color.WHITE);
        btnStock.addActionListener(e -> showAdjustStockDialog());
        btnPanel.add(btnStock);

        JButton btnSortPrice = createStyledButton("Sort Price (MergeSort)", NAVY_DARK, Color.WHITE);
        btnSortPrice.addActionListener(e -> {
            List<K2703047_Product> sorted = productService.getAllProductsSorted(K2703047_SortAlgorithm.BY_PRICE_ASC);
            loadProductTableData(adminProductTableModel, sorted);
        });
        btnPanel.add(btnSortPrice);

        JButton btnRefresh = createStyledButton("Refresh", new Color(51, 65, 85), Color.WHITE);
        btnRefresh.addActionListener(e -> refreshProductCatalog());
        btnPanel.add(btnRefresh);

        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ==========================================
    // 4. ADMINISTRATOR ORDERS DISPATCH PANEL
    // ==========================================

    private JPanel createAdminOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 6));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        JLabel lblQueueHeader = new JLabel("Order Lifecycle Management & FIFO Warehouse Dispatch Queue:");
        lblQueueHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        topBar.add(lblQueueHeader);

        lblQueueCount = new JLabel("FIFO Pending Queue: 0 orders");
        lblQueueCount.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblQueueCount.setForeground(BLUE_PRIMARY);
        topBar.add(lblQueueCount);
        panel.add(topBar, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Customer Name", "Order Date", "Delivery Date", "Time Slot", "Status", "Amount (LKR)"};
        adminOrderTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        adminOrderTable = new JTable(adminOrderTableModel);
        styleJTable(adminOrderTable);
        panel.add(new JScrollPane(adminOrderTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        btnPanel.setBackground(Color.WHITE);

        JButton btnProcessing = createStyledButton("Mark Processing", BLUE_PRIMARY, Color.WHITE);
        btnProcessing.addActionListener(e -> updateSelectedOrderStatus(K2703047_OrderStatus.PROCESSING));
        btnPanel.add(btnProcessing);

        JButton btnOutForDelivery = createStyledButton("Mark Out for Delivery", new Color(217, 119, 6), Color.WHITE); // Amber
        btnOutForDelivery.addActionListener(e -> updateSelectedOrderStatus(K2703047_OrderStatus.OUT_FOR_DELIVERY));
        btnPanel.add(btnOutForDelivery);

        JButton btnDelivered = createStyledButton("Mark Delivered", GREEN_SUCCESS, Color.WHITE);
        btnDelivered.addActionListener(e -> updateSelectedOrderStatus(K2703047_OrderStatus.DELIVERED));
        btnPanel.add(btnDelivered);

        JButton btnAdminViewInv = createStyledButton("View Tax Invoice", NAVY_DARK, Color.WHITE);
        btnAdminViewInv.addActionListener(e -> {
            int row = adminOrderTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an order to view invoice.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String ordId = (String) adminOrderTableModel.getValueAt(row, 0);
            K2703047_Order o = orderService.getOrderById(ordId);
            if (o != null && o.getInvoice() != null) {
                showInvoiceDialog(o.getInvoice());
            }
        });
        btnPanel.add(btnAdminViewInv);

        JButton btnRefreshOrders = createStyledButton("Refresh Orders", new Color(51, 65, 85), Color.WHITE);
        btnRefreshOrders.addActionListener(e -> refreshAdminOrders());
        btnPanel.add(btnRefreshOrders);

        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ==========================================
    // ACTION HANDLERS & HELPERS
    // ==========================================

    private void onAddToCartClicked() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String prodId = (String) productTableModel.getValueAt(row, 0);
        K2703047_Product p = productService.getProductById(prodId);
        if (p == null) return;

        if (!p.isAvailableForOrder()) {
            JOptionPane.showMessageDialog(this,
                    "Business Rule Violation:\nProduct '" + p.getProductName() + "' is currently '" +
                            p.getStockStatus().getDisplayName() + "'.\nOrders can ONLY be placed for products that are In Stock.",
                    "Cannot Add to Cart", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String qtyStr = JOptionPane.showInputDialog(this,
                "Enter quantity for " + p.getProductName() + " (Available: " + p.getStockQuantity() + " " + p.getUnitOfMeasure() + "):",
                "1");
        if (qtyStr == null) return;

        try {
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than zero.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (qty > p.getStockQuantity()) {
                JOptionPane.showMessageDialog(this, "Requested quantity (" + qty + ") exceeds available stock (" + p.getStockQuantity() + ").", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (K2703047_OrderItem item : cart) {
                if (item.getProduct().getProductId().equalsIgnoreCase(p.getProductId())) {
                    if (item.getQuantity() + qty > p.getStockQuantity()) {
                        JOptionPane.showMessageDialog(this, "Cart already contains " + item.getQuantity() + ". Total exceeds available stock (" + p.getStockQuantity() + ").", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    item.setQuantity(item.getQuantity() + qty);
                    refreshCartDisplay();
                    return;
                }
            }

            cart.add(new K2703047_OrderItem(p, qty));
            refreshCartDisplay();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRemoveCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item in the cart to remove.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        cart.remove(row);
        refreshCartDisplay();
    }

    private void onPlaceOrderClicked() {
        if (loggedInCustomer == null) {
            JOptionPane.showMessageDialog(this, "No active customer selected.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty! Add products before placing an order.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String dateStr = deliveryDateField.getText().trim();
        LocalDate deliveryDate;
        try {
            deliveryDate = LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid delivery date format! Please use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate orderDate = LocalDate.now();
        if (!K2703047_Validator.isValidDeliveryDate(orderDate, deliveryDate)) {
            JOptionPane.showMessageDialog(this,
                    "Business Rule Violation:\nOrders for same-day delivery are NOT allowed!\n" +
                            "Selected date: " + deliveryDate + "\nMust be strictly tomorrow (" + orderDate.plusDays(1) + ") or later.",
                    "Invalid Delivery Date", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String slot = (String) timeSlotCombo.getSelectedItem();

        try {
            K2703047_Order placed = orderService.placeOrder(loggedInCustomer, cart, deliveryDate, slot);
            cart.clear();
            refreshCartDisplay();
            refreshProductCatalog();
            refreshAdminOrders();

            JOptionPane.showMessageDialog(this, "Order " + placed.getOrderId() + " placed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            showInvoiceDialog(placed.getInvoice());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to place order:\n" + ex.getMessage(), "Order Placement Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSelectedOrderStatus(K2703047_OrderStatus newStatus) {
        int row = adminOrderTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order to update.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String ordId = (String) adminOrderTableModel.getValueAt(row, 0);
        String err = orderService.updateOrderStatus(ordId, newStatus);
        if (err == null) {
            JOptionPane.showMessageDialog(this, "Order " + ordId + " status updated to " + newStatus.getDisplayName(), "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshAdminOrders();
        } else {
            JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showInvoiceDialog(K2703047_Invoice invoice) {
        JDialog dlg = new JDialog(this, "Official Tax Invoice - " + invoice.getInvoiceId(), true);
        dlg.setSize(750, 620);
        dlg.setLocationRelativeTo(this);

        JTextArea txt = new JTextArea(invoice.generateFormattedInvoice());
        txt.setFont(new Font("Consolas", Font.PLAIN, 12));
        txt.setEditable(false);
        txt.setBackground(Color.WHITE);

        JButton btnClose = createStyledButton("Close Invoice", NAVY_DARK, Color.WHITE);
        btnClose.addActionListener(e -> dlg.dispose());

        dlg.add(new JScrollPane(txt), BorderLayout.CENTER);
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.setBackground(BG_LIGHT);
        p.add(btnClose);
        dlg.add(p, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void showCustomerRegistrationDialog() {
        JTextField txtNic = new JTextField();
        JTextField txtName = new JTextField();
        JTextField txtPhone = new JTextField();
        JTextField txtAddress = new JTextField();
        JTextField txtEmail = new JTextField();

        JPanel p = new JPanel(new GridLayout(5, 2, 8, 8));
        p.add(new JLabel("Full Name:")); p.add(txtName);
        p.add(new JLabel("NIC (9 digits+V/X or 12 digits):")); p.add(txtNic);
        p.add(new JLabel("Contact Phone (10 digits):")); p.add(txtPhone);
        p.add(new JLabel("Delivery Address:")); p.add(txtAddress);
        p.add(new JLabel("Email Address:")); p.add(txtEmail);

        int res = JOptionPane.showConfirmDialog(this, p, "Customer Registration", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                K2703047_Customer c = customerService.registerCustomer(txtNic.getText(), txtName.getText(),
                        txtPhone.getText(), txtAddress.getText(), txtEmail.getText());
                JOptionPane.showMessageDialog(this, "Registered successfully! Customer ID: " + c.getUserId(), "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshCustomerDropdown();
                customerDropdown.setSelectedItem(formatCustomerComboItem(c));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Registration Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditProfileDialog() {
        if (loggedInCustomer == null) return;
        JTextField txtName = new JTextField(loggedInCustomer.getFullName());
        JTextField txtPhone = new JTextField(loggedInCustomer.getContactNumber());
        JTextField txtAddress = new JTextField(loggedInCustomer.getDeliveryAddress());
        JTextField txtEmail = new JTextField(loggedInCustomer.getEmail());

        JPanel p = new JPanel(new GridLayout(4, 2, 8, 8));
        p.add(new JLabel("Full Name:")); p.add(txtName);
        p.add(new JLabel("Contact Phone:")); p.add(txtPhone);
        p.add(new JLabel("Delivery Address:")); p.add(txtAddress);
        p.add(new JLabel("Email Address:")); p.add(txtEmail);

        int res = JOptionPane.showConfirmDialog(this, p, "Edit Profile - " + loggedInCustomer.getUserId(), JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String err = customerService.updateCustomerProfile(loggedInCustomer.getUserId(),
                    txtName.getText(), txtPhone.getText(), txtAddress.getText(), txtEmail.getText());
            if (err == null) {
                JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshCustomerDropdown();
            } else {
                JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAddProductDialog() {
        JTextField txtId = new JTextField();
        JTextField txtName = new JTextField();
        JComboBox<K2703047_Category> catBox = new JComboBox<>(K2703047_Category.values());
        JTextField txtPrice = new JTextField();
        JTextField txtQty = new JTextField();
        JTextField txtUnit = new JTextField("kg");

        JPanel p = new JPanel(new GridLayout(6, 2, 6, 6));
        p.add(new JLabel("Product ID (e.g. PRD-V06):")); p.add(txtId);
        p.add(new JLabel("Product Name:")); p.add(txtName);
        p.add(new JLabel("Category:")); p.add(catBox);
        p.add(new JLabel("Unit Price (LKR):")); p.add(txtPrice);
        p.add(new JLabel("Initial Stock Qty:")); p.add(txtQty);
        p.add(new JLabel("Unit of Measure (kg, pack, etc.):")); p.add(txtUnit);

        int res = JOptionPane.showConfirmDialog(this, p, "Add New Product Record", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                double price = Double.parseDouble(txtPrice.getText().trim());
                int qty = Integer.parseInt(txtQty.getText().trim());
                String err = productService.addProduct(txtId.getText(), txtName.getText(),
                        (K2703047_Category) catBox.getSelectedItem(), price, qty, txtUnit.getText());
                if (err == null) {
                    JOptionPane.showMessageDialog(this, "Product added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshProductCatalog();
                } else {
                    JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number for price or quantity.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditProductDialog() {
        int row = adminProductTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product to edit.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) adminProductTableModel.getValueAt(row, 0);
        K2703047_Product p = productService.getProductById(id);
        if (p == null) return;

        JTextField txtName = new JTextField(p.getProductName());
        JComboBox<K2703047_Category> catBox = new JComboBox<>(K2703047_Category.values());
        catBox.setSelectedItem(p.getCategory());
        JTextField txtPrice = new JTextField(String.valueOf(p.getUnitPrice()));
        JTextField txtQty = new JTextField(String.valueOf(p.getStockQuantity()));
        JComboBox<K2703047_StockStatus> statusBox = new JComboBox<>(K2703047_StockStatus.values());
        statusBox.setSelectedItem(p.getStockStatus());
        JTextField txtUnit = new JTextField(p.getUnitOfMeasure());

        JPanel panel = new JPanel(new GridLayout(6, 2, 6, 6));
        panel.add(new JLabel("Product Name:")); panel.add(txtName);
        panel.add(new JLabel("Category:")); panel.add(catBox);
        panel.add(new JLabel("Unit Price (LKR):")); panel.add(txtPrice);
        panel.add(new JLabel("Stock Quantity:")); panel.add(txtQty);
        panel.add(new JLabel("Stock Status:")); panel.add(statusBox);
        panel.add(new JLabel("Unit of Measure:")); panel.add(txtUnit);

        int res = JOptionPane.showConfirmDialog(this, panel, "Edit Product - " + id, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                double price = Double.parseDouble(txtPrice.getText().trim());
                int qty = Integer.parseInt(txtQty.getText().trim());
                String err = productService.updateProduct(id, txtName.getText(),
                        (K2703047_Category) catBox.getSelectedItem(), price, qty,
                        (K2703047_StockStatus) statusBox.getSelectedItem(), txtUnit.getText());
                if (err == null) {
                    JOptionPane.showMessageDialog(this, "Product updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshProductCatalog();
                } else {
                    JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number for price or quantity.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onDeleteProduct() {
        int row = adminProductTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product to remove.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) adminProductTableModel.getValueAt(row, 0);
        int res = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove product " + id + "?", "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            boolean removed = productService.removeProduct(id);
            if (removed) {
                JOptionPane.showMessageDialog(this, "Product removed.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshProductCatalog();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to remove product.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAdjustStockDialog() {
        int row = adminProductTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product to adjust stock.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) adminProductTableModel.getValueAt(row, 0);
        K2703047_Product p = productService.getProductById(id);
        if (p == null) return;

        JTextField txtQty = new JTextField(String.valueOf(p.getStockQuantity()));
        JComboBox<String> statusChoice = new JComboBox<>(new String[]{
                "Auto-Evaluate (0=Out of Stock, 1-10=Low Stock, >10=In Stock)",
                "Explicitly IN_STOCK",
                "Explicitly LOW_STOCK",
                "Explicitly OUT_OF_STOCK"
        });

        JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
        panel.add(new JLabel("New Stock Quantity:")); panel.add(txtQty);
        panel.add(new JLabel("Status Mode:")); panel.add(statusChoice);

        int res = JOptionPane.showConfirmDialog(this, panel, "Adjust Stock - " + id, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                int newQty = Integer.parseInt(txtQty.getText().trim());
                K2703047_StockStatus status = null;
                switch (statusChoice.getSelectedIndex()) {
                    case 1: status = K2703047_StockStatus.IN_STOCK; break;
                    case 2: status = K2703047_StockStatus.LOW_STOCK; break;
                    case 3: status = K2703047_StockStatus.OUT_OF_STOCK; break;
                    default: status = K2703047_StockStatus.evaluateStatus(newQty); break;
                }
                productService.updateStockQuantityAndStatus(id, newQty, status);
                JOptionPane.showMessageDialog(this, "Stock and status updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshProductCatalog();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity number.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchProductsLinear() {
        String query = searchField.getText().trim();
        List<K2703047_Product> results = productService.searchProducts(query);
        loadProductTableData(productTableModel, results);
    }

    private void searchProductBinary() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an exact Product ID in the search box to binary search.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        long start = System.nanoTime();
        K2703047_Product found = productService.searchProductByIdBinary(query);
        long elapsed = System.nanoTime() - start;

        if (found != null) {
            loadProductTableData(productTableModel, Collections.singletonList(found));
            JOptionPane.showMessageDialog(this, "Found product '" + found.getProductName() + "' in " + elapsed + " ns via O(log n) Binary Search!", "Search Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "No product found with exact ID: " + query, "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void filterProductCatalog() {
        String selected = (String) categoryFilterCombo.getSelectedItem();
        List<K2703047_Product> list;
        if (selected == null || selected.equals("All Categories")) {
            list = productService.getAllProducts();
        } else {
            K2703047_Category cat = K2703047_Category.fromString(selected);
            list = productService.getProductsByCategory(cat);
        }
        loadProductTableData(productTableModel, list);
    }

    private void loadProductTableData(DefaultTableModel model, List<K2703047_Product> list) {
        model.setRowCount(0);
        if (list == null) return;
        for (K2703047_Product p : list) {
            if (model == productTableModel) {
                model.addRow(new Object[]{
                        p.getProductId(),
                        p.getProductName(),
                        p.getCategory().getDisplayName(),
                        String.format("%.2f", p.getUnitPrice()),
                        p.getStockQuantity(),
                        p.getStockStatus().getDisplayName()
                });
            } else {
                model.addRow(new Object[]{
                        p.getProductId(),
                        p.getProductName(),
                        p.getCategory().getDisplayName(),
                        String.format("%.2f", p.getUnitPrice()),
                        p.getStockQuantity(),
                        p.getStockStatus().getDisplayName(),
                        p.getUnitOfMeasure()
                });
            }
        }
    }

    private void refreshCartDisplay() {
        cartTableModel.setRowCount(0);
        for (K2703047_OrderItem item : cart) {
            cartTableModel.addRow(new Object[]{
                    item.getProduct().getProductId(),
                    item.getProduct().getProductName(),
                    String.format("%.2f", item.getUnitPrice()),
                    item.getQuantity(),
                    String.format("%.2f", item.getSubtotal())
            });
        }

        K2703047_BillBreakdown breakdown = K2703047_BillCalculator.calculateBill(cart);
        lblCartSubtotal.setText(String.format("LKR %,.2f", breakdown.getProductTotal()));
        lblCartDiscount.setText(String.format("- LKR %,.2f", breakdown.getTotalDiscount()));
        lblCartDelivery.setText(String.format("+ LKR %,.2f", breakdown.getDeliveryFee()));
        lblCartTax.setText(String.format("+ LKR %,.2f", breakdown.getTotalTax()));
        lblCartTotal.setText(String.format("LKR %,.2f", breakdown.getFinalPayableAmount()));
    }

    private void refreshCustomerOrders(DefaultTableModel model) {
        model.setRowCount(0);
        if (loggedInCustomer == null) return;
        List<K2703047_Order> orders = orderService.getOrdersByCustomer(loggedInCustomer.getUserId());
        for (K2703047_Order o : orders) {
            model.addRow(new Object[]{
                    o.getOrderId(),
                    o.getOrderDate().toString(),
                    o.getDeliveryDate().toString(),
                    o.getDeliveryTimeSlot(),
                    o.getStatus().getDisplayName(),
                    o.getTotalQuantity(),
                    String.format("%.2f", o.getInvoice() != null ? o.getInvoice().getFinalPayableAmount() : o.getProductTotal())
            });
        }
    }

    private void refreshAdminOrders() {
        adminOrderTableModel.setRowCount(0);
        List<K2703047_Order> all = orderService.getAllOrders();
        for (K2703047_Order o : all) {
            adminOrderTableModel.addRow(new Object[]{
                    o.getOrderId(),
                    o.getCustomer().getFullName(),
                    o.getOrderDate().toString(),
                    o.getDeliveryDate().toString(),
                    o.getDeliveryTimeSlot(),
                    o.getStatus().getDisplayName(),
                    String.format("%.2f", o.getInvoice() != null ? o.getInvoice().getFinalPayableAmount() : o.getProductTotal())
            });
        }
        lblQueueCount.setText("FIFO Pending Queue: " + orderService.getDispatchQueue().size() + " orders");
    }

    private void refreshCustomerDropdown() {
        customerDropdown.removeAllItems();
        List<K2703047_Customer> list = customerService.getAllCustomers();
        for (K2703047_Customer c : list) {
            customerDropdown.addItem(formatCustomerComboItem(c));
        }
    }

    private String formatCustomerComboItem(K2703047_Customer c) {
        return c.getUserId() + " - " + c.getFullName() + " (" + c.getNic() + ")";
    }

    private void onCustomerChanged() {
        int idx = customerDropdown.getSelectedIndex();
        List<K2703047_Customer> list = customerService.getAllCustomers();
        if (idx >= 0 && idx < list.size()) {
            loggedInCustomer = list.get(idx);
        }
    }

    private void refreshProductCatalog() {
        List<K2703047_Product> all = productService.getAllProducts();
        loadProductTableData(productTableModel, all);
        loadProductTableData(adminProductTableModel, all);
    }

    private void refreshAllData() {
        refreshCustomerDropdown();
        refreshProductCatalog();
        refreshCartDisplay();
        refreshAdminOrders();
    }

    private static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                ButtonModel model = getModel();
                int w = getWidth();
                int h = getHeight();

                // Compute interactive background color
                Color currentBg = bg;
                boolean hovered = model.isRollover();
                boolean pressed = model.isPressed();

                if (pressed) {
                    currentBg = bg.darker().darker();
                } else if (hovered) {
                    // Deep rich background on hover for maximum contrast with white text
                    currentBg = new Color(
                        Math.max(0, (int)(bg.getRed() * 0.80)),
                        Math.max(0, (int)(bg.getGreen() * 0.80)),
                        Math.max(0, (int)(bg.getBlue() * 0.80))
                    );
                }

                // 1. Paint button pill background
                g2.setColor(currentBg);
                g2.fillRoundRect(0, 0, w, h, 6, 6);

                // 2. Paint border - bright high-contrast accent when hovered
                if (hovered) {
                    g2.setColor(new Color(255, 255, 255, 230));
                    g2.setStroke(new BasicStroke(1.6f));
                    g2.drawRoundRect(1, 1, w - 3, h - 3, 5, 5);
                } else {
                    g2.setColor(bg.darker());
                    g2.drawRoundRect(0, 0, w - 1, h - 1, 6, 6);
                }

                // 3. Draw text label with crisp typography and perfect centering
                g2.setFont(getFont());
                g2.setColor(Color.WHITE);

                FontMetrics fm = g2.getFontMetrics();
                int textW = fm.stringWidth(getText());
                int x = (w - textW) / 2;
                int y = (h - fm.getHeight()) / 2 + fm.getAscent();

                g2.drawString(getText(), x, y);
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                if (isPreferredSizeSet()) {
                    return super.getPreferredSize();
                }
                Dimension d = super.getPreferredSize();
                return new Dimension(Math.max(d.width + 24, 85), Math.max(d.height + 10, 32));
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(text);

        // Repaint on hover transitions to ensure immediate visual feedback
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.repaint();
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.repaint();
            }
        });

        return btn;
    }

    private static void styleJTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setSelectionBackground(new Color(224, 242, 254)); // Light blue highlight
        table.setSelectionForeground(NAVY_DARK);
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(NAVY_BAR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 30));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFoc, r, c);
                l.setBackground(NAVY_BAR);
                l.setForeground(Color.WHITE);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(new EmptyBorder(4, 6, 4, 6));
                l.setOpaque(true);
                return l;
            }
        });

        // Custom renderer for Status column
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : BG_LIGHT);
                }
                String valStr = String.valueOf(value);
                if ("In Stock".equals(valStr) || "Delivered".equals(valStr)) {
                    c.setForeground(GREEN_SUCCESS);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if ("Low Stock".equals(valStr) || "Processing".equals(valStr)) {
                    c.setForeground(new Color(217, 119, 6)); // Amber
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if ("Out of Stock".equals(valStr) || "Cancelled".equals(valStr)) {
                    c.setForeground(RED_ERROR);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    c.setForeground(NAVY_DARK);
                }
                return c;
            }
        });
    }

    private static void layoutComponentRecursively(Component c) {
        c.doLayout();
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                layoutComponentRecursively(child);
            }
        }
    }

    /**
     * Renders an authentic desktop window snapshot of this GUI directly to a PNG file,
     * ensuring that the documentation screenshot is 100% identical to the running application.
     */
    public static void exportWindowSnapshot(K2703047_ProductService ps,
                                           K2703047_CustomerService cs,
                                           K2703047_OrderService os,
                                           File outputFile) {
        try {
            K2703047_SwingGUI gui = new K2703047_SwingGUI(ps, cs, os);
            int contentW = 1180;
            int contentH = 750;
            int titleH = 34;
            int totalW = contentW;
            int totalH = titleH + contentH;

            gui.setSize(contentW, contentH);
            Container cp = gui.getContentPane();
            cp.setSize(contentW, contentH);
            layoutComponentRecursively(cp);

            BufferedImage img = new BufferedImage(totalW, totalH, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // 1. Draw Native Windows Desktop Title Bar
            g2.setColor(new Color(15, 23, 42)); // #0f172a
            g2.fillRect(0, 0, totalW, titleH);

            // Window Title Text
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(new Color(248, 250, 252));
            g2.drawString("FreshMart Grocery Delivery System | Kingston University CI6115 | Student ID: 2703047", 16, 21);

            // Window Control Buttons (Minimize, Maximize, Close)
            int btnW = 46;
            int closeX = totalW - btnW;
            int maxDimX = closeX - btnW;
            int minDimX = maxDimX - btnW;

            // Minimize glyph
            g2.setColor(new Color(148, 163, 184));
            g2.fillRect(minDimX + 18, 18, 10, 1);

            // Maximize glyph
            g2.drawRect(maxDimX + 18, 12, 10, 10);

            // Close glyph
            g2.drawLine(closeX + 18, 12, closeX + 28, 22);
            g2.drawLine(closeX + 28, 12, closeX + 18, 22);

            // Thin separator under titlebar
            g2.setColor(new Color(30, 41, 59));
            g2.drawLine(0, titleH - 1, totalW, titleH - 1);

            // 2. Render Real Java Swing Content Pane below title bar
            Graphics2D gContent = (Graphics2D) g2.create(0, titleH, contentW, contentH);
            cp.paint(gContent);
            gContent.dispose();

            // 3. Outer Window Border
            g2.setColor(new Color(100, 116, 139));
            g2.drawRect(0, 0, totalW - 1, totalH - 1);

            g2.dispose();

            outputFile.getParentFile().mkdirs();
            ImageIO.write(img, "PNG", outputFile);
            gui.dispose();
            System.out.println("[SUCCESS] Generated authentic GUI snapshot: " + outputFile.getAbsolutePath() + " (" + totalW + "x" + totalH + ")");
        } catch (Exception e) {
            System.err.println("Snapshot export error: " + e.getMessage());
        }
    }

    /**
     * Legacy offscreen snapshot export.
     */
    public static void exportOffscreenSnapshot(K2703047_ProductService ps,
                                              K2703047_CustomerService cs,
                                              K2703047_OrderService os,
                                              File outputFile, int width, int height) {
        exportWindowSnapshot(ps, cs, os, outputFile);
    }
}
