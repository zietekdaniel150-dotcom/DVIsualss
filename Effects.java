package dx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public final class Effects {
    private static boolean gaveVision;
    private static double lastX, lastZ;
    private static int ticks;

    static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.isPaused()) return;
        ticks++;

        if (Config.on[Config.BRIGHT]) {
            if (!client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
                gaveVision = true;
            }
        } else if (gaveVision) {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }

        if (Config.on[Config.TIME]) {
            client.world.setTime(client.world.getTime(), Config.TIMES[Config.mode[Config.TIME]], false);
        }

        double px = client.player.getX(), py = client.player.getY(), pz = client.player.getZ();

        if (Config.on[Config.WEATHER]) {
            int m = Config.mode[Config.WEATHER];
            client.world.setRainGradient(m == 1 ? 1f : 0f);
            client.world.setThunderGradient(0f);
            if (m == 2) {
                for (int i = 0; i < 12; i++) {
                    add(client, ParticleTypes.SNOWFLAKE,
                        px + (Math.random() - 0.5) * 20, py + 2 + Math.random() * 6, pz + (Math.random() - 0.5) * 20);
                }
            }
        }

        boolean moved = Math.abs(px - lastX) + Math.abs(pz - lastZ) > 0.05;
        lastX = px;
        lastZ = pz;
        if (Config.on[Config.TRAIL] && moved) {
            int style = Config.mode[Config.TRAIL];
            ParticleEffect dust = new DustParticleEffect(Config.color(Config.TRAIL) & 0xFFFFFF, Config.sz[Config.TRAIL] * 0.2f);
            double yaw = Math.toRadians(client.player.getYaw());
            double wave = style == 0 ? Math.sin(ticks * 0.12 * Config.speed[Config.TRAIL]) * 0.35 : 0;
            double wx = px + Math.cos(yaw) * wave, wz = pz + Math.sin(yaw) * wave;
            if (style <= 1) {
                add(client, dust, wx, py + 0.15, wz);
                add(client, dust, wx, py + client.player.getHeight(), wz);
            } else if (style == 2) {
                add(client, ParticleTypes.END_ROD, px, py + 0.2, pz);
            } else if (style == 3) {
                add(client, ParticleTypes.FLAME, px, py + 0.1, pz);
            } else if (ticks % 5 == 0) {
                add(client, ParticleTypes.HEART, px, py + 0.5, pz);
            }
        }

        if (Config.on[Config.OUTLINE] && ticks % 4 == 0
                && client.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            outline(client, hit.getBlockPos());
        }
    }

    private static void outline(MinecraftClient client, BlockPos pos) {
        ParticleEffect dust = new DustParticleEffect(Config.color(Config.OUTLINE) & 0xFFFFFF, Config.sz[Config.OUTLINE] * 0.08f);
        for (int i = 0; i <= 4; i++) {
            double t = i / 4.0;
            for (int a = 0; a <= 1; a++) {
                for (int b = 0; b <= 1; b++) {
                    add(client, dust, pos.getX() + t, pos.getY() + a, pos.getZ() + b);
                    add(client, dust, pos.getX() + a, pos.getY() + t, pos.getZ() + b);
                    add(client, dust, pos.getX() + a, pos.getY() + b, pos.getZ() + t);
                }
            }
        }
    }

    private static void add(MinecraftClient client, ParticleEffect effect, double x, double y, double z) {
        client.particleManager.addParticle(effect, x, y, z, 0, 0, 0);
    }
}
