package com.starrail.app.view;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActionBarView extends Pane {

    private static final double ITEM_HEIGHT = 58;
    private static final double ITEM_GAP = 8;
    private static final double ITEM_STEP = ITEM_HEIGHT + ITEM_GAP;

    private static final Duration MOVE_DURATION =
            Duration.millis(280);

    private final List<ActionBarEntry> currentEntries =
            new ArrayList<>();

    private final Map<String, ActionBarItem> itemMap =
            new HashMap<>();

    private boolean animating;

    public ActionBarView() {
        setPrefWidth(280);
        setMinWidth(220);
        setMinHeight(400);

        getStyleClass().add("action-bar");
    }

    /**
     * 初始化整个行动条。
     */
    public void setEntries(List<ActionBarEntry> entries) {
        stopAndClear();

        currentEntries.addAll(
                entries.stream()
                        .sorted(
                                Comparator.comparingDouble(
                                        ActionBarEntry::remainingActionValue
                                )
                        )
                        .toList()
        );

        for (int index = 0; index < currentEntries.size(); index++) {
            ActionBarEntry entry = currentEntries.get(index);

            ActionBarItem item = new ActionBarItem(
                    entry.characterId(),
                    entry.characterName(),
                    entry.remainingActionValue()
            );

            itemMap.put(entry.characterId(), item);
            getChildren().add(item);

            positionItem(item, index);
        }
    }

    /**
     * 执行一次行动条更新。
     *
     * newEntries 是角色行动结束后，
     * 由战斗引擎重新计算并排序的完整队列。
     */
    public void animateTo(
            List<ActionBarEntry> newEntries,
            Runnable onFinished
    ) {
        if (animating || currentEntries.isEmpty()) {
            return;
        }

        animating = true;

        List<ActionBarEntry> sortedEntries =
                newEntries.stream()
                        .sorted(
                                Comparator.comparingDouble(
                                        ActionBarEntry::remainingActionValue
                                )
                        )
                        .toList();

        ActionBarEntry actingEntry = currentEntries.getFirst();

        ActionBarItem actingItem =
                itemMap.get(actingEntry.characterId());

        if (actingItem == null) {
            animating = false;
            return;
        }

        SequentialTransition sequence =
                new SequentialTransition();

        /*
         * 第一阶段：
         * 顶部角色向上滑出，其他角色向上补位。
         */
        ParallelTransition removePhase =
                createRemovePhase(actingItem);

        /*
         * 第二阶段：
         * 把行动后的角色放入新的行动位置。
         */
        ParallelTransition insertPhase =
                createInsertPhase(
                        actingEntry,
                        actingItem,
                        sortedEntries
                );

        sequence.getChildren().addAll(
                removePhase,
                insertPhase
        );

        sequence.setOnFinished(event -> {
            currentEntries.clear();
            currentEntries.addAll(sortedEntries);

            resetAllPositions();

            animating = false;

            if (onFinished != null) {
                onFinished.run();
            }
        });

        sequence.play();
    }

    private ParallelTransition createRemovePhase(
            ActionBarItem actingItem
    ) {
        ParallelTransition phase =
                new ParallelTransition();

        // 顶部角色向上滑出。
        TranslateTransition actingMove =
                new TranslateTransition(
                        MOVE_DURATION,
                        actingItem
                );

        actingMove.setByY(-ITEM_STEP);

        FadeTransition actingFade =
                new FadeTransition(
                        MOVE_DURATION,
                        actingItem
                );

        actingFade.setFromValue(1.0);
        actingFade.setToValue(0.0);

        phase.getChildren().addAll(
                actingMove,
                actingFade
        );

        // 其他角色向上移动一格。
        for (int index = 1;
             index < currentEntries.size();
             index++) {

            ActionBarEntry entry =
                    currentEntries.get(index);

            ActionBarItem item =
                    itemMap.get(entry.characterId());

            if (item == null) {
                continue;
            }

            TranslateTransition move =
                    new TranslateTransition(
                            MOVE_DURATION,
                            item
                    );

            move.setByY(-ITEM_STEP);

            phase.getChildren().add(move);
        }

        return phase;
    }

    private ParallelTransition createInsertPhase(
            ActionBarEntry actingEntry,
            ActionBarItem actingItem,
            List<ActionBarEntry> newEntries
    ) {
        ParallelTransition phase =
                new ParallelTransition();

        int insertionIndex =
                findIndex(
                        newEntries,
                        actingEntry.characterId()
                );

        if (insertionIndex < 0) {
            actingItem.setVisible(false);
            return phase;
        }

        /*
         * 第一阶段结束以后：
         *
         * 原第 1 个角色现在视觉上位于第 0 格，
         * 原第 2 个角色现在视觉上位于第 1 格。
         *
         * 插入位置之后的角色需要向下让出一格。
         */
        for (int index = insertionIndex;
             index < newEntries.size();
             index++) {

            ActionBarEntry entry = newEntries.get(index);

            if (entry.characterId()
                    .equals(actingEntry.characterId())) {
                continue;
            }

            ActionBarItem item =
                    itemMap.get(entry.characterId());

            if (item == null) {
                continue;
            }

            TranslateTransition move =
                    new TranslateTransition(
                            MOVE_DURATION,
                            item
                    );

            move.setByY(ITEM_STEP);

            phase.getChildren().add(move);
        }

        ActionBarEntry updatedActingEntry =
                newEntries.get(insertionIndex);

        actingItem.updateActionValue(
                updatedActingEntry.remainingActionValue()
        );

        /*
         * 顶部角色此前已经向上移动并透明。
         * 这里直接把它放到新位置上方，然后淡入。
         */
        actingItem.setTranslateY(0);
        actingItem.setLayoutY(
                insertionIndex * ITEM_STEP - 12
        );
        actingItem.setOpacity(0);
        actingItem.setVisible(true);

        TranslateTransition insertMove =
                new TranslateTransition(
                        MOVE_DURATION,
                        actingItem
                );

        insertMove.setByY(12);

        FadeTransition insertFade =
                new FadeTransition(
                        MOVE_DURATION,
                        actingItem
                );

        insertFade.setFromValue(0);
        insertFade.setToValue(1);

        phase.getChildren().addAll(
                insertMove,
                insertFade
        );

        return phase;
    }

    private int findIndex(
            List<ActionBarEntry> entries,
            String characterId
    ) {
        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index)
                    .characterId()
                    .equals(characterId)) {
                return index;
            }
        }

        return -1;
    }

    private void resetAllPositions() {
        for (int index = 0;
             index < currentEntries.size();
             index++) {

            ActionBarEntry entry =
                    currentEntries.get(index);

            ActionBarItem item =
                    itemMap.get(entry.characterId());

            if (item == null) {
                continue;
            }

            item.updateActionValue(
                    entry.remainingActionValue()
            );

            positionItem(item, index);
        }
    }

    private void positionItem(
            ActionBarItem item,
            int index
    ) {
        item.setLayoutX(0);
        item.setLayoutY(index * ITEM_STEP);
        item.setTranslateX(0);
        item.setTranslateY(0);
        item.setOpacity(1);
        item.setVisible(true);

        item.prefWidthProperty()
                .bind(widthProperty());
    }

    private void stopAndClear() {
        currentEntries.clear();
        itemMap.clear();
        getChildren().clear();
        animating = false;
    }

    public boolean isAnimating() {
        return animating;
    }
}