package client;

import client.controller.ClientController;
import client.model.ClientModel;
import client.view.ClientView;

public class Client {
    public static void main(String[] args) {
        ClientView view = new ClientView();
        ClientModel model = new ClientModel();
        ClientController controller = new ClientController(model, view);
        view.setController(controller);
    }
}
