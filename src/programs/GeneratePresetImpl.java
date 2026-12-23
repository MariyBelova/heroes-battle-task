package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int ZONE_WIDTH = 3;    // зона армии: x = 0..2
    private static final int ZONE_HEIGHT = 21;  // y = 0..20

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();

        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            return army;
        }

        // Жадный набор: типы сортируются по эффективности
        // (baseAttack/cost, затем health/cost — по убыванию).
        List<Unit> types = new ArrayList<>(unitList);
        types.sort((a, b) -> {
            int cmp = Double.compare(eff(b.getBaseAttack(), b.getCost()),
                    eff(a.getBaseAttack(), a.getCost()));
            if (cmp != 0) return cmp;
            return Double.compare(eff(b.getHealth(), b.getCost()),
                    eff(a.getHealth(), a.getCost()));
        });

        List<Unit> armyUnits = new ArrayList<>();
        Map<String, Integer> countByType = new HashMap<>();
        boolean[][] used = new boolean[ZONE_WIDTH][ZONE_HEIGHT];
        int spent = 0;

        for (Unit type : types) {
            String typeName = type.getUnitType();
            int count = countByType.getOrDefault(typeName, 0);
            while (count < MAX_UNITS_PER_TYPE && spent + type.getCost() <= maxPoints) {
                int[] cell = nextFreeCell(columnFor(type), used);
                if (cell == null) break; // зона заполнена целиком
                spent += type.getCost();
                count++;
                countByType.put(typeName, count);
                armyUnits.add(newUnit(type, typeName + " " + count, cell[0], cell[1]));
            }
        }

        army.setUnits(armyUnits);
        army.setPoints(spent);
        return army;
    }

    private int columnFor(Unit type) {
        if ("Ranged combat".equalsIgnoreCase(type.getAttackType())) return 0;
        if ("Knight".equals(type.getUnitType())) return 2;
        return 1;
    }

    private int[] nextFreeCell(int prefColumn, boolean[][] used) {
        int[] cols = {prefColumn,
                Math.max(0, Math.min(2, prefColumn + 1)),
                Math.max(0, Math.min(2, prefColumn - 1))};
        for (int c : cols) {
            for (int row = 0; row < ZONE_HEIGHT; row += 2) {
                if (!used[c][row]) { used[c][row] = true; return new int[]{c, row}; }
            }
            for (int row = 1; row < ZONE_HEIGHT; row += 2) {
                if (!used[c][row]) { used[c][row] = true; return new int[]{c, row}; }
            }
        }
        return null;
    }

    private double eff(int value, int cost) {
        return cost <= 0 ? value : (double) value / cost;
    }

    private Unit newUnit(Unit template, String name, int x, int y) {
        Map<String, Double> atk = template.getAttackBonuses() == null
                ? null : new HashMap<>(template.getAttackBonuses());
        Map<String, Double> def = template.getDefenceBonuses() == null
                ? null : new HashMap<>(template.getDefenceBonuses());
        return new Unit(name, template.getUnitType(), template.getHealth(),
                template.getBaseAttack(), template.getCost(), template.getAttackType(),
                atk, def, x, y);
    }
}

