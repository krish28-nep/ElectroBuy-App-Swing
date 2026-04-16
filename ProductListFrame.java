import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.RowFilter;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class ProductListFrame extends JFrame {
    private final int userId;
    private final String username;
    private final DefaultTableModel tableModel;
    private final JTable productTable;
    private final TableRowSorter<DefaultTableModel> tableSorter;
    private final JTextField searchField;

    public ProductListFrame(int userId, String username) {
        this.userId = userId;
        this.username = username;

        setTitle("ElectroBuy - Products");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JLabel welcomeLabel = new JLabel("Logged in as: " + username, SwingConstants.LEFT);

        tableModel = new DefaultTableModel(new Object[] {"ID", "Name", "Brand", "Price", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0, 4 -> Integer.class;
                    case 3 -> Double.class;
                    default -> String.class;
                };
            }
        };

        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableSorter = new TableRowSorter<>(tableModel);
        productTable.setRowSorter(tableSorter);

        // Search filters the table by product id, name, brand, price, or stock.
        searchField = new JTextField(18);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterProducts();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterProducts();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterProducts();
            }
        });

        JButton refreshButton = new JButton("Refresh");
        JButton buyButton = new JButton("Buy Now");
        JButton adminButton = new JButton("Admin");
        JButton logoutButton = new JButton("Logout");

        refreshButton.addActionListener(e -> loadProducts());
        buyButton.addActionListener(e -> buySelectedProduct());
        adminButton.addActionListener(e -> new AdminFrame(this).setVisible(true));
        logoutButton.addActionListener(e -> logout());

        setJMenuBar(createMenuBar());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(new EmptyBorder(12, 12, 8, 12));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        topPanel.add(searchPanel, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(new EmptyBorder(8, 12, 12, 12));
        buttonPanel.add(refreshButton);
        buttonPanel.add(buyButton);
        buttonPanel.add(adminButton);
        buttonPanel.add(logoutButton);

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(new EmptyBorder(0, 12, 0, 12));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadProducts();
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem refreshItem = new JMenuItem("Refresh Products");
        JMenuItem logoutItem = new JMenuItem("Logout");
        JMenuItem exitItem = new JMenuItem("Exit");

        refreshItem.addActionListener(e -> loadProducts());
        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(refreshItem);
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu productMenu = new JMenu("Products");
        JMenuItem buyItem = new JMenuItem("Buy Selected Product");
        JMenuItem clearSearchItem = new JMenuItem("Clear Search");

        buyItem.addActionListener(e -> buySelectedProduct());
        clearSearchItem.addActionListener(e -> searchField.setText(""));

        productMenu.add(buyItem);
        productMenu.add(clearSearchItem);

        JMenu adminMenu = new JMenu("Admin");
        JMenuItem openAdminItem = new JMenuItem("Open Admin Panel");
        openAdminItem.addActionListener(e -> new AdminFrame(this).setVisible(true));
        adminMenu.add(openAdminItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About ElectroBuy");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
            this,
            "ElectroBuy\nSimple single-purchase electronics buying system.",
            "About",
            JOptionPane.INFORMATION_MESSAGE
        ));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(productMenu);
        menuBar.add(adminMenu);
        menuBar.add(helpMenu);

        return menuBar;
    }

    private void filterProducts() {
        String searchText = searchField.getText().trim();

        if (searchText.isEmpty()) {
            tableSorter.setRowFilter(null);
            return;
        }

        tableSorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(searchText)));
    }

    public void loadProducts() {
        tableModel.setRowCount(0);

        String sql = "SELECT id, name, brand, price, stock FROM products ORDER BY id";

        // Reloads the full product list so the JTable always reflects the latest stock values.
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Object[] row = {
                    resultSet.getInt("id"),
                    resultSet.getString("name"),
                    resultSet.getString("brand"),
                    resultSet.getDouble("price"),
                    resultSet.getInt("stock")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load products:\n" + exception.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void buySelectedProduct() {
        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select one product first.");
            return;
        }

        int modelRow = productTable.convertRowIndexToModel(selectedRow);
        int productId = (int) tableModel.getValueAt(modelRow, 0);
        String productName = tableModel.getValueAt(modelRow, 1).toString();

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Buy \"" + productName + "\" now?",
            "Confirm Purchase",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        String productSql = "SELECT price, stock FROM products WHERE id = ? FOR UPDATE";
        String updateStockSql = "UPDATE products SET stock = stock - 1 WHERE id = ?";
        String insertOrderSql = "INSERT INTO orders (user_id, product_id, price) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            // The purchase uses one transaction so stock decrement and order creation happen together.
            connection.setAutoCommit(false);

            try (PreparedStatement productStatement = connection.prepareStatement(productSql)) {
                productStatement.setInt(1, productId);

                try (ResultSet resultSet = productStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        connection.rollback();
                        JOptionPane.showMessageDialog(this, "Selected product no longer exists.");
                        return;
                    }

                    int currentStock = resultSet.getInt("stock");
                    double price = resultSet.getDouble("price");

                    if (currentStock <= 0) {
                        connection.rollback();
                        JOptionPane.showMessageDialog(this, "Out of stock.");
                        return;
                    }

                    // The row is locked by FOR UPDATE, which keeps the stock check and update atomic.
                    try (PreparedStatement updateStockStatement = connection.prepareStatement(updateStockSql);
                         PreparedStatement insertOrderStatement = connection.prepareStatement(insertOrderSql)) {

                        updateStockStatement.setInt(1, productId);
                        updateStockStatement.executeUpdate();

                        insertOrderStatement.setInt(1, userId);
                        insertOrderStatement.setInt(2, productId);
                        insertOrderStatement.setDouble(3, price);
                        insertOrderStatement.executeUpdate();

                        connection.commit();
                        JOptionPane.showMessageDialog(
                            this,
                            "Purchase successful.\nUser: " + username + "\nProduct: " + productName + "\nPrice: " + price
                        );
                    }
                }
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }

            loadProducts();
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                this,
                "Could not complete purchase:\n" + exception.getMessage(),
                "Purchase Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void logout() {
        new LoginFrame().setVisible(true);
        dispose();
    }
}
