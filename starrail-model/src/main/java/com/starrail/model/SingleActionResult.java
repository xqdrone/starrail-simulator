package com.starrail.model;

import java.util.List;

/**
 * 一次“推进到下一行动”的结果。
 */
public class SingleActionResult {

    private final List<ActionRecord> actionRecords;
    private final List<CharacterState> characterStates;
    private final double currentActionValue;

    public SingleActionResult(
            List<ActionRecord> actionRecords,
            List<CharacterState> characterStates,
            double currentActionValue
    ) {
        this.actionRecords = List.copyOf(actionRecords);
        this.characterStates = List.copyOf(characterStates);
        this.currentActionValue = currentActionValue;
    }

    public List<ActionRecord> getActionRecords() {
        return actionRecords;
    }

    public List<CharacterState> getCharacterStates() {
        return characterStates;
    }

    public double getCurrentActionValue() {
        return currentActionValue;
    }
}