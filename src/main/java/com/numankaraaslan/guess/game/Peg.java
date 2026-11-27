package com.numankaraaslan.guess.game;

/**
 * What a spot can hold. Pegs are plain ints: the colors are 0, 1, 2... (their place in the palette), and
 * {@link #EMPTY} is a spot without a peg.
 */
public final class Peg
{
    /**
     * A spot without a peg. An empty spot is the blank: with blanks on, the code may have empty spots too, and an empty
     * spot of a guess earns clues against them like a color. With blanks off, it never earns a check.
     */
    public static final int EMPTY = -1;

    private Peg()
    {
    }
}
