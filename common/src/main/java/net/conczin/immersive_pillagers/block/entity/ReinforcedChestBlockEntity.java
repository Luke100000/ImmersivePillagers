package net.conczin.immersive_pillagers.block.entity;

import net.conczin.immersive_pillagers.ImmersivePillagersBlockEntities;
import net.conczin.immersive_pillagers.block.ReinforcedChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ReinforcedChestBlockEntity extends ChestBlockEntity {
    public ReinforcedChestBlockEntity(BlockPos pos, BlockState state) {
        super(ImmersivePillagersBlockEntities.REINFORCED_CHEST, pos, state);
    }

    // Hides the content from hoppers and pipes, Forge ones do not ask canTakeItem
    @Override
    public ItemStack getItem(int slot) {
        return isKeyLocked() ? ItemStack.EMPTY : super.getItem(slot);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !isKeyLocked();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        // A locked chest hides its content, unlock it so it still spills when destroyed
        if (isKeyLocked()) {
            setBlockState(state.setValue(ReinforcedChestBlock.LOCKED, false));
        }
        super.preRemoveSideEffects(pos, state);
    }

    private boolean isKeyLocked() {
        return getBlockState().getValue(ReinforcedChestBlock.LOCKED);
    }

    @Override
    protected void signalOpenCount(Level level, BlockPos pos, BlockState state, int oldOpenCount, int openCount) {
        super.signalOpenCount(level, pos, state, oldOpenCount, openCount);
        if (oldOpenCount != openCount) {
            level.updateNeighborsAt(pos, state.getBlock());
            level.updateNeighborsAt(pos.below(), state.getBlock());
        }
    }
}
