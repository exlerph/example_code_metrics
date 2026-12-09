package ase.petrinet.model;

import java.awt.Point;
import java.util.Observable;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import ase.petrinet.model.events.TokenCountChangedEvent;

/**
 * This class represents a place in a petri net. A place contains at any point
 * in time a number of tokens (>=0). Places can be locked by client threads
 * assuring exclusive access to the place's token count manipulation methods.
 *
 */
public class Place extends Observable implements Comparable<Place> {

    /**
     * ID of this place, must be unique among all objects of this class.
     */
    private final String label;

    /**
     * The number of tokens currently stored on this place.
     */
    private final AtomicInteger tokenCount;

    /**
     * The lock associated to this place. Only if a transition has all the locks
     * of all its incoming places, it is allowed to fire safely. This avoid a
     * race condition among all transitions which could fire concurrently
     */
    private final Lock placeLock = new ReentrantLock();

    /**
     * Coordinate for the UI.
     */
    private final Point coordinate;

    /**
     * Default constructor of a place.
     *
     * @param label
     *            The ID of the place
     * @param initialTokenCount
     *            The initial amount of tokens on this place
     * @param coordinate
     *            coordinate of the place
     */
    public Place(final String label,
            final int initialTokenCount,
            final Point coordinate) {
        super();
        this.label = label;
        this.tokenCount = new AtomicInteger(initialTokenCount);
        this.coordinate = coordinate;
    }

    /**
     * @return Returns the coordinate to be used in the UI
     */
    public final Point getCoordinate() {
        return coordinate;
    }

    /**
     * @return Returns the label, i.e., ID, of this place
     */
    public final String getLabel() {
        return label;
    }

    /**
     * @return Atomically returns the current amount of tokens on this place
     */
    public final int getTokenCount() {
        return tokenCount.get();
    }

    /**
     * @return true if there is at least a single token on this place
     */
    public final boolean isOccupied() {
        return tokenCount.get() > 0;
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Comparable#compareTo(java.lang.Object)
     */
    /**
     * {@inheritDoc}
     */
    public final int compareTo(final Place other) {
        return other.getLabel().compareTo(label);
    }

    /**
     * Atomically increment the token count by one of this place. Notifies all
     * listeners of the changed state.
     */
    final void incrementTokenCount() {
        int newCount = this.tokenCount.incrementAndGet();
        synchronized (this) {
            this.setChanged();
            notifyObservers(new TokenCountChangedEvent(this, newCount - 1,
                    newCount));
        }
    }

    /**
     * Atomically decrement the token count by one of this place. Notifies all
     * listeners of the changed state.
     */
    final void decrementTokenCount() {
        int newCount = this.tokenCount.decrementAndGet();
        if (newCount < 0) {
            throw new IllegalStateException("Took a non-existing token");
        }
        synchronized (this) {
            this.setChanged();
            notifyObservers(new TokenCountChangedEvent(this, newCount + 1,
                    newCount));
        }
    }

    /**
     * Acquire the lock of this place.
     */
    final void lock() {
        placeLock.lock();
    }

    /**
     * Release the lock of this place.
     */
    final void unlock() {
        placeLock.unlock();
    }
}
