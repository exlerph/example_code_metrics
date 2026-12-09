package ase.petrinet.gui;

import java.awt.Color;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JPanel;

import ase.petrinet.model.Transition;
import ase.petrinet.model.events.TransitionEndsFireEvent;
import ase.petrinet.model.events.TransitionStartsToFireEvent;

/**
 * This class implements the UI components for displaying petri net transitions.
 * It shows for each transition a rectangle which flashes its color from green
 * to yellow whenever the underlying transition fires.
 */
public class TransitionPanel extends JPanel {

    /**
     * Default height of transitions in pixel.
     */
    private static final int TRANSITION_HEIGHT = 20;

    /**
     * Default width of transitions in pixel.
     */
    private static final int TRANSITION_WIDTH = 10;

    /**
     * Generated serial ID.
     */
    private static final long serialVersionUID = 4285339741795530358L;

    /**
     * The petri net transition for which objects of this class serve as view.
     */
    private final Transition transition;

    /**
     * Default constructor.
     *
     * @param transition
     *            The transition for which this object serves as UI
     */
    public TransitionPanel(final Transition transition) {
        super();

        this.setBounds(transition.getCoordinate().x,
                transition.getCoordinate().y,
                TRANSITION_WIDTH, TRANSITION_HEIGHT);
        this.setBackground(Color.GREEN);
        this.transition = transition;
        this.transition.addObserver(new Observer() {

            @Override
            public void update(final Observable o, final Object event) {
                if (event instanceof TransitionStartsToFireEvent) {
                    setBackground(Color.YELLOW);
                } else if (event instanceof TransitionEndsFireEvent) {
                    setBackground(Color.GREEN);
                }
            }

        });
    }
}
