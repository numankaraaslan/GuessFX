package com.numankaraaslan.guess.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;

/**
 * One game: the settings, the secret code, the guesses made so far and what the cheats gave away. Guesses are final
 * once made. The code stays secret while the game is on: {@link #code()} only answers once the game is over. The only
 * things it tells before that are what the player cheats for: {@link #crossOut} names a color (or the blank) that isn't
 * in the code, and {@link #revealPeg} turns one peg of the code over (read it with {@link #codePeg}).
 */
public final class Game
{
    private final GameSettings settings;
    private final int[] code;
    private final List<Guess> guesses = new ArrayList<>();
    private final boolean[] crossedOut;
    /** Whether the cheat crossed out the blank: the code has no empty spot. */
    private boolean blankCrossedOut;
    /** The pegs of the code the cheat revealed, by spot. */
    private final boolean[] revealed;
    /** How many times the player cheated. */
    private int cheats;
    private GameStatus status = GameStatus.PLAYING;

    /** A game with this code. The code must fit the settings (see {@link Rules#isCode}). */
    public Game(GameSettings settings, int[] code)
    {
        if (!Rules.isCode(settings, code))
        {
            throw new IllegalArgumentException("The code " + Arrays.toString(code) + " doesn't fit " + settings);
        }
        this.settings = settings;
        this.code = code.clone();
        crossedOut = new boolean[settings.colors()];
        revealed = new boolean[code.length];
    }

    /** A game with a random code. */
    public static Game random(GameSettings settings, Random random)
    {
        return new Game(settings, Rules.randomCode(settings, random));
    }

    public GameSettings settings()
    {
        return settings;
    }

    public GameStatus status()
    {
        return status;
    }

    /** True once the game is won, lost or given up. */
    public boolean isOver()
    {
        return status != GameStatus.PLAYING;
    }

    /** The guesses made so far, the first one first. */
    public List<Guess> guesses()
    {
        return Collections.unmodifiableList(guesses);
    }

    public int guessesMade()
    {
        return guesses.size();
    }

    /**
     * How many times the player cheated: every {@link #revealPeg} and every {@link #crossOut}, even one that found no
     * color to cross out, since it still told that every color left is in the code.
     */
    public int cheats()
    {
        return cheats;
    }

    /**
     * The secret code. It can only be read once the game is over, so the screen can't show it by mistake.
     *
     * @throws IllegalStateException while the game is on
     */
    public int[] code()
    {
        if (status == GameStatus.PLAYING)
        {
            throw new IllegalStateException("The code is secret while the game is on");
        }
        return code.clone();
    }

    /**
     * A peg of the code. While the game is on, only a peg the cheat revealed can be read (see {@link #revealPeg}).
     *
     * @throws IllegalStateException for a peg that is still hidden
     */
    public int codePeg(int spot)
    {
        if (status == GameStatus.PLAYING && !revealed[spot])
        {
            throw new IllegalStateException("This peg of the code is still hidden");
        }
        return code[spot];
    }

    /**
     * Plays a guess: scores it, adds it, and ends the game when it cracks the code or was the last guess. Any row can be
     * played: empty spots and repeated colors are fine. Only crossed-out colors can't be played: a crossed-out blank
     * never stops an empty spot.
     *
     * @throws IllegalStateException    when the game is over
     * @throws IllegalArgumentException when the row has the wrong size, a value that is neither a color of the game nor
     *                                  empty (see {@link Rules#isGuess}), or a crossed-out color
     */
    public Guess guess(int[] pegs)
    {
        if (status != GameStatus.PLAYING)
        {
            throw new IllegalStateException("The game is over");
        }
        if (!Rules.isGuess(settings, pegs) || holdsCrossedOut(pegs))
        {
            throw new IllegalArgumentException("Not a valid guess: " + Arrays.toString(pegs));
        }
        Guess guess = new Guess(pegs, Rules.score(code, pegs));
        guesses.add(guess);
        if (guess.feedback().isSolved(settings.pegs()))
        {
            status = GameStatus.WON;
        }
        else if (guesses.size() >= settings.guesses())
        {
            status = GameStatus.LOST;
        }
        return guess;
    }

    /**
     * The cheat of the palette: crosses out something the code doesn't have, picked at random among what isn't crossed
     * out yet: a color, or the blank ({@link Peg#EMPTY}) when blanks are on and the code has no empty spot. A
     * crossed-out color can't be played any more. A crossed-out blank only tells that the code has no empty spot: spots
     * may still be left empty, as in a game without blanks. Empty when there is nothing to cross out: everything left
     * is in the code (or everything is crossed out already).
     *
     * @throws IllegalStateException when the game is over, or in hard mode
     */
    public OptionalInt crossOut(Random random)
    {
        checkCheat();
        cheats++;
        List<Integer> candidates = new ArrayList<>();
        for (int color = 0; color < crossedOut.length; color++)
        {
            if (!crossedOut[color] && !inCode(color))
            {
                candidates.add(color);
            }
        }
        if (settings.blanks() && !blankCrossedOut && !inCode(Peg.EMPTY))
        {
            candidates.add(Peg.EMPTY);
        }
        if (candidates.isEmpty())
        {
            return OptionalInt.empty();
        }
        int peg = candidates.get(random.nextInt(candidates.size()));
        if (peg == Peg.EMPTY)
        {
            blankCrossedOut = true;
        }
        else
        {
            crossedOut[peg] = true;
        }
        return OptionalInt.of(peg);
    }

    /**
     * The cheat of the code: reveals one peg of the code, picked at random among the hidden ones (whatever the player
     * knows already), and returns its spot; {@link #codePeg} reads it. Revealing the last hidden peg gives up the game,
     * like {@link #reveal()}.
     *
     * @throws IllegalStateException when the game is over, or in hard mode
     */
    public int revealPeg(Random random)
    {
        checkCheat();
        cheats++;
        List<Integer> hidden = new ArrayList<>();
        for (int spot = 0; spot < revealed.length; spot++)
        {
            if (!revealed[spot])
            {
                hidden.add(spot);
            }
        }
        int spot = hidden.get(random.nextInt(hidden.size()));
        revealed[spot] = true;
        if (hidden.size() == 1)
        {
            status = GameStatus.REVEALED;
        }
        return spot;
    }

    /** True when the cheat crossed out {@code peg}: a color, or the blank ({@link Peg#EMPTY}). See {@link #crossOut}. */
    public boolean isCrossedOut(int peg)
    {
        if (peg == Peg.EMPTY)
        {
            return blankCrossedOut;
        }
        return Rules.isColor(settings, peg) && crossedOut[peg];
    }

    /** How many of the colors, and of the blank when blanks are on, aren't crossed out. */
    public int notCrossedOut()
    {
        int left = 0;
        for (boolean crossed : crossedOut)
        {
            if (!crossed)
            {
                left++;
            }
        }
        if (settings.blanks() && !blankCrossedOut)
        {
            left++;
        }
        return left;
    }

    /** Gives up: the game ends and the code can be read. Does nothing once the game is over. */
    public void reveal()
    {
        if (status == GameStatus.PLAYING)
        {
            status = GameStatus.REVEALED;
        }
    }

    /** A cheat can only be used while the game is on, and never in hard mode. */
    private void checkCheat()
    {
        if (status != GameStatus.PLAYING)
        {
            throw new IllegalStateException("The game is over");
        }
        if (settings.hard())
        {
            throw new IllegalStateException("No cheats in hard mode");
        }
    }

    /** True when the code holds {@code peg}: a color, or {@link Peg#EMPTY} for an empty spot. */
    private boolean inCode(int peg)
    {
        for (int value : code)
        {
            if (value == peg)
            {
                return true;
            }
        }
        return false;
    }

    /** True when {@code pegs} holds a crossed-out color. A crossed-out blank doesn't count: an empty spot can always be played. */
    private boolean holdsCrossedOut(int[] pegs)
    {
        for (int peg : pegs)
        {
            if (peg != Peg.EMPTY && isCrossedOut(peg))
            {
                return true;
            }
        }
        return false;
    }
}
