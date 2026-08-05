package com.starrail.engine;

import com.starrail.model.ActionRecord;
import com.starrail.model.CharacterState;
import com.starrail.model.CharacterUnit;
import com.starrail.model.SingleActionResult;
import com.starrail.model.ActionQueueItem;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;

/**
 * 保存一场逐步模拟的运行状态。
 *
 * 每次调用 nextAction()，只推进到下一个行动时间点。
 */
public class BattleSession {

    private static final double EPSILON = 1e-9;

    private final List<CharacterUnit> characters;

    private double currentActionValue;
    private int sequence;
    /**
     * 获取当前实时行动队列。
     *
     * 队列按照剩余行动值从小到大排列。
     * 剩余行动值相同时，保持角色在队伍中的原始顺序。
     */
    public List<ActionQueueItem> getActionQueue() {
        /*
         * 复制列表，避免排序时改变 characters 的原始顺序。
         *
         * 原始顺序还用于同行动值角色的先后判定，
         * 因此不能直接对 characters 排序。
         */
        List<CharacterUnit> sortedCharacters =
                new ArrayList<>(characters);

        sortedCharacters.sort(
                Comparator.comparingDouble(
                        CharacterUnit::getRemainingActionValue
                )
        );

        List<ActionQueueItem> queueItems =
                new ArrayList<>();

        for (int index = 0;
             index < sortedCharacters.size();
             index++) {

            CharacterUnit character =
                    sortedCharacters.get(index);

            double remainingActionValue =
                    character.getRemainingActionValue();

            double expectedActionValue =
                    currentActionValue
                            + remainingActionValue;

            queueItems.add(
                    new ActionQueueItem(
                            index + 1,
                            character.getName(),
                            character.getSpeed(),
                            remainingActionValue,
                            expectedActionValue
                    )
            );
        }

        return List.copyOf(queueItems);
    }

    public BattleSession(List<CharacterUnit> characters) {
        validateCharacters(characters);

        /*
         * 创建新的列表，避免外部改变列表结构。
         *
         * CharacterUnit 本身仍然是本场模拟中的运行对象。
         */
        this.characters = new ArrayList<>(characters);
        this.currentActionValue = 0.0;
        this.sequence = 0;
    }

    /**
     * 推进到下一个行动时间点。
     *
     * 同一个时间点可能有多个角色行动。
     */
    public SingleActionResult nextAction() {
        CharacterUnit nextCharacter =
                findNextCharacter();

        double elapsedActionValue =
                nextCharacter.getRemainingActionValue();

        advanceAllCharacters(elapsedActionValue);

        currentActionValue += elapsedActionValue;

        List<CharacterUnit> readyCharacters =
                findReadyCharacters();

        List<ActionRecord> newRecords =
                new ArrayList<>();

        double recordElapsedActionValue =
                elapsedActionValue;

        for (CharacterUnit readyCharacter : readyCharacters) {
            sequence++;

            readyCharacter.completeAction();

            List<CharacterState> states =
                    createCharacterStates();

            ActionRecord record = new ActionRecord(
                    sequence,
                    currentActionValue,
                    recordElapsedActionValue,
                    readyCharacter.getName(),
                    readyCharacter.getSpeed(),
                    states
            );

            newRecords.add(record);

            /*
             * 同一时间点的第二名及后续角色，
             * 不再额外消耗行动值。
             */
            recordElapsedActionValue = 0.0;
        }

        return new SingleActionResult(
                newRecords,
                createCharacterStates(),
                currentActionValue
        );
    }

    public List<CharacterState> getCurrentStates() {
        return createCharacterStates();
    }

    public double getCurrentActionValue() {
        return currentActionValue;
    }

    public int getSequence() {
        return sequence;
    }

    private CharacterUnit findNextCharacter() {
        CharacterUnit nextCharacter =
                characters.getFirst();

        for (int index = 1; index < characters.size(); index++) {
            CharacterUnit currentCharacter =
                    characters.get(index);

            double currentAv =
                    currentCharacter.getRemainingActionValue();

            double nextAv =
                    nextCharacter.getRemainingActionValue();

            if (currentAv < nextAv - EPSILON) {
                nextCharacter = currentCharacter;
            }
        }

        return nextCharacter;
    }

    private void advanceAllCharacters(
            double elapsedActionValue
    ) {
        for (CharacterUnit character : characters) {
            character.advance(elapsedActionValue);
        }
    }

    private List<CharacterUnit> findReadyCharacters() {
        List<CharacterUnit> readyCharacters =
                new ArrayList<>();

        for (CharacterUnit character : characters) {
            if (character.getRemainingDistance() <= EPSILON) {
                readyCharacters.add(character);
            }
        }

        return readyCharacters;
    }

    private List<CharacterState> createCharacterStates() {
        List<CharacterState> states =
                new ArrayList<>();

        for (CharacterUnit character : characters) {
            states.add(
                    new CharacterState(
                            character.getName(),
                            character.getSpeed(),
                            character.getRemainingDistance(),
                            character.getRemainingActionValue(),
                            character.getActionCount()
                    )
            );
        }

        return states;
    }

    private void validateCharacters(
            List<CharacterUnit> characters
    ) {
        if (characters == null) {
            throw new IllegalArgumentException(
                    "角色列表不能为空"
            );
        }

        if (characters.size() != 4) {
            throw new IllegalArgumentException(
                    "第一阶段必须恰好输入4个角色"
            );
        }

        for (CharacterUnit character : characters) {
            if (character == null) {
                throw new IllegalArgumentException(
                        "角色不能为空"
                );
            }
        }
    }
}