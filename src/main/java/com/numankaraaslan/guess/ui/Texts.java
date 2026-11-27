package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Feedback;
import com.numankaraaslan.guess.game.Game;
import com.numankaraaslan.guess.game.GameSettings;

/** Texts built from numbers, shared by the views. */
final class Texts
{
    private Texts()
    {
    }

    /** "1 guess", "3 guesses". */
    static String count(int count, String one, String many)
    {
        return count + " " + (count == 1 ? one : many);
    }

    /** How a game was won: "6 guesses", "6 guesses, with 2 cheats", or "6 guesses, in hard mode". */
    static String result(Game game)
    {
        String text = count(game.guessesMade(), "guess", "guesses");
        if (game.settings().hard())
        {
            text = text + ", in hard mode";
        }
        else if (game.cheats() > 0)
        {
            text = text + ", with " + count(game.cheats(), "cheat", "cheats");
        }
        return text;
    }

    /** "1 cheat used.", "2 cheats used.", or null for none. */
    static String cheatsUsed(int cheats)
    {
        return cheats > 0 ? count(cheats, "cheat", "cheats") + " used." : null;
    }

    /** The clues in words: "2 in the right spot, 1 in another spot, 1 not in the code". */
    static String feedback(Feedback feedback, int pegs)
    {
        if (feedback.isSolved(pegs))
        {
            return "All " + pegs + " in the right spot!";
        }
        return feedback.exact() + " in the right spot, " + feedback.misplaced() + " in another spot, " + feedback.misses(pegs) + " not in the code";
    }

    /**
     * The settings in two lines, "7 colors · 4 pegs · 10 guesses" and "No blanks · No duplicates", and a third line in
     * hard mode.
     */
    static String summary(GameSettings settings)
    {
        String sizes = count(settings.colors(), "color", "colors") + " · " + count(settings.pegs(), "peg", "pegs") + " · " + count(settings.guesses(), "guess", "guesses");
        String blanks = settings.blanks() ? "Blanks allowed" : "No blanks";
        String duplicates = settings.duplicates() ? "Duplicates allowed" : "No duplicates";
        String hard = settings.hard() ? "\nHard mode: no cheats" : "";
        return sizes + "\n" + blanks + " · " + duplicates + hard;
    }
}
