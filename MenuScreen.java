package dx.visuals;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.of("dxvisuals", "logo.png");
    private static final int WHITE = 0xFFFFFFFF, W = 100, H = 56, GAP = 6, GOLD = 0xFFFFC83D;
    private static final String[] CATS = {"Walka i postac", "Swiat", "HUD"};
    private static final int[][] IN_CAT = {{3, 12, 13, 14, 15, 16, 17}, {0, 1, 4, 5}, {2, 6, 7, 8, 9, 10, 11}};
    private static int cat = 0;
    private int panel = -1;
    private TextFieldWidget search;
    private String query = "";
    private int list = -1, listX, listY;

    public MenuScreen() {
        super(Text.literal("DVisuals"));
    }

    private int left() { return width / 2 - (90 + 3 * W + 2 * GAP) / 2; }
    private int top() { return height / 2 - (3 * H + 2 * GAP) / 2 + 10; }

    @Override
    protected void init() {
        search = new TextFieldWidget(textRenderer, left() + 185, top() - 22, 88, 16, Text.literal("Szukaj"));
        search.setPlaceholder(Text.literal("Szukaj..."));
        search.setText(query);
        search.setChangedListener(s -> { query = s; list = -1; panel = -1; });
        addDrawableChild(search);
    }

    private List<Integer> shown() {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < Config.N; i++) {
            if (!query.isEmpty() && Config.TITLES[i].toLowerCase().contains(query.toLowerCase())) out.add(i);
        }
        if (query.isEmpty()) for (int i : IN_CAT[cat]) out.add(i);
        return out;
    }

    private static void round(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 3, y, x + w - 3, y + 1, color);
        c.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        c.fill(x, y + 3, x + w, y + h - 3, color);
        c.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        c.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    private void button(DrawContext c, int x, int y, int w, String s) {
        round(c, x, y, w, 14, 0xFF3A3A42);
        round(c, x + 1, y + 1, w - 2, 12, 0xFF1E1E24);
        c.drawText(textRenderer, Config.bold(s), x + (w - textRenderer.getWidth(Config.bold(s))) / 2, y + 3, WHITE, false);
    }

    private int cardX(int n) { return left() + 90 + (n % 3) * (W + GAP); }
    private int cardY(int n) { return top() + (n / 3) * (H + GAP); }

    private static boolean hud(int i) { return i >= Config.FPS && i <= Config.PLAYER; }

    private static boolean modes(int i) {
        return i == Config.CROSS || i == Config.TRAIL || i == Config.WEATHER || i == Config.TIME || i == Config.HAND;
    }

    private static List<String> rows(int i) {
        if (i == Config.HAND) return List.of("Rozmiar", "Poz. X", "Poz. Y", "Szybkosc");
        List<String> r = new ArrayList<>();
        if (i == Config.OUTLINE || i == Config.CROSS || i == Config.TRAIL || i >= Config.FPS) {
            r.add("Kolor");
            r.add("Rozmiar");
            if (i == Config.CROSS || hud(i)) r.add("Krycie");
            if (i == Config.TRAIL || i == Config.JUMP || Config.color[i] >= Config.COLORS.length) r.add("Szybkosc");
        }
        return r;
    }

    private static String value(int i, String row) {
        return switch (row) {
            case "Kolor" -> Config.COLOR_NAMES[Config.color[i]];
            case "Rozmiar" -> hud(i) ? Math.round(Config.hs[i - 6] * 100) + "%" : "" + Config.sz[i];
            case "Krycie" -> Config.alpha[i] + "%";
            case "Poz. X" -> "" + Config.handX;
            case "Poz. Y" -> "" + Config.handY;
            default -> "" + Config.speed[i];
        };
    }

    private static void change(int i, String row, int d) {
        switch (row) {
            case "Kolor" -> Config.color[i] = Math.floorMod(Config.color[i] + d, Config.COLOR_NAMES.length);
            case "Rozmiar" -> {
                if (hud(i)) Config.hs[i - 6] = Math.max(0.5f, Math.min(2.5f, Config.hs[i - 6] + d * 0.1f));
                else Config.sz[i] = Config.clamp(Config.sz[i] + d, 1, 10);
            }
            case "Krycie" -> Config.alpha[i] = Config.clamp(Config.alpha[i] + d * 10, 10, 100);
            case "Poz. X" -> Config.handX = Config.clamp(Config.handX + d, -10, 10);
            case "Poz. Y" -> Config.handY = Config.clamp(Config.handY + d, -10, 10);
            default -> Config.speed[i] = Config.clamp(Config.speed[i] + d, 1, 10);
        }
    }

    private int panelX() { return width / 2 - 90; }
    private int panelY() { return height / 2 - 55; }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x90000000);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        int l = left(), t = top();
        int winW = 90 + 3 * W + 2 * GAP + 16, winH = 3 * H + 2 * GAP + 40;
        round(c, l - 9, t - 31, winW + 2, winH + 2, 0xFF33333B);
        round(c, l - 8, t - 30, winW, winH, 0xFA141418);
        c.fill(l - 8, t - 3, l - 8 + winW, t - 2, 0xFF2A2A31);
        c.fill(l + 85, t - 2, l + 86, t - 30 + winH, 0xFF2A2A31);
        c.drawTextWithShadow(textRenderer, Config.bold(query.isEmpty() ? CATS[cat] : "Szukaj"), l + 92, t - 13, GOLD);
        c.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, l, t - 24, 0, 0, 20, 20, 20, 20);
        c.drawTextWithShadow(textRenderer, Config.bold("DVisuals"), width - textRenderer.getWidth(Config.bold("DVisuals")) - 8, 8, GOLD);
        button(c, l + 280, t - 21, 40, "Edit");
        button(c, l + 326, t - 21, 18, "X");
        for (int k = 0; k < CATS.length; k++) {
            boolean sel = k == cat && query.isEmpty();
            if (sel) {
                round(c, l + 26, t + k * 22, 32, 20, GOLD);
                round(c, l + 27, t + k * 22 + 1, 30, 18, 0xFF2A2418);
            }
            c.drawItem(new ItemStack(k == 0 ? Items.DIAMOND_SWORD : k == 1 ? Items.GRASS_BLOCK : Items.PAINTING), l + 34, t + k * 22 + 2);
        }
        List<Integer> ids = shown();
        for (int n = 0; n < ids.size(); n++) {
            int i = ids.get(n), x = cardX(n), y = cardY(n);
            boolean on = Config.on[i];
            round(c, x, y, W, H, on ? GOLD : 0xFF2E2E36);
            round(c, x + 1, y + 1, W - 2, H - 2, 0xFF1A1A20);
            c.drawTextWithShadow(textRenderer, Config.bold(Config.TITLES[i]), x + 6, y + 8, on ? GOLD : WHITE);
            round(c, x + W - 22, y + 22, 16, 9, on ? GOLD : 0xFF555555);
            round(c, x + W - (on ? 13 : 21), y + 23, 7, 7, WHITE);
            if (modes(i)) button(c, x + 6, y + 36, 56, Config.MODES[i][Config.mode[i]]);
            if (!rows(i).isEmpty()) button(c, x + W - 26, y + 36, 20, "...");
        }
        super.render(c, mouseX, mouseY, delta);
        if (panel >= 0) {
            c.createNewRootLayer();
            List<String> r = rows(panel);
            int x = panelX(), y = panelY();
            round(c, x - 1, y - 1, 182, 28 + r.size() * 20, GOLD);
            round(c, x, y, 180, 26 + r.size() * 20, 0xFF151518);
            c.drawTextWithShadow(textRenderer, Config.bold(Config.TITLES[panel]), x + 8, y + 8, GOLD);
            button(c, x + 160, y + 5, 14, "X");
            for (int k = 0; k < r.size(); k++) {
                int ry = y + 24 + k * 20;
                c.drawTextWithShadow(textRenderer, Config.bold(r.get(k)), x + 8, ry + 3, WHITE);
                button(c, x + 70, ry, 14, "<");
                c.drawTextWithShadow(textRenderer, Config.bold(value(panel, r.get(k))), x + 90, ry + 3, r.get(k).equals("Kolor") ? Config.color(panel) : WHITE);
                button(c, x + 156, ry, 14, ">");
            }
        }
        if (list >= 0) {
            c.createNewRootLayer();
            String[] items = Config.MODES[list];
            round(c, listX, listY, 74, items.length * 13 + 4, 0xFF151518);
            for (int k = 0; k < items.length; k++) {
                int sel = Config.mode[list];
                c.drawTextWithShadow(textRenderer, Config.bold(items[k]), listX + 6, listY + 5 + k * 13, k == sel ? 0xFFFFC83D : WHITE);
            }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int mx = (int) click.x(), my = (int) click.y(), l = left(), t = top();
        if (panel >= 0) {
            int x = panelX(), y = panelY();
            List<String> r = rows(panel);
            int k = (my - y - 24) / 20;
            if (my >= y + 24 && k < r.size() && mx >= x + 70 && mx < x + 84) change(panel, r.get(k), -1);
            else if (my >= y + 24 && k < r.size() && mx >= x + 156 && mx < x + 170) change(panel, r.get(k), 1);
            else if ((mx >= x + 160 && my < y + 20 && my >= y) || mx < x || mx > x + 180 || my < y || my > y + 26 + r.size() * 20) panel = -1;
            return true;
        }
        if (list >= 0) {
            int k = (my - listY - 2) / 13;
            if (mx >= listX && mx < listX + 74 && my >= listY + 2 && k < Config.MODES[list].length) Config.mode[list] = k;
            list = -1;
            return true;
        }
        if (my >= t - 21 && my < t - 7) {
            if (mx >= l + 280 && mx < l + 320) { client.setScreen(new EditScreen()); return true; }
            if (mx >= l + 326 && mx < l + 344) { close(); return true; }
        }
        for (int k = 0; k < CATS.length; k++) {
            if (mx >= l && mx < l + 84 && my >= t + k * 22 && my < t + k * 22 + 18) {
                cat = k;
                search.setText("");
                return true;
            }
        }
        List<Integer> ids = shown();
        for (int n = 0; n < ids.size(); n++) {
            int i = ids.get(n), x = cardX(n), y = cardY(n);
            if (mx < x || mx >= x + W || my < y || my >= y + H) continue;
            if (my < y + 34) Config.on[i] = !Config.on[i];
            else if (modes(i) && mx < x + 64) {
                list = i;
                listX = x + 6;
                listY = Math.max(0, Math.min(y + 52, height - Config.MODES[i].length * 13 - 6));
            } else if (!rows(i).isEmpty() && mx >= x + W - 26) panel = i;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (DxVisuals.menuKey.matchesKey(input)) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        Config.save();
    }
}
