package ase.petrinet.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Observable;
import java.util.Observer;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import ase.petrinet.model.Place;

/**
 * This class implements UI Panels which display petri net places. This
 * implementation displays a red circle and a label which shows the amount of
 * tokens on the place
 */
public class PlacePanel extends JPanel {

    /**
     * Radius of the circles representing places.
     */
    private static final int CIRCLE_RADIUS = 40;

    /**
     * Label for empty places.
     */
    private static final String ZERO_TOKEN_LABEL = "0";

    /**
     * Generated serial ID.
     */
    private static final long serialVersionUID = -6168018656816236434L;

    /**
     * Label for showing the number of tokens.
     */
    private final JLabel tokenNrField;

    /**
     * The petri net place for which this class serves as view.
     */
    private final Place place;

    /**
     * Default constructor.
     *
     * @param place
     *            The place for which this object is the UI element
     */
    public PlacePanel(final Place place) {
        super();
        this.setBounds(place.getCoordinate().x, place.getCoordinate().y,
                CIRCLE_RADIUS, CIRCLE_RADIUS);

        tokenNrField = new JLabel(ZERO_TOKEN_LABEL, SwingConstants.CENTER);
        this.setLayout(new BorderLayout());
        tokenNrField.setBounds(this.getBounds());
        this.add(tokenNrField, BorderLayout.CENTER);

        this.place = place;
        this.place.addObserver(new Observer() {

            public void update(final Observable observable, final Object arg) {
                Place place = (Place) observable;
                tokenNrField.setText(place.getTokenCount() + "");
            }
        });
    }

    /*
     * (non-Javadoc)
     *
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    @Override
    protected final void paintComponent(final Graphics g) {
        Rectangle bounds = this.getBounds();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, bounds.width, bounds.height);
        g.setColor(Color.RED);
        g.fillOval(0, 0, bounds.width, bounds.height);
    }

}
