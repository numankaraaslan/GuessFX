package com.numankaraaslan.guess;

import com.numankaraaslan.guess.ui.GuessApp;
import javafx.application.Application;

/**
 * Starts the game.
 *
 * <p>This class must not extend {@link Application}. When the main class of a jar is a JavaFX Application and JavaFX is
 * on the class path (as in the runnable jar and the packaged apps), the java launcher refuses to start with "JavaFX
 * runtime components are missing". A plain class that calls {@link Application#launch} avoids that check.</p>
 */
public final class Main
{
    private Main()
    {
    }

    public static void main(String[] args)
    {
        Application.launch(GuessApp.class, args);
    }
}
