package Gui;

import UseCase1.*;
import UseCase2.*;
import UseCase3.*;
import UseCase4.*;
import UseCase5.*;
import UseCase6.*;
import UseCase7.*;
import UseCase8.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Gui extends JFrame {
    private DBManager dbManager;
    private DefaultTableModel productTableModel;
    private DefaultTableModel producerOrderTableModel;
    private DefaultTableModel availableDeliveriesModel;
    private DefaultTableModel activeRouteModel;
    private DefaultTableModel settlementTableModel;
    private DefaultTableModel refundTableModel;
    private JTextArea customerLogArea;
    private java.util.List<Product> cartProductList = new java.util.ArrayList<>();
    private java.util.List<Integer> cartQuantities = new java.util.ArrayList<>();
    private double cartTotal = 0.0;
    private java.util.List<GroupPurchase> sharedGroupPurchases = new java.util.ArrayList<>();

    public Gui() {
        this.dbManager = new DBManager();
        setTitle("FarmSync");
        setSize(1200, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(46, 125, 50));
        headerPanel.setPreferredSize(new Dimension(1000, 60));
        headerPanel.setLayout(new GridBagLayout());

        JLabel titleLabel = new JLabel("FarmSync");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);

        JTabbedPane mainTabs = new JTabbedPane();
        mainTabs.setFont(new Font("Segoe UI", Font.BOLD, 14));

        mainTabs.addTab("Παραγωγός", createProducerPanel());
        mainTabs.addTab("Πελάτης", createCustomerPanel());
        mainTabs.addTab("Διανομέας", createCourierPanel());
        mainTabs.addTab("Διαχειριστής", createAdminPanel());

        JPanel tabContainer = new JPanel(new BorderLayout());
        tabContainer.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        tabContainer.add(mainTabs, BorderLayout.CENTER);
        add(tabContainer, BorderLayout.CENTER);
        initSampleData();
    }

    private void initSampleData() {
        RefundRequest sampleRequest = new RefundRequest(1001, 5005, 45.0);
        dbManager.saveRefundRequest(sampleRequest);
        refreshAllTables();
    }

    private void refreshAllTables() {
        refreshProductTable();
        refreshProducerOrderTable();
        refreshCourierTables();
        refreshSettlementTable();
        refreshRefundTable();
    }

    //ΠΑΡΑΓΩΓΟΣ
    private JPanel createProducerPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] productColumns = {"ID", "Όνομα", "Απόθεμα", "Τιμή", "Κανόνες"};
        productTableModel = new DefaultTableModel(productColumns, 0);
        JTable productTable = new JTable(productTableModel);
        styleTable(productTable);

        String[] orderColumns = {"ID Παραγγελίας", "Προϊόν/Ποσό", "Κατάσταση"};
        producerOrderTableModel = new DefaultTableModel(orderColumns, 0);
        JTable orderTable = new JTable(producerOrderTableModel);
        styleTable(orderTable);

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        tablesPanel.add(createTitledPanel("Διαθέσιμα Προϊόντα", new JScrollPane(productTable)));
        tablesPanel.add(createTitledPanel("Εκκρεμείς Παραγγελίες Προς Προετοιμασία", new JScrollPane(orderTable)));
        panel.add(tablesPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        JPanel formPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Διαχείριση Προϊόντος"));

        JTextField nameField = new JTextField("Φρέσκα Κρεμμύδια");
        JTextField quantityField = new JTextField("80");
        JTextField priceField = new JTextField("1.80 €");
        JTextField rulesField = new JTextField("1-20: 1.5€");

        // Smart Formatting για το πεδίο της τιμής
        priceField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent actionEvent) {
                priceField.setText(priceField.getText().replace("€", "").trim());
            }
            @Override public void focusLost(java.awt.event.FocusEvent actionEvent) {
                String text = priceField.getText().replace("€", "").replace(",", ".").trim();
                if (!text.isEmpty()) {
                    try { priceField.setText(String.format(java.util.Locale.US, "%.2f €", Double.parseDouble(text))); }
                    catch (NumberFormatException ex) { priceField.setText(text + " €"); }
                }
            }
        });

        JButton saveBtn = createStyledButton("Προσθήκη", new Color(33, 150, 243));
        JButton editBtn = createStyledButton("Επεξεργασία", new Color(255, 152, 0));
        JButton deleteBtn = createStyledButton("Διαγραφή", new Color(244, 67, 54));

        formPanel.add(new JLabel("Όνομα:")); formPanel.add(nameField);
        formPanel.add(new JLabel("Ποσότητα:")); formPanel.add(quantityField);
        formPanel.add(new JLabel("Τιμή μονάδος:")); formPanel.add(priceField);
        formPanel.add(new JLabel("Κανόνες:")); formPanel.add(rulesField);

        JPanel productActionPanel = new JPanel(new GridLayout(1, 3, 5, 5));
        productActionPanel.add(saveBtn); productActionPanel.add(editBtn); productActionPanel.add(deleteBtn);
        formPanel.add(productActionPanel);

        JPanel orderActionPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        JButton acceptOrderBtn = createStyledButton("Αποδοχή & Ετοιμασία Παραγγελίας", new Color(76, 175, 80));
        JButton cancelOrderBtn = createStyledButton("Ακύρωση Παραγγελίας", new Color(244, 67, 54));
        orderActionPanel.add(acceptOrderBtn); orderActionPanel.add(cancelOrderBtn);

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(orderActionPanel, BorderLayout.SOUTH);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Auto-fill πεδίων όταν επιλέγεται προϊόν
        productTable.getSelectionModel().addListSelectionListener(listSelectionEvent -> {
            if (!listSelectionEvent.getValueIsAdjusting() && productTable.getSelectedRow() != -1) {
                int selectedRow = productTable.getSelectedRow();
                nameField.setText(productTableModel.getValueAt(selectedRow, 1).toString());
                quantityField.setText(productTableModel.getValueAt(selectedRow, 2).toString());
                priceField.setText(productTableModel.getValueAt(selectedRow, 3).toString());
                rulesField.setText(productTableModel.getValueAt(selectedRow, 4).toString());
            }
        });

        saveBtn.addActionListener(actionEvent -> {
            try {
                int parsedQty = Integer.parseInt(quantityField.getText().trim());
                double parsedPrice = Double.parseDouble(priceField.getText().replace("€", "").replace(",", ".").trim());
                Product newProduct = new Product("P" + (dbManager.readProducts().size() + 1), nameField.getText(), parsedQty, parsedPrice, rulesField.getText(), true, 4.5, "pickup", 5.0);
                if (dbManager.validateProductDetails(newProduct)) {
                    dbManager.saveProduct(newProduct); refreshAllTables();
                    JOptionPane.showMessageDialog(this, "Το προϊόν προστέθηκε!", "Επιτυχία", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Παρακαλώ εισάγετε έγκυρους αριθμούς.", "Σφάλμα Καταχώρησης", JOptionPane.ERROR_MESSAGE); }
        });

        editBtn.addActionListener(actionEvent -> {
            int row = productTable.getSelectedRow();
            if (row == -1) return;
            try {
                String productId = (String) productTableModel.getValueAt(row, 0);
                int updatedQty = Integer.parseInt(quantityField.getText().trim());
                double updatedPrice = Double.parseDouble(priceField.getText().replace("€", "").replace(",", ".").trim());
                List<Product> allProducts = dbManager.readProducts();
                for (int i = 0; i < allProducts.size(); i++) {
                    if (allProducts.get(i).getProductId().equals(productId)) {
                        allProducts.set(i, new Product(productId, nameField.getText(), updatedQty, updatedPrice, rulesField.getText(), true, allProducts.get(i).getProducerRating(), "pickup", 5.0));
                        break;
                    }
                }
                refreshAllTables(); JOptionPane.showMessageDialog(this, "Το προϊόν τροποποιήθηκε!", "Επιτυχία", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Έγκυροι αριθμοί μόνο.", "Σφάλμα Καταχώρησης", JOptionPane.ERROR_MESSAGE); }
        });

        deleteBtn.addActionListener(actionEvent -> {
            int row = productTable.getSelectedRow();
            if (row == -1) return;
            String productId = (String) productTableModel.getValueAt(row, 0);
            dbManager.readProducts().removeIf(product -> product.getProductId().equals(productId));
            refreshAllTables();
        });

        acceptOrderBtn.addActionListener(actionEvent -> {
            int row = orderTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Επιλέξτε παραγγελία!"); return; }
            int orderId = (int) producerOrderTableModel.getValueAt(row, 0);
            for (Order order : dbManager.queryOrders()) { if (order.getOrderId() == orderId) { order.setStatus("Έτοιμη για Παραλαβή"); break; } }
            dbManager.reduceQuantity(); refreshAllTables();
            JOptionPane.showMessageDialog(this, "[OrderUpdateScreen]\nΗ παραγγελία ετοιμάστηκε! Ενημερώθηκε ο Διανομέας.", "Επιτυχία", JOptionPane.INFORMATION_MESSAGE);
        });

        cancelOrderBtn.addActionListener(actionEvent -> {
            int row = orderTable.getSelectedRow();
            if (row == -1) return;
            int orderId = (int) producerOrderTableModel.getValueAt(row, 0);
            for (Order order : dbManager.queryOrders()) { if (order.getOrderId() == orderId) { order.setStatus("Ακυρώθηκε"); break; } }
            refreshAllTables();
        });
        return panel;
    }

    //ΠΕΛΑΤΗΣ
    private JPanel createCustomerPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JPanel topCustomerBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton viewCartBtn = createStyledButton("🛒 Καλάθι (0)", new Color(255, 152, 0));
        viewCartBtn.setPreferredSize(new Dimension(150, 40));
        topCustomerBar.add(viewCartBtn);
        mainPanel.add(topCustomerBar, BorderLayout.NORTH);

        //ΚΑΤΑΛΟΓΟΣ ΠΡΟΪΟΝΤΩΝ
        JPanel catalogPanel = new JPanel(new BorderLayout(10, 10));
        catalogPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), "Διαθέσιμος Κατάλογος Προϊόντων", 0, 0, new Font("Segoe UI", Font.BOLD, 14)));

        String[] catalogColumns = {"ID", "Προϊόν", "Διαθέσιμο Απόθεμα", "Τιμή μονάδος (€)"};
        DefaultTableModel catalogModel = new DefaultTableModel(catalogColumns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable catalogTable = new JTable(catalogModel);
        styleTable(catalogTable);

        for (Product product : dbManager.readProducts()) {
            catalogModel.addRow(new Object[]{product.getProductId(), product.getProductName(), product.getQuantity(), String.format(java.util.Locale.US, "%.2f €", product.getPrice())});
        }
        catalogPanel.add(new JScrollPane(catalogTable), BorderLayout.CENTER);

        JPanel addToCartPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        addToCartPanel.add(new JLabel("Επιλογή Ποσότητας:"));
        JTextField quantityField = new JTextField("1", 5);
        addToCartPanel.add(quantityField);
        JButton addToCartBtn = createStyledButton("Προσθήκη", new Color(33, 150, 243));
        addToCartPanel.add(addToCartBtn);
        JButton refreshCatalogBtn = createStyledButton("Ανανέωση", new Color(96, 125, 139));
        addToCartPanel.add(refreshCatalogBtn);
        catalogPanel.add(addToCartPanel, BorderLayout.SOUTH);

        refreshCatalogBtn.addActionListener(actionEvent -> {
            catalogModel.setRowCount(0);
            for (Product product : dbManager.readProducts()) {
                catalogModel.addRow(new Object[]{product.getProductId(), product.getProductName(), product.getQuantity(), String.format(java.util.Locale.US, "%.2f €", product.getPrice())});
            }
            JOptionPane.showMessageDialog(this, "Ο κατάλογος ανανεώθηκε με τα τελευταία δεδομένα!", "Ενημέρωση", JOptionPane.INFORMATION_MESSAGE);
        });

        mainPanel.add(catalogPanel, BorderLayout.CENTER);

        JPanel cartPanel = new JPanel(new BorderLayout(10, 10));
        cartPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        DefaultListModel<String> cartListModel = new DefaultListModel<>();
        JList<String> cartList = new JList<>(cartListModel);
        cartList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cartPanel.add(new JScrollPane(cartList), BorderLayout.CENTER);

        JPanel checkoutPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        JLabel totalLabel = new JLabel("Σύνολο: 0.00€ ", SwingConstants.RIGHT);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton checkoutBtn = createStyledButton("Ολοκλήρωση Αγοράς", new Color(76, 175, 80));
        JButton makeGroupBtn = createStyledButton("Δήλωση ως Ομαδική Παραγγελία", new Color(0, 150, 136));

        checkoutPanel.add(totalLabel);
        checkoutPanel.add(checkoutBtn);
        checkoutPanel.add(makeGroupBtn);
        cartPanel.add(checkoutPanel, BorderLayout.SOUTH);

        JDialog cartDialog = new JDialog(this, "Το Καλάθι Μου", true);
        cartDialog.setSize(450, 500);
        cartDialog.setLocationRelativeTo(this);
        cartDialog.add(cartPanel);

        viewCartBtn.addActionListener(e -> {
            cartDialog.setLocationRelativeTo(this);
            cartDialog.setVisible(true);
        });

        JPanel bottomContainer = new JPanel(new BorderLayout(10, 10));
        JPanel specialActionsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        specialActionsPanel.setBorder(BorderFactory.createTitledBorder("Ειδικές Λειτουργίες Συμφωνιών & Ροών Πλατφόρμας"));

        JButton searchBtn = createStyledButton("Σύνθετα Φίλτρα", new Color(33, 150, 243));
        JButton recurringBtn = createStyledButton("Νέα Συνδρομή", new Color(156, 39, 176));
        JButton specialRequestBtn = createStyledButton("Ειδικό Αίτημα", new Color(255, 152, 0));
        JButton groupBuyBtn = createStyledButton("Ομαδική Αγορά", new Color(0, 150, 136));

        specialActionsPanel.add(searchBtn); specialActionsPanel.add(recurringBtn);
        specialActionsPanel.add(specialRequestBtn); specialActionsPanel.add(groupBuyBtn);
        bottomContainer.add(specialActionsPanel, BorderLayout.NORTH);

        customerLogArea = new JTextArea(4, 50);
        customerLogArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        customerLogArea.setEditable(false);
        customerLogArea.setBackground(new Color(250, 250, 250));
        bottomContainer.add(createTitledPanel("Καταγραφή Ειδικών Ροών & Αποτελεσμάτων", new JScrollPane(customerLogArea)), BorderLayout.SOUTH);
        mainPanel.add(bottomContainer, BorderLayout.SOUTH);

        addToCartBtn.addActionListener(actionEvent -> {
            int selectedRow = catalogTable.getSelectedRow();
            if (selectedRow == -1) { JOptionPane.showMessageDialog(this, "Επιλέξτε ένα προϊόν!"); return; }
            String productId = (String) catalogModel.getValueAt(selectedRow, 0);
            Product selectedProduct = null;
            for (Product product : dbManager.readProducts()) { if (product.getProductId().equals(productId)) { selectedProduct = product; break; } }
            if (selectedProduct != null) {
                try {
                    int requestedQuantity = Integer.parseInt(quantityField.getText());
                    if (requestedQuantity <= 0 || requestedQuantity > selectedProduct.getQuantity()) {
                        JOptionPane.showMessageDialog(this, "Μη διαθέσιμη ποσότητα!"); return;
                    }
                    cartProductList.add(selectedProduct);
                    cartQuantities.add(requestedQuantity);
                    double itemTotal = requestedQuantity * selectedProduct.getPrice();
                    cartTotal += itemTotal;
                    cartListModel.addElement("" + requestedQuantity + "x " + selectedProduct.getProductName() + " (" + String.format(java.util.Locale.US, "%.2f €", itemTotal) + ")");
                    totalLabel.setText("Σύνολο: " + String.format(java.util.Locale.US, "%.2f € ", cartTotal));

                    viewCartBtn.setText("🛒 Καλάθι (" + cartProductList.size() + ")");
                } catch (NumberFormatException exception) { JOptionPane.showMessageDialog(this, "Εισάγετε έγκυρη ποσότητα."); }
            }
        });

        checkoutBtn.addActionListener(actionEvent -> {
            if (cartProductList.isEmpty()) {
                JOptionPane.showMessageDialog(cartDialog, "Το καλάθι είναι άδειο!");
                return;
            }
            for (int i = 0; i < cartProductList.size(); i++) {
                Product p = cartProductList.get(i);
                int qtyToReduce = cartQuantities.get(i);
                p.setQuantity(p.getQuantity() - qtyToReduce);
            }

            String finalDescription = "Καλάθι: " + cartProductList.size() + " προϊόντα";
            Order newOrder = new Order(8000 + dbManager.queryOrders().size(), 1, finalDescription, cartTotal);
            dbManager.addOrder(newOrder);

            cartProductList.clear();
            cartQuantities.clear();
            cartListModel.clear();
            cartTotal = 0.0;
            totalLabel.setText("Σύνολο: 0.00€ ");
            viewCartBtn.setText("🛒 Καλάθι (0)"); // Μηδενισμός
            refreshAllTables();

            cartDialog.dispose(); // Κλείνουμε το παράθυρο του καλαθιού
            JOptionPane.showMessageDialog(this, "Η παραγγελία σας καταχωρήθηκε και το απόθεμα ενημερώθηκε!", "Επιτυχία", JOptionPane.INFORMATION_MESSAGE);
        });

        makeGroupBtn.addActionListener(actionEvent -> {
            if (cartProductList.isEmpty()) {
                JOptionPane.showMessageDialog(cartDialog, "Το καλάθι είναι άδειο!", "Προσοχή", JOptionPane.WARNING_MESSAGE);
                return;
            }

            for (int i = 0; i < cartProductList.size(); i++) {
                Product p = cartProductList.get(i);
                p.setQuantity(p.getQuantity() - cartQuantities.get(i));
            }

            StringBuilder descBuilder = new StringBuilder();
            for (int i = 0; i < cartProductList.size(); i++) {
                descBuilder.append(cartQuantities.get(i)).append("x ").append(cartProductList.get(i).getProductName()).append(" ");
            }

            String newId = "GP-" + (9500 + sharedGroupPurchases.size());
            String cartContents = descBuilder.toString().trim() + " (Αξίας: " + String.format(java.util.Locale.US, "%.2f", cartTotal) + "€)";

            GroupPurchase newGroup = new GroupPurchase(newId, cartContents, 2.0, 1.0, "Πάτρα");
            sharedGroupPurchases.add(newGroup);

            cartProductList.clear();
            cartQuantities.clear();
            cartListModel.clear();
            cartTotal = 0.0;
            totalLabel.setText("Σύνολο: 0.00€ ");
            viewCartBtn.setText("🛒 Καλάθι (0)"); // Μηδενισμός
            refreshAllTables();

            cartDialog.dispose(); // Κλείνουμε το παράθυρο του καλαθιού
            customerLogArea.append("\nΝέα Ομαδική #" + newId + " δημιουργήθηκε.");
            JOptionPane.showMessageDialog(this, "Η παραγγελία δηλώθηκε ως Ομαδική!\nΠεριμένουμε έναν ακόμα συν-αγοραστή.", "Επιτυχία", JOptionPane.INFORMATION_MESSAGE);
        });

        searchBtn.addActionListener(actionEvent -> {
            JDialog dialog = new JDialog(this, "Σύνθετη Αναζήτηση & Φίλτρα", true);
            dialog.setSize(400, 220); dialog.setLocationRelativeTo(this);
            JPanel form = new JPanel(new GridLayout(3, 2, 10, 10)); form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            form.add(new JLabel("Λέξη-Κλειδί:")); JTextField searchKeywordField = new JTextField(""); form.add(searchKeywordField);
            form.add(new JLabel("Μέγιστη Τιμή (€):")); JTextField maxPriceField = new JTextField(""); form.add(maxPriceField);
            JButton doSearchBtn = createStyledButton("Εφαρμογή Φίλτρων", new Color(33, 150, 243)); form.add(new JLabel("")); form.add(doSearchBtn);
            dialog.add(form);
            doSearchBtn.addActionListener(submitEvent -> {
                String keyword = searchKeywordField.getText().trim();
                String maxPriceStr = maxPriceField.getText().trim();
                double maxPrice = maxPriceStr.isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxPriceStr);
                catalogModel.setRowCount(0);
                for (Product product : dbManager.readProducts()) {
                    boolean matchesKeyword = product.getProductName().toLowerCase().contains(keyword.toLowerCase()) || keyword.isEmpty();
                    boolean matchesPrice = product.getPrice() <= maxPrice;
                    if (matchesKeyword && matchesPrice) {
                        catalogModel.addRow(new Object[]{product.getProductId(), product.getProductName(), product.getQuantity(), String.format(java.util.Locale.US, "%.2f €", product.getPrice())});
                    }
                }
                dialog.dispose();
            });
            dialog.setVisible(true);
        });

        recurringBtn.addActionListener(actionEvent -> {
            JDialog dialog = new JDialog(this, "Προγραμματισμός Συνδρομής", true);
            dialog.setSize(400, 350);
            dialog.setLocationRelativeTo(this);
            JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
            form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            JComboBox<String> productComboBox = new JComboBox<>();
            for(Product p : dbManager.readProducts()) productComboBox.addItem(p.getProductName());

            JTextField subQtyField = new JTextField("5");
            JComboBox<String> freqBox = new JComboBox<>(new String[]{"Εβδομαδιαία", "Μηνιαία"});
            JComboBox<String> dayBox = new JComboBox<>(new String[]{"Δευτέρα", "Τρίτη", "Τετάρτη", "Πέμπτη", "Παρασκευή", "Σάββατο", "Κυριακή"});

            freqBox.addItemListener(e -> {
                dayBox.removeAllItems();
                if (freqBox.getSelectedItem().equals("Εβδομαδιαία")) {
                    String[] days = {"Δευτέρα", "Τρίτη", "Τετάρτη", "Πέμπτη", "Παρασκευή", "Σάββατο", "Κυριακή"};
                    for (String d : days) dayBox.addItem(d);
                } else {
                    for (int i = 1; i <= 31; i++) dayBox.addItem(String.valueOf(i));
                }
            });

            form.add(new JLabel("Προϊόν:")); form.add(productComboBox);
            form.add(new JLabel("Ποσότητα:")); form.add(subQtyField);
            form.add(new JLabel("Συχνότητα:")); form.add(freqBox);
            form.add(new JLabel("Ημέρα/Ημερομηνία:")); form.add(dayBox);

            JButton saveBtn = createStyledButton("Έναρξη Συνδρομής", new Color(156, 39, 176));
            form.add(new JLabel("")); form.add(saveBtn);
            dialog.add(form);
            saveBtn.addActionListener(e -> {
                try {
                    String pName = (String) productComboBox.getSelectedItem();
                    int qty = Integer.parseInt(subQtyField.getText());
                    String frequency = (String) freqBox.getSelectedItem();
                    String day = (String) dayBox.getSelectedItem();
                    Product selectedProduct = null;
                    for(Product p : dbManager.readProducts()) {
                        if(p.getProductName().equals(pName)) { selectedProduct = p; break; }
                    }
                    if (selectedProduct != null && selectedProduct.getQuantity() >= qty) {
                        selectedProduct.setQuantity(selectedProduct.getQuantity() - qty);
                        String orderDescription = "ΣΥΝΔΡΟΜΗ: " + pName + " | Συχνότητα: " + frequency + " (" + day + ") | Ποσότητα: " + qty;
                        Order newSubscriptionOrder = new Order(8000 + dbManager.queryOrders().size(), 1, orderDescription, qty * selectedProduct.getPrice());
                        dbManager.addOrder(newSubscriptionOrder);
                        refreshAllTables();
                        customerLogArea.append("\n[UC3] Η συνδρομή ενεργοποιήθηκε! Παράδοση: " + frequency + " (" + day + ").");
                        JOptionPane.showMessageDialog(dialog, "Η συνδρομή προγραμματίστηκε επιτυχώς!");
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Ανεπαρκές απόθεμα για τη συνδρομή!", "Σφάλμα", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Παρακαλώ εισάγετε έγκυρο αριθμό ποσότητας.");
                }
            });
            dialog.setVisible(true);
        });

        specialRequestBtn.addActionListener(actionEvent -> {
            JDialog dialog = new JDialog(this, "Δημιουργία Ειδικού Αιτήματος", true);
            dialog.setSize(450, 200); dialog.setLocationRelativeTo(this);
            JPanel form = new JPanel(new GridLayout(3, 2, 10, 10)); form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            form.add(new JLabel("Επιλογή Προϊόντος:")); JComboBox<String> productComboBox = new JComboBox<>();
            for(Product product : dbManager.readProducts()) productComboBox.addItem(product.getProductName());
            form.add(productComboBox); form.add(new JLabel("Ποσότητα:")); JTextField requestQuantityField = new JTextField("100"); form.add(requestQuantityField);
            JButton sendBtn = createStyledButton("Αποστολή Αιτήματος", new Color(255, 152, 0)); form.add(new JLabel("")); form.add(sendBtn);
            dialog.add(form);

            sendBtn.addActionListener(submitEvent -> {
                dialog.dispose();
                int requestedQuantity = Integer.parseInt(requestQuantityField.getText());
                String selectedProductName = (String) productComboBox.getSelectedItem();
                String[] options = {"Αποδοχή Προσφοράς Α (1.10€/τεμ)", "Αποδοχή Προσφοράς Β (1.25€/τεμ)", "Ακύρωση"};
                int userChoice = JOptionPane.showOptionDialog(this, "Λήφθηκαν προσφορές για " + requestedQuantity + "x " + selectedProductName + ". Τι επιλέγετε;", "Επιλογή", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                if (userChoice == 0 || userChoice == 1) {
                    double finalPrice = requestedQuantity * (userChoice == 0 ? 1.10 : 1.25);
                    Order newOrder = new Order(7000 + dbManager.queryOrders().size(), 1, "Χονδρική: " + selectedProductName, finalPrice);
                    dbManager.addOrder(newOrder); refreshAllTables();
                    customerLogArea.append("\n[System] Αποδοχή προσφοράς χονδρικής για " + selectedProductName + ".\n");
                }
            });
            dialog.setVisible(true);
        });

        groupBuyBtn.addActionListener(actionEvent -> {
            JDialog dialog = new JDialog(this, "Διαθέσιμες Ομαδικές Παραγγελίες", true);
            dialog.setSize(650, 350);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout(10, 10));

            JPanel mainDialogPanel = new JPanel(new BorderLayout(10, 10));
            mainDialogPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            String[] groupCols = {"ID", "Περιεχόμενα", "Συμμετοχές", "Τοποθεσία"};
            DefaultTableModel groupTableModel = new DefaultTableModel(groupCols, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            JTable groupTable = new JTable(groupTableModel);
            styleTable(groupTable);

            for (GroupPurchase gp : sharedGroupPurchases) {
                if (gp.getCurrentQuantity() < gp.getRequiredQuantity()) {
                    String participations = (int)gp.getCurrentQuantity() + " / " + (int)gp.getRequiredQuantity();
                    groupTableModel.addRow(new Object[]{gp.getId(), gp.getProductName(), participations, gp.getLocation()});
                }
            }

            mainDialogPanel.add(new JScrollPane(groupTable), BorderLayout.CENTER);
            JButton joinGroupBtn = createStyledButton("Δήλωση Συμμετοχής", new Color(0, 150, 136));
            mainDialogPanel.add(joinGroupBtn, BorderLayout.SOUTH);
            dialog.add(mainDialogPanel, BorderLayout.CENTER);
            joinGroupBtn.addActionListener(submitEvent -> {
                int selectedRow = groupTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(dialog, "Παρακαλώ επιλέξτε μια ομαδική από τον πίνακα!", "Προσοχή", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String gId = (String) groupTableModel.getValueAt(selectedRow, 0);
                GroupPurchase targetGroup = null;
                for (GroupPurchase gp : sharedGroupPurchases) {
                    if (gp.getId().equals(gId)) { targetGroup = gp; break; }
                }
                if (targetGroup != null) {
                    targetGroup.setCurrentQuantity(targetGroup.getCurrentQuantity() + 1);
                    if (targetGroup.getCurrentQuantity() >= targetGroup.getRequiredQuantity()) {
                        String bulkDesc = "ΟΜΑΔΙΚΗ ΠΑΡΑΓΓΕΛΙΑ " + targetGroup.getProductName();
                        double orderPrice = 0.0;
                        try {
                            String desc = targetGroup.getProductName();
                            int start = desc.indexOf("Αξίας: ") + 7;
                            int end = desc.indexOf("€");
                            orderPrice = Double.parseDouble(desc.substring(start, end).replace(",", "."));
                        } catch (Exception ignored) {}
                        int finalOrderId = 9000 + dbManager.queryOrders().size();
                        Order bulkOrder = new Order(finalOrderId, 1, bulkDesc, orderPrice);
                        dbManager.addOrder(bulkOrder);
                        refreshAllTables();
                        customerLogArea.append("\nΗ Ομαδική #" + targetGroup.getId() + " συμπληρώθηκε και στάλθηκε στον Παραγωγό!");
                        JOptionPane.showMessageDialog(dialog, "Συμμετοχή επιτυχής!\nΗ ομαδική συμπληρώθηκε και στάλθηκε στον Παραγωγό.", "Επιτυχία", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Συμμετοχή επιτυχής! Εκκρεμεί ακόμα για ολοκλήρωση από επόμενο άτομο.");
                    }
                    dialog.dispose();
                }
            });
            dialog.setVisible(true);
        });

        return mainPanel;
    }

    //ΔΙΑΝΟΜΕΑΣ
    class DeliveryMapPanel extends JPanel {
        private String currentStatus = "";
        public void updateMap(String status) {
            this.currentStatus = status;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.setColor(new Color(245, 243, 238));
            g2d.fillRect(0, 0, getWidth(), getHeight());

            g2d.setColor(new Color(170, 211, 223));
            int[] seaX = {0, 300, 250, 150, 0};
            int[] seaY = {0, 0, getHeight()/2, getHeight(), getHeight()};
            g2d.fillPolygon(seaX, seaY, 5);

            g2d.setColor(new Color(200, 225, 180));
            g2d.fillOval(350, 40, 150, 90);
            g2d.fillRoundRect(180, getHeight() - 70, 120, 50, 20, 20);

            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(4));
            for(int i = 250; i <= 500; i += 30) { g2d.drawLine(i, 20, i - 120, getHeight() - 20); }
            for(int i = 50; i <= getHeight() - 50; i += 40) { g2d.drawLine(150, i, 600, i + 50); }

            g2d.setColor(new Color(253, 216, 105));
            g2d.setStroke(new BasicStroke(7));
            g2d.drawPolyline(new int[]{getWidth() - 20, getWidth() - 200, getWidth() - 350, 450}, new int[]{20, getHeight()/3, 2*getHeight()/3, getHeight()}, 4);

            g2d.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2d.setColor(new Color(80, 120, 150)); g2d.drawString("Νέο Λιμάνι", 50, getHeight() - 40);
            g2d.setColor(new Color(100, 130, 80)); g2d.drawString("Δασύλλιο", 380, 90);
            g2d.setColor(new Color(120, 120, 120)); g2d.drawString("Περιμετρική Οδός", getWidth() - 220, getHeight() / 2);

            int startX = getWidth() - 150, startY = getHeight() - 60;
            int endX = 280, endY = 80;

            g2d.setColor(new Color(33, 150, 243));
            g2d.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{12}, 0));
            g2d.drawLine(startX, startY, endX, endY);

            g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
            g2d.drawString("🧑‍🌾", startX - 15, startY + 10); g2d.drawString("🏠", endX - 15, endY + 10);

            g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2d.setColor(Color.DARK_GRAY);
            g2d.drawString("Αγρόκτημα", startX - 25, startY + 28); g2d.drawString("Πελάτης", endX - 20, endY + 28);

            int pinX = -100, pinY = -100;
            if ("Έτοιμη για Παραλαβή".equals(currentStatus)) { pinX = startX; pinY = startY; }
            else if ("Προς Παράδοση".equals(currentStatus)) { pinX = startX + (endX - startX) / 2; pinY = startY + (endY - startY) / 2; }
            else if ("Ολοκληρώθηκε".equals(currentStatus)) { pinX = endX; pinY = endY; }

            if (pinX != -100) {
                g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36)); g2d.drawString("📍", pinX - 18, pinY);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2d.getFontMetrics(); int textW = fm.stringWidth(currentStatus);
                g2d.setColor(new Color(255, 255, 255, 220)); g2d.fillRoundRect(pinX - textW/2 - 5, pinY - 40, textW + 10, 20, 10, 10);
                g2d.setColor(new Color(233, 30, 99)); g2d.drawString(currentStatus, pinX - textW/2, pinY - 26);
            } else {
                g2d.setFont(new Font("Segoe UI", Font.ITALIC, 14)); g2d.setColor(new Color(120, 120, 120));
                g2d.drawString("Επιλέξτε μια παραγγελία για Live Tracking στον χάρτη.", getWidth()/2 - 180, 30);
            }
        }
    }

    private JPanel createCourierPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        DeliveryMapPanel mapPanel = new DeliveryMapPanel();
        mapPanel.setPreferredSize(new Dimension(1000, 250));
        mainPanel.add(createTitledPanel("Live Tracking: Χάρτης Παρακολούθησης Πάτρας", mapPanel), BorderLayout.NORTH);
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        JPanel availablePanel = new JPanel(new BorderLayout(10, 10));
        String[] cols = {"ID", "Παραγγελία", "Κατάσταση"};
        availableDeliveriesModel = new DefaultTableModel(cols, 0);
        JTable availableTable = new JTable(availableDeliveriesModel);
        styleTable(availableTable);
        availablePanel.add(createTitledPanel("Σταθμός Φόρτωσης (Έτοιμα)", new JScrollPane(availableTable)), BorderLayout.CENTER);
        JButton routeBtn = createStyledButton("Ανάληψη Δρομολογίου", new Color(33, 150, 243));
        availablePanel.add(routeBtn, BorderLayout.SOUTH);
        JPanel activeRoutePanel = new JPanel(new BorderLayout(10, 10));
        activeRouteModel = new DefaultTableModel(cols, 0);
        JTable routeTable = new JTable(activeRouteModel);
        styleTable(routeTable);
        activeRoutePanel.add(createTitledPanel("Ενεργό Δρομολόγιο", new JScrollPane(routeTable)), BorderLayout.CENTER);
        JButton qrBtn = createStyledButton("Σκανάρισμα QR & Παράδοση", new Color(76, 175, 80));
        activeRoutePanel.add(qrBtn, BorderLayout.SOUTH);
        tablesPanel.add(availablePanel);
        tablesPanel.add(activeRoutePanel);
        mainPanel.add(tablesPanel, BorderLayout.CENTER);

        availableTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && availableTable.getSelectedRow() != -1) {
                routeTable.clearSelection(); mapPanel.updateMap("Έτοιμη για Παραλαβή");
            }
        });

        routeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && routeTable.getSelectedRow() != -1) {
                availableTable.clearSelection(); mapPanel.updateMap("Προς Παράδοση");
            }
        });

        routeBtn.addActionListener(actionEvent -> {
            int selectedRow = availableTable.getSelectedRow();
            if (selectedRow == -1) { JOptionPane.showMessageDialog(this, "Επιλέξτε μια παραγγελία!"); return; }
            int orderId = (int) availableDeliveriesModel.getValueAt(selectedRow, 0);
            for (Order order : dbManager.queryOrders()) {
                if (order.getOrderId() == orderId) { order.setStatus("Προς Παράδοση"); break; }
            }
            refreshAllTables();
            mapPanel.updateMap("Προς Παράδοση");
            JOptionPane.showMessageDialog(this, "Το δέμα φορτώθηκε στο όχημα!\nΗ πινέζα μετακινήθηκε στον χάρτη.", "Ανάληψη Επιτυχής", JOptionPane.INFORMATION_MESSAGE);
        });

        qrBtn.addActionListener(actionEvent -> {
            int selectedRow = routeTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Επιλέξτε μια παραγγελία από το Όχημα!", "Προσοχή", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int orderId = (int) activeRouteModel.getValueAt(selectedRow, 0);
            JDialog qrDialog = new JDialog(this, "Σάρωση QR Code Πελάτη", true);
            qrDialog.setSize(350, 420);
            qrDialog.setLocationRelativeTo(this);
            qrDialog.setLayout(new BorderLayout(10, 10));
            qrDialog.getContentPane().setBackground(Color.WHITE);
            JLabel titleLabel = new JLabel("Παρακαλώ σκανάρετε το QR του πελάτη:", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
            qrDialog.add(titleLabel, BorderLayout.NORTH);

            String qrData = "ORDER-" + orderId;
            java.awt.image.BufferedImage qrImage = generateMockQRCode(qrData);
            JLabel qrLabel = new JLabel(new ImageIcon(qrImage), SwingConstants.CENTER);
            qrDialog.add(qrLabel, BorderLayout.CENTER);
            JButton confirmScanBtn = createStyledButton("Επιβεβαίωση Σάρωσης", new Color(76, 175, 80));
            confirmScanBtn.setPreferredSize(new Dimension(200, 45));

            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
            bottomPanel.setBackground(Color.WHITE);
            bottomPanel.add(confirmScanBtn, BorderLayout.CENTER);
            qrDialog.add(bottomPanel, BorderLayout.SOUTH);

            confirmScanBtn.addActionListener(e -> {
                qrDialog.dispose();
                for (Order order : dbManager.queryOrders()) {
                    if (order.getOrderId() == orderId) { order.setStatus("Ολοκληρώθηκε"); break; }
                }
                dbManager.checkQRCode("VALID_QR");
                refreshAllTables();
                mapPanel.updateMap("Ολοκληρώθηκε");
                JOptionPane.showMessageDialog(this, "Επιτυχής Ταυτοποίηση QR Code (ID: " + orderId + ")!\nΗ παραγγελία παραδόθηκε και στάλθηκε στον Διαχειριστή.", "Παράδοση Επιτυχής", JOptionPane.INFORMATION_MESSAGE);
            });
            qrDialog.setVisible(true);
        });
        return mainPanel;
    }

    //ΔΙΑΧΕΙΡΙΣΤΗΣ
    private JPanel createAdminPanel() {
        JPanel mainAdminPanel = new JPanel(new GridLayout(2, 1, 15, 15));
        mainAdminPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        String[] settlementColumns = {"ID Παραγγελίας", "Περιγραφή", "Συνολικό Ποσό", "Κατάσταση"};
        settlementTableModel = new DefaultTableModel(settlementColumns, 0);
        JTable settlementTable = new JTable(settlementTableModel);
        styleTable(settlementTable);
        JPanel settlementPanel = createTitledPanel("Εκκαθαρίσεις Πληρωμών", new JScrollPane(settlementTable));
        JButton executeSettlementBtn = createStyledButton("Εκτέλεση Εκκαθάρισης", new Color(255, 87, 34));
        settlementPanel.add(executeSettlementBtn, BorderLayout.SOUTH);
        mainAdminPanel.add(settlementPanel);
        executeSettlementBtn.addActionListener(actionEvent -> {
            int row = settlementTable.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Επιλέξτε παραγγελία!"); return; }
            int oId = (int) settlementTableModel.getValueAt(row, 0);
            for (Order order : dbManager.queryOrders()) {
                if (order.getOrderId() == oId) {
                    order.setStatus("Εκκαθαρίστηκε");
                    double total = order.getPrice();
                    refreshAllTables();
                    JOptionPane.showMessageDialog(this, "Εκκαθάριση Επιτυχής!\nΣυνολικό Ποσό: €" + total + "\nΠρομήθεια (10%): €" + (total*0.10) + "\nΚαθαρό Παραγωγού: €" + (total*0.90), "Αναφορά", JOptionPane.INFORMATION_MESSAGE);
                    break;
                }
            }
        });

        String[] refundColumns = {"ID Αιτήματος", "Παραγγελία", "Ποσό", "Κατάσταση"};
        refundTableModel = new DefaultTableModel(refundColumns, 0);
        JTable refundTable = new JTable(refundTableModel);
        styleTable(refundTable);
        JPanel refundPanel = createTitledPanel("Διαχείριση Καταγγελιών", new JScrollPane(refundTable));
        JPanel refundActionsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        JButton approveRefundBtn = createStyledButton("Έγκριση", new Color(76, 175, 80));
        JButton rejectRefundBtn = createStyledButton("Απόρριψη", new Color(244, 67, 54));
        refundActionsPanel.add(approveRefundBtn); refundActionsPanel.add(rejectRefundBtn);
        refundPanel.add(refundActionsPanel, BorderLayout.SOUTH);
        mainAdminPanel.add(refundPanel);
        approveRefundBtn.addActionListener(actionEvent -> {
            int r = refundTable.getSelectedRow();
            if (r != -1) { dbManager.updateRefundStatus((int)refundTableModel.getValueAt(r,0), RefundStatus.APPROVED); refreshAllTables(); }
        });

        rejectRefundBtn.addActionListener(actionEvent -> {
            int r = refundTable.getSelectedRow();
            if (r != -1) { dbManager.updateRefundStatus((int)refundTableModel.getValueAt(r,0), RefundStatus.REJECTED); refreshAllTables(); }
        });

        return mainAdminPanel;
    }

    // DATA REFRESH LOGIC & OFFLINE QR GENERATOR & HELPERS
    private void refreshProductTable() {
        if (productTableModel == null) return;
        productTableModel.setRowCount(0);
        for (Product product : dbManager.readProducts()) {
            productTableModel.addRow(new Object[]{product.getProductId(), product.getProductName(), product.getQuantity(), String.format(java.util.Locale.US, "%.2f €", product.getPrice()), product.getPricingRules()});
        }
    }

    private void refreshProducerOrderTable() {
        if (producerOrderTableModel == null) return;
        producerOrderTableModel.setRowCount(0);
        for (Order order : dbManager.queryOrders()) {
            if (order.getStatus().equals("Εκκρεμής")) producerOrderTableModel.addRow(new Object[]{order.getOrderId(), order.getProductName(), order.getStatus()});
        }
    }

    private void refreshCourierTables() {
        if (availableDeliveriesModel == null || activeRouteModel == null) return;
        availableDeliveriesModel.setRowCount(0); activeRouteModel.setRowCount(0);
        for (Order order : dbManager.queryOrders()) {
            if (order.getStatus().equals("Έτοιμη για Παραλαβή")) availableDeliveriesModel.addRow(new Object[]{order.getOrderId(), order.getProductName(), order.getStatus()});
            else if (order.getStatus().equals("Προς Παράδοση")) activeRouteModel.addRow(new Object[]{order.getOrderId(), order.getProductName(), "Σε Διαδρομή 🚚"});
        }
    }

    private void refreshSettlementTable() {
        if (settlementTableModel == null) return;
        settlementTableModel.setRowCount(0);
        for (Order order : dbManager.queryOrders()) {
            if (order.getStatus().equals("Ολοκληρώθηκε") || order.getStatus().equals("Εκκαθαρίστηκε")) {
                settlementTableModel.addRow(new Object[]{order.getOrderId(), order.getProductName(), String.format(java.util.Locale.US, "%.2f €", order.getPrice()), order.getStatus()});
            }
        }
    }

    private void refreshRefundTable() {
        if (refundTableModel == null) return;
        refundTableModel.setRowCount(0);
        for (RefundRequest refundRequest : dbManager.getAllRefundRequests()) {
            refundTableModel.addRow(new Object[]{refundRequest.getRefundId(), refundRequest.getOrderId(), refundRequest.getRequestedAmount() + "€", refundRequest.getStatus()});
        }
    }

    private java.awt.image.BufferedImage generateMockQRCode(String data) {
        int size = 180;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE); g.fillRect(0, 0, size, size); g.setColor(Color.BLACK);
        java.util.Random rand = new java.util.Random(data.hashCode());
        int cellSize = 6;
        for (int i = 10; i < size - 10; i += cellSize) {
            for (int j = 10; j < size - 10; j += cellSize) {
                if (rand.nextBoolean()) g.fillRect(i, j, cellSize, cellSize);
            }
        }
        drawQRMarker(g, 10, 10); drawQRMarker(g, size - 46, 10); drawQRMarker(g, 10, size - 46);
        g.dispose(); return image;
    }

    private void drawQRMarker(Graphics2D g, int x, int y) {
        g.setColor(Color.WHITE); g.fillRect(x, y, 36, 36);
        g.setColor(Color.BLACK); g.fillRect(x, y, 36, 36);
        g.setColor(Color.WHITE); g.fillRect(x + 6, y + 6, 24, 24);
        g.setColor(Color.BLACK); g.fillRect(x + 12, y + 12, 12, 12);
    }

    private JPanel createTitledPanel(String title, Component content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY), title, 0, 0, new Font("Segoe UI", Font.BOLD, 14)));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30); table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(187, 222, 251));
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text); button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(backgroundColor); button.setForeground(Color.WHITE); button.setFocusPainted(false); button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); break; }
            }
        } catch (Exception exception) {}
        SwingUtilities.invokeLater(() -> new Gui().setVisible(true));
    }
}