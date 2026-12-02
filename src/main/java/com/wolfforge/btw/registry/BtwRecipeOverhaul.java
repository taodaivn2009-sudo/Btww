package com.wolfforge.btw.registry;

import com.wolfforge.btw.BtwForgeMod;
import com.wolfforge.btw.common.BtwConfig;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryModifiable;
import net.minecraftforge.registries.IForgeRegistryEntry;

/**
 * Full Better Than Wolves Vanilla Recipe Overhaul + Complete 4-Age Progression Recipes.
 * Lives in registry/ so both Client-Slim and Server-Full share identical recipe registries.
 */
@Mod.EventBusSubscriber(modid = BtwForgeMod.MOD_ID)
public final class BtwRecipeOverhaul {
    private static final ResourceLocation GROUP = new ResourceLocation(BtwForgeMod.MOD_ID, "btw");

    private BtwRecipeOverhaul() {}

    @SubscribeEvent
    public static void onRegisterRecipes(RegistryEvent.Register<IRecipe> event) {
        IForgeRegistry<IRecipe> registry = event.getRegistry();

        // 1. Overhaul vanilla shortcut recipes safely using DummyDisabledRecipe (prevents advancement crashes)
        if (BtwConfig.hardcoreRecipeOverhaul && registry instanceof IForgeRegistryModifiable) {
            IForgeRegistryModifiable<IRecipe> modReg = (IForgeRegistryModifiable<IRecipe>) registry;
            String[] disabledVanilla = {
                "minecraft:bread",
                "minecraft:torch",
                "minecraft:oak_planks",
                "minecraft:spruce_planks",
                "minecraft:birch_planks",
                "minecraft:jungle_planks",
                "minecraft:acacia_planks",
                "minecraft:dark_oak_planks",
                "minecraft:wooden_pickaxe",
                "minecraft:wooden_axe",
                "minecraft:wooden_sword",
                "minecraft:wooden_shovel"
            };
            for (String key : disabledVanilla) {
                ResourceLocation rl = new ResourceLocation(key);
                if (modReg.containsKey(rl)) {
                    modReg.remove(rl);
                    modReg.register(new DummyDisabledRecipe().setRegistryName(rl));
                }
            }
        }

        // 2. Age 1: Stone & Survival Progression
        addShapeless(registry, "btw_log_to_2_planks", new ItemStack(Blocks.PLANKS, 2), "logWood");
        addShaped(registry, "btw_loose_stone_cobble", new ItemStack(Blocks.COBBLESTONE, 1),
            "SS", "SS", 'S', BtwRegistry.LOOSE_STONE);
        addShapeless(registry, "btw_plant_fiber_string", new ItemStack(Items.STRING, 1),
            BtwRegistry.PLANT_FIBER, BtwRegistry.PLANT_FIBER, BtwRegistry.PLANT_FIBER);
        addShaped(registry, "btw_pointy_stick", new ItemStack(BtwRegistry.POINTY_STICK, 1),
            "S", "S", 'S', "stickWood");
        addShaped(registry, "btw_fire_plow", new ItemStack(BtwRegistry.FIRE_PLOW, 1),
            "S ", " S", 'S', "stickWood");
        addShaped(registry, "btw_bow_drill", new ItemStack(BtwRegistry.BOW_DRILL, 1),
            "SF", "S ", 'S', "stickWood", 'F', Items.STRING);
        addShaped(registry, "btw_flint_hatchet_sharp", new ItemStack(BtwRegistry.FLINT_HATCHET, 1),
            "FS", " T", 'F', BtwRegistry.SHARP_STONE, 'S', BtwRegistry.PLANT_FIBER, 'T', "stickWood");
        addShaped(registry, "btw_unlit_torch", new ItemStack(BtwRegistry.UNLIT_TORCH, 2),
            "C", "S", 'C', Items.COAL, 'S', "stickWood");
        addShaped(registry, "btw_unlit_torch_bark", new ItemStack(BtwRegistry.UNLIT_TORCH, 1),
            "B", "S", 'B', BtwRegistry.BARK, 'S', "stickWood");

        // 3. Age 2: Pottery, Cooking, Hemp & Tanning
        addShapeless(registry, "btw_bread_dough", new ItemStack(BtwRegistry.BREAD_DOUGH, 1),
            BtwRegistry.FLOUR, BtwRegistry.FLOUR);
        addShaped(registry, "btw_hemp_fabric", new ItemStack(BtwRegistry.HEMP_FABRIC, 1),
            "FFF", "FFF", "FFF", 'F', BtwRegistry.HEMP_FIBER);
        addShaped(registry, "btw_unfired_urn", new ItemStack(BtwRegistry.UNFIRED_URN, 1),
            "C C", "C C", " C ", 'C', Items.CLAY_BALL);
        addShaped(registry, "btw_unfired_planter", new ItemStack(BtwRegistry.UNFIRED_PLANTER, 1),
            "C C", "CCC", 'C', Items.CLAY_BALL);
        addShaped(registry, "btw_unfired_crucible", new ItemStack(BtwRegistry.UNFIRED_CRUCIBLE, 1),
            "C C", "C C", "CCC", 'C', Items.CLAY_BALL);
        addShaped(registry, "btw_brick_oven_core", new ItemStack(BtwRegistry.BRICK_OVEN, 1),
            "BBB", "B B", "BBB", 'B', Items.BRICK);
        addShaped(registry, "btw_kiln_brick", new ItemStack(BtwRegistry.KILN_BRICK, 2),
            "BB", "BB", 'B', Blocks.BRICK_BLOCK);
        addShaped(registry, "btw_cauldron_btw", new ItemStack(BtwRegistry.CAULDRON, 1),
            "I I", "I I", "III", 'I', Items.IRON_INGOT);
        addShaped(registry, "btw_turntable", new ItemStack(BtwRegistry.TURNTABLE, 1),
            "PPP", "SGS", "SSS", 'P', "plankWood", 'S', "cobblestone", 'G', BtwRegistry.WOOD_GEAR);
        addShaped(registry, "btw_light_block", new ItemStack(BtwRegistry.LIGHT_BLOCK, 1),
            "GGG", "GRG", "GGG", 'G', Blocks.GLASS, 'R', Items.GLOWSTONE_DUST);
        addShapeless(registry, "btw_cured_meat", new ItemStack(BtwRegistry.CURED_MEAT, 1),
            Items.COOKED_BEEF, BtwRegistry.POTASH);

        // 4. Age 3: Mechanical Power & Automation
        addShaped(registry, "btw_wood_gear", new ItemStack(BtwRegistry.WOOD_GEAR, 2),
            " S ", "SPS", " S ", 'S', "stickWood", 'P', "plankWood");
        addShaped(registry, "btw_strap", new ItemStack(BtwRegistry.STRAP, 4),
            "L", "L", 'L', BtwRegistry.TANNED_LEATHER);
        addShaped(registry, "btw_belt", new ItemStack(BtwRegistry.BELT, 1),
            "SSS", "S S", "SSS", 'S', BtwRegistry.STRAP);
        addShaped(registry, "btw_rope", new ItemStack(BtwRegistry.ROPE, 2),
            "FF", "FF", "FF", 'F', BtwRegistry.HEMP_FIBER);
        addShaped(registry, "btw_hand_crank", new ItemStack(BtwRegistry.HAND_CRANK, 1),
            "  S", " S ", "PGP", 'S', "stickWood", 'P', "plankWood", 'G', BtwRegistry.WOOD_GEAR);
        addShaped(registry, "btw_axle_core", new ItemStack(BtwRegistry.AXLE, 2),
            "P", "R", "P", 'P', "plankWood", 'R', BtwRegistry.ROPE);
        addShaped(registry, "btw_gearbox_core", new ItemStack(BtwRegistry.GEARBOX, 1),
            "PGP", "GRG", "PGP", 'P', "plankWood", 'G', BtwRegistry.WOOD_GEAR, 'R', Items.REDSTONE);
        addShaped(registry, "btw_mill_stone", new ItemStack(BtwRegistry.MILL_STONE, 1),
            "SSS", "SGS", "SSS", 'S', Blocks.STONE, 'G', BtwRegistry.WOOD_GEAR);
        addShaped(registry, "btw_windmill_sail", new ItemStack(BtwRegistry.WINDMILL_SAIL, 1),
            "FFF", "SSS", 'F', BtwRegistry.HEMP_FABRIC, 'S', "plankWood");
        addShaped(registry, "btw_windmill_anchor", new ItemStack(BtwRegistry.WINDMILL_ANCHOR, 1),
            " S ", "SAS", " S ", 'S', BtwRegistry.WINDMILL_SAIL, 'A', BtwRegistry.AXLE);
        addShaped(registry, "btw_water_wheel_anchor", new ItemStack(BtwRegistry.WATER_WHEEL_ANCHOR, 1),
            "PPP", "PAP", "PPP", 'P', "plankWood", 'A', BtwRegistry.AXLE);
        addShaped(registry, "btw_saw", new ItemStack(BtwRegistry.SAW, 1),
            "III", "PBP", "PGP", 'I', Items.IRON_INGOT, 'P', "plankWood", 'B', BtwRegistry.BELT, 'G', BtwRegistry.WOOD_GEAR);
        addShaped(registry, "btw_bellows", new ItemStack(BtwRegistry.BELLOWS, 1),
            "PPP", "LLL", "GBG", 'P', "plankWood", 'L', BtwRegistry.TANNED_LEATHER, 'G', BtwRegistry.WOOD_GEAR, 'B', BtwRegistry.BELT);
        addShaped(registry, "btw_hibachi", new ItemStack(BtwRegistry.HIBACHI, 1),
            "HHH", "SRS", "SSS", 'H', BtwRegistry.CONCENTRATED_HELLFIRE, 'S', Blocks.STONE, 'R', Items.REDSTONE);
        addShaped(registry, "btw_hibachi_early", new ItemStack(BtwRegistry.HIBACHI, 1),
            "NNN", "SRS", "SSS", 'N', Blocks.NETHERRACK, 'S', Blocks.COBBLESTONE, 'R', Items.REDSTONE);
        addShaped(registry, "btw_hopper", new ItemStack(BtwRegistry.BTW_HOPPER, 1),
            "P P", "PGP", " P ", 'P', "plankWood", 'G', BtwRegistry.WOOD_GEAR);
        addShaped(registry, "btw_pulley", new ItemStack(BtwRegistry.PULLEY, 1),
            "PIP", "RGR", "PIP", 'P', "plankWood", 'I', Items.IRON_INGOT, 'R', BtwRegistry.ROPE, 'G', BtwRegistry.WOOD_GEAR);
        addShaped(registry, "btw_platform", new ItemStack(BtwRegistry.PLATFORM, 2),
            "PPP", "P P", "PPP", 'P', "plankWood");
        addShaped(registry, "btw_block_dispenser", new ItemStack(BtwRegistry.BLOCK_DISPENSER, 1),
            "CCC", "CRC", "CUC", 'C', Blocks.COBBLESTONE, 'R', Items.REDSTONE, 'U', BtwRegistry.SOUL_URN);

        // 5. Age 4: Nethercoal, Soulforged Steel Tools, Armor & Companion Cube
        addShaped(registry, "btw_nethercoal_torch", new ItemStack(BtwRegistry.NETHERCOAL_TORCH, 4),
            "N", "S", 'N', BtwRegistry.NETHERCOAL, 'S', "stickWood");
        addShaped(registry, "btw_companion_cube", new ItemStack(BtwRegistry.COMPANION_CUBE, 1),
            "WWW", "WSW", "WWW", 'W', Blocks.WOOL, 'S', BtwRegistry.SOUL_URN);
        addShaped(registry, "btw_steel_mattock", new ItemStack(BtwRegistry.STEEL_MATTOCK, 1),
            "SSS", " T ", " T ", 'S', BtwRegistry.SOULFORGED_STEEL, 'T', "stickWood");
        addShaped(registry, "btw_steel_battle_axe", new ItemStack(BtwRegistry.STEEL_BATTLE_AXE, 1),
            "SSS", "STS", " T ", 'S', BtwRegistry.SOULFORGED_STEEL, 'T', "stickWood");

        // Tanned Leather Armor
        addShaped(registry, "btw_tanned_helmet", new ItemStack(BtwRegistry.TANNED_HELMET, 1),
            "LLL", "L L", 'L', BtwRegistry.TANNED_LEATHER);
        addShaped(registry, "btw_tanned_chestplate", new ItemStack(BtwRegistry.TANNED_CHESTPLATE, 1),
            "L L", "LLL", "LLL", 'L', BtwRegistry.TANNED_LEATHER);
        addShaped(registry, "btw_tanned_leggings", new ItemStack(BtwRegistry.TANNED_LEGGINGS, 1),
            "LLL", "L L", "L L", 'L', BtwRegistry.TANNED_LEATHER);
        addShaped(registry, "btw_tanned_boots", new ItemStack(BtwRegistry.TANNED_BOOTS, 1),
            "L L", "L L", 'L', BtwRegistry.TANNED_LEATHER);

        // Soulforged Plate Armor
        addShaped(registry, "btw_plate_helmet", new ItemStack(BtwRegistry.PLATE_HELMET, 1),
            "SSS", "S S", 'S', BtwRegistry.SOULFORGED_STEEL);
        addShaped(registry, "btw_plate_chestplate", new ItemStack(BtwRegistry.PLATE_CHESTPLATE, 1),
            "S S", "SSS", "SSS", 'S', BtwRegistry.SOULFORGED_STEEL);
        addShaped(registry, "btw_plate_leggings", new ItemStack(BtwRegistry.PLATE_LEGGINGS, 1),
            "SSS", "S S", "S S", 'S', BtwRegistry.SOULFORGED_STEEL);
        addShaped(registry, "btw_plate_boots", new ItemStack(BtwRegistry.PLATE_BOOTS, 1),
            "S S", "S S", 'S', BtwRegistry.SOULFORGED_STEEL);
    }

    private static void addShaped(IForgeRegistry<IRecipe> registry, String name, ItemStack out, Object... params) {
        ShapedOreRecipe recipe = new ShapedOreRecipe(GROUP, out, params);
        recipe.setRegistryName(new ResourceLocation(BtwForgeMod.MOD_ID, name));
        registry.register(recipe);
    }

    private static void addShapeless(IForgeRegistry<IRecipe> registry, String name, ItemStack out, Object... params) {
        ShapelessOreRecipe recipe = new ShapelessOreRecipe(GROUP, out, params);
        recipe.setRegistryName(new ResourceLocation(BtwForgeMod.MOD_ID, name));
        registry.register(recipe);
    }

    private static class DummyDisabledRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
        @Override
        public boolean matches(InventoryCrafting inv, World worldIn) {
            return false;
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inv) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean canFit(int width, int height) {
            return false;
        }

        @Override
        public ItemStack getRecipeOutput() {
            return ItemStack.EMPTY;
        }
    }
}
