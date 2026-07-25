package com.starrail.engine;

import com.starrail.model.ActionRecord;
import com.starrail.model.CharacterState;
import com.starrail.model.CharacterUnit;
import com.starrail.model.SimulationResult;

import java.util.ArrayList;
import java.util.List;

/**
 * 星穹铁道行动顺序模拟器。
 *
 * 当前版本只考虑角色速度，不考虑：
 * 1. 行动提前
 * 2. 行动延后
 * 3. 速度Buff
 * 4. 额外回合
 * 5. 敌人行动
 */
public class BattleSimulator {

    /**
     * 用于处理double浮点数误差。
     */
    private static final double EPSILON = 1e-9;

    /**
     * 执行一次模拟。
     *
     * @param characters     参与模拟的角色
     * @param maxActionValue 最大模拟行动值
     * @return 模拟结果
     */
    public SimulationResult simulate(
            List<CharacterUnit> characters,
            double maxActionValue
    ) {
        validateInput(characters, maxActionValue);

        List<ActionRecord> records = new ArrayList<>();

        double currentActionValue = 0.0;
        int sequence = 0;

        while (true) {
            CharacterUnit nextCharacter =
                    findNextCharacter(characters);

            double elapsedActionValue =
                    nextCharacter.getRemainingActionValue();

            double nextActionTime =
                    currentActionValue + elapsedActionValue;

            /*
             * 如果下一次行动超过最大行动值，则停止。
             *
             * 恰好发生在maxActionValue时的行动会被统计。
             */
            if (nextActionTime - maxActionValue > EPSILON) {
                break;
            }

            /*
             * 所有角色同时经过elapsedActionValue。
             */
            advanceAllCharacters(
                    characters,
                    elapsedActionValue
            );

            currentActionValue = nextActionTime;

            /*
             * 找到当前时刻所有已经到达行动点的角色。
             *
             * 这一步用于处理多个角色同时行动。
             */
            List<CharacterUnit> readyCharacters =
                    findReadyCharacters(characters);

            for (CharacterUnit readyCharacter : readyCharacters) {
                sequence++;

                readyCharacter.completeAction();

                List<CharacterState> states =
                        createCharacterStates(characters);

                ActionRecord record = new ActionRecord(
                        sequence,
                        currentActionValue,
                        elapsedActionValue,
                        readyCharacter.getName(),
                        readyCharacter.getSpeed(),
                        states
                );

                records.add(record);

                /*
                 * 同一个时间点有多个角色行动时：
                 * 只有第一个行动记录显示实际消耗的行动值。
                 *
                 * 后续同一时间点的角色行动，消耗为0。
                 */
                elapsedActionValue = 0.0;
            }
        }

        return new SimulationResult(
                maxActionValue,
                currentActionValue,
                records,
                createCharacterStates(characters)
        );
    }

    /**
     * 找出距离下一次行动最近的角色。
     *
     * 如果多个角色行动值相同，则按照角色列表中的先后顺序行动。
     */
    private CharacterUnit findNextCharacter(
            List<CharacterUnit> characters
    ) {
        CharacterUnit nextCharacter = characters.get(0);

        for (int i = 1; i < characters.size(); i++) {
            CharacterUnit currentCharacter = characters.get(i);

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

    /**
     * 推进所有角色的行动路程。
     */
    private void advanceAllCharacters(
            List<CharacterUnit> characters,
            double elapsedActionValue
    ) {
        for (CharacterUnit character : characters) {
            character.advance(elapsedActionValue);
        }
    }

    /**
     * 获取当前已经到达行动点的所有角色。
     */
    private List<CharacterUnit> findReadyCharacters(
            List<CharacterUnit> characters
    ) {
        List<CharacterUnit> readyCharacters =
                new ArrayList<>();

        for (CharacterUnit character : characters) {
            if (character.getRemainingDistance() <= EPSILON) {
                readyCharacters.add(character);
            }
        }

        return readyCharacters;
    }

    /**
     * 为所有角色创建状态快照。
     */
    private List<CharacterState> createCharacterStates(
            List<CharacterUnit> characters
    ) {
        List<CharacterState> states = new ArrayList<>();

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

    private void validateInput(
            List<CharacterUnit> characters,
            double maxActionValue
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

        if (maxActionValue <= 0) {
            throw new IllegalArgumentException(
                    "最大行动值必须大于0"
            );
        }
    }
}