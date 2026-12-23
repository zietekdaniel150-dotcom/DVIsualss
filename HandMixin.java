package dx.visuals.mixin;

import dx.visuals.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void dx$before(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swing,
            ItemStack item, float equip, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.push();
        if (!Config.on[Config.HAND]) return;
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1f : -1f;
        float scale = Config.sz[Config.HAND] * 0.2f;
        matrices.translate(side * (0.56f + Config.handX * 0.05f), -0.52f + Config.handY * 0.05f, -0.72f);
        matrices.scale(scale, scale, scale);
        if (Config.mode[Config.HAND] == 1) {
            float angle = System.currentTimeMillis() * Config.speed[Config.HAND] / 40 % 360;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angle));
        }
        matrices.translate(side * -0.56f, 0.52f, 0.72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void dx$after(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swing,
            ItemStack item, float equip, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
