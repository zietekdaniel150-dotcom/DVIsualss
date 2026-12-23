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
        Combat.register();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.dxvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL,
            KeyBinding.Category.create(Identifier.of("dxvisuals", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
            }
            Effects.tick(client);
            Combat.tick(client);
        });

        HudElementRegistry.addLast(Identifier.of("dxvisuals", "hud"), (context, tickCounter) -> Hud.render(context, false));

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
        int color = Config.argb(Config.CROSS);
        int s = Config.sz[Config.CROSS] + 1;
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        int t = mc.targetedEntity != null ? 3 : 1;
        int h = t / 2;
        switch (Config.mode[Config.CROSS]) {
            case 1 -> c.fill(x - s / 2 - h, y - s / 2 - h, x - s / 2 + s + h, y - s / 2 + s + h, color);
            case 2 -> {
                c.fill(x - s, y - s, x + s + 1, y - s + t, color);
                c.fill(x - s, y + s + 1 - t, x + s + 1, y + s + 1, color);
                c.fill(x - s, y - s, x - s + t, y + s + 1, color);
                c.fill(x + s + 1 - t, y - s, x + s + 1, y + s + 1, color);
            }
            case 3 -> {
                for (int i = -s; i <= s; i++) {
                    c.fill(x + i - h, y + i, x + i - h + t, y + i + 1, color);
                    c.fill(x + i - h, y - i, x + i - h + t, y - i + 1, color);
                }
            }
            default -> {
                c.fill(x - s, y - h, x + s + 1, y - h + t, color);
                c.fill(x - h, y - s, x - h + t, y + s + 1, color);
            }
        }
    }
}
