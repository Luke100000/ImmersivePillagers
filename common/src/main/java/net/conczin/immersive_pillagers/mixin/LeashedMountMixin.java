package net.conczin.immersive_pillagers.mixin;

import net.conczin.immersive_pillagers.ImmersivePillagers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Leashable.class)
public interface LeashedMountMixin {
    @Inject(method = "setLeashedTo(Lnet/minecraft/world/entity/Entity;Z)V", at = @At("TAIL"))
    private void immersivePillagers$keepLeashedMounts(Entity leashHolder, boolean broadcastPacket, CallbackInfo ci) {
        if (leashHolder instanceof Player) {
            ((Entity) this).removeTag(ImmersivePillagers.HORDE_ENTITY_TAG);
        }
    }
}
