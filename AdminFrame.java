import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

public class AdminFrame extends JFrame {
    private final ProductListFrame productListFrame;
    private final JTextField nameField;
    private final JTextField brandField;
    private final JTextField priceField;
    private final JTextField stockField;
    private final JTextField updateIdField;
    private final JTextField updateStockField;

    public AdminFrame(ProductListFrame productListFrame) {
        this.productListFrame = productListFrame;

        setTitle("ElectroBuy - Admin");
        setSize(420, 280);
        setLocationRelativeTo(productListFrame);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        nameField = new JTextField();
        brandField = new JTextField();
        priceField = new JTextField();
        stockField = new JTextField();
        updateIdField = new JTextField();
        updateStockField = new JTextField();

        JPanel addPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        addPanel.add(new JLabel("Name:"));
        addPanel.add(nameField);
        addPanel.add(new JLabel("Brand:"));
        addPanel.add(brandField);
        addPanel.add(new JLabel("Price:"));
        addPanel.add(priceField);
        addPanel.add(new JLabel("Stock:"));
        addPanel.add(stockField);

        JButton addButton = new JButton("Add Product");
        addButton.addActionListener(e -> addProduct());
        addPanel.add(new JLabel());
        addPanel.add(addButton);

        JPanel updatePanel = new JPanel(new GridLayout(3, 2, 5, 5));
        updatePanel.add(new JLabel("Product ID:"));
        updatePanel.add(updateIdField);
        updatePanel.add(new JLabel("New Stock:"));
        updatePanel.add(updateStockField);

        JButton updateButton = new JButton("Update Stock");
        updateButton.addActionListener(e -> updateStock());
        updatePanel.add(new JLabel());
        updatePanel.add(updateButton);

        JPanel wrapper = new JPanel(new GridLayout(2, 1, 10, 10));
        wrapper.setBorder(new EmptyBorder(12, 12, 12, 12));
        wrapper.add(addPanel);
        wrapper.add(updatePanel);

        JPanel container = new JPanel(new BorderLayout());
        container.add(wrapper, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(new EmptyBorder(0, 12, 12, 12));
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        bottomPanel.add(closeButton);

        add(container, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void addProduct() {
        String name = nameField.getText().trim();
        String brand = brandField.getText().trim();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();

        if (name.isEmpty() || brand.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all product fields.");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int stock = Integer.parseInt(stockText);

            String sql = "INSERT INTO products (name, brand, price, stock) VALUES (?, ?, ?, ?)";

            // Adds a brand-new product that will appear immediately in the main table after refresh.
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, name);
                statement.setString(2, brand);
                statement.setDouble(3, price);
                statement.setInt(4, stock);
                statement.executeUpdate();
            }

            clearAddFields();
            productListFrame.loadProducts();
            JOptionPane.showMessageDialog(this, "Product added successfully.");
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Price must be a number and stock must be an integer.");
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                this,
                "Could not add product:\n" + exception.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateStock() {
        String idText = updateIdField.getText().trim();
        String stockText = updateStockField.getText().trim();

        if (idText.isEmpty() || stockText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter product ID and stock.");
            return;
        }

        try {
            int productId = Integer.parseInt(idText);
            int newStock = Integer.parseInt(stockText);

            String sql = "UPDATE products SET stock = ? WHERE id = ?";

            // Admin can quickly correct stock without editing any other product field.
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, newStock);
                statement.setInt(2, productId);

                int updatedRows = statement.executeUpdate();

                if (updatedRows == 0) {
                    JOptionPane.showMessageDialog(this, "Product ID not found.");
                    return;
                }
            }

            updateIdField.setText("");
            updateStockField.setText("");
            productListFrame.loadProducts();
            JOptionPane.showMessageDialog(this, "Stock updated successfully.");
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Product ID and stock must be integers.");
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                this,
                "Could not update stock:\n" + exception.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearAddFields() {
        nameField.setText("");
        brandField.setText("");
        priceField.setText("");
        stockField.setText("");
    }
}
