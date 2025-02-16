package common;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;

public class XMLHelper {

    public static Element createTextElement(Document doc, String element, String text) {
        Element e = doc.createElement(element);
        Text txtData = doc.createTextNode(text);
        e.appendChild(txtData);
        return e;
    }

    public static Document createDocument() throws ParserConfigurationException {
        DocumentBuilderFactory docBuilderFactory =
                DocumentBuilderFactory.newDefaultInstance();
        DocumentBuilder documentBuilder =
                docBuilderFactory.newDocumentBuilder();
        return documentBuilder.newDocument();
    }

    public static String convertDocumentToString(Document doc) throws TransformerException {
        // Remove unnecessary whitespace but keep those within text nodes
        normalizeWhitespace(doc.getDocumentElement());

        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();

        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
        transformer.setOutputProperty(OutputKeys.INDENT, "no");

        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(doc), new StreamResult(writer));

        return writer.toString().trim();
    }

    private static void normalizeWhitespace(Node node) {
        NodeList childNodes = node.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            Node child = childNodes.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                normalizeWhitespace(child); // recursive call for element nodes
            } else if (child.getNodeType() == Node.TEXT_NODE) {
                child.setNodeValue(child.getNodeValue().trim());
            }
        }
    }

    public static Document convertStringToDocument(String xmlStr) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(xmlStr.getBytes()));
        doc.getDocumentElement().normalize();
        return doc;
    }

}
