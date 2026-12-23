package dx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;

public final class Hud {
    public static final int[] W = {68, 82, 110, 56, 150, 140}, H = {14, 14, 14, 82, 14, 34};
    private static final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private static boolean wasL, wasR;
    private static int tint = 0xFFFFFFFF;
    private static PlayerEntity target;
    private static long targetTime;

    private static boolean click(MinecraftClient mc, int button, boolean was, ArrayDeque<Long> q) {
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), button) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (down && !was && mc.currentScreen == null) q.add(now);
        while (!q.isEmpty() && now - q.peek() > 1000) q.poll();
        return down;
    }

    static void render(DrawContext c, boolean edit) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || (!edit && mc.currentScreen instanceof EditScreen)) return;
        wasL = click(mc, 0, wasL, left);
        wasR = click(mc, 1, wasR, right);
        if (mc.targetedEntity instanceof PlayerEntity p) {
            target = p;
            targetTime = System.currentTimeMillis();
        }
        for (int i = 0; i < 6; i++) {
            if (!Config.on[i + 6]) continue;
            boolean showTarget = target != null && System.currentTimeMillis() - targetTime < 3000;
            if (i == 5 && !showTarget && !edit) continue;
            c.getMatrices().pushMatrix();
            c.getMatrices().translate((float) Config.hx[i], (float) Config.hy[i]);
            c.getMatrices().scale(Config.hs[i], Config.hs[i]);
            c.fill(0, 0, W[i], H[i], (Config.alpha[i + 6] * 255 / 100) << 24 | 0x101014);
            tint = Config.color(i + 6);
            switch (i) {
                case 0 -> text(c, mc, "FPS: " + mc.getCurrentFps(), 4, 3);
                case 1 -> {
                    var e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                    text(c, mc, "Ping: " + (e == null ? 0 : e.getLatency()) + " ms", 4, 3);
                }
                case 2 -> text(c, mc, "LPM " + left.size() + " | PPM " + right.size(), 4, 3);
                case 3 -> armor(c, mc);
                case 4 -> text(c, mc, mc.getCurrentServerEntry() == null ? "Singleplayer" : mc.getCurrentServerEntry().address, 4, 3);
                default -> {
                    PlayerEntity p = showTarget ? target : mc.player;
                    float hp = p.getHealth(), max = p.getMaxHealth();
                    text(c, mc, p.getName().getString(), 6, 5);
                    text(c, mc, String.format("HP %.1f / %.0f", hp, max), 6, 16);
                    c.fill(6, 27, 124, 31, 0xFF333333);
                    c.fill(6, 27, 6 + (int) (118 * Math.min(1f, hp / max)), 31, 0xFFE040D0);
                }
            }
            c.getMatrices().popMatrix();
        }
    }

    private static void armor(DrawContext c, MinecraftClient mc) {
        EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int n = 0; n < slots.length; n++) {
            ItemStack s = mc.player.getEquippedStack(slots[n]);
            if (s.isEmpty()) continue;
            c.drawItem(s, 2, 1 + n * 16);
            if (s.isDamageable()) {
                int left = s.getMaxDamage() - s.getDamage();
                text(c, mc, "" + left, 22, 5 + n * 16);
            }
        }
    }

    private static void text(DrawContext c, MinecraftClient mc, String s, int x, int y) {
        c.drawTextWithShadow(mc.textRenderer, Config.bold(s), x, y, tint);
    }
}
