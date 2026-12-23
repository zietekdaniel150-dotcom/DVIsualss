package dx.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class DxVisuals implements ClientModInitializer {
    static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.dxvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL,
            KeyBinding.Category.create(Identifier.of("dxvisuals", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
            }
            Effects.tick(client);
        });

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (context, tickCounter) -> {
            var client = net.minecraft.client.MinecraftClient.getInstance();
            if (!Config.on[Config.CROSS]) {
                original.render(context, tickCounter);
            } else if (client.options.getPerspective().isFirstPerson()) {
                drawCrosshair(context, context.getScaledWindowWidth() / 2, context.getScaledWindowHeight() / 2);
            }
        });
    }

    static void drawCrosshair(DrawContext c, int x, int y) {
        int color = Config.COLORS[Config.color[Config.CROSS]];
        int s = Config.size;
        switch (Config.mode[Config.CROSS]) {
            case 1 -> c.fill(x - s / 2, y - s / 2, x - s / 2 + s, y - s / 2 + s, color);
            case 2 -> {
                c.fill(x - s, y - s, x + s + 1, y - s + 1, color);
                c.fill(x - s, y + s, x + s + 1, y + s + 1, color);
                c.fill(x - s, y - s, x - s + 1, y + s + 1, color);
                c.fill(x + s, y - s, x + s + 1, y + s + 1, color);
            }
            case 3 -> {
                for (int i = -s; i <= s; i++) {
                    c.fill(x + i, y + i, x + i + 1, y + i + 1, color);
                    c.fill(x + i, y - i, x + i + 1, y - i + 1, color);
                }
            }
            default -> {
                c.fill(x - s, y, x + s + 1, y + 1, color);
                c.fill(x, y - s, x + 1, y + s + 1, color);
            }
        }
    }
}
