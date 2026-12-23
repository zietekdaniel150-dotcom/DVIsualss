package dx.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int GOLD = 0xFFFFC83D;

    public MenuScreen() {
        super(Text.literal("dxvisuals"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 80;
        int y = height / 2 - 40;
        addDrawableChild(ButtonWidget.builder(styleText(), b -> {
            Config.style = (Config.style + 1) % Config.STYLES.length;
            b.setMessage(styleText());
        }).dimensions(x, y, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(colorText(), b -> {
            Config.color = (Config.color + 1) % Config.COLORS.length;
            b.setMessage(colorText());
        }).dimensions(x, y + 26, 160, 20).build());
        addDrawableChild(ButtonWidget.builder(sizeText(), b -> {
            Config.size = Config.size >= 10 ? 2 : Config.size + 1;
            b.setMessage(sizeText());
        }).dimensions(x, y + 52, 160, 20).build());
    }

    private Text styleText() { return Text.literal("Celownik: " + Config.STYLES[Config.style]); }
    private Text colorText() { return Text.literal("Kolor: " + Config.COLOR_NAMES[Config.color]); }
    private Text sizeText() { return Text.literal("Rozmiar: " + Config.size); }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0xF0000000);
        int x = width / 2 - 95, y = height / 2 - 60;
        c.fill(x, y, x + 190, y + 1, GOLD);
        c.fill(x, y + 114, x + 190, y + 115, GOLD);
        c.fill(x, y, x + 1, y + 115, GOLD);
        c.fill(x + 189, y, x + 190, y + 115, GOLD);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        String name = "dxvisuals";
        c.drawTextWithShadow(textRenderer, name, width - textRenderer.getWidth(name) - 8, 8, GOLD);
        c.drawTextWithShadow(textRenderer, "Podglad:", 8, 8, 0xFFFFFFFF);
        if (Config.style != 0) DxVisuals.drawCrosshair(c, 30, 34);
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
