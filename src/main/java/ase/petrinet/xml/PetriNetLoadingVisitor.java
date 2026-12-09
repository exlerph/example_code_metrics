package ase.petrinet.xml;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collection;

import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import ase.petrinet.model.PetriNet;
import ase.petrinet.model.Place;

/**
 * A visitor loading a petri net from an XML document.
 */
public class PetriNetLoadingVisitor implements Visitor {

    /**
     * Contain the petri net after visiting the
     * DOM tree.
     */
    private PetriNet petriNet;

    public final void visit(final Node node) {
        switch (node.getNodeType()) {
        case Node.DOCUMENT_NODE:
            break;

        case Node.ELEMENT_NODE:
            String name = node.getNodeName();
            NamedNodeMap attributes = node.getAttributes();
            if (name.equals("PetriNet")) {
                this.petriNet = new PetriNet();
            } else if (name.equals("Place")) {
                int xpos = Integer.parseInt(attributes.getNamedItem("xPos")
                        .getNodeValue());
                int ypos = Integer.parseInt(attributes.getNamedItem("yPos")
                        .getNodeValue());
                String label = attributes.getNamedItem("label").getNodeValue();
                int initialTokenCount = Integer.parseInt(attributes
                        .getNamedItem("initialTokens").getNodeValue());
                this.petriNet.addPlace(label, initialTokenCount, new Point(
                        xpos, ypos));
            } else if (name.equals("Transition")) {
                int xpos = Integer.parseInt(attributes.getNamedItem("xPos")
                        .getNodeValue());
                int ypos = Integer.parseInt(attributes.getNamedItem("yPos")
                        .getNodeValue());
                String label = attributes.getNamedItem("label").getNodeValue();
                Collection<Place> fromPlaces = getReferencedPlaces(node, "From");
                Collection<Place> toPlaces = getReferencedPlaces(node, "To");
                this.petriNet.addTransition(label, new Point(xpos, ypos),
                        fromPlaces, toPlaces);
            }
            break;

        case Node.TEXT_NODE:
        case Node.CDATA_SECTION_NODE:
        case Node.PROCESSING_INSTRUCTION_NODE:
        case Node.ENTITY_REFERENCE_NODE:
        case Node.DOCUMENT_TYPE_NODE:
        default:
            break;
        }

    }

    public final PetriNet getPetriNet() {
        return this.petriNet;
    }

    private Collection<Place> getReferencedPlaces(final Node node, final String childName) {
        Node childNode = getChildNode(node, childName);
        Node placesAttribute = childNode.getAttributes().getNamedItem("places");
        String[] placeIDs = placesAttribute.getNodeValue().split(" ");
        ArrayList<Place> referencedPlaces = new ArrayList<Place>();
        for (String placeID : placeIDs) {
            referencedPlaces.add(this.petriNet.getPlaceByID(placeID));
        }
        return referencedPlaces;
    }

    private Node getChildNode(final Node parentNode, final String childName) {
        NodeList childNodes = parentNode.getChildNodes();
        int max = childNodes.getLength();
        for (int i = 0; i < max; i++) {
            Node currentNode = childNodes.item(i);
            if (currentNode.getNodeName().equals(childName)) {
                return currentNode;
            }
        }
        return null;
    }

}
