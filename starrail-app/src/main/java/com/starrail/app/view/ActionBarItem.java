package com.starrail.app.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class ActionBarItem extends HBox {

    private final String characterId;
    private final Label nameLabel;
    private final Label actionValueLabel;

    public ActionBarItem(
            String characterId,
            String characterName,
            double actionValue
    ) {
        this.characterId = characterId;

        setAlignment(Pos.CENTER_LEFT);
        setSpacing(10);
        setPadding(new Insets(8, 12, 8, 12));
        setPrefHeight(58);
        setMaxWidth(Double.MAX_VALUE);

        getStyleClass().add("action-bar-item");

        Label avatarLabel = new Label(
                characterName.isEmpty()
                        ? "?"
                        : characterName.substring(0, 1)
        );
        avatarLabel.getStyleClass().add("action-avatar");

        nameLabel = new Label(characterName);
        nameLabel.getStyleClass().add("action-name");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        actionValueLabel = new Label();
        actionValueLabel.getStyleClass().add("action-value");

        updateActionValue(actionValue);

        getChildren().addAll(
                avatarLabel,
                nameLabel,
                spacer,
                actionValueLabel
        );
    }

    public String getCharacterId() {
        return characterId;
    }

    public void updateActionValue(double actionValue) {
        actionValueLabel.setText("AV %.1f".formatted(actionValue));
    }


}