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
            File file = new File("./data/" + filename + ".xml");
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
            File file = new File("data/users.xml");
            Document userDoc = getOrCreateDocument(file, "Users");

            Element root = userDoc.getDocumentElement();
            Element newUser = doc.getDocumentElement();

            Node importedNode = userDoc.importNode(newUser, true);
            root.appendChild(importedNode);

            saveXML(userDoc, file);
            return "<response><status>success</status><message>User added successfully</message></response>";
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
            File file = new File("data/spices.xml");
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
            File file = new File("data/spices.xml");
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
            File file = new File("data/spices.xml");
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
            File file = new File("data/orders.xml");
            Document orderDoc = getOrCreateDocument(file, "orders");

            Element root = orderDoc.getDocumentElement(); // Root <orders>

            // Extract <order> from request
            Element requestEl = doc.getDocumentElement();
            Element addOrderEl = (Element) requestEl.getElementsByTagName("addToCart").item(0);
            Element orderEl = (Element) addOrderEl.getElementsByTagName("order").item(0);

            if (orderEl == null) {
                return "<response><status>error</status><message>Invalid order format</message></response>";
            }

            Element statusEl = doc.createElement("status");
            statusEl.setTextContent("In Cart");
            orderEl.appendChild(statusEl);

            // Import and append only <order>
            Node importedNode = orderDoc.importNode(orderEl, true);
            root.appendChild(importedNode);

            // Save to XML file
            saveXML(orderDoc, file);

            return "<response><status>success</status><message>Order added successfully</message></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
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

    public static String deleteOrder(Document doc) {
        try {
            // 1) Extract username and spiceName from the incoming request
            String username = doc.getElementsByTagName("username").item(0).getTextContent();
            String spiceName = doc.getElementsByTagName("name").item(0).getTextContent();

            // 2) Load or create the orders.xml doc
            Document orderDoc = readXMLDocument("orders");
            NodeList orderNodes = orderDoc.getElementsByTagName("order");

            // 3) Iterate over each <order>
            for (int i = 0; i < orderNodes.getLength(); i++) {
                Element orderEl = (Element) orderNodes.item(i);

                // e.g. <user>user</user>
                String orderUser = orderEl.getElementsByTagName("user").item(0).getTextContent();

                // e.g. <spice><name>X</name><price>...</price></spice>
                Element spiceEl = (Element) orderEl.getElementsByTagName("spice").item(0);
                String orderSpiceName = spiceEl.getElementsByTagName("name").item(0).getTextContent();

                // 4) If both user & spice match, remove the <order> node
                if (orderUser.equals(username) && orderSpiceName.equals(spiceName)) {
                    orderEl.getParentNode().removeChild(orderEl);
                    break;
                }
            }

            // 5) Save changes back to data/orders.xml
            saveXML(orderDoc, new File("data/orders.xml"));
            return "<response><status>success</status></response>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
    }

    public static String checkoutCart(Document doc) {
        try {
            // 1) Extract username from <request>/<checkoutCart>/<username>
            String username = doc.getElementsByTagName("username").item(0).getTextContent();

            // 2) Load orders.xml (with root <orders>)
            File file = new File("data/orders.xml");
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
                    // 4) Update <status> to "Shipping Out"
                    statusEl.setTextContent("Shipping Out");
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

}