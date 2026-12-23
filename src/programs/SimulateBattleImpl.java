package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog; // внедряется игрой; вызывать после каждой атаки

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        if (playerArmy == null || computerArmy == null) {
            return;
        }

        // Атака юнита за бой не меняется — очередь сортируется один раз: O(N log N)
        List<Unit> turnOrder = new ArrayList<>();
        if (playerArmy.getUnits() != null) turnOrder.addAll(playerArmy.getUnits());
        if (computerArmy.getUnits() != null) turnOrder.addAll(computerArmy.getUnits());
        if (turnOrder.isEmpty()) return;
        turnOrder.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

        while (hasAlive(playerArmy) && hasAlive(computerArmy)) {
            int aliveBefore = countAlive(playerArmy) + countAlive(computerArmy);
            boolean anyAttack = false;

            for (Unit unit : turnOrder) {
                if (!unit.isAlive()) continue; // погиб до своего хода — из очереди исключён

                Unit target;
                try {
                    target = unit.getProgram().attack();
                } catch (InterruptedException e) {
                    throw e;
                } catch (Exception e) {
                    continue; // сбой одной программы не должен ломать весь бой
                }

                if (target == null) continue;   // целей нет — юнит просто сходил
                if (target == unit) continue;   // путь не найден — пропуск хода

                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(unit, target);
                }
                anyAttack = true;
            }

            int aliveAfter = countAlive(playerArmy) + countAlive(computerArmy);
            if (!anyAttack && aliveBefore == aliveAfter) {
                break; // ни одна сторона не смогла действовать — бой не может продолжаться
            }
        }
    }

    private boolean hasAlive(Army army) {
        return countAlive(army) > 0;
    }

    private int countAlive(Army army) {
        int count = 0;
        if (army != null && army.getUnits() != null) {
            for (Unit u : army.getUnits()) {
                if (u != null && u.isAlive()) count++;
            }
        }
        return count;
    }
}

