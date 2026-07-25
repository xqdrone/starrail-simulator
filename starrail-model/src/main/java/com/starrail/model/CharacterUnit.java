package com.starrail.model;

/**
 * 战斗中的角色单位。
 *
 * 当前阶段只保存：
 * 1. 角色名称
 * 2. 角色速度
 * 3. 距离下次行动还剩多少行动路程
 * 4. 已行动次数
 */
public class CharacterUnit {

    /**
     * 星穹铁道中一整条行动路程。
     */
    public static final double BASE_ACTION_DISTANCE = 10000.0;

    private final String name;

    private final double speed;

    /**
     * 距离下一次行动还剩多少行动路程。
     *
     * 初始为10000。
     */
    private double remainingDistance;

    /**
     * 当前模拟中已经行动的次数。
     */
    private int actionCount;

    public CharacterUnit(String name, double speed) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("角色名称不能为空");
        }

        if (speed <= 0) {
            throw new IllegalArgumentException("角色速度必须大于0");
        }

        this.name = name;
        this.speed = speed;
        this.remainingDistance = BASE_ACTION_DISTANCE;
        this.actionCount = 0;
    }

    /**
     * 计算当前距离下一次行动还需要多少行动值。
     *
     * 行动值 = 剩余行动路程 / 速度
     */
    public double getRemainingActionValue() {
        return remainingDistance / speed;
    }

    /**
     * 时间推进时，减少角色的剩余行动路程。
     *
     * @param elapsedActionValue 本次经过的行动值
     */
    public void advance(double elapsedActionValue) {
        double consumedDistance = speed * elapsedActionValue;

        remainingDistance -= consumedDistance;

        // 避免浮点误差导致出现 -0.000000001
        if (remainingDistance < 0) {
            remainingDistance = 0;
        }
    }

    /**
     * 角色完成行动。
     *
     * 行动完成后：
     * 1. 行动次数加一
     * 2. 行动路程重置为10000
     */
    public void completeAction() {
        actionCount++;
        remainingDistance = BASE_ACTION_DISTANCE;
    }

    public String getName() {
        return name;
    }

    public double getSpeed() {
        return speed;
    }

    public double getRemainingDistance() {
        return remainingDistance;
    }

    public int getActionCount() {
        return actionCount;
    }
}