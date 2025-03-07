package client;

import client.controller.MainController;
import client.view.DashboardView;
import client.view.components.NavbarView;
import common.Logger;
import common.XMLHelper;
import common.model.Spice;
import common.model.User;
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
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;

public class Serverhandler {
    private static String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;
    private PrintWriter out;
    private BufferedReader in;
    private Socket socket;
    private MainController mainController;
    private final Logger log = new Logger(this.getClass().getName());

    public void connect(String username, String password, String ipAddress) {
        try {
            SERVER_ADDRESS = ipAddress;
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(createLoginStringXML(username, password));
            log.info("Sending: " + createLoginStringXML(username, password));

            String loginRes = in.readLine();
            log.info("Receiving: " + loginRes);

            String role = getRole(loginRes);
            if (role == null) {
                String errorMessage = getLoginErrorMessage(loginRes); // Extracts a more specific error message
                mainController.getMainView().getLoginView().showMessage(errorMessage);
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
            mainController.getDashboardController().addViewTransactionsListener(updatedView);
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
                } catch (SocketException se) {
                    System.out.println("Server connection lost");
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null, "Server connection has been lost. Redirecting to login...", "Connection Lost", JOptionPane.WARNING_MESSAGE);
                        mainController.getMainView().redirect(Routes.LOGIN); // Redirect to log in
                    });
                } catch (Exception e) {
                    System.out.println("Server gone byebye");
                }
            });
            listenerThread.start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error connecting to the server, server may be offline...", "Connection Error", JOptionPane.WARNING_MESSAGE);
            System.out.println(e);
        }
    }

    /**
     * Extracts specific login error messages from the server response.
     */
    private String getLoginErrorMessage(String loginRes) {
        if (loginRes.contains("User already logged in")) {
            return "This account is already logged in on another device.";
        } else if (loginRes.contains("Incorrect password")) {
            return "Incorrect password. Please try again.";
        } else if (loginRes.contains("User does not exist")) {
            return "No account found with this username.";
        }
        return "Login failed. Please check your credentials.";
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
                case "transactions":
                    return parseTransactions(doc);
                case "users":
                    return parseUsers(doc);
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

    public void logout(String username) {
        try {
            System.out.println("Attempting to log out " + username);
            // Build <request><logout><username>...</username></logout></request>
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element logoutEl = doc.createElement("logout");
            Element userEl = XMLHelper.createTextElement(doc, "username", username);
            logoutEl.appendChild(userEl);
            root.appendChild(logoutEl);
            doc.appendChild(root);

            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending logout request: " + xmlString);
            out.println(xmlString);

            // Optionally read a response here, e.g., in.readLine();
        } catch (Exception e) {
            log.error("Error logging out user: " + e.getMessage());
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
        //1. Extract cart items from the <response><cart>... or <spices>... element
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

        //2. Schedule the UI update on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            //3. Use the dashboard controller method that specifically updates the cart table
            mainController.getDashboardController().updateCartTable(cartItems);
        });

        return null;
    }

    private String parseTransactions(Document doc) {
        //1. Extract transaction items
        NodeList orderNodes = doc.getElementsByTagName("order");
        List<Spice> transactionItems = new ArrayList<>();

        for (int i = 0; i < orderNodes.getLength(); i++) {
            Element orderElement = (Element) orderNodes.item(i);
            Element spiceElement = (Element) orderElement.getElementsByTagName("spice").item(0);

            // Extract order details
            String name = spiceElement.getElementsByTagName("name").item(0).getTextContent();
            double price = Double.parseDouble(spiceElement.getElementsByTagName("price").item(0).getTextContent());
            int quantity = Integer.parseInt(spiceElement.getElementsByTagName("quantity").item(0).getTextContent());

            // Extract new fields: Username & Status
            String username = orderElement.getElementsByTagName("user").item(0).getTextContent();
            String status = orderElement.getElementsByTagName("status").item(0).getTextContent();

            // Add new parameters to the Spice object
            transactionItems.add(new Spice(name, price, quantity, username, status));
        }

        //2. Schedule the UI update on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            //3. Use the dashboard controller method that specifically updates the cart table
            mainController.getDashboardController().updateTransactionsTable(transactionItems);
        });

        return null;
    }


    private String parseUsers(Document doc) {
        NodeList userNodes = doc.getElementsByTagName("user");
        List<User> users = new ArrayList<>();

        for (int i = 0; i < userNodes.getLength(); i++) {
            Element userElement = (Element) userNodes.item(i);
            String username = userElement.getElementsByTagName("username").item(0).getTextContent();
            String password = userElement.getElementsByTagName("password").item(0).getTextContent();
            String role = userElement.getElementsByTagName("role").item(0).getTextContent();

            users.add(new User(username, password, role));
        }

        SwingUtilities.invokeLater(() -> {
            mainController.getDashboardController().updateUsersTable(users);
        });
        return null;
    }

    public void setController(MainController controller) {
        this.mainController = controller;
    }

    public void addToCart(String username, Spice spice) {
        try {
            Document doc = XMLHelper.createDocument();

            Element root = doc.createElement("request");
            Element addOrderEl = doc.createElement("addToCart");

            Element orderEl = doc.createElement("order");
            Element userEl = XMLHelper.createTextElement(doc, "user", username);
            Element spiceEl = doc.createElement("spice");

            Element nameEl = XMLHelper.createTextElement(doc, "name", spice.getName());
            Element priceEl = XMLHelper.createTextElement(doc, "price", String.valueOf(spice.getPrice()));
            Element qtyEl = XMLHelper.createTextElement(doc, "quantity", String.valueOf(spice.getStock()));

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

    public void getUserTransactions(String username) {
        try {
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element getCartEl = doc.createElement("getUserTransactions");
            Element userEl = XMLHelper.createTextElement(doc, "username", username);
            getCartEl.appendChild(userEl);
            root.appendChild(getCartEl);
            doc.appendChild(root);

            String req = XMLHelper.convertDocumentToString(doc);
            log.info("Sending: " + req);
            out.println(req);

        } catch (Exception e) {
            log.error("Error getting transactions: " + e.toString());
        }
    }

    public void getUsers() {
        try {
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element getCartEl = doc.createElement("getUsers");
            root.appendChild(getCartEl);
            doc.appendChild(root);

            String req = XMLHelper.convertDocumentToString(doc);
            log.info("Sending: " + req);
            out.println(req);

        } catch (Exception e) {
            log.error("Error getting users: " + e.toString());
        }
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

    public void updateOrderStatus(Spice spice, boolean approve) {
        try {
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element updateOrderEl = doc.createElement("updateOrderStatus");

            // Order details
            Element userEl = XMLHelper.createTextElement(doc, "username", spice.getUsername());
            Element spiceNameEl = XMLHelper.createTextElement(doc, "spice", spice.getName());
            Element statusEl = XMLHelper.createTextElement(doc, "status", approve ? "Approved" : "Denied");

            // Append details to the request
            updateOrderEl.appendChild(userEl);
            updateOrderEl.appendChild(spiceNameEl);
            updateOrderEl.appendChild(statusEl);
            root.appendChild(updateOrderEl);
            doc.appendChild(root);

            // Convert to XML string and send
            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending order update request: " + xmlString);
            out.println(xmlString);
        } catch (Exception e) {
            log.error("Error updating order status: " + e.toString());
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

    public boolean addUser(String username, String password, String role) {
        try {
            // 1) Build an XML <request><addUser>... doc
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("request");
            Element addUserEl = doc.createElement("addUser");
            Element userEl = doc.createElement("user");

            // Example: <username>..., <password>..., <role>...
            Element usernameEl = XMLHelper.createTextElement(doc, "username", username);
            Element passwordEl = XMLHelper.createTextElement(doc, "password", password);
            Element roleEl     = XMLHelper.createTextElement(doc, "role", role);

            userEl.appendChild(usernameEl);
            userEl.appendChild(passwordEl);
            userEl.appendChild(roleEl);

            addUserEl.appendChild(userEl);
            root.appendChild(addUserEl);
            doc.appendChild(root);

            // 2) Convert to string & send
            String xmlString = XMLHelper.convertDocumentToString(doc);
            out.println(xmlString);


            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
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

    public void updateUser(String oldUsername, String newUsername, String newPassword, String newRole) {
        try {
            Document doc = XMLHelper.createDocument();

            // Create XML request
            Element root = doc.createElement("request");
            Element updateUserEl = doc.createElement("updateUser");
            Element spiceEl = doc.createElement("user");

            Element oldNameEl = XMLHelper.createTextElement(doc, "oldUsername", oldUsername);
            Element newNameEl = XMLHelper.createTextElement(doc, "username", newUsername);
            Element newpassEl = XMLHelper.createTextElement(doc, "password", newPassword);
            Element newRoleEl = XMLHelper.createTextElement(doc, "role", newRole);

            spiceEl.appendChild(oldNameEl);
            spiceEl.appendChild(newNameEl);
            spiceEl.appendChild(newpassEl);
            spiceEl.appendChild(newRoleEl);
            updateUserEl.appendChild(spiceEl);
            root.appendChild(updateUserEl);
            doc.appendChild(root);

            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending update request: " + xmlString);
            out.println(xmlString);

            Thread.sleep(100);

            getUsers();

        } catch (Exception e) {
            log.error("Error updating user: " + e.toString());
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

    public void deleteUser(String username) {
        try {
            Document doc = XMLHelper.createDocument();

            // Create <request> root
            Element root = doc.createElement("request");

            // Create <deleteSpice> element
            Element deleteUserEl = doc.createElement("deleteUser");

            // Create <name> element
            Element usernameEl = XMLHelper.createTextElement(doc, "username", username);

            deleteUserEl.appendChild(usernameEl);
            root.appendChild(deleteUserEl);
            doc.appendChild(root);

            // Convert to XML string and send request
            String xmlString = XMLHelper.convertDocumentToString(doc);
            log.info("Sending delete request: " + xmlString);
            out.println(xmlString);

            // Refresh spices list after deletion
            Thread.sleep(100);
            getUsers();

        } catch (Exception e) {
            log.error("Error deleting user: " + e.toString());
        }
    }
}