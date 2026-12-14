package com.twigaretails.view;

import com.twigaretails.model.Product;
import com.twigaretails.service.ProductService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductPanel extends JPanel {

    private final ProductService productService;

    private JTable productTable;
    private DefaultTableModel tableModel;

    private final Color NAVY = new Color(20, 33, 51);
    private final Color TEAL = new Color(0, 150, 136);
    private final Color WHITE = Color.WHITE;

    public ProductPanel() {

        productService = new ProductService();

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        createHeader();
        createTable();
        createButtons();

        loadProducts();
    }

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Product Management");

        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(NAVY);

        JLabel description = new JLabel(
                "Register, update and manage store products"
        );

        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(Color.GRAY);

        JPanel labels = new JPanel();
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        labels.setOpaque(false);

        labels.add(title);
        labels.add(Box.createVerticalStrut(5));
        labels.add(description);

        header.add(labels, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);
    }

    private void createTable() {

        String[] columns = {
            "ID",
            "Product Name",
            "Barcode",
            "Buying Price",
            "Selling Price",
            "Quantity",
            "Minimum Stock"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);

        productTable.setRowHeight(30);
        productTable.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        productTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        productTable.getTableHeader().setBackground(NAVY);
        productTable.getTableHeader().setForeground(WHITE);

        productTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(productTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 230)
                )
        );

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createButtons() {

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        buttonPanel.setOpaque(false);

        JButton addButton = createButton("Add Product");
        JButton editButton = createButton("Update Product");
        JButton deactivateButton = createButton("Deactivate");
        JButton refreshButton = createButton("Refresh");

        addButton.addActionListener(e -> showProductDialog(null));

        editButton.addActionListener(e -> editSelectedProduct());

        deactivateButton.addActionListener(
                e -> deactivateSelectedProduct()
        );

        refreshButton.addActionListener(e -> loadProducts());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deactivateButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        button.setBackground(TEAL);
        button.setForeground(WHITE);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        11, 16, 11, 16
                )
        );

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        return button;
    }

    // Load products from PostgreSQL
    private void loadProducts() {

        tableModel.setRowCount(0);

        try {

            List<Product> products =
                    productService.getAllProducts();

            for (Product product : products) {

                Object[] row = {
                    product.getProductId(),
                    product.getProductName(),
                    product.getBarcode(),
                    product.getBuyingPrice(),
                    product.getSellingPrice(),
                    product.getQuantity(),
                    product.getMinimumStock()
                };

                tableModel.addRow(row);
            }

        } catch (SQLException e) {

            showError("Could not retrieve products: "
                    + e.getMessage());
        }
    }

    // Add or update a product
    private void showProductDialog(Product existingProduct) {

        boolean editing = existingProduct != null;

        JTextField nameField = new JTextField(20);
        JTextField barcodeField = new JTextField(20);
        JTextField descriptionField = new JTextField(20);
        JTextField buyingPriceField = new JTextField(20);
        JTextField sellingPriceField = new JTextField(20);
        JTextField quantityField = new JTextField(20);
        JTextField minimumStockField = new JTextField(20);

        if (editing) {

            nameField.setText(existingProduct.getProductName());
            barcodeField.setText(
                    existingProduct.getBarcode() == null
                            ? "" : existingProduct.getBarcode()
            );

            descriptionField.setText(
                    existingProduct.getDescription() == null
                            ? "" : existingProduct.getDescription()
            );

            buyingPriceField.setText(
                    existingProduct.getBuyingPrice().toString()
            );

            sellingPriceField.setText(
                    existingProduct.getSellingPrice().toString()
            );

            quantityField.setText(
                    String.valueOf(existingProduct.getQuantity())
            );

            minimumStockField.setText(
                    String.valueOf(existingProduct.getMinimumStock())
            );
        }

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));

        form.add(new JLabel("Product Name:"));
        form.add(nameField);

        form.add(new JLabel("Barcode:"));
        form.add(barcodeField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        form.add(new JLabel("Buying Price:"));
        form.add(buyingPriceField);

        form.add(new JLabel("Selling Price:"));
        form.add(sellingPriceField);

        form.add(new JLabel("Quantity:"));
        form.add(quantityField);

        form.add(new JLabel("Minimum Stock:"));
        form.add(minimumStockField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                editing ? "Update Product" : "Register Product",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String name = nameField.getText().trim();
            String barcode = barcodeField.getText().trim();
            String description = descriptionField.getText().trim();

            BigDecimal buyingPrice =
                    new BigDecimal(buyingPriceField.getText().trim());

            BigDecimal sellingPrice =
                    new BigDecimal(sellingPriceField.getText().trim());

            int quantity =
                    Integer.parseInt(quantityField.getText().trim());

            int minimumStock =
                    Integer.parseInt(minimumStockField.getText().trim());

            if (barcode.isEmpty()) {
                barcode = null;
            }

            if (description.isEmpty()) {
                description = null;
            }

            if (editing) {

                existingProduct.setProductName(name);
                existingProduct.setBarcode(barcode);
                existingProduct.setDescription(description);
                existingProduct.setBuyingPrice(buyingPrice);
                existingProduct.setSellingPrice(sellingPrice);
                existingProduct.setQuantity(quantity);
                existingProduct.setMinimumStock(minimumStock);

                productService.updateProduct(existingProduct);

                JOptionPane.showMessageDialog(
                        this,
                        "Product updated successfully!"
                );

            } else {

                Product product = new Product(
                        name,
                        barcode,
                        description,
                        buyingPrice,
                        sellingPrice,
                        quantity,
                        minimumStock
                );

                productService.addProduct(product);

                JOptionPane.showMessageDialog(
                        this,
                        "Product registered successfully!"
                );
            }

            loadProducts();

        } catch (NumberFormatException e) {

            showError(
                    "Enter valid numerical values for prices and quantities."
            );

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError(
                    "Database operation failed: " + e.getMessage()
            );
        }
    }

    // Update selected product
    private void editSelectedProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {

            showError("Please select a product to update.");
            return;
        }

        long productId = Long.parseLong(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        try {

            Product product =
                    productService.getProductById(productId);

            if (product == null) {
                showError("Product not found.");
                return;
            }

            showProductDialog(product);

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    // Deactivate selected product
    private void deactivateSelectedProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {

            showError("Please select a product to deactivate.");
            return;
        }

        long productId = Long.parseLong(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to deactivate this product?",
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean success =
                    productService.deactivateProduct(productId);

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Product deactivated successfully!"
                );

                loadProducts();

            } else {

                showError("Product could not be deactivated.");
            }

        } catch (SQLException e) {

            showError(e.getMessage());
        }
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "TwigaRetails - Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}