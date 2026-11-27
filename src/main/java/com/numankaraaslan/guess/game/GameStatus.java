package com.numankaraaslan.guess.game;

/** Where a game stands. */
public enum GameStatus
{
    /** Guesses can still be made. */
    PLAYING,
    /** The last guess matched the code. */
    WON,
    /** Every guess was used without matching the code. */
    LOST,
    /** The player gave up (Solve) and the code was shown. */
    REVEALED
}
