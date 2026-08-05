package com.starrail.model;

/**
 * 实时行动队列中的一行数据。
 *
 * 这是用于界面展示的只读数据，不直接参与战斗状态计算。
 */
public class ActionQueueItem {

    /**
     * 当前行动顺位，从 1 开始。
     */
    private final int order;

    /**
     * 角色名称。
     */
    private final String characterName;

    /**
     * 角色当前速度。
     */
    private final double speed;

    /**
     * 从当前时刻到角色下一次行动还需要的行动值。
     */
    private final double remainingActionValue;

    /**
     * 角色预计发生下一次行动的全局行动值位置。
     */
    private final double expectedActionValue;

    public ActionQueueItem(
            int order,
            String characterName,
            double speed,
            double remainingActionValue,
            double expectedActionValue
    ) {
        this.order = order;
        this.characterName = characterName;
        this.speed = speed;
        this.remainingActionValue = remainingActionValue;
        this.expectedActionValue = expectedActionValue;
    }

    public int getOrder() {
        return order;
    }

    public String getCharacterName() {
        return characterName;
    }

    public double getSpeed() {
        return speed;
    }

    public double getRemainingActionValue() {
        return remainingActionValue;
    }

    public double getExpectedActionValue() {
        return expectedActionValue;
    }
}