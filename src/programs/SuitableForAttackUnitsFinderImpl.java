package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitable = new ArrayList<>();
        if (unitsByRow == null) {
            return suitable;
        }
        for (List<Unit> row : unitsByRow) {
            if (row == null || row.isEmpty()) {
                continue;
            }
            Set<Integer> occupiedY = new HashSet<>();
            for (Unit unit : row) {
                if (unit != null && unit.isAlive()) {
                    occupiedY.add(unit.getyCoordinate());
                }
            }
            for (Unit unit : row) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                int coverY = isLeftArmyTarget
                        ? unit.getyCoordinate() - 1  // прикрытие слева
                        : unit.getyCoordinate() + 1; // прикрытие справа
                if (!occupiedY.contains(coverY)) {
                    suitable.add(unit);
                }
            }
        }
        return suitable;
    }
}

