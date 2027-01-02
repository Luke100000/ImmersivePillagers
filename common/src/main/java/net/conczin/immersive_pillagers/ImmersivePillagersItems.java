package net.conczin.immersive_pillagers;

import com.google.common.base.Suppliers;
import net.conczin.immersive_pillagers.item.RaidersHornItem;
import net.conczin.immersive_pillagers.item.ResearchNoteItem;
import net.conczin.immersive_pillagers.item.TooltippedItem;
import net.conczin.immersive_pillagers.item.WantedPosterItem;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.*;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class ImmersivePillagersItems {
    public static SpawnEggFactory spawnEggFactory = (type, background, highlight, properties) ->
            new SpawnEggItem(type.get(), background, highlight, properties);

    public static final Supplier<Item> RUSTY_KEY = Suppliers.memoize(() -> new TooltippedItem(new Item.Properties(), "item.immersive_pillagers.rusty_key.tooltip"));
    public static final Supplier<Item> WANTED_POSTER = Suppliers.memoize(() -> new WantedPosterItem(new Item.Properties()));
    public static final Supplier<Item> RESEARCH_NOTE = Suppliers.memoize(() -> new ResearchNoteItem(new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> CRUDE_TOTEM_OF_UNDYING = Suppliers.memoize(() -> new TooltippedItem(new Item.Properties().stacksTo(1), "item.immersive_pillagers.crude_totem_of_undying.tooltip"));
    public static final Supplier<Item> RAIDERS_HORN = Suppliers.memoize(() -> new RaidersHornItem(new Item.Properties().stacksTo(1).durability(3)));
    public static final Supplier<Item> REINFORCED_CHEST = Suppliers.memoize(() -> new BlockItem(ImmersivePillagersBlocks.REINFORCED_CHEST.get(), new Item.Properties()));
    public static final Supplier<Item> UNDEAD_PILLAGER_SPAWN_EGG = Suppliers.memoize(() -> spawnEggFactory.create(ImmersivePillagersEntities.UNDEAD_PILLAGER, 0x3C3121, 0x9D9D9D, new Item.Properties()));
    public static final Supplier<Item> UNDEAD_EVOKER_SPAWN_EGG = Suppliers.memoize(() -> spawnEggFactory.create(ImmersivePillagersEntities.UNDEAD_EVOKER, 0x1D1C19, 0x3F4C4B, new Item.Properties()));
    public static final Supplier<Item> UNDEAD_VINDICATOR_SPAWN_EGG = Suppliers.memoize(() -> spawnEggFactory.create(ImmersivePillagersEntities.UNDEAD_VINDICATOR, 0x34372D, 0xB3B3B3, new Item.Properties()));

    public static final Supplier<CreativeModeTab> CREATIVE_TAB = Suppliers.memoize(() -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup.immersive_pillagers"))
            .icon(() -> new ItemStack(RAIDERS_HORN.get()))
            .displayItems((parameters, output) -> {
                output.accept(RUSTY_KEY.get());
                output.accept(WANTED_POSTER.get());
                output.accept(RESEARCH_NOTE.get());
                output.accept(CRUDE_TOTEM_OF_UNDYING.get());
                output.accept(RAIDERS_HORN.get());
                output.accept(REINFORCED_CHEST.get());
                output.accept(UNDEAD_PILLAGER_SPAWN_EGG.get());
                output.accept(UNDEAD_EVOKER_SPAWN_EGG.get());
                output.accept(UNDEAD_VINDICATOR_SPAWN_EGG.get());
            })
            .build());

    public static void register(BiConsumer<ResourceLocation, Item> registrar) {
        registrar.accept(ImmersivePillagers.locate("rusty_key"), RUSTY_KEY.get());
        registrar.accept(ImmersivePillagers.locate("wanted_poster"), WANTED_POSTER.get());
        registrar.accept(ImmersivePillagers.locate("research_note"), RESEARCH_NOTE.get());
        registrar.accept(ImmersivePillagers.locate("crude_totem_of_undying"), CRUDE_TOTEM_OF_UNDYING.get());
        registrar.accept(ImmersivePillagers.locate("raiders_horn"), RAIDERS_HORN.get());
        registrar.accept(ImmersivePillagers.locate("reinforced_chest"), REINFORCED_CHEST.get());
        registrar.accept(ImmersivePillagers.locate("undead_pillager_spawn_egg"), UNDEAD_PILLAGER_SPAWN_EGG.get());
        registrar.accept(ImmersivePillagers.locate("undead_evoker_spawn_egg"), UNDEAD_EVOKER_SPAWN_EGG.get());
        registrar.accept(ImmersivePillagers.locate("undead_vindicator_spawn_egg"), UNDEAD_VINDICATOR_SPAWN_EGG.get());
    }

    @FunctionalInterface
    public interface SpawnEggFactory {
        Item create(Supplier<? extends EntityType<? extends Mob>> type, int background, int highlight, Item.Properties properties);
    }
}
