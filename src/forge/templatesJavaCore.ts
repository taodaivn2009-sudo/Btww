import type { BtwProjectConfig, GeneratedFile } from './types';

export function generateCoreAndClientJava(config: BtwProjectConfig): GeneratedFile[] {
  const { modId, modName, modVersion, basePackage, rules, enabledAges } = config;
  const srcRoot = `src/main/java/${basePackage.replace(/\./g, '/')}`;

  const btwForgeMod = `package ${basePackage};

import ${basePackage}.common.BtwConfig;
import ${basePackage}.network.BtwNetwork;
import ${basePackage}.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
    modid = BtwForgeMod.MOD_ID,
    name = BtwForgeMod.MOD_NAME,
    version = BtwForgeMod.VERSION,
    acceptedMinecraftVersions = "[1.12.2]"
)
public class BtwForgeMod {
    public static final String MOD_ID = "${modId}";
    public static final String MOD_NAME = "${modName}";
    public static final String VERSION = "${modVersion}";

    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static BtwForgeMod instance;

    @SidedProxy(
        clientSide = "${basePackage}.proxy.ClientProxy",
        serverSide = "${basePackage}.proxy.CommonProxy"
    )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        BtwConfig.load(event.getSuggestedConfigurationFile());
        BtwNetwork.registerPackets();
        proxy.preInit(event);
        LOGGER.info("[{}] Pre-init complete (Ages enabled: Stone={}, Pottery={}, Mechanical={}, Steel={})",
            MOD_NAME,
            BtwConfig.age1StoneEnabled,
            BtwConfig.age2PotteryEnabled,
            BtwConfig.age3MechanicalEnabled,
            BtwConfig.age4SteelEnabled
        );
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
`;

  const btwConfigJava = `package ${basePackage}.common;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class BtwConfig {
    public static boolean age1StoneEnabled = ${enabledAges.age1_stone};
    public static boolean age2PotteryEnabled = ${enabledAges.age2_pottery};
    public static boolean age3MechanicalEnabled = ${enabledAges.age3_mechanical};
    public static boolean age4SteelEnabled = ${enabledAges.age4_steel};

    public static boolean noPunchTrees = ${rules.noPunchTrees};
    public static boolean hardcoreSpawn = ${rules.hardcoreSpawn};
    public static int hardcoreSpawnRadius = ${rules.hardcoreSpawnRadius};
    public static int hungerPenaltyThreshold = ${rules.hungerPenaltyThreshold};
    public static int healthPenaltyThreshold = ${rules.healthPenaltyThreshold};
    public static boolean gloomEnabled = ${rules.gloomEnabled};
    public static float gloomBuildRate = ${rules.gloomBuildRate.toFixed(2)}f;
    public static boolean hardcoreBuckets = ${rules.hardcoreBuckets};
    public static float barkDropChance = ${rules.barkDropChance.toFixed(2)}f;

    public static int kilnCookTicks = ${rules.kilnCookTicks};
    public static int crucibleSmeltTicks = ${rules.crucibleSmeltTicks};
    public static int windmillTorque = ${rules.windmillTorque};
    public static int waterWheelTorque = ${rules.waterWheelTorque};
    public static boolean axleOverloadSnap = ${rules.axleOverloadSnap};
    public static float cropGrowthMultiplier = ${rules.cropGrowthMultiplier.toFixed(2)}f;
    public static int wolfDungIntervalTicks = ${rules.wolfDungIntervalTicks};
    public static boolean hardcoreMobAI = ${rules.hardcoreMobAI};

    private BtwConfig() {}

    public static void load(File configFile) {
        Configuration cfg = new Configuration(configFile);
        try {
            cfg.load();
            noPunchTrees = cfg.getBoolean("noPunchTrees", "survival", noPunchTrees, "Prevent harvesting logs with bare hands");
            hardcoreSpawn = cfg.getBoolean("hardcoreSpawn", "survival", hardcoreSpawn, "Randomize player respawn coordinates on death");
            hardcoreSpawnRadius = cfg.getInt("hardcoreSpawnRadius", "survival", hardcoreSpawnRadius, 100, 10000, "Hardcore spawn scatter radius in blocks");
            hungerPenaltyThreshold = cfg.getInt("hungerPenaltyThreshold", "survival", hungerPenaltyThreshold, 2, 20, "Food level below which penalties apply");
            healthPenaltyThreshold = cfg.getInt("healthPenaltyThreshold", "survival", healthPenaltyThreshold, 2, 20, "Health below which injury penalties apply");
            gloomEnabled = cfg.getBoolean("gloomEnabled", "survival", gloomEnabled, "Enable darkness Gloom fear and dread damage");
            gloomBuildRate = cfg.getFloat("gloomBuildRate", "survival", gloomBuildRate, 0.25f, 3.0f, "Multiplier for Gloom buildup speed");
            hardcoreBuckets = cfg.getBoolean("hardcoreBuckets", "survival", hardcoreBuckets, "Prevent picking up infinite water source blocks with buckets");
            barkDropChance = cfg.getFloat("barkDropChance", "survival", barkDropChance, 0.0f, 1.0f, "Chance to drop tree bark when chopping logs");

            kilnCookTicks = cfg.getInt("kilnCookTicks", "progression", kilnCookTicks, 200, 12000, "Ticks required to fire pottery inside a Kiln");
            crucibleSmeltTicks = cfg.getInt("crucibleSmeltTicks", "progression", crucibleSmeltTicks, 200, 12000, "Ticks required to smelt Soulforged Steel in a Crucible");
            windmillTorque = cfg.getInt("windmillTorque", "mechanical", windmillTorque, 40, 400, "Base mechanical torque output of a Windmill");
            waterWheelTorque = cfg.getInt("waterWheelTorque", "mechanical", waterWheelTorque, 20, 300, "Base mechanical torque output of a Water Wheel");
            axleOverloadSnap = cfg.getBoolean("axleOverloadSnap", "mechanical", axleOverloadSnap, "Snap wooden axles during storms or overload");
            cropGrowthMultiplier = cfg.getFloat("cropGrowthMultiplier", "world", cropGrowthMultiplier, 0.05f, 1.0f, "Probability multiplier allowing vanilla crops to grow");
            wolfDungIntervalTicks = cfg.getInt("wolfDungIntervalTicks", "world", wolfDungIntervalTicks, 1200, 36000, "Average ticks between tamed wolf dung drops");
            hardcoreMobAI = cfg.getBoolean("hardcoreMobAI", "world", hardcoreMobAI, "Enable aggressive BTW-style mob perception and behavior");
        } finally {
            if (cfg.hasChanged()) {
                cfg.save();
            }
        }
    }
}
`;

  const survivalPenaltyMath = `package ${basePackage}.common;

/**
 * Shared deterministic BTW survival math used by both Server-Full authority
 * and Client-Slim HUD presentation.
 */
public final class SurvivalPenaltyMath {
    private SurvivalPenaltyMath() {}

    public static float computeMoveSpeedMultiplier(int hunger, float health) {
        float hungerMult = 1.0f;
        int threshold = BtwConfig.hungerPenaltyThreshold;
        if (hunger <= 0) {
            hungerMult = 0.55f;
        } else if (hunger <= Math.max(2, (int) Math.floor(threshold * 0.35))) {
            hungerMult = 0.72f;
        } else if (hunger <= Math.max(4, (int) Math.floor(threshold * 0.65))) {
            hungerMult = 0.85f;
        } else if (hunger <= threshold) {
            hungerMult = 0.94f;
        }

        float healthMult = 1.0f;
        int hpThreshold = BtwConfig.healthPenaltyThreshold;
        if (health <= 2.0f) {
            healthMult = 0.50f;
        } else if (health <= Math.max(4, (int) Math.floor(hpThreshold * 0.50))) {
            healthMult = 0.70f;
        } else if (health <= hpThreshold) {
            healthMult = 0.86f;
        }

        return Math.min(hungerMult, healthMult);
    }

    public static float computeMiningSpeedMultiplier(int hunger, float health) {
        float hungerMult = 1.0f;
        int threshold = BtwConfig.hungerPenaltyThreshold;
        if (hunger <= 0) {
            hungerMult = 0.45f;
        } else if (hunger <= Math.max(2, (int) Math.floor(threshold * 0.35))) {
            hungerMult = 0.65f;
        } else if (hunger <= Math.max(4, (int) Math.floor(threshold * 0.65))) {
            hungerMult = 0.80f;
        } else if (hunger <= threshold) {
            hungerMult = 0.92f;
        }

        float healthMult = 1.0f;
        int hpThreshold = BtwConfig.healthPenaltyThreshold;
        if (health <= 2.0f) {
            healthMult = 0.40f;
        } else if (health <= Math.max(4, (int) Math.floor(hpThreshold * 0.50))) {
            healthMult = 0.65f;
        } else if (health <= hpThreshold) {
            healthMult = 0.82f;
        }

        return hungerMult * healthMult;
    }

    public static boolean canSprint(int hunger, float health) {
        int hungerCutoff = Math.max(4, (int) Math.floor(BtwConfig.hungerPenaltyThreshold * 0.65));
        int hpCutoff = Math.max(4, (int) Math.floor(BtwConfig.healthPenaltyThreshold * 0.50));
        return hunger > hungerCutoff && health > hpCutoff;
    }

    public static int computeGloomStage(int gloomTicks) {
        if (gloomTicks >= 1620) return 3; // Dread (90%+)
        if (gloomTicks >= 990) return 2;  // Terror (55%+)
        if (gloomTicks >= 360) return 1;  // Gloom (20%+)
        return 0;
    }
}
`;

  const commonProxy = `package ${basePackage}.proxy;

import ${basePackage}.BtwForgeMod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.lang.reflect.Method;

/**
 * Shared proxy used on dedicated servers (Server-Full.jar) and as base for ClientProxy.
 * Safely loads the server-only bootstrap via reflection so Client-Slim.jar never crashes
 * when the server package is stripped out during packaging.
 */
public class CommonProxy {
    public void preInit(FMLPreInitializationEvent event) {
        bootstrapServerModulesIfPresent();
    }

    public void init(FMLInitializationEvent event) {
        // Common recipes & tile entities registered through Forge registry events
    }

    public void postInit(FMLPostInitializationEvent event) {
        // Post-init hook
    }

    private void bootstrapServerModulesIfPresent() {
        try {
            Class<?> bootstrap = Class.forName("${basePackage}.server.ServerModuleBootstrap");
            Method registerMethod = bootstrap.getMethod("registerAll");
            registerMethod.invoke(null);
            BtwForgeMod.LOGGER.info("[{}] Server-Full gameplay engines registered.", BtwForgeMod.MOD_NAME);
        } catch (ClassNotFoundException ignored) {
            BtwForgeMod.LOGGER.info("[{}] Running in Client-Slim distribution (server engines delegated to remote host).", BtwForgeMod.MOD_NAME);
        } catch (Exception ex) {
            BtwForgeMod.LOGGER.error("Failed to initialize ServerModuleBootstrap", ex);
        }
    }
}
`;

  const clientProxy = `package ${basePackage}.proxy;

import ${basePackage}.client.ClientModelRegistrar;
import ${basePackage}.client.HudPenaltyOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * Included exclusively in Client-Slim.jar (stripped from Server-Full.jar).
 */
public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(new ClientModelRegistrar());
        MinecraftForge.EVENT_BUS.register(new HudPenaltyOverlay());
    }
}
`;

  const creativeTab = `package ${basePackage}.registry;

import ${basePackage}.BtwForgeMod;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class ModCreativeTab extends CreativeTabs {
    public static final ModCreativeTab INSTANCE = new ModCreativeTab();

    private ModCreativeTab() {
        super(BtwForgeMod.MOD_ID);
    }

    @Override
    public ItemStack createIcon() {
        return BtwRegistry.FLINT_HATCHET != null
            ? new ItemStack(BtwRegistry.FLINT_HATCHET)
            : new ItemStack(Items.FLINT);
    }
}
`;

  const btwRegistry = `package ${basePackage}.registry;

import ${basePackage}.BtwForgeMod;
import ${basePackage}.block.BlockBrickOven;
import ${basePackage}.block.BlockCampfire;
import ${basePackage}.block.BlockCauldron;
import ${basePackage}.block.BlockCrucible;
import ${basePackage}.block.BlockGearbox;
import ${basePackage}.block.BlockKiln;
import ${basePackage}.block.BlockMechanicalAxle;
import ${basePackage}.block.BlockMillStone;
import ${basePackage}.block.TileBtwProcessor;
import ${basePackage}.block.TileMechanicalAxle;
import ${basePackage}.item.ItemFlintHatchet;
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

/**
 * Shared registry present in BOTH Client-Slim.jar and Server-Full.jar
 * so Block/Item numeric IDs match 100% during Forge handshake.
 */
@Mod.EventBusSubscriber(modid = BtwForgeMod.MOD_ID)
public final class BtwRegistry {
    private static final List<Block> REGISTERED_BLOCKS = new ArrayList<>();
    private static final List<Item> REGISTERED_ITEMS = new ArrayList<>();

    // Age 1: Stone & Hardcore Survival
    public static Block CAMPFIRE;
    public static Item FLINT_HATCHET;
    public static Item BARK;
    public static Item SAWDUST;

    // Age 2: Pottery & Fire
    public static Block BRICK_OVEN;
    public static Block KILN_BRICK;
    public static Block CAULDRON;
    public static Item UNFIRED_URN;
    public static Item FIRED_URN;
    public static Item HEMP_FIBER;
    public static Item TANNED_LEATHER;
    public static Item DUNG;

    // Age 3: Mechanical Power
    public static Block AXLE;
    public static Block GEARBOX;
    public static Block MILL_STONE;
    public static Item WINDMILL_SAIL;

    // Age 4: Soulforged Steel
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
`;

  const btwNetwork = `package ${basePackage}.network;

import ${basePackage}.BtwForgeMod;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class BtwNetwork {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(BtwForgeMod.MOD_ID);
    private static int nextPacketId = 0;

    private BtwNetwork() {}

    public static void registerPackets() {
        CHANNEL.registerMessage(
            PacketSyncSurvivalState.Handler.class,
            PacketSyncSurvivalState.class,
            nextPacketId++,
            Side.CLIENT
        );
    }

    public static void sendSurvivalState(EntityPlayerMP player, int gloomTicks, float moveMult, float mineMult) {
        CHANNEL.sendTo(new PacketSyncSurvivalState(gloomTicks, moveMult, mineMult), player);
    }
}
`;

  const packetSync = `package ${basePackage}.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.lang.reflect.Method;

/**
 * Lightweight Server -> Client packet synchronizing BTW Gloom and movement/mining penalties.
 */
public class PacketSyncSurvivalState implements IMessage {
    public int gloomTicks;
    public float moveMultiplier;
    public float mineMultiplier;

    public PacketSyncSurvivalState() {}

    public PacketSyncSurvivalState(int gloomTicks, float moveMultiplier, float mineMultiplier) {
        this.gloomTicks = gloomTicks;
        this.moveMultiplier = moveMultiplier;
        this.mineMultiplier = mineMultiplier;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.gloomTicks = buf.readInt();
        this.moveMultiplier = buf.readFloat();
        this.mineMultiplier = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.gloomTicks);
        buf.writeFloat(this.moveMultiplier);
        buf.writeFloat(this.mineMultiplier);
    }

    public static class Handler implements IMessageHandler<PacketSyncSurvivalState, IMessage> {
        @Override
        public IMessage onMessage(PacketSyncSurvivalState message, MessageContext ctx) {
            try {
                Class<?> cache = Class.forName("${basePackage}.client.ClientSurvivalCache");
                Method update = cache.getMethod("update", int.class, float.class, float.class);
                update.invoke(null, message.gloomTicks, message.moveMultiplier, message.mineMultiplier);
            } catch (Exception ignored) {
                // Ignored safely on server side
            }
            return null;
        }
    }
}
`;

  const clientSurvivalCache = `package ${basePackage}.client;

/**
 * Client-Slim state store updated by Server-Full packets.
 */
public final class ClientSurvivalCache {
    private static volatile int gloomTicks = 0;
    private static volatile float moveMultiplier = 1.0f;
    private static volatile float mineMultiplier = 1.0f;

    private ClientSurvivalCache() {}

    public static void update(int gloom, float moveMult, float mineMult) {
        gloomTicks = Math.max(0, gloom);
        moveMultiplier = moveMult;
        mineMultiplier = mineMult;
    }

    public static int getGloomTicks() {
        return gloomTicks;
    }

    public static float getMoveMultiplier() {
        return moveMultiplier;
    }

    public static float getMineMultiplier() {
        return mineMultiplier;
    }
}
`;

  const clientModelRegistrar = `package ${basePackage}.client;

import ${basePackage}.registry.BtwRegistry;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Client-Slim only model binder. Excluded from Server-Full.jar.
 */
public class ClientModelRegistrar {
    @SubscribeEvent
    public void onModelRegister(ModelRegistryEvent event) {
        for (Item item : BtwRegistry.getRegisteredItems()) {
            if (item.getRegistryName() != null) {
                ModelLoader.setCustomModelResourceLocation(
                    item,
                    0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory")
                );
            }
        }
    }
}
`;

  const hudPenaltyOverlay = `package ${basePackage}.client;

import ${basePackage}.common.SurvivalPenaltyMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Client-Slim HUD rendering BTW Hunger/Health penalties and darkness Gloom vignette.
 */
public class HudPenaltyOverlay {
    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null || player.isCreative() || player.isSpectator()) {
            return;
        }

        ScaledResolution res = event.getResolution();
        int width = res.getScaledWidth();
        int height = res.getScaledHeight();

        int gloomStage = SurvivalPenaltyMath.computeGloomStage(ClientSurvivalCache.getGloomTicks());
        if (gloomStage > 0) {
            int alpha = gloomStage == 3 ? 135 : (gloomStage == 2 ? 85 : 40);
            int color = (alpha << 24) | 0x05050A;
            Gui.drawRect(0, 0, width, 18, color);
            Gui.drawRect(0, height - 18, width, height, color);
        }

        float moveMult = ClientSurvivalCache.getMoveMultiplier();
        float mineMult = ClientSurvivalCache.getMineMultiplier();
        if (moveMult < 0.99f || mineMult < 0.99f || gloomStage > 0) {
            String status = buildStatusLabel(moveMult, mineMult, gloomStage);
            int textWidth = mc.fontRenderer.getStringWidth(status);
            int x = (width - textWidth) / 2;
            int y = height - 54;
            mc.fontRenderer.drawStringWithShadow(status, x, y, gloomStage >= 2 ? 0xEF4444 : 0xF59E0B);
        }
    }

    private String buildStatusLabel(float moveMult, float mineMult, int gloomStage) {
        StringBuilder sb = new StringBuilder();
        if (moveMult < 0.99f) {
            sb.append("Speed ").append(Math.round(moveMult * 100)).append("%");
        }
        if (mineMult < 0.99f) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append("Dig ").append(Math.round(mineMult * 100)).append("%");
        }
        if (gloomStage > 0) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(gloomStage == 3 ? "DREAD" : (gloomStage == 2 ? "TERROR" : "GLOOM"));
        }
        return sb.toString();
    }
}
`;

  return [
    {
      path: `${srcRoot}/BtwForgeMod.java`,
      content: btwForgeMod,
      language: 'java',
      target: 'both',
      age: 'core',
      description: 'Điểm vào @Mod Forge 1.12.2 khởi tạo chung cho cả Client-Slim và Server-Full',
    },
    {
      path: `${srcRoot}/common/BtwConfig.java`,
      content: btwConfigJava,
      language: 'java',
      target: 'both',
      age: 'core',
      description: 'Cấu hình cân bằng BTW đồng bộ từ Studio vào file .cfg của Forge 1.12.2',
    },
    {
      path: `${srcRoot}/common/SurvivalPenaltyMath.java`,
      content: survivalPenaltyMath,
      language: 'java',
      target: 'both',
      age: 'age1_stone',
      description: 'Công thức chuẩn tính phạt Đói, Chấn thương và mức độ bóng tối Gloom',
    },
    {
      path: `${srcRoot}/proxy/CommonProxy.java`,
      content: commonProxy,
      language: 'java',
      target: 'both',
      age: 'core',
      description: 'Proxy dùng chung tự nạp ServerModuleBootstrap bằng reflection an toàn',
    },
    {
      path: `${srcRoot}/proxy/ClientProxy.java`,
      content: clientProxy,
      language: 'java',
      target: 'client-slim',
      age: 'core',
      description: 'Proxy phía Client đăng ký Model và HUD (bị cắt khỏi Server-Full.jar)',
    },
    {
      path: `${srcRoot}/registry/ModCreativeTab.java`,
      content: creativeTab,
      language: 'java',
      target: 'both',
      age: 'core',
      description: 'Tab Creative chung cho vật phẩm & khối Better Than Wolves',
    },
    {
      path: `${srcRoot}/registry/BtwRegistry.java`,
      content: btwRegistry,
      language: 'java',
      target: 'both',
      age: 'core',
      description: 'Đăng ký toàn bộ Block, Item và TileEntity dùng chung để khớp ID Client-Server',
    },
    {
      path: `${srcRoot}/network/BtwNetwork.java`,
      content: btwNetwork,
      language: 'java',
      target: 'both',
      age: 'core',
      description: 'Kênh SimpleNetworkWrapper đồng bộ trạng thái sinh tồn từ Server sang Client',
    },
    {
      path: `${srcRoot}/network/PacketSyncSurvivalState.java`,
      content: packetSync,
      language: 'java',
      target: 'both',
      age: 'age1_stone',
      description: 'Gói tin gọn đồng bộ Gloom, tốc độ di chuyển và tốc độ đào',
    },
    {
      path: `${srcRoot}/client/ClientSurvivalCache.java`,
      content: clientSurvivalCache,
      language: 'java',
      target: 'client-slim',
      age: 'age1_stone',
      description: 'Bộ đệm trạng thái phía Client-Slim nhận từ Server-Full',
    },
    {
      path: `${srcRoot}/client/ClientModelRegistrar.java`,
      content: clientModelRegistrar,
      language: 'java',
      target: 'client-slim',
      age: 'core',
      description: 'Gắn ModelResourceLocation cho toàn bộ vật phẩm và khối trên Client-Slim',
    },
    {
      path: `${srcRoot}/client/HudPenaltyOverlay.java`,
      content: hudPenaltyOverlay,
      language: 'java',
      target: 'client-slim',
      age: 'age1_stone',
      description: 'Hiển thị thanh cảnh báo phạt tốc độ và hiệu ứng tối viền Gloom phía Client',
    },
  ];
}
