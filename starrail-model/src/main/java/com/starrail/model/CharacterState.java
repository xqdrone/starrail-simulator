package com.starrail.model;

/**
 * 某个时间点下，一个角色的状态快照。
 */
public class CharacterState {

    private final String characterName;

    private final double speed;

    private final double remainingDistance;

    private final double remainingActionValue;

    private final int actionCount;

    public CharacterState(
            String characterName,
            double speed,
            double remainingDistance,
            double remainingActionValue,
            int actionCount
    ) {
        this.characterName = characterName;
        this.speed = speed;
        this.remainingDistance = remainingDistance;
        this.remainingActionValue = remainingActionValue;
        this.actionCount = actionCount;
    }

    public String getCharacterName() {
        return characterName;
    }

    public double getSpeed() {
        return speed;
    }

    public double getRemainingDistance() {
        return remainingDistance;
    }

    public double getRemainingActionValue() {
        return remainingActionValue;
    }

    public int getActionCount() {
        return actionCount;
    }
}