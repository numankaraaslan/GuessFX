package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Feedback;
import com.numankaraaslan.guess.game.GameSettings;
import com.numankaraaslan.guess.game.Rules;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * The How to play overlay: the rules, the clues with real markers, a worked example, the settings, the cheats and the
 * controls.
 * Keep it in line with the README when the rules or the controls change.
 */
final class HowToPanel extends VBox
{
    private static final double WIDTH = 1160;
    private static final double TEXT_HEIGHT = 760;
    private static final double EXAMPLE_RADIUS = 22;
    private static final double EXAMPLE_CAPTION = 110;
    private static final double KEY_COLUMN = 240;

    HowToPanel(Runnable close)
    {
        super(18);
        getStyleClass().addAll("dialog", "help-panel");
        setPrefWidth(WIDTH);
        VBox text = new VBox(12);
        text.getStyleClass().add("help-text");
        addGoal(text);
        addGuessing(text);
        addClues(text);
        addExample(text);
        addSettings(text);
        addCheats(text);
        addControls(text);
        ScrollPane scroll = Scrolling.vertical(text, "help-scroll");
        scroll.setPrefViewportHeight(TEXT_HEIGHT);
        Button closeButton = Ui.button("Close", close);
        closeButton.getStyleClass().add("btn-primary");
        HBox bottom = new HBox(closeButton);
        bottom.setAlignment(Pos.CENTER);
        getChildren().addAll(Ui.label("How to play", "dialog-title"), scroll, bottom);
    }

    private static void addGoal(VBox text)
    {
        text.getChildren().add(heading("The goal"));
        text.getChildren().add(paragraph("The computer hides a secret code: a row of colored pegs. Find it! After every guess, clues tell you how close you came. Crack the code before you run out of rows."));
    }

    private static void addGuessing(VBox text)
    {
        text.getChildren().add(heading("Making a guess"));
        text.getChildren().add(bullet("Your guesses fill the board from the bottom up. The active row is the highlighted one, and a ring marks its selected spot."));
        text.getChildren().add(bullet("Click a color on the left: it goes into the selected spot, and the next empty spot gets selected."));
        text.getChildren().add(bullet("With blanks on, Blank, first in the palette, works like a color: it leaves the selected spot empty, and the selection moves on. Without blanks, it's grayed out."));
        text.getChildren().add(bullet("Click a spot of the active row to select it. Right-click a spot for its menu: Remove empties it, Pin pins it."));
        text.getChildren().add(bullet("Pin the spots you're sure of. A pinned spot shows a small padlock and keeps its peg, even an empty one: colors and keys leave it alone, and it carries over into every next row until you unpin it. The game never tells you whether a pin is right."));
        text.getChildren().add(bullet("Click a peg in an earlier row to use its color again. With blanks on, an empty spot of an earlier row gives the blank."));
        text.getChildren().add(bullet("Press Guess to play the row. Any row can be played: spots may stay empty and colors may repeat."));
    }

    private static void addClues(VBox text)
    {
        text.getChildren().add(heading("Reading the clues"));
        text.getChildren().add(paragraph("Every guess gets one clue per peg, on the right of its row:"));
        text.getChildren().add(ClueMarker.withText(ClueMarker.Kind.EXACT, "A peg of the right color in the right spot.", "help-body"));
        text.getChildren().add(ClueMarker.withText(ClueMarker.Kind.MISPLACED, "A peg of a color the code has, but in another spot.", "help-body"));
        text.getChildren().add(ClueMarker.withText(ClueMarker.Kind.MISS, "A peg that earns nothing: its color isn't in the code (or the code has fewer pegs of it).", "help-body"));
        text.getChildren().add(paragraph("The clues are only counted: green checks come first, then yellow ones, so their order doesn't tell which peg earned which. Hover over the clues of a row to read them in words."));
        text.getChildren().add(paragraph("Each peg of the code gives at most one clue: guess a color twice when the code has it once, and only one of the two earns a check."));
    }

    /**
     * A worked example, picked so that its clues can't pass for positions: they come in another order than the pegs
     * that earned them, and no peg of the guess has the color of a clue (green, yellow, white).
     */
    private static void addExample(VBox text)
    {
        PegColors colors = PegColors.of(GameSettings.MAX_COLORS);
        int red = colors.find("Red");
        int blue = colors.find("Blue");
        int white = colors.find("White");
        int purple = colors.find("Purple");
        int orange = colors.find("Orange");
        int[] code = { red, blue, white, purple };
        int[] guess = { blue, red, orange, purple };
        text.getChildren().add(heading("An example"));
        text.getChildren().add(exampleRow("Code", colors, code, null));
        text.getChildren().add(exampleRow("Guess", colors, guess, Rules.score(code, guess)));
        text.getChildren().add(paragraph("Purple is in the right spot: a green check. Blue and red are in the code, but in other spots: two yellow checks. Orange isn't in the code: an empty circle."));
        text.getChildren().add(paragraph("The clues don't follow the order of the pegs: green checks always come first, then yellow ones, then empty circles. Here the green check comes first, but purple, the peg that earned it, is the last one. So the clues tell you how many pegs are right, not which ones."));
    }

    private static void addSettings(VBox text)
    {
        text.getChildren().add(heading("Blanks and duplicates"));
        text.getChildren().add(paragraph("Both are off at first. Turn them on in the menu for a harder game. They only change the code: your guesses may always leave spots empty and repeat colors."));
        text.getChildren().add(bullet("Allow blanks: the code may have empty spots. A spot you leave empty, or fill with Blank, is your guess for \"empty here\": it earns clues just like a color. Even a completely empty row can be played: it earns a green check for every empty spot of the code. Without blanks, the code has no empty spots, so an empty spot of your guess earns nothing."));
        text.getChildren().add(bullet("Allow duplicates: a color may appear more than once in the code, and so may the empty spot. Without duplicates, all the pegs of the code are different, and it has at most one empty spot."));
        text.getChildren().add(heading("Hard mode"));
        text.getChildren().add(paragraph("Hard mode (no cheats), in the menu, turns the two cheats off for the next game: Reveal a peg and Cross out a color stay grayed out. Solve and pins still work, and a win says it was in hard mode."));
        text.getChildren().add(heading("Winning"));
        text.getChildren().add(paragraph("A green check for every peg means you cracked the code. If you use up the last row without that, the code is revealed. Either way, the menu comes up for the next game."));
    }

    private static void addCheats(VBox text)
    {
        text.getChildren().add(heading("Cheats"));
        text.getChildren().add(paragraph("Stuck? A cheat gives you a piece of the answer that the clues don't give. Both cheats ask first, and every use is counted: the status card shows how many you used, and so does the result when you crack the code. In hard mode, both are off."));
        text.getChildren().add(bullet("Reveal a peg: the game turns over one of the hidden pegs of the code, picked at random (it may be one you know already), and puts a padlock on it. A padlock on an empty hole means that spot of the code is empty. Your active row stays as it is. Revealing the last hidden peg ends the game, like Solve."));
        text.getChildren().add(bullet("Cross out a color: the game picks one of the colors the code doesn't have and strikes it through. It can't be played any more: it leaves the active row, even pinned spots, and its key and its pegs in earlier rows do nothing. With blanks on, it may cross out the blank instead, when the code has no empty spot: then Blank, Space and the empty spots of earlier rows do nothing, and pinned empty spots get unpinned, but you can still leave spots empty. When everything left is in the code, a note under the palette says so, and the button turns off."));
    }

    private static void addControls(VBox text)
    {
        text.getChildren().add(heading("Mouse, buttons and keys"));
        GridPane grid = new GridPane();
        grid.setHgap(24);
        grid.setVgap(10);
        ColumnConstraints textColumn = new ColumnConstraints();
        textColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().add(new ColumnConstraints(KEY_COLUMN));
        grid.getColumnConstraints().add(textColumn);
        int row = 0;
        row = addKey(grid, row, "Click", "A color or Blank puts it in the selected spot. A spot of the active row gets selected. A peg of an earlier row puts its color in the selected spot, and an empty spot of one puts the blank.");
        row = addKey(grid, row, "Right-click", "A spot of the active row opens its menu: Remove empties it, Pin pins it, Unpin frees it again.");
        row = addKey(grid, row, "Guess · Enter", "Plays the active row.");
        row = addKey(grid, row, "Solve", "Gives up and shows the code.");
        row = addKey(grid, row, "Reveal a peg", "A cheat: turns over a hidden peg of the code.");
        row = addKey(grid, row, "Cross out a color", "A cheat: crosses out a color that isn't in the code.");
        row = addKey(grid, row, "Menu · Esc", "The settings and a new game. Esc closes it again.");
        row = addKey(grid, row, "1 – 9, 0", "Put a color in the selected spot, in palette order.");
        row = addKey(grid, row, "Space", "Puts the blank in the selected spot, like a color: it stays empty, and the selection moves on.");
        row = addKey(grid, row, "←  →", "Move the selection.");
        row = addKey(grid, row, "Backspace", "Empties a spot, like deleting a letter. Delete empties the selected spot.");
        addKey(grid, row, "F11", "Full screen on and off.");
        text.getChildren().add(grid);
    }

    private static int addKey(GridPane grid, int row, String key, String action)
    {
        grid.add(Ui.label(key, "help-key"), 0, row);
        grid.add(Ui.wrapped(action, "help-body"), 1, row);
        return row + 1;
    }

    /** A row of example pegs with a caption, and its clues when {@code feedback} isn't null. */
    private static HBox exampleRow(String caption, PegColors colors, int[] pegs, Feedback feedback)
    {
        Label label = Ui.label(caption, "help-key");
        Ui.fixWidth(label, EXAMPLE_CAPTION);
        HBox row = new HBox(10, label);
        row.setAlignment(Pos.CENTER_LEFT);
        for (int peg : pegs)
        {
            PegView view = new PegView(colors, EXAMPLE_RADIUS, false);
            view.show(peg);
            row.getChildren().add(view);
        }
        if (feedback != null)
        {
            ClueView clues = new ClueView(pegs.length);
            clues.show(feedback, false);
            HBox.setMargin(clues, new Insets(0, 0, 0, 20));
            row.getChildren().add(clues);
        }
        return row;
    }

    private static Label heading(String text)
    {
        return Ui.label(text, "help-heading");
    }

    private static Label paragraph(String text)
    {
        return Ui.wrapped(text, "help-body");
    }

    /** A bullet point whose text wraps past the bullet. */
    private static HBox bullet(String text)
    {
        Label dot = Ui.label("•", "help-body");
        dot.setMinWidth(26);
        Label body = Ui.wrapped(text, "help-body");
        HBox.setHgrow(body, Priority.ALWAYS);
        HBox line = new HBox(4, dot, body);
        line.setAlignment(Pos.TOP_LEFT);
        return line;
    }
}
