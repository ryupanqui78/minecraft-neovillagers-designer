package com.ryu.minecraft.mod.neoforge.neovillagers.designer.villagers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.NeoVillagersDesigner;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.setup.SetupBlocks;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.setup.SetupVillagers;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.villagers.trades.EmeraldForItemByVillagerTypeTradeOffer;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.villagers.trades.ItemForEmeraldTradeOffer;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.villagers.trades.ItemForEmeraldVillagerTypeTradeOffer;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.villagers.trades.RandomItemForEmeraldTradeOffer;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.entity.npc.villager.VillagerTrades.ItemListing;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public class Designer extends Worker {
    
    public static final String ENTITY_NAME = "designer";
    public static final String ENTITY_POI_NAME = "designer_poi";
    
    private static final Map<String, Item> BARRELS = SetupBlocks.LIST_DECOR_BARREL_BLOCKS.stream().collect(
            Collectors.toMap(block -> BuiltInRegistries.BLOCK.getKey(block.get()).getPath(), ItemLike::asItem));
    private static final Map<String, Item> CHESTS = SetupBlocks.LIST_DECOR_CHEST_BLOCKS.stream().collect(
            Collectors.toMap(block -> BuiltInRegistries.BLOCK.getKey(block.get()).getPath(), ItemLike::asItem));
    private static final Map<String, Item> COMPOSTERS = SetupBlocks.LIST_DECOR_COMPOSTER_BLOCKS.stream().collect(
            Collectors.toMap(block -> BuiltInRegistries.BLOCK.getKey(block.get()).getPath(), ItemLike::asItem));
    private static final List<Item> RANDOM_COPPER_CHAINS = List.of(Items.COPPER_CHAIN.unaffected(),
            Items.COPPER_CHAIN.exposed(), Items.COPPER_CHAIN.weathered(), Items.COPPER_CHAIN.oxidized(),
            Items.COPPER_CHAIN.waxed(), Items.COPPER_CHAIN.waxedExposed(), Items.COPPER_CHAIN.waxedWeathered(),
            Items.COPPER_CHAIN.waxedOxidized());
    private static final List<Item> RANDOM_ITEMS = List.of(Items.WHITE_BANNER, Items.BLACK_BANNER, Items.BLUE_BANNER,
            Items.BROWN_BANNER, Items.CYAN_BANNER, Items.GRAY_BANNER, Items.GREEN_BANNER, Items.LIGHT_BLUE_BANNER,
            Items.LIGHT_GRAY_BANNER, Items.LIME_BANNER, Items.MAGENTA_BANNER, Items.ORANGE_BANNER, Items.PINK_BANNER,
            Items.PURPLE_BANNER, Items.RED_BANNER, Items.YELLOW_BANNER);
    private static final Map<ResourceKey<VillagerType>, Item> VILLAGE_PLANK_ITEMS = ImmutableMap
            .<ResourceKey<VillagerType>, Item> builder().put(VillagerType.PLAINS, Items.OAK_PLANKS)
            .put(VillagerType.TAIGA, Items.SPRUCE_PLANKS).put(VillagerType.SNOW, Items.SPRUCE_PLANKS)
            .put(VillagerType.DESERT, Items.PALE_OAK_PLANKS).put(VillagerType.JUNGLE, Items.JUNGLE_PLANKS)
            .put(VillagerType.SAVANNA, Items.ACACIA_PLANKS).put(VillagerType.SWAMP, Items.MANGROVE_PLANKS).build();
    private static final Map<ResourceKey<VillagerType>, Item> VILLAGER_BARREL_ITEMS = ImmutableMap
            .<ResourceKey<VillagerType>, Item> builder()
            .put(VillagerType.PLAINS, Designer.BARRELS.get("decoration_barrel_oak"))
            .put(VillagerType.TAIGA, Designer.BARRELS.get("decoration_barrel_spruce"))
            .put(VillagerType.SNOW, Designer.BARRELS.get("decoration_barrel_spruce"))
            .put(VillagerType.DESERT, Designer.BARRELS.get("decoration_barrel_oak"))
            .put(VillagerType.JUNGLE, Designer.BARRELS.get("decoration_barrel_jungle"))
            .put(VillagerType.SAVANNA, Designer.BARRELS.get("decoration_barrel_acacia"))
            .put(VillagerType.SWAMP, Designer.BARRELS.get("decoration_barrel_mangrove")).build();
    private static final Map<ResourceKey<VillagerType>, Item> VILLAGER_CHEST_ITEMS = ImmutableMap
            .<ResourceKey<VillagerType>, Item> builder()
            .put(VillagerType.PLAINS, Designer.CHESTS.get("decoration_chest_oak"))
            .put(VillagerType.TAIGA, Designer.CHESTS.get("decoration_chest_spruce"))
            .put(VillagerType.SNOW, Designer.CHESTS.get("decoration_chest_spruce"))
            .put(VillagerType.DESERT, Designer.CHESTS.get("decoration_chest_oak"))
            .put(VillagerType.JUNGLE, Designer.CHESTS.get("decoration_chest_jungle"))
            .put(VillagerType.SAVANNA, Designer.CHESTS.get("decoration_chest_acacia"))
            .put(VillagerType.SWAMP, Designer.CHESTS.get("decoration_chest_mangrove")).build();
    private static final Map<ResourceKey<VillagerType>, Item> VILLAGER_COMPOSTER_ITEMS = ImmutableMap
            .<ResourceKey<VillagerType>, Item> builder()
            .put(VillagerType.PLAINS, Designer.COMPOSTERS.get("decoration_composter_oak"))
            .put(VillagerType.TAIGA, Designer.COMPOSTERS.get("decoration_composter_spruce"))
            .put(VillagerType.SNOW, Designer.COMPOSTERS.get("decoration_composter_spruce"))
            .put(VillagerType.DESERT, Designer.COMPOSTERS.get("decoration_composter_oak"))
            .put(VillagerType.JUNGLE, Designer.COMPOSTERS.get("decoration_composter_jungle"))
            .put(VillagerType.SAVANNA, Designer.COMPOSTERS.get("decoration_composter_acacia"))
            .put(VillagerType.SWAMP, Designer.COMPOSTERS.get("decoration_composter_mangrove")).build();
    
    public static VillagerProfession registerVillager() {
        final Identifier villagerResource = Identifier.fromNamespaceAndPath(NeoVillagersDesigner.MODID,
                Designer.ENTITY_NAME);
        final Component villager = Component
                .translatable("entity." + villagerResource.getNamespace() + ".villager." + villagerResource.getPath());
        return new VillagerProfession(villager, x -> x.is(SetupVillagers.DESIGNER_POI.getKey()),
                x -> x.is(SetupVillagers.DESIGNER_POI.getKey()), ImmutableSet.of(), ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_CARTOGRAPHER);
    }
    
    @Override
    protected ItemListing[] getLevel1() {
        final ItemListing option1 = new ItemForEmeraldVillagerTypeTradeOffer(2, 3, 8, 2, Designer.VILLAGER_CHEST_ITEMS);
        final ItemListing option2 = new ItemForEmeraldTradeOffer(Items.FLOWER_POT, 1, 3, 6, 2);
        final ItemListing option3 = new EmeraldForItemByVillagerTypeTradeOffer(6, 8, 2, Designer.VILLAGE_PLANK_ITEMS);
        
        return new VillagerTrades.ItemListing[] { option1, option2, option3, };
    }
    
    @Override
    protected ItemListing[] getLevel2() {
        final ItemListing option1 = new ItemForEmeraldTradeOffer(Items.ITEM_FRAME, 5, 1, 12, 5);
        final ItemListing option2 = new ItemForEmeraldVillagerTypeTradeOffer(2, 3, 8, 5,
                Designer.VILLAGER_COMPOSTER_ITEMS);
        final ItemListing option3 = new ItemForEmeraldTradeOffer(Items.BOOKSHELF, 4, 1, 12, 5);
        
        return new VillagerTrades.ItemListing[] { option1, option2, option3, };
    }
    
    @Override
    protected ItemListing[] getLevel3() {
        final ItemListing option1 = new ItemForEmeraldVillagerTypeTradeOffer(2, 3, 8, 10,
                Designer.VILLAGER_BARREL_ITEMS);
        final ItemListing option2 = new RandomItemForEmeraldTradeOffer(1, 2, 6, 10, Designer.RANDOM_ITEMS);
        final ItemListing option3 = new ItemForEmeraldTradeOffer(Items.IRON_CHAIN, 1, 1, 8, 10);
        final ItemListing option4 = new RandomItemForEmeraldTradeOffer(2, 1, 8, 10, Designer.RANDOM_COPPER_CHAINS);
        
        return new VillagerTrades.ItemListing[] { option1, option2, option3, option4, };
    }
    
    @Override
    protected ItemListing[] getLevel4() {
        final ItemListing option1 = new ItemForEmeraldTradeOffer(SetupBlocks.DECOR_BOX_BLOCK.get().asItem(), 3, 2, 8,
                15);
        final ItemListing option2 = new ItemForEmeraldTradeOffer(SetupBlocks.DECOR_BOX_CROSS_BLOCK.get().asItem(), 3, 2,
                8, 15);
        final ItemListing option3 = new ItemForEmeraldTradeOffer(SetupBlocks.DECOR_BOX_FIX_BLOCK.get().asItem(), 3, 2,
                8, 15);
        final ItemListing option4 = new ItemForEmeraldTradeOffer(Items.CHISELED_BOOKSHELF, 9, 1, 8, 15);
        
        return new VillagerTrades.ItemListing[] { option1, option2, option3, option4, };
    }
    
    @Override
    protected ItemListing[] getLevel5() {
        final ItemListing option1 = new ItemForEmeraldTradeOffer(SetupBlocks.DECOR_CAULDRON_BLOCK.get().asItem(), 1, 1,
                6, 30);
        final ItemListing option2 = new ItemForEmeraldTradeOffer(Items.PAINTING, 2, 3, 6, 30);
        final ItemListing option3 = new ItemForEmeraldTradeOffer(Items.ARMOR_STAND, 1, 2, 6, 30);
        
        return new VillagerTrades.ItemListing[] { option1, option2, option3, };
    }
    
}
