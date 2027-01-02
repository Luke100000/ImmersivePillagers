package net.conczin.immersive_pillagers.fabric;

import net.conczin.immersive_pillagers.*;
import net.conczin.immersive_pillagers.compat.AircraftCompat;
import net.conczin.immersive_pillagers.entity.UndeadEvoker;
import net.conczin.immersive_pillagers.entity.UndeadPillager;
import net.conczin.immersive_pillagers.entity.UndeadVindicator;
import net.conczin.immersive_pillagers.network.Networking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.level.levelgen.Heightmap;

public class ImmersivePillagersFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        new NetworkingImpl();

        ImmersivePillagers.init();
        if (FabricLoader.getInstance().isModLoaded("immersive_aircraft")) {
            AircraftCompat.register();
        }
        Networking.initialize();
        ImmersivePillagersStats.init((id, value) -> Registry.register(BuiltInRegistries.CUSTOM_STAT, id, value));

        ImmersivePillagersBlocks.register((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
        ImmersivePillagersBlockEntities.register(
                (id, type) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type),
                (factory, blocks) -> FabricBlockEntityTypeBuilder.create(factory::create, blocks).build()
        );
        ImmersivePillagersItems.register((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        ImmersivePillagersEntities.register((id, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type));
        ImmersivePillagersSounds.register((id, sound) -> Registry.register(BuiltInRegistries.SOUND_EVENT, id, sound));

        FabricDefaultAttributeRegistry.register(ImmersivePillagersEntities.UNDEAD_PILLAGER.get(), UndeadPillager.createAttributes());
        FabricDefaultAttributeRegistry.register(ImmersivePillagersEntities.UNDEAD_EVOKER.get(), UndeadEvoker.createAttributes());
        FabricDefaultAttributeRegistry.register(ImmersivePillagersEntities.UNDEAD_VINDICATOR.get(), UndeadVindicator.createAttributes());

        SpawnPlacements.register(ImmersivePillagersEntities.UNDEAD_PILLAGER.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PatrollingMonster::checkPatrollingMonsterSpawnRules);
        SpawnPlacements.register(ImmersivePillagersEntities.UNDEAD_VINDICATOR.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PatrollingMonster::checkPatrollingMonsterSpawnRules);

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ImmersivePillagersItems.CREATIVE_TAB_KEY, ImmersivePillagersItems.CREATIVE_TAB.get());
        CreativeModeTabEvents.modifyOutputEvent(ImmersivePillagersItems.CREATIVE_TAB_KEY)
                .register(output -> ImmersivePillagersItems.addCreativeTabItems(output::accept));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ImmersivePillagersCommands.register(dispatcher));
        ServerTickEvents.END_SERVER_TICK.register(PillagerManager::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> PillagerManager.clearHordes());
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, killer, killedEntity, damageSource) -> PillagerManager.onLivingEntityKilled(killedEntity, killer));
    }
}
