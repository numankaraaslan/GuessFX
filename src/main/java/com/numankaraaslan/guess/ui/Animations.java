package com.numankaraaslan.guess.ui;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.util.Duration;

/** The few small animations of the game. Use them on the JavaFX thread. */
final class Animations
{
    private static final double POP_TIME = 200;
    private static final double FLIP_HALF = 130;
    private static final double SCROLL_TIME = 260;

    private Animations()
    {
    }

    /** Fades {@code node} from one opacity to another, then runs {@code then} (which may be null). */
    static void fade(Node node, double from, double to, double millis, Runnable then)
    {
        FadeTransition fade = new FadeTransition(Duration.millis(millis), node);
        fade.setFromValue(from);
        fade.setToValue(to);
        if (then != null)
        {
            fade.setOnFinished(new Then(then));
        }
        fade.play();
    }

    /** Grows {@code node} from {@code fromScale} to full size after {@code delay} ms: a peg being placed, a clue showing up. */
    static void pop(Node node, double fromScale, double delay)
    {
        node.setScaleX(fromScale);
        node.setScaleY(fromScale);
        ScaleTransition pop = new ScaleTransition(Duration.millis(POP_TIME), node);
        pop.setFromX(fromScale);
        pop.setFromY(fromScale);
        pop.setToX(1);
        pop.setToY(1);
        pop.setDelay(Duration.millis(delay));
        pop.setInterpolator(Interpolator.EASE_OUT);
        pop.play();
    }

    /** Turns {@code node} over like a card after {@code delay} ms; {@code middle} changes its face while it is edge-on. */
    static void flip(Node node, double delay, Runnable middle)
    {
        ScaleTransition shrink = new ScaleTransition(Duration.millis(FLIP_HALF), node);
        shrink.setFromX(1);
        shrink.setToX(0);
        shrink.setDelay(Duration.millis(delay));
        shrink.setInterpolator(Interpolator.EASE_IN);
        ScaleTransition grow = new ScaleTransition(Duration.millis(FLIP_HALF), node);
        grow.setFromX(0);
        grow.setToX(1);
        grow.setInterpolator(Interpolator.EASE_OUT);
        shrink.setOnFinished(new FlipMiddle(middle, grow));
        shrink.play();
    }

    /** Scrolls {@code pane} smoothly to the scroll value {@code vvalue}. */
    static void scroll(ScrollPane pane, double vvalue)
    {
        Timeline scroll = new Timeline(new KeyFrame(Duration.millis(SCROLL_TIME), new KeyValue(pane.vvalueProperty(), vvalue, Interpolator.EASE_BOTH)));
        scroll.play();
    }

    /** Runs {@code action} once, {@code millis} ms from now. Stop the returned pause to call it off. */
    static PauseTransition after(double millis, Runnable action)
    {
        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(new Then(action));
        pause.play();
        return pause;
    }

    /** Runs a Runnable when an animation ends. */
    private static final class Then implements EventHandler<ActionEvent>
    {
        private final Runnable action;

        Then(Runnable action)
        {
            this.action = action;
        }

        @Override
        public void handle(ActionEvent event)
        {
            action.run();
        }
    }

    /** The middle of a flip: change the face, then turn it back. */
    private static final class FlipMiddle implements EventHandler<ActionEvent>
    {
        private final Runnable middle;
        private final ScaleTransition grow;

        FlipMiddle(Runnable middle, ScaleTransition grow)
        {
            this.middle = middle;
            this.grow = grow;
        }

        @Override
        public void handle(ActionEvent event)
        {
            middle.run();
            grow.play();
        }
    }
}
