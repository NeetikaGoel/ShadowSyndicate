package world;

import enums.Direction;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Breadth-first searches over walkable tiles. Neighbor order is fixed, so results are deterministic. */
public final class Pathfinder {
    /** Extra tiles a search must avoid. */
    public interface Avoid { boolean test(int row, int col); }

    private Pathfinder() { }

    /** Step counts from a tile to everywhere reachable; -1 where unreachable. */
    public static int[][] distances(Grid grid, int row, int col, Avoid avoid) {
        int[][] dist = new int[grid.getRows()][grid.getCols()];
        for (int[] line : dist) Arrays.fill(line, -1);
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        dist[row][col] = 0;
        queue.add(new int[]{row, col});
        while (!queue.isEmpty()) {
            int[] at = queue.remove();
            for (Direction d : Direction.values()) {
                int r = at[0] + d.dr;
                int c = at[1] + d.dc;
                if (!grid.isWalkable(r, c) || dist[r][c] >= 0 || (avoid != null && avoid.test(r, c))) continue;
                dist[r][c] = dist[at[0]][at[1]] + 1;
                queue.add(new int[]{r, c});
            }
        }
        return dist;
    }

    /** First step of a shortest route, or null when already there or unreachable. */
    public static Direction nextStep(Grid grid, int fromR, int fromC, int toR, int toC, Avoid avoid) {
        if (fromR == toR && fromC == toC || !grid.isWalkable(toR, toC)) return null;
        int[][] dist = distances(grid, toR, toC, avoid);
        Direction best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Direction d : Direction.values()) {
            int r = fromR + d.dr;
            int c = fromC + d.dc;
            if (grid.isWalkable(r, c) && dist[r][c] >= 0 && dist[r][c] < bestDistance) {
                bestDistance = dist[r][c];
                best = d;
            }
        }
        return best;
    }

    /** Full route as directions; empty when there is none. */
    public static List<Direction> route(Grid grid, int fromR, int fromC, int toR, int toC, Avoid avoid) {
        int[][] dist = distances(grid, fromR, fromC, avoid);
        List<Direction> steps = new ArrayList<>();
        if (!grid.isInside(toR, toC) || dist[toR][toC] <= 0) return steps;
        int r = toR;
        int c = toC;
        while (dist[r][c] > 0) {
            for (Direction d : Direction.values()) {
                int pr = r - d.dr;
                int pc = c - d.dc;
                if (grid.isInside(pr, pc) && dist[pr][pc] == dist[r][c] - 1) {
                    steps.add(d);
                    r = pr;
                    c = pc;
                    break;
                }
            }
        }
        Collections.reverse(steps);
        return steps;
    }
}
