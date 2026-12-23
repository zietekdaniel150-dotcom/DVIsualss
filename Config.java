package dx.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    public static final int BRIGHT = 0, OUTLINE = 1, CROSS = 2, TRAIL = 3, WEATHER = 4, TIME = 5, FPS = 6, PING = 7, CPS = 8, ARMOR = 9, SERVER = 10, PLAYER = 11, JUMP = 12, HAT = 13, HITP = 14, MARK = 15, TOTEM = 16, HAND = 17, N = 18;
    public static int handX, handY;
    public static final String[] TITLES = {"Fullbright", "Obrys bloku", "Celownik", "Trails", "Pogoda", "Czas", "FPS", "Ping", "CPS", "Zbroja", "Adres serwera", "Gracz",
        "Jump Circles", "China Hat", "Hit Particles", "Znacznik", "Efekt totemu", "Viewmodel"};
    public static final String[][] MODES = {
        {"Jasno"}, {"Kropki"}, {"Krzyzyk", "Kropka", "Kwadrat", "X"},
        {"Fala", "Linia", "Iskry", "Ogien", "Serca"},
        {"Czysto", "Deszcz", "Snieg"}, {"Rano", "Poludnie", "Zachod", "Noc"},
        {"HUD"}, {"HUD"}, {"HUD"}, {"HUD"}, {"HUD"}, {"HUD"},
        {"-"}, {"-"}, {"-"}, {"-"}, {"-"}, {"Zwykly", "Obrot"}};
    public static final long[] TIMES = {0, 6000, 12500, 18000};
    public static final String[] COLOR_NAMES = {"Zloty", "Bialy", "Czerwony", "Zielony", "Niebieski", "Rozowy", "Rainbow", "Wodny"};
    public static final int[] COLORS = {0xFFFFC83D, 0xFFFFFFFF, 0xFFFF4444, 0xFF44FF66, 0xFF44AAFF, 0xFFFF66CC};

    public static final boolean[] on = new boolean[N];
    public static final int[] mode = new int[N];
    public static final int[] color = new int[N];
    public static final int[] sz = new int[N], speed = new int[N], alpha = new int[N];

    static {
        java.util.Arrays.fill(sz, 4);
        java.util.Arrays.fill(speed, 5);
        java.util.Arrays.fill(alpha, 100);
        for (int i = FPS; i <= PLAYER; i++) {
            color[i] = 1;
            alpha[i] = 60;
        }
    }
    public static final int[] hx = {8, 8, 8, 8, 8, 120}, hy = {8, 24, 40, 70, 160, 8};
    public static final float[] hs = {1, 1, 1, 1, 1, 1};

    public static net.minecraft.text.Text bold(String s) {
        return net.minecraft.text.Text.literal(s).formatted(net.minecraft.util.Formatting.BOLD);
    }

    public static int color(int i) {
        return paint(color[i], speed[i]);
    }

    public static int argb(int i) {
        return (alpha[i] * 255 / 100) << 24 | color(i) & 0xFFFFFF;
    }

    public static int paint(int c, int rate) {
        long t = System.currentTimeMillis() * rate / 5;
        if (c < COLORS.length) return COLORS[c];
        if (c == COLORS.length) return java.awt.Color.HSBtoRGB((t % 3000) / 3000f, 0.8f, 1f);
        int[] w = {0xFF3388FF, 0xFFFF4444, 0xFFFFDD33};
        int k = (int) (t / 700 % 3);
        float f = (t % 700) / 700f;
        int out = 0xFF000000;
        for (int sh = 0; sh <= 16; sh += 8) {
            int a = w[k] >> sh & 255, b = w[(k + 1) % 3] >> sh & 255;
            out |= (int) (a + (b - a) * f) << sh;
        }
        return out;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("dxvisuals.properties");
    }

    public static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    public static void load() {
        try (InputStream in = Files.newInputStream(file())) {
            Properties p = new Properties();
            p.load(in);
            for (int i = 0; i < N; i++) {
                on[i] = Boolean.parseBoolean(p.getProperty("on" + i, "false"));
                mode[i] = Math.floorMod(Integer.parseInt(p.getProperty("mode" + i, "0")), MODES[i].length);
                color[i] = Math.floorMod(Integer.parseInt(p.getProperty("color" + i, "" + color[i])), COLOR_NAMES.length);
            }
            for (int i = 0; i < 6; i++) {
                hx[i] = Integer.parseInt(p.getProperty("hx" + i, "" + hx[i]));
                hy[i] = Integer.parseInt(p.getProperty("hy" + i, "" + hy[i]));
                hs[i] = Float.parseFloat(p.getProperty("hs" + i, "1"));
            }
            for (int i = 0; i < N; i++) {
                sz[i] = clamp(Integer.parseInt(p.getProperty("sz" + i, "" + sz[i])), 1, 10);
                speed[i] = clamp(Integer.parseInt(p.getProperty("speed" + i, "" + speed[i])), 1, 10);
                alpha[i] = clamp(Integer.parseInt(p.getProperty("alpha" + i, "" + alpha[i])), 10, 100);
            }
            handX = clamp(Integer.parseInt(p.getProperty("handX", "0")), -10, 10);
            handY = clamp(Integer.parseInt(p.getProperty("handY", "0")), -10, 10);
        } catch (IOException | NumberFormatException ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (int i = 0; i < N; i++) {
            p.setProperty("on" + i, String.valueOf(on[i]));
            p.setProperty("mode" + i, String.valueOf(mode[i]));
            p.setProperty("color" + i, String.valueOf(color[i]));
        }
        for (int i = 0; i < 6; i++) {
            p.setProperty("hx" + i, "" + hx[i]);
            p.setProperty("hy" + i, "" + hy[i]);
            p.setProperty("hs" + i, "" + hs[i]);
        }
        for (int i = 0; i < N; i++) {
            p.setProperty("sz" + i, "" + sz[i]);
            p.setProperty("speed" + i, "" + speed[i]);
            p.setProperty("alpha" + i, "" + alpha[i]);
        }
        p.setProperty("handX", "" + handX);
        p.setProperty("handY", "" + handY);
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "dxvisuals");
        } catch (IOException ignored) {
        }
    }
}
