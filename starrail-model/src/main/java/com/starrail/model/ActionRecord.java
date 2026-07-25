package com.starrail.model;

import java.util.List;

/**
 * 一次角色行动的完整记录。
 */
public class ActionRecord {

    /**
     * 第几次行动。
     */
    private final int sequence;

    /**
     * 全局累计经过的行动值。
     */
    private final double currentActionValue;

    /**
     * 从上一次行动到本次行动消耗的行动值。
     */
    private final double elapsedActionValue;

    /**
     * 本次行动的角色名称。
     */
    private final String actorName;

    /**
     * 行动角色的速度。
     */
    private final double actorSpeed;

    /**
     * 本次行动完成后所有角色的状态。
     */
    private final List<CharacterState> characterStates;

    public ActionRecord(
            int sequence,
            double currentActionValue,
            double elapsedActionValue,
            String actorName,
            double actorSpeed,
            List<CharacterState> characterStates
    ) {
        this.sequence = sequence;
        this.currentActionValue = currentActionValue;
        this.elapsedActionValue = elapsedActionValue;
        this.actorName = actorName;
        this.actorSpeed = actorSpeed;
        this.characterStates = List.copyOf(characterStates);
    }

    public int getSequence() {
        return sequence;
    }

    public double getCurrentActionValue() {
        return currentActionValue;
    }

    public double getElapsedActionValue() {
        return elapsedActionValue;
    }

    public String getActorName() {
        return actorName;
    }

    public double getActorSpeed() {
        return actorSpeed;
    }

    public List<CharacterState> getCharacterStates() {
        return characterStates;
    }
}