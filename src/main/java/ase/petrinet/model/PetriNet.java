package ase.petrinet.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of a classical petri net with places and transitions.
 * Transitions in these nets always take a token from all its incoming places
 * and generate a token on all outgoing places. The petri net offers the method
 * {@link #startTokenGame()} to start a simulation of the petri net. The
 * underlying objects of the petri net - {@link Transition}s and @link
 * {@link Place}s - inform about changes to their state by emitting events using
 * the @link {@link Observable} superclass.
 *
 */
public class PetriNet {

    /**
     * Collection of all transitions in this petri net.
     */
    private final Collection<Transition> transitions;

    /**
     * Collection of all places in this petri net.
     */
    private final Collection<Place> places;

    /**
     * A map mapping the label of places (which is their ID) to the places
     * themselves.
     */
    private final Map<String, Place> idToPlaceMap
                            = new HashMap<String, Place>();

    /**
     * Default constructor.
     */
    public PetriNet() {
        super();
        transitions = new ArrayList<Transition>();
        places = new ArrayList<Place>();
    }

    /**
     * Add a transition to the petri net.
     *
     * @param label
     *            The label of the transition used in the UI
     * @param coordinate
     *            coordinate of the UI object representing the transition
     * @param incommingPlaces
     *            A set of places. For each place in this set, the transition
     *            removes a token when it fires
     * @param outgoingPlaces
     *            A set of places. For each place in this set, the transition
     *            adds a token when it fires
     * @return The newly created and added transition
     */
    public final Transition addTransition(
            final String label,
            final Point coordinate,
            final Collection<Place> incommingPlaces,
            final Collection<Place> outgoingPlaces) {
        if (!places.containsAll(incommingPlaces)
                && !places.containsAll(outgoingPlaces)) {
            throw new IllegalArgumentException(
                    "All Places must be part of this petrinet");
        }
        Transition newTransition = new Transition(label,
                coordinate, incommingPlaces, outgoingPlaces);
        this.transitions.add(newTransition);
        return newTransition;
    }

    /**
     * Add a transition to the petri net.
     *
     * @param label
     *            The label of the transition used in the UI
     * @param coordinate
     *            coordinate of the UI object representing the transition
     * @param in
     *            A set of places. For each place in this set, the transition
     *            removes a token when it fires
     * @param out
     *            A set of places. For each place in this set, the transition
     *            adds a token when it fires
     * @return The newly created and added transition
     */
    public final Transition addTransition(
            final String label,
            final Point coordinate,
            final Place[] in,
            final Place[] out) {
        return this.addTransition(label, coordinate, Arrays.asList(in),
                Arrays.asList(out));
    }

    /**
     * Add a new place to the underlying petri net.
     *
     * @param label
     *            The ID of the place. Used for display and retrival purposes
     * @param initialTokenCount
     *            The initial number of tokens on the new place
     * @param coordinate
     *            coordinate of the UI object representing the place
     * @return The newly created and added place
     */
    public final Place addPlace(final String label,
            final int initialTokenCount, final Point coordinate) {
        Place newPlace = new Place(label, initialTokenCount, coordinate);
        this.places.add(newPlace);
        this.idToPlaceMap.put(label, newPlace);
        return newPlace;
    }

    /**
     * Starts the simulation of the petri net by starting all transitions. The
     * method blocks until the token game is terminated.
     */
    public final void startTokenGame() {
        for (Transition t : transitions) {
            t.startTransition();
        }
        for (Transition t : transitions) {
            t.join();
        }
    }

    /**
     * Request the token game to stop running. Notice that this lets
     * startTokenGame finish its execution
     */
    public final void stopTokenGame() {
        for (Transition t : transitions) {
            t.stopTransition();
        }
    }

    /**
     * @return A collection of all places in this petri net
     */
    public final Collection<Place> getPlaces() {
        return Collections.unmodifiableCollection(this.places);
    }

    /**
     * @return A collection of all transitions in this petri net
     */
    public final Collection<Transition> getTransitions() {
        return Collections.unmodifiableCollection(this.transitions);
    }

    /**
     * Retrieve a place by its ID.
     *
     * @param placeID
     *            The ID, i.e. label, of the place to retrieve
     * @return The place with the given ID
     * @throws IllegalArgumentException
     *             If the place with the given ID does not exist
     */
    public final Place getPlaceByID(final String placeID) {
        if (!idToPlaceMap.containsKey(placeID)) {
            throw new IllegalArgumentException(
                    "Place not part of this petrinet");
        }
        return idToPlaceMap.get(placeID);
    }
}
