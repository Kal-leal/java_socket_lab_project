package client.controller;

import client.Routes;
import client.Serverhandler;
import client.model.UserModel;
import client.view.LoginView;
import client.view.MainView;

public class LoginController {

    private final MainView view;
    private final UserModel userModel;
    private final Serverhandler serverhandler;

    public LoginController(MainView view, UserModel userModel, Serverhandler serverhandler) {
        this.view = view;
        this.userModel = userModel;
        this.serverhandler = serverhandler;
        this.view.getLoginView().addLoginListener(e -> handleLogin());
    }

    private void handleLogin() {
        LoginView loginView = view.getLoginView();
        String username = loginView.getUsername();
        String password = loginView.getPassword();
        String ipAddress = loginView.getIpAddress();

        if (username.isEmpty() || password.isEmpty() || ipAddress.isEmpty()) {
            loginView.showMessage("All fields must be filled in.");
            return;
        }

        loginView.clearFields();
        serverhandler.connect(username, password, ipAddress);
        if (userModel.isLoggedIn()) {
            serverhandler.getSpices();
            view.setSize(1000, 500);
            view.setLocationRelativeTo(null);
            view.redirect(Routes.DASHBOARD);
        } else {
            loginView.showMessage("User is already logged in!");
        }

    }
}
