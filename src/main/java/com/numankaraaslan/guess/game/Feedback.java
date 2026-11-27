package com.numankaraaslan.guess.game;

/**
 * The clues for one guess. They are counts: they don't say which peg earned which clue.
 *
 * @param exact     pegs of the right color in the right spot (green checks)
 * @param misplaced further pegs of a color the code has, but in another spot (yellow checks)
 */
public record Feedback(int exact, int misplaced)
{
    /** Pegs that earned no clue (empty circles) in a row of {@code pegs} spots. */
    public int misses(int pegs)
    {
        return pegs - exact - misplaced;
    }

    /** True when every peg is right: the code is cracked. */
    public boolean isSolved(int pegs)
    {
        return exact == pegs;
    }
}
