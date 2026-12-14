package com.twigaretails.view;
import com.twigaretails.model.*;

import com.twigaretails.service.ProductService;
import com.twigaretails.service.SalesService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class POSPanel extends JPanel {

    private final ProductService productService;
    private final SalesService salesService;

    private final Map<Long, CartLine> cart = new LinkedHashMap<>();

    private JTextField barcodeField;
    private JTextField searchField;

    private JTable cartTable;
    private DefaultTableModel cartModel;

    private JLabel subtotalLabel;
    private JLabel totalLabel;
    private JLabel itemCountLabel;

    private JButton checkoutButton;

    private final Color NAVY = new Color(20, 33, 51);
    private final Color TEAL = new Color(0, 150, 136);
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color WHITE = Color.WHITE;

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("en-KE")
            );

    public POSPanel() {

        productService = new ProductService();
        salesService = new SalesService();

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);

        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        createTopPanel();
        createCartTable();
        createBottomPanel();
    }

    // ---------------- TOP PANEL ----------------

    private void createTopPanel() {

        JPanel topPanel = new JPanel(new BorderLayout(10, 12));
        topPanel.setOpaque(false);

        JLabel title = new JLabel("POINT OF SALE");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Scan products or search by product name or barcode"
        );

        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        topPanel.add(heading, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        inputPanel.setOpaque(false);

        JPanel barcodePanel = new JPanel(new BorderLayout(5, 5));
        barcodePanel.setOpaque(false);

        barcodePanel.add(
                new JLabel("Barcode Scanner"),
                BorderLayout.NORTH
        );

        barcodeField = new JTextField();
        barcodeField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        barcodeField.setToolTipText(
                "Scan a product barcode and press Enter"
        );

        barcodeField.addActionListener(e -> scanBarcode());

        barcodePanel.add(barcodeField, BorderLayout.CENTER);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setOpaque(false);

        searchPanel.add(
                new JLabel("Search Product"),
                BorderLayout.NORTH
        );

        JPanel searchControls = new JPanel(new BorderLayout(5, 0));
        searchControls.setOpaque(false);

        searchField = new JTextField();

        JButton searchButton = createButton("Search");

        searchButton.addActionListener(e -> searchProduct());
        searchField.addActionListener(e -> searchProduct());

        searchControls.add(searchField, BorderLayout.CENTER);
        searchControls.add(searchButton, BorderLayout.EAST);

        searchPanel.add(searchControls, BorderLayout.CENTER);

        inputPanel.add(barcodePanel);
        inputPanel.add(searchPanel);

        topPanel.add(inputPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
    }

    // ---------------- CART TABLE ----------------

    private void createCartTable() {

        String[] columns = {
            "Product ID",
            "Product",
            "Unit Price",
            "Quantity",
            "Subtotal"
        };

        cartModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(cartModel);

        cartTable.setRowHeight(32);
        cartTable.setFont(new Font("SansSerif", Font.PLAIN, 13));

        cartTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        cartTable.getTableHeader().setBackground(NAVY);
        cartTable.getTableHeader().setForeground(WHITE);

        cartTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        // Hide the internal product ID column.
        cartTable.removeColumn(
                cartTable.getColumnModel().getColumn(0)
        );

        JScrollPane scrollPane = new JScrollPane(cartTable);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Current Shopping Cart"
                )
        );

        add(scrollPane, BorderLayout.CENTER);
    }

    // ---------------- BOTTOM PANEL ----------------

    private void createBottomPanel() {

        JPanel bottomPanel = new JPanel(new BorderLayout(15, 10));
        bottomPanel.setOpaque(false);

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 8)
        );

        controls.setOpaque(false);

        JButton increaseButton = createButton("+ Quantity");
        JButton decreaseButton = createButton("- Quantity");
        JButton removeButton = createButton("Remove Item");
        JButton clearButton = createButton("Clear Cart");

        increaseButton.addActionListener(e -> changeQuantity(1));
        decreaseButton.addActionListener(e -> changeQuantity(-1));
        removeButton.addActionListener(e -> removeSelectedItem());
        clearButton.addActionListener(e -> clearCart());

        controls.add(increaseButton);
        controls.add(decreaseButton);
        controls.add(removeButton);
        controls.add(clearButton);

        bottomPanel.add(controls, BorderLayout.NORTH);

        JPanel summary = new JPanel(new BorderLayout());
        summary.setBackground(WHITE);

        summary.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 225, 230)
                        ),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                )
        );

        JPanel itemInformation = new JPanel();
        itemInformation.setLayout(
                new BoxLayout(itemInformation, BoxLayout.Y_AXIS)
        );

        itemInformation.setOpaque(false);

        itemCountLabel = new JLabel("Items: 0");
        subtotalLabel = new JLabel("Subtotal: KSh 0.00");

        itemInformation.add(itemCountLabel);
        itemInformation.add(Box.createVerticalStrut(8));
        itemInformation.add(subtotalLabel);

        totalLabel = new JLabel("TOTAL: KSh 0.00");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        totalLabel.setForeground(TEAL);

        checkoutButton = createButton("CHECKOUT");

        checkoutButton.setFont(
                new Font("SansSerif", Font.BOLD, 15)
        );

        checkoutButton.addActionListener(e -> checkout());

        JPanel rightPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 15, 5)
        );

        rightPanel.setOpaque(false);

        rightPanel.add(totalLabel);
        rightPanel.add(checkoutButton);

        summary.add(itemInformation, BorderLayout.WEST);
        summary.add(rightPanel, BorderLayout.EAST);

        bottomPanel.add(summary, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // ---------------- BARCODE SCANNING ----------------
    private void scanBarcode() {

        String barcode = barcodeField.getText().trim();

        if (barcode.isEmpty()) {
            return;
        }

        try {

            List<Product> products = productService.getAllProducts();

            for (Product product : products) {

                if (product.getBarcode() != null
                        && product.getBarcode().equalsIgnoreCase(barcode)) {

                    addProductToCart(product);

                    barcodeField.setText("");
                    barcodeField.requestFocusInWindow();

                    return;
                }
            }

            showError("Product not found: " + barcode);

            barcodeField.selectAll();
            barcodeField.requestFocusInWindow();

        } catch (Exception e) {

            showError("Could not search products: " + e.getMessage());
            barcodeField.requestFocusInWindow();
        }
    }

    // ---------------- PRODUCT SEARCH ----------------

    private void searchProduct() {

        String query = searchField.getText().trim();

        if (query.isEmpty()) {
            showError("Enter a product name or barcode.");
            return;
        }

        try {

            List<Product> allProducts =
                    productService.getAllProducts();

            List<Product> matches = new ArrayList<>();

            for (Product product : allProducts) {

                boolean nameMatches =
                        product.getProductName()
                                .toLowerCase()
                                .contains(query.toLowerCase());

                boolean barcodeMatches =
                        product.getBarcode() != null
                        && product.getBarcode()
                                .toLowerCase()
                                .contains(query.toLowerCase());

                if (nameMatches || barcodeMatches) {
                    matches.add(product);
                }
            }

            if (matches.isEmpty()) {
                showError("No matching products found.");
                return;
            }

            if (matches.size() == 1) {

                addProductToCart(matches.get(0));

                searchField.setText("");
                return;
            }

            Product[] options = matches.toArray(new Product[0]);

            Product selected = (Product) JOptionPane.showInputDialog(
                    this,
                    "Select a product:",
                    "Search Results",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            if (selected != null) {
                addProductToCart(selected);
                searchField.setText("");
            }

        } catch (Exception e) {

            showError("Product search failed: " + e.getMessage());
        }
    }

    // ---------------- ADD TO CART ----------------
    private void addProductToCart(Product product) {

        if (product == null) {
            return;
        }

        if (!product.isActive()) {
            showError("This product is inactive.");
            return;
        }

        if (product.getQuantity() <= 0) {
            showError("This product is out of stock.");
            return;
        }

        long productId = product.getProductId();

        CartLine line = cart.get(productId);

        if (line == null) {

            cart.put(productId, new CartLine(product, 1));

        } else {

            if (line.quantity >= product.getQuantity()) {

                showError("Insufficient stock available.");
                return;
            }

            line.quantity++;
        }

        refreshCart();

        barcodeField.requestFocusInWindow();
    }

    // ---------------- CHANGE QUANTITY ----------------

    private void changeQuantity(int change) {

        int selectedRow = cartTable.getSelectedRow();

        if (selectedRow == -1) {

            showError("Select a cart item first.");
            return;
        }

        long productId = Long.parseLong(
                cartModel.getValueAt(selectedRow, 0).toString()
        );

        CartLine line = cart.get(productId);

        if (line == null) {
            return;
        }

        int newQuantity = line.quantity + change;

        if (newQuantity <= 0) {

            showError("Use Remove Item to remove a product.");
            return;
        }

        if (newQuantity > line.product.getQuantity()) {

            showError("Insufficient stock available.");
            return;
        }

        line.quantity = newQuantity;

        refreshCart();
    }

    // ---------------- REMOVE ITEM ----------------

    private void removeSelectedItem() {

        int selectedRow = cartTable.getSelectedRow();

        if (selectedRow == -1) {

            showError("Select a cart item first.");
            return;
        }

        long productId = Long.parseLong(
                cartModel.getValueAt(selectedRow, 0).toString()
        );

        cart.remove(productId);

        refreshCart();
    }

    // ---------------- CLEAR CART ----------------

    private void clearCart() {

        if (cart.isEmpty()) {
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to clear the shopping cart?",
                "Clear Cart",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            cart.clear();
            refreshCart();
        }
    }

    // ---------------- UPDATE CART DISPLAY ----------------

    private void refreshCart() {

        cartModel.setRowCount(0);

        BigDecimal subtotal = BigDecimal.ZERO;
        int totalItems = 0;

        for (Map.Entry<Long, CartLine> entry : cart.entrySet()) {

            CartLine line = entry.getValue();

            BigDecimal lineTotal =
                    line.product.getSellingPrice()
                            .multiply(BigDecimal.valueOf(line.quantity));

            subtotal = subtotal.add(lineTotal);
            totalItems += line.quantity;

            cartModel.addRow(new Object[]{
                line.product.getProductId(),
                line.product.getProductName(),
                currency.format(line.product.getSellingPrice()),
                line.quantity,
                currency.format(lineTotal)
            });
        }

        itemCountLabel.setText("Items: " + totalItems);

        subtotalLabel.setText(
                "Subtotal: " + currency.format(subtotal)
        );

        totalLabel.setText(
                "TOTAL: " + currency.format(subtotal)
        );
    }

    // ---------------- CHECKOUT ----------------

    private void checkout() {

        if (cart.isEmpty()) {
            showError("Your shopping cart is empty.");
            return;
        }

        BigDecimal total = calculateCartTotal();

        showPaymentDialog(total);
    }

    /**
     * Calculates the current cart total.
     */
    private BigDecimal calculateCartTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (CartLine line : cart.values()) {

            BigDecimal lineTotal =
                    line.product.getSellingPrice()
                            .multiply(BigDecimal.valueOf(line.quantity));

            total = total.add(lineTotal);
        }

        return total;
    }

    // ---------------- PAYMENT DIALOG ----------------

    private void showPaymentDialog(BigDecimal total) {

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Complete Payment",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setSize(480, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(WHITE);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel heading = new JLabel("CUSTOMER PAYMENT");
        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setForeground(NAVY);

        JLabel totalLabel = new JLabel(
                "Amount Due: " + currency.format(total)
        );

        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        totalLabel.setForeground(TEAL);

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS)
        );

        headingPanel.setOpaque(false);

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(12));
        headingPanel.add(totalLabel);

        mainPanel.add(headingPanel, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(9, 5, 9, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JComboBox<String> paymentMethod = new JComboBox<>(
                new String[]{"Cash", "M-Pesa", "Card"}
        );

        JTextField amountTendered = new JTextField(
                total.toPlainString()
        );

        JTextField referenceNumber = new JTextField();

        JLabel changeValue = new JLabel(
                currency.format(BigDecimal.ZERO)
        );

        changeValue.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        changeValue.setForeground(TEAL);

        int row = 0;

        addFormRow(
                form, gbc, row++,
                "Payment Method:", paymentMethod
        );

        addFormRow(
                form, gbc, row++,
                "Amount Tendered (KSh):", amountTendered
        );

        addFormRow(
                form, gbc, row++,
                "Reference Number:", referenceNumber
        );

        addFormRow(
                form, gbc, row++,
                "Change:", changeValue
        );

        JLabel referenceHint = new JLabel(
                "M-Pesa/Card reference is required for these methods."
        );

        referenceHint.setForeground(Color.GRAY);
        referenceHint.setFont(new Font("SansSerif", Font.PLAIN, 11));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;

        form.add(referenceHint, gbc);

        mainPanel.add(form, BorderLayout.CENTER);

        JButton cancelButton = createButton("CANCEL");
        JButton completeButton = createButton("COMPLETE SALE");

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        buttons.setOpaque(false);

        buttons.add(cancelButton);
        buttons.add(completeButton);

        mainPanel.add(buttons, BorderLayout.SOUTH);

        // Update the payment fields when the method changes.
        Runnable updatePaymentFields = () -> {

            String method = paymentMethod.getSelectedItem().toString();

            boolean cash = method.equals("Cash");

            amountTendered.setEditable(cash);
            referenceNumber.setEditable(!cash);

            if (!cash) {

                amountTendered.setText(total.toPlainString());

            } else if (amountTendered.getText().isBlank()) {

                amountTendered.setText(total.toPlainString());
            }

            updateChangeDisplay(
                    amountTendered,
                    total,
                    cash,
                    changeValue
            );
        };

        paymentMethod.addActionListener(
                e -> updatePaymentFields.run()
        );

        amountTendered.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        updateChangeDisplay(
                                amountTendered,
                                total,
                                paymentMethod.getSelectedItem()
                                        .equals("Cash"),
                                changeValue
                        );
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        updateChangeDisplay(
                                amountTendered,
                                total,
                                paymentMethod.getSelectedItem()
                                        .equals("Cash"),
                                changeValue
                        );
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        updateChangeDisplay(
                                amountTendered,
                                total,
                                paymentMethod.getSelectedItem()
                                        .equals("Cash"),
                                changeValue
                        );
                    }
                }
        );

        cancelButton.addActionListener(e -> dialog.dispose());

        completeButton.addActionListener(e -> {

            try {

                String method = paymentMethod.getSelectedItem()
                        .toString()
                        .toLowerCase();

                BigDecimal tendered = parseMoney(
                        amountTendered.getText()
                );

                String reference = referenceNumber.getText().trim();

                if (method.equals("cash")) {

                    if (tendered.compareTo(total) < 0) {

                        showError(
                                "The amount tendered is less than "
                                + "the amount due."
                        );

                        return;
                    }

                } else {

                    if (reference.isEmpty()) {

                        showError(
                                "Enter the payment reference number."
                        );

                        return;
                    }

                    tendered = total;
                }

                Payment payment = new Payment();

                payment.setPaymentMethod(method);
                payment.setAmountPaid(total);
                payment.setAmountTendered(tendered);
                payment.setReferenceNumber(
                        reference.isEmpty() ? null : reference
                );

                payment.calculateChange();

                Sale sale = buildSale(payment);

                int confirmation = JOptionPane.showConfirmDialog(
                        dialog,
                        "Confirm this transaction?\n\n"
                        + "Amount Due: " + currency.format(total)
                        + "\nPayment Method: " + method.toUpperCase()
                        + "\nAmount Tendered: "
                        + currency.format(tendered)
                        + "\nChange: "
                        + currency.format(payment.getChangeGiven()),
                        "Confirm Sale",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (confirmation == JOptionPane.YES_OPTION) {

                    dialog.dispose();
                    processSale(sale);
                }

            } catch (NumberFormatException ex) {

                showError(
                        "Enter a valid amount, for example 500 or 500.00."
                );
            }
        });

        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
    }

    /**
     * Adds a label and input component to the payment form.
     */
    private void addFormRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JComponent component
    ) {

        gbc.gridy = row;
        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.weightx = 0.4;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;

        panel.add(component, gbc);
    }

    /**
     * Parses monetary input.
     */
    private BigDecimal parseMoney(String value) {

        if (value == null || value.isBlank()) {
            throw new NumberFormatException("Amount is empty.");
        }

        String cleaned = value.trim().replace(",", "");

        BigDecimal amount = new BigDecimal(cleaned);

        if (amount.scale() > 2) {
            throw new NumberFormatException(
                    "Only two decimal places are allowed."
            );
        }

        if (amount.signum() <= 0) {
            throw new NumberFormatException(
                    "Amount must be greater than zero."
            );
        }

        return amount;
    }

    /**
     * Updates the displayed change while the cashier enters payment.
     */
    private void updateChangeDisplay(
            JTextField amountField,
            BigDecimal total,
            boolean cash,
            JLabel changeLabel
    ) {

        try {

            BigDecimal tendered = parseMoney(amountField.getText());

            BigDecimal change = cash
                    ? tendered.subtract(total)
                    : BigDecimal.ZERO;

            if (change.signum() < 0) {
                changeLabel.setText("Insufficient payment");
                changeLabel.setForeground(Color.RED);
            } else {
                changeLabel.setText(currency.format(change));
                changeLabel.setForeground(TEAL);
            }

        } catch (NumberFormatException ex) {

            changeLabel.setText("KSh 0.00");
            changeLabel.setForeground(Color.GRAY);
        }
    }

    //Creates the Sale object from the current cart.
    private Sale buildSale(Payment payment) {

        Sale sale = new Sale();

        sale.setTotalAmount(calculateCartTotal());
        sale.setStatus("completed");

        // User ID will be supplied when login and cashier sessions
        // are connected to the POS.
        sale.setUserId(null);

        List<SaleItem> items = new ArrayList<>();

        for (CartLine line : cart.values()) {

            SaleItem item = new SaleItem(
                    line.product.getProductId(),
                    line.product.getProductName(),
                    line.quantity,
                    line.product.getSellingPrice()
            );

            items.add(item);
        }

        sale.setSaleItems(items);
        // Convert payment method to the values accepted by PostgreSQL.
        String selectedMethod = payment.getPaymentMethod();
        String databaseMethod = switch (selectedMethod) {
            case "Cash", "cash" -> "cash";
            case "M-Pesa", "Mpesa", "mpesa" -> "mpesa";
            case "Card", "card" -> "card";
            default -> throw new IllegalArgumentException(
                    "Unsupported payment method: " + selectedMethod
            );
        };

        payment.setPaymentMethod(databaseMethod);

        sale.setPayment(payment);

        return sale;
    }

    // ---------------- PROCESS SALE ----------------

    private void processSale(Sale sale) {

        setComponentsEnabled(this, false);

        setCursor(
                Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
        );

        SwingWorker<Sale, Void> worker =
                new SwingWorker<>() {

            @Override
            protected Sale doInBackground() throws Exception {

                return salesService.completeSale(sale);
            }

            @Override
            protected void done() {

                setComponentsEnabled(POSPanel.this, true);

                setCursor(
                        Cursor.getDefaultCursor()
                );

                checkoutButton.setEnabled(true);

                try {

                    Sale completedSale = get();

                    // Clear the cart only after the database confirms success.
                    cart.clear();
                    refreshCart();

                    barcodeField.setText("");
                    searchField.setText("");

                    barcodeField.requestFocusInWindow();

                    showSuccess(completedSale);

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    showError(
                            "Transaction processing was interrupted."
                    );

                } catch (ExecutionException ex) {

                    Throwable cause = ex.getCause();

                    String message = cause != null
                            ? cause.getMessage()
                            : ex.getMessage();

                    showError(
                            "Sale could not be completed:\n" + message
                    );
                }
            }
        };

        worker.execute();
    }

    /**
     * Displays successful transaction details.
     */
    private void showSuccess(Sale sale) {

        Payment payment = sale.getPayment();

        String message =
                "SALE COMPLETED SUCCESSFULLY!\n\n"
                + "Transaction Number: "
                + sale.getTransactionNumber()
                + "\n\nAmount Paid: "
                + currency.format(sale.getTotalAmount())
                + "\nPayment Method: "
                + payment.getPaymentMethod().toUpperCase()
                + "\nAmount Tendered: "
                + currency.format(payment.getAmountTendered())
                + "\nChange Given: "
                + currency.format(payment.getChangeGiven())
                + "\n\nInventory has been updated.";

        JOptionPane.showMessageDialog(
                this,
                message,
                "Transaction Successful",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Enables or disables all child components recursively.
     */
    private void setComponentsEnabled(
            Container container,
            boolean enabled
    ) {

        for (Component component : container.getComponents()) {

            component.setEnabled(enabled);

            if (component instanceof Container childContainer) {

                setComponentsEnabled(
                        childContainer,
                        enabled
                );
            }
        }
    }

    // ---------------- BUTTON DESIGN ----------------

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        button.setBackground(TEAL);
        button.setForeground(WHITE);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "TwigaRetails",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // ---------------- CART ITEM MODEL ----------------

    private static class CartLine {

        private final Product product;
        private int quantity;

        private CartLine(Product product, int quantity) {

            this.product = product;
            this.quantity = quantity;
        }
    }
}