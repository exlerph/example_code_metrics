package ase.petrinet.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Observable;
import java.util.Observer;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.text.html.HTMLDocument.HTMLReader.IsindexAction;

import ase.petrinet.model.events.TokenCountChangedEvent;
import ase.petrinet.model.events.TransitionEndsFireEvent;
import ase.petrinet.model.events.TransitionStartsToFireEvent;

/**
 * Class representing transitions in a petri net. These transitions are active
 * on their own, i.e., each transition has its own thread of control and
 * executes independent of the other transitions. A transition registers itself
 * as listener for state changes sent by places to react whenever all its
 * incoming places have at least a single token.
 */
public class Transition extends Observable {

    /**
     * A sorted list of incoming places.
     */
    private final List<Place> incomingPlaces;

    /**
     * A unsorted list of outgoing places.
     */
    private final Collection<Place> outgoingPlaces;

    /**
     * ID of this transition, has to be unique among all transition objects.
     */
    private final String label;

    /**
     * Variable used to store the thread used to execute this transition.
     */
    private final Thread myThread;

    /**
     * A counter which counts how many of the incoming places contain at least a
     * single token.
     */
    private final AtomicInteger noOfOccupiedIncomingPlaces
                                                = new AtomicInteger(0);

    /**
     * A semaphore used to control the execution of this transition. If the
     * semaphore is available, there are enough tokens available on all incoming
     * places and the transition can try to fire. If it is not available, i.e.,
     * its counter is 0, there are not enough tokens and there is no use of
     * trying to fire.
     */
    private final Semaphore checkFirePermisssion = new Semaphore(0);

    /**
     * coordinate of the transition UI control.
     */
    private final Point coordinate;

    /**
     * An listener which listens for state changes in any of the incoming
     * places. Used to signal when to fire this transition.
     */
    private final Observer incomingPlacesObserver = new Observer() {

        /*
         * (non-Javadoc)
         *
         * @see java.util.Observer#update(java.util.Observable,
         * java.lang.Object)
         */
        public void update(final Observable observable, final Object arg) {
            TokenCountChangedEvent event = (TokenCountChangedEvent) arg;
            int newNoOfOccupiedPlaces;
            if (event.placeBecameEmpty()) {
                newNoOfOccupiedPlaces = noOfOccupiedIncomingPlaces
                        .decrementAndGet();
            } else {
                if (event.placeBecameOccupied()) {
                    newNoOfOccupiedPlaces = noOfOccupiedIncomingPlaces
                            .incrementAndGet();
                } else {
                    newNoOfOccupiedPlaces = noOfOccupiedIncomingPlaces.get();
                }
            }
            unblockIfEnoughTokensAvailable(newNoOfOccupiedPlaces);
        }

    };

    /**
     * Default constructor of a transition.
     *
     * @param label
     *            Label, i.e., ID, of the transition
     * @param coordinate
     *            coordinate of the transition
     * @param incommingPlaces
     *            A collection of incoming places. All places must exist in the
     *            underlying petri net.
     * @param outgoingPlaces
     *            A collection of outgoing places All places must exist in the
     *            underlying petri net.
     */
    public Transition(
            final String label,
            final Point coordinate,
            final Collection<Place> incommingPlaces,
            final Collection<Place> outgoingPlaces) {
        super();
        this.label = label;
        this.incomingPlaces = new ArrayList<Place>(incommingPlaces);
        Collections.sort(this.incomingPlaces);
        this.outgoingPlaces = Collections
                .unmodifiableCollection(outgoingPlaces);
        this.myThread = new Thread(new Runnable() {

            /* (non-Javadoc)
             * @see java.lang.Runnable#run()
             */
            @Override
            public void run() {
                System.out.format("Starting transition: %1s\n",
                        Transition.this.label);
                try {
                    while (!Transition.this.myThread.isInterrupted()) {
                        fire();
                    }
                } catch (InterruptedException e) {
                    // Intentionally left empty.
                }
            }
        });
        this.coordinate = coordinate;
        setupPlaceListeners();
    }

    /**
     * @return A collection of this transition's incoming places
     */
    public final Collection<Place> getIncommingPlaces() {
        return Collections.unmodifiableCollection(incomingPlaces);
    }

    /**
     * @return A collection of this transition's outgoing places
     */
    public final Collection<Place> getOutgoingPlaces() {
        return Collections.unmodifiableCollection(outgoingPlaces);
    }

    /**
     * @return The label, i.e., ID of this transition
     */
    public final String getLabel() {
        return label;
    }

    /**
     * @return The coordinate of this transition
     */
    public final Point getCoordinate() {
        return this.coordinate;
    }

    /**
     * Starts this transition, i.e., starts this transitions life-cycle thread.
     */
    final void startTransition() {
        this.myThread.start();
    }

    /**
     * Request this transition to stop its life-cycle.
     */
    final void stopTransition() {
        this.myThread.interrupt();
        this.checkFirePermisssion.release();
    }

    /**
     * After stopping this transition join the transition with the main control
     * flow thread when it has terminated.
     */
    final void join() {
        try {
            this.myThread.join();
        } catch (InterruptedException e) {
            // nothing
        }
    }

    /**
     * Tries to fire this transition. It blocks until enough tokens are
     * available and then tries to grab all locks of all incoming places. If
     * successful, checks again whether it is still allowed to fire. If so, it
     * fires.
     * @throws InterruptedException thrown if an interrupt was requested
     */
    private void fire() throws InterruptedException {
        blockUntilEnoughTokensAvailable();
        if (lockAndCheckIncomingPlaces()) {
            setChanged();
            notifyObservers(new TransitionStartsToFireEvent());
            for (Place incommingPlace : incomingPlaces) {
                incommingPlace.decrementTokenCount();
            }
            for (Place outgoingPlace : outgoingPlaces) {
                outgoingPlace.incrementTokenCount();
            }
            setChanged();
            notifyObservers(new TransitionEndsFireEvent());
            unlockLockedPlaces(incomingPlaces);
        }
    }

    /**
     * Locks all incoming places so that only this transition is allowed to
     * modify these places. Additionally, it checks for all locked places that
     * they are still occupied, i.e., nothing changed which our listener has not
     * yet picked up.
     *
     * @return true if all places are locked and still contain at least one
     *         token.
     */
    private boolean lockAndCheckIncomingPlaces() {
        boolean canFire = true;
        ArrayList<Place> lockedPlaces = new ArrayList<Place>();
        Iterator<Place> placeIterator = incomingPlaces.iterator();
        while (canFire && placeIterator.hasNext()) {
            Place incomingPlace = placeIterator.next();
            incomingPlace.lock();
            lockedPlaces.add(incomingPlace);
            canFire &= incomingPlace.isOccupied();
        }
        if (!canFire) {
            unlockLockedPlaces(lockedPlaces);
        }
        return canFire;
    }

    /**
     * Unlock the given collection of places. The places need to be locked
     * before.
     *
     * @param lockedPlaces
     *            The collection of places to unlock
     */
    private void unlockLockedPlaces(final Collection<Place> lockedPlaces) {
        for (Place lockedPlace : lockedPlaces) {
            lockedPlace.unlock();
        }
    }

    /**
     * Setup all incoming places so that this transition listens to changes in
     * their state. This is used to unblock the transition if the condition is
     * true, that all incoming places are occupied
     */
    private void setupPlaceListeners() {
        for (Place incomming : incomingPlaces) {
            incomming.addObserver(incomingPlacesObserver);
            if (incomming.isOccupied()) {
                noOfOccupiedIncomingPlaces.incrementAndGet();
            }
        }
        unblockIfEnoughTokensAvailable(noOfOccupiedIncomingPlaces.get());
    }

    /**
     * Wait for the condition that all incoming places contain at least a single
     * token.
     * @throws InterruptedException if an interrupt was requested
     */
    private void blockUntilEnoughTokensAvailable()
        throws InterruptedException {
        checkFirePermisssion.acquire();
    }

    /**
     * Release the block of this transition if the number of places containing
     * at least one token is equal to the number of incoming places.
     *
     * @param noOfOccupiedPlaces
     *            The last reported number of occupied incoming places
     */
    private void unblockIfEnoughTokensAvailable(final int noOfOccupiedPlaces) {
        if (noOfOccupiedPlaces == incomingPlaces.size()) {
            checkFirePermisssion.release();
        }
    }
}
