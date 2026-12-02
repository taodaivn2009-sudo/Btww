package com.wolfforge.btw.registry;

import com.wolfforge.btw.BtwForgeMod;
import com.wolfforge.btw.block.BlockBellows;
import com.wolfforge.btw.block.BlockBrickOven;
import com.wolfforge.btw.block.BlockBtwHopper;
import com.wolfforge.btw.block.BlockCampfire;
import com.wolfforge.btw.block.BlockCauldron;
import com.wolfforge.btw.block.BlockCompanionCube;
import com.wolfforge.btw.block.BlockCrucible;
import com.wolfforge.btw.block.BlockDispenserBtw;
import com.wolfforge.btw.block.BlockGearbox;
import com.wolfforge.btw.block.BlockHandCrank;
import com.wolfforge.btw.block.BlockHempCrop;
import com.wolfforge.btw.block.BlockHibachi;
import com.wolfforge.btw.block.BlockKiln;
import com.wolfforge.btw.block.BlockLightBlock;
import com.wolfforge.btw.block.BlockMechanicalAxle;
import com.wolfforge.btw.block.BlockMillStone;
import com.wolfforge.btw.block.BlockNethercoalTorch;
import com.wolfforge.btw.block.BlockPlanter;
import com.wolfforge.btw.block.BlockPlatform;
import com.wolfforge.btw.block.BlockPulley;
import com.wolfforge.btw.block.BlockRope;
import com.wolfforge.btw.block.BlockSaw;
import com.wolfforge.btw.block.BlockStokedFire;
import com.wolfforge.btw.block.BlockTurntable;
import com.wolfforge.btw.block.BlockUnlitTorch;
import com.wolfforge.btw.block.BlockWaterWheelAnchor;
import com.wolfforge.btw.block.BlockWindmillAnchor;
import com.wolfforge.btw.block.TileBellows;
import com.wolfforge.btw.block.TileBlockDispenser;
import com.wolfforge.btw.block.TileBtwHopper;
import com.wolfforge.btw.block.TileBtwProcessor;
import com.wolfforge.btw.block.TileCampfire;
import com.wolfforge.btw.block.TileGearbox;
import com.wolfforge.btw.block.TileHandCrank;
import com.wolfforge.btw.block.TileMechanicalAxle;
import com.wolfforge.btw.block.TilePulley;
import com.wolfforge.btw.block.TileSaw;
import com.wolfforge.btw.block.TileTurntable;
import com.wolfforge.btw.block.TileWaterWheelAnchor;
import com.wolfforge.btw.block.TileWindmillAnchor;
import com.wolfforge.btw.item.ItemBtwArmor;
import com.wolfforge.btw.item.ItemBtwFood;
import com.wolfforge.btw.item.ItemFireStarter;
import com.wolfforge.btw.item.ItemFlintHatchet;
import com.wolfforge.btw.item.ItemHempSeeds;
import com.wolfforge.btw.item.ItemSoulUrn;
import com.wolfforge.btw.item.ItemSoulforgedBattleAxe;
import com.wolfforge.btw.item.ItemSoulforgedMattock;
import net.minecraft.block.Block;
import net.minecraft.inventory.EntityEquipmentSlot;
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

    // Age 1 Blocks
    public static Block CAMPFIRE;
    public static Block UNLIT_TORCH;
    public static Block NETHERCOAL_TORCH;

    // Age 2 Blocks
    public static Block BRICK_OVEN;
    public static Block KILN_BRICK;
    public static Block CAULDRON;
    public static Block TURNTABLE;
    public static Block HEMP_CROP;
    public static Block PLANTER;
    public static Block LIGHT_BLOCK;

    // Age 3 Blocks (Mechanical & Automation)
    public static Block HAND_CRANK;
    public static Block WINDMILL_ANCHOR;
    public static Block WATER_WHEEL_ANCHOR;
    public static Block AXLE;
    public static Block GEARBOX;
    public static Block MILL_STONE;
    public static Block SAW;
    public static Block BELLOWS;
    public static Block HIBACHI;
    public static Block STOKED_FIRE;
    public static Block BTW_HOPPER;
    public static Block PULLEY;
    public static Block PLATFORM;
    public static Block ROPE;
    public static Block BLOCK_DISPENSER;

    // Age 4 Blocks (Steel & Endgame)
    public static Block CRUCIBLE;
    public static Block COMPANION_CUBE;

    // Age 1 Items
    public static Item SHARP_STONE;
    public static Item LOOSE_STONE;
    public static Item POINTY_STICK;
    public static Item FIRE_PLOW;
    public static Item BOW_DRILL;
    public static Item FLINT_HATCHET;
    public static Item BARK;
    public static Item SAWDUST;
    public static Item PLANT_FIBER;
    public static Item HEMP_SEEDS;

    // Age 2 Items
    public static Item HEMP;
    public static Item HEMP_FIBER;
    public static Item HEMP_FABRIC;
    public static Item FLOUR;
    public static Item BREAD_DOUGH;
    public static Item UNFIRED_URN;
    public static Item FIRED_URN;
    public static Item UNFIRED_CRUCIBLE;
    public static Item UNFIRED_PLANTER;
    public static Item SCOURED_LEATHER;
    public static Item DUNG;
    public static Item TANNED_LEATHER;
    public static Item TALLOW;
    public static Item GLUE;
    public static Item POTASH;
    public static Item KIBBLE;
    public static Item HEARTY_STEW;
    public static Item CURED_MEAT;

    // Age 3 Items
    public static Item WOOD_GEAR;
    public static Item STRAP;
    public static Item BELT;
    public static Item WINDMILL_SAIL;
    public static Item COAL_DUST;

    // Age 4 Items, Tools & Armor
    public static Item GROUND_NETHERRACK;
    public static Item HELLFIRE_DUST;
    public static Item CONCENTRATED_HELLFIRE;
    public static Item NETHERCOAL;
    public static Item SOUL_FLUX;
    public static Item SOUL_URN;
    public static Item SOULFORGED_STEEL;
    public static Item STEEL_MATTOCK;
    public static Item STEEL_BATTLE_AXE;

    public static Item TANNED_HELMET;
    public static Item TANNED_CHESTPLATE;
    public static Item TANNED_LEGGINGS;
    public static Item TANNED_BOOTS;

    public static Item PLATE_HELMET;
    public static Item PLATE_CHESTPLATE;
    public static Item PLATE_LEGGINGS;
    public static Item PLATE_BOOTS;

    private BtwRegistry() {}

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        REGISTERED_BLOCKS.clear();

        CAMPFIRE = registerBlock(event, new BlockCampfire(), "campfire");
        UNLIT_TORCH = registerBlock(event, new BlockUnlitTorch(), "unlit_torch");
        NETHERCOAL_TORCH = registerBlock(event, new BlockNethercoalTorch(), "nethercoal_torch");

        BRICK_OVEN = registerBlock(event, new BlockBrickOven(), "brick_oven");
        KILN_BRICK = registerBlock(event, new BlockKiln(), "kiln_brick");
        CAULDRON = registerBlock(event, new BlockCauldron(), "cauldron");
        TURNTABLE = registerBlock(event, new BlockTurntable(), "turntable");
        HEMP_CROP = registerBlock(event, new BlockHempCrop(), "hemp_crop");
        PLANTER = registerBlock(event, new BlockPlanter(), "planter");
        LIGHT_BLOCK = registerBlock(event, new BlockLightBlock(), "light_block");

        HAND_CRANK = registerBlock(event, new BlockHandCrank(), "hand_crank");
        WINDMILL_ANCHOR = registerBlock(event, new BlockWindmillAnchor(), "windmill_anchor");
        WATER_WHEEL_ANCHOR = registerBlock(event, new BlockWaterWheelAnchor(), "water_wheel_anchor");
        AXLE = registerBlock(event, new BlockMechanicalAxle(), "axle");
        GEARBOX = registerBlock(event, new BlockGearbox(), "gearbox");
        MILL_STONE = registerBlock(event, new BlockMillStone(), "mill_stone");
        SAW = registerBlock(event, new BlockSaw(), "saw");
        BELLOWS = registerBlock(event, new BlockBellows(), "bellows");
        HIBACHI = registerBlock(event, new BlockHibachi(), "hibachi");
        STOKED_FIRE = registerBlock(event, new BlockStokedFire(), "stoked_fire");
        BTW_HOPPER = registerBlock(event, new BlockBtwHopper(), "btw_hopper");
        PULLEY = registerBlock(event, new BlockPulley(), "pulley");
        PLATFORM = registerBlock(event, new BlockPlatform(), "platform");
        ROPE = registerBlock(event, new BlockRope(), "rope");
        BLOCK_DISPENSER = registerBlock(event, new BlockDispenserBtw(), "block_dispenser");

        CRUCIBLE = registerBlock(event, new BlockCrucible(), "crucible");
        COMPANION_CUBE = registerBlock(event, new BlockCompanionCube(), "companion_cube");

        GameRegistry.registerTileEntity(TileCampfire.class, new ResourceLocation(BtwForgeMod.MOD_ID, "campfire"));
        GameRegistry.registerTileEntity(TileBtwProcessor.class, new ResourceLocation(BtwForgeMod.MOD_ID, "btw_processor"));
        GameRegistry.registerTileEntity(TileTurntable.class, new ResourceLocation(BtwForgeMod.MOD_ID, "turntable"));
        GameRegistry.registerTileEntity(TileHandCrank.class, new ResourceLocation(BtwForgeMod.MOD_ID, "hand_crank"));
        GameRegistry.registerTileEntity(TileWindmillAnchor.class, new ResourceLocation(BtwForgeMod.MOD_ID, "windmill_anchor"));
        GameRegistry.registerTileEntity(TileWaterWheelAnchor.class, new ResourceLocation(BtwForgeMod.MOD_ID, "water_wheel_anchor"));
        GameRegistry.registerTileEntity(TileMechanicalAxle.class, new ResourceLocation(BtwForgeMod.MOD_ID, "mechanical_axle"));
        GameRegistry.registerTileEntity(TileGearbox.class, new ResourceLocation(BtwForgeMod.MOD_ID, "gearbox"));
        GameRegistry.registerTileEntity(TileSaw.class, new ResourceLocation(BtwForgeMod.MOD_ID, "saw"));
        GameRegistry.registerTileEntity(TileBellows.class, new ResourceLocation(BtwForgeMod.MOD_ID, "bellows"));
        GameRegistry.registerTileEntity(TileBtwHopper.class, new ResourceLocation(BtwForgeMod.MOD_ID, "btw_hopper"));
        GameRegistry.registerTileEntity(TilePulley.class, new ResourceLocation(BtwForgeMod.MOD_ID, "pulley"));
        GameRegistry.registerTileEntity(TileBlockDispenser.class, new ResourceLocation(BtwForgeMod.MOD_ID, "block_dispenser"));
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        REGISTERED_ITEMS.clear();

        for (Block block : REGISTERED_BLOCKS) {
            if (block == HEMP_CROP || block == STOKED_FIRE) {
                continue;
            }
            ItemBlock itemBlock = new ItemBlock(block);
            itemBlock.setRegistryName(block.getRegistryName());
            event.getRegistry().register(itemBlock);
            REGISTERED_ITEMS.add(itemBlock);
        }

        // Age 1
        SHARP_STONE = registerSimpleItem(event, "sharp_stone");
        LOOSE_STONE = registerSimpleItem(event, "loose_stone");
        POINTY_STICK = registerSimpleItem(event, "pointy_stick");
        FIRE_PLOW = registerItem(event, new ItemFireStarter(16, 0.30f), "fire_plow");
        BOW_DRILL = registerItem(event, new ItemFireStarter(48, 0.65f), "bow_drill");
        FLINT_HATCHET = registerItem(event, new ItemFlintHatchet(), "flint_hatchet");
        BARK = registerSimpleItem(event, "bark");
        SAWDUST = registerSimpleItem(event, "sawdust");
        PLANT_FIBER = registerSimpleItem(event, "plant_fiber");
        HEMP_SEEDS = registerItem(event, new ItemHempSeeds(), "hemp_seeds");

        // Age 2
        HEMP = registerSimpleItem(event, "hemp");
        HEMP_FIBER = registerSimpleItem(event, "hemp_fiber");
        HEMP_FABRIC = registerSimpleItem(event, "hemp_fabric");
        FLOUR = registerSimpleItem(event, "flour");
        BREAD_DOUGH = registerSimpleItem(event, "bread_dough");
        UNFIRED_URN = registerSimpleItem(event, "unfired_urn");
        FIRED_URN = registerSimpleItem(event, "fired_urn");
        UNFIRED_CRUCIBLE = registerSimpleItem(event, "unfired_crucible");
        UNFIRED_PLANTER = registerSimpleItem(event, "unfired_planter");
        SCOURED_LEATHER = registerSimpleItem(event, "scoured_leather");
        DUNG = registerSimpleItem(event, "dung");
        TANNED_LEATHER = registerSimpleItem(event, "tanned_leather");
        TALLOW = registerSimpleItem(event, "tallow");
        GLUE = registerSimpleItem(event, "glue");
        POTASH = registerSimpleItem(event, "potash");
        KIBBLE = registerItem(event, new ItemBtwFood(4, 0.5f, true, false), "kibble");
        HEARTY_STEW = registerItem(event, new ItemBtwFood(10, 1.2f, false, true), "hearty_stew");
        CURED_MEAT = registerItem(event, new ItemBtwFood(6, 0.8f, true, false), "cured_meat");

        // Age 3
        WOOD_GEAR = registerSimpleItem(event, "wood_gear");
        STRAP = registerSimpleItem(event, "strap");
        BELT = registerSimpleItem(event, "belt");
        WINDMILL_SAIL = registerSimpleItem(event, "windmill_sail");
        COAL_DUST = registerSimpleItem(event, "coal_dust");

        // Age 4
        GROUND_NETHERRACK = registerSimpleItem(event, "ground_netherrack");
        HELLFIRE_DUST = registerSimpleItem(event, "hellfire_dust");
        CONCENTRATED_HELLFIRE = registerSimpleItem(event, "concentrated_hellfire");
        NETHERCOAL = registerSimpleItem(event, "nethercoal");
        SOUL_FLUX = registerSimpleItem(event, "soul_flux");
        SOUL_URN = registerItem(event, new ItemSoulUrn(), "soul_urn");
        SOULFORGED_STEEL = registerSimpleItem(event, "soulforged_steel");
        STEEL_MATTOCK = registerItem(event, new ItemSoulforgedMattock(), "steel_mattock");
        STEEL_BATTLE_AXE = registerItem(event, new ItemSoulforgedBattleAxe(), "steel_battle_axe");

        // Armor
        TANNED_HELMET = registerItem(event, new ItemBtwArmor(ItemBtwArmor.TANNED_MAT, EntityEquipmentSlot.HEAD, "tanned"), "tanned_helmet");
        TANNED_CHESTPLATE = registerItem(event, new ItemBtwArmor(ItemBtwArmor.TANNED_MAT, EntityEquipmentSlot.CHEST, "tanned"), "tanned_chestplate");
        TANNED_LEGGINGS = registerItem(event, new ItemBtwArmor(ItemBtwArmor.TANNED_MAT, EntityEquipmentSlot.LEGS, "tanned"), "tanned_leggings");
        TANNED_BOOTS = registerItem(event, new ItemBtwArmor(ItemBtwArmor.TANNED_MAT, EntityEquipmentSlot.FEET, "tanned"), "tanned_boots");

        PLATE_HELMET = registerItem(event, new ItemBtwArmor(ItemBtwArmor.PLATE_MAT, EntityEquipmentSlot.HEAD, "plate"), "plate_helmet");
        PLATE_CHESTPLATE = registerItem(event, new ItemBtwArmor(ItemBtwArmor.PLATE_MAT, EntityEquipmentSlot.CHEST, "plate"), "plate_chestplate");
        PLATE_LEGGINGS = registerItem(event, new ItemBtwArmor(ItemBtwArmor.PLATE_MAT, EntityEquipmentSlot.LEGS, "plate"), "plate_leggings");
        PLATE_BOOTS = registerItem(event, new ItemBtwArmor(ItemBtwArmor.PLATE_MAT, EntityEquipmentSlot.FEET, "plate"), "plate_boots");
    }

    private static Block registerBlock(RegistryEvent.Register<Block> event, Block block, String name) {
        block.setRegistryName(BtwForgeMod.MOD_ID, name);
        block.setTranslationKey(BtwForgeMod.MOD_ID + "." + name);
        if (!(block instanceof BlockHempCrop) && !(block instanceof BlockStokedFire)) {
            block.setCreativeTab(ModCreativeTab.INSTANCE);
        }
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
