package game;

import entities.*;
import enums.*;
import world.*;
import java.util.ArrayList;
import java.util.List;

public class LevelManager {
    public static Level createLevel(int levelId, int requestedSize) {
        int size;
        if (levelId == 1) size = GameConfig.GRID_SIZE_L1;
        else if (levelId == 2) size = GameConfig.GRID_SIZE_L2;
        else if (levelId == 3) size = GameConfig.GRID_SIZE_L3;
        else throw new IllegalArgumentException("Unknown operation: " + levelId);

        Grid grid = MazeGenerator.generate(size, 4200L + levelId * 97L);
        
        int ex = size - 2;
        int ey = size - 2;
        grid.getCell(ey, ex).setType(CellType.EXIT);
        grid.getCell(ey, ex - 1).setType(CellType.EMPTY); 
        grid.getCell(ey - 1, ex).setType(CellType.EMPTY);

        List<Guard> guards = new ArrayList<>();
        List<Thief> thieves = new ArrayList<>();
        
        if (levelId == 1) {
            // Level 1: Tiny grid, 1 Guard with short vision (2)
            guards.add(new Guard(3, 3, 20, Direction.RIGHT, new int[][]{{3,3}, {3,7}}, 2));
            thieves.add(new Thief(2, 5, 15, 50, Direction.LEFT, 2));
            preparePatrolLanes(grid, guards);
            return new Level(1, grid, guards, thieves, 100);
        } 
        
        if (levelId == 2) {
            // Level 2: Small-Medium, 2 Guards, vision (4)
            guards.add(new Guard(2, 6, 30, Direction.DOWN, new int[][]{{2,6}, {10,6}}, 4));
            guards.add(new Guard(12, 2, 30, Direction.RIGHT, new int[][]{{12,2}, {12,12}}, 4));
            
            thieves.add(new Thief(3, 10, 25, 100, Direction.DOWN, 3));
            preparePatrolLanes(grid, guards);
            return new Level(2, grid, guards, thieves, 200);
        } 
        
        guards.add(new Guard(4, 3, 40, Direction.RIGHT, new int[][]{{4,3}, {4,17}}, 5));
        guards.add(new Guard(17, 17, 40, Direction.LEFT, new int[][]{{17,17}, {17,3}}, 5));
        guards.add(new Guard(6, 10, 50, Direction.DOWN, new int[][]{{6,10}, {15,10}}, 5));
        guards.add(new Guard(6, 18, 40, Direction.DOWN, new int[][]{{6,18}, {15,18}}, 5));

        thieves.add(new Thief(9, 14, 40, 150, Direction.RIGHT, 4));
        thieves.add(new Thief(12, 5, 40, 150, Direction.LEFT, 4));

        preparePatrolLanes(grid, guards);
        return new Level(3, grid, guards, thieves, 400);
    }

    private static void preparePatrolLanes(Grid grid, List<Guard> guards) {
        for (Guard guard : guards) guard.carvePatrolLane(grid);
    }
}
