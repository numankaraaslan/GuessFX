package com.numankaraaslan.guess.ui;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Small builders shared by the views. The looks come from the style classes in app.css and game.css.
 *
 * <p>Buttons and check boxes never take the keyboard focus: the keyboard belongs to the game (see
 * {@link GameScreen}), so Space or Enter can't press a button by accident.</p>
 */
final class Ui
{
    private Ui()
    {
    }

    /** A label with style classes. */
    static Label label(String text, String... styleClasses)
    {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    /** A label that wraps its text over the width it gets and never shrinks below the height it needs. */
    static Label wrapped(String text, String... styleClasses)
    {
        Label label = label(text, styleClasses);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    /** A button ({@code btn} style) that runs {@code action} when pressed. */
    static Button button(String text, Runnable action)
    {
        Button button = new Button(text);
        button.getStyleClass().add("btn");
        button.setOnAction(new Run(action));
        button.setFocusTraversable(false);
        button.setMinWidth(Region.USE_PREF_SIZE);
        return button;
    }

    /** A check box that runs {@code action} when the player ticks or unticks it. */
    static CheckBox checkBox(String text, boolean selected, Runnable action)
    {
        CheckBox box = new CheckBox(text);
        box.setSelected(selected);
        box.setFocusTraversable(false);
        box.setOnAction(new Run(action));
        return box;
    }

    /** A menu item that runs {@code action} when the player picks it. */
    static MenuItem menuItem(String text, Runnable action)
    {
        MenuItem item = new MenuItem(text);
        item.setOnAction(new Run(action));
        return item;
    }

    /** A thin horizontal line. */
    static Region separator()
    {
        Region line = new Region();
        line.getStyleClass().add("separator-line");
        return line;
    }

    /** An empty region that takes the spare width of an HBox. */
    static Region hGrow()
    {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    /** An empty region that takes the spare height of a VBox. */
    static Region vGrow()
    {
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    /** Fixes the width of a region. */
    static void fixWidth(Region region, double width)
    {
        region.setMinWidth(width);
        region.setPrefWidth(width);
        region.setMaxWidth(width);
    }

    /** Fixes the size of a region. */
    static void fixSize(Region region, double width, double height)
    {
        region.setMinSize(width, height);
        region.setPrefSize(width, height);
        region.setMaxSize(width, height);
    }

    /** Runs a Runnable as an action handler. */
    private static final class Run implements EventHandler<ActionEvent>
    {
        private final Runnable action;

        Run(Runnable action)
        {
            this.action = action;
        }

        @Override
        public void handle(ActionEvent event)
        {
            action.run();
        }
    }
}
