package client.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class NavbarView extends JPanel {
    private final JLabel usernameLabel;
    private final JButton btnCart;
    private final JButton btnLogout;
    private final JButton btnTransaction;

    public NavbarView() {
        setLayout(new BorderLayout());
        JPanel leftPanel = new JPanel(new FlowLayout());
        usernameLabel = new JLabel();
        leftPanel.add(usernameLabel);

        JPanel rightPanel = new JPanel(new FlowLayout());
        btnCart = new JButton("Cart");
        btnLogout = new JButton("Logout");
        btnTransaction = new JButton("Transactions");
        rightPanel.add(btnCart);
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
}