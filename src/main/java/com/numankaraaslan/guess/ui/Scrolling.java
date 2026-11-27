package com.numankaraaslan.guess.ui;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.Skin;
import javafx.scene.input.ScrollEvent;

/** Vertical scroll panes (the board, the How to play text) and the arithmetic of scrolling them. */
final class Scrolling
{
    /** One mouse-wheel step scrolls this many times its usual distance. */
    private static final double WHEEL_SPEED = 2;

    private Scrolling()
    {
    }

    /**
     * A scroll pane for {@code content}: vertical only, the content as wide as the pane, a faster mouse wheel and sharp
     * text. JavaFX draws a scroll pane's content from a cached image, which turns blurry once {@link FitPane} scales the
     * screen, so the cache is turned off as soon as the pane gets its skin.
     */
    static ScrollPane vertical(Node content, String styleClass)
    {
        ScrollPane pane = new ScrollPane(content);
        pane.getStyleClass().add(styleClass);
        pane.setFitToWidth(true);
        pane.setHbarPolicy(ScrollBarPolicy.NEVER);
        pane.setVbarPolicy(ScrollBarPolicy.AS_NEEDED);
        pane.setFocusTraversable(false);
        pane.addEventFilter(ScrollEvent.SCROLL, new FastWheel(pane));
        pane.skinProperty().addListener(new NoCache(pane));
        return pane;
    }

    /** How far the content can scroll: its height minus the viewport height (0 or less when it all fits). */
    static double scrollable(ScrollPane pane)
    {
        return pane.getContent().getLayoutBounds().getHeight() - pane.getViewportBounds().getHeight();
    }

    /** The content position shown at the top of the viewport. */
    static double top(ScrollPane pane)
    {
        double scrollable = scrollable(pane);
        double range = pane.getVmax() - pane.getVmin();
        if (scrollable <= 0 || range <= 0)
        {
            return 0;
        }
        return (pane.getVvalue() - pane.getVmin()) / range * scrollable;
    }

    /** The scroll value that shows content position {@code y} at the top of the viewport (as far as it goes). */
    static double valueFor(ScrollPane pane, double y)
    {
        double scrollable = scrollable(pane);
        if (scrollable <= 0)
        {
            return pane.getVmin();
        }
        double share = Math.max(0, Math.min(1, y / scrollable));
        return pane.getVmin() + share * (pane.getVmax() - pane.getVmin());
    }

    /** Turns off the viewport cache of the skin (the skin is created when the pane is first shown). */
    private static final class NoCache implements ChangeListener<Skin<?>>
    {
        private final ScrollPane pane;

        NoCache(ScrollPane pane)
        {
            this.pane = pane;
        }

        @Override
        public void changed(ObservableValue<? extends Skin<?>> observable, Skin<?> oldSkin, Skin<?> newSkin)
        {
            Node viewport = pane.lookup(".viewport");
            if (viewport != null)
            {
                viewport.setCache(false);
            }
        }
    }

    /** Scrolls {@link #WHEEL_SPEED} times further per mouse-wheel step than JavaFX does. */
    private static final class FastWheel implements EventHandler<ScrollEvent>
    {
        private final ScrollPane pane;

        FastWheel(ScrollPane pane)
        {
            this.pane = pane;
        }

        @Override
        public void handle(ScrollEvent event)
        {
            if (event.getDeltaY() == 0 || scrollable(pane) <= 0)
            {
                return;
            }
            pane.setVvalue(valueFor(pane, top(pane) - event.getDeltaY() * WHEEL_SPEED));
            event.consume();
        }
    }
}
