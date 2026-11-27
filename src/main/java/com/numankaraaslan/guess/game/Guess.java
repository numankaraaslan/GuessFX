package com.numankaraaslan.guess.game;

/**
 * A guess that was played, with its clues.
 *
 * @param pegs     the pegs of the guess, one per spot
 * @param feedback the clues it earned
 */
public record Guess(int[] pegs, Feedback feedback)
{
    public Guess
    {
        pegs = pegs.clone();
    }

    /** A copy of the pegs. */
    @Override
    public int[] pegs()
    {
        return pegs.clone();
    }

    /** The peg in {@code spot}. */
    public int peg(int spot)
    {
        return pegs[spot];
    }
}
