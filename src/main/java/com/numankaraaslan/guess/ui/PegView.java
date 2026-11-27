package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Peg;
import javafx.css.PseudoClass;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

/**
 * A round peg or hole: an empty hole ({@link Peg#EMPTY}, which is also the blank), a color, or the gray "?" of a peg of
 * the hidden code. Board pegs leave room for the ring that marks the selected spot, and carry a padlock: on a pinned
 * spot, and on a peg of the code that a cheat revealed. All looks are in game.css; the states are pseudo classes:
 * {@code :selected}, {@code :locked} and {@code :clickable}.
 */
final class PegView extends StackPane
{
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
    private static final PseudoClass LOCKED = PseudoClass.getPseudoClass("locked");
    private static final PseudoClass CLICKABLE = PseudoClass.getPseudoClass("clickable");

    /** Distance from the peg to the selection ring. */
    private static final double RING_GAP = 4;
    /** Room around a peg that has a ring: the gap, the ring and a little air. */
    private static final double RING_ROOM = 8;
    /** Room around a peg without a ring, for its outline and shadow. */
    private static final double PLAIN_ROOM = 3;

    private final PegColors colors;
    private final Circle body;
    private final Circle shine;
    private final Label mark;
    private int peg = Peg.EMPTY;

    /**
     * @param colors   the colors of the game
     * @param radius   the radius of the peg
     * @param withRing true for board pegs: room for the selection ring, and the padlock
     */
    PegView(PegColors colors, double radius, boolean withRing)
    {
        this.colors = colors;
        getStyleClass().add("peg");
        // the circles are centered by their size, stroke included; rounding their positions to whole pixels would
        // shift circles of different strokes (the selection ring against its peg) by a fraction of a pixel
        setSnapToPixel(false);
        double size = size(radius, withRing);
        Ui.fixSize(this, size, size);
        if (withRing)
        {
            Circle ring = new Circle(radius + RING_GAP);
            ring.getStyleClass().add("peg-ring");
            ring.setMouseTransparent(true);
            getChildren().add(ring);
        }
        body = new Circle(radius);
        shine = new Circle(radius);
        shine.getStyleClass().add("peg-shine");
        shine.setMouseTransparent(true);
        mark = Ui.label("?", "peg-mark");
        mark.setMouseTransparent(true);
        getChildren().addAll(body, shine, mark);
        if (withRing)
        {
            getChildren().add(Icons.lock());
        }
        show(Peg.EMPTY);
    }

    /** The width (and height) of a peg view with this radius. */
    static double size(double radius, boolean withRing)
    {
        return 2 * (radius + (withRing ? RING_ROOM : PLAIN_ROOM));
    }

    /** Shows a peg: a color, or an empty hole for {@link Peg#EMPTY}. */
    void show(int value)
    {
        peg = value;
        if (value == Peg.EMPTY)
        {
            body.getStyleClass().setAll("peg-body", "peg-hole");
        }
        else
        {
            body.getStyleClass().setAll("peg-body", "peg-color", colors.styleClass(value));
        }
        shine.setVisible(value >= 0);
        mark.setVisible(false);
    }

    /** Shows a peg of the hidden code: gray, with a question mark. */
    void showHidden()
    {
        peg = Peg.EMPTY;
        body.getStyleClass().setAll("peg-body", "peg-hidden");
        shine.setVisible(true);
        mark.setVisible(true);
    }

    /** The peg shown ({@link Peg#EMPTY} for a hole or a hidden peg). */
    int peg()
    {
        return peg;
    }

    /** Rings the peg as the selected spot of the active row. */
    void setSelected(boolean selected)
    {
        pseudoClassStateChanged(SELECTED, selected);
    }

    /**
     * Shows the padlock: on a pinned spot of the active row (never the selected one), or on a peg of the code that a
     * cheat revealed.
     */
    void setLocked(boolean locked)
    {
        pseudoClassStateChanged(LOCKED, locked);
    }

    /** Shows the hand cursor and a glow on hover. */
    void setClickable(boolean clickable)
    {
        pseudoClassStateChanged(CLICKABLE, clickable);
    }
}
