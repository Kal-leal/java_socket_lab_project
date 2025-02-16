package client;

import client.controller.MainController;
import client.view.DashboardView;
import client.view.components.NavbarView;
import common.Logger;
import common.XMLHelper;
import common.model.Spice;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import javax.swing.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Serverhandler {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;
    private PrintWriter out;
    private BufferedReader in;
    private Socket socket;
    private MainController mainController;
    private final Logger log = new Logger(this.getClass().getName());

    public void connect(String username, String password) {
        try {
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(createLoginStringXML(username, password));
            log.info("Sending: " + createLoginStringXML(username, password));

            String loginRes = in.readLine();
            log.info("Receiving: " + loginRes);

            String role = getRole(loginRes);
            if (role == null) {
                mainController.getMainView().getLoginView().showMessage("Incorrect username/password");
                return;
            }
            boolean isAdmin = role.equals("admin");
            mainController.getUserModel().setUser(username, isAdmin);
            mainController.getUserModel().setLoggedIn(true);
            mainController.getMainView().getDashboardView().getNavbarView().setUsername(username);
            NavbarView updatedView = mainController.getMainView().getDashboardView().setIsAdmin(isAdmin);
            mainController.getDashboardController().addLogoutListener(updatedView);
            Thread listenerThread = new Thread(() -> {
                String request = "";
                try {
                    log.info("Starting to listen for updates on " + SERVER_ADDRESS + ":" + SERVER_PORT);
                    while ((request = in.readLine()) != null) {
                        if (request.startsWith("<response>")) {
                            log.info("Received from socket " + socket.getPort() + " : " + request);
                            String response = processRequest(request);
                            if (response != null) {
                                out.println(response);
                                log.info("Sent to socket " + socket.getPort() + " : " + response);
                            }
                        }
                    }
                } catch (Exception e) {
                    System.out.println(e);
                }
            });
            listenerThread.start();

        } catch (IOException e) {
            System.out.println(e);
        }
    }

    private String processRequest(String request) {
        try {
            Document doc = XMLHelper.convertStringToDocument(request);
            String operation = doc.getDocumentElement().getFirstChild().getNodeName();

            // Process different operations
            switch (operation) {
                case "spices":
                    return parseSpices(doc);
                case "status":
                    return null;
                default:
                    return "<response><status>error</status><message>Invalid operation</message></response>";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }

    private String parseSpices(Document doc) {
        NodeList spiceNodes = doc.getElementsByTagName("spice");
        List<Spice> spices = new ArrayList<>();

        for (int i = 0; i < spiceNodes.getLength(); i++) {
            Element spiceElement = (Element) spiceNodes.item(i);
            String name = spiceElement.getElementsByTagName("name").item(0).getTextContent();
            String quantityText = spiceElement.getElementsByTagName("quantity").item(0).getTextContent();
            int quantity = Integer.parseInt(quantityText);
            double price = Double.parseDouble(spiceElement.getElementsByTagName("price").item(0).getTextContent());
            Spice spice = new Spice(name, price, quantity);
            spices.add(spice);
        }
        mainController.getDashboardController().updateSpicesTable(spices);
        return null;
    }


    public void setController(MainController controller) {
        this.mainController = controller;
    }

    public String sendRequest(String req) {
        out.println(req);
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Document createLogin(String username, String password) {
        Document document = null;
        try {
            DocumentBuilderFactory docBuilderFactory = DocumentBuilderFactory.newDefaultInstance();
            DocumentBuilder documentBuilder = docBuilderFactory.newDocumentBuilder();
            document = documentBuilder.newDocument();

            Element root = document.createElement("login");
            document.appendChild(root);

            Element user = document.createElement("username");
            Text txtData = document.createTextNode(username);
            user.appendChild(txtData);

            Element pass = document.createElement("password");
            txtData = document.createTextNode(password);
            pass.appendChild(txtData);

            root.appendChild(user);
            root.appendChild(pass);

            return document;
        } catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        }
    }

    public String getRole(String res) {
        try {
            Document doc = XMLHelper.convertStringToDocument(res);
            String operation = doc.getDocumentElement().getFirstChild().getNodeName();
            String status = doc.getElementsByTagName("status").item(0).getTextContent();
            String role = doc.getElementsByTagName("role").item(0).getTextContent();
            if (operation.equals("login") && status.equals("ok")) {
                return role;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    private String createLoginStringXML(String username, String password) {
        try {
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element login = doc.createElement("login");
            Element user = XMLHelper.createTextElement(doc, "username", username);
            Element pass = XMLHelper.createTextElement(doc, "password", password);
            login.appendChild(user);
            login.appendChild(pass);
            root.appendChild(login);
            doc.appendChild(root);
            return XMLHelper.convertDocumentToString(doc);
        } catch (Exception e) {
            log.error(e.toString());
        }
        return null;

    }

    private String createAddSpiceXML(String spiceName) {
        return "<addSpice><name>" + spiceName + "</name></addSpice>";
    }

    public void getSpices() {
        try {
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element spices = doc.createElement("getSpices");
            root.appendChild(spices);
            doc.appendChild(root);

            String req = XMLHelper.convertDocumentToString(doc);
            log.info("Sending: " + req);
            out.println(req);

        } catch (Exception e) {
            log.error(e.toString());
        }

    }
}

