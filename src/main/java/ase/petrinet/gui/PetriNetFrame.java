package ase.petrinet.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JPanel;

import ase.petrinet.model.PetriNet;
import ase.petrinet.model.Place;
import ase.petrinet.model.Transition;

/**
 * JFrame which displays an animated petri net. Places are displayed as red
 * circles with their token count displayed as labels inside the circles.
 * Transitions are displayed as rectangles which blink whenever they fire.
 */
public class PetriNetFrame extends JFrame {

    /**
     * Label of the main window.
     */
    private static final String MAIN_WINDOW_TITLE = "PetriNet UI";

    /**
     * Initial dimension of the main window.
     */
    private static final Dimension MAIN_WINDOW_RECTANGLE =
            new Dimension(700, 400);

    /**
     * Generated serial UID.
     */
    private static final long serialVersionUID = 4607644681756628169L;

    /**
     * The petri net, i.e., the model, displayed by this UI component, i.e.,
     * this view.
     */
    private final PetriNet net;

    /**
     * Constructor of a petri net display window.
     *
     * @param net
     *            The petri net which is visualised by this UI component
     */
    public PetriNetFrame(final PetriNet net) {
        super(MAIN_WINDOW_TITLE);
        this.net = net;
        setupGUI();
    }

    /**
     * Helper method to configure the contents of this JFrame.
     */
    private void setupGUI() {
        this.setSize(MAIN_WINDOW_RECTANGLE);
        this.getContentPane().setLayout(new BorderLayout());
        JPanel mainCanvas = new JPanel(null);
        this.getContentPane().add(mainCanvas, BorderLayout.CENTER);
        mainCanvas.setBackground(Color.white);

        addPlacesToUI(mainCanvas);
        addTransitionsToUI(mainCanvas);

        this.setVisible(true);
    }

    /**
     * Helper method which adds a UI component of a transition for each
     * transition in our petri net.
     *
     * @param mainCanvas
     *            The main panel of our window which displays the petri net
     */
    private void addTransitionsToUI(final JPanel mainCanvas) {
        for (Transition transition : this.net.getTransitions()) {
            TransitionPanel transitionPanel = new TransitionPanel(transition);
            mainCanvas.add(transitionPanel);
        }
    }

    /**
     * Helper method which adds a UI component of a place for each place in our
     * petri net.
     *
     * @param mainCanvas
     *            The main panel of our window which displays the petri net
     */
    private void addPlacesToUI(final JPanel mainCanvas) {
        for (Place place : this.net.getPlaces()) {
            PlacePanel placePanel = new PlacePanel(place);
            mainCanvas.add(placePanel);
        }
    }
}
