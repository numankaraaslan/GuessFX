package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Feedback;
import javafx.geometry.Pos;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

/**
 * The clues of one row, one marker per peg: green checks first, then yellow checks, then empty circles. The order
 * doesn't follow the pegs. Hovering the clues of a played row shows them in words.
 */
final class ClueView extends HBox
{
    private static final double GAP = 6;
    /** The markers of a new guess pop up one after another, this many ms apart. */
    private static final double POP_STEP = 90;

    private final ClueMarker[] markers;
    private Tooltip tooltip;

    ClueView(int pegs)
    {
        super(GAP);
        getStyleClass().add("clues");
        setAlignment(Pos.CENTER_LEFT);
        Ui.fixWidth(this, width(pegs));
        markers = new ClueMarker[pegs];
        for (int index = 0; index < pegs; index++)
        {
            markers[index] = new ClueMarker(ClueMarker.Kind.PENDING);
            getChildren().add(markers[index]);
        }
    }

    /** The width of the clue column for a row of {@code pegs} spots. */
    static double width(int pegs)
    {
        return pegs * ClueMarker.SIZE + (pegs - 1) * GAP;
    }

    /** Shows the clues of a guess; {@code animate} pops the markers up one by one. */
    void show(Feedback feedback, boolean animate)
    {
        int pegs = markers.length;
        for (int index = 0; index < pegs; index++)
        {
            ClueMarker.Kind kind = ClueMarker.Kind.MISS;
            if (index < feedback.exact())
            {
                kind = ClueMarker.Kind.EXACT;
            }
            else if (index < feedback.exact() + feedback.misplaced())
            {
                kind = ClueMarker.Kind.MISPLACED;
            }
            markers[index].show(kind);
            if (animate)
            {
                Animations.pop(markers[index], 0, index * POP_STEP);
            }
        }
        if (tooltip == null)
        {
            tooltip = new Tooltip();
            tooltip.setShowDelay(Duration.millis(300));
            Tooltip.install(this, tooltip);
        }
        tooltip.setText(Texts.feedback(feedback, pegs));
    }
}
