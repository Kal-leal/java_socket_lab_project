package client.view;

import client.Routes;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainView extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel cardPanel;
    private final LoginView loginView;
    private final DashboardView dashboardView;

    public MainView() {
        setTitle("Bromarket");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // Create the CardLayout
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        dashboardView = new DashboardView();
        loginView = new LoginView(this, cardLayout, cardPanel);

        // Add the pages (panels) to the card panel
        cardPanel.add(loginView, Routes.LOGIN.getRoute());
        cardPanel.add(dashboardView, Routes.DASHBOARD.getRoute());

        setLayout(new BorderLayout());
        add(cardPanel, BorderLayout.CENTER);

        // Show the login page by default
        cardLayout.show(cardPanel, Routes.LOGIN.getRoute());
        setVisible(true);
    }

    public void displayResponse(String response) {

    }

    public LoginView getLoginView() {
        return loginView;
    }

    public DashboardView getDashboardView() {
        return dashboardView;
    }

    public void redirect(Routes name) {
        cardLayout.show(cardPanel, name.getRoute());
    }
}