package client.controller;

import client.Routes;
import client.Serverhandler;
import client.model.UserModel;
import client.view.DashboardView;
import client.view.MainView;
import client.view.components.AddToCartButton;
import client.view.components.NavbarView;
import common.model.Spice;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public class DashboardController {
    private final MainView mainView;
    private final UserModel userModel;
    private  DashboardView dashboardView;
    private NavbarView navbarView;
    private final Serverhandler serverHandler;

    public DashboardController(MainView mainView, UserModel userModel, Serverhandler serverHandler) {
        this.mainView = mainView;
        this.userModel = userModel;
        this.serverHandler = serverHandler;
        this.dashboardView = mainView.getDashboardView();
        this.navbarView = mainView.getDashboardView().getNavbarView();
        addLogoutListener(mainView.getDashboardView().getNavbarView());
    }

    public void addLogoutListener(NavbarView view){
        this.navbarView = view;
        view.addLogoutActionListener(e -> logout());
    }

    public void logout() {
        userModel.logout();
        //to fix, try to relogin and you will see components being added twice.
        mainView.redirect(Routes.LOGIN);
        mainView.setSize(500, 300);
        mainView.setLocationRelativeTo(null);
    }

    public void updateSpicesTable(List<Spice> spices) {
        DefaultTableModel tableModel = dashboardView.getSpicesView().getTableModel();
        if (tableModel != null) {
            tableModel.setRowCount(0);
            for (Spice spice : spices) {
                AddToCartButton button = new AddToCartButton(spice.getQuantity());
                tableModel.addRow(new Object[]{spice.getName(), spice.getPrice(), button});
            }
        }

    }
}
