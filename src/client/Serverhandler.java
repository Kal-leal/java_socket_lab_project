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
            mainController.getDashboardController().addAdminListeners(updatedView);
            mainController.getDashboardController().addViewCartListener(updatedView);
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
                case "cart":
                    return parseCart(doc);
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

    public List<Spice> getLatestSpices() {
        return mainController.getDashboardController().getCurrentSpices();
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

        SwingUtilities.invokeLater(() -> {
            mainController.getDashboardController().updateSpicesTable(spices);
        });

        return null;
    }

    private String parseCart(Document doc) {
        // 1. Extract cart items from the <response><cart>... or <spices>... element
        NodeList orderNodes = doc.getElementsByTagName("order");
        List<Spice> cartItems = new ArrayList<>();

        for (int i = 0; i < orderNodes.getLength(); i++) {
            Element orderElement = (Element) orderNodes.item(i);
            Element spiceElement = (Element) orderElement.getElementsByTagName("spice").item(0);

            String name = spiceElement.getElementsByTagName("name").item(0).getTextContent();
            double price = Double.parseDouble(spiceElement.getElementsByTagName("price").item(0).getTextContent());
            int quantity = Integer.parseInt(spiceElement.getElementsByTagName("quantity").item(0).getTextContent());

            cartItems.add(new Spice(name, price, quantity));
        }

        // 2. Schedule the UI update on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            // 3. Use the dashboard controller method that specifically updates the cart table
            mainController.getDashboardController().updateCartTable(cartItems);
        });

        // We don't need to return anything other than "null" for consistency
        return null;
    }

    public void setController(MainController controller) {
        this.mainController = controller;
    }

    public void addToCart(String username, Spice spice) {
        try {
            Document doc = XMLHelper.createDocument();

            // Create <request> root
            Element root = doc.createElement("request");

            // Create <addOrder> element
            Element addOrderEl = doc.createElement("addToCart");

            // Create <order> element
            Element orderEl = doc.createElement("order");

            // Add <user> element
            Element userEl = XMLHelper.createTextElement(doc, "user", username);

            // Add <spice> element with its details
            Element spiceEl = doc.createElement("spice");

            Element nameEl = XMLHelper.createTextElement(doc, "name", spice.getName());
            Element priceEl = XMLHelper.createTextElement(doc, "price", String.valueOf(spice.getPrice()));
            Element qtyEl = XMLHelper.createTextElement(doc, "quantity", String.valueOf(spice.getStock()));

            // Append elements correctly
            spiceEl.appendChild(nameEl);
            spiceEl.appendChild(priceEl);
            spiceEl.appendChild(qtyEl);
            orderEl.appendChild(userEl);
            orderEl.appendChild(spiceEl);
            addOrderEl.appendChild(orderEl);
            root.appendChild(addOrderEl);
            doc.appendChild(root);

            // Convert to XML string and send request
            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending add to cart request: " + xmlString);
            out.println(xmlString);

        } catch (Exception e) {
            log.error("Error adding to cart: " + e.toString());
        }
    }

    public void getUserCart(String username) {
        try {
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element getCartEl = doc.createElement("getUserCart");
            Element userEl = XMLHelper.createTextElement(doc, "username", username);
            getCartEl.appendChild(userEl);
            root.appendChild(getCartEl);
            doc.appendChild(root);

            String req = XMLHelper.convertDocumentToString(doc);
            log.info("Sending: " + req);
            out.println(req);

        } catch (Exception e) {
            log.error("Error getting cart: " + e.toString());
        }
    }

    //parse cart items from the XML response
    private List<Spice> parseCartItems(String response) {
        List<Spice> cartItems = new ArrayList<>();
        try {
            Document doc = XMLHelper.convertStringToDocument(response);
            NodeList spiceNodes = doc.getElementsByTagName("spice");

            for (int i = 0; i < spiceNodes.getLength(); i++) {
                Element spiceElement = (Element) spiceNodes.item(i);
                String name = spiceElement.getElementsByTagName("name").item(0).getTextContent();
                double price = Double.parseDouble(spiceElement.getElementsByTagName("price").item(0).getTextContent());
                int quantity = Integer.parseInt(spiceElement.getElementsByTagName("quantity").item(0).getTextContent());

                cartItems.add(new Spice(name, price, quantity));
            }
        } catch (Exception e) {
            log.error("Error parsing cart items: " + e.toString());
        }
        return cartItems;
    }

    public void deleteOrder(String username, String spiceName) {
        try {
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element deleteOrderEl = doc.createElement("deleteOrder");
            Element userEl = XMLHelper.createTextElement(doc, "username", username);
            Element nameEl = XMLHelper.createTextElement(doc, "name", spiceName);
            deleteOrderEl.appendChild(userEl);
            deleteOrderEl.appendChild(nameEl);
            root.appendChild(deleteOrderEl);
            doc.appendChild(root);

            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending delete request: " + xmlString);
            out.println(xmlString);
        } catch (Exception e) {
            log.error("Error deleting order: " + e.toString());
        }
    }

    public void checkoutCart(String username) {
        try {
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element checkoutEl = doc.createElement("checkoutCart");
            Element userEl = XMLHelper.createTextElement(doc, "username", username);
            checkoutEl.appendChild(userEl);
            root.appendChild(checkoutEl);
            doc.appendChild(root);

            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending checkout request: " + xmlString);
            out.println(xmlString);
        } catch (Exception e) {
            log.error("Error checking out cart: " + e.toString());
        }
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

    public void addSpice(String name, int quantity, double price) {
        try {
            System.out.println("Adding spice...");
            Document doc = XMLHelper.createDocument();

            Element root = doc.createElement("request");
            Element addSpiceEl = doc.createElement("addSpice");
            Element spiceEl = doc.createElement("spice");

            Element nameEl = XMLHelper.createTextElement(doc, "name", name);
            Element priceEl = XMLHelper.createTextElement(doc, "price", String.valueOf(price));
            Element qtyEl = XMLHelper.createTextElement(doc, "quantity", String.valueOf(quantity));

            spiceEl.appendChild(nameEl);
            spiceEl.appendChild(priceEl);
            spiceEl.appendChild(qtyEl);

            addSpiceEl.appendChild(spiceEl);
            root.appendChild(addSpiceEl);
            doc.appendChild(root);

            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending to server: " + xmlString);
            out.println(xmlString);

        } catch (Exception e) {
            log.error(e.toString());
        }
    }

    public void updateSpice(String oldName, String newName, int quantity, double price) {
        try {
            Document doc = XMLHelper.createDocument();

            // Create XML request
            Element root = doc.createElement("request");
            Element updateSpiceEl = doc.createElement("updateSpice");
            Element spiceEl = doc.createElement("spice");

            Element oldNameEl = XMLHelper.createTextElement(doc, "oldName", oldName);
            Element newNameEl = XMLHelper.createTextElement(doc, "name", newName);
            Element priceEl = XMLHelper.createTextElement(doc, "price", String.valueOf(price));
            Element qtyEl = XMLHelper.createTextElement(doc, "quantity", String.valueOf(quantity));

            spiceEl.appendChild(oldNameEl);
            spiceEl.appendChild(newNameEl);
            spiceEl.appendChild(priceEl);
            spiceEl.appendChild(qtyEl);
            updateSpiceEl.appendChild(spiceEl);
            root.appendChild(updateSpiceEl);
            doc.appendChild(root);

            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending update request: " + xmlString);
            out.println(xmlString);

            Thread.sleep(100);

            getSpices();

        } catch (Exception e) {
            log.error("Error updating spice: " + e.toString());
        }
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

    public void deleteSpice(String name) {
        try {
            Document doc = XMLHelper.createDocument();

            // Create <request> root
            Element root = doc.createElement("request");

            // Create <deleteSpice> element
            Element deleteSpiceEl = doc.createElement("deleteSpice");

            // Create <name> element
            Element nameEl = XMLHelper.createTextElement(doc, "name", name);

            deleteSpiceEl.appendChild(nameEl);
            root.appendChild(deleteSpiceEl);
            doc.appendChild(root);

            // Convert to XML string and send request
            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending delete request: " + xmlString);
            out.println(xmlString);

            // Refresh spices list after deletion
            Thread.sleep(100);
            getSpices();

        } catch (Exception e) {
            log.error("Error deleting spice: " + e.toString());
        }
    }

}

