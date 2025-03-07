package client.controller;

import client.Routes;
import client.Serverhandler;
import client.model.UserModel;
import client.view.DashboardView;
import client.view.MainView;
import client.view.components.AddToCartButton;
import client.view.components.NavbarView;
import common.model.Spice;
import common.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.Timer;

public class DashboardController {
    private final MainView mainView;
    private final UserModel userModel;
    private  DashboardView dashboardView;
    private NavbarView navbarView;
    private final Serverhandler serverHandler;
    private List<Spice> currentSpices = new ArrayList<>();
    private JFrame cartFrame; //this jframe is so that you can only have one cart window open at a time
    private Timer refreshTimer;

    public DashboardController(MainView mainView, UserModel userModel, Serverhandler serverHandler) {
        this.mainView = mainView;
        this.userModel = userModel;
        this.serverHandler = serverHandler;
        this.dashboardView = mainView.getDashboardView();
        this.navbarView = mainView.getDashboardView().getNavbarView();

        startAutoRefresh();

        //IF WINDOW CLOSEST THEN LOG OUT
        mainView.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logout();
            }
        });

        addLogoutListener(this.navbarView);
        addViewCartListener(this.navbarView);
        addAdminListeners(this.navbarView);
        addViewTransactionsListener(this.navbarView);
        addSearchListener();
    }

    // 🔹 Start a timer that refreshes spices every 5 seconds
    private void startAutoRefresh() {
        refreshTimer = new Timer(5000, e -> serverHandler.getSpices());
        refreshTimer.start();
    }

    public List<Spice> getCurrentSpices() {
        return new ArrayList<>(currentSpices);
    }

    public void addLogoutListener(NavbarView view){
        this.navbarView = view;
        view.addLogoutActionListener(e -> logout());
    }

    public void addViewCartListener(NavbarView view){
        this.navbarView = view;
        view.addViewCartActionListener(e -> showCartTable());
    }
    //for admin actions: Create Spice
    public void addAdminListeners(NavbarView view) {
        this.navbarView = view;
        view.addAddSpiceActionListener(e -> showCreateSpiceDialog());
        view.addViewUsersActionListener(e -> showUsersTable());
    }

    public void addViewTransactionsListener(NavbarView view) {
        this.navbarView = view;
        view.addViewTransactionsActionListener(e -> showTransactionsTable());
    }

    public void addSearchListener() {
        JTextField searchField = dashboardView.getSpicesView().getSearchField();

        searchField.addActionListener(e -> {
            String query = searchField.getText().trim().toLowerCase();
            if(query.isEmpty()) {
                serverHandler.getSpices();
                System.out.println("Search query empty, showing all spices");
            } else {
                filterSpices(query);
                System.out.println("Searching for: " + query);
            }
        });
    }

    private void filterSpices(String query) {
        List<Spice> spices = serverHandler.getLatestSpices();  // Get latest spices
        List<Spice> filteredSpices = new ArrayList<>();


        for (Spice spice : spices) {
            if (spice.getName().toLowerCase().contains(query)) {
                filteredSpices.add(spice);
            }
        }

        updateSpicesTable(filteredSpices);
    }


    public void logout() {
        serverHandler.logout(userModel.getUsername());
        userModel.logout();
        mainView.redirect(Routes.LOGIN);
        mainView.setSize(500, 300);
        mainView.setLocationRelativeTo(null);
    }

    public void updateSpicesTable(List<Spice> spices) {
        currentSpices = spices;  // Store latest spices list

        // 🔹 Define column names
        String[] columnNames = userModel.isAdmin() ?
                new String[]{"Name", "Price", "Stock", "Update", "Delete"} :
                new String[]{"Name", "Price", "Stock", "Action", ""};

        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0); // ✅ Correctly setting column names
        JTable spiceTable = dashboardView.getSpicesView().spiceTable;

        for (Spice spice : spices) {
            if (userModel.isAdmin()) { // If user is admin, add Update/Delete buttons
                JButton updateButton = new JButton("Update");
                JButton deleteButton = new JButton("Delete");

                updateButton.addActionListener(e -> showUpdateSpiceDialog(spice));
                deleteButton.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                            null,
                            "Are you sure you want to delete " + spice.getName() + "?",
                            "Confirm Deletion",
                            JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        serverHandler.deleteSpice(spice.getName());
                    }
                });

                tableModel.addRow(new Object[]{spice.getName(), spice.getPrice(), spice.getStock(), updateButton, deleteButton});
            } else { // If user is not admin, add "Add to Cart" button
                JButton addToCartButton;
                if (spice.getStock() > 0) {
                    addToCartButton = new JButton("Add to Cart");
                    addToCartButton.addActionListener(e -> {
                        int confirm = JOptionPane.showConfirmDialog(
                                null,
                                "Are you sure you want to add " + spice.getName() + " to cart?",
                                "Confirm",
                                JOptionPane.YES_NO_OPTION
                        );
                        if (confirm == JOptionPane.YES_OPTION) {
                            serverHandler.addToCart(userModel.getUsername(), spice);

                            // Refresh page after adding to cart so the quantity is updated
                            try {
                                Thread.sleep(100);
                            } catch (InterruptedException ex) {
                                throw new RuntimeException(ex);
                            }
                            serverHandler.getSpices();
                        }
                    });
                } else {
                    addToCartButton = new JButton("Out of Stock");
                    addToCartButton.setEnabled(false);
                }
                tableModel.addRow(new Object[]{spice.getName(), spice.getPrice(), spice.getStock(), addToCartButton, ""});
            }
        }

        // ✅ Set the updated model to the table
        spiceTable.setModel(tableModel);

        // ✅ Ensure column rendering works
        if (userModel.isAdmin()) {
            // Renderer and editor for UPDATE button
            spiceTable.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer());
            spiceTable.getColumnModel().getColumn(3).setCellEditor(new ButtonEditor(spiceTable));
            // Renderer and editor for DELETE button
            spiceTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
            spiceTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(spiceTable));
        } else {
            // Renderer and editor for ADD TO CART button
            spiceTable.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer());
            spiceTable.getColumnModel().getColumn(3).setCellEditor(new ButtonEditor(spiceTable));
        }

        // Prevent editing of cells
        spiceTable.setDefaultEditor(Object.class, null);

        spiceTable.revalidate();
        spiceTable.repaint();
    }

    public void updateCartTable(List<Spice> cartItems) {
        if (cartFrame != null) {
            cartFrame.dispose();
        }

        // Create a separate window to display cart items
        cartFrame = new JFrame("Your Cart - " + userModel.getUsername());
        cartFrame.setSize(500, 300);
        cartFrame.setLayout(new BorderLayout());
        cartFrame.setLocationRelativeTo(null);
        // Use a table model with columns for the cart
        DefaultTableModel cartTableModel = new DefaultTableModel(
                new String[]{"Spice", "Price", "Quantity", "Status", "Action"}, 0
        );

        JTable cartTable = new JTable(cartTableModel);

        // Populate the table model
        for (Spice spice : cartItems) {
            JButton removeButton = new JButton("Remove");
            removeButton.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                        cartFrame,
                        "Remove " + spice.getName() + " from cart?",
                        "Confirm Removal",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    // Instruct Serverhandler to delete the item from cart
                    serverHandler.deleteOrder(userModel.getUsername(), spice.getName());
                    // Remove the row from the table
                    int selectedRow = cartTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        cartTableModel.removeRow(selectedRow);
                    }


                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException ex) {
                        throw new RuntimeException(ex);
                    }

                    serverHandler.getSpices();
                }
            });

            cartTableModel.addRow(new Object[] {
                    spice.getName(),
                    spice.getPrice(),
                    spice.getStock(),
                    "In Cart",
                    removeButton
            });
        }

        // Optionally add a Checkout button
        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.addActionListener(e -> {
            serverHandler.checkoutCart(userModel.getUsername());
            JOptionPane.showMessageDialog(cartFrame, "Checkout successful!");
            cartFrame.dispose();
        });

        // Optionally add a Back/Close button
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> cartFrame.dispose());

        // Add table & buttons to the frame
        cartFrame.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(backButton);
        buttonPanel.add(checkoutButton);
        cartFrame.add(buttonPanel, BorderLayout.SOUTH);

        cartTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        cartTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(cartTable));

        cartTable.setDefaultEditor(Object.class, null);

        // Finally, display the cart window
        cartFrame.setVisible(true);
    }

    public void updateTransactionsTable(List<Spice> transactionItems) {
        // Create a separate window to display transactions
        JFrame transactionsFrame = new JFrame("Your Transactions - " + userModel.getUsername());
        transactionsFrame.setSize(600, 300);
        transactionsFrame.setLayout(new BorderLayout());
        transactionsFrame.setLocationRelativeTo(null);

        // Determine table structure based on admin status
        String[] columnNames = userModel.isAdmin()
                ? new String[]{"User", "Spice", "Price", "Quantity", "Status", "Action 1", "Action 2"}  // Admin view
                : new String[]{"Spice", "Price", "Quantity", "Status"};         // Regular user view

        DefaultTableModel transactionsTableModel = new DefaultTableModel(columnNames, 0);
        JTable transactionsTable = new JTable(transactionsTableModel);

        // Populate the table model
        for (Spice spice : transactionItems) {
            if (userModel.isAdmin()) {
                JButton approveButton = new JButton("Approve");
                approveButton.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                            transactionsFrame,
                            "Approve order " + spice.getName() + " of user " + spice.getUsername() + "?",
                            "Confirm Approve",
                            JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        serverHandler.updateOrderStatus(spice, true); //APPROVE ORDER
                        JOptionPane.showMessageDialog(transactionsFrame, "Order has been approved.");
                        int selectedRow = transactionsTable.getSelectedRow();
                        if (selectedRow >= 0) {
//                            transactionsTableModel.removeRow(selectedRow);
                        }
                    }
                });
                JButton denyButton = new JButton("Deny");
                denyButton.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                            transactionsFrame,
                            "Deny order " + spice.getName() + " of user \"" + spice.getUsername() + "\"?",
                            "Confirm Deny",
                            JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        serverHandler.updateOrderStatus(spice, false); //DENY ORDER
                        JOptionPane.showMessageDialog(transactionsFrame, "Order has been denied.");
                        int selectedRow = transactionsTable.getSelectedRow();
                        if (selectedRow >= 0) {
//                            transactionsTableModel.removeRow(selectedRow);
                        }
                    }
                });
                // Admin: Show user info, spice, price, quantity, and status
                transactionsTableModel.addRow(new Object[]{
                        spice.getUsername(),  // New field
                        spice.getName(),
                        spice.getPrice(),
                        spice.getStock(),
                        spice.getStatus(),     // New field
                        approveButton,
                        denyButton,
                });
            } else {
                // Regular user: Only show spice, price, quantity, and status
                transactionsTableModel.addRow(new Object[]{
                        spice.getName(),
                        spice.getPrice(),
                        spice.getStock(),
                        spice.getStatus()
                });
            }
        }

        JButton doneButton = new JButton("Done");
        doneButton.addActionListener(e -> transactionsFrame.dispose());

        // Add table & buttons to the frame
        transactionsFrame.add(new JScrollPane(transactionsTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(doneButton);
        transactionsFrame.add(buttonPanel, BorderLayout.SOUTH);

        // Set up cell renderers/editors for the two "action" columns
        if (userModel.isAdmin()) {
            transactionsTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
            transactionsTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(transactionsTable));
            transactionsTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
            transactionsTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(transactionsTable));
        }

        transactionsTable.setDefaultEditor(Object.class, null);

        // Finally, display the transactions window
        transactionsFrame.setVisible(true);
    }



    public void updateUsersTable(List<User> users) {
        // Create a separate window to display users
        JFrame userFrame = new JFrame("User Management");
        userFrame.setSize(600, 400);
        userFrame.setLayout(new BorderLayout());
        userFrame.setLocationRelativeTo(null);

        // Use a table model with columns for the users
        DefaultTableModel userTableModel = new DefaultTableModel(
                new String[]{"Username", "Password", "Role", "Action 1", "Action 2"}, 0
        );
        JTable userTable = new JTable(userTableModel);

        // Populate the table model
        for (User user : users) {
            JButton updateButton = new JButton("Update");
            JButton deleteButton = new JButton("Delete");

            updateButton.addActionListener(e -> showUpdateUserDialog(user, userFrame));

            deleteButton.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                        userFrame,
                        "Delete " + user.getUsername() + "?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    serverHandler.deleteUser(user.getUsername());
                    JOptionPane.showMessageDialog(userFrame, "User deleted successfully.");
                    int selectedRow = userTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        userTableModel.removeRow(selectedRow);
                    }
                }
            });

            // Add row with action buttons
            userTableModel.addRow(new Object[]{
                    user.getUsername(),
                    user.getPassword(),
                    user.getRole(),
                    updateButton,
                    deleteButton
            });
        }

        // Add table to the frame (center)
        userFrame.add(new JScrollPane(userTable), BorderLayout.CENTER);

        // Create a panel for buttons (bottom)
        JPanel buttonPanel = new JPanel();

        // 1) Create an "Add User" button
        JButton addUserButton = new JButton("Add User");
        addUserButton.addActionListener(e -> {
            // Show a dialog to get new user data
            showAddUserDialog(userTableModel, userFrame);
        });
        buttonPanel.add(addUserButton);

        // 2) Create a "Close" button
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> userFrame.dispose());
        buttonPanel.add(closeButton);

        // Add the panel at the bottom
        userFrame.add(buttonPanel, BorderLayout.SOUTH);

        // Set up cell renderers/editors for the two "action" columns
        userTable.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer());
        userTable.getColumnModel().getColumn(3).setCellEditor(new ButtonEditor(userTable));
        userTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        userTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(userTable));

        // Make table cells uneditable (other than the buttons)
        userTable.setDefaultEditor(Object.class, null);

        // Finally, display the user management window
        userFrame.setVisible(true);
    }

    private void showAddUserDialog(DefaultTableModel userTableModel, JFrame parentFrame) {
        // Create text fields
        JTextField usernameField = new JTextField();
        JTextField passwordField = new JTextField();
        JTextField roleField     = new JTextField();

        // Put them in a panel or an Object[] array:
        Object[] message = {
                "Username:", usernameField,
                "Password:", passwordField,
                "Role:", roleField
        };

        int option = JOptionPane.showConfirmDialog(
                parentFrame,
                message,
                "Add New User",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (option == JOptionPane.OK_OPTION) {
            String newUsername = usernameField.getText().trim();
            String newPassword = passwordField.getText().trim();
            String newRole     = roleField.getText().trim();

            serverHandler.addUser(newUsername, newPassword, newRole);

            try {
                Thread.sleep(100);
            } catch (InterruptedException ex) {
                throw new RuntimeException(ex);
            }

            serverHandler.getUsers();

        } else {
            JOptionPane.showMessageDialog(parentFrame, "Failed to add user");
        }
    }




    private void showUpdateSpiceDialog(Spice spice) {
        JTextField nameField = new JTextField(spice.getName());
        JTextField priceField = new JTextField(String.valueOf(spice.getPrice()));
        JTextField quantityField = new JTextField(String.valueOf(spice.getStock()));

        Object[] message = {
                "Name:", nameField,
                "Price:", priceField,
                "Quantity:", quantityField
        };

        int option = JOptionPane.showConfirmDialog(null, message, "Update Spice", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String newName = nameField.getText();
            double newPrice = Double.parseDouble(priceField.getText());
            int newQuantity = Integer.parseInt(quantityField.getText());

            serverHandler.updateSpice(spice.getName(), newName, newQuantity, newPrice);
        }
    }

    private void showUpdateUserDialog(User user, JFrame userFrame) {
        JTextField usernameField = new JTextField(user.getUsername());
        JTextField passwordField = new JTextField(user.getPassword());
        JTextField roleField = new JTextField(user.getRole());

        Object[] message = {
                "Username:", usernameField,
                "Password:", passwordField,
                "Role:", roleField
        };

        int option = JOptionPane.showConfirmDialog(null, message, "Update User", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String newUsername = usernameField.getText();
            String newPassword = passwordField.getText();
            String newRole = roleField.getText();

            serverHandler.updateUser(user.getUsername(), newUsername, newPassword, newRole);
            userFrame.dispose();
        }
    }


    private void showCreateSpiceDialog() {
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();

        Object[] message = {
                "Spice Name:", nameField,
                "Price:", priceField,
                "Quantity:", quantityField
        };

        int option = JOptionPane.showConfirmDialog(null, message,
                "Add Spice", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int qty = Integer.parseInt(quantityField.getText());
            // Send to server
            serverHandler.addSpice(name, qty, price);
            // Optionally refresh the table
            serverHandler.getSpices();
        }
    }

    private void showUsersTable() {
        serverHandler.getUsers();
    }

    private void showCartTable() {
        String username = userModel.getUsername();
        serverHandler.getUserCart(username);
    }

    private void showTransactionsTable() {
        String username = userModel.getUsername();
        serverHandler.getUserTransactions(username);
    }

    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof JButton) {
                return (JButton) value;
            }
            return this;
        }
    }

    private class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private JTable table;

        public ButtonEditor(JTable table) {
            super(new JTextField());
            this.table = table;
            button = new JButton();
            button.setOpaque(true);

            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            if (value instanceof JButton) {
                button = (JButton) value;
            }
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return button;
        }
    }


}
