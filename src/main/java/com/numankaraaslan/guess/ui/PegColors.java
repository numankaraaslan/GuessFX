package com.numankaraaslan.guess.ui;

import com.numankaraaslan.guess.game.Peg;

/**
 * The peg colors of one game.
 *
 * <p>Colors join the game in a fixed order, picked so that the first few are the easiest to tell apart (red, blue,
 * yellow, green, white...). The palette shows the colors in play in rainbow order, and a peg's number is its place in
 * that palette: with 7 colors, 0 is red and 1 is orange. The actual colors are in game.css ({@code .peg-red} and so
 * on). To add colors: add them here and in game.css, then raise {@code GameSettings.MAX_COLORS}.</p>
 */
final class PegColors
{
    /** The style class of every color, in the order the colors join the game. */
    private static final String[] STYLES = { "peg-red", "peg-blue", "peg-yellow", "peg-green", "peg-white", "peg-purple", "peg-orange", "peg-cyan", "peg-pink", "peg-brown" };

    /** The name of every color, in the same order. */
    private static final String[] NAMES = { "Red", "Blue", "Yellow", "Green", "White", "Purple", "Orange", "Cyan", "Pink", "Brown" };

    /** Every color (as an index into STYLES) in palette order: red, orange, yellow, green, cyan, blue, purple, pink, brown, white. */
    private static final int[] PALETTE_ORDER = { 0, 6, 2, 3, 7, 1, 5, 8, 9, 4 };

    /** Palette position to index into STYLES and NAMES. */
    private final int[] colors;

    private PegColors(int[] colors)
    {
        this.colors = colors;
    }

    /** The first {@code count} colors, in palette order. */
    static PegColors of(int count)
    {
        if (count < 1 || count > STYLES.length)
        {
            throw new IllegalArgumentException("Only " + STYLES.length + " peg colors are defined (PegColors and game.css), not " + count);
        }
        int[] colors = new int[count];
        int next = 0;
        for (int index : PALETTE_ORDER)
        {
            if (index < count)
            {
                colors[next] = index;
                next++;
            }
        }
        return new PegColors(colors);
    }

    /** How many colors are in play. */
    int count()
    {
        return colors.length;
    }

    /** The style class that gives peg {@code color} its color. */
    String styleClass(int color)
    {
        return STYLES[colors[color]];
    }

    /** The palette position of the color with this name ("Red"). */
    int find(String name)
    {
        for (int color = 0; color < colors.length; color++)
        {
            if (NAMES[colors[color]].equals(name))
            {
                return color;
            }
        }
        throw new IllegalArgumentException("No color " + name + " among " + colors.length + " colors");
    }

    /** The name of a peg: a color name, or "Blank" for an empty spot. */
    String name(int peg)
    {
        if (peg == Peg.EMPTY)
        {
            return "Blank";
        }
        return NAMES[colors[peg]];
    }
}
