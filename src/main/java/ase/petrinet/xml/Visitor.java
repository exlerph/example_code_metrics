package ase.petrinet.xml;

import org.w3c.dom.Node;

/**
 * Visitor interface to visit XML DOMs.
 */
public interface Visitor {

	/**
	 * Visit the given node.
	 * @param node Node to visit. Node is never null.
	 */
	void visit(Node node);
}
