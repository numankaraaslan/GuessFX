package com.numankaraaslan.guess.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

/** Small dialog panels for the overlays. */
final class Dialogs
{
    private static final double QUESTION_WIDTH = 700;

    private Dialogs()
    {
    }

    /** A question with two answers: the first is the main one, the second backs out. */
    static VBox question(String title, String text, String yesText, Runnable yes, String noText, Runnable no)
    {
        VBox panel = new VBox(26);
        panel.getStyleClass().add("dialog");
        panel.setAlignment(Pos.CENTER);
        panel.setPrefWidth(QUESTION_WIDTH);
        Label heading = Ui.label(title, "dialog-title");
        Label body = Ui.wrapped(text, "dialog-text");
        body.setTextAlignment(TextAlignment.CENTER);
        body.setAlignment(Pos.CENTER);
        Button yesButton = Ui.button(yesText, yes);
        yesButton.getStyleClass().add("btn-primary");
        Button noButton = Ui.button(noText, no);
        HBox buttons = new HBox(18, yesButton, noButton);
        buttons.setAlignment(Pos.CENTER);
        panel.getChildren().addAll(heading, body, buttons);
        return panel;
    }
}
