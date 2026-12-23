package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            { 0, -1},          { 0, 1},
            { 1, -1}, { 1, 0}, { 1, 1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        List<Edge> path = new ArrayList<>();
        if (attackUnit == null || targetUnit == null || existingUnitList == null) {
            return path;
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();
        if (!inBounds(startX, startY) || !inBounds(targetX, targetY)) {
            return path;
        }

        boolean[][] occupied = new boolean[HEIGHT][WIDTH];
        for (Unit unit : existingUnitList) {
            if (unit == null || !unit.isAlive()) continue;
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            if (!inBounds(x, y)) continue;
            if (x == startX && y == startY) continue;   // атакующий не мешает сам себе
            if (x == targetX && y == targetY) continue; // клетка цели должна быть достижима
            occupied[y][x] = true;
        }

        boolean[][] visited = new boolean[HEIGHT][WIDTH];
        int[][] prevX = new int[HEIGHT][WIDTH];
        int[][] prevY = new int[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            Arrays.fill(prevX[y], -1);
            Arrays.fill(prevY[y], -1);
        }

        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{startX, startY});
        visited[startY][startX] = true;

        boolean found = false;
        while (!queue.isEmpty() && !found) {
            int[] current = queue.poll();
            int cx = current[0], cy = current[1];
            if (cx == targetX && cy == targetY) {
                found = true;
                break;
            }
            for (int[] d : DIRECTIONS) {
                int nx = cx + d[0], ny = cy + d[1];
                if (!inBounds(nx, ny) || visited[ny][nx] || occupied[ny][nx]) continue;
                visited[ny][nx] = true;
                prevX[ny][nx] = cx;
                prevY[ny][nx] = cy;
                queue.add(new int[]{nx, ny});
            }
        }

        if (!found) {
            return path;
        }

        int x = targetX, y = targetY;
        while (true) {
            path.add(new Edge(x, y));
            if (x == startX && y == startY) break;
            int px = prevX[y][x], py = prevY[y][x];
            if (px == -1) return new ArrayList<>();
            x = px;
            y = py;
        }
        Collections.reverse(path);
        return path;
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}
