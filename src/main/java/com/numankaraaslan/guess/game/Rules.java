package com.numankaraaslan.guess.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The rules: how a guess is scored, what a guess and a code may hold, and how a secret code is made.
 *
 * <p>An empty spot is the blank. Any row can be played as a guess, whatever the settings: spots may stay empty and
 * colors may repeat. The settings only shape the code: it has empty spots only when blanks are on, and without
 * duplicates no value appears twice in it.</p>
 */
public final class Rules
{
    private Rules()
    {
    }

    /**
     * Scores {@code guess} against {@code code}. A peg of the right color in the right spot is exact. Of the remaining
     * pegs, each one whose color the code also has in another spot is misplaced, but every peg of the code gives at most
     * one clue: two reds against a code with one red earn a single clue for red. An empty spot counts like one more
     * color, so it only earns clues against empty spots of the code: an empty row earns a green check for every empty
     * spot of the code.
     */
    public static Feedback score(int[] code, int[] guess)
    {
        if (code.length != guess.length)
        {
            throw new IllegalArgumentException("The guess has " + guess.length + " pegs, the code " + code.length);
        }
        int[] codeLeft = new int[GameSettings.MAX_COLORS + 1];
        int[] guessLeft = new int[GameSettings.MAX_COLORS + 1];
        int exact = 0;
        for (int spot = 0; spot < code.length; spot++)
        {
            if (code[spot] == guess[spot])
            {
                exact++;
            }
            else
            {
                codeLeft[symbol(code[spot])]++;
                guessLeft[symbol(guess[spot])]++;
            }
        }
        int misplaced = 0;
        for (int symbol = 0; symbol < codeLeft.length; symbol++)
        {
            misplaced += Math.min(codeLeft[symbol], guessLeft[symbol]);
        }
        return new Feedback(exact, misplaced);
    }

    /** True when {@code peg} is one of the colors of a game with these settings. */
    public static boolean isColor(GameSettings settings, int peg)
    {
        return peg >= 0 && peg < settings.colors();
    }

    /** True when {@code pegs} can be played as a guess: one value per spot, each a color of the game or empty. */
    public static boolean isGuess(GameSettings settings, int[] pegs)
    {
        if (pegs.length != settings.pegs())
        {
            return false;
        }
        for (int peg : pegs)
        {
            if (peg != Peg.EMPTY && !isColor(settings, peg))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * True when {@code pegs} fits these settings as a secret code: empty spots only when blanks are on and, without
     * duplicates, no value twice (so at most one empty spot).
     */
    public static boolean isCode(GameSettings settings, int[] pegs)
    {
        if (!isGuess(settings, pegs))
        {
            return false;
        }
        for (int spot = 0; spot < pegs.length; spot++)
        {
            if (pegs[spot] == Peg.EMPTY && !settings.blanks())
            {
                return false;
            }
            if (!settings.duplicates() && appearsLater(pegs, spot))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * A random secret code for these settings. Every color (and the empty spot, when blanks are on) is equally likely in
     * every spot; without duplicates, each one is used at most once. With blanks and duplicates on, the code may even
     * come out all empty.
     */
    public static int[] randomCode(GameSettings settings, Random random)
    {
        if (!settings.isPlayable())
        {
            throw new IllegalArgumentException("No code fits these settings: " + settings);
        }
        List<Integer> symbols = new ArrayList<>();
        for (int color = 0; color < settings.colors(); color++)
        {
            symbols.add(color);
        }
        if (settings.blanks())
        {
            symbols.add(Peg.EMPTY);
        }
        int[] code = new int[settings.pegs()];
        if (settings.duplicates())
        {
            for (int spot = 0; spot < code.length; spot++)
            {
                code[spot] = symbols.get(random.nextInt(symbols.size()));
            }
            return code;
        }
        Collections.shuffle(symbols, random);
        for (int spot = 0; spot < code.length; spot++)
        {
            code[spot] = symbols.get(spot);
        }
        return code;
    }

    /** True when the value in {@code spot} appears again in a later spot. */
    private static boolean appearsLater(int[] pegs, int spot)
    {
        for (int other = spot + 1; other < pegs.length; other++)
        {
            if (pegs[other] == pegs[spot])
            {
                return true;
            }
        }
        return false;
    }

    /** Where a peg is counted in {@link #score}: a color at its own number, the empty spot after the last color. */
    private static int symbol(int peg)
    {
        if (peg == Peg.EMPTY)
        {
            return GameSettings.MAX_COLORS;
        }
        if (peg < 0 || peg >= GameSettings.MAX_COLORS)
        {
            throw new IllegalArgumentException("Not a peg that can be scored: " + peg);
        }
        return peg;
    }
}
