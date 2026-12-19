package com.ryu.minecraft.mod.neoforge.neovillagers.designer.setup;

import java.util.List;
import java.util.function.Function;

import com.ryu.minecraft.mod.neoforge.neovillagers.designer.NeoVillagersDesigner;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.block.DecorBarrelBlock;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.block.DecorCauldronBlock;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.block.DecorChestBlock;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.block.DecorDoubleChestBlock;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.block.DecorDoubleChestPartBlock;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.block.DecorWaterCauldronBlock;
import com.ryu.minecraft.mod.neoforge.neovillagers.designer.block.DesignerBlock;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SetupBlocks {
    
    private static final String DECORATION_BOX_CROSS_BLOCK_NAME = "decoration_box_cross";
    private static final String DECORATION_BOX_FIX_BLOCK_NAME = "decoration_box_fix";
    private static final String DECORATION_BOX_BLOCK_NAME = "decoration_box";
    
    private static final List<String> WOOD_TYPES = List.of("acacia", "bamboo", "birch", "cherry", "crimson", "dark_oak",
            "jungle", "mangrove", "oak", "spruce", "warped");
    
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NeoVillagersDesigner.MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NeoVillagersDesigner.MODID);
    
    // Block
    public static final DeferredBlock<Block> DESIGNER = SetupBlocks.BLOCKS.registerBlock(DesignerBlock.BLOCK_NAME,
            DesignerBlock::new,
            SetupBlocks.woodProperties("oak", 2.5f).requiresCorrectToolForDrops());
    
    // Item
    public static final DeferredItem<BlockItem> DESIGNER_ITEM = SetupBlocks.ITEMS
            .registerSimpleBlockItem(SetupBlocks.DESIGNER);
    
    // Register Single blocks
    public static final DeferredBlock<Block> DECOR_BOX_CROSS_BLOCK = SetupBlocks
            .registerWoodenBlock(SetupBlocks.DECORATION_BOX_CROSS_BLOCK_NAME, Block::new, 0.8f, "oak");
    public static final DeferredBlock<Block> DECOR_BOX_FIX_BLOCK = SetupBlocks
            .registerWoodenBlock(SetupBlocks.DECORATION_BOX_FIX_BLOCK_NAME, Block::new, 0.8f, "oak");
    public static final DeferredBlock<Block> DECOR_BOX_BLOCK = SetupBlocks
            .registerWoodenBlock(SetupBlocks.DECORATION_BOX_BLOCK_NAME, Block::new, 0.8f, "oak");
    public static final DeferredBlock<DecorCauldronBlock> DECOR_CAULDRON_BLOCK = SetupBlocks
            .registerSingleBlock(DecorCauldronBlock.BLOCK_NAME, DecorCauldronBlock::new, 2.0f);
    public static final DeferredBlock<DecorWaterCauldronBlock> DECOR_WATER_CAULDRON_BLOCK = SetupBlocks
            .registerSingleBlock(DecorWaterCauldronBlock.BLOCK_NAME, DecorWaterCauldronBlock::new, 2.0f);
    
    public static final List<DeferredBlock<DecorBarrelBlock>> LIST_DECOR_BARREL_BLOCKS = SetupBlocks
            .registerDecorBarrelBlocks();
    public static final List<DeferredBlock<DecorChestBlock>> LIST_DECOR_CHEST_BLOCKS = SetupBlocks
            .registerDecorChestBlocks();
    public static final List<DeferredBlock<Block>> LIST_DECOR_COMPOSTER_BLOCKS = SetupBlocks
            .registerDecorCompostertBlocks();
    public static final List<DeferredBlock<DecorDoubleChestBlock>> LIST_DECOR_DOUBLE_CHEST_BLOCKS;
    public static final List<DeferredBlock<DecorDoubleChestPartBlock>> LIST_DECOR_DOUBLE_CHEST_PART_BLOCKS;
    
    static {
        // Register part blocks first so they can be referenced by the main blocks via a supplier.
        LIST_DECOR_DOUBLE_CHEST_PART_BLOCKS = SetupBlocks.WOOD_TYPES.stream()
                .map(woodType -> SetupBlocks.BLOCKS.<DecorDoubleChestPartBlock> registerBlock(
                        "decoration_double_chest_part_" + woodType, DecorDoubleChestPartBlock::new,
                        SetupBlocks.woodProperties(woodType, 1.5f).noLootTable()
                        .pushReaction(PushReaction.BLOCK)))
                .toList();
        LIST_DECOR_DOUBLE_CHEST_BLOCKS = SetupBlocks.registerDecorDoubleChestBlocks();
        SetupBlocks.BLOCKS.addAlias(
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_barrel"),
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_barrel_oak"));
        SetupBlocks.BLOCKS.addAlias(
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_chest"),
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_chest_oak"));
        SetupBlocks.BLOCKS.addAlias(
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_composter"),
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_composter_oak"));
        SetupBlocks.ITEMS.addAlias(
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_barrel"),
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_barrel_oak"));
        SetupBlocks.ITEMS.addAlias(
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_chest"),
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_chest_oak"));
        SetupBlocks.ITEMS.addAlias(
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_composter"),
                ResourceLocation.fromNamespaceAndPath(NeoVillagersDesigner.MODID, "decoration_composter_oak"));
    }
    
    private static List<DeferredBlock<DecorBarrelBlock>> registerDecorBarrelBlocks() {
        return SetupBlocks.WOOD_TYPES.stream().map(woodType -> SetupBlocks
                .registerWoodenBlock("decoration_barrel_" + woodType, DecorBarrelBlock::new, 1.5f, woodType))
                .toList();
    }
    
    private static List<DeferredBlock<DecorChestBlock>> registerDecorChestBlocks() {
        return SetupBlocks.WOOD_TYPES.stream().map(
                woodType -> SetupBlocks.registerWoodenBlock("decoration_chest_" + woodType, DecorChestBlock::new, 1.2f,
                        woodType))
                .toList();
    }
    
    private static List<DeferredBlock<Block>> registerDecorCompostertBlocks() {
        return SetupBlocks.WOOD_TYPES.stream()
                .map(woodType -> SetupBlocks.registerWoodenBlock("decoration_composter_" + woodType, Block::new, 1.0f,
                        woodType))
                .toList();
    }
    
    private static List<DeferredBlock<DecorDoubleChestBlock>> registerDecorDoubleChestBlocks() {
        return java.util.stream.IntStream.range(0, SetupBlocks.WOOD_TYPES.size()).mapToObj(i -> {
            final String woodType = SetupBlocks.WOOD_TYPES.get(i);
            final DeferredBlock<DecorDoubleChestPartBlock> partRef = SetupBlocks.LIST_DECOR_DOUBLE_CHEST_PART_BLOCKS
                    .get(i);
            final DeferredBlock<DecorDoubleChestBlock> block = SetupBlocks.BLOCKS.registerBlock(
                    "decoration_double_chest_" + woodType, props -> new DecorDoubleChestBlock(partRef::get, props),
                    SetupBlocks.woodProperties(woodType, 1.5f).pushReaction(PushReaction.BLOCK));
            SetupBlocks.ITEMS.registerSimpleBlockItem(block);
            return block;
        }).toList();
    }
    
    private static <B extends Block> DeferredBlock<B> registerSingleBlock(String pName, Function<BlockBehaviour.Properties, ? extends B> func, float pStrength) {
        return SetupBlocks.registerBlockWithItem(pName, func, BlockBehaviour.Properties.of().strength(pStrength));
    }
    
    private static <B extends Block> DeferredBlock<B> registerWoodenBlock(String pName, Function<BlockBehaviour.Properties, ? extends B> func, float pStrength, String pWoodType) {
        return SetupBlocks.registerBlockWithItem(pName, func, SetupBlocks.woodProperties(pWoodType, pStrength));
    }
    
    private static <B extends Block> DeferredBlock<B> registerBlockWithItem(String pName, Function<BlockBehaviour.Properties, ? extends B> func, BlockBehaviour.Properties pProperties) {
        final DeferredBlock<B> block = SetupBlocks.BLOCKS.registerBlock(pName, func, pProperties);
        SetupBlocks.ITEMS.registerSimpleBlockItem(block);
        return block;
    }
    
    private static BlockBehaviour.Properties woodProperties(String pWoodType, float pStrength) {
        return BlockBehaviour.Properties.of().strength(pStrength).sound(SetupBlocks.soundOf(pWoodType))
                .mapColor(SetupBlocks.mapColorOf(pWoodType));
    }
    
    // Same map colors as the vanilla planks.
    private static MapColor mapColorOf(String pWoodType) {
        return switch (pWoodType) {
            case "acacia" -> MapColor.COLOR_ORANGE;
            case "bamboo" -> MapColor.COLOR_YELLOW;
            case "birch" -> MapColor.SAND;
            case "cherry" -> MapColor.TERRACOTTA_WHITE;
            case "crimson" -> MapColor.CRIMSON_STEM;
            case "dark_oak" -> MapColor.COLOR_BROWN;
            case "jungle" -> MapColor.DIRT;
            case "mangrove" -> MapColor.COLOR_RED;
            case "spruce" -> MapColor.PODZOL;
            case "warped" -> MapColor.WARPED_STEM;
            default -> MapColor.WOOD;
        };
    }
    
    private static SoundType soundOf(String pWoodType) {
        return switch (pWoodType) {
            case "bamboo" -> SoundType.BAMBOO_WOOD;
            case "cherry" -> SoundType.CHERRY_WOOD;
            case "crimson", "warped" -> SoundType.NETHER_WOOD;
            default -> SoundType.WOOD;
        };
    }
    
    private SetupBlocks() {
    }
}
