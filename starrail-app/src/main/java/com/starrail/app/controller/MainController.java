package com.starrail.app.controller;

import com.starrail.app.view.ActionBarView;
import com.starrail.app.view.ActionBarItem;
import com.starrail.app.view.ActionBarEntry;

import javafx.collections.ObservableList;
import com.starrail.model.ActionQueueItem;
import com.starrail.engine.BattleSession;
import com.starrail.model.SingleActionResult;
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

    @FXML
    private TableView<ActionQueueItem> actionQueueTable;

    @FXML
    private TableColumn<ActionQueueItem, Number>
            queueOrderColumn;

    @FXML
    private TableColumn<ActionQueueItem, String>
            queueCharacterColumn;

    @FXML
    private TableColumn<ActionQueueItem, Number>
            queueSpeedColumn;

    @FXML
    private TableColumn<ActionQueueItem, Number>
            queueRemainingAvColumn;

    @FXML
    private TableColumn<ActionQueueItem, Number>
            queueExpectedAvColumn;

    @FXML
    private ActionBarView actionBarView;


    private final BattleSimulator battleSimulator =
            new BattleSimulator();

    private BattleSession battleSession;

    private final ObservableList<ActionRecord> singleActionRecords =
            FXCollections.observableArrayList();

    @FXML
    private void handleSingleAction() {
        clearMessage();

        if (battleSession == null) {
            showError("请先点击“开始战斗”");
            return;
        }

        try {
            SingleActionResult result =
                    battleSession.nextAction();

            singleActionRecords.addAll(
                    result.getActionRecords()
            );

            stateTable.setItems(
                    FXCollections.observableArrayList(
                            result.getCharacterStates()
                    )
            );

            refreshActionQueue();

            summaryLabel.setText(
                    "当前行动值：%.2f AV    总行动次数：%d"
                            .formatted(
                                    result.getCurrentActionValue(),
                                    singleActionRecords.size()
                            )
            );

            showSuccess(
                    "已推进到下一行动时间点"
            );

        } catch (RuntimeException exception) {
            showError(
                    "单次行动失败："
                            + exception.getMessage()
            );

            exception.printStackTrace();
        }
    }

    private void showSuccess(String message) {
        messageLabel.setText(message);

        messageLabel.getStyleClass().remove(
                "error-message"
        );

        if (!messageLabel.getStyleClass().contains(
                "success-message"
        )) {
            messageLabel.getStyleClass().add(
                    "success-message"
            );
        }
    }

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
        configureActionQueueTable();

        formatDoubleColumn(currentAvColumn, 2);
        formatDoubleColumn(elapsedAvColumn, 2);
        formatDoubleColumn(actorSpeedColumn, 2);

        formatDoubleColumn(stateSpeedColumn, 2);
        formatDoubleColumn(remainingAvColumn, 2);
        formatDoubleColumn(remainingDistanceColumn, 2);



    }

    /**
     * 配置实时行动队列表格。
     */
    private void configureActionQueueTable() {
        queueOrderColumn.setCellValueFactory(
                data -> new ReadOnlyIntegerWrapper(
                        data.getValue().getOrder()
                )
        );

        queueCharacterColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getCharacterName()
                )
        );

        queueSpeedColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue().getSpeed()
                )
        );

        queueRemainingAvColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue()
                                .getRemainingActionValue()
                )
        );

        queueExpectedAvColumn.setCellValueFactory(
                data -> new ReadOnlyDoubleWrapper(
                        data.getValue()
                                .getExpectedActionValue()
                )
        );

        formatDoubleColumn(queueSpeedColumn, 2);
        formatDoubleColumn(queueRemainingAvColumn, 2);
        formatDoubleColumn(queueExpectedAvColumn, 2);
    }

    /**
     * 根据当前 BattleSession 刷新实时行动队列。
     */
    private void refreshActionQueue() {
        if (battleSession == null) {
            actionQueueTable.getItems().clear();
            return;
        }

        actionQueueTable.setItems(
                FXCollections.observableArrayList(
                        battleSession.getActionQueue()
                )
        );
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

        battleSession = null;
        singleActionRecords.clear();
        actionQueueTable.getItems().clear();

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

/*    @FXML
    private void handleStartSession() {
        List<ActionBarEntry> entries = List.of(
                new ActionBarEntry(
                        "feixiao",
                        "飞霄",
                        12.5
                ),
                new ActionBarEntry(
                        "sparkle",
                        "花火",
                        25.0
                ),
                new ActionBarEntry(
                        "sunday",
                        "星期日",
                        31.4
                ),
                new ActionBarEntry(
                        "tribbie",
                        "缇宝",
                        45.7
                )
        );

        actionBarView.setEntries(entries);
    }*/
   @FXML
    private void handleStartSession() {
        clearMessage();

        try {
            List<CharacterUnit> characters =
                    createCharactersFromInput();

            battleSession =
                    new BattleSession(characters);

            singleActionRecords.clear();

            actionTable.setItems(singleActionRecords);

            stateTable.setItems(
                    FXCollections.observableArrayList(
                            battleSession.getCurrentStates()
                    )
            );

            refreshActionQueue();

            summaryLabel.setText(
                    "当前行动值：0.00 AV    总行动次数：0"
            );

            showSuccess("战斗会话已开始");

        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());

        } catch (RuntimeException exception) {
            showError(
                    "开始战斗失败："
                            + exception.getMessage()
            );

            exception.printStackTrace();
        }
    }

    @FXML
    private void handleClear() {
        clearMessage();

        /*
         * 完整模拟与单次行动模式互相独立。
         */
        battleSession = null;
        singleActionRecords.clear();

        actionTable.getItems().clear();
        stateTable.getItems().clear();
        actionQueueTable.getItems().clear();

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