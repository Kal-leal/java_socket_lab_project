package server;

import common.Logger;
import common.XMLHelper;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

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
            Document spiceDoc = getOrCreateDocument(file, "Spices");

            Element root = spiceDoc.getDocumentElement();
            Element newSpice = doc.getDocumentElement();

            Node importedNode = spiceDoc.importNode(newSpice, true);
            root.appendChild(importedNode);

            saveXML(spiceDoc, file);
            return "<response><status>success</status><message>common.model.Spice added successfully</message></response>";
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
}