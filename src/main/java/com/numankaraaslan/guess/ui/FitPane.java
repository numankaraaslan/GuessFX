package com.numankaraaslan.guess.ui;

import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.transform.Scale;

/**
 * Shows the game on a fixed design canvas of 1920 x 1080 pixels, scaled to fit the window and centered. Every size in
 * the code and the CSS is in canvas pixels, so the layout never depends on the window size, and a bigger window shows
 * everything bigger, text included. The space around the canvas has the screen's background color.
 */
final class FitPane extends Pane
{
    static final double WIDTH = 1920;
    static final double HEIGHT = 1080;

    private final Region canvas;
    private final Scale scale = new Scale(1, 1, 0, 0);

    FitPane(Region canvas)
    {
        this.canvas = canvas;
        getStyleClass().add("fit-pane");
        canvas.setMinSize(WIDTH, HEIGHT);
        canvas.setPrefSize(WIDTH, HEIGHT);
        canvas.setMaxSize(WIDTH, HEIGHT);
        canvas.getTransforms().add(scale);
        getChildren().add(canvas);
    }

    @Override
    protected void layoutChildren()
    {
        double factor = Math.min(getWidth() / WIDTH, getHeight() / HEIGHT);
        if (factor <= 0)
        {
            factor = 1;
        }
        scale.setX(factor);
        scale.setY(factor);
        canvas.resize(WIDTH, HEIGHT);
        canvas.relocate((getWidth() - WIDTH * factor) / 2, (getHeight() - HEIGHT * factor) / 2);
    }
}
