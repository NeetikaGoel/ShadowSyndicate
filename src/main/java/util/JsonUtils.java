package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import game.GameState;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class JsonUtils {

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public static void save(GameState state, String filepath) {
        if (state == null || filepath == null) return;

        try {
            // BACKEND TIP: Ensure the directory exists before writing
            File file = new File(filepath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            try (FileWriter writer = new FileWriter(file)) {
                gson.toJson(state, writer);
                System.out.println("Game saved successfully to: " + filepath);
            }
        } catch (IOException e) {
            System.err.println("Critical Save Error: " + e.getMessage());
        }
    }

    public static GameState load(String filepath) {
        File file = new File(filepath);
        if (!file.exists()) {
            System.err.println("Save file not found at: " + filepath);
            return null;
        }

        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, GameState.class);
        } catch (IOException e) {
            System.err.println("Critical Load Error: " + e.getMessage());
            return null;
        }
    }
}