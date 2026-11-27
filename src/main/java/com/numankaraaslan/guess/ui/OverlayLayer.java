package com.numankaraaslan.guess.ui;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * The top layer of the screen. It holds the open overlays, the newest on top, and lets clicks through to the game
 * while none is open.
 */
final class OverlayLayer extends StackPane
{
    private static final double FADE_IN = 160;
    private static final double FADE_OUT = 130;

    private final List<Overlay> open = new ArrayList<>();

    OverlayLayer()
    {
        setPickOnBounds(false);
    }

    /** Opens an overlay with {@code panel} in the middle; {@code onVeilClicked} may be null. */
    Overlay show(Region panel, Runnable onVeilClicked)
    {
        Overlay overlay = new Overlay(panel, onVeilClicked);
        open.add(overlay);
        getChildren().add(overlay);
        Animations.fade(overlay, 0, 1, FADE_IN, null);
        return overlay;
    }

    /** Closes the overlay: it stops taking input at once, fades out and is removed. Safe to call more than once. */
    void close(Overlay overlay)
    {
        if (!open.remove(overlay))
        {
            return;
        }
        overlay.setMouseTransparent(true);
        Animations.fade(overlay, overlay.getOpacity(), 0, FADE_OUT, new Remove(overlay));
    }

    /** True while this overlay is open (not closed or closing). */
    boolean isOpen(Overlay overlay)
    {
        return overlay != null && open.contains(overlay);
    }

    /** True when no overlay is open. */
    boolean isEmpty()
    {
        return open.isEmpty();
    }

    /** The newest open overlay, or null. */
    Overlay top()
    {
        return open.isEmpty() ? null : open.get(open.size() - 1);
    }

    /** Takes a faded-out overlay off the layer. */
    private final class Remove implements Runnable
    {
        private final Overlay overlay;

        Remove(Overlay overlay)
        {
            this.overlay = overlay;
        }

        @Override
        public void run()
        {
            getChildren().remove(overlay);
        }
    }
}
