package dx.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class DxVisuals implements ClientModInitializer {
    private boolean wasDown;

    @Override
    public void onInitializeClient() {
        Config.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
            if (down && !wasDown) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
                else if (client.currentScreen instanceof MenuScreen) client.setScreen(null);
            }
            wasDown = down;
        });

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (context, tickCounter) -> {
            var client = net.minecraft.client.MinecraftClient.getInstance();
            if (Config.style == 0) {
                original.render(context, tickCounter);
            } else if (client.options.getPerspective().isFirstPerson()) {
                drawCrosshair(context, context.getScaledWindowWidth() / 2, context.getScaledWindowHeight() / 2);
            }
        });
    }

    static void drawCrosshair(DrawContext c, int x, int y) {
        int color = Config.COLORS[Config.color];
        int s = Config.size;
        switch (Config.style) {
            case 2 -> c.fill(x - s / 2, y - s / 2, x - s / 2 + s, y - s / 2 + s, color);
            case 3 -> {
                c.fill(x - s, y - s, x + s + 1, y - s + 1, color);
                c.fill(x - s, y + s, x + s + 1, y + s + 1, color);
                c.fill(x - s, y - s, x - s + 1, y + s + 1, color);
                c.fill(x + s, y - s, x + s + 1, y + s + 1, color);
            }
            default -> {
                c.fill(x - s, y, x + s + 1, y + 1, color);
                c.fill(x, y - s, x + 1, y + s + 1, color);
            }
        }
    }
}
