package game;

import entities.*;
import enums.*;
import world.*;
import java.util.ArrayList;
import java.util.List;

public class LevelManager {
    public static Level createLevel(int levelId, int ignoredSize) {
        // NEW SCALING: 
        // Lvl 1: 10 (Intro), Lvl 2: 15 (Old Lvl 1 style), Lvl 3: 22 (Manageable Challenge)
        int size = (levelId == 1) ? 10 : (levelId == 2) ? 15 : 22;
        Grid grid = MazeGenerator.generate(size); 
        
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
            return new Level(1, grid, guards, thieves, 100); // Lower gold target
        } 
        
        if (levelId == 2) {
            // Level 2: Small-Medium, 2 Guards, vision (4)
            guards.add(new Guard(2, 6, 30, Direction.DOWN, new int[][]{{2,6}, {10,6}}, 4));
            guards.add(new Guard(8, 2, 30, Direction.RIGHT, new int[][]{{8,2}, {8,12}}, 4));
            
            thieves.add(new Thief(3, 10, 25, 100, Direction.DOWN, 3));
            return new Level(2, grid, guards, thieves, 200);
        } 
        
        // Level 3: Medium grid, 4 Guards, vision (5) - balanced difficulty
        guards.add(new Guard(4, 4, 40, Direction.RIGHT, new int[][]{{4,4}, {4,18}}, 5));
        guards.add(new Guard(18, 18, 40, Direction.LEFT, new int[][]{{18,18}, {18,4}}, 5));
        guards.add(new Guard(10, 10, 50, Direction.UP, new int[][]{{10,10}, {2,10}}, 5));
        guards.add(new Guard(4, 18, 40, Direction.DOWN, new int[][]{{4,18}, {18,18}}, 5));

        thieves.add(new Thief(10, 10, 40, 150, Direction.RIGHT, 4));
        thieves.add(new Thief(2, 18, 40, 150, Direction.LEFT, 4));

        return new Level(3, grid, guards, thieves, 400);
    }
}