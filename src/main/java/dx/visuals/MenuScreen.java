package dx.visuals;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.of("dxvisuals", "logo.png");
    private static final int WHITE = 0xFFFFFFFF, W = 100, H = 56, GAP = 6;
    private TextFieldWidget search;
    private String query = "";
    private int list = -1, listX, listY;
    private boolean colorList;

    public MenuScreen() {
        super(Text.literal("dxvisuals"));
    }

    private int left() { return width / 2 - (4 * W + 3 * GAP) / 2; }
    private int top() { return height / 2 - (3 * H + 2 * GAP) / 2 + 10; }

    @Override
    protected void init() {
        search = new TextFieldWidget(textRenderer, left() + 190, top() - 22, 150, 16, Text.literal("Szukaj"));
        search.setPlaceholder(Text.literal("Szukaj..."));
        search.setText(query);
        search.setChangedListener(s -> { query = s; list = -1; });
        addDrawableChild(search);
    }

    private List<Integer> shown() {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < Config.N; i++) {
            if (Config.TITLES[i].toLowerCase().contains(query.toLowerCase())) out.add(i);
        }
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
        round(c, x, y, w, 14, WHITE);
        c.drawText(textRenderer, Config.bold(s), x + (w - textRenderer.getWidth(Config.bold(s))) / 2, y + 3, 0xFF111111, false);
    }

    private static boolean colored(int i) {
        return i == Config.OUTLINE || i == Config.CROSS || i == Config.TRAIL;
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x90000000);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int l = left(), t = top();
        c.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, l, t - 24, 0, 0, 20, 20, 20, 20);
        c.drawTextWithShadow(textRenderer, Config.bold("DXVISUALS"), l + 24, t - 18, WHITE);
        button(c, l + 346, t - 21, 40, "Edit");
        button(c, l + 392, t - 21, 18, "X");
        List<Integer> ids = shown();
        for (int n = 0; n < ids.size(); n++) {
            int i = ids.get(n), x = l + (n % 4) * (W + GAP), y = t + (n / 4) * (H + GAP);
            boolean on = Config.on[i];
            round(c, x, y, W, H, 0x60FFFFFF);
            round(c, x + 1, y + 1, W - 2, H - 2, 0xD0202024);
            c.drawTextWithShadow(textRenderer, Config.bold(Config.TITLES[i]), x + 6, y + 8, WHITE);
            round(c, x + W - 22, y + 24, 16, 9, on ? 0xFFDDDDDD : 0xFF555555);
            round(c, x + W - (on ? 13 : 21), y + 25, 7, 7, on ? 0xFF222222 : WHITE);
            if (i < 6) button(c, x + 6, y + 36, 56, Config.MODES[i][Config.mode[i]]);
            if (colored(i)) round(c, x + 68, y + 36, 14, 14, Config.color(i));
            if (i == Config.CROSS) button(c, x + 84, y + 36, 12, "" + Config.size);
        }
        if (list >= 0) {
            c.createNewRootLayer();
            String[] items = colorList ? Config.COLOR_NAMES : Config.MODES[list];
            round(c, listX, listY, 74, items.length * 13 + 4, 0xFF151518);
            for (int k = 0; k < items.length; k++) {
                int sel = colorList ? Config.color[list] : Config.mode[list];
                c.drawTextWithShadow(textRenderer, Config.bold(items[k]), listX + 6, listY + 5 + k * 13, k == sel ? 0xFFFFC83D : WHITE);
            }
        }
    }

    private void open(int i, boolean colors, int x, int y) {
        list = i;
        colorList = colors;
        int rows = colors ? Config.COLOR_NAMES.length : Config.MODES[i].length;
        listX = Math.min(x, width - 76);
        listY = Math.max(0, Math.min(y, height - rows * 13 - 6));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int mx = (int) click.x(), my = (int) click.y(), l = left(), t = top();
        if (list >= 0) {
            int rows = colorList ? Config.COLOR_NAMES.length : Config.MODES[list].length;
            int k = (my - listY - 2) / 13;
            if (mx >= listX && mx < listX + 74 && my >= listY + 2 && k < rows) {
                if (colorList) Config.color[list] = k;
                else Config.mode[list] = k;
            }
            list = -1;
            return true;
        }
        if (my >= t - 21 && my < t - 7) {
            if (mx >= l + 346 && mx < l + 386) { client.setScreen(new EditScreen()); return true; }
            if (mx >= l + 392 && mx < l + 410) { close(); return true; }
        }
        List<Integer> ids = shown();
        for (int n = 0; n < ids.size(); n++) {
            int i = ids.get(n), x = l + (n % 4) * (W + GAP), y = t + (n / 4) * (H + GAP);
            if (mx < x || mx >= x + W || my < y || my >= y + H) continue;
            if (my < y + 34) Config.on[i] = !Config.on[i];
            else if (i < 6 && mx < x + 64) open(i, false, x + 6, y + 52);
            else if (colored(i) && mx >= x + 68 && mx < x + 82) open(i, true, x + 40, y + 52);
            else if (i == Config.CROSS && mx >= x + 84) Config.size = Config.size >= 10 ? 2 : Config.size + 1;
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
