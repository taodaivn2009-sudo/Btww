package com.wolfforge.btw.registry;

import com.wolfforge.btw.BtwForgeMod;
import com.wolfforge.btw.block.BlockBrickOven;
import com.wolfforge.btw.block.BlockCampfire;
import com.wolfforge.btw.block.BlockCauldron;
import com.wolfforge.btw.block.BlockCrucible;
import com.wolfforge.btw.block.BlockGearbox;
import com.wolfforge.btw.block.BlockKiln;
import com.wolfforge.btw.block.BlockMechanicalAxle;
import com.wolfforge.btw.block.BlockMillStone;
import com.wolfforge.btw.block.TileBtwProcessor;
import com.wolfforge.btw.block.TileMechanicalAxle;
import com.wolfforge.btw.item.ItemFlintHatchet;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mod.EventBusSubscriber(modid = BtwForgeMod.MOD_ID)
public final class BtwRegistry {
    private static final List<Block> REGISTERED_BLOCKS = new ArrayList<>();
    private static final List<Item> REGISTERED_ITEMS = new ArrayList<>();

    public static Block CAMPFIRE;
    public static Item FLINT_HATCHET;
    public static Item BARK;
    public static Item SAWDUST;

    public static Block BRICK_OVEN;
    public static Block KILN_BRICK;
    public static Block CAULDRON;
    public static Item UNFIRED_URN;
    public static Item FIRED_URN;
    public static Item HEMP_FIBER;
    public static Item TANNED_LEATHER;
    public static Item DUNG;

    public static Block AXLE;
    public static Block GEARBOX;
    public static Block MILL_STONE;
    public static Item WINDMILL_SAIL;

    public static Block CRUCIBLE;
    public static Item SOULFORGED_STEEL;
    public static Item SOUL_URN;

    private BtwRegistry() {}

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        REGISTERED_BLOCKS.clear();

        CAMPFIRE = registerBlock(event, new BlockCampfire(), "campfire");
        BRICK_OVEN = registerBlock(event, new BlockBrickOven(), "brick_oven");
        KILN_BRICK = registerBlock(event, new BlockKiln(), "kiln_brick");
        CAULDRON = registerBlock(event, new BlockCauldron(), "cauldron");
        AXLE = registerBlock(event, new BlockMechanicalAxle(), "axle");
        GEARBOX = registerBlock(event, new BlockGearbox(), "gearbox");
        MILL_STONE = registerBlock(event, new BlockMillStone(), "mill_stone");
        CRUCIBLE = registerBlock(event, new BlockCrucible(), "crucible");

        GameRegistry.registerTileEntity(TileBtwProcessor.class, new ResourceLocation(BtwForgeMod.MOD_ID, "btw_processor"));
        GameRegistry.registerTileEntity(TileMechanicalAxle.class, new ResourceLocation(BtwForgeMod.MOD_ID, "mechanical_axle"));
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        REGISTERED_ITEMS.clear();

        for (Block block : REGISTERED_BLOCKS) {
            ItemBlock itemBlock = new ItemBlock(block);
            itemBlock.setRegistryName(block.getRegistryName());
            event.getRegistry().register(itemBlock);
            REGISTERED_ITEMS.add(itemBlock);
        }

        FLINT_HATCHET = registerItem(event, new ItemFlintHatchet(), "flint_hatchet");
        BARK = registerSimpleItem(event, "bark");
        SAWDUST = registerSimpleItem(event, "sawdust");
        UNFIRED_URN = registerSimpleItem(event, "unfired_urn");
        FIRED_URN = registerSimpleItem(event, "fired_urn");
        HEMP_FIBER = registerSimpleItem(event, "hemp_fiber");
        TANNED_LEATHER = registerSimpleItem(event, "tanned_leather");
        DUNG = registerSimpleItem(event, "dung");
        WINDMILL_SAIL = registerSimpleItem(event, "windmill_sail");
        SOULFORGED_STEEL = registerSimpleItem(event, "soulforged_steel");
        SOUL_URN = registerSimpleItem(event, "soul_urn");
    }

    private static Block registerBlock(RegistryEvent.Register<Block> event, Block block, String name) {
        block.setRegistryName(BtwForgeMod.MOD_ID, name);
        block.setTranslationKey(BtwForgeMod.MOD_ID + "." + name);
        block.setCreativeTab(ModCreativeTab.INSTANCE);
        event.getRegistry().register(block);
        REGISTERED_BLOCKS.add(block);
        return block;
    }

    private static Item registerSimpleItem(RegistryEvent.Register<Item> event, String name) {
        return registerItem(event, new Item(), name);
    }

    private static Item registerItem(RegistryEvent.Register<Item> event, Item item, String name) {
        item.setRegistryName(BtwForgeMod.MOD_ID, name);
        item.setTranslationKey(BtwForgeMod.MOD_ID + "." + name);
        item.setCreativeTab(ModCreativeTab.INSTANCE);
        event.getRegistry().register(item);
        REGISTERED_ITEMS.add(item);
        return item;
    }

    public static List<Item> getRegisteredItems() {
        return Collections.unmodifiableList(REGISTERED_ITEMS);
    }
}
