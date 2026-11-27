package com.numankaraaslan.guess.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

/** One clue: a green check, a yellow check, an empty circle, or a faint circle while the row has no clues yet. */
final class ClueMarker extends StackPane
{
    /** The kinds of clue, each with its style class in game.css. */
    enum Kind
    {
        /** Right color, right spot. */
        EXACT("clue-exact"),
        /** Right color, another spot. */
        MISPLACED("clue-misplaced"),
        /** No clue for this peg. */
        MISS("clue-miss"),
        /** The row hasn't been played yet. */
        PENDING("clue-pending");

        private final String styleClass;

        Kind(String styleClass)
        {
            this.styleClass = styleClass;
        }
    }

    static final double SIZE = 34;

    /** The check mark, drawn as a line; the marker centers it. */
    private static final String CHECK = "M 1 7 L 6 12 L 15 2";

    ClueMarker(Kind kind)
    {
        Circle dot = new Circle(SIZE / 2 - 2);
        dot.getStyleClass().add("clue-dot");
        SVGPath check = new SVGPath();
        check.setContent(CHECK);
        check.getStyleClass().add("clue-check");
        getChildren().addAll(dot, check);
        Ui.fixSize(this, SIZE, SIZE);
        show(kind);
    }

    /** A marker followed by a text that wraps if needed: a line of the clue list in How to play. */
    static HBox withText(Kind kind, String text, String textStyle)
    {
        ClueMarker marker = new ClueMarker(kind);
        Label label = Ui.wrapped(text, textStyle);
        HBox.setHgrow(label, Priority.ALWAYS);
        HBox line = new HBox(14, marker, label);
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    void show(Kind kind)
    {
        getStyleClass().setAll("clue", kind.styleClass);
    }
}
