package dx.visuals;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;

public final class Combat {
    private static boolean wasOnGround = true;
    private static double ringX, ringY, ringZ;
    private static int ringAge = -1, markTicks;
    private static Entity marked;

    static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity) {
                MinecraftClient mc = MinecraftClient.getInstance();
                marked = entity;
                markTicks = 20;
                if (Config.on[Config.HITP]) burst(mc, entity, Config.HITP, 5 * Config.sz[Config.HITP]);
            }
            return ActionResult.PASS;
        });
    }

    public static void totem(Entity entity) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Config.on[Config.TOTEM] && entity != null) burst(mc, entity, Config.TOTEM, 25 * Config.sz[Config.TOTEM]);
    }

    private static void burst(MinecraftClient mc, Entity e, int feature, int count) {
        for (int i = 0; i < count; i++) {
            dot(mc, feature, 1f, e.getX() + (Math.random() - 0.5) * 1.2,
                e.getY() + Math.random() * e.getHeight(), e.getZ() + (Math.random() - 0.5) * 1.2);
        }
    }

    private static void dot(MinecraftClient mc, int feature, float scale, double x, double y, double z) {
        mc.particleManager.addParticle(new DustParticleEffect(Config.color(feature) & 0xFFFFFF, scale), x, y, z, 0, 0, 0);
    }

    static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.isPaused()) return;
        double px = mc.player.getX(), py = mc.player.getY(), pz = mc.player.getZ();

        boolean ground = mc.player.isOnGround();
        if (Config.on[Config.JUMP] && wasOnGround && !ground && mc.player.getVelocity().y > 0) {
            ringX = px;
            ringY = Math.floor(py * 16) / 16 + 0.05;
            ringZ = pz;
            ringAge = 0;
        }
        wasOnGround = ground;
        if (ringAge >= 0) {
            double r = 0.3 + ringAge * 0.02 * Config.speed[Config.JUMP];
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI / 16;
                dot(mc, Config.JUMP, Config.sz[Config.JUMP] * 0.15f, ringX + Math.cos(a) * r, ringY, ringZ + Math.sin(a) * r);
            }
            if (++ringAge > 8) ringAge = -1;
        }

        if (Config.on[Config.HAT] && !mc.options.getPerspective().isFirstPerson()) {
            double top = py + mc.player.getHeight() + 0.35;
            double radius = 0.12 * Config.sz[Config.HAT];
            for (int ring = 0; ring < 4; ring++) {
                double r = radius * (1 - ring / 4.0);
                for (int i = 0; i < 16; i++) {
                    double a = i * Math.PI / 8;
                    dot(mc, Config.HAT, 0.3f, px + Math.cos(a) * r, top + ring * 0.08, pz + Math.sin(a) * r);
                }
            }
        }

        if (markTicks > 0 && marked != null && marked.isAlive()) {
            markTicks--;
            if (Config.on[Config.MARK] && markTicks % 3 == 0) {
                Vec3d dir = mc.player.getEyePos().subtract(marked.getEyePos()).normalize();
                Vec3d side = new Vec3d(-dir.z, 0, dir.x).normalize();
                Vec3d mid = new Vec3d(marked.getX(), marked.getY() + marked.getHeight() * 0.65, marked.getZ()).add(dir.multiply(0.45));
                double h = 0.06 * Config.sz[Config.MARK];
                for (int i = -3; i <= 3; i++) {
                    double t = h * i / 3;
                    square(mc, mid, side, t, h);
                    square(mc, mid, side, t, -h);
                    square(mc, mid, side, h, t);
                    square(mc, mid, side, -h, t);
                }
            }
        }
    }

    private static void square(MinecraftClient mc, Vec3d mid, Vec3d side, double across, double up) {
        dot(mc, Config.MARK, 0.35f, mid.x + side.x * across, mid.y + up, mid.z + side.z * across);
    }
}
