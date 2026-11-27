package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Peg;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Line;
import javafx.util.Duration;

/**
 * The blank and the colors to choose from, in two columns: the blank first, then the colors. Clicking one puts it in the
 * selected spot of the active row, and the next spot gets selected. The tooltips name the key that does the same. The
 * blank leaves the spot empty: it can be picked in games with blanks on, and is grayed out in the others (where a spot
 * may still be left empty, it just never earns a check).
 *
 * <p>What the cheat (the Cross out a color button of {@link GameScreen}) crossed out, a color or the blank, is struck
 * through ({@code :crossed} in game.css) and can't be picked any more. When the cheat finds nothing to cross out, a note
 * under the colors says that everything left is in the code.</p>
 */
final class PalettePanel extends GridPane
{
    private static final PseudoClass CROSSED = PseudoClass.getPseudoClass("crossed");
    private static final double SWATCH_RADIUS = 21;
    /** The stroke through a crossed-out swatch reaches this far across and down. */
    private static final double CROSS_SIZE = 34;
    private static final String[] KEYS = { "1", "2", "3", "4", "5", "6", "7", "8", "9", "0" };
    private static final String BLANK_KEY = "Space";

    /** The colors, by color. */
    private final Button[] items;
    private final Button blank;
    private final Label note = Ui.wrapped("", "palette-note");

    /** @param blanks whether the game allows blanks: without them, the blank is grayed out */
    PalettePanel(GameScreen screen, PegColors colors, boolean blanks)
    {
        getStyleClass().add("palette");
        setHgap(10);
        setVgap(10);
        for (int column = 0; column < 2; column++)
        {
            ColumnConstraints constraints = new ColumnConstraints();
            constraints.setPercentWidth(50);
            getColumnConstraints().add(constraints);
        }
        blank = item(screen, colors, Peg.EMPTY, BLANK_KEY);
        if (!blanks)
        {
            blank.setDisable(true);
            blank.getTooltip().setText("No blanks in this game");
        }
        add(blank, 0, 0);
        items = new Button[colors.count()];
        for (int color = 0; color < colors.count(); color++)
        {
            // the blank takes the first cell
            int cell = color + 1;
            items[color] = item(screen, colors, color, KEYS[color]);
            add(items[color], cell % 2, cell / 2);
        }
        note.setVisible(false);
        note.setManaged(false);
        add(note, 0, (colors.count() + 2) / 2, 2, 1);
    }

    private static Button item(GameScreen screen, PegColors colors, int peg, String key)
    {
        PegView swatch = new PegView(colors, SWATCH_RADIUS, false);
        swatch.show(peg);
        Line cross = new Line(0, CROSS_SIZE, CROSS_SIZE, 0);
        cross.getStyleClass().add("palette-cross");
        cross.setMouseTransparent(true);
        Button button = Ui.button(colors.name(peg), new Put(screen, peg));
        button.getStyleClass().setAll("button", "palette-item");
        button.setGraphic(new StackPane(swatch, cross));
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMaxWidth(Double.MAX_VALUE);
        Tooltip tooltip = new Tooltip("Key " + key);
        tooltip.setShowDelay(Duration.millis(500));
        button.setTooltip(tooltip);
        return button;
    }

    /** Strikes a color or the blank ({@link Peg#EMPTY}) through, with a little pop so the player sees it: the cheat crossed it out. */
    void crossOut(int peg)
    {
        Button item = peg == Peg.EMPTY ? blank : items[peg];
        item.pseudoClassStateChanged(CROSSED, true);
        item.getTooltip().setText("Not in the code");
        Animations.pop(item.getGraphic(), 0.6, 0);
    }

    /**
     * Shows the note that everything left is in the code: the cheat found nothing to cross out. {@code blankToo} when the
     * blank was still in play (blanks on, not crossed out), which means the code has an empty spot.
     */
    void showAllInCode(boolean blankToo)
    {
        note.setText(blankToo ? "Every color left is in the code, and so is the blank." : "Every color left is in the code.");
        note.setVisible(true);
        note.setManaged(true);
        Animations.pop(note, 0.6, 0);
    }

    /** Puts one peg, or the blank, into the active row. */
    private static final class Put implements Runnable
    {
        private final GameScreen screen;
        private final int peg;

        Put(GameScreen screen, int peg)
        {
            this.screen = screen;
            this.peg = peg;
        }

        @Override
        public void run()
        {
            screen.putPeg(peg);
        }
    }
}
