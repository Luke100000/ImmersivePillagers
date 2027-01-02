package net.conczin.immersive_pillagers.hordes;

import net.conczin.immersive_pillagers.ImmersivePillagers;
import net.conczin.immersive_pillagers.ImmersivePillagersEntities;
import net.conczin.immersive_pillagers.compat.ImmersiveMelodiesCompat;
import net.conczin.immersive_pillagers.config.Config;
import net.conczin.immersive_pillagers.controllers.PillagerCombat;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HordeSpawnUtil {
    private static final int ATTEMPTS = 16;
    private static final int MIN_DISTANCE = 24;
    private static final int RANGE = 24;

    public static final double SINGLE_RIDER_GROUP_FACTOR = 0.5;
    public static final double TWO_RIDER_GROUP_FACTOR = 0.3;

    public static Optional<Vec3> findGroundSpawn(ServerLevel level, BlockPos origin, Entity entity) {
        for (int i = 0; i < ATTEMPTS; i++) {
            Vec3 offset = randomHorizontalOffset(level);
            int x = origin.getX() + (int) Math.round(offset.x);
            int z = origin.getZ() + (int) Math.round(offset.z);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            Vec3 pos = new Vec3(x + 0.5, y, z + 0.5);
            if (!level.getFluidState(new BlockPos(x, y - 1, z)).is(FluidTags.WATER) && canFit(level, entity, pos)) {
                return Optional.of(pos);
            }
        }
        return Optional.empty();
    }

    public static Optional<Vec3> findAirSpawn(ServerLevel level, BlockPos origin, Entity entity) {
        for (int i = 0; i < ATTEMPTS; i++) {
            Vec3 offset = randomHorizontalOffset(level);
            double x = origin.getX() + 0.5 + offset.x;
            double z = origin.getZ() + 0.5 + offset.z;
            double y = origin.getY() + 8.0 + level.getRandom().nextInt(12);
            Vec3 pos = new Vec3(x, y, z);
            if (canFit(level, entity, pos)) {
                return Optional.of(pos);
            }
        }
        return Optional.empty();
    }

    public static Optional<Vec3> findWaterSpawn(ServerLevel level, BlockPos origin) {
        for (int i = 0; i < ATTEMPTS; i++) {
            Vec3 offset = randomHorizontalOffset(level);
            int x = origin.getX() + (int) Math.round(offset.x);
            int z = origin.getZ() + (int) Math.round(offset.z);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (level.getFluidState(new BlockPos(x, y - 1, z)).is(FluidTags.WATER)) {
                return Optional.of(new Vec3(x + 0.5, y, z + 0.5));
            }
        }
        return Optional.empty();
    }

    public static void placeRandomly(ServerLevel level, Entity entity, Vec3 pos) {
        entity.setPos(pos);
        entity.setYRot(level.getRandom().nextFloat() * 360.0f);
    }

    public static List<Raider> addPillagerCrew(ServerLevel level, Entity vehicle, int seats, String hordeType, List<Entity> horde) {
        long pillagersBefore = horde.stream().filter(Pillager.class::isInstance).count();
        List<Raider> crew = new ArrayList<>();
        for (int i = 0; i < seats; i++) {
            Pillager pillager = EntityTypes.PILLAGER.create(level, EntitySpawnReason.EVENT);
            if (pillager == null) {
                continue;
            }

            addRaiderToVehicle(level, vehicle, pillager);
            PillagerCombat.setCrossbowAttackRange(pillager, 16.0f);

            // The second seat, or the second pillager of the horde for single seaters
            if ((i == 1 || pillagersBefore + i == 1) && level.getRandom().nextDouble() < Config.getInstance().instrumentChance) {
                ImmersiveMelodiesCompat.getInstrument(level).ifPresentOrElse(stack -> {
                    ImmersiveMelodiesCompat.playTrack(level, stack, hordeType);
                    pillager.setItemInHand(InteractionHand.MAIN_HAND, stack);
                }, () -> pillager.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CROSSBOW)));
            } else {
                pillager.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CROSSBOW));
            }
            crew.add(pillager);
        }
        return crew;
    }

    public static List<Raider> addUndeadCrew(ServerLevel level, Entity vehicle, int seats) {
        List<Raider> crew = new ArrayList<>();
        for (int i = 0; i < seats; i++) {
            Raider raider;
            float rand = level.getRandom().nextFloat();
            if (rand < 0.2f) {
                raider = ImmersivePillagersEntities.UNDEAD_EVOKER.get().create(level, EntitySpawnReason.EVENT);
            } else if (rand < 0.5f) {
                raider = ImmersivePillagersEntities.UNDEAD_VINDICATOR.get().create(level, EntitySpawnReason.EVENT);
            } else {
                raider = ImmersivePillagersEntities.UNDEAD_PILLAGER.get().create(level, EntitySpawnReason.EVENT);
            }

            if (raider == null) {
                continue;
            }

            addRaiderToVehicle(level, vehicle, raider);
            if (raider instanceof Pillager pillager) {
                PillagerCombat.setCrossbowAttackRange(pillager, 16.0f);
                pillager.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CROSSBOW));
            }
            if (raider instanceof Vindicator vindicator) {
                vindicator.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
            }
            crew.add(raider);
        }
        return crew;
    }

    public static List<Raider> spawnPillagerVehicleGroup(ServerLevel level, Entity vehicle, Vec3 spawnPos, int seats, @Nullable ServerPlayer target, String hordeType, List<Entity> horde) {
        placeRandomly(level, vehicle, spawnPos);
        markTransient(vehicle);
        level.addFreshEntity(vehicle);

        List<Raider> crew = addPillagerCrew(level, vehicle, seats, hordeType, horde);
        if (target != null) {
            crew.forEach(raider -> raider.setTarget(target));
        }

        return crew;
    }

    public static List<Raider> addVindicatorCrew(ServerLevel level, Entity vehicle, int seats) {
        List<Raider> crew = new ArrayList<>();
        for (int i = 0; i < seats; i++) {
            Vindicator vindicator = EntityTypes.VINDICATOR.create(level, EntitySpawnReason.EVENT);
            if (vindicator == null) {
                continue;
            }

            addRaiderToVehicle(level, vehicle, vindicator);
            vindicator.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
            crew.add(vindicator);
        }
        return crew;
    }

    public static void soundAlarm(ServerLevel level, Entity source) {
        Vec3 sourcePosition = source.position();
        long seed = level.getRandom().nextLong();
        for (ServerPlayer player : level.players()) {
            Vec3 playerPosition = player.position();
            double distance = sourcePosition.distanceTo(playerPosition);
            if (distance > 128.0) {
                continue;
            }

            double soundX = sourcePosition.x;
            double soundZ = sourcePosition.z;
            if (distance > 0.0) {
                soundX = playerPosition.x + 8.0 / distance * (sourcePosition.x - playerPosition.x);
                soundZ = playerPosition.z + 8.0 / distance * (sourcePosition.z - playerPosition.z);
            }

            player.connection.send(new ClientboundSoundPacket(SoundEvents.RAID_HORN, SoundSource.MASTER, soundX, player.getY(), soundZ, 128.0F, 1.0F, seed));
        }
    }

    public static void markTransient(Entity entity) {
        entity.addTag(ImmersivePillagers.HORDE_ENTITY_TAG);
    }

    public static Camel createSaddledCamel(ServerLevel level) {
        Camel camel = new Camel(EntityTypes.CAMEL, level);
        camel.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
        return camel;
    }

    public static SkeletonHorse createSkeletonHorse(ServerLevel level) {
        return new SkeletonHorse(EntityTypes.SKELETON_HORSE, level);
    }

    public static int getVehicleGroupCount(ServerLevel level, int difficulty, double groupFactor) {
        return (int) Math.ceil((level.getRandom().nextDouble() + 0.5) * difficulty * groupFactor + level.getRandom().nextDouble());
    }

    private static Vec3 randomHorizontalOffset(ServerLevel level) {
        double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
        int distance = MIN_DISTANCE + level.getRandom().nextInt(RANGE);
        return new Vec3(Math.cos(angle) * distance, 0.0, Math.sin(angle) * distance);
    }

    private static void addRaiderToVehicle(ServerLevel level, Entity vehicle, Raider raider) {
        raider.setPos(vehicle.position());
        raider.addTag(ImmersivePillagers.MOD_ID);
        markTransient(raider);
        raider.setPersistenceRequired();
        level.addFreshEntity(raider);
        raider.startRiding(vehicle, true, true);
    }

    private static boolean canFit(ServerLevel level, Entity entity, Vec3 pos) {
        entity.setPos(pos);
        return level.noCollision(entity, entity.getBoundingBox());
    }
}
