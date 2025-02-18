package client.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class NavbarView extends JPanel {
    private final JLabel usernameLabel;
    private final JButton btnViewCart = new JButton("View Cart");
    private final JButton btnLogout;
    private final JButton btnTransaction;
    private final JButton btnAddSpice = new JButton("Add Spice");

    private final JButton btnUsers = new JButton("Users");

    public NavbarView(boolean isAdmin) {
        setLayout(new BorderLayout());
        JPanel leftPanel = new JPanel(new FlowLayout());
        usernameLabel = new JLabel();
        leftPanel.add(usernameLabel);

        JPanel rightPanel = new JPanel(new FlowLayout());

        if(isAdmin){
            rightPanel.add(btnUsers);
            btnTransaction = new JButton("All Transactions");
            rightPanel.add(btnAddSpice);
        } else {
            btnTransaction = new JButton("My Transactions");
            rightPanel.add(btnViewCart);
        }
        btnLogout = new JButton("Logout");
        rightPanel.add(btnTransaction);
        rightPanel.add(btnLogout);

        // Add left and right panels to the navbar panel (BorderLayout)
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.EAST);

    }

    public void setUsername(String username) {
        usernameLabel.setText("Hello, " + username + "!");

    }

    public void addLogoutActionListener(ActionListener listener) {
        btnLogout.addActionListener(listener);
    }

    public void addViewCartActionListener(ActionListener listener) {
        btnViewCart.addActionListener(listener);
    }

    public void addViewTransactionsActionListener(ActionListener listener) {
        btnTransaction.addActionListener(listener);
    }

    public void addAddSpiceActionListener(ActionListener listener) {
        btnAddSpice.addActionListener(listener);
    }

    public void addViewUsersActionListener(ActionListener listener) {
        btnUsers.addActionListener(listener);
    }
}