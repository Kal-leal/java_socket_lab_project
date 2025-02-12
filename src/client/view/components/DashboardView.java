package client.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DashboardView extends JPanel {

    // Declare components for the welcome panel
    private final JButton btnLogout;
    private final NavbarView navbarView;

    public NavbarView getNavbarView() {
        return navbarView;
    }

    public DashboardView(CardLayout cardLayout, JPanel cardPanel) {
        setLayout(new BorderLayout());
        // Create components for the welcome panel
        JLabel lblWelcome = new JLabel("Welcome, Admin!", JLabel.CENTER);
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        btnLogout = new JButton("Logout");
        navbarView = new NavbarView();

        // Add components to the welcome panel
        add(navbarView, BorderLayout.NORTH);
        add(lblWelcome, BorderLayout.CENTER);
    }

}