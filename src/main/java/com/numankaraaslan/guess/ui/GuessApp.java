package com.numankaraaslan.guess.ui;

import java.net.URL;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.stage.Screen;
import javafx.stage.Stage;

/** The JavaFX application: one window that shows the {@link GameScreen}, scaled to fit. Started by {@code Main}. */
public final class GuessApp extends Application
{
    /** The version shown in the menu. Keep it equal to the version in pom.xml. */
    public static final String VERSION = "1.0.0";

    private static final String[] STYLESHEETS = { "/com/numankaraaslan/guess/css/app.css", "/com/numankaraaslan/guess/css/game.css" };

    /** The window icon (512 x 512, also the app icon on macOS and Linux). Without it, the window keeps the default icon. */
    private static final String ICON = "/com/numankaraaslan/guess/images/guessfx-icon.png";

    /** Share of the screen the window takes when the game starts. */
    private static final double SCREEN_SHARE = 0.9;

    private Stage stage;

    @Override
    public void start(Stage primaryStage)
    {
        stage = primaryStage;
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double width = screen.getWidth() * SCREEN_SHARE;
        double height = width * FitPane.HEIGHT / FitPane.WIDTH;
        if (height > screen.getHeight() * SCREEN_SHARE)
        {
            height = screen.getHeight() * SCREEN_SHARE;
            width = height * FitPane.WIDTH / FitPane.HEIGHT;
        }
        Scene scene = new Scene(new FitPane(new GameScreen()), width, height);
        for (String stylesheet : STYLESHEETS)
        {
            URL url = GuessApp.class.getResource(stylesheet);
            if (url != null)
            {
                scene.getStylesheets().add(url.toExternalForm());
            }
        }
        scene.addEventFilter(KeyEvent.KEY_PRESSED, new FullScreenKey());
        stage.setScene(scene);
        stage.setTitle("GuessFX");
        URL icon = GuessApp.class.getResource(ICON);
        if (icon != null)
        {
            stage.getIcons().add(new Image(icon.toExternalForm()));
        }
        stage.setMinWidth(640);
        stage.setMinHeight(400);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("Press F11 to leave full screen.");
        stage.show();
    }

    /** F11 toggles full screen. Esc is left to the game (it opens and closes the menu). */
    private final class FullScreenKey implements EventHandler<KeyEvent>
    {
        @Override
        public void handle(KeyEvent event)
        {
            if (event.getCode() == KeyCode.F11)
            {
                stage.setFullScreen(!stage.isFullScreen());
                event.consume();
            }
        }
    }
}
