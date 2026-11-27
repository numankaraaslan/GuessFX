package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Draft;
import com.numankaraaslan.guess.game.Guess;
import com.numankaraaslan.guess.game.Peg;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

/**
 * One row of the board: its number, its spots and its clues. Row 0 is the bottom row, where the first guess goes.
 *
 * <p>In the active row, a click selects a spot and a right-click opens its menu (Remove, Pin or Unpin). In a played row,
 * a click on a peg puts that color into the selected spot of the active row, and a click on an empty spot puts the
 * blank, in games with blanks on. A crossed-out color or blank can't be picked, so its spots don't react. The row only
 * passes clicks on to the {@link GameScreen}, which decides what they do.</p>
 */
final class RowView extends HBox
{
    /** Where a row stands, each with its style class in game.css. */
    enum State
    {
        /** Not reached yet: dimmed. */
        FUTURE("row-future"),
        /** The row being filled. */
        ACTIVE("row-active"),
        /** A played guess with its clues. */
        DONE("row-done"),
        /** The guess that cracked the code. */
        WON("row-won");

        private final String styleClass;

        State(String styleClass)
        {
            this.styleClass = styleClass;
        }
    }

    static final double PEG_RADIUS = 27;
    static final double HEIGHT = 76;
    static final double NUMBER_WIDTH = 48;
    static final double SPOT_GAP = 6;
    static final double SPACING = 18;
    static final double SIDE_PADDING = 14;

    private final GameScreen screen;
    private final PegView[] spots;
    private final ClueView clues;
    /** The colors the cheat crossed out, by color. */
    private final boolean[] crossed;
    /** Whether a click on an empty spot of a played row puts the blank: blanks are on, and the cheat hasn't crossed it out. */
    private boolean blankReusable;
    private State state = State.FUTURE;
    private boolean interactive;

    /** @param blanks whether the game allows blanks: only then do the empty spots of a played row put the blank */
    RowView(GameScreen screen, PegColors colors, int index, int pegs, boolean blanks)
    {
        super(SPACING);
        this.screen = screen;
        crossed = new boolean[colors.count()];
        blankReusable = blanks;
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(0, SIDE_PADDING, 0, SIDE_PADDING));
        setMinHeight(HEIGHT);
        setPrefHeight(HEIGHT);
        setMaxHeight(HEIGHT);
        Label number = Ui.label(String.valueOf(index + 1), "row-number");
        Ui.fixWidth(number, NUMBER_WIDTH);
        number.setAlignment(Pos.CENTER);
        HBox spotBox = new HBox(SPOT_GAP);
        spotBox.setAlignment(Pos.CENTER_LEFT);
        spots = new PegView[pegs];
        for (int spot = 0; spot < pegs; spot++)
        {
            spots[spot] = new PegView(colors, PEG_RADIUS, true);
            spots[spot].setOnMouseClicked(new SpotClick(spot));
            spotBox.getChildren().add(spots[spot]);
        }
        clues = new ClueView(pegs);
        getChildren().addAll(number, spotBox, clues);
        setState(State.FUTURE);
    }

    /** The full width of a row of {@code pegs} spots. */
    static double width(int pegs)
    {
        return 2 * SIDE_PADDING + NUMBER_WIDTH + SPACING + spotsWidth(pegs) + SPACING + ClueView.width(pegs);
    }

    /** The width of the spots of a row. */
    static double spotsWidth(int pegs)
    {
        return pegs * PegView.size(PEG_RADIUS, true) + (pegs - 1) * SPOT_GAP;
    }

    void setState(State value)
    {
        state = value;
        getStyleClass().setAll("row", value.styleClass);
        updateClickable();
    }

    /** Whether clicks do anything: true while the game is on. */
    void setInteractive(boolean on)
    {
        interactive = on;
        updateClickable();
    }

    /** Shows the row being put together: its pegs, the pinned spots and the selected spot. */
    void showDraft(Draft draft)
    {
        for (int spot = 0; spot < spots.length; spot++)
        {
            spots[spot].show(draft.peg(spot));
            spots[spot].setSelected(spot == draft.cursor());
            spots[spot].setLocked(draft.isPinned(spot));
        }
    }

    /** Shows a played guess and its clues; {@code animate} pops the clues up one by one. */
    void showGuess(Guess guess, boolean animate)
    {
        for (int spot = 0; spot < spots.length; spot++)
        {
            spots[spot].show(guess.peg(spot));
            spots[spot].setSelected(false);
            spots[spot].setLocked(false);
        }
        clues.show(guess.feedback(), animate);
    }

    PegView spot(int index)
    {
        return spots[index];
    }

    /** A color or the blank ({@link Peg#EMPTY}) the cheat crossed out: its spots in this row can't be reused any more. */
    void crossOut(int peg)
    {
        if (peg == Peg.EMPTY)
        {
            blankReusable = false;
        }
        else
        {
            crossed[peg] = true;
        }
        updateClickable();
    }

    private void updateClickable()
    {
        for (int spot = 0; spot < spots.length; spot++)
        {
            spots[spot].setClickable(interactive && (state == State.ACTIVE || isReusable(spot)));
        }
    }

    /**
     * True when a click on this spot reuses what it holds: a spot of a played row, with a color that isn't crossed out,
     * or empty while the blank can be picked.
     */
    private boolean isReusable(int spot)
    {
        if (state != State.DONE)
        {
            return false;
        }
        int peg = spots[spot].peg();
        if (peg == Peg.EMPTY)
        {
            return blankReusable;
        }
        return !crossed[peg];
    }

    /** A click on one of the spots. */
    private final class SpotClick implements EventHandler<MouseEvent>
    {
        private final int spot;

        SpotClick(int spot)
        {
            this.spot = spot;
        }

        @Override
        public void handle(MouseEvent event)
        {
            if (!interactive)
            {
                return;
            }
            if (state == State.ACTIVE && event.getButton() == MouseButton.PRIMARY)
            {
                screen.selectSpot(spot);
            }
            else if (state == State.ACTIVE && event.getButton() == MouseButton.SECONDARY)
            {
                screen.openSpotMenu(spot, spots[spot], event.getScreenX(), event.getScreenY());
            }
            else if (event.getButton() == MouseButton.PRIMARY && isReusable(spot))
            {
                screen.putPeg(spots[spot].peg());
            }
        }
    }
}
