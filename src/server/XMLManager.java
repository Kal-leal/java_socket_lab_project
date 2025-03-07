package server;

import common.Logger;
import common.XMLHelper;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.StringWriter;

public class XMLManager {
    private static final Logger logger = new Logger("XMLManager");

    /**
     * Reads the content of an XML file and returns it as a string.
     *
     * @param filename Path to the XML file.
     * @return The XML content as a string.
     */
    public static String readXMLData(String filename) {
        try {
            File file = new File(filename);
            if (!file.exists()) throw new FileNotFoundException(filename + "not found");

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);
            doc.getDocumentElement().normalize();
            logger.info(XMLHelper.convertDocumentToString(doc));
            return "<response>" + XMLHelper.convertDocumentToString(doc) + "</response>";
        } catch (Exception e) {
            logger.error(e);
            return "<response><status>error</status></response>";
        }
    }

    public static Document readXMLDocument(String filename) {
        try {
            File file = new File("brogrammers-main/data/" + filename + ".xml");
            System.out.println(file.getName());
            if (!file.exists()) throw new FileNotFoundException(filename + "not found");

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);
            doc.getDocumentElement().normalize();
            return doc;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Adds a new user to the users.xml file.
     *
     * @param doc The parsed XML document containing user data.
     * @return XML response indicating success or failure.
     */
    public static String addUser(Document doc) {
        try {
            File file = new File("brogrammers-main/data/users.xml");
            Document userDoc = getOrCreateDocument(file, "users"); // ensure root is <users>

            Element root = userDoc.getDocumentElement(); // root <users>

            // Extract <user> from <request>/<addUser>/<user>
            Element requestEl = doc.getDocumentElement();
            // e.g. <addUser> might be inside <request>
            Element addUserEl = (Element) requestEl.getElementsByTagName("addUser").item(0);
            Element userEl    = (Element) addUserEl.getElementsByTagName("user").item(0);

            if (userEl == null) {
                return "<response><status>error</status><message>Invalid user format</message></response>";
            }

            // Import and append only <user>
            Node importedNode = userDoc.importNode(userEl, true);
            root.appendChild(importedNode);

            // Save back to XML file
            saveXML(userDoc, file);

            return "<response><status>success</status><message>User added successfully</message></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }


    public static String updateUser(Document doc) {
        try {
            File file = new File("brogrammers-main/data/users.xml");
            Document userDoc = getOrCreateDocument(file, "users"); // Ensure root is <users>

            Element root = userDoc.getDocumentElement(); // Root <users>

            // Extract <user> from <request>/<updateUser>
            Element requestEl = doc.getDocumentElement();
            Element updateUserEl = (Element) requestEl.getElementsByTagName("updateUser").item(0);
            Element userEl = (Element) updateUserEl.getElementsByTagName("user").item(0);

            if (userEl == null) {
                return "<response><status>error</status><message>Invalid user format</message></response>";
            }

            // Extract values from incoming update request
            String oldUsername = userEl.getElementsByTagName("oldUsername").item(0).getTextContent();
            String newUsername = userEl.getElementsByTagName("username").item(0).getTextContent();
            String newPassword = userEl.getElementsByTagName("password").item(0).getTextContent();
            String newRole = userEl.getElementsByTagName("role").item(0).getTextContent();

            // Find the existing <user> entry
            NodeList userNodes = root.getElementsByTagName("user");
            for (int i = 0; i < userNodes.getLength(); i++) {
                Element existingUser = (Element) userNodes.item(i);
                String currentUsername = existingUser.getElementsByTagName("username").item(0).getTextContent();

                if (currentUsername.equals(oldUsername)) {
                    // ✅ Update values
                    existingUser.getElementsByTagName("username").item(0).setTextContent(newUsername);
                    existingUser.getElementsByTagName("password").item(0).setTextContent(newPassword);
                    existingUser.getElementsByTagName("role").item(0).setTextContent(newRole);

                    // ✅ Save changes
                    saveXML(userDoc, file);
                    return "<response><status>success</status><message>User updated successfully</message></response>";
                }
            }

            return "<response><status>error</status><message>User not found</message></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }


    /**
     * Adds a new spice to the spices.xml file.
     *
     * @param doc The parsed XML document containing spice data.
     * @return XML response indicating success or failure.
     */
    public static String addSpice(Document doc) {
        try {
            File file = new File("brogrammers-main/data/spices.xml");
            Document spiceDoc = getOrCreateDocument(file, "spices"); // Ensure root is <spices>

            Element root = spiceDoc.getDocumentElement(); // Root <spices>

            // Extract <spice> from within <request>/<addSpice>
            Element requestEl = doc.getDocumentElement();
            Element addSpiceEl = (Element) requestEl.getElementsByTagName("addSpice").item(0);
            Element spiceEl = (Element) addSpiceEl.getElementsByTagName("spice").item(0);

            if (spiceEl == null) {
                return "<response><status>error</status><message>Invalid spice format</message></response>";
            }

            // Import and append only <spice>
            Node importedNode = spiceDoc.importNode(spiceEl, true);
            root.appendChild(importedNode);

            // Save back to XML file
            saveXML(spiceDoc, file);

            return "<response><status>success</status><message>Spice added successfully</message></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }

    public static String updateSpice(Document doc) {
        try {
            File file = new File("brogrammers-main/data/spices.xml");
            Document spiceDoc = getOrCreateDocument(file, "spices"); // Ensure root is <spices>

            Element root = spiceDoc.getDocumentElement(); // Root <spices>

            // Extract <spice> from <request>/<updateSpice>
            Element requestEl = doc.getDocumentElement();
            Element updateSpiceEl = (Element) requestEl.getElementsByTagName("updateSpice").item(0);
            Element spiceEl = (Element) updateSpiceEl.getElementsByTagName("spice").item(0);

            if (spiceEl == null) {
                return "<response><status>error</status><message>Invalid spice format</message></response>";
            }

            // Extract values from incoming update request
            String oldName = spiceEl.getElementsByTagName("oldName").item(0).getTextContent();
            String newName = spiceEl.getElementsByTagName("name").item(0).getTextContent();
            String newPrice = spiceEl.getElementsByTagName("price").item(0).getTextContent();
            String newQuantity = spiceEl.getElementsByTagName("quantity").item(0).getTextContent();

            // Find the existing <spice> entry
            NodeList spiceNodes = root.getElementsByTagName("spice");
            for (int i = 0; i < spiceNodes.getLength(); i++) {
                Element existingSpice = (Element) spiceNodes.item(i);
                String currentName = existingSpice.getElementsByTagName("name").item(0).getTextContent();

                if (currentName.equals(oldName)) {
                    // ✅ Update values
                    existingSpice.getElementsByTagName("name").item(0).setTextContent(newName);
                    existingSpice.getElementsByTagName("price").item(0).setTextContent(newPrice);
                    existingSpice.getElementsByTagName("quantity").item(0).setTextContent(newQuantity);

                    // ✅ Save changes
                    saveXML(spiceDoc, file);
                    return "<response><status>success</status><message>Spice updated successfully</message></response>";
                }
            }

            return "<response><status>error</status><message>Spice not found</message></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }

    public static String deleteSpice(Document doc) {
        try {
            File file = new File("brogrammers-main/data/spices.xml");
            Document spiceDoc = getOrCreateDocument(file, "spices");

            Element root = spiceDoc.getDocumentElement(); // Root <spices>
            Element requestEl = doc.getDocumentElement();
            Element deleteSpiceEl = (Element) requestEl.getElementsByTagName("deleteSpice").item(0);
            String spiceName = deleteSpiceEl.getElementsByTagName("name").item(0).getTextContent();

            NodeList spices = spiceDoc.getElementsByTagName("spice");
            for (int i = 0; i < spices.getLength(); i++) {
                Element spiceEl = (Element) spices.item(i);
                String name = spiceEl.getElementsByTagName("name").item(0).getTextContent();
                if (name.equals(spiceName)) {
                    root.removeChild(spiceEl); //remove from XML
                    saveXML(spiceDoc, file); //save back to file
                    return "<response><status>success</status><message>Spice deleted successfully</message></response>";
                }
            }

            return "<response><status>error</status><message>Spice not found</message></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }

    public static String deleteUser(Document doc) {
        try {
            File file = new File("brogrammers-main/data/users.xml");
            Document userDoc = getOrCreateDocument(file, "users"); // Ensure root is <users>

            Element root = userDoc.getDocumentElement(); // Root <users>
            Element requestEl = doc.getDocumentElement();
            Element deleteUserEl = (Element) requestEl.getElementsByTagName("deleteUser").item(0);
            String username = deleteUserEl.getElementsByTagName("username").item(0).getTextContent();

            // Find the user in the XML document
            NodeList users = userDoc.getElementsByTagName("user");
            for (int i = 0; i < users.getLength(); i++) {
                Element userEl = (Element) users.item(i);
                String currentUsername = userEl.getElementsByTagName("username").item(0).getTextContent();

                // If user found, remove from XML
                if (currentUsername.equals(username)) {
                    root.removeChild(userEl); // Remove from XML
                    saveXML(userDoc, file); // Save the updated XML to file
                    return "<response><status>success</status><message>User deleted successfully</message></response>";
                }
            }

            return "<response><status>error</status><message>User not found</message></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }

    }

    /**
     * Creates a new XML document or loads an existing one.
     *
     * @param file        The XML file to be loaded or created.
     * @param rootElement The root element name if creating a new document.
     * @return The XML document.
     */
    private static Document getOrCreateDocument(File file, String rootElement) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            if (file.exists()) {
                return builder.parse(file);
            } else {
                Document doc = builder.newDocument();
                Element root = doc.createElement(rootElement);
                doc.appendChild(root);
                saveXML(doc, file);
                return doc;
            }
        } catch (Exception e) {
            throw new RuntimeException("Error loading or creating XML document", e);
        }
    }

    /**
     * Saves an XML document to a file.
     *
     * @param doc  The XML document to save.
     * @param file The file to save the document in.
     */
    private static void saveXML(Document doc, File file) {
        try {
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(file);

            transformer.transform(source, result);
        } catch (TransformerException e) {
            throw new RuntimeException("Error saving XML document", e);
        }
    }


    public static String createLoginResXML(String status, String role) {
        try {
            Document doc = XMLHelper.createDocument();
            Element root = doc.createElement("response");
            Element login = doc.createElement("login");
            Element s = XMLHelper.createTextElement(doc, "status", status);
            Element r = XMLHelper.createTextElement(doc, "role", role);
            login.appendChild(s);
            login.appendChild(r);
            root.appendChild(login);
            doc.appendChild(root);
            return XMLHelper.convertDocumentToString(doc);
        } catch (Exception e) {
            System.out.println(e);
        }
        return null;
    }

    public static String addToCart(Document doc) {
        try {
            // 1) Parse the request to get user + spice details
            File file = new File("brogrammers-main/data/orders.xml");
            Document orderDoc = getOrCreateDocument(file, "orders");
            Element root = orderDoc.getDocumentElement();

            Element requestEl = doc.getDocumentElement();
            Element addOrderEl = (Element) requestEl.getElementsByTagName("addToCart").item(0);
            Element orderEl    = (Element) addOrderEl.getElementsByTagName("order").item(0);
            Element userEl     = (Element) orderEl.getElementsByTagName("user").item(0);
            Element spiceEl    = (Element) orderEl.getElementsByTagName("spice").item(0);

            String username     = userEl.getTextContent();
            String newSpiceName = spiceEl.getElementsByTagName("name").item(0).getTextContent();

            // The incoming unit price from the client
            double incomingUnitPrice = Double.parseDouble(
                    spiceEl.getElementsByTagName("price").item(0).getTextContent()
            );

            // ---------------------------------------------------------------------
            // 2) Check if the current stock in "spices.xml" is available (> 0)
            // ---------------------------------------------------------------------
            int currentStock = getSpiceStockFromSpicesXML(newSpiceName);
            if (currentStock < 1) {
                // Immediately return an error response if out of stock
                return "<response><status>error</status>"
                        + "<message>" + newSpiceName + " is out of stock</message></response>";
            }

            // ---------------------------------------------------------------------
            // 3) If there's an existing <order> (with the same user & spice & status=In Cart),
            //    we increment. Otherwise, create a new <order> with quantity=1.
            // ---------------------------------------------------------------------
            NodeList orderNodes = orderDoc.getElementsByTagName("order");
            Element existingOrderEl = null;

            for (int i = 0; i < orderNodes.getLength(); i++) {
                Element oEl = (Element) orderNodes.item(i);
                String orderUser = oEl.getElementsByTagName("user").item(0).getTextContent();
                Element sEl      = (Element) oEl.getElementsByTagName("spice").item(0);
                String spiceName = sEl.getElementsByTagName("name").item(0).getTextContent();
                String status    = oEl.getElementsByTagName("status").item(0).getTextContent();

                if (orderUser.equals(username)
                        && spiceName.equals(newSpiceName)
                        && status.equals("In Cart"))
                {
                    existingOrderEl = oEl;
                    break;
                }
            }

            if (existingOrderEl != null) {
                // Found an existing item in the cart -> increment
                Element existingSpiceEl = (Element) existingOrderEl.getElementsByTagName("spice").item(0);

                // Old quantity
                String oldQtyStr = existingSpiceEl.getElementsByTagName("quantity").item(0).getTextContent();
                int oldQuantity  = Integer.parseInt(oldQtyStr);

                // Old total price
                String oldPriceStr    = existingSpiceEl.getElementsByTagName("price").item(0).getTextContent();
                double oldTotalPrice = Double.parseDouble(oldPriceStr);

                // +1 quantity
                existingSpiceEl.getElementsByTagName("quantity").item(0)
                        .setTextContent(String.valueOf(oldQuantity + 1));
                // Price accumulates by + incomingUnitPrice
                existingSpiceEl.getElementsByTagName("price").item(0)
                        .setTextContent(String.valueOf(oldTotalPrice + incomingUnitPrice));
            } else {
                // No existing item -> create new <order> node with quantity=1
                spiceEl.getElementsByTagName("quantity").item(0).setTextContent("1");
                spiceEl.getElementsByTagName("price").item(0)
                        .setTextContent(String.valueOf(incomingUnitPrice));

                // Add <status>In Cart</status>
                Element statusEl = doc.createElement("status");
                statusEl.setTextContent("In Cart");
                orderEl.appendChild(statusEl);

                // Import into orders.xml
                Node imported = orderDoc.importNode(orderEl, true);
                root.appendChild(imported);
            }

            // ---------------------------------------------------------------------
            // 4) Decrement the stock in "spices.xml" by 1 -> now "reserved"
            // ---------------------------------------------------------------------
            decrementSpiceStockInSpicesXML(newSpiceName);

            // ---------------------------------------------------------------------
            // 5) Save orders.xml
            // ---------------------------------------------------------------------
            saveXML(orderDoc, file);

            return "<response><status>success</status>"
                    + "<message>Added to cart (merged if existing)</message></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }

    private static int getSpiceStockFromSpicesXML(String spiceName) throws Exception {
        File file = new File("brogrammers-main/data/spices.xml");
        // Load or create the "spices.xml" document
        Document doc = getOrCreateDocument(file, "spices");
        Element root = doc.getDocumentElement(); // <spices>

        NodeList spiceNodes = root.getElementsByTagName("spice");
        for (int i = 0; i < spiceNodes.getLength(); i++) {
            Element spEl = (Element) spiceNodes.item(i);
            String name = spEl.getElementsByTagName("name").item(0).getTextContent();

            if (name.equalsIgnoreCase(spiceName)) {
                // Found the matching <spice>
                String qtyStr = spEl.getElementsByTagName("quantity").item(0).getTextContent();
                return Integer.parseInt(qtyStr.trim());
            }
        }
        // If not found, you could return 0 or throw an exception
        return 0;
    }


    //simple decrement - subtract by one
    private static void decrementSpiceStockInSpicesXML(String spiceName) throws Exception {
        File spicesFile = new File("brogrammers-main/data/spices.xml");
        Document spicesDoc = getOrCreateDocument(spicesFile, "spices");

        NodeList spiceNodes = spicesDoc.getElementsByTagName("spice");
        for (int i = 0; i < spiceNodes.getLength(); i++) {
            Element spiceEl = (Element) spiceNodes.item(i);
            String name = spiceEl.getElementsByTagName("name").item(0).getTextContent();
            if (name.equals(spiceName)) {
                String qtyStr = spiceEl.getElementsByTagName("quantity").item(0).getTextContent();
                int currentStock = Integer.parseInt(qtyStr);
                spiceEl.getElementsByTagName("quantity").item(0)
                        .setTextContent(String.valueOf(currentStock - 1));
                break;
            }
        }
        // Save the updated spices.xml
        saveXML(spicesDoc, spicesFile);
    }


    public static String getUserCart(Document doc) {
        try {
            String username = doc.getElementsByTagName("username").item(0).getTextContent();
            Document orderDoc = readXMLDocument("orders");
            NodeList orderNodes = orderDoc.getElementsByTagName("order");

            Document responseDoc = XMLHelper.createDocument();
            Element root = responseDoc.createElement("response");
            Element cartEl = responseDoc.createElement("cart");

            for (int i = 0; i < orderNodes.getLength(); i++) {
                Element orderEl = (Element) orderNodes.item(i);
                String orderUser = orderEl.getElementsByTagName("user").item(0).getTextContent();
                String status = orderEl.getElementsByTagName("status").item(0).getTextContent();

                if (orderUser.equals(username) && status.equals("In Cart")) {
                    Node importedNode = responseDoc.importNode(orderEl, true);
                    cartEl.appendChild(importedNode);
                }
            }
            root.appendChild(cartEl);
            responseDoc.appendChild(root);

            return XMLHelper.convertDocumentToString(responseDoc);

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }

    public static String getUserTransactions(Document doc) {
        try {
            // 1) Find the user in the XML file
            String username = doc.getElementsByTagName("username").item(0).getTextContent();
            File file = new File("brogrammers-main/data/users.xml");
            Document userDoc = getOrCreateDocument(file, "users");
            NodeList userNodes = userDoc.getElementsByTagName("user");

            String role = "user";
            for (int i = 0; i < userNodes.getLength(); i++) {
                Element userEl = (Element) userNodes.item(i);
                String currentUsername = userEl.getElementsByTagName("username").item(0).getTextContent();

                if (currentUsername.equals(username)) { // Find the user's role
                    role = userEl.getElementsByTagName("role").item(0).getTextContent();
                    break;
                }
            }

            // 2) Read orders.xml
            Document orderDoc = readXMLDocument("orders");
            NodeList orderNodes = orderDoc.getElementsByTagName("order");

            // 3) Create response XML document
            Document responseDoc = XMLHelper.createDocument();
            Element root = responseDoc.createElement("response");
            Element transactionsEl = responseDoc.createElement("transactions");

            // 4) If the user is an admin, return ALL transactions with user info
            if ("admin".equals(role)) {
                for (int i = 0; i < orderNodes.getLength(); i++) {
                    Element orderEl = (Element) orderNodes.item(i);

                    // Extract user and status
                    String orderUser = orderEl.getElementsByTagName("user").item(0).getTextContent();
                    String status = orderEl.getElementsByTagName("status").item(0).getTextContent();

                    // Create <transaction> element
                    Element transactionEl = responseDoc.createElement("transaction");

                    // Add user element
                    Element userElement = responseDoc.createElement("user");
                    userElement.setTextContent(orderUser);
                    transactionEl.appendChild(userElement);

                    // Add status element
                    Element statusElement = responseDoc.createElement("status");
                    statusElement.setTextContent(status);
                    transactionEl.appendChild(statusElement);

                    // Import and add the order element
                    Node importedNode = responseDoc.importNode(orderEl, true);
                    transactionEl.appendChild(importedNode);

                    // Append transaction to transactions list
                    transactionsEl.appendChild(transactionEl);
                }
            } else {
                // 5) Process only the transactions for the given user if not admin
                for (int i = 0; i < orderNodes.getLength(); i++) {
                    Element orderEl = (Element) orderNodes.item(i);
                    String orderUser = orderEl.getElementsByTagName("user").item(0).getTextContent();
                    String status = orderEl.getElementsByTagName("status").item(0).getTextContent();

                    if (orderUser.equals(username) && (status.equals("For Shipping") || status.equals("Shipping Out"))) {
                        Node importedNode = responseDoc.importNode(orderEl, true);
                        transactionsEl.appendChild(importedNode);
                    }
                }
            }

            // 6) Finalize response document
            root.appendChild(transactionsEl);
            responseDoc.appendChild(root);

            return XMLHelper.convertDocumentToString(responseDoc);

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }



    public static String getUsers() {
        try {
            // Read and parse the users.xml file
            Document doc = readXMLDocument("users");

            NodeList userNodes = doc.getElementsByTagName("user");

            // Create a new response document
            Document responseDoc = XMLHelper.createDocument();
            Element root = responseDoc.createElement("response");
            Element usersEl = responseDoc.createElement("users");

            for (int i = 0; i < userNodes.getLength(); i++) {
                Element userEl = (Element) userNodes.item(i);

                // Create a new user element for the response
                Element newUserEl = responseDoc.createElement("user");

                // Extract and add fields (username, password, role)
                Element usernameEl = responseDoc.createElement("username");
                usernameEl.setTextContent(userEl.getElementsByTagName("username").item(0).getTextContent());
                newUserEl.appendChild(usernameEl);

                Element passwordEl = responseDoc.createElement("password");
                passwordEl.setTextContent(userEl.getElementsByTagName("password").item(0).getTextContent());
                newUserEl.appendChild(passwordEl);

                Element roleEl = responseDoc.createElement("role");
                roleEl.setTextContent(userEl.getElementsByTagName("role").item(0).getTextContent());
                newUserEl.appendChild(roleEl);

                usersEl.appendChild(newUserEl);
            }

            root.appendChild(usersEl);
            responseDoc.appendChild(root);

            return XMLHelper.convertDocumentToString(responseDoc);

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }


    public static String deleteOrder(Document doc) {
        try {
            String username = doc.getElementsByTagName("username").item(0).getTextContent();
            String spiceName = doc.getElementsByTagName("name").item(0).getTextContent();

            Document orderDoc = readXMLDocument("orders");
            NodeList orderNodes = orderDoc.getElementsByTagName("order");

            for (int i = 0; i < orderNodes.getLength(); i++) {
                Element orderEl = (Element) orderNodes.item(i);
                String orderUser = orderEl.getElementsByTagName("user").item(0).getTextContent();
                Element spiceEl = (Element) orderEl.getElementsByTagName("spice").item(0);
                String orderSpiceName = spiceEl.getElementsByTagName("name").item(0).getTextContent();

                if (orderUser.equals(username) && orderSpiceName.equals(spiceName)) {
                    // 1) read how many this user had
                    int cartQuantity = Integer.parseInt(spiceEl.getElementsByTagName("quantity").item(0).getTextContent());

                    // 2) increment the spices.xml by cartQuantity
                    incrementSpiceStockInSpicesXML(spiceName, cartQuantity);

                    // 3) remove the <order> from orders.xml
                    orderEl.getParentNode().removeChild(orderEl);
                    break;
                }
            }

            saveXML(orderDoc, new File("brogrammers-main/data/orders.xml"));
            return "<response><status>success</status></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }

    private static void incrementSpiceStockInSpicesXML(String spiceName, int amount) {
        File spicesFile = new File("brogrammers-main/data/spices.xml");
        Document spicesDoc = getOrCreateDocument(spicesFile, "spices");
        NodeList spiceNodes = spicesDoc.getElementsByTagName("spice");
        for (int i = 0; i < spiceNodes.getLength(); i++) {
            Element sEl = (Element) spiceNodes.item(i);
            String sName = sEl.getElementsByTagName("name").item(0).getTextContent();
            if (sName.equals(spiceName)) {
                int oldQuantity = Integer.parseInt(sEl.getElementsByTagName("quantity").item(0).getTextContent());
                sEl.getElementsByTagName("quantity").item(0).setTextContent(String.valueOf(oldQuantity + amount));
                break;
            }
        }
        saveXML(spicesDoc, spicesFile);
    }


    public static String checkoutCart(Document doc) {
        try {
            // 1) Extract username from <request>/<checkoutCart>/<username>
            String username = doc.getElementsByTagName("username").item(0).getTextContent();

            // 2) Load orders.xml (with root <orders>)
            File file = new File("brogrammers-main/data/orders.xml");
            Document ordersDoc = getOrCreateDocument(file, "orders");  // your method to load or create doc
            Element root = ordersDoc.getDocumentElement();            // <orders>

            // 3) Iterate <order> elements
            NodeList orderNodes = root.getElementsByTagName("order");
            boolean updatedAny = false;

            for (int i = 0; i < orderNodes.getLength(); i++) {
                Element orderEl = (Element) orderNodes.item(i);

                // e.g. <user>user</user>
                String orderUser = orderEl.getElementsByTagName("user").item(0).getTextContent();
                // e.g. <status>In Cart</status>
                Element statusEl = (Element) orderEl.getElementsByTagName("status").item(0);

                if (orderUser.equals(username) && statusEl.getTextContent().equals("In Cart")) {
                    // 4) Update <status> to "For Shipping"
                    statusEl.setTextContent("For Shipping");
                    updatedAny = true;
                }
            }

            if (updatedAny) {
                // 5) Save changes back to orders.xml
                saveXML(ordersDoc, file);
                return "<response><status>success</status><message>Cart checked out successfully</message></response>";
            } else {
                return "<response><status>error</status><message>No 'In Cart' items found for user " + username + "</message></response>";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status><message>Failed to checkout cart</message></response>";
        }
    }

    public static String updateOrderStatus(Document doc) {
        try {
            // Extract username & spice name from <request>/<updateOrderStatus>
            String username = doc.getElementsByTagName("username").item(0).getTextContent();
            String spiceName = doc.getElementsByTagName("spice").item(0).getTextContent();
            String status = doc.getElementsByTagName("status").item(0).getTextContent();

            // Load orders.xml
            File file = new File("brogrammers-main/data/orders.xml");
            Document ordersDoc = getOrCreateDocument(file, "orders");
            NodeList orderNodes = ordersDoc.getElementsByTagName("order");

            boolean updated = false;

            for (int i = 0; i < orderNodes.getLength(); i++) {
                Element orderEl = (Element) orderNodes.item(i);
                String orderUser = orderEl.getElementsByTagName("user").item(0).getTextContent();
                Element spiceEl = (Element) orderEl.getElementsByTagName("spice").item(0);
                String orderSpiceName = spiceEl.getElementsByTagName("name").item(0).getTextContent();

                if (orderUser.equals(username) && orderSpiceName.equals(spiceName)) {
                    if (status.equals("Approved")) {
                        // APPROVE: Change status to "Shipping Out"
                        orderEl.getElementsByTagName("status").item(0).setTextContent("Shipping Out");
                    } else if (status.equals("Denied")) {
                        // DENY: Return spice to stock & remove order
                        int cartQuantity = Integer.parseInt(spiceEl.getElementsByTagName("quantity").item(0).getTextContent());
                        incrementSpiceStockInSpicesXML(spiceName, cartQuantity);
                        orderEl.getParentNode().removeChild(orderEl);
                    }
                    updated = true;
                    break;
                }
            }

            // Save changes if any updates were made
            if (updated) {
                saveXML(ordersDoc, file);
                return "<response><status>success</status><message>Order updated successfully</message></response>";
            } else {
                return "<response><status>error</status><message>Order not found</message></response>";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status><message>Failed to update order</message></response>";
        }
    }

}