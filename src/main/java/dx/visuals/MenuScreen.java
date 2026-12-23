package dx.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int GOLD = 0xFFFFC83D, WHITE = 0xFFFFFFFF, GRAY = 0xFF999999;
    private static final int W = 124, H = 76, GAP = 6;

    public MenuScreen() {
        super(Text.literal("dxvisuals"));
    }

    private int cardX(int i) { return width / 2 - (3 * W + 2 * GAP) / 2 + (i % 3) * (W + GAP); }
    private int cardY(int i) { return height / 2 - (2 * H + GAP) / 2 + (i / 3) * (H + GAP); }

    private static void round(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 3, y, x + w - 3, y + 1, color);
        c.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        c.fill(x, y + 3, x + w, y + h - 3, color);
        c.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        c.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0xB0000000);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawTextWithShadow(textRenderer, "dxvisuals", cardX(0), cardY(0) - 14, GOLD);
        for (int i = 0; i < 6; i++) {
            int x = cardX(i), y = cardY(i);
            boolean on = Config.on[i];
            round(c, x, y, W, H, on ? GOLD : 0xFF444444);
            round(c, x + 1, y + 1, W - 2, H - 2, 0xF0141414);
            c.drawTextWithShadow(textRenderer, Config.TITLES[i], x + 8, y + 9, on ? GOLD : WHITE);
            round(c, x + W - 28, y + 7, 20, 11, on ? GOLD : 0xFF555555);
            round(c, x + W - (on ? 18 : 27), y + 8, 9, 9, WHITE);
            pill(c, x + 8, y + 28, Config.MODES[i][Config.mode[i]]);
            if (i == Config.OUTLINE || i == Config.CROSS || i == Config.TRAIL) {
                pill(c, x + 8, y + 48, Config.COLOR_NAMES[Config.color[i]]);
                c.fill(x + W - 20, y + 52, x + W - 10, y + 62, Config.COLORS[Config.color[i]]);
            }
            if (i == Config.CROSS) c.drawTextWithShadow(textRenderer, "Rozm. " + Config.size, x + 82, y + 32, GRAY);
        }
    }

    private void pill(DrawContext c, int x, int y, String text) {
        round(c, x, y, 68, 15, WHITE);
        c.drawText(textRenderer, text, x + 34 - textRenderer.getWidth(text) / 2, y + 4, 0xFF111111, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        for (int i = 0; i < 6; i++) {
            int x = cardX(i), y = cardY(i);
            if (mx < x || mx >= x + W || my < y || my >= y + H) continue;
            if (my < y + 24) {
                Config.on[i] = !Config.on[i];
            } else if (my < y + 46) {
                if (i == Config.CROSS && mx >= x + 78) Config.size = Config.size >= 10 ? 2 : Config.size + 1;
                else Config.mode[i] = (Config.mode[i] + 1) % Config.MODES[i].length;
            } else if (i == Config.OUTLINE || i == Config.CROSS || i == Config.TRAIL) {
                Config.color[i] = (Config.color[i] + 1) % Config.COLORS.length;
            }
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
