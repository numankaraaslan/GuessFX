package com.numankaraaslan.guess.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.SVGPath;

/** Small icons drawn as vector paths, so they scale with the canvas like everything else. Their colors are in game.css. */
final class Icons
{
    /** A padlock, 20 wide and 27 high: the shackle, the body and its keyhole (a hole, by the even-odd rule). */
    private static final String LOCK = "M4,11 V7 A6,6 0 0 1 16,7 V11 H13 V7 A3,3 0 0 0 7,7 V11 Z M3,11 H17 A3,3 0 0 1 20,14 V24 A3,3 0 0 1 17,27 H3 A3,3 0 0 1 0,24 V14 A3,3 0 0 1 3,11 Z M10,16 A2,2 0 0 1 11,19.7 L11.5,23 H8.5 L9,19.7 A2,2 0 0 1 10,16 Z";
    /** The glass of a light bulb, 16 wide and 18 high. */
    private static final String BULB_GLASS = "M9,1 C4.6,1 1,4.6 1,9 C1,11.8 2.4,14 4.5,15.6 L5.2,18.5 H12.8 L13.5,15.6 C15.6,14 17,11.8 17,9 C17,4.6 13.4,1 9,1 Z";
    /** The screw base under the glass. */
    private static final String BULB_BASE = "M5.5,20 H12.5 V22 H5.5 Z M6.5,23.5 H11.5 L10.5,25.5 H7.5 Z";

    private Icons()
    {
    }

    /** The padlock that marks a pinned spot ({@code peg-lock}). */
    static SVGPath lock()
    {
        return path(LOCK, "peg-lock");
    }

    /** A light bulb: the glass ({@code bulb-glass}) and its base ({@code bulb-base}). */
    static Node bulb()
    {
        return new Group(path(BULB_GLASS, "bulb-glass"), path(BULB_BASE, "bulb-base"));
    }

    private static SVGPath path(String content, String styleClass)
    {
        SVGPath path = new SVGPath();
        path.setContent(content);
        path.setFillRule(FillRule.EVEN_ODD);
        path.getStyleClass().add(styleClass);
        path.setMouseTransparent(true);
        return path;
    }
}
