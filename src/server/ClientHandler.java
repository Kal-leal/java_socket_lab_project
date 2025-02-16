package server;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import common.Logger;
import utils.XMLManager;

import javax.swing.text.html.parser.Element;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private static Logger logger = new Logger(Server.class.getName());

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }
/**
 * It handles communication with a connection of client in a separate threads.
 * Reads incoming request, process, and sends response.
 */
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        ){
            String request;
            while ((request = in.readLine()) != null) {
                logger.info("Received from socket " + socket.getPort() + " : " + request);
                String response = processRequest(request);
                out.println(response);
                logger.error("Sent to socket " + socket.getPort() + " : " + response);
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
            DocumentBuilderFactory dFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dFactory.newDocumentBuilder();
            InputStream is = new ByteArrayInputStream(request.getBytes());
            Document doc = dBuilder.parse(is);
            doc.getDocumentElement().normalize();
            
            String operation = doc.getDocumentElement().getNodeName();

            switch (operation) {
                case "login":
                return verifyLogin(doc);
                case "getSpice":
                return XMLManager.readXML("data/spices.xml");
                case "getUsers":
                return XMLManager.readXML("data/users.xml");
                case "addUser":
                return XMLManager.addUser(doc);
                case "addSpice":
                return XMLManager.addSpice(doc);
                default:
                return "<response><status>error</status><message>Invalid operation</message></response?";
            }
        } catch (Exception e) {
            // TODO: handle exception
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
        String useername = doc.getElementsByTagName("username").item(0).getTextContent();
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

