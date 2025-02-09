package client.controller;

import java.io.*;
import java.net.Socket;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import client.model.ClientModel;
import client.view.ClientView;
import org.w3c.dom.*;

public class ClientController {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;
    private ClientModel model;
    private ClientView view;

    public ClientController(ClientModel model, ClientView view) {
        this.model = model;
        this.view = view;
    }

    public void login(String username) {
        if (username.isEmpty()) {
            view.displayResponse("Username cannot be empty!");
            return;
        }
        String requestXML = createLoginXML(username);
        String response = sendRequest(requestXML);
        view.displayResponse(response);
        if (response.contains("<status>success</status>")) {
            model.setUsername(username);
            model.setLoggedIn(true);
        }
    }

    public void viewSpices() {
        if (!model.isLoggedIn()) {
            view.displayResponse("Please login first.");
            return;
        }
        String requestXML = "<getSpices/>";
        String response = sendRequest(requestXML);
        view.displayResponse(response);
    }

    public void addSpice(String spiceName) {
        if (!model.isLoggedIn()) {
            view.displayResponse("Please login first.");
            return;
        }
        if (spiceName.isEmpty()) {
            view.displayResponse("Spice name cannot be empty!");
            return;
        }
        String requestXML = createAddSpiceXML(spiceName);
        String response = sendRequest(requestXML);
        view.displayResponse(response);
    }

    private String sendRequest(String xmlRequest) {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.println(xmlRequest);
            return in.readLine();
        } catch (IOException e) {
            return "Error: Unable to connect to server.";
        }
    }

    private String createLoginXML(String username) {
        return "<login><username>" + username + "</username></login>";
    }

    private String createAddSpiceXML(String spiceName) {
        return "<addSpice><name>" + spiceName + "</name></addSpice>";
    }
}
