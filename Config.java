package school.visuals;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public int accent = 0xFFD4AF62;
    public Map<String, Boolean> modules = new HashMap<>();
    public Map<String, Integer> options = new HashMap<>();

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("schoolvisuals.json");
    private static Config instance;

    public static Config get() {
        if (instance == null) {
            try {
                instance = new Gson().fromJson(Files.readString(FILE), Config.class);
            } catch (IOException | RuntimeException e) {
                instance = null;
            }
            if (instance == null || instance.modules == null || instance.options == null) instance = new Config();
        }
        return instance;
    }

    public boolean on(String id) {
        return modules.getOrDefault(id, false);
    }

    public int opt(String id) {
        return options.getOrDefault(id, 0);
    }

    /** Цвет из настройки: тема, белый, красный, зелёный. */
    public int color(String id) {
        int[] colors = {accent, 0xFFFFFFFF, 0xFFFF5566, 0xFF55DD77};
        return colors[opt(id) % colors.length];
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (IOException e) {
            System.err.println("School Visuals: настройки не сохранены: " + e);
        }
    }
}
