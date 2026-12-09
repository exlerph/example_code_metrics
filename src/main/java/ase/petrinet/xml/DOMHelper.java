package ase.petrinet.xml;

import java.io.File;
import java.io.IOException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Helper class for loading XML files via the DOM API.
 */
public class DOMHelper {

    /**
     * Predefined constant for setting the XML's schema type.
     */
    static final String JAXP_SCHEMA_LANGUAGE
        = "http://java.sun.com/xml/jaxp/properties/schemaLanguage";

    /**
     * Constant for the XML Schema type.
     */
    static final String W3C_XML_SCHEMA
        = "http://www.w3.org/2001/XMLSchema";

    /** Helper method to load XML file via the DOM API.
     * @param fileName filename of the file to load
     * @return The loaded XML DOM tree
     * @throws ParserConfigurationException if the parsers
     * configuration is not supported
     * @throws SAXException if any issue with SAX occures and
     * the XML file cannot be loaded
     * @throws IOException if an IO excpetion occurs
     */
    public static final Document loadXmlFile(final String fileName)
            throws ParserConfigurationException, SAXException, IOException {

        System.out.println("Parsing XML File: " + fileName + "\n\n");

        File currentDir = new File(".");
        String absolutFileName = currentDir.getCanonicalPath() + fileName;
        File outFile = new File(absolutFileName);

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setValidating(true);
        factory.setNamespaceAware(true);
        // Activate validation with XSDs instead of DTDs
        factory.setAttribute(JAXP_SCHEMA_LANGUAGE, W3C_XML_SCHEMA);

        DocumentBuilder parser = factory.newDocumentBuilder();
        parser.setErrorHandler(new DefaultHandler());

        Document doc = parser.parse(outFile.getCanonicalPath());
        return doc;
    }
    
    /**
     * Private constructor as this utility class should not
     * have instances.
     */
    private DOMHelper(){};
}
