package ase.petrinet;

import java.awt.Point;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JFrame;

import ase.petrinet.gui.PetriNetFrame;
import ase.petrinet.model.PetriNet;
import ase.petrinet.model.Place;
import ase.petrinet.model.Transition;
import ase.petrinet.model.events.TransitionEndsFireEvent;
import ase.petrinet.model.events.TransitionStartsToFireEvent;

/**
 * Test class which instantiates and tests a petri net. Additionally it registers
 * event listeners which listen to state change events in the running petri net
 * and display these changes on the console.
 */
public final class Main {

    /**
     * An observer object which prints all changes in any place of the petri net
     * to System.out.
     */
    private final static Observer placeObserver = new Observer() {

        public void update(final Observable observable, final Object param) {
            Place place = (Place) observable;
            System.out.println("Place " + place.getLabel() + " has now "
                    + place.getTokenCount() + " Tokens");
        }

    };

    /**
     * An observer object which prints all changes in any transition of the
     * petri net to System.out.
     */
    private final static Observer transitionObserver = new Observer() {

        public void update(final Observable observable, final Object event) {
            Transition transition = (Transition) observable;
            System.out.print("Transition " + transition.getLabel());
            if (event instanceof TransitionStartsToFireEvent) {
                System.out.println(" starts to fire");
            } else if (event instanceof TransitionEndsFireEvent) {
                System.out.println(" ends firing");
            }
        }
    };

    /**
     * Register a set of listeners listening to the changes in the state of the
     * places and transitions.
     *
     * @param net
     *            The petri net whose state changes are shown in the console
     */
    private static void registerConsoleObservers(final PetriNet net) {
        for (Place place : net.getPlaces()) {
            place.addObserver(placeObserver);
        }
        for (Transition transition : net.getTransitions()) {
            transition.addObserver(transitionObserver);
        }
    }

    /**
     * Removes a set of listeners listening to the changes in the state of the
     * places and transitions.
     *
     * @param net
     *            The petri net whose state changes are shown in the console
     */
    private static void deregisterConsoleObservers(final PetriNet net) {
        for (Place place : net.getPlaces()) {
            place.deleteObserver(placeObserver);
        }
        for (Transition transition : net.getTransitions()) {
            transition.deleteObserver(transitionObserver);
        }
    }

    /**
     * A method used for testing purposes which creates and returns an example
     * petri net.
     *
     * @return A petri net usable for testing purposes
     */
    private static PetriNet createSamplePetriNet() {
        PetriNet net = new PetriNet();
        Place p1 = net.addPlace("P1", 2, new Point(10, 10));
        Place p2 = net.addPlace("P2", 2, new Point(10, 60));
        Place p3 = net.addPlace("P3", 0, new Point(100, 40));
        net.addTransition("T1", new Point(70, 20), new Place[] { p1, p2 },
                new Place[] { p3 });
        net.addTransition("T2", new Point(70, 70), new Place[] { p1, p2 },
                new Place[] { p3 });
        net.addTransition("T3", new Point(0, 45), new Place[] { p3 },
                new Place[] { p1, p2 });
        return net;
    }

    /**
     * Private default constructor. No instances of this class can and should be
     * created.
     */
    private Main() {
    }

    /**
     * Main method. Creates and runs the petri net simulator.
     *
     * @param args
     *            Not used
     */
    public static void main(final String[] args) {

        final PetriNet net = createSamplePetriNet();

        // FIXME: I ran out of time here, had to leave!
        // Document doc = null;
        // try {
        // doc =
        // DOMHelper.loadXmlFile("/src/main/resources/ase/petrinet/xml/petri_sample.xml");
        // } catch (Exception ex) {
        // System.out.println("Failed loading XML...");
        // ex.printStackTrace();
        // System.exit(-1);
        // } // PetriNetLoadingVisitor loadingVisitor = new
        // PetriNetLoadingVisitor();
        // DOMHelper.recurseNodes(doc, "", loadingVisitor);
        // PetriNet net = loadingVisitor.getPetriNet();

        registerConsoleObservers(net);

        JFrame mainWindow = new PetriNetFrame(net);
        mainWindow.addWindowListener(new WindowAdapter() { // When the UI is
                                                           // closed we stop our
                                                           // token game and
                                                           // terminate

                    @Override
                    public void windowClosing(final WindowEvent e) {
                        net.stopTokenGame();
                    }

                });

        net.startTokenGame();

        mainWindow.dispose(); // Dispose the main window and close event loop
        deregisterConsoleObservers(net);
    }
}
