package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Reads and writes game data as JSON. */
public final class JsonUtils {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private JsonUtils() { }

    public static String toJson(Object value) { return GSON.toJson(value); }

    /** Writes to a temporary file first, so a crash cannot leave a half-written save. */
    public static boolean save(Object value, File file) {
        File temporary = new File(file.getPath() + ".tmp");
        try {
            File folder = file.getAbsoluteFile().getParentFile();
            if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Cannot create " + folder);
            try (Writer writer = Files.newBufferedWriter(temporary.toPath(), StandardCharsets.UTF_8)) {
                GSON.toJson(value, writer);
            }
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException problem) {
            System.err.println("Could not save " + file + ": " + problem.getMessage());
            return false;
        }
    }

    /** Returns null when the file is missing or unreadable. */
    public static <T> T load(File file, Class<T> type) {
        if (!file.isFile()) return null;
        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, type);
        } catch (IOException | JsonParseException problem) {
            System.err.println("Could not load " + file + ": " + problem.getMessage());
            return null;
        }
    }
}
