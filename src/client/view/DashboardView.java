package client.view;

import client.view.components.NavbarView;
import client.view.components.SpicesView;

import javax.swing.*;
import java.awt.*;

public class DashboardView extends JPanel {
    private final SpicesView spicesView;
    private final NavbarView navbarView;
    private boolean isAdmin = false;
    public NavbarView getNavbarView() {
        return navbarView;
    }

    public SpicesView getSpicesView() {
        return spicesView;
    }

    public DashboardView(CardLayout cardLayout, JPanel cardPanel) {
        setLayout(new BorderLayout());
        JLabel lblWelcome = new JLabel("Welcome, Admin!", JLabel.CENTER);
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        navbarView = new NavbarView(isAdmin);
        spicesView = new SpicesView();
        add(navbarView, BorderLayout.NORTH);
        add(spicesView, BorderLayout.CENTER);
    }

    public NavbarView setIsAdmin(boolean isAdmin){
        this.isAdmin = isAdmin;
        remove(navbarView);
        NavbarView newNavBarView = new NavbarView(isAdmin);
        add(newNavBarView, BorderLayout.NORTH);
        revalidate();
        repaint();
        return newNavBarView;
    }

}