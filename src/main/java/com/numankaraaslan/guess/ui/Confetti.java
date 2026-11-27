package com.numankaraaslan.guess.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Confetti in the peg colors of the game, raining down over the whole canvas when the code is cracked. It lies on top of
 * everything, the overlays too, and never takes a click. The last pieces are gone under four seconds later.
 */
final class Confetti extends Pane
{
    private static final int PIECES = 360;
    private static final double PIECE_WIDTH = 16;
    private static final double PIECE_HEIGHT = 9;
    /** Pieces wait this far above the canvas, out of sight, before they fall in. */
    private static final double START_ABOVE = 40;
    /** The pieces set off within this many ms of each other. */
    private static final double MAX_DELAY = 1200;
    private static final double MIN_FALL = 1600;
    private static final double MAX_FALL = 2400;
    /** How far a piece drifts sideways while it falls, at most, to either side. */
    private static final double MAX_DRIFT = 140;
    /** How far a piece turns while it falls, at most, either way. */
    private static final double MAX_SPIN = 720;
    /** A piece flutters, turning its face and back, every this many ms. */
    private static final double FLUTTER = 220;

    private final Random random = new Random();
    private final List<Animation> falling = new ArrayList<>();

    Confetti()
    {
        getStyleClass().add("confetti");
        setMouseTransparent(true);
        // the pieces wait above the canvas: keep them out of sight, also around a canvas that doesn't fill the window
        setClip(new Rectangle(FitPane.WIDTH, FitPane.HEIGHT));
    }

    /** Rains confetti in the colors of the game. */
    void rain(PegColors colors)
    {
        stop();
        for (int index = 0; index < PIECES; index++)
        {
            fall(piece(colors.styleClass(random.nextInt(colors.count()))));
        }
    }

    /** Takes the confetti away at once: a new game started while it was still falling. */
    void stop()
    {
        for (Animation animation : falling)
        {
            animation.stop();
        }
        falling.clear();
        getChildren().clear();
    }

    /** A piece of confetti somewhere above the canvas, turned at random. */
    private Rectangle piece(String colorClass)
    {
        Rectangle piece = new Rectangle(PIECE_WIDTH * (0.7 + 0.6 * random.nextDouble()), PIECE_HEIGHT);
        piece.getStyleClass().addAll("confetti-piece", colorClass);
        piece.setLayoutX(random.nextDouble() * FitPane.WIDTH);
        piece.setLayoutY(-START_ABOVE * (1 + random.nextDouble()));
        piece.setRotate(random.nextDouble() * 360);
        getChildren().add(piece);
        return piece;
    }

    /** Lets a piece fall past the bottom of the canvas, drifting, spinning and fluttering, then removes it. */
    private void fall(Rectangle piece)
    {
        double millis = MIN_FALL + random.nextDouble() * (MAX_FALL - MIN_FALL);
        Duration time = Duration.millis(millis);
        TranslateTransition drop = new TranslateTransition(time, piece);
        drop.setByY(FitPane.HEIGHT + 3 * START_ABOVE);
        drop.setByX((2 * random.nextDouble() - 1) * MAX_DRIFT);
        drop.setInterpolator(Interpolator.LINEAR);
        RotateTransition spin = new RotateTransition(time, piece);
        spin.setByAngle((2 * random.nextDouble() - 1) * MAX_SPIN);
        spin.setInterpolator(Interpolator.LINEAR);
        ScaleTransition flutter = new ScaleTransition(Duration.millis(FLUTTER), piece);
        flutter.setFromY(1);
        flutter.setToY(0.15);
        flutter.setAutoReverse(true);
        flutter.setCycleCount(2 * (int) (millis / (2 * FLUTTER)));
        ParallelTransition all = new ParallelTransition(drop, spin, flutter);
        all.setDelay(Duration.millis(random.nextDouble() * MAX_DELAY));
        all.setOnFinished(new Landed(piece, all));
        falling.add(all);
        all.play();
    }

    /** Removes a piece that fell out of sight. */
    private final class Landed implements EventHandler<ActionEvent>
    {
        private final Rectangle piece;
        private final Animation animation;

        Landed(Rectangle piece, Animation animation)
        {
            this.piece = piece;
            this.animation = animation;
        }

        @Override
        public void handle(ActionEvent event)
        {
            getChildren().remove(piece);
            falling.remove(animation);
        }
    }
}
