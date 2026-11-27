package com.numankaraaslan.guess.game;

import java.util.Arrays;

/**
 * The guess being put together in the active row: a peg per spot ({@link Peg#EMPTY} where the spot is empty), the
 * pinned spots and the selected spot, where the next peg goes. It can be changed freely until the row is played as a
 * guess. A played guess is final, so the next row starts with a new draft, which only keeps the pinned spots.
 *
 * <p>A pin is the player's claim, never checked against the code: a pinned spot keeps its peg (an empty one too) until
 * it is unpinned. Nothing else changes it, the selection skips it, and it carries over into every next row. The one
 * exception is the cheat: {@link #crossOut} takes a crossed-out color out of every spot, pinned ones too, and a
 * crossed-out blank unpins the pinned empty spots.</p>
 */
public final class Draft
{
    private final int[] pegs;
    private final boolean[] pinned;
    private int cursor;

    /** An empty row of {@code size} spots, none pinned, with the first spot selected. */
    public Draft(int size)
    {
        pegs = new int[size];
        pinned = new boolean[size];
        Arrays.fill(pegs, Peg.EMPTY);
    }

    /** The draft of the next row: the pinned spots keep their pegs and stay pinned, the other spots are empty. */
    public Draft next()
    {
        Draft next = new Draft(pegs.length);
        for (int spot = 0; spot < pegs.length; spot++)
        {
            if (pinned[spot])
            {
                next.pegs[spot] = pegs[spot];
                next.pinned[spot] = true;
            }
        }
        next.cursor = next.openSpot(0, 1);
        return next;
    }

    public int size()
    {
        return pegs.length;
    }

    /** The peg in {@code spot}, {@link Peg#EMPTY} if it is empty. */
    public int peg(int spot)
    {
        return pegs[spot];
    }

    /** A copy of the pegs. */
    public int[] pegs()
    {
        return pegs.clone();
    }

    public boolean isPinned(int spot)
    {
        return pinned[spot];
    }

    /** The selected spot: where the next peg goes. -1 when every spot is pinned. */
    public int cursor()
    {
        return cursor;
    }

    /** Selects {@code spot}. A pinned spot can't be selected: nothing happens. */
    public void select(int spot)
    {
        checkSpot(spot);
        if (!pinned[spot])
        {
            cursor = spot;
        }
    }

    /** Moves the selection to the next spot that isn't pinned, to the right for 1, to the left for -1. It stays at the ends. */
    public void moveCursor(int direction)
    {
        if (cursor < 0)
        {
            return;
        }
        int spot = openSpot(cursor + direction, direction);
        if (spot >= 0)
        {
            cursor = spot;
        }
    }

    /**
     * Puts {@code peg}, a color or {@link Peg#EMPTY} for the blank, in the selected spot, then selects the next empty
     * spot after it (going round to the start), or simply the next spot when the row is full. Pinned spots are skipped.
     * Returns false when the row didn't change: the spot already held that peg, or every spot is pinned.
     */
    public boolean put(int peg)
    {
        if (cursor < 0)
        {
            return false;
        }
        int spot = cursor;
        boolean changed = pegs[spot] != peg;
        pegs[spot] = peg;
        cursor = spotAfter(spot);
        return changed;
    }

    /** Empties {@code spot} and selects it. Returns false when it was empty already, or is pinned (then nothing happens). */
    public boolean clear(int spot)
    {
        checkSpot(spot);
        if (pinned[spot])
        {
            return false;
        }
        cursor = spot;
        if (pegs[spot] == Peg.EMPTY)
        {
            return false;
        }
        pegs[spot] = Peg.EMPTY;
        return true;
    }

    /**
     * Works like Backspace in a text field: empties the selected spot or, when it is empty, the spot before it (skipping
     * pinned spots), and selects the spot it emptied. Returns false when there was nothing to empty.
     */
    public boolean backspace()
    {
        if (cursor < 0)
        {
            return false;
        }
        int spot = cursor;
        if (pegs[spot] == Peg.EMPTY)
        {
            int before = openSpot(spot - 1, -1);
            if (before >= 0)
            {
                spot = before;
            }
        }
        return clear(spot);
    }

    /** Pins {@code spot} with the peg it holds. If it was selected, the selection moves on. Returns false when it was pinned already. */
    public boolean pin(int spot)
    {
        checkSpot(spot);
        if (pinned[spot])
        {
            return false;
        }
        pinned[spot] = true;
        if (cursor == spot)
        {
            cursor = spotAfter(spot);
        }
        return true;
    }

    /** Unpins {@code spot} and selects it, ready for a new peg. Returns false when it wasn't pinned. */
    public boolean unpin(int spot)
    {
        checkSpot(spot);
        if (!pinned[spot])
        {
            return false;
        }
        pinned[spot] = false;
        cursor = spot;
        return true;
    }

    /**
     * The cheat crossed out {@code peg}. A color can't be played any more: every spot holding it is emptied and unpinned.
     * For the blank ({@link Peg#EMPTY}), the pinned empty spots are unpinned, since the code has no empty spot. When
     * every spot was pinned, the first one it frees gets selected. Returns false when no spot changed.
     */
    public boolean crossOut(int peg)
    {
        boolean changed = false;
        for (int spot = 0; spot < pegs.length; spot++)
        {
            // an empty spot that isn't pinned has nothing to give up
            if (pegs[spot] == peg && (pinned[spot] || peg != Peg.EMPTY))
            {
                pegs[spot] = Peg.EMPTY;
                pinned[spot] = false;
                if (cursor < 0)
                {
                    cursor = spot;
                }
                changed = true;
            }
        }
        return changed;
    }

    /**
     * The spot to select after {@code spot}: the next empty spot that isn't pinned (going round to the start), else the
     * next spot to its right that isn't pinned, else {@code spot} itself, else the nearest one to its left. -1 when
     * every spot is pinned.
     */
    private int spotAfter(int spot)
    {
        for (int step = 1; step < pegs.length; step++)
        {
            int candidate = (spot + step) % pegs.length;
            if (!pinned[candidate] && pegs[candidate] == Peg.EMPTY)
            {
                return candidate;
            }
        }
        int right = openSpot(spot + 1, 1);
        if (right >= 0)
        {
            return right;
        }
        if (!pinned[spot])
        {
            return spot;
        }
        return openSpot(spot - 1, -1);
    }

    /** The first spot that isn't pinned, from {@code start} on in the {@code direction} (1 or -1); -1 when there is none. */
    private int openSpot(int start, int direction)
    {
        for (int spot = start; spot >= 0 && spot < pegs.length; spot += direction)
        {
            if (!pinned[spot])
            {
                return spot;
            }
        }
        return -1;
    }

    private void checkSpot(int spot)
    {
        if (spot < 0 || spot >= pegs.length)
        {
            throw new IllegalArgumentException("No spot " + spot + " in a row of " + pegs.length);
        }
    }
}
