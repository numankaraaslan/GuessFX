package com.numankaraaslan.guess.ui;

import javafx.event.EventHandler;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * One overlay: a veil over the whole screen with a panel in its middle. The veil takes every click, so nothing below
 * it reacts while the overlay is open. Opened and closed by {@link OverlayLayer}.
 */
final class Overlay extends StackPane
{
    private final Runnable onVeilClicked;

    /**
     * @param panel         the content, shown at its preferred size
     * @param onVeilClicked what a click on the veil around the panel does, or null for nothing
     */
    Overlay(Region panel, Runnable onVeilClicked)
    {
        this.onVeilClicked = onVeilClicked;
        getStyleClass().add("veil");
        panel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        getChildren().add(panel);
        setOnMouseClicked(new VeilClick());
    }

    /** Runs the veil action for a click on the veil itself, outside the panel. */
    private final class VeilClick implements EventHandler<MouseEvent>
    {
        @Override
        public void handle(MouseEvent event)
        {
            if (event.getTarget() == Overlay.this && event.getButton() == MouseButton.PRIMARY && onVeilClicked != null)
            {
                onVeilClicked.run();
            }
            event.consume();
        }
    }
}
