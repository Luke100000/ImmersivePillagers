package net.conczin.immersive_pillagers.player;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.conczin.immersive_pillagers.ImmersivePillagers;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public final class HordeRegionData extends SavedData {
    public static final int SPAWN_REGION_SIZE = 256;
    private static final int LIBERATION_RADIUS = 128;

    private static final String DATA_NAME = ImmersivePillagers.MOD_ID + "_horde_regions";

    private static final Codec<LongSet> LONG_SET_CODEC = Codec.LONG.listOf().xmap(LongOpenHashSet::new, ArrayList::new);
    private static final Codec<HordeRegionData> CODEC = LONG_SET_CODEC.optionalFieldOf("liberated_regions", new LongOpenHashSet())
            .xmap(HordeRegionData::new, HordeRegionData::liberatedRegions)
            .codec();

    private final LongSet liberatedRegions;

    public HordeRegionData() {
        this(new LongOpenHashSet());
    }

    private HordeRegionData(LongSet liberatedRegions) {
        this.liberatedRegions = new LongOpenHashSet(liberatedRegions);
    }

    public static HordeRegionData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(HordeRegionData::new, HordeRegionData::load, DataFixTypes.SAVED_DATA_MAP_DATA),
                DATA_NAME
        );
    }

    public static HordeRegionData load(CompoundTag tag, HolderLookup.Provider provider) {
        return CODEC.parse(NbtOps.INSTANCE, tag)
                .resultOrPartial(error -> ImmersivePillagers.LOGGER.warn("Could not load horde region data: {}", error))
                .orElseGet(HordeRegionData::new);
    }

    public static long spawnRegionKey(BlockPos position) {
        return ChunkPos.asLong(Math.floorDiv(position.getX(), SPAWN_REGION_SIZE), Math.floorDiv(position.getZ(), SPAWN_REGION_SIZE));
    }

    // Liberates every region touched by the circle around the position
    public void liberate(BlockPos position) {
        int minX = Math.floorDiv(position.getX() - LIBERATION_RADIUS, SPAWN_REGION_SIZE);
        int maxX = Math.floorDiv(position.getX() + LIBERATION_RADIUS, SPAWN_REGION_SIZE);
        int minZ = Math.floorDiv(position.getZ() - LIBERATION_RADIUS, SPAWN_REGION_SIZE);
        int maxZ = Math.floorDiv(position.getZ() + LIBERATION_RADIUS, SPAWN_REGION_SIZE);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int dx = position.getX() - Mth.clamp(position.getX(), x * SPAWN_REGION_SIZE, (x + 1) * SPAWN_REGION_SIZE - 1);
                int dz = position.getZ() - Mth.clamp(position.getZ(), z * SPAWN_REGION_SIZE, (z + 1) * SPAWN_REGION_SIZE - 1);
                if (dx * dx + dz * dz <= LIBERATION_RADIUS * LIBERATION_RADIUS && liberatedRegions.add(ChunkPos.asLong(x, z))) {
                    setDirty();
                }
            }
        }
    }

    public boolean isLiberated(BlockPos position) {
        return liberatedRegions.contains(spawnRegionKey(position));
    }

    public LongSet liberatedRegions() {
        return new LongOpenHashSet(liberatedRegions);
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CODEC.encodeStart(NbtOps.INSTANCE, this)
                .resultOrPartial(error -> ImmersivePillagers.LOGGER.warn("Could not save horde region data: {}", error))
                .filter(CompoundTag.class::isInstance)
                .map(CompoundTag.class::cast)
                .ifPresent(tag::merge);
        return tag;
    }
}
