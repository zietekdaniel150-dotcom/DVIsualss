package dx.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class EditScreen extends Screen {
    private int drag = -1;
    private double dx, dy;

    public EditScreen() {
        super(Text.literal("edit"));
    }

    private int at(double x, double y) {
        for (int i = 0; i < 6; i++) {
            if (Config.on[i + 6] && x >= Config.hx[i] && y >= Config.hy[i]
                    && x < Config.hx[i] + Hud.W[i] * Config.hs[i] && y < Config.hy[i] + Hud.H[i] * Config.hs[i]) return i;
        }
        return -1;
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        Hud.render(c, true);
        c.drawCenteredTextWithShadow(textRenderer, "Przeciagnij myszka, rozmiar: kolko myszy, ESC: koniec", width / 2, height - 60, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        drag = at(click.x(), click.y());
        if (drag >= 0) {
            dx = click.x() - Config.hx[drag];
            dy = click.y() - Config.hy[drag];
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (drag >= 0) {
            Config.hx[drag] = Math.max(0, Math.min(width - 10, (int) (click.x() - dx)));
            Config.hy[drag] = Math.max(0, Math.min(height - 10, (int) (click.y() - dy)));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        drag = -1;
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        int i = at(x, y);
        if (i >= 0) Config.hs[i] = Math.max(0.5f, Math.min(2.5f, Config.hs[i] + (float) vertical * 0.1f));
        return true;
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
