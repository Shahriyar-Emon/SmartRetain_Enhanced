import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Main extends JFrame {

    // ================= COLORS =================

    private final Color NAVY = new Color(20, 32, 55);
    private final Color SIDEBAR_HOVER = new Color(39, 55, 82);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(35, 45, 65);
    private final Color MUTED = new Color(120, 130, 148);
    private final Color BLUE = new Color(59, 130, 246);
    private final Color GREEN = new Color(16, 150, 110);
    private final Color RED = new Color(220, 70, 70);

    // ================= DATA =================

    private final ArrayList<Customer> customers = AppData.customers;
    private final ArrayList<Product> products = AppData.products;
    private final ArrayList<Purchase> purchases = AppData.purchases;

    private int nextCustomerId = AppData.nextCustomerId;
    private int nextProductId = AppData.nextProductId;
    private int nextPurchaseId = AppData.nextPurchaseId;

    private int selectedCustomerId = -1;
    private int selectedProductId = -1;

    // ================= MAIN COMPONENTS =================

    private CardLayout cardLayout;
    private JPanel pageContainer;
    private JButton activeMenuButton;
    private final String shopkeeperUsername;
    private final String shopkeeperName;

    // Dashboard
    private JLabel totalCustomersLabel;
    private JLabel totalProductsLabel;
    private JLabel overdueCountLabel;
    private JLabel dueTodayCountLabel;
    private JLabel nextThreeDaysCountLabel;

    // Customer components
    private DefaultTableModel customerTableModel;
    private JTable customerTable;
    private TableRowSorter<DefaultTableModel> customerSorter;

    private JTextField nameField;
    private JTextField phoneField;
    private JTextField searchField;

    // Product components
    private DefaultTableModel productTableModel;
    private JTable productTable;
    private TableRowSorter<DefaultTableModel> productSorter;

    private JTextField productNameField;
    private JTextField cycleField;
    private JTextField productSearchField;

    // Purchase components
    private DefaultTableModel purchaseTableModel;
    private JTable purchaseTable;
    private TableRowSorter<DefaultTableModel> purchaseSorter;

    private JComboBox<Customer> purchaseCustomerCombo;
    private JComboBox<Product> purchaseProductCombo;

    private JTextField purchaseDateField;
    private JTextField purchaseSearchField;

    // Follow-up components
    private DefaultTableModel followUpTableModel;
    private JTable followUpTable;
    private TableRowSorter<DefaultTableModel> followUpSorter;
    private JComboBox<String> followUpFilter;

    private final DateTimeFormatter dateFormatter =
        DateTimeFormatter.ISO_LOCAL_DATE;

    // ================= CONSTRUCTOR =================

    public Main(String username, String name) {

        this.shopkeeperUsername = username;
        this.shopkeeperName = name;
        ShopDataStore.load(username);
        nextCustomerId = AppData.nextCustomerId;
        nextProductId = AppData.nextProductId;
        nextPurchaseId = AppData.nextPurchaseId;

        setTitle("SmartRetain | Shopkeeper Dashboard");
        setSize(1200, 760);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        pageContainer = new JPanel(cardLayout);
        pageContainer.setBackground(BACKGROUND);

        pageContainer.add(createDashboardPage(), "Dashboard");
        pageContainer.add(createCustomerPage(), "Customers");
        pageContainer.add(createProductPage(), "Products");
        pageContainer.add(createPurchasePage(), "Purchases");
        pageContainer.add(createFollowUpPage(), "Follow-up List");

        add(createSidebar(), BorderLayout.WEST);
        add(pageContainer, BorderLayout.CENTER);
    }

    // ================= SIDEBAR =================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBackground(NAVY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("  SmartRetain");
        logo.setFont(new Font("SansSerif", Font.BOLD, 23));
        logo.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("  SHOPKEEPER WORKSPACE");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 9));
        subtitle.setForeground(new Color(165, 180, 205));
        subtitle.setBorder(new EmptyBorder(7, 0, 35, 0));

        sidebar.add(logo);
        sidebar.add(subtitle);

        sidebar.add(createMenuButton("Dashboard"));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createMenuButton("Customers"));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createMenuButton("Products"));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createMenuButton("Purchases"));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createMenuButton("Follow-up List"));

        sidebar.add(Box.createVerticalStrut(18));
        JLabel signedIn = new JLabel("  Signed in: " + shopkeeperName);
        signedIn.setFont(new Font("SansSerif", Font.PLAIN, 11));
        signedIn.setForeground(new Color(190, 205, 225));
        sidebar.add(signedIn);
        sidebar.add(Box.createVerticalGlue());

        // ================= LOGOUT BUTTON =================

        JButton logoutButton = new JButton("Logout");

        logoutButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(180, 55, 65));
        logoutButton.setHorizontalAlignment(SwingConstants.LEFT);
        logoutButton.setBorder(new EmptyBorder(13, 15, 13, 10));
        logoutButton.setFocusPainted(false);
        logoutButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseEntered(java.awt.event.MouseEvent e) {
                logoutButton.setBackground(new Color(150, 40, 50));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                logoutButton.setBackground(new Color(180, 55, 65));
            }
        });

        logoutButton.addActionListener(e -> logoutAdmin());

        sidebar.add(logoutButton);
        sidebar.add(Box.createVerticalStrut(15));

        JLabel footer = new JLabel("  Advanced Programming Lab");
        footer.setFont(new Font("SansSerif", Font.PLAIN, 10));
        footer.setForeground(new Color(165, 180, 205));

        sidebar.add(footer);

        return sidebar;
    }

    private JButton createMenuButton(String name) {

        JButton button = new JButton(name);

        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(13, 15, 13, 10));
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (button != activeMenuButton) {
                    button.setBackground(SIDEBAR_HOVER);
                }
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                if (button != activeMenuButton) {
                    button.setBackground(NAVY);
                }
            }
        });

        button.addActionListener(e -> {

            cardLayout.show(pageContainer, name);

            if (activeMenuButton != null) {
                activeMenuButton.setBackground(NAVY);
            }

            activeMenuButton = button;
            activeMenuButton.setBackground(SIDEBAR_HOVER);

            if (name.equals("Customers")) {
                refreshCustomerTable();
            }

            if (name.equals("Products")) {
                refreshProductTable();
            }

            if (name.equals("Purchases")) {
                refreshPurchaseOptions();
                refreshPurchaseTable();
            }

            if (name.equals("Follow-up List")) {
                refreshFollowUpTable();
            }

            if (name.equals("Dashboard")) {
                updateDashboardCount();
            }
        });

        return button;
    }

    // ================= DASHBOARD =================

    private JPanel createDashboardPage() {

        JPanel page = new JPanel(new BorderLayout(0, 22));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(28, 30, 25, 30));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel welcome = new JLabel(
            "<html><b>Welcome back!</b><br><br>" +
            "Here is your customer retention overview.</html>"
        );

        welcome.setFont(new Font("SansSerif", Font.PLAIN, 14));
        welcome.setForeground(MUTED);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(welcome, BorderLayout.SOUTH);

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 0));
        stats.setOpaque(false);

        totalCustomersLabel = new JLabel("0");
        totalProductsLabel = new JLabel("0");
        overdueCountLabel = new JLabel("0");
        dueTodayCountLabel = new JLabel("0");
        nextThreeDaysCountLabel = new JLabel("0");

        stats.add(createStatCard(
            "Total Customers",
            totalCustomersLabel,
            "Registered customers"
        ));

        stats.add(createStatCard(
            "Total Products",
            totalProductsLabel,
            "Available products"
        ));

        stats.add(createStatCard(
            "Overdue",
            overdueCountLabel,
            "Need follow-up"
        ));

        stats.add(createStatCard(
            "Due Today",
            dueTodayCountLabel,
            "Finish date is today"
        ));

        stats.add(createStatCard(
            "Next 3 Days",
            nextThreeDaysCountLabel,
            "Upcoming follow-ups"
        ));

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        center.add(top);
        center.add(Box.createVerticalStrut(28));
        center.add(stats);
        center.add(Box.createVerticalStrut(25));

        JPanel info = new JPanel(new BorderLayout());
        info.setBackground(Color.WHITE);
        info.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel infoTitle = new JLabel("Customer Follow-up Overview");
        infoTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        infoTitle.setForeground(TEXT);

        JLabel infoText = new JLabel(
            "Purchase and follow-up records will appear here."
        );

        infoText.setFont(new Font("SansSerif", Font.PLAIN, 13));
        infoText.setForeground(MUTED);

        JPanel infoContent = new JPanel();
        infoContent.setOpaque(false);
        infoContent.setLayout(new BoxLayout(infoContent, BoxLayout.Y_AXIS));

        infoContent.add(infoTitle);
        infoContent.add(Box.createVerticalStrut(12));
        infoContent.add(infoText);

        info.add(infoContent, BorderLayout.NORTH);
        center.add(info);

        page.add(center, BorderLayout.NORTH);

        return page;
    }

    private JPanel createStatCard(
        String title, JLabel numberLabel, String detail
    ) {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 234, 241)),
            new EmptyBorder(17, 17, 15, 12)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        titleLabel.setForeground(MUTED);

        numberLabel.setFont(new Font("SansSerif", Font.BOLD, 27));
        numberLabel.setForeground(TEXT);

        JLabel detailLabel = new JLabel(detail);
        detailLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        detailLabel.setForeground(MUTED);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(numberLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(detailLabel);
        Color normalBorder = new Color(230, 234, 241);
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(250, 252, 255));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(150, 185, 245), 2),
                    new EmptyBorder(16, 16, 14, 11)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(normalBorder),
                    new EmptyBorder(17, 17, 15, 12)
                ));
            }
        });

        return card;
    }

    private void updateDashboardCount() {

        if (totalCustomersLabel != null) {
            totalCustomersLabel.setText(
                String.valueOf(customers.size())
            );
        }

        if (totalProductsLabel != null) {
            totalProductsLabel.setText(
                String.valueOf(products.size())
            );
        }

        LocalDate today = LocalDate.now();

        int overdue = 0;
        int dueToday = 0;
        int nextThreeDays = 0;

        for (Purchase purchase : purchases) {

            LocalDate dueDate = purchase.getExpectedFinishDate();

            if (dueDate.isBefore(today)) {
                overdue++;
            } else if (dueDate.equals(today)) {
                dueToday++;
            } else if (!dueDate.isAfter(today.plusDays(3))) {
                nextThreeDays++;
            }
        }

        if (overdueCountLabel != null) {
            overdueCountLabel.setText(String.valueOf(overdue));
        }

        if (dueTodayCountLabel != null) {
            dueTodayCountLabel.setText(String.valueOf(dueToday));
        }

        if (nextThreeDaysCountLabel != null) {
            nextThreeDaysCountLabel.setText(String.valueOf(nextThreeDays));
        }
    }
        // ================= CUSTOMER PAGE =================

    private JPanel createCustomerPage() {

        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(28, 30, 25, 30));

        JLabel title = new JLabel("Customer Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Add, search, update and manage your customers."
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        JPanel form = new JPanel(new GridBagLayout());

        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 234, 241)),
            new EmptyBorder(18, 20, 18, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(18);
        phoneField = new JTextField(15);

        styleTextField(nameField);
        styleTextField(phoneField);

        addFormField(form, gbc, 0, "Customer Name", nameField);
        addFormField(form, gbc, 1, "Phone Number", phoneField);

        JButton addButton = createActionButton("Add Customer", BLUE);
        JButton updateButton = createActionButton("Update", GREEN);
        JButton deleteButton = createActionButton("Delete", RED);
        JButton clearButton = createActionButton(
            "Clear", new Color(100, 116, 139)
        );

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);

        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;

        form.add(actions, gbc);

        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        clearButton.addActionListener(e -> clearForm());

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search customers");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchLabel.setForeground(TEXT);

        searchField = new JTextField();
        styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(250, 36));

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.EAST);

        searchField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {

                public void insertUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filterCustomers();
                }

                public void removeUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filterCustomers();
                }

                public void changedUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filterCustomers();
                }
            }
        );

        String[] columns = {
            "ID", "Customer Name", "Phone Number"
        };

        customerTableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(customerTableModel);
        styleTable(customerTable);

        customerSorter = new TableRowSorter<>(customerTableModel);
        customerTable.setRowSorter(customerSorter);

        customerTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                loadSelectedCustomer();
            }
        });

        JScrollPane tableScroll = new JScrollPane(customerTable);

        tableScroll.setBorder(
            BorderFactory.createLineBorder(new Color(230, 234, 241))
        );

        JPanel tablePanel = createTablePanel(
            "Customer Records", tableScroll
        );

        JPanel upper = new JPanel(new BorderLayout(0, 17));
        upper.setOpaque(false);

        upper.add(heading, BorderLayout.NORTH);
        upper.add(form, BorderLayout.CENTER);
        upper.add(searchPanel, BorderLayout.SOUTH);

        page.add(upper, BorderLayout.NORTH);
        page.add(tablePanel, BorderLayout.CENTER);

        return page;
    }

    // ================= CUSTOMER CRUD =================

    private void addCustomer() {

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            showMessage("Please enter both customer name and phone number.");
            return;
        }

        if (!phone.matches("[0-9+\\- ]{7,20}")) {
            showMessage("Please enter a valid phone number.");
            return;
        }

        Customer customer = new Customer(
            nextCustomerId, name, phone
        );

        customers.add(customer);
        nextCustomerId++;
        AppData.nextCustomerId = nextCustomerId;
        saveShopData();

        refreshCustomerTable();
        updateDashboardCount();
        clearForm();

        JOptionPane.showMessageDialog(
            this,
            "Customer added successfully!",
            "Success",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void updateCustomer() {

        if (selectedCustomerId == -1) {
            showMessage("Please select a customer from the table first.");
            return;
        }

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            showMessage("Name and phone number cannot be empty.");
            return;
        }

        if (!phone.matches("[0-9+\\- ]{7,20}")) {
            showMessage("Please enter a valid phone number.");
            return;
        }

        for (Customer customer : customers) {

            if (customer.getCustomerId() == selectedCustomerId) {
                customer.setName(name);
                customer.setPhone(phone);
                break;
            }
        }

        saveShopData();
        refreshCustomerTable();
        clearForm();

        JOptionPane.showMessageDialog(
            this,
            "Customer updated successfully!",
            "Success",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void deleteCustomer() {

        if (selectedCustomerId == -1) {
            showMessage("Please select a customer to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this customer?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            customers.removeIf(
                customer -> customer.getCustomerId() == selectedCustomerId
            );

            saveShopData();
            refreshCustomerTable();
            updateDashboardCount();
            clearForm();

            JOptionPane.showMessageDialog(
                this,
                "Customer deleted successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void loadSelectedCustomer() {

        int selectedRow = customerTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        int modelRow = customerTable.convertRowIndexToModel(selectedRow);

        selectedCustomerId = (int) customerTableModel.getValueAt(
            modelRow, 0
        );

        nameField.setText(
            customerTableModel.getValueAt(modelRow, 1).toString()
        );

        phoneField.setText(
            customerTableModel.getValueAt(modelRow, 2).toString()
        );
    }

    private void refreshCustomerTable() {

        customerTableModel.setRowCount(0);

        for (Customer customer : customers) {

            customerTableModel.addRow(new Object[] {
                customer.getCustomerId(),
                customer.getName(),
                customer.getPhone()
            });
        }

        updateDashboardCount();
    }

    private void filterCustomers() {

        String text = searchField.getText().trim();

        if (text.isEmpty()) {
            customerSorter.setRowFilter(null);
        } else {
            customerSorter.setRowFilter(
                RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(text)
                )
            );
        }
    }

    private void clearForm() {

        nameField.setText("");
        phoneField.setText("");

        selectedCustomerId = -1;
        customerTable.clearSelection();
    }

    // ================= PRODUCT PAGE =================

    private JPanel createProductPage() {

        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(28, 30, 25, 30));

        JLabel title = new JLabel("Product Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Add, search, update and manage your products."
        );

        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        JPanel form = new JPanel(new GridBagLayout());

        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 234, 241)),
            new EmptyBorder(18, 20, 18, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        productNameField = new JTextField(18);
        cycleField = new JTextField(15);

        styleTextField(productNameField);
        styleTextField(cycleField);

        addFormField(
            form, gbc, 0, "Product Name", productNameField
        );

        addFormField(
            form, gbc, 1, "Reorder Cycle (Days)", cycleField
        );

        JButton addButton = createActionButton("Add Product", BLUE);
        JButton updateButton = createActionButton("Update", GREEN);
        JButton deleteButton = createActionButton("Delete", RED);
        JButton clearButton = createActionButton(
            "Clear", new Color(100, 116, 139)
        );

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);

        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;

        form.add(actions, gbc);

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearProductForm());

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Products");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchLabel.setForeground(TEXT);

        productSearchField = new JTextField();
        styleTextField(productSearchField);
        productSearchField.setPreferredSize(new Dimension(250, 36));

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(productSearchField, BorderLayout.EAST);

        productSearchField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {

                public void insertUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filterProducts();
                }

                public void removeUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filterProducts();
                }

                public void changedUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filterProducts();
                }
            }
        );

        String[] columns = {
            "ID", "Product Name", "Reorder Cycle (Days)"
        };

        productTableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(productTableModel);
        styleTable(productTable);

        productSorter = new TableRowSorter<>(productTableModel);
        productTable.setRowSorter(productSorter);

        productTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                loadSelectedProduct();
            }
        });

        JScrollPane tableScroll = new JScrollPane(productTable);

        tableScroll.setBorder(
            BorderFactory.createLineBorder(new Color(230, 234, 241))
        );

        JPanel tablePanel = createTablePanel(
            "Product Records", tableScroll
        );

        JPanel upper = new JPanel(new BorderLayout(0, 17));
        upper.setOpaque(false);

        upper.add(heading, BorderLayout.NORTH);
        upper.add(form, BorderLayout.CENTER);
        upper.add(searchPanel, BorderLayout.SOUTH);

        page.add(upper, BorderLayout.NORTH);
        page.add(tablePanel, BorderLayout.CENTER);

        return page;
    }

    // ================= PRODUCT CRUD =================

    private void addProduct() {

        String name = productNameField.getText().trim();
        String cycleText = cycleField.getText().trim();

        if (name.isEmpty() || cycleText.isEmpty()) {
            showMessage("Please enter product name and reorder cycle.");
            return;
        }

        int cycle;

        try {
            cycle = Integer.parseInt(cycleText);
        } catch (NumberFormatException ex) {
            showMessage("Reorder cycle must be a number.");
            return;
        }

        if (cycle <= 0) {
            showMessage("Reorder cycle must be greater than zero.");
            return;
        }

        Product product = new Product(
            nextProductId, name, cycle
        );

        products.add(product);
        nextProductId++;
        AppData.nextProductId = nextProductId;
        saveShopData();

        refreshProductTable();
        updateDashboardCount();
        clearProductForm();

        showMessage("Product added successfully.");
    }

    private void updateProduct() {

        if (selectedProductId == -1) {
            showMessage("Please select a product from the table.");
            return;
        }

        String name = productNameField.getText().trim();
        String cycleText = cycleField.getText().trim();

        if (name.isEmpty() || cycleText.isEmpty()) {
            showMessage("Please enter product name and reorder cycle.");
            return;
        }

        int cycle;

        try {
            cycle = Integer.parseInt(cycleText);
        } catch (NumberFormatException ex) {
            showMessage("Reorder cycle must be a number.");
            return;
        }

        if (cycle <= 0) {
            showMessage("Reorder cycle must be greater than zero.");
            return;
        }

        for (Product product : products) {

            if (product.getProductId() == selectedProductId) {

                product.setProductName(name);
                product.setReorderCycleDays(cycle);
                break;
            }
        }

        saveShopData();
        refreshProductTable();
        clearProductForm();

        showMessage("Product updated successfully.");
    }

    private void deleteProduct() {

        if (selectedProductId == -1) {
            showMessage("Please select a product from the table.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this product?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        products.removeIf(
            product -> product.getProductId() == selectedProductId
        );

        saveShopData();
        refreshProductTable();
        updateDashboardCount();
        clearProductForm();

        showMessage("Product deleted successfully.");
    }

    private void loadSelectedProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        int modelRow = productTable.convertRowIndexToModel(selectedRow);

        selectedProductId = (int) productTableModel.getValueAt(
            modelRow, 0
        );

        productNameField.setText(
            productTableModel.getValueAt(modelRow, 1).toString()
        );

        cycleField.setText(
            productTableModel.getValueAt(modelRow, 2).toString()
        );
    }

    private void refreshProductTable() {

        productTableModel.setRowCount(0);

        for (Product product : products) {

            productTableModel.addRow(new Object[] {
                product.getProductId(),
                product.getProductName(),
                product.getReorderCycleDays()
            });
        }

        updateDashboardCount();
    }

    private void filterProducts() {

        String text = productSearchField.getText().trim();

        if (text.isEmpty()) {
            productSorter.setRowFilter(null);
        } else {
            productSorter.setRowFilter(
                RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(text)
                )
            );
        }
    }

    private void clearProductForm() {

        productNameField.setText("");
        cycleField.setText("");

        selectedProductId = -1;
        productTable.clearSelection();
    }

    // ================= PURCHASE PAGE =================

    private JPanel createPurchasePage() {

        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(28, 30, 25, 30));

        JLabel title = new JLabel("Purchase Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Record customer purchases and automatically calculate expected finish dates."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 234, 241)),
            new EmptyBorder(18, 20, 18, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        purchaseCustomerCombo = new JComboBox<>();
        purchaseProductCombo = new JComboBox<>();
        purchaseDateField = new JTextField(
            LocalDate.now().format(dateFormatter), 15
        );

        styleComboBox(purchaseCustomerCombo);
        styleComboBox(purchaseProductCombo);
        styleTextField(purchaseDateField);

        addPurchaseFormField(
            form, gbc, 0, "Customer", purchaseCustomerCombo
        );

        addPurchaseFormField(
            form, gbc, 1, "Product", purchaseProductCombo
        );

        addPurchaseFormField(
            form, gbc, 2, "Purchase Date (YYYY-MM-DD)", purchaseDateField
        );

        JButton addButton = createActionButton("Record Purchase", BLUE);
        JButton deleteButton = createActionButton("Delete Selected", RED);
        JButton clearButton = createActionButton(
            "Clear", new Color(100, 116, 139)
        );

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(deleteButton);
        actions.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        form.add(actions, gbc);

        addButton.addActionListener(e -> addPurchase());
        deleteButton.addActionListener(e -> deletePurchase());
        clearButton.addActionListener(e -> clearPurchaseForm());

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search purchases");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchLabel.setForeground(TEXT);

        purchaseSearchField = new JTextField();
        styleTextField(purchaseSearchField);
        purchaseSearchField.setPreferredSize(new Dimension(250, 36));

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(purchaseSearchField, BorderLayout.EAST);

        purchaseSearchField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {

                public void insertUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filterPurchases();
                }

                public void removeUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filterPurchases();
                }

                public void changedUpdate(
                    javax.swing.event.DocumentEvent e
                ) {
                    filterPurchases();
                }
            }
        );

        String[] columns = {
            "Purchase ID", "Customer", "Product",
            "Purchase Date", "Expected Finish Date", "Status"
        };

        purchaseTableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        purchaseTable = new JTable(purchaseTableModel);
        styleTable(purchaseTable);

        purchaseSorter = new TableRowSorter<>(purchaseTableModel);
        purchaseTable.setRowSorter(purchaseSorter);

        JScrollPane tableScroll = new JScrollPane(purchaseTable);
        tableScroll.setBorder(
            BorderFactory.createLineBorder(new Color(230, 234, 241))
        );

        JPanel tablePanel = createTablePanel(
            "Purchase Records", tableScroll
        );

        JPanel upper = new JPanel(new BorderLayout(0, 17));
        upper.setOpaque(false);
        upper.add(heading, BorderLayout.NORTH);
        upper.add(form, BorderLayout.CENTER);
        upper.add(searchPanel, BorderLayout.SOUTH);

        page.add(upper, BorderLayout.NORTH);
        page.add(tablePanel, BorderLayout.CENTER);

        return page;
    }

    private void addPurchaseFormField(
        JPanel panel,
        GridBagConstraints gbc,
        int column,
        String label,
        JComponent field
    ) {

        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.gridx = column;

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        fieldLabel.setForeground(TEXT);

        panel.add(fieldLabel, gbc);

        gbc.gridy = 1;
        panel.add(field, gbc);
    }

    private void styleComboBox(JComboBox<?> combo) {

        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(200, 36));
    }

    private void refreshPurchaseOptions() {

        if (purchaseCustomerCombo == null ||
            purchaseProductCombo == null) {
            return;
        }

        Object selectedCustomer =
            purchaseCustomerCombo.getSelectedItem();

        Object selectedProduct =
            purchaseProductCombo.getSelectedItem();

        purchaseCustomerCombo.removeAllItems();

        for (Customer customer : customers) {
            purchaseCustomerCombo.addItem(customer);
        }

        purchaseProductCombo.removeAllItems();

        for (Product product : products) {
            purchaseProductCombo.addItem(product);
        }

        if (selectedCustomer != null) {

            for (int i = 0;
                 i < purchaseCustomerCombo.getItemCount(); i++) {

                if (purchaseCustomerCombo.getItemAt(i).getCustomerId()
                    == ((Customer) selectedCustomer).getCustomerId()) {

                    purchaseCustomerCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        if (selectedProduct != null) {

            for (int i = 0;
                 i < purchaseProductCombo.getItemCount(); i++) {

                if (purchaseProductCombo.getItemAt(i).getProductId()
                    == ((Product) selectedProduct).getProductId()) {

                    purchaseProductCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void addPurchase() {

        Customer customer =
            (Customer) purchaseCustomerCombo.getSelectedItem();

        Product product =
            (Product) purchaseProductCombo.getSelectedItem();

        if (customer == null || product == null) {
            showMessage(
                "Please add at least one customer and one product first."
            );
            return;
        }

        LocalDate purchaseDate;

        try {
            purchaseDate = LocalDate.parse(
                purchaseDateField.getText().trim(),
                dateFormatter
            );
        } catch (DateTimeParseException ex) {
            showMessage(
                "Invalid date. Please use YYYY-MM-DD, for example 2026-12-14."
            );
            return;
        }

        LocalDate expectedFinishDate =
            purchaseDate.plusDays(product.getReorderCycleDays());

        Purchase purchase = new Purchase(
            nextPurchaseId,
            customer.getCustomerId(),
            product.getProductId(),
            purchaseDate,
            expectedFinishDate
        );

        purchases.add(purchase);
        nextPurchaseId++;
        AppData.nextPurchaseId = nextPurchaseId;
        saveShopData();

        refreshPurchaseTable();
        clearPurchaseForm();
        updateDashboardCount();

        JOptionPane.showMessageDialog(
            this,
            "Purchase recorded successfully!\nExpected finish date: "
                + expectedFinishDate.format(dateFormatter),
            "Success",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void refreshPurchaseTable() {

        if (purchaseTableModel == null) {
            return;
        }

        purchaseTableModel.setRowCount(0);

        for (Purchase purchase : purchases) {

            Customer customer = findCustomerById(
                purchase.getCustomerId()
            );

            Product product = findProductById(
                purchase.getProductId()
            );

            String customerName = customer == null
                ? "Deleted customer" : customer.getName();

            String productName = product == null
                ? "Deleted product" : product.getProductName();

            purchaseTableModel.addRow(new Object[] {
                purchase.getPurchaseId(),
                customerName,
                productName,
                purchase.getPurchaseDate().format(dateFormatter),
                purchase.getExpectedFinishDate().format(dateFormatter),
                "Active"
            });
        }
    }

    private Customer findCustomerById(int id) {

        for (Customer customer : customers) {

            if (customer.getCustomerId() == id) {
                return customer;
            }
        }

        return null;
    }

    private Product findProductById(int id) {

        for (Product product : products) {

            if (product.getProductId() == id) {
                return product;
            }
        }

        return null;
    }

    private void deletePurchase() {

        int selectedRow = purchaseTable.getSelectedRow();

        if (selectedRow == -1) {
            showMessage(
                "Please select a purchase record from the table first."
            );
            return;
        }

        int modelRow = purchaseTable.convertRowIndexToModel(selectedRow);

        int purchaseId = (int) purchaseTableModel.getValueAt(
            modelRow, 0
        );

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this purchase record?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            purchases.removeIf(
                purchase -> purchase.getPurchaseId() == purchaseId
            );
            saveShopData();

            refreshPurchaseTable();
            updateDashboardCount();
        }
    }

    private void clearPurchaseForm() {

        if (purchaseDateField != null) {
            purchaseDateField.setText(
                LocalDate.now().format(dateFormatter)
            );
        }

        if (purchaseTable != null) {
            purchaseTable.clearSelection();
        }
    }

    private void filterPurchases() {

        if (purchaseSorter == null) {
            return;
        }

        String text = purchaseSearchField.getText().trim();

        if (text.isEmpty()) {
            purchaseSorter.setRowFilter(null);
        } else {
            purchaseSorter.setRowFilter(
                RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(text)
                )
            );
        }
    }
          
   


    // ================= COMMON UI METHODS =================

    private void addFormField(
        JPanel panel,
        GridBagConstraints gbc,
        int column,
        String label,
        JTextField field
    ) {

        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.gridx = column;

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        fieldLabel.setForeground(TEXT);

        panel.add(fieldLabel, gbc);

        gbc.gridy = 1;
        panel.add(field, gbc);
    }

    private void styleTextField(JTextField field) {

        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(200, 36));

        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(215, 222, 232)),
            new EmptyBorder(5, 9, 5, 9)
        ));

        field.setBackground(Color.WHITE);
    }

    private JButton createActionButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color originalColor = color;

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(originalColor.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(originalColor);
            }
        });

        return button;
    }

    private void styleTable(JTable table) {

        table.setRowHeight(38);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(235, 238, 243));
        table.setShowVerticalLines(false);

        table.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        table.getTableHeader().setBackground(
            new Color(245, 247, 251)
        );

        table.getTableHeader().setPreferredSize(
            new Dimension(0, 38)
        );
    }

    private JPanel createTablePanel(
        String title,
        JScrollPane tableScroll
    ) {

        JPanel tablePanel = new JPanel(new BorderLayout(0, 12));

        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel tableTitle = new JLabel(title);
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        tableTitle.setForeground(TEXT);

        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        return tablePanel;
    }

    // ================= FOLLOW-UP PAGE =================

    private JPanel createFollowUpPage() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(28, 30, 25, 30));

        JLabel title = new JLabel("Follow-up List");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Track customers whose products are due for reorder."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        // Summary Cards

        JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
        summary.setOpaque(false);

        summary.add(createFollowUpSummaryCard(
            "Overdue",
            "Past expected finish date",
            RED
        ));

        summary.add(createFollowUpSummaryCard(
            "Due Today",
            "Expected finish date is today",
            BLUE
        ));

        summary.add(createFollowUpSummaryCard(
            "Due in Next 3 Days",
            "Upcoming expected finish date",
            GREEN
        ));

        // Filter and Refresh

        JPanel filterPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 0)
        );
        filterPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("Show:");
        filterLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        filterLabel.setForeground(TEXT);

        followUpFilter = new JComboBox<>(new String[]{
            "All Purchases",
            "Overdue",
            "Due Today",
            "Due in Next 3 Days",
            "Upcoming (After 3 Days)"
        });

        styleComboBox(followUpFilter);
        followUpFilter.setPreferredSize(new Dimension(220, 36));

        followUpFilter.addActionListener(e -> filterFollowUps());

        JButton refreshButton = createActionButton("Refresh", BLUE);
        refreshButton.addActionListener(e -> refreshFollowUpTable());

        filterPanel.add(filterLabel);
        filterPanel.add(followUpFilter);
        filterPanel.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(0, 15));
        middle.setOpaque(false);

        middle.add(summary, BorderLayout.NORTH);
        middle.add(filterPanel, BorderLayout.SOUTH);

        top.add(middle, BorderLayout.SOUTH);

        // Follow-up Table

        String[] columns = {
            "Purchase ID",
            "Customer",
            "Phone Number",
            "Product",
            "Purchase Date",
            "Expected Finish Date",
            "Follow-up Status"
        };

        followUpTableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        followUpTable = new JTable(followUpTableModel);
        styleTable(followUpTable);

        followUpSorter = new TableRowSorter<>(followUpTableModel);
        followUpTable.setRowSorter(followUpSorter);

        JScrollPane scrollPane = new JScrollPane(followUpTable);

        scrollPane.setBorder(
            BorderFactory.createLineBorder(new Color(230, 234, 241))
        );

        JPanel tablePanel = createTablePanel(
            "Customer Follow-up Records",
            scrollPane
        );

        page.add(top, BorderLayout.NORTH);
        page.add(tablePanel, BorderLayout.CENTER);

        return page;
    }

    // ================= FOLLOW-UP SUMMARY CARD =================

    private JPanel createFollowUpSummaryCard(
        String heading,
        String description,
        Color accent
    ) {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 234, 241)),
            new EmptyBorder(15, 17, 15, 17)
        ));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(accent);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descriptionLabel.setForeground(MUTED);

        card.add(title);
        card.add(Box.createVerticalStrut(7));
        card.add(descriptionLabel);

        return card;
    }

    // ================= FOLLOW-UP LOGIC =================

    private String getFollowUpStatus(LocalDate finishDate) {

        LocalDate today = LocalDate.now();

        if (finishDate.isBefore(today)) {
            return "Overdue";
        }

        if (finishDate.equals(today)) {
            return "Due Today";
        }

        if (!finishDate.isAfter(today.plusDays(3))) {
            return "Due in Next 3 Days";
        }

        return "Upcoming (After 3 Days)";
    }

    // ================= REFRESH FOLLOW-UP TABLE =================

    private void refreshFollowUpTable() {

        if (followUpTableModel == null) {
            return;
        }

        followUpTableModel.setRowCount(0);

        for (Purchase purchase : purchases) {

            Customer customer = findCustomerById(
                purchase.getCustomerId()
            );

            Product product = findProductById(
                purchase.getProductId()
            );

            String customerName = customer != null
                ? customer.getName()
                : "Deleted customer";

            String phone = customer != null
                ? customer.getPhone()
                : "N/A";

            String productName = product != null
                ? product.getProductName()
                : "Deleted product";

            String status = getFollowUpStatus(
                purchase.getExpectedFinishDate()
            );

            followUpTableModel.addRow(new Object[]{

                purchase.getPurchaseId(),
                customerName,
                phone,
                productName,
                purchase.getPurchaseDate(),
                purchase.getExpectedFinishDate(),
                status
            });
        }

        filterFollowUps();
        updateDashboardCount();
    }

    // ================= FOLLOW-UP FILTER =================

    private void filterFollowUps() {

        if (followUpSorter == null || followUpFilter == null) {
            return;
        }

        String selected =
            (String) followUpFilter.getSelectedItem();

        if (selected == null || selected.equals("All Purchases")) {

            followUpSorter.setRowFilter(null);

        } else {

            followUpSorter.setRowFilter(
                RowFilter.regexFilter(
                    "^" + java.util.regex.Pattern.quote(selected) + "$",
                    6
                )
            );
        }
    }

    private void saveShopData() {
        try {
            ShopDataStore.save(shopkeeperUsername);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================= SHOPKEEPER LOGOUT =================

    private void logoutAdmin() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            saveShopData();
            dispose();

            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
            });
        }
    }

    // ================= MESSAGE =================

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Information",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
