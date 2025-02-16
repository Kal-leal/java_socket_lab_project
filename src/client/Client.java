package client;

import client.controller.MainController;
import client.view.MainView;

import javax.swing.*;

public class Client {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainView view = new MainView();
            Serverhandler serverhandler = new Serverhandler();
            MainController controller = new MainController(serverhandler, view);
            serverhandler.setController(controller);
        });

    }
}
