package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Game;
import com.numankaraaslan.guess.game.GameSettings;
import com.numankaraaslan.guess.game.GameStatus;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * The menu overlay. It is the first thing shown when the game starts, it comes up after a win or a loss, and the Menu
 * button (or Esc) opens it any time.
 *
 * <p>At the top it shows the result of a game that just ended, with its code, or where the current game stands. Below
 * that come the settings of the next game, the buttons New game, Continue, How to play and Quit, and dark mode.
 * Settings changes go to the screen at once, but only the next new game uses them: Continue returns to the current
 * game unchanged.</p>
 */
final class MenuPanel extends VBox
{
    private static final double WIDTH = 880;
    private static final double CODE_RADIUS = 24;
    private static final double LABEL_COLUMN = 210;
    /** Wide enough for a stepper with its outer buttons. */
    private static final double CONTROL_COLUMN = 340;
    /** The step of the outer buttons of Guesses, whose range is wide. */
    private static final int GUESS_STEP = 5;

    /** What the controls of the menu do. */
    private enum Action
    {
        SETTINGS, DARK_MODE, NEW_GAME, CONTINUE, HELP, QUIT
    }

    private final GameScreen screen;
    private final Stepper colors;
    private final Stepper pegs;
    private final Stepper guesses;
    private final CheckBox blanks;
    private final CheckBox duplicates;
    private final CheckBox hard;
    private final CheckBox darkMode;
    private final Label warning = Ui.wrapped("", "menu-warning");
    private final Button newGame;

    /**
     * @param screen   the game screen, which carries out the buttons
     * @param settings the settings to show (those of the next game)
     * @param dark     whether dark mode is on
     * @param game     the current game, or null before the first one
     */
    MenuPanel(GameScreen screen, GameSettings settings, boolean dark, Game game)
    {
        super(16);
        this.screen = screen;
        getStyleClass().addAll("dialog", "menu-panel");
        setAlignment(Pos.TOP_CENTER);
        setPrefWidth(WIDTH);
        colors = new Stepper(GameSettings.MIN_COLORS, GameSettings.MAX_COLORS, settings.colors(), 0);
        pegs = new Stepper(GameSettings.MIN_PEGS, GameSettings.MAX_PEGS, settings.pegs(), 0);
        guesses = new Stepper(GameSettings.MIN_GUESSES, GameSettings.MAX_GUESSES, settings.guesses(), GUESS_STEP);
        colors.setOnChange(new Do(Action.SETTINGS));
        pegs.setOnChange(new Do(Action.SETTINGS));
        guesses.setOnChange(new Do(Action.SETTINGS));
        blanks = Ui.checkBox("Allow blanks", settings.blanks(), new Do(Action.SETTINGS));
        duplicates = Ui.checkBox("Allow duplicates", settings.duplicates(), new Do(Action.SETTINGS));
        hard = Ui.checkBox("Hard mode (no cheats)", settings.hard(), new Do(Action.SETTINGS));
        darkMode = Ui.checkBox("Dark mode", dark, new Do(Action.DARK_MODE));
        newGame = Ui.button("New game", new Do(Action.NEW_GAME));
        newGame.getStyleClass().add("btn-primary");
        getChildren().add(header(game));
        getChildren().add(Ui.separator());
        getChildren().add(Ui.label("Next game", "section-title"));
        getChildren().add(form());
        getChildren().add(warning);
        getChildren().add(Ui.separator());
        getChildren().add(buttons(game));
        getChildren().add(footer());
        refresh(settings);
    }

    /** The title: the result of a finished game with its code, or the name of the game and where it stands. */
    private static VBox header(Game game)
    {
        VBox header = new VBox(6);
        header.setAlignment(Pos.CENTER);
        if (game == null || !game.isOver())
        {
            String line = game == null ? "Crack the secret color code!" : "Game in progress: guess " + (game.guessesMade() + 1) + " of " + game.settings().guesses() + ".";
            header.getChildren().addAll(Ui.label("GuessFX", "menu-title"), Ui.label(line, "menu-subtitle"));
            return header;
        }
        GameStatus status = game.status();
        String title = "Code revealed";
        String tone = "result-revealed";
        String line = "The code was:";
        if (status == GameStatus.WON)
        {
            title = "You cracked it!";
            tone = "result-won";
            line = "You found the code in " + Texts.result(game) + ":";
        }
        else if (status == GameStatus.LOST)
        {
            title = "Out of guesses";
            tone = "result-lost";
        }
        header.getChildren().addAll(Ui.label(title, "menu-title", tone), Ui.label(line, "menu-subtitle"), codeRow(game));
        return header;
    }

    /** The code of a finished game. */
    private static HBox codeRow(Game game)
    {
        PegColors palette = PegColors.of(game.settings().colors());
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER);
        for (int peg : game.code())
        {
            PegView view = new PegView(palette, CODE_RADIUS, false);
            view.show(peg);
            row.getChildren().add(view);
        }
        return row;
    }

    private GridPane form()
    {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("menu-form");
        grid.setHgap(18);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.getColumnConstraints().add(new ColumnConstraints(LABEL_COLUMN));
        grid.getColumnConstraints().add(new ColumnConstraints(CONTROL_COLUMN));
        grid.add(Ui.label("Colors", "form-label"), 0, 0);
        grid.add(colors, 1, 0);
        grid.add(Ui.label("Pegs per row", "form-label"), 0, 1);
        grid.add(pegs, 1, 1);
        grid.add(Ui.label("Guesses", "form-label"), 0, 2);
        grid.add(guesses, 1, 2);
        grid.add(blanks, 0, 3, 2, 1);
        grid.add(duplicates, 0, 4, 2, 1);
        grid.add(hard, 0, 5, 2, 1);
        return grid;
    }

    private HBox buttons(Game game)
    {
        boolean over = game != null && game.isOver();
        Button resume = Ui.button(over ? "Show board" : "Continue", new Do(Action.CONTINUE));
        resume.setDisable(game == null);
        Button help = Ui.button("How to play", new Do(Action.HELP));
        Button quit = Ui.button("Quit", new Do(Action.QUIT));
        HBox row = new HBox(16, newGame, resume, help, quit);
        row.setAlignment(Pos.CENTER);
        return row;
    }

    private HBox footer()
    {
        HBox footer = new HBox(darkMode, Ui.hGrow(), Ui.label("Version " + GuessApp.VERSION, "version-text"));
        footer.setAlignment(Pos.CENTER_LEFT);
        return footer;
    }

    /** Shows whether a game can start with these settings: if not, the warning says why and New game is disabled. */
    private void refresh(GameSettings settings)
    {
        boolean playable = settings.isPlayable();
        warning.setText(playable ? "" : "Without duplicates, " + settings.pegs() + " pegs need at least " + settings.pegs() + " colors (the blank counts as one). Allow duplicates, add colors or use fewer pegs.");
        warning.setVisible(!playable);
        warning.setManaged(!playable);
        newGame.setDisable(!playable);
    }

    private void settingsChanged()
    {
        GameSettings settings = new GameSettings(colors.value(), pegs.value(), guesses.value(), blanks.isSelected(), duplicates.isSelected(), hard.isSelected());
        screen.setNextSettings(settings);
        refresh(settings);
    }

    /** Carries out one action of the menu. */
    private final class Do implements Runnable
    {
        private final Action action;

        Do(Action action)
        {
            this.action = action;
        }

        @Override
        public void run()
        {
            switch (action)
            {
                case SETTINGS:
                    settingsChanged();
                    break;
                case DARK_MODE:
                    screen.setDarkMode(darkMode.isSelected());
                    break;
                case NEW_GAME:
                    screen.newGame();
                    break;
                case CONTINUE:
                    screen.closeMenu();
                    break;
                case HELP:
                    screen.openHelp();
                    break;
                case QUIT:
                    Platform.exit();
                    break;
                default:
                    break;
            }
        }
    }
}
