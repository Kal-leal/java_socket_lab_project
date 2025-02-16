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

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Logger logger = new Logger(this.getClass().getName());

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
                case "getUsers":
                    return XMLManager.readXMLData("data/users.xml");
                case "getUser":
                    return XMLManager.readXMLData("data/users.xml");
                case "addUser":
                    return XMLManager.addUser(doc);
                case "deleteuser":
                    return "";
                case "updateuser":
                    return "";
                case "getSpices":
                    return XMLManager.readXMLData("data/spices.xml");
                case "getSpice":
                    return "";
                case "addSpice":
                    return XMLManager.addSpice(doc);
                case "deleteSpice":
                    return XMLManager.addSpice(doc);
                case "updateSpice":
                    return "";
                case "getOrders":
                    return XMLManager.readXMLData("data/spices.xml");
                case "getOrder":
                    return "";
                case "addOrder":
                    return XMLManager.addSpice(doc);
                case "deleteOrder":
                    return XMLManager.addSpice(doc);
                case "updateOrder":
                    return "";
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
        String role;
        for (int i = 0; i < users.getLength(); i++) {
            Element userElement = (Element) users.item(i);
            String storedUsername = userElement.getElementsByTagName("username").item(0).getTextContent();
            String storedPassword = userElement.getElementsByTagName("password").item(0).getTextContent();
            if (storedUsername.equals(username) && storedPassword.equals(password)) {
                role = userElement.getElementsByTagName("role").item(0).getTextContent();
                return XMLManager.createLoginResXML("ok", role);
            }
        }
        return XMLManager.createLoginResXML("fail", "");
    }


}