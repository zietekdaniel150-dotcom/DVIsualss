package dx.visuals.mixin;

import dx.visuals.Combat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class TotemMixin {
    @Inject(method = "onEntityStatus", at = @At("TAIL"))
    private void dx$totem(EntityStatusS2CPacket packet, CallbackInfo ci) {
        var world = MinecraftClient.getInstance().world;
        if (world != null && packet.getStatus() == EntityStatuses.USE_TOTEM_OF_UNDYING) {
            Combat.totem(packet.getEntity(world));
        }
    }
}
