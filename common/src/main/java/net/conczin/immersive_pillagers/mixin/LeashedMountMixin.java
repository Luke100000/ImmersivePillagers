package net.conczin.immersive_pillagers.mixin;

import net.conczin.immersive_pillagers.ImmersivePillagers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class LeashedMountMixin {
    @Inject(method = "setLeashedTo", at = @At("TAIL"))
    private void immersivePillagers$keepLeashedMounts(Entity leashHolder, boolean broadcastPacket, CallbackInfo ci) {
        if (leashHolder instanceof Player) {
            ((Entity) (Object) this).removeTag(ImmersivePillagers.HORDE_ENTITY_TAG);
        }
    }
}
