package pl.szafir;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    public boolean enabled = true, killEffect = true, crosshair = true, targetHud = true, targetParticles = true;
    public int killStyle = 0, sound = 0, volume = 80, style = 0, size = 5, gap = 2, thick = 1, color = 0, saturation = 100, legs = 0, hitbox = 0;
    public boolean chinaHat = false;
    public int hudX = 20, hudY = 10, hudScale = 100;
    // własny celownik 11x11, '1' = zapalony piksel
    public String pixels = "0".repeat(60) + "1" + "0".repeat(60);

    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("szafir");
    private static final Path FILE = DIR.resolve("config.json");

    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null && c.pixels != null && c.pixels.length() == 121) return c;
        } catch (Exception ignored) {}
        return new Config();
    }

    public void save() {
        try {
            Files.createDirectories(DIR);
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (Exception e) { e.printStackTrace(); }
    }
}
