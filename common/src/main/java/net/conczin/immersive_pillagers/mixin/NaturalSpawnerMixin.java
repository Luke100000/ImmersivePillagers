package net.conczin.immersive_pillagers.mixin;

import net.conczin.immersive_pillagers.player.HordeRegionData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    @Inject(method = "isValidPositionForMob", at = @At("HEAD"), cancellable = true)
    private static void immersivePillagers$preventIllagersInLiberatedRegions(ServerLevel level, Mob mob, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (mob instanceof AbstractIllager && HordeRegionData.get(level).isLiberated(mob.blockPosition())) {
            cir.setReturnValue(false);
        }
    }
}
