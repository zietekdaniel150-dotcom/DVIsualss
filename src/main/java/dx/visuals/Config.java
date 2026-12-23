package dx.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    public static final int BRIGHT = 0, OUTLINE = 1, CROSS = 2, TRAIL = 3, WEATHER = 4, TIME = 5;
    public static final String[] TITLES = {"Fullbright", "Obrys bloku", "Celownik", "Trails", "Pogoda", "Czas"};
    public static final String[][] MODES = {
        {"Jasno"}, {"Kropki"}, {"Krzyzyk", "Kropka", "Kwadrat", "Iks"},
        {"Kolorowy", "Woda", "Ogien", "Serca", "Gwiazdki"},
        {"Czysto", "Deszcz", "Snieg"}, {"Rano", "Poludnie", "Zachod", "Noc"}};
    public static final long[] TIMES = {0, 6000, 12500, 18000};
    public static final String[] COLOR_NAMES = {"Zloty", "Bialy", "Czerwony", "Zielony", "Niebieski", "Rozowy"};
    public static final int[] COLORS = {0xFFFFC83D, 0xFFFFFFFF, 0xFFFF4444, 0xFF44FF66, 0xFF44AAFF, 0xFFFF66CC};

    public static final boolean[] on = new boolean[6];
    public static final int[] mode = new int[6];
    public static final int[] color = new int[6];
    public static int size = 4;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("dxvisuals.properties");
    }

    public static void load() {
        try (InputStream in = Files.newInputStream(file())) {
            Properties p = new Properties();
            p.load(in);
            for (int i = 0; i < 6; i++) {
                on[i] = Boolean.parseBoolean(p.getProperty("on" + i, "false"));
                mode[i] = Math.floorMod(Integer.parseInt(p.getProperty("mode" + i, "0")), MODES[i].length);
                color[i] = Math.floorMod(Integer.parseInt(p.getProperty("color" + i, "0")), COLORS.length);
            }
            size = Math.max(2, Math.min(10, Integer.parseInt(p.getProperty("size", "4"))));
        } catch (IOException | NumberFormatException ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (int i = 0; i < 6; i++) {
            p.setProperty("on" + i, String.valueOf(on[i]));
            p.setProperty("mode" + i, String.valueOf(mode[i]));
            p.setProperty("color" + i, String.valueOf(color[i]));
        }
        p.setProperty("size", String.valueOf(size));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "dxvisuals");
        } catch (IOException ignored) {
        }
    }
}
