package com.starrail.model;

import java.util.List;

/**
 * 一次完整模拟的结果。
 */
public class SimulationResult {

    /**
     * 用户设置的最大行动值。
     */
    private final double maxActionValue;

    /**
     * 模拟实际推进到的行动值。
     */
    private final double finalActionValue;

    /**
     * 所有行动记录。
     */
    private final List<ActionRecord> actionRecords;

    /**
     * 模拟结束时的角色状态。
     */
    private final List<CharacterState> finalCharacterStates;

    public SimulationResult(
            double maxActionValue,
            double finalActionValue,
            List<ActionRecord> actionRecords,
            List<CharacterState> finalCharacterStates
    ) {
        this.maxActionValue = maxActionValue;
        this.finalActionValue = finalActionValue;
        this.actionRecords = List.copyOf(actionRecords);
        this.finalCharacterStates = List.copyOf(finalCharacterStates);
    }

    public double getMaxActionValue() {
        return maxActionValue;
    }

    public double getFinalActionValue() {
        return finalActionValue;
    }

    public List<ActionRecord> getActionRecords() {
        return actionRecords;
    }

    public List<CharacterState> getFinalCharacterStates() {
        return finalCharacterStates;
    }
}