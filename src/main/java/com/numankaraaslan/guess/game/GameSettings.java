package com.numankaraaslan.guess.game;

/**
 * The options of one game.
 *
 * <p>The secret code has {@code pegs} spots. Each spot holds one of {@code colors} colors, or stays empty when
 * {@code blanks} is on: the empty spot (the blank) counts as one more color. When {@code duplicates} is off, no color
 * appears twice in the code, and it has at most one empty spot. These options only shape the code: in every game, a
 * guess may repeat colors and leave spots empty. The player has {@code guesses} tries. In {@code hard} mode the
 * cheats are off: {@link Game} refuses them.</p>
 *
 * @param colors     how many colors are in play
 * @param pegs       how many spots the code has
 * @param guesses    how many guesses the player has
 * @param blanks     whether the code may have empty spots
 * @param duplicates whether a color may appear more than once in the code
 * @param hard       hard mode: no cheats
 */
public record GameSettings(int colors, int pegs, int guesses, boolean blanks, boolean duplicates, boolean hard)
{
    public static final int MIN_COLORS = 3;
    /** Raising it needs more peg colors: see PegColors and game.css. */
    public static final int MAX_COLORS = 10;
    public static final int MIN_PEGS = 3;
    public static final int MAX_PEGS = 7;
    public static final int MIN_GUESSES = 3;
    /** The board scrolls, so this can grow without layout changes. */
    public static final int MAX_GUESSES = 50;

    /** The settings at start-up: 7 colors, 4 pegs, 10 guesses, no blanks, no duplicates, not hard. */
    public static final GameSettings DEFAULT = new GameSettings(7, 4, 10, false, false, false);

    public GameSettings
    {
        checkRange("colors", colors, MIN_COLORS, MAX_COLORS);
        checkRange("pegs", pegs, MIN_PEGS, MAX_PEGS);
        checkRange("guesses", guesses, MIN_GUESSES, MAX_GUESSES);
    }

    /** How many values a spot of the code can hold: the colors, plus the empty spot when blanks are on. */
    public int symbols()
    {
        return blanks ? colors + 1 : colors;
    }

    /**
     * False when no code fits these settings: without duplicates every spot needs a value of its own, so there must be at
     * least as many colors (counting the blank) as pegs.
     */
    public boolean isPlayable()
    {
        return duplicates || pegs <= symbols();
    }

    private static void checkRange(String name, int value, int min, int max)
    {
        if (value < min || value > max)
        {
            throw new IllegalArgumentException(name + " must be between " + min + " and " + max + ", not " + value);
        }
    }
}
