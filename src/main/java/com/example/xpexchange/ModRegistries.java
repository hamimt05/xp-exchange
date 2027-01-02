package com.example.xpexchange;

import com.example.xpexchange.menu.TradeMenu;
import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Phase 1 registrations: the Experience Table, its point of interest and the Experience Trader. */
public final class ModRegistries {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, XpExchange.MODID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, XpExchange.MODID);
    private static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(ForgeRegistries.POI_TYPES, XpExchange.MODID);
    private static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(ForgeRegistries.VILLAGER_PROFESSIONS, XpExchange.MODID);

    public static final RegistryObject<Block> EXPERIENCE_TABLE = BLOCKS.register("experience_table",
            () -> new Block(BlockBehaviour.Properties.of()
                    .setId(BLOCKS.key("experience_table"))
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.5F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.AMETHYST_BLOCK)));

    public static final RegistryObject<Item> EXPERIENCE_TABLE_ITEM = ITEMS.register("experience_table",
            () -> new BlockItem(EXPERIENCE_TABLE.get(), new Item.Properties()
                    .setId(ITEMS.key("experience_table"))
                    .useBlockDescriptionPrefix()));

    private static final ResourceKey<PoiType> TABLE_POI_KEY = POI_TYPES.key("experience_table");

    public static final RegistryObject<PoiType> TABLE_POI = POI_TYPES.register("experience_table",
            () -> new PoiType(Set.copyOf(EXPERIENCE_TABLE.get().getStateDefinition().getPossibleStates()), 1, 1));

    public static final RegistryObject<VillagerProfession> EXPERIENCE_TRADER =
            PROFESSIONS.register("experience_trader", () -> {
                Predicate<Holder<PoiType>> jobSite = poi -> poi.is(TABLE_POI_KEY);
                return new VillagerProfession(
                        Component.translatable("entity.minecraft.villager.xpexchange.experience_trader"),
                        jobSite,
                        jobSite,
                        ImmutableSet.of(),
                        ImmutableSet.of(),
                        SoundEvents.VILLAGER_WORK_LIBRARIAN,
                        // Trades are XP rewards handled by the mod (Phase 2), so no vanilla trade sets.
                        Int2ObjectMaps.emptyMap());
            });

    public static final ResourceKey<VillagerProfession> EXPERIENCE_TRADER_KEY = PROFESSIONS.key("experience_trader");

    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, XpExchange.MODID);

    public static final RegistryObject<MenuType<TradeMenu>> TRADE_MENU = MENUS.register("trading",
            () -> IForgeMenuType.create(TradeMenu::client));

    static void register(BusGroup bus) {
        MENUS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        POI_TYPES.register(bus);
        PROFESSIONS.register(bus);
    }

    private ModRegistries() {}
}
