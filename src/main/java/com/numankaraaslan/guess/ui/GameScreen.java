package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Draft;
import com.numankaraaslan.guess.game.Game;
import com.numankaraaslan.guess.game.GameSettings;
import com.numankaraaslan.guess.game.GameStatus;
import com.numankaraaslan.guess.game.Peg;
import com.numankaraaslan.guess.game.Rules;
import java.util.EnumSet;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The one screen of the game: the palette with the Solve, Reveal a peg, Cross out a color and Guess buttons on the left,
 * the board in the middle, the status, the game summary and the How to play and Menu buttons on the right, the
 * overlays (menu, how to play, the questions of Solve and the cheats) on top, and above them all the confetti of a
 * win.
 *
 * <p>It holds the current {@link Game} and the {@link Draft} of the active row, turns clicks and keys into changes of
 * them and redraws what changed. Before the first game there is no game: the menu is open, and the board behind it
 * shows the size the chosen settings give.</p>
 */
public final class GameScreen extends StackPane
{
    private static final double LEFT_WIDTH = 380;
    private static final double RIGHT_WIDTH = 400;
    /** After a win or a loss, the menu comes up this long after the last guess, once the code has turned over. */
    private static final double MENU_DELAY = 1800;
    /** The style class on the scene root that switches app.css to the dark colors. */
    private static final String DARK_THEME = "theme-dark";
    /** The style class that gives the spot menu, a window of its own, the dark colors (see app.css). */
    private static final String DARK_MENU = "menu-dark";
    /** The keys of the colors, in palette order: 1 to 9, then 0 for the tenth. */
    private static final KeyCode[] DIGIT_KEYS = { KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3, KeyCode.DIGIT4, KeyCode.DIGIT5, KeyCode.DIGIT6, KeyCode.DIGIT7, KeyCode.DIGIT8, KeyCode.DIGIT9, KeyCode.DIGIT0 };
    private static final KeyCode[] NUMPAD_KEYS = { KeyCode.NUMPAD1, KeyCode.NUMPAD2, KeyCode.NUMPAD3, KeyCode.NUMPAD4, KeyCode.NUMPAD5, KeyCode.NUMPAD6, KeyCode.NUMPAD7, KeyCode.NUMPAD8, KeyCode.NUMPAD9, KeyCode.NUMPAD0 };
    /** Keys that act once per press: holding one down doesn't repeat it (a held Enter would play row after row). */
    private static final Set<KeyCode> NO_REPEAT = EnumSet.of(KeyCode.ENTER, KeyCode.ESCAPE);
    /** Guess ignores a press this soon after a guess or a new game, so a double-click can't play an empty row. */
    private static final long GUESS_PAUSE = TimeUnit.MILLISECONDS.toNanos(500);

    /** What the buttons of the screen, the answers to its questions and the spot menu do. */
    private enum Command
    {
        GUESS, SOLVE, REVEAL, ASK_REVEAL_PEG, REVEAL_PEG, ASK_CROSS_OUT, CROSS_OUT, KEEP_PLAYING, HELP, CLOSE_HELP, MENU, REMOVE_SPOT, PIN_SPOT
    }

    private final Random random = new Random();
    private final OverlayLayer overlays = new OverlayLayer();
    private final Confetti confetti = new Confetti();
    private final StackPane paletteBox = new StackPane();
    private final StackPane boardBox = new StackPane();
    private final StatusCard status = new StatusCard();
    private final Label summary = Ui.wrapped("", "card-text");
    private final Button guessButton = Ui.button("Guess", new Press(Command.GUESS));
    private final Button solveButton = Ui.button("Solve", new Press(Command.SOLVE));
    /** A cheat: asks first, then the game turns over a hidden peg of the code. */
    private final Button revealButton = Ui.button("Reveal a peg", new Press(Command.ASK_REVEAL_PEG));
    /** The cheat: asks first, then the game crosses out a color that isn't in the code. */
    private final Button crossOutButton = Ui.button("Cross out a color", new Press(Command.ASK_CROSS_OUT));
    private final MenuItem removeItem = Ui.menuItem("Remove", new Press(Command.REMOVE_SPOT));
    private final MenuItem pinItem = Ui.menuItem("Pin", new Press(Command.PIN_SPOT));
    /** The right-click menu of a spot of the active row. */
    private final ContextMenu spotMenu = new ContextMenu(removeItem, pinItem);
    private final KeyFilter keys = new KeyFilter();
    /** The keys of NO_REPEAT that are held down now. */
    private final Set<KeyCode> held = EnumSet.noneOf(KeyCode.class);
    /** Guess does nothing before this moment (a System.nanoTime value); see GUESS_PAUSE. */
    private long guessPauseEnd = System.nanoTime();
    private GameSettings nextSettings = GameSettings.DEFAULT;
    private boolean darkMode;
    private Game game;
    private Draft draft;
    private BoardView board;
    private PalettePanel palette;
    private Overlay menu;
    private Overlay help;
    private Overlay question;
    private PauseTransition menuTimer;
    /** The spot the spot menu was opened for. */
    private int menuSpot;
    /** Set once the cheat found nothing to cross out: everything left (the blank too, unless it's crossed out) is in the code. */
    private boolean allLeftInCode;

    /** Builds the screen with an empty board of the default settings and opens the menu, where the first game starts. */
    public GameScreen()
    {
        getStyleClass().add("screen");
        HBox columns = new HBox(36, leftColumn(), boardBox, rightColumn());
        columns.setPadding(new Insets(32));
        HBox.setHgrow(boardBox, Priority.ALWAYS);
        getChildren().addAll(columns, overlays, confetti);
        showBoard(nextSettings);
        refresh();
        sceneProperty().addListener(new SceneWatcher());
        openMenu();
    }

    private VBox leftColumn()
    {
        guessButton.getStyleClass().addAll("btn-primary", "guess-button");
        guessButton.setMaxWidth(Double.MAX_VALUE);
        solveButton.setMaxWidth(Double.MAX_VALUE);
        solveButton.setGraphic(new ClueMarker(ClueMarker.Kind.EXACT));
        solveButton.getStyleClass().add("icon-button");
        revealButton.setMaxWidth(Double.MAX_VALUE);
        revealButton.setGraphic(Icons.bulb());
        revealButton.getStyleClass().add("icon-button");
        crossOutButton.setMaxWidth(Double.MAX_VALUE);
        crossOutButton.setGraphic(Icons.bulb());
        crossOutButton.getStyleClass().add("icon-button");
        paletteBox.setAlignment(Pos.TOP_LEFT);
        VBox column = new VBox(16);
        column.getChildren().add(Ui.label("GuessFX", "app-title"));
        column.getChildren().add(Ui.label("Colors", "section-title"));
        column.getChildren().add(paletteBox);
        column.getChildren().add(Ui.vGrow());
        column.getChildren().add(solveButton);
        column.getChildren().add(revealButton);
        column.getChildren().add(crossOutButton);
        column.getChildren().add(guessButton);
        Ui.fixWidth(column, LEFT_WIDTH);
        return column;
    }

    private VBox rightColumn()
    {
        Button helpButton = Ui.button("How to play", new Press(Command.HELP));
        Button menuButton = Ui.button("Menu", new Press(Command.MENU));
        helpButton.setMaxWidth(Double.MAX_VALUE);
        menuButton.setMaxWidth(Double.MAX_VALUE);
        VBox gameCard = new VBox(8, Ui.label("This game", "card-title"), summary);
        gameCard.getStyleClass().add("card");
        VBox buttons = new VBox(12, helpButton, menuButton);
        VBox column = new VBox(18, status, gameCard, Ui.vGrow(), buttons);
        Ui.fixWidth(column, RIGHT_WIDTH);
        return column;
    }

    // ------------------------------------------------------------------ the game

    /** Starts a new game with the settings chosen in the menu, and closes the menu. */
    void newGame()
    {
        if (!nextSettings.isPlayable())
        {
            return;
        }
        stopMenuTimer();
        confetti.stop();
        game = Game.random(nextSettings, random);
        draft = new Draft(nextSettings.pegs());
        allLeftInCode = false;
        showBoard(nextSettings);
        board.setActive(0);
        board.setInteractive(true);
        board.scrollToBottom();
        showDraft();
        pauseGuess();
        closeMenu();
    }

    /** Builds the board and the palette for these settings: for a new game, or as the preview before the first one. */
    private void showBoard(GameSettings settings)
    {
        PegColors colors = PegColors.of(settings.colors());
        board = new BoardView(this, settings, colors);
        boardBox.getChildren().setAll(board);
        palette = new PalettePanel(this, colors, settings.blanks());
        paletteBox.getChildren().setAll(palette);
        summary.setText(Texts.summary(settings));
    }

    private boolean isPlaying()
    {
        return game != null && game.status() == GameStatus.PLAYING;
    }

    /** The active row: the row of the next guess. */
    private int activeRow()
    {
        return game.guessesMade();
    }

    /**
     * Puts a color, or the blank ({@link Peg#EMPTY}), into the selected spot of the active row. Anything else, like a
     * digit key past the last color, the blank without blanks, something crossed out, or a row whose spots are all
     * pinned, does nothing.
     */
    void putPeg(int peg)
    {
        if (!isPlaying() || !canPick(peg) || draft.cursor() < 0)
        {
            return;
        }
        int spot = draft.cursor();
        draft.put(peg);
        showDraft();
        board.popSpot(activeRow(), spot);
    }

    /** True when the palette offers {@code peg}: a color of the game, or the blank with blanks on, if it isn't crossed out. */
    private boolean canPick(int peg)
    {
        boolean offered = Rules.isColor(game.settings(), peg) || (peg == Peg.EMPTY && game.settings().blanks());
        return offered && !game.isCrossedOut(peg);
    }

    /** Selects a spot of the active row. */
    void selectSpot(int spot)
    {
        if (isPlaying())
        {
            draft.select(spot);
            showDraft();
        }
    }

    /** Opens the right-click menu of a spot of the active row: Remove empties it, Pin pins it (Unpin when it's pinned). */
    void openSpotMenu(int spot, Node anchor, double screenX, double screenY)
    {
        if (!isPlaying())
        {
            return;
        }
        menuSpot = spot;
        boolean pinned = draft.isPinned(spot);
        removeItem.setDisable(pinned || draft.peg(spot) == Peg.EMPTY);
        pinItem.setText(pinned ? "Unpin" : "Pin");
        spotMenu.show(anchor, screenX, screenY);
    }

    /** Pins a spot of the active row, or unpins it when it is pinned. */
    private void togglePin(int spot)
    {
        if (!isPlaying())
        {
            return;
        }
        if (draft.isPinned(spot))
        {
            draft.unpin(spot);
        }
        else
        {
            draft.pin(spot);
        }
        showDraft();
    }

    /** Reveal a peg: asks first, since it's a cheat. */
    private void askRevealPeg()
    {
        if (!cheatsAllowed() || !overlays.isEmpty())
        {
            return;
        }
        question = overlays.show(Dialogs.question("Use a cheat?", "Do you want to reveal a peg of the code? The game picks one of the hidden pegs.", "Reveal a peg", new Press(Command.REVEAL_PEG), "Keep playing", new Press(Command.KEEP_PLAYING)), new Press(Command.KEEP_PLAYING));
    }

    /**
     * The cheat of the code: the game turns over a hidden peg of the code, picked at random, and puts a padlock on it. The
     * active row stays as it is. Revealing the last hidden peg ends the game, like Solve.
     */
    private void revealPeg()
    {
        overlays.close(question);
        if (!cheatsAllowed())
        {
            return;
        }
        int spot = game.revealPeg(random);
        board.revealPeg(spot, game.codePeg(spot));
        if (game.isOver())
        {
            finish();
        }
        else
        {
            refresh();
        }
    }

    /** Cross out a color: asks first, since it's a cheat. */
    private void askCrossOut()
    {
        if (!canCrossOut() || !overlays.isEmpty())
        {
            return;
        }
        String text = "The game crosses out one color that isn't in the code. You can't play it any more.";
        if (blankInPlay())
        {
            text = "The game crosses out one color that isn't in the code, or the blank if the code has no empty spot. You can't pick it any more.";
        }
        question = overlays.show(Dialogs.question("Use a cheat?", text, "Cross out a color", new Press(Command.CROSS_OUT), "Keep playing", new Press(Command.KEEP_PLAYING)), new Press(Command.KEEP_PLAYING));
    }

    /**
     * The cheat: the game crosses out a color, or the blank, that isn't in the code. A color can't be played any more,
     * so it leaves the active row, pinned spots too. The blank can't be picked any more and the pinned empty spots are
     * unpinned, but spots may still be left empty. When there is nothing to cross out, the palette says that everything
     * left is in the code.
     */
    private void crossOutColor()
    {
        overlays.close(question);
        if (!canCrossOut())
        {
            return;
        }
        OptionalInt crossed = game.crossOut(random);
        if (crossed.isEmpty())
        {
            allLeftInCode = true;
            palette.showAllInCode(blankInPlay());
            refresh();
            return;
        }
        int peg = crossed.getAsInt();
        palette.crossOut(peg);
        board.crossOut(peg);
        draft.crossOut(peg);
        showDraft();
    }

    /**
     * True while the cheat can still tell something. Once it has found nothing to cross out, or everything is crossed
     * out, it has nothing more to tell: the button is off, and the palette already shows why.
     */
    private boolean canCrossOut()
    {
        return cheatsAllowed() && !allLeftInCode && game.notCrossedOut() > 0;
    }

    /** True when the cheat may still cross out the blank, as far as the player knows: blanks are on, and it isn't crossed out. */
    private boolean blankInPlay()
    {
        return game.settings().blanks() && !game.isCrossedOut(Peg.EMPTY);
    }

    /** True while the game is on, unless it's in hard mode: then the cheat buttons stay disabled for the whole game. */
    private boolean cheatsAllowed()
    {
        return isPlaying() && !game.settings().hard();
    }

    /** Empties a spot of the active row and selects it. A pinned spot stays as it is. */
    void clearSpot(int spot)
    {
        if (isPlaying())
        {
            draft.clear(spot);
            showDraft();
        }
    }

    private void backspace()
    {
        if (isPlaying())
        {
            draft.backspace();
            showDraft();
        }
    }

    private void moveSelection(int step)
    {
        if (isPlaying())
        {
            draft.moveCursor(step);
            showDraft();
        }
    }

    /** Plays the active row as a guess, whatever it holds: empty spots, repeated colors, even nothing at all. */
    private void guess()
    {
        if (!isPlaying() || System.nanoTime() - guessPauseEnd < 0)
        {
            return;
        }
        pauseGuess();
        int row = activeRow();
        board.showGuess(row, game.guess(draft.pegs()));
        if (game.isOver())
        {
            finish();
            return;
        }
        draft = draft.next();
        board.setActive(row + 1);
        showDraft();
        board.scrollIntoView(row + 1);
    }

    /** Makes Guess ignore presses for a moment (see GUESS_PAUSE). */
    private void pauseGuess()
    {
        guessPauseEnd = System.nanoTime() + GUESS_PAUSE;
    }

    /**
     * Ends the game on the board: locks it, turns the code over and, after a win or a loss, opens the menu. A win, with
     * cheats or without, rains confetti.
     */
    private void finish()
    {
        spotMenu.hide();
        board.setInteractive(false);
        if (game.status() == GameStatus.WON)
        {
            board.markWon(game.guessesMade() - 1);
            confetti.rain(PegColors.of(game.settings().colors()));
        }
        board.revealCode(game.code());
        refresh();
        if (game.status() != GameStatus.REVEALED)
        {
            menuTimer = Animations.after(MENU_DELAY, new MenuAfterGame());
        }
    }

    /** Solve: asks first, since it ends the game. */
    private void askSolve()
    {
        if (!isPlaying() || !overlays.isEmpty())
        {
            return;
        }
        question = overlays.show(Dialogs.question("Give up?", "Solve shows the secret code and ends this game.", "Show the code", new Press(Command.REVEAL), "Keep playing", new Press(Command.KEEP_PLAYING)), new Press(Command.KEEP_PLAYING));
    }

    /** Gives up: shows the code on the board. The menu doesn't open by itself, the board stays in view. */
    private void solve()
    {
        overlays.close(question);
        if (isPlaying())
        {
            game.reveal();
            finish();
        }
    }

    // ------------------------------------------------------------------ redrawing

    /** Redraws the active row, the buttons and the status, and closes the spot menu, made for the row as it was. */
    private void showDraft()
    {
        spotMenu.hide();
        board.showDraft(activeRow(), draft);
        refresh();
    }

    /** Enables what can be used now and updates the status. */
    private void refresh()
    {
        boolean playing = isPlaying();
        guessButton.setDisable(!playing);
        solveButton.setDisable(!playing);
        revealButton.setDisable(!cheatsAllowed());
        crossOutButton.setDisable(!canCrossOut());
        palette.setDisable(!playing);
        refreshStatus();
    }

    /**
     * The status card only reports where the game stands, with the cheats used so far; it never tells the player what to
     * do.
     */
    private void refreshStatus()
    {
        if (game == null)
        {
            status.show("Welcome!", null, null);
            return;
        }
        String cheats = Texts.cheatsUsed(game.cheats());
        String codeShown = "The code is shown at the top of the board.";
        if (cheats != null)
        {
            codeShown = codeShown + " " + cheats;
        }
        if (game.status() == GameStatus.WON)
        {
            status.show("You cracked it!", "status-good", "Found in " + Texts.result(game) + ".");
        }
        else if (game.status() == GameStatus.LOST)
        {
            status.show("Out of guesses", "status-bad", codeShown);
        }
        else if (game.status() == GameStatus.REVEALED)
        {
            status.show("Code revealed", null, codeShown);
        }
        else
        {
            status.show("Guess " + (game.guessesMade() + 1) + " of " + game.settings().guesses(), null, cheats);
        }
    }

    // ------------------------------------------------------------------ overlays

    /** Opens the menu (settings, new game). */
    void openMenu()
    {
        if (overlays.isOpen(menu))
        {
            return;
        }
        stopMenuTimer();
        menu = overlays.show(new MenuPanel(this, nextSettings, darkMode, game), null);
    }

    /** Continue: closes the menu, once there is a game to go back to. */
    void closeMenu()
    {
        if (game != null)
        {
            overlays.close(menu);
        }
    }

    /** Opens How to play, on top of whatever is open. */
    void openHelp()
    {
        if (!overlays.isOpen(help))
        {
            help = overlays.show(new HowToPanel(new Press(Command.CLOSE_HELP)), new Press(Command.CLOSE_HELP));
        }
    }

    /** Keeps the settings the menu shows for the next game. Before the first game, the board previews them. */
    void setNextSettings(GameSettings settings)
    {
        nextSettings = settings;
        if (game == null)
        {
            showBoard(settings);
            refresh();
        }
    }

    /** Switches the colors of the whole window between the light and the dark theme. */
    void setDarkMode(boolean on)
    {
        darkMode = on;
        Parent root = getScene() == null ? this : getScene().getRoot();
        root.getStyleClass().remove(DARK_THEME);
        spotMenu.getStyleClass().remove(DARK_MENU);
        if (on)
        {
            root.getStyleClass().add(DARK_THEME);
            spotMenu.getStyleClass().add(DARK_MENU);
        }
    }

    private void stopMenuTimer()
    {
        if (menuTimer != null)
        {
            menuTimer.stop();
            menuTimer = null;
        }
    }

    // ------------------------------------------------------------------ keys

    /** Esc closes the topmost overlay, or opens the menu when none is open. */
    private void escape()
    {
        Overlay top = overlays.top();
        if (top == null)
        {
            openMenu();
        }
        else if (top == question)
        {
            overlays.close(question);
        }
        else if (top == help)
        {
            overlays.close(help);
        }
        else if (top == menu)
        {
            closeMenu();
        }
    }

    /** Handles a key press; true if it was used. */
    private boolean handleKey(KeyEvent event)
    {
        KeyCode code = event.getCode();
        if (NO_REPEAT.contains(code) && !held.add(code))
        {
            // held down: the system repeats the key, but only its first press counts
            return true;
        }
        if (code == KeyCode.ESCAPE)
        {
            escape();
            return true;
        }
        if (!overlays.isEmpty())
        {
            return code == KeyCode.ENTER && menuEnter();
        }
        if (event.isShortcutDown() || event.isAltDown())
        {
            return false;
        }
        if (code == KeyCode.ENTER)
        {
            guess();
        }
        else if (code == KeyCode.BACK_SPACE)
        {
            backspace();
        }
        else if (code == KeyCode.DELETE)
        {
            clearSelected();
        }
        else if (code == KeyCode.LEFT)
        {
            moveSelection(-1);
        }
        else if (code == KeyCode.RIGHT)
        {
            moveSelection(1);
        }
        else if (code == KeyCode.SPACE)
        {
            putPeg(Peg.EMPTY);
        }
        else if (colorForKey(code) >= 0)
        {
            putPeg(colorForKey(code));
        }
        else
        {
            return false;
        }
        return true;
    }

    /** Enter in the menu: Continue while a game is on, New game otherwise. False when the menu isn't on top. */
    private boolean menuEnter()
    {
        if (overlays.top() != menu)
        {
            return false;
        }
        if (isPlaying())
        {
            closeMenu();
        }
        else
        {
            newGame();
        }
        return true;
    }

    private void clearSelected()
    {
        if (isPlaying() && draft.cursor() >= 0)
        {
            clearSpot(draft.cursor());
        }
    }

    /** The color a digit key stands for, or -1. */
    private static int colorForKey(KeyCode code)
    {
        for (int color = 0; color < DIGIT_KEYS.length; color++)
        {
            if (DIGIT_KEYS[color] == code || NUMPAD_KEYS[color] == code)
            {
                return color;
            }
        }
        return -1;
    }

    /** Runs a command of the screen. */
    private final class Press implements Runnable
    {
        private final Command command;

        Press(Command command)
        {
            this.command = command;
        }

        @Override
        public void run()
        {
            switch (command)
            {
                case GUESS:
                    guess();
                    break;
                case SOLVE:
                    askSolve();
                    break;
                case REVEAL:
                    solve();
                    break;
                case ASK_REVEAL_PEG:
                    askRevealPeg();
                    break;
                case REVEAL_PEG:
                    revealPeg();
                    break;
                case ASK_CROSS_OUT:
                    askCrossOut();
                    break;
                case CROSS_OUT:
                    crossOutColor();
                    break;
                case KEEP_PLAYING:
                    overlays.close(question);
                    break;
                case HELP:
                    openHelp();
                    break;
                case CLOSE_HELP:
                    overlays.close(help);
                    break;
                case MENU:
                    openMenu();
                    break;
                case REMOVE_SPOT:
                    clearSpot(menuSpot);
                    break;
                case PIN_SPOT:
                    togglePin(menuSpot);
                    break;
                default:
                    break;
            }
        }
    }

    /** Opens the menu after a win or a loss, unless the player opened something else meanwhile. */
    private final class MenuAfterGame implements Runnable
    {
        @Override
        public void run()
        {
            menuTimer = null;
            if (overlays.isEmpty())
            {
                openMenu();
            }
        }
    }

    /** Catches the keys for the whole window, before any control sees them. */
    private final class KeyFilter implements EventHandler<KeyEvent>
    {
        @Override
        public void handle(KeyEvent event)
        {
            if (event.getEventType() == KeyEvent.KEY_RELEASED)
            {
                held.remove(event.getCode());
            }
            else if (handleKey(event))
            {
                event.consume();
            }
        }
    }

    /** Installs the key filter on whatever scene shows the screen. */
    private final class SceneWatcher implements ChangeListener<Scene>
    {
        @Override
        public void changed(ObservableValue<? extends Scene> observable, Scene oldScene, Scene newScene)
        {
            if (oldScene != null)
            {
                oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, keys);
                oldScene.removeEventFilter(KeyEvent.KEY_RELEASED, keys);
            }
            if (newScene != null)
            {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, keys);
                newScene.addEventFilter(KeyEvent.KEY_RELEASED, keys);
            }
        }
    }
}
