package utils;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;

public class XMLManager {
    /**
     * Reads the content of an XML file and returns it as a string.
     *
     * @param filename Path to the XML file.
     * @return The XML content as a string.
     */
    public static String readXML(String filename) {
        try {
            File file = new File(filename);
            if (!file.exists()) return "<response><status>file_not_found</status></response>";

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(doc), new StreamResult(writer));

            return writer.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "<response><status>error</status></response>";
        }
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
     * @param file         The XML file to be loaded or created.
     * @param rootElement  The root element name if creating a new document.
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
}