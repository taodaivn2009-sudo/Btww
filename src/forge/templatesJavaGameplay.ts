import type { BtwProjectConfig, GeneratedFile } from './types';

export function generateGameplayJava(config: BtwProjectConfig): GeneratedFile[] {
  const { basePackage } = config;
  const srcRoot = `src/main/java/${basePackage.replace(/\./g, '/')}`;

  const itemFlintHatchet = `package ${basePackage}.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraftforge.common.util.EnumHelper;

/**
 * Age 1 early survival tool required to chop trees and harvest bark.
 */
public class ItemFlintHatchet extends ItemAxe {
    public static final Item.ToolMaterial FLINT_MAT = EnumHelper.addToolMaterial(
        "BTW_FLINT", 1, 64, 3.5f, 1.5f, 5
    );

    public ItemFlintHatchet() {
        super(FLINT_MAT, 5.0f, -3.1f);
    }
}
`;

  const blockCampfire = `package ${basePackage}.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockCampfire extends Block {
    public static final PropertyBool LIT = PropertyBool.create("lit");

    public BlockCampfire() {
        super(Material.WOOD);
        setHardness(1.2f);
        setDefaultState(this.blockState.getBaseState().withProperty(LIT, Boolean.FALSE));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, LIT);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(LIT, (meta & 1) == 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(LIT) ? 1 : 0;
    }

    @Override
    public int getLightValue(IBlockState state) {
        return state.getValue(LIT) ? 14 : 0;
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack held = playerIn.getHeldItem(hand);
        if (!worldIn.isRemote && !state.getValue(LIT) && held.getItem() == Items.FLINT_AND_STEEL) {
            worldIn.setBlockState(pos, state.withProperty(LIT, Boolean.TRUE), 3);
            held.damageItem(1, playerIn);
            return true;
        }
        return false;
    }
}
`;

  const tileBtwProcessor = `package ${basePackage}.block;

import ${basePackage}.common.BtwConfig;
import ${basePackage}.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;

/**
 * Shared processor TileEntity backing Brick Oven, Kiln, Cauldron, and Crucible.
 * Heavy processing executes strictly on the logical server (!world.isRemote).
 */
public class TileBtwProcessor extends TileEntity implements ITickable {
    private int cookProgress = 0;
    private ItemStack inputStack = ItemStack.EMPTY;
    private ItemStack outputStack = ItemStack.EMPTY;

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }
        if (inputStack.isEmpty()) {
            cookProgress = 0;
            return;
        }

        Block below = world.getBlockState(pos.down()).getBlock();
        boolean hasFireBelow = below == Blocks.FIRE || below == BtwRegistry.CAMPFIRE;
        if (!hasFireBelow) {
            if (cookProgress > 0) cookProgress--;
            return;
        }

        Block self = world.getBlockState(pos).getBlock();
        int targetTicks = (self == BtwRegistry.CRUCIBLE)
            ? BtwConfig.crucibleSmeltTicks
            : BtwConfig.kilnCookTicks;

        cookProgress++;
        if (cookProgress >= targetTicks) {
            cookProgress = 0;
            ItemStack result = resolveRecipe(self, inputStack);
            if (!result.isEmpty() && outputStack.isEmpty()) {
                inputStack.shrink(1);
                outputStack = result;
                markDirty();
            }
        }
    }

    private ItemStack resolveRecipe(Block machine, ItemStack input) {
        if (machine == BtwRegistry.KILN_BRICK && input.getItem() == BtwRegistry.UNFIRED_URN) {
            return new ItemStack(BtwRegistry.FIRED_URN);
        }
        if (machine == BtwRegistry.CRUCIBLE && input.getItem() == Items.IRON_INGOT) {
            return new ItemStack(BtwRegistry.SOULFORGED_STEEL);
        }
        if ((machine == BtwRegistry.BRICK_OVEN || machine == BtwRegistry.CAULDRON)
            && input.getItem() == Items.BEEF) {
            return new ItemStack(Items.COOKED_BEEF);
        }
        return ItemStack.EMPTY;
    }

    public boolean insertItem(ItemStack stack) {
        if (inputStack.isEmpty() && !stack.isEmpty()) {
            inputStack = stack.copy();
            inputStack.setCount(1);
            markDirty();
            return true;
        }
        return false;
    }

    public ItemStack extractOutput() {
        ItemStack out = outputStack;
        outputStack = ItemStack.EMPTY;
        markDirty();
        return out;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("CookProgress", cookProgress);
        compound.setTag("Input", inputStack.writeToNBT(new NBTTagCompound()));
        compound.setTag("Output", outputStack.writeToNBT(new NBTTagCompound()));
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        cookProgress = compound.getInteger("CookProgress");
        inputStack = new ItemStack(compound.getCompoundTag("Input"));
        outputStack = new ItemStack(compound.getCompoundTag("Output"));
    }
}
`;

  const makeProcessorBlock = (className: string, material: string, hardness: string) => `package ${basePackage}.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class ${className} extends Block {
    public ${className}() {
        super(Material.${material});
        setHardness(${hardness}f);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileBtwProcessor();
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (worldIn.isRemote) {
            return true;
        }
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileBtwProcessor) {
            TileBtwProcessor processor = (TileBtwProcessor) te;
            ItemStack out = processor.extractOutput();
            if (!out.isEmpty()) {
                playerIn.addItemStackToInventory(out);
                return true;
            }
            ItemStack held = playerIn.getHeldItem(hand);
            if (!held.isEmpty() && processor.insertItem(held)) {
                held.shrink(1);
                return true;
            }
        }
        return false;
    }
}
`;

  const tileMechanicalAxle = `package ${basePackage}.block;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TileMechanicalAxle extends TileEntity {
    private int currentTorque = 0;

    public int getCurrentTorque() {
        return currentTorque;
    }

    public void setCurrentTorque(int torque) {
        if (this.currentTorque != torque) {
            this.currentTorque = torque;
            markDirty();
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("Torque", currentTorque);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        this.currentTorque = compound.getInteger("Torque");
    }
}
`;

  const blockMechanicalAxle = `package ${basePackage}.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BlockMechanicalAxle extends Block {
    public static final PropertyBool POWERED = PropertyBool.create("powered");

    public BlockMechanicalAxle() {
        super(Material.WOOD);
        setHardness(1.5f);
        setDefaultState(this.blockState.getBaseState().withProperty(POWERED, Boolean.FALSE));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, POWERED);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(POWERED, (meta & 1) == 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(POWERED) ? 1 : 0;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileMechanicalAxle();
    }
}
`;

  const blockGearbox = `package ${basePackage}.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockGearbox extends Block {
    public BlockGearbox() {
        super(Material.WOOD);
        setHardness(2.0f);
    }
}
`;

  const blockMillStone = `package ${basePackage}.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockMillStone extends Block {
    public BlockMillStone() {
        super(Material.ROCK);
        setHardness(3.5f);
    }
}
`;

  const serverBootstrap = `package ${basePackage}.server;

import ${basePackage}.common.BtwConfig;
import net.minecraftforge.common.MinecraftForge;

/**
 * Server-Full only entry point. Excluded completely from Client-Slim.jar.
 */
public final class ServerModuleBootstrap {
    private ServerModuleBootstrap() {}

    public static void registerAll() {
        if (BtwConfig.age1StoneEnabled) {
            MinecraftForge.EVENT_BUS.register(new HardcoreSurvivalHandler());
            MinecraftForge.EVENT_BUS.register(new SurvivalPenaltyHandler());
            MinecraftForge.EVENT_BUS.register(new GloomSystemHandler());
            MinecraftForge.EVENT_BUS.register(new HardcoreSpawnHandler());
        }
        if (BtwConfig.age2PotteryEnabled || BtwConfig.age4SteelEnabled) {
            MinecraftForge.EVENT_BUS.register(new HardcoreFarmingAndMobHandler());
        }
        if (BtwConfig.age3MechanicalEnabled) {
            MinecraftForge.EVENT_BUS.register(new MechanicalNetworkEngine());
        }
    }
}
`;

  const hardcoreSurvivalHandler = `package ${basePackage}.server;

import ${basePackage}.common.BtwConfig;
import ${basePackage}.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Server-Full: Enforces Age 1 Better Than Wolves core survival laws
 * (No punching trees, bark/sawdust log drops, and Hardcore Buckets).
 */
public class HardcoreSurvivalHandler {
    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player == null || player.isCreative()) {
            return;
        }
        Block block = event.getState().getBlock();
        ItemStack held = player.getHeldItemMainhand();
        if (BtwConfig.noPunchTrees && block instanceof BlockLog && !(held.getItem() instanceof ItemAxe)) {
            event.setNewSpeed(0.0f);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        if (event.getWorld().isRemote) {
            return;
        }
        Block block = event.getState().getBlock();
        if (block instanceof BlockLog && event.getHarvester() != null) {
            if (event.getWorld().rand.nextFloat() < BtwConfig.barkDropChance) {
                event.getDrops().add(new ItemStack(BtwRegistry.BARK, 1));
            }
            if (event.getWorld().rand.nextFloat() < 0.5f) {
                event.getDrops().add(new ItemStack(BtwRegistry.SAWDUST, 1));
            }
        }
    }

    @SubscribeEvent
    public void onFillBucket(FillBucketEvent event) {
        if (!BtwConfig.hardcoreBuckets || event.getWorld().isRemote) {
            return;
        }
        RayTraceResult target = event.getTarget();
        if (target == null || target.typeOfHit != RayTraceResult.Type.BLOCK) {
            return;
        }
        World world = event.getWorld();
        BlockPos pos = target.getBlockPos();
        if (world.getBlockState(pos).getMaterial() == Material.WATER) {
            event.setCanceled(true);
        }
    }
}
`;

  const survivalPenaltyHandler = `package ${basePackage}.server;

import ${basePackage}.common.SurvivalPenaltyMath;
import ${basePackage}.network.BtwNetwork;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.UUID;

/**
 * Server-Full: Applies authoritative Hunger & Injury movement/mining penalties.
 */
public class SurvivalPenaltyHandler {
    private static final UUID PENALTY_SPEED_UUID = UUID.fromString("92f4603a-7bc2-46c0-a31b-2970b6c8b112");

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        if (event.player.ticksExisted % 10 != 0) {
            return;
        }
        EntityPlayer player = event.player;
        if (player.isCreative() || player.isSpectator()) {
            clearModifier(player);
            return;
        }

        int hunger = player.getFoodStats().getFoodLevel();
        float health = player.getHealth();
        float moveMult = SurvivalPenaltyMath.computeMoveSpeedMultiplier(hunger, health);
        float mineMult = SurvivalPenaltyMath.computeMiningSpeedMultiplier(hunger, health);

        if (!SurvivalPenaltyMath.canSprint(hunger, health) && player.isSprinting()) {
            player.setSprinting(false);
        }

        applyMoveModifier(player, moveMult - 1.0f);

        if (player instanceof EntityPlayerMP) {
            int gloom = GloomSystemHandler.getPlayerGloom(player.getUniqueID());
            BtwNetwork.sendSurvivalState((EntityPlayerMP) player, gloom, moveMult, mineMult);
        }
    }

    @SubscribeEvent
    public void onMiningSpeed(PlayerEvent.BreakSpeed event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player == null || player.isCreative()) {
            return;
        }
        float mineMult = SurvivalPenaltyMath.computeMiningSpeedMultiplier(
            player.getFoodStats().getFoodLevel(),
            player.getHealth()
        );
        if (mineMult < 1.0f) {
            event.setNewSpeed(event.getNewSpeed() * mineMult);
        }
    }

    private void applyMoveModifier(EntityPlayer player, float delta) {
        IAttributeInstance attr = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        AttributeModifier existing = attr.getModifier(PENALTY_SPEED_UUID);
        if (existing != null) {
            attr.removeModifier(existing);
        }
        if (delta < -0.01f) {
            attr.applyModifier(new AttributeModifier(PENALTY_SPEED_UUID, "btw_survival_penalty", delta, 2));
        }
    }

    private void clearModifier(EntityPlayer player) {
        IAttributeInstance attr = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        AttributeModifier existing = attr.getModifier(PENALTY_SPEED_UUID);
        if (existing != null) {
            attr.removeModifier(existing);
        }
    }
}
`;

  const gloomSystemHandler = `package ${basePackage}.server;

import ${basePackage}.common.BtwConfig;
import ${basePackage}.common.SurvivalPenaltyMath;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-Full: Tracks complete darkness accumulation (Gloom -> Terror -> Dread).
 */
public class GloomSystemHandler {
    private static final DamageSource GLOOM_DAMAGE = new DamageSource("btw_gloom").setDamageBypassesArmor();
    private static final Map<UUID, Integer> PLAYER_GLOOM = new ConcurrentHashMap<>();

    public static int getPlayerGloom(UUID uuid) {
        Integer value = PLAYER_GLOOM.get(uuid);
        return value == null ? 0 : value;
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!BtwConfig.gloomEnabled || event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        EntityPlayer player = event.player;
        if (player.isCreative() || player.isSpectator()) {
            PLAYER_GLOOM.remove(player.getUniqueID());
            return;
        }

        BlockPos pos = new BlockPos(player.posX, player.posY + 1.0, player.posZ);
        int light = player.world.getLight(pos, true);
        int current = getPlayerGloom(player.getUniqueID());

        if (light <= 1) {
            int step = Math.max(1, Math.round(BtwConfig.gloomBuildRate * (light == 0 ? 2.0f : 1.0f)));
            current = Math.min(2000, current + step);
        } else {
            current = Math.max(0, current - 6);
        }
        PLAYER_GLOOM.put(player.getUniqueID(), current);

        int stage = SurvivalPenaltyMath.computeGloomStage(current);
        if (stage >= 2 && player.ticksExisted % 60 == 0) {
            player.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 80, 0, true, false));
        }
        if (stage >= 3 && player.ticksExisted % 40 == 0) {
            player.attackEntityFrom(GLOOM_DAMAGE, 2.0f);
        }
    }
}
`;

  const hardcoreSpawnHandler = `package ${basePackage}.server;

import ${basePackage}.common.BtwConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import java.util.Random;

/**
 * Server-Full: Hardcore Spawn scatters respawning players across the configured radius.
 */
public class HardcoreSpawnHandler {
    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!BtwConfig.hardcoreSpawn || event.isEndConquered() || event.player.world.isRemote) {
            return;
        }
        EntityPlayer player = event.player;
        World world = player.world;
        Random rand = world.rand;

        int radius = BtwConfig.hardcoreSpawnRadius;
        double angle = rand.nextDouble() * Math.PI * 2.0;
        double dist = (0.35 + rand.nextDouble() * 0.65) * radius;

        int targetX = world.getSpawnPoint().getX() + (int) Math.round(Math.cos(angle) * dist);
        int targetZ = world.getSpawnPoint().getZ() + (int) Math.round(Math.sin(angle) * dist);
        BlockPos top = world.getTopSolidOrLiquidBlock(new BlockPos(targetX, 64, targetZ));

        player.setPositionAndUpdate(top.getX() + 0.5, top.getY() + 1.0, top.getZ() + 0.5);
    }
}
`;

  const mechanicalNetworkEngine = `package ${basePackage}.server;

import ${basePackage}.block.BlockMechanicalAxle;
import ${basePackage}.block.TileMechanicalAxle;
import ${basePackage}.common.BtwConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Server-Full: Evaluates Age 3 Mechanical Power torque and storm overload snapping.
 */
public class MechanicalNetworkEngine {
    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) {
            return;
        }
        World world = event.world;
        if (world.getTotalWorldTime() % 20 != 0) {
            return;
        }

        boolean storming = world.isThundering();
        int baseTorque = storming
            ? Math.round(BtwConfig.windmillTorque * 1.85f)
            : (world.isRaining() ? Math.round(BtwConfig.windmillTorque * 1.25f) : BtwConfig.windmillTorque);

        for (int i = 0; i < world.loadedTileEntityList.size(); i++) {
            TileEntity te = world.loadedTileEntityList.get(i);
            if (!(te instanceof TileMechanicalAxle)) {
                continue;
            }
            TileMechanicalAxle axle = (TileMechanicalAxle) te;
            BlockPos pos = axle.getPos();
            if (BtwConfig.axleOverloadSnap && storming && world.canSeeSky(pos.up())) {
                world.destroyBlock(pos, true);
                continue;
            }
            axle.setCurrentTorque(baseTorque);
            IBlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof BlockMechanicalAxle && !state.getValue(BlockMechanicalAxle.POWERED)) {
                world.setBlockState(pos, state.withProperty(BlockMechanicalAxle.POWERED, Boolean.TRUE), 3);
            }
        }
    }
}
`;

  const farmingAndMobHandler = `package ${basePackage}.server;

import ${basePackage}.common.BtwConfig;
import ${basePackage}.registry.BtwRegistry;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Server-Full: Slows vanilla crop growth, spawns tamed wolf dung, and buffs mob perception.
 */
public class HardcoreFarmingAndMobHandler {
    @SubscribeEvent
    public void onCropGrow(BlockEvent.CropGrowEvent.Pre event) {
        if (event.getWorld().isRemote) {
            return;
        }
        if (event.getWorld().rand.nextFloat() > BtwConfig.cropGrowthMultiplier) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }
        if (event.getEntityLiving() instanceof EntityWolf) {
            EntityWolf wolf = (EntityWolf) event.getEntityLiving();
            if (wolf.isTamed() && wolf.world.rand.nextInt(Math.max(200, BtwConfig.wolfDungIntervalTicks)) == 0) {
                EntityItem dung = new EntityItem(
                    wolf.world,
                    wolf.posX,
                    wolf.posY,
                    wolf.posZ,
                    new ItemStack(BtwRegistry.DUNG, 1)
                );
                wolf.world.spawnEntity(dung);
            }
        }
    }

    @SubscribeEvent
    public void onMobSpawn(EntityJoinWorldEvent event) {
        if (!BtwConfig.hardcoreMobAI || event.getWorld().isRemote) {
            return;
        }
        if (event.getEntity() instanceof EntityMob) {
            EntityMob mob = (EntityMob) event.getEntity();
            IAttributeInstance followRange = mob.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE);
            if (followRange != null && followRange.getBaseValue() < 32.0) {
                followRange.setBaseValue(32.0);
            }
        }
    }
}
`;

  const files: GeneratedFile[] = [
    {
      path: `${srcRoot}/item/ItemFlintHatchet.java`,
      content: itemFlintHatchet,
      language: 'java',
      target: 'both',
      age: 'age1_stone',
      description: 'Công cụ Rìu đá lửa đầu game bắt buộc để chặt gỗ và tách vỏ cây',
    },
    {
      path: `${srcRoot}/block/BlockCampfire.java`,
      content: blockCampfire,
      language: 'java',
      target: 'both',
      age: 'age1_stone',
      description: 'Khối Lửa trại có trạng thái đốt LIT và nguồn sáng 14',
    },
    {
      path: `${srcRoot}/block/TileBtwProcessor.java`,
      content: tileBtwProcessor,
      language: 'java',
      target: 'both',
      age: 'age2_pottery',
      description: 'TileEntity xử lý nung gốm Kiln, nấu Cauldron và luyện thép Crucible trên lửa',
    },
    {
      path: `${srcRoot}/block/BlockBrickOven.java`,
      content: makeProcessorBlock('BlockBrickOven', 'ROCK', '2.5'),
      language: 'java',
      target: 'both',
      age: 'age2_pottery',
      description: 'Khối Lò nướng gạch (Brick Oven) thời kỳ 2',
    },
    {
      path: `${srcRoot}/block/BlockKiln.java`,
      content: makeProcessorBlock('BlockKiln', 'ROCK', '3.0'),
      language: 'java',
      target: 'both',
      age: 'age2_pottery',
      description: 'Khối Lò nung gốm (Kiln) biến đất sét sống thành gốm chín',
    },
    {
      path: `${srcRoot}/block/BlockCauldron.java`,
      content: makeProcessorBlock('BlockCauldron', 'IRON', '3.0'),
      language: 'java',
      target: 'both',
      age: 'age2_pottery',
      description: 'Khối Vạc đun (Cauldron) nấu nướng và chế biến trên lửa',
    },
    {
      path: `${srcRoot}/block/TileMechanicalAxle.java`,
      content: tileMechanicalAxle,
      language: 'java',
      target: 'both',
      age: 'age3_mechanical',
      description: 'TileEntity lưu trữ mô-men xoắn truyền qua Trục Axle',
    },
    {
      path: `${srcRoot}/block/BlockMechanicalAxle.java`,
      content: blockMechanicalAxle,
      language: 'java',
      target: 'both',
      age: 'age3_mechanical',
      description: 'Khối Trục truyền động cơ khí (Wooden Axle)',
    },
    {
      path: `${srcRoot}/block/BlockGearbox.java`,
      content: blockGearbox,
      language: 'java',
      target: 'both',
      age: 'age3_mechanical',
      description: 'Khối Hộp số (Gearbox) phân phối lực cơ khí',
    },
    {
      path: `${srcRoot}/block/BlockMillStone.java`,
      content: blockMillStone,
      language: 'java',
      target: 'both',
      age: 'age3_mechanical',
      description: 'Khối Cối xay đá (Mill Stone) nghiền nguyên liệu bằng năng lượng cơ khí',
    },
    {
      path: `${srcRoot}/block/BlockCrucible.java`,
      content: makeProcessorBlock('BlockCrucible', 'ROCK', '4.0'),
      language: 'java',
      target: 'both',
      age: 'age4_steel',
      description: 'Khối Nồi nấu Crucible luyện Thép Soulforged thời kỳ 4',
    },
    // Server-Full ONLY gameplay engines (stripped out of Client-Slim.jar)
    {
      path: `${srcRoot}/server/ServerModuleBootstrap.java`,
      content: serverBootstrap,
      language: 'java',
      target: 'server-full',
      age: 'core',
      description: 'Bộ khởi chạy độc quyền cho Server-Full.jar (bị cắt khỏi Client-Slim)',
    },
    {
      path: `${srcRoot}/server/HardcoreSurvivalHandler.java`,
      content: hardcoreSurvivalHandler,
      language: 'java',
      target: 'server-full',
      age: 'age1_stone',
      description: 'Động cơ chặn đấm cây bằng tay, rơi vỏ cây/mùn cưa và cấm múc nước vô hạn',
    },
    {
      path: `${srcRoot}/server/SurvivalPenaltyHandler.java`,
      content: survivalPenaltyHandler,
      language: 'java',
      target: 'server-full',
      age: 'age1_stone',
      description: 'Động cơ tính phạt tốc độ chạy/đào theo Đói & Máu, đồng bộ về Client-Slim',
    },
    {
      path: `${srcRoot}/server/GloomSystemHandler.java`,
      content: gloomSystemHandler,
      language: 'java',
      target: 'server-full',
      age: 'age1_stone',
      description: 'Động cơ Gloom tích tụ nỗi sợ trong bóng tối và gây sát thương Dread',
    },
    {
      path: `${srcRoot}/server/HardcoreSpawnHandler.java`,
      content: hardcoreSpawnHandler,
      language: 'java',
      target: 'server-full',
      age: 'age1_stone',
      description: 'Động cơ Hardcore Spawn đưa người chơi hồi sinh ngẫu nhiên xa điểm cũ',
    },
    {
      path: `${srcRoot}/server/MechanicalNetworkEngine.java`,
      content: mechanicalNetworkEngine,
      language: 'java',
      target: 'server-full',
      age: 'age3_mechanical',
      description: 'Động cơ tính mô-men xoắn Cối xay gió/Nước và bẻ gãy trục khi gặp bão',
    },
    {
      path: `${srcRoot}/server/HardcoreFarmingAndMobHandler.java`,
      content: farmingAndMobHandler,
      language: 'java',
      target: 'server-full',
      age: 'age2_pottery',
      description: 'Kiểm soát nông nghiệp chậm, sói tạo phân Dung và tăng tầm phát hiện quái vật',
    },
  ];

  return files;
}
