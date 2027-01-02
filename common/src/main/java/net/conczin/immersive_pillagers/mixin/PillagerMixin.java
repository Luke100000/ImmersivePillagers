package net.conczin.immersive_pillagers.mixin;

import net.conczin.immersive_pillagers.access.PillagerRangeAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Pillager.class)
public abstract class PillagerMixin extends AbstractIllager implements PillagerRangeAccessor {
    protected PillagerMixin(EntityType<? extends AbstractIllager> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void immersivePillagers$setCrossbowAttackRange(float range) {
        // The vanilla goal has to go, it wins over a second one of the same priority
        this.goalSelector.removeAllGoals(goal -> goal instanceof RangedCrossbowAttackGoal);
        this.goalSelector.addGoal(3, new RangedCrossbowAttackGoal<>((Pillager) (Object) this, 1.0, range));
    }
}
