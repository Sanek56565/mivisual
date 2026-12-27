package vis;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    public static final int[] COLORS = {0xFF8B5CF6, 0xFF3B82F6, 0xFF22C55E, 0xFFEF4444, 0xFFF59E0B, 0xFFEC4899};
    public static int color = 0, crosshair = 0;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("myvisual.properties"); }

    public static int accent() { return COLORS[color % COLORS.length]; }

    public static void load() {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file())) { p.load(in); } catch (IOException ignored) { }
        try {
            color = Integer.parseInt(p.getProperty("color", "0"));
            crosshair = Integer.parseInt(p.getProperty("crosshair", "0"));
            for (Mod m : Mod.values()) {
                m.on = Boolean.parseBoolean(p.getProperty(m.name(), "false"));
                m.key = Integer.parseInt(p.getProperty(m.name() + ".key", "-1"));
            }
        } catch (NumberFormatException ignored) { }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("color", "" + color);
        p.setProperty("crosshair", "" + crosshair);
        for (Mod m : Mod.values()) {
            p.setProperty(m.name(), "" + m.on);
            p.setProperty(m.name() + ".key", "" + m.key);
        }
        try (OutputStream out = Files.newOutputStream(file())) { p.store(out, null); } catch (IOException ignored) { }
    }
}
