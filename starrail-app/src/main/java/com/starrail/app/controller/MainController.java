package com.starrail.app.controller;

import com.starrail.engine.BattleSimulator;
import com.starrail.model.ActionRecord;
import com.starrail.model.CharacterState;
import com.starrail.model.CharacterUnit;
import com.starrail.model.SimulationResult;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TableCell;


import java.util.List;

public class MainController {

    /*
     * 角色输入框
     */

    @FXML
    private TextField character1NameField;

    @FXML
    private TextField character1SpeedField;

    @FXML
    private TextField character2NameField;

    @FXML
    private TextField character2SpeedField;

    @FXML
    private TextField character3NameField;

    @FXML
    private TextField character3SpeedField;

    @FXML
    private TextField character4NameField;

    @FXML
    private TextField character4SpeedField;

    @FXML
    private TextField maxActionValueField;

    /*
     * 行动记录表格
     */

    @FXML
    private TableView<ActionRecord> actionTable;

    @FXML
    private TableColumn<ActionRecord, Number> sequenceColumn;

    @FXML
    private TableColumn<ActionRecord, Number> currentAvColumn;

    @FXML
    private TableColumn<ActionRecord, Number> elapsedAvColumn;

    @FXML
    private TableColumn<ActionRecord, String> actorNameColumn;

    @FXML
    private TableColumn<ActionRecord, Number> actorSpeedColumn;

    /*
     * 最终状态表格
     */

    @FXML
    private TableView<CharacterState> stateTable;

    @FXML
    private TableColumn<CharacterState, String> stateNameColumn;

    @FXML
    private TableColumn<CharacterState, Number> stateSpeedColumn;

    @FXML
    private TableColumn<CharacterState, Number> actionCountColumn;

    @FXML
    private TableColumn<CharacterState, Number> remainingAvColumn;

    @FXML
    private TableColumn<CharacterState, Number> remainingDistanceColumn;

    @FXML
    private Label messageLabel;

    @FXML
    private Label summaryLabel;

    private final BattleSimulator battleSimulator =
            new BattleSimulator();

    private <T> void formatDoubleColumn(
            TableColumn<T, Number> column,
            int decimalPlaces
    ) {
        String format = "%." + decimalPlaces + "f";

        column.setCellFactory(ignored ->
                new TableCell<>() {
                    @Override
                    protected void updateItem(
                            Number item,
                            boolean empty
                    ) {
                        super.updateItem(item, empty);

                        if (empty || item == null) {
                            setText(null);
                        } else {
                            setText(
                                    format.formatted(
                                            item.doubleValue()
                                    )
                            );
                        }
                    }
                }
        );
    }

    /**
     * FXML加载完成后自动调用。
     */
    @FXML
    private void initialize() {
        configureActionTable();
        configureStateTable();

        formatDoubleColumn(currentAvColumn, 2);
        formatDoubleColumn(elapsedAvColumn, 2);
        formatDoubleColumn(actorSpeedColumn, 2);

        formatDoubleColumn(stateSpeedColumn, 2);
        formatDoubleColumn(remainingAvColumn, 2);
        formatDoubleColumn(remainingDistanceColumn, 2);

    }

    private void configureActionTable() {
        sequenceColumn.setCellValueFactory(
                data -> new ReadOnlyIntegerWrapper(
                        data.getValue().getSequence()
                )
        );

        currentAvColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getCurrentActionValue()
                )
        );

        elapsedAvColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getElapsedActionValue()
                )
        );

        actorNameColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getActorName()
                )
        );

        actorSpeedColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getActorSpeed()
                )
        );
    }

    private void configureStateTable() {
        stateNameColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getCharacterName()
                )
        );

        stateSpeedColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getSpeed()
                )
        );

        actionCountColumn.setCellValueFactory(
                data -> new ReadOnlyIntegerWrapper(
                        data.getValue().getActionCount()
                )
        );

        remainingAvColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getRemainingActionValue()
                )
        );

        remainingDistanceColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getRemainingDistance()
                )
        );
    }

    @FXML
    private void handleSimulate() {
        clearMessage();

        try {
            List<CharacterUnit> characters =
                    createCharactersFromInput();

            double maxActionValue =
                    parsePositiveDouble(
                            maxActionValueField,
                            "最大行动值"
                    );

            SimulationResult result =
                    battleSimulator.simulate(
                            characters,
                            maxActionValue
                    );

            showResult(result);
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        } catch (RuntimeException exception) {
            showError(
                    "模拟失败：" + exception.getMessage()
            );
            exception.printStackTrace();
        }
    }

    private List<CharacterUnit> createCharactersFromInput() {
        CharacterUnit character1 = createCharacter(
                character1NameField,
                character1SpeedField,
                "角色1"
        );

        CharacterUnit character2 = createCharacter(
                character2NameField,
                character2SpeedField,
                "角色2"
        );

        CharacterUnit character3 = createCharacter(
                character3NameField,
                character3SpeedField,
                "角色3"
        );

        CharacterUnit character4 = createCharacter(
                character4NameField,
                character4SpeedField,
                "角色4"
        );

        return List.of(
                character1,
                character2,
                character3,
                character4
        );
    }

    private CharacterUnit createCharacter(
            TextField nameField,
            TextField speedField,
            String fieldDescription
    ) {
        String name = nameField.getText().trim();

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                    fieldDescription + "名称不能为空"
            );
        }

        double speed = parsePositiveDouble(
                speedField,
                fieldDescription + "速度"
        );

        return new CharacterUnit(name, speed);
    }

    private double parsePositiveDouble(
            TextField field,
            String fieldName
    ) {
        String text = field.getText().trim();

        if (text.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + "不能为空"
            );
        }

        try {
            double value = Double.parseDouble(text);

            if (!Double.isFinite(value) || value <= 0) {
                throw new IllegalArgumentException(
                        fieldName + "必须是大于0的有限数字"
                );
            }

            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    fieldName + "格式不正确"
            );
        }
    }

    private void showResult(SimulationResult result) {
        actionTable.setItems(
                FXCollections.observableArrayList(
                        result.getActionRecords()
                )
        );

        stateTable.setItems(
                FXCollections.observableArrayList(
                        result.getFinalCharacterStates()
                )
        );

        summaryLabel.setText(
                "最大行动值：%.2f    最后一次行动：%.2f AV    总行动次数：%d"
                        .formatted(
                                result.getMaxActionValue(),
                                result.getFinalActionValue(),
                                result.getActionRecords().size()
                        )
        );

        messageLabel.setText(
                "模拟完成"
        );

        messageLabel.getStyleClass().remove("error-message");
        messageLabel.getStyleClass().add("success-message");
    }

    @FXML
    private void handleClear() {
        actionTable.getItems().clear();
        stateTable.getItems().clear();

        summaryLabel.setText("尚未进行模拟");
        clearMessage();
    }

    private void showError(String message) {
        messageLabel.setText(message);

        messageLabel.getStyleClass().remove("success-message");

        if (!messageLabel.getStyleClass().contains(
                "error-message"
        )) {
            messageLabel.getStyleClass().add(
                    "error-message"
            );
        }
    }

    private void clearMessage() {
        messageLabel.setText("");
        messageLabel.getStyleClass().removeAll(
                "error-message",
                "success-message"
        );
    }
}