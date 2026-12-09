package ase.petrinet.model.events;

import ase.petrinet.model.Place;

/**
 * Event class for objects which inform listeners
 * about a change in the number of tokens on a
 * particular place.
 */
public class TokenCountChangedEvent {

    /**
     * Place which token count has changed.
     */
    private final Place place;

    /**
     * The new number of tokens on the place after the change.
     */
    private final int newCount;

    /**
     * The old number of tokens on the place before the change.
     */
    private final int oldCount;

    /** Default constructor.
     * @param place The place on which the change occurred
     * @param oldCount The old number of tokens
     * @param newCount The new number of tokens
     */
    public TokenCountChangedEvent(final Place place,
            final int oldCount, final int newCount) {
        this.place = place;
        this.newCount = newCount;
        this.oldCount = oldCount;
    }

    /**
     * @return the place on which the change in the token
     * count occurred.
     */
    public final Place getPlace() {
        return place;
    }

    /**
     * @return the new number of tokens on the place after
     * the change.
     */
    public final int getNewCount() {
        return newCount;
    }

    /**
     * @return the old number of tokens on the place before
     * the change.
     */
    public final int getOldCount() {
        return oldCount;
    }

    /**
     * @return true if a previous empty place
     * became occupied.
     */
    public final boolean placeBecameOccupied() {
        // oldCount == 0 implies newCount >= 1
        return oldCount == 0;
    }

    /**
     * @return true if a previous occupied place
     * became empty.
     */
    public final boolean placeBecameEmpty() {
        return newCount == 0;
    }
}
