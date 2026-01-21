package main;

import javax.swing.SwingUtilities;
import game.*;
import gui.GameWindow;

public class Main {
    public static void main(String[] args) {
        // 1. Initialize Backend
        GameState state = GameInitializer.initializeGame(1);
        GameStateManager manager = new GameStateManager(state);

        // 2. Launch Frontend
        SwingUtilities.invokeLater(() -> {
            new GameWindow(manager);
        });
    }
}