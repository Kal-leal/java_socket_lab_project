package client.controller;

import client.Serverhandler;
import client.model.UserModel;
import client.view.MainView;

public class MainController {

    private final UserModel userModel = new UserModel();
    private final Serverhandler serverhandler;
    private final MainView mainView;
    private final LoginController loginController;
    private final DashboardController dashboardController;

    public UserModel getUserModel() {
        return userModel;
    }

    public Serverhandler getServerhandler() {
        return serverhandler;
    }

    public MainView getMainView() {
        return mainView;
    }

    public LoginController getLoginController() {
        return loginController;
    }

    public DashboardController getDashboardController() {
        return dashboardController;
    }

    public MainController(Serverhandler serverhandler, MainView mainView) {
        this.mainView = mainView;
        this.serverhandler = serverhandler;
        loginController = new LoginController(mainView, userModel, serverhandler);
        dashboardController = new DashboardController(mainView, userModel, serverhandler);
    }

    public void addMainView(MainView mainView){

    }

}
