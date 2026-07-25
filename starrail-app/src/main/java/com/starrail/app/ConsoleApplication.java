package com.starrail.app;

import com.starrail.engine.BattleSimulator;
import com.starrail.model.ActionRecord;
import com.starrail.model.CharacterState;
import com.starrail.model.CharacterUnit;
import com.starrail.model.SimulationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleApplication {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            List<CharacterUnit> characters =
                    readCharacters(scanner);

            double maxActionValue =
                    readMaxActionValue(scanner);

            BattleSimulator simulator =
                    new BattleSimulator();

            SimulationResult result =
                    simulator.simulate(
                            characters,
                            maxActionValue
                    );

            printResult(result);
        } catch (IllegalArgumentException exception) {
            System.out.println(
                    "输入错误：" + exception.getMessage()
            );
        } finally {
            scanner.close();
        }
    }

    /**
     * 从控制台读取4个角色。
     */
    private static List<CharacterUnit> readCharacters(
            Scanner scanner
    ) {
        List<CharacterUnit> characters =
                new ArrayList<>();

        System.out.println("请输入4个角色的信息：");

        for (int i = 1; i <= 4; i++) {
            System.out.println();
            System.out.println("第" + i + "个角色");

            System.out.print("角色名称：");
            String name = scanner.nextLine().trim();

            System.out.print("角色速度：");
            double speed = readPositiveDouble(scanner);

            characters.add(
                    new CharacterUnit(name, speed)
            );
        }

        return characters;
    }

    /**
     * 读取模拟行动值上限。
     */
    private static double readMaxActionValue(
            Scanner scanner
    ) {
        System.out.println();
        System.out.print("请输入最大模拟行动值：");

        return readPositiveDouble(scanner);
    }

    /**
     * 读取正数。
     */
    private static double readPositiveDouble(
            Scanner scanner
    ) {
        while (true) {
            String input = scanner.nextLine().trim();

            try {
                double value = Double.parseDouble(input);

                if (value <= 0) {
                    System.out.print(
                            "请输入大于0的数字："
                    );
                    continue;
                }

                return value;
            } catch (NumberFormatException exception) {
                System.out.print(
                        "输入格式错误，请重新输入数字："
                );
            }
        }
    }

    private static void printResult(
            SimulationResult result
    ) {
        System.out.println();
        System.out.println("================ 模拟结果 ================");

        System.out.printf(
                "最大行动值：%.2f%n",
                result.getMaxActionValue()
        );

        System.out.printf(
                "最后一次行动发生于：%.2f AV%n",
                result.getFinalActionValue()
        );

        System.out.println();
        System.out.printf(
                "%-6s %-12s %-12s %-12s %-10s%n",
                "序号",
                "累计AV",
                "本次消耗",
                "行动角色",
                "速度"
        );

        System.out.println(
                "----------------------------------------------------------"
        );

        for (ActionRecord record :
                result.getActionRecords()) {

            System.out.printf(
                    "%-6d %-12.2f %-12.2f %-12s %-10.2f%n",
                    record.getSequence(),
                    record.getCurrentActionValue(),
                    record.getElapsedActionValue(),
                    record.getActorName(),
                    record.getActorSpeed()
            );

            printCharacterStates(
                    record.getCharacterStates()
            );
        }

        System.out.println();
        System.out.println("============== 最终行动次数 ==============");

        for (CharacterState state :
                result.getFinalCharacterStates()) {

            System.out.printf(
                    "%-12s 速度：%-8.2f 行动次数：%-4d 剩余AV：%.2f%n",
                    state.getCharacterName(),
                    state.getSpeed(),
                    state.getActionCount(),
                    state.getRemainingActionValue()
            );
        }
    }

    private static void printCharacterStates(
            List<CharacterState> states
    ) {
        System.out.print("       行动后剩余AV：");

        for (CharacterState state : states) {
            System.out.printf(
                    "%s=%.2f  ",
                    state.getCharacterName(),
                    state.getRemainingActionValue()
            );
        }

        System.out.println();
    }
}