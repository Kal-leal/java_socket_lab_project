package server;

import common.Logger;
import common.XMLHelper;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Logger logger = new Logger(this.getClass().getName());

      //track all logged in users
      private static final Set<String> loggedInUsers = Collections.synchronizedSet(new HashSet<>());

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String request;
            while ((request = in.readLine()) != null) {
                logger.info("Received from socket " + socket.getPort() + " : " + request);
                String response = processRequest(request);
                if (response != null) {
                    out.println(response);
                    logger.info("Sent to socket " + socket.getPort() + " : " + response);
                }
            }
        } catch (IOException e) {
            logger.error("Client connection error: " + e.getMessage());
        }
    }

     /**
     * It process the client's XML request and return a corresponsing response
     * Read and analyze the XML message (client request) and XMLManager handle the request.
     * @param request The XML format
     * @return The response as XML string
     */
    private String processRequest(String request) {
        try {
            Document doc = XMLHelper.convertStringToDocument(request);
            String operation = doc.getDocumentElement().getFirstChild().getNodeName();

            // Process different operations
            switch (operation) {
                case "login":
                    return verifyLogin(doc);
                case "logout":
                    return handleLogout(doc);
                case "getUser":
                    return XMLManager.readXMLData("brogrammers-main/data/users.xml");
                case "addUser":
                    return XMLManager.addUser(doc);
                case "deleteUser":
                    return XMLManager.deleteUser(doc);
                case "updateUser":
                    return XMLManager.updateUser(doc);
                case "getSpices":
                    return XMLManager.readXMLData("brogrammers-main/data/spices.xml");
                case "getSpice":
                    return "";
                case "addSpice":
                    return XMLManager.addSpice(doc);
                case "deleteSpice":
                    return XMLManager.deleteSpice(doc);
                case "updateSpice":
                    return XMLManager.updateSpice(doc);
                case "updateOrderStatus":
                    return XMLManager.updateOrderStatus(doc);
                case "getOrders":
                    return XMLManager.readXMLData("brogrammers-main/data/spices.xml");
                case "getOrder":
                    return "";
                case "addOrder":
                    return XMLManager.addSpice(doc);
                case "addToCart":
                    return XMLManager.addToCart(doc);
                case "updateOrder":
                    return "";
                case "status":
                    return null;
                case "getUserCart":
                    return XMLManager.getUserCart(doc);
                case "getUserTransactions":
                    return XMLManager.getUserTransactions(doc);
                case "deleteOrder":
                    return XMLManager.deleteOrder(doc);
                case "getUsers":
                    return XMLManager.getUsers();
                case "checkoutCart":
                    return XMLManager.checkoutCart(doc);
                default:
                    return "<response><status>error</status><message>Invalid operation</message></response>";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }

/**
 * This method verify user account or credentials again from the data stored in XML file.
 * It extracts the username and password, if it user input match with the exisiting account it
 * will return a user's role, otherwise it will response an error message
 * @param doc The XML file containing users credentials
 * @return It will indicate whether the accound being entered is successful or failed.
 */
private String verifyLogin(Document doc) {
    Document usersDoc = XMLManager.readXMLDocument("users");
    NodeList users = usersDoc.getElementsByTagName("user");
    String username = doc.getElementsByTagName("username").item(0).getTextContent();
    String password = doc.getElementsByTagName("password").item(0).getTextContent();

    synchronized (loggedInUsers) {
        if (loggedInUsers.contains(username)) {
            //the user is already logged in somewhere else
            return XMLManager.createLoginResXML("fail", "User already logged in");
        }
    }

    for (int i = 0; i < users.getLength(); i++) {
        Element userElement = (Element) users.item(i);
        String storedUsername = userElement.getElementsByTagName("username").item(0).getTextContent();
        String storedPassword = userElement.getElementsByTagName("password").item(0).getTextContent();
        if (storedUsername.equals(username) && storedPassword.equals(password)) {
            String role = userElement.getElementsByTagName("role").item(0).getTextContent();

            synchronized (loggedInUsers) {
                loggedInUsers.add(username);
            }

            return XMLManager.createLoginResXML("ok", role);
        }
    }
    return XMLManager.createLoginResXML("fail", "");
}

    private String handleLogout(Document doc) {
        // <request><logout><username>bob</username></logout></request>
        String username = doc.getElementsByTagName("username").item(0).getTextContent();
        logger.info("User " + username + " has logged out.");
        synchronized (loggedInUsers) {
            loggedInUsers.remove(username);
        }

        // Return a simple success response
        return "<response><logout><status>ok</status></logout></response>";
    }


}