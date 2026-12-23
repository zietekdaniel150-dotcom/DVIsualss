package dx.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    public static final String[] STYLES = {"Zwykly", "Krzyzyk", "Kropka", "Kwadrat"};
    public static final String[] COLOR_NAMES = {"Zloty", "Bialy", "Czerwony", "Zielony", "Niebieski", "Rozowy"};
    public static final int[] COLORS = {0xFFFFC83D, 0xFFFFFFFF, 0xFFFF4444, 0xFF44FF66, 0xFF44AAFF, 0xFFFF66CC};

    public static int style = 1, color = 0, size = 5;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("dxvisuals.properties");
    }

    public static void load() {
        try (InputStream in = Files.newInputStream(file())) {
            Properties p = new Properties();
            p.load(in);
            style = Math.floorMod(Integer.parseInt(p.getProperty("style", "1")), STYLES.length);
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length);
            size = Math.max(2, Math.min(10, Integer.parseInt(p.getProperty("size", "5"))));
        } catch (IOException | NumberFormatException ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("style", String.valueOf(style));
        p.setProperty("color", String.valueOf(color));
        p.setProperty("size", String.valueOf(size));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "dxvisuals");
        } catch (IOException ignored) {
        }
    }
}
