package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Draft;
import com.numankaraaslan.guess.game.GameSettings;
import com.numankaraaslan.guess.game.Guess;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The board: the hidden code at the top, then one row per guess, filled from the bottom up. The rows scroll when they
 * need more height than the screen has (10 rows fit); the code stays in view above them.
 */
final class BoardView extends VBox
{
    private static final double ROW_GAP = 6;
    /** The rows scroll once they need more height than this. */
    private static final double MAX_ROWS_HEIGHT = 850;
    /** When the active row moves, the board scrolls to keep this much room around it. */
    private static final double SCROLL_MARGIN = RowView.HEIGHT * 0.6;
    /** The pegs of the code turn over one after another, this many ms apart. */
    private static final double REVEAL_STEP = 150;

    private final RowView[] rows;
    private final PegView[] codeSpots;
    /** The pegs of the code that are turned over already, by spot. */
    private final boolean[] codeShown;
    private final ScrollPane scroll;

    BoardView(GameScreen screen, GameSettings settings, PegColors colors)
    {
        super(12);
        getStyleClass().add("board");
        int pegs = settings.pegs();
        HBox codeBox = new HBox(RowView.SPOT_GAP);
        codeBox.setAlignment(Pos.CENTER_LEFT);
        codeSpots = new PegView[pegs];
        codeShown = new boolean[pegs];
        for (int spot = 0; spot < pegs; spot++)
        {
            codeSpots[spot] = new PegView(colors, RowView.PEG_RADIUS, true);
            codeSpots[spot].showHidden();
            codeBox.getChildren().add(codeSpots[spot]);
        }
        // as much room as a row number, so the pegs of the code line up with the spots of the rows
        Region numberSpace = new Region();
        Ui.fixWidth(numberSpace, RowView.NUMBER_WIDTH);
        HBox codeRow = new HBox(RowView.SPACING, numberSpace, codeBox);
        codeRow.getStyleClass().add("code-row");
        codeRow.setAlignment(Pos.CENTER_LEFT);
        codeRow.setPadding(new Insets(0, RowView.SIDE_PADDING, 0, RowView.SIDE_PADDING));
        codeRow.setMinHeight(RowView.HEIGHT);
        codeRow.setPrefHeight(RowView.HEIGHT);
        VBox rowBox = new VBox(ROW_GAP);
        rowBox.getStyleClass().add("rows");
        rows = new RowView[settings.guesses()];
        for (int index = settings.guesses() - 1; index >= 0; index--)
        {
            rows[index] = new RowView(screen, colors, index, pegs, settings.blanks());
            rowBox.getChildren().add(rows[index]);
        }
        scroll = Scrolling.vertical(rowBox, "board-scroll");
        scroll.setPrefViewportWidth(RowView.width(pegs));
        scroll.setPrefViewportHeight(Math.min(rowsHeight(settings.guesses()), MAX_ROWS_HEIGHT));
        getChildren().addAll(codeRow, Ui.separator(), scroll);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
    }

    private static double rowsHeight(int count)
    {
        return count * RowView.HEIGHT + (count - 1) * ROW_GAP;
    }

    /** Makes row {@code index} the active row. */
    void setActive(int index)
    {
        rows[index].setState(RowView.State.ACTIVE);
    }

    /** Shows the row being put together in row {@code index}. */
    void showDraft(int index, Draft draft)
    {
        rows[index].showDraft(draft);
    }

    /** Shows a played guess with its clues in row {@code index}. */
    void showGuess(int index, Guess guess)
    {
        rows[index].showGuess(guess, true);
        rows[index].setState(RowView.State.DONE);
    }

    /** Highlights the row that cracked the code. */
    void markWon(int index)
    {
        rows[index].setState(RowView.State.WON);
    }

    /** A color or the blank the cheat crossed out: its spots in the played rows can't be reused any more. */
    void crossOut(int peg)
    {
        for (RowView row : rows)
        {
            row.crossOut(peg);
        }
    }

    /** Whether clicks on the rows do anything: true while the game is on. */
    void setInteractive(boolean on)
    {
        for (RowView row : rows)
        {
            row.setInteractive(on);
        }
    }

    /** Turns the pegs of the code over, one after another. The ones a cheat revealed already stay as they are. */
    void revealCode(int[] code)
    {
        int step = 0;
        for (int spot = 0; spot < codeSpots.length; spot++)
        {
            if (!codeShown[spot])
            {
                codeShown[spot] = true;
                Animations.flip(codeSpots[spot], step * REVEAL_STEP, new ShowPeg(codeSpots[spot], code[spot], false));
                step++;
            }
        }
    }

    /** Turns one peg of the code over, with a padlock on it: a cheat revealed it. */
    void revealPeg(int spot, int peg)
    {
        codeShown[spot] = true;
        Animations.flip(codeSpots[spot], 0, new ShowPeg(codeSpots[spot], peg, true));
    }

    /** A little pop for a peg that was just placed. */
    void popSpot(int index, int spot)
    {
        Animations.pop(rows[index].spot(spot), 0.6, 0);
    }

    /** Shows the bottom rows, where the game starts. */
    void scrollToBottom()
    {
        scroll.setVvalue(scroll.getVmax());
    }

    /** Scrolls, if needed, so that row {@code index} is in view with some room around it. */
    void scrollIntoView(int index)
    {
        layout();
        if (Scrolling.scrollable(scroll) <= 0)
        {
            return;
        }
        double viewport = scroll.getViewportBounds().getHeight();
        Bounds bounds = rows[index].getBoundsInParent();
        double top = Scrolling.top(scroll);
        double target = top;
        if (bounds.getMinY() - SCROLL_MARGIN < top)
        {
            target = bounds.getMinY() - SCROLL_MARGIN;
        }
        else if (bounds.getMaxY() + SCROLL_MARGIN > top + viewport)
        {
            target = bounds.getMaxY() + SCROLL_MARGIN - viewport;
        }
        if (target != top)
        {
            Animations.scroll(scroll, Scrolling.valueFor(scroll, target));
        }
    }

    /** Shows a peg of the code (the middle of its flip), with the padlock when a cheat revealed it. */
    private static final class ShowPeg implements Runnable
    {
        private final PegView view;
        private final int peg;
        private final boolean locked;

        ShowPeg(PegView view, int peg, boolean locked)
        {
            this.view = view;
            this.peg = peg;
            this.locked = locked;
        }

        @Override
        public void run()
        {
            view.show(peg);
            view.setLocked(locked);
        }
    }
}
