package dev.polv.xcraft.forge.fml;

import dev.polv.xcraft.forge.Config;
import dev.polv.xcraft.forge.ServerThread;
import dev.polv.xcraft.forge.TestCapture;
import dev.polv.xcraft.forge.Xcraft;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerPickupXpEvent;
import net.minecraftforge.event.world.BlockEvent;
//? if >=1.9 {
import net.minecraft.inventory.EntityEquipmentSlot;
//?}
//? if >=1.8 {
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
//?} else {
/*import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
*///?}

import java.util.ArrayList;
import java.util.List;

/** The multipliers, as Forge event handlers (no mixins or coremods needed on these versions). */
public class Events {

	/**
	 * Ore drops and per-block multipliers: Forge fires this for the normal drop call and (with isSilkTouching) for
	 * Silk Touch, which is never multiplied.
	 */
	@SubscribeEvent(priority = EventPriority.LOW)
	public void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
		//? if >=1.9 {
		EntityPlayer harvester = event.getHarvester();
		boolean silkTouch = event.isSilkTouching();
		Block block = event.getState().getBlock();
		List<ItemStack> drops = event.getDrops();
		//?} else if >=1.8 {
		/*EntityPlayer harvester = event.harvester;
		boolean silkTouch = event.isSilkTouching;
		Block block = event.state.getBlock();
		List<ItemStack> drops = event.drops;
		*///?} else {
		/*EntityPlayer harvester = event.harvester;
		boolean silkTouch = event.isSilkTouching;
		Block block = event.block;
		List<ItemStack> drops = event.drops;
		*///?}
		if (harvester == null || silkTouch) return;
		String id = blockId(block);
		boolean ore = id.endsWith("_ore");
		double multiplier = Config.blockMultiplier(ore, id);
		if (multiplier == 1) return;
		Item blockItem = Item.getItemFromBlock(block);
		List<ItemStack> out = new ArrayList<ItemStack>();
		for (ItemStack stack : drops) {
			// An ore block itself (e.g. iron ore before 1.17) is never multiplied
			if (empty(stack) || (ore && stack.getItem() == blockItem)) {
				out.add(stack);
				continue;
			}
			Xcraft.debug("ore x" + Config.format(multiplier) + ": " + count(stack));
			for (int part : Xcraft.split(count(stack), multiplier, stack.getMaxStackSize())) {
				ItemStack copy = stack.copy();
				setCount(copy, part);
				out.add(copy);
			}
		}
		drops.clear();
		drops.addAll(out);
	}

	/** Mob drops: the event carries loot and equipment; equipment (the slot's own stack) is left alone. */
	@SubscribeEvent(priority = EventPriority.LOW)
	public void onLivingDrops(LivingDropsEvent event) {
		//? if >=1.9 {
		EntityLivingBase entity = event.getEntityLiving();
		List<EntityItem> drops = event.getDrops();
		//?} else {
		/*EntityLivingBase entity = event.entityLiving;
		List<EntityItem> drops = event.drops;
		*///?}
		if (entity instanceof EntityPlayer) return;
		double multiplier = Config.mobMultiplier(EntityList.getEntityString(entity), entity instanceof IMob);
		if (multiplier == 1) return;
		List<ItemStack> equipment = equipment(entity);
		List<EntityItem> extra = new ArrayList<EntityItem>();
		List<EntityItem> removed = new ArrayList<EntityItem>();
		for (EntityItem drop : drops) {
			ItemStack stack = itemOf(drop);
			if (empty(stack) || containsSame(equipment, stack)) continue;
			long total = Config.scale(count(stack), multiplier);
			int[] parts = Xcraft.split(total, stack.getMaxStackSize());
			Xcraft.debug("mob loot x" + Config.format(multiplier) + ": " + count(stack) + " -> " + total);
			if (parts.length == 0) {
				removed.add(drop);
				continue;
			}
			ItemStack first = stack.copy();
			setCount(first, parts[0]);
			setItem(drop, first);
			for (int i = 1; i < parts.length; i++) {
				ItemStack copy = stack.copy();
				setCount(copy, parts[i]);
				EntityItem item = new EntityItem(worldOf(drop), drop.posX, drop.posY, drop.posZ, copy);
				//? if >=1.8 {
				item.setDefaultPickupDelay();
				//?} else {
				/*item.delayBeforeCanPickup = 10;
				*///?}
				extra.add(item);
			}
		}
		drops.removeAll(removed);
		drops.addAll(extra);
	}

	/**
	 * The mob that just dropped its death loot, and those drops. A mob drops a head (killed by a charged creeper) or
	 * a music disc (creeper killed by a skeleton) right after, in its own death code, where Forge no longer
	 * captures drops: onLateDrop multiplies those.
	 */
	private EntityLivingBase died;
	private final List<EntityItem> diedDrops = new ArrayList<EntityItem>();
	private boolean spawningExtra;

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeathDropsDone(LivingDropsEvent event) {
		//? if >=1.9 {
		EntityLivingBase entity = event.getEntityLiving();
		List<EntityItem> drops = event.getDrops();
		//?} else {
		/*EntityLivingBase entity = event.entityLiving;
		List<EntityItem> drops = event.drops;
		*///?}
		diedDrops.clear();
		if (entity instanceof EntityPlayer) {
			died = null;
			return;
		}
		died = entity;
		diedDrops.addAll(drops);
	}

	/** A head or music disc dropped by the mob that just died, right where it died (outside its captured drops). */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onLateDrop(EntityJoinWorldEvent event) {
		//? if >=1.9 {
		Object entity = event.getEntity();
		//?} else {
		/*Object entity = event.entity;
		*///?}
		if (spawningExtra || died == null || !(entity instanceof EntityItem)) return;
		EntityItem drop = (EntityItem) entity;
		for (EntityItem captured : diedDrops) if (captured == drop) return;
		if (died.isDead || died.getHealth() > 0 || worldOf(drop) != worldOf(died)) return;
		if (Math.abs(drop.posX - died.posX) > 1.0E-3 || Math.abs(drop.posZ - died.posZ) > 1.0E-3) return;
		if (drop.posY < died.posY - 1.0E-3 || drop.posY > died.posY + 3) return;
		ItemStack stack = itemOf(drop);
		if (empty(stack) || !(stack.getItem() instanceof ItemSkull || stack.getItem() instanceof ItemRecord)) return;
		double multiplier = Config.mobMultiplier(EntityList.getEntityString(died), died instanceof IMob);
		if (multiplier == 1) return;
		long total = Config.scale(count(stack), multiplier);
		int[] parts = Xcraft.split(total, stack.getMaxStackSize());
		Xcraft.debug("late drop x" + Config.format(multiplier) + ": " + count(stack) + " -> " + total);
		if (parts.length == 0) {
			// Dropped nothing at this multiplier: keep the item out of the world
			event.setCanceled(true);
			return;
		}
		ItemStack first = stack.copy();
		setCount(first, parts[0]);
		setItem(drop, first);
		spawningExtra = true;
		try {
			for (int i = 1; i < parts.length; i++) {
				ItemStack copy = stack.copy();
				setCount(copy, parts[i]);
				EntityItem item = new EntityItem(worldOf(drop), drop.posX, drop.posY, drop.posZ, copy);
				//? if >=1.8 {
				item.setDefaultPickupDelay();
				//?} else {
				/*item.delayBeforeCanPickup = 10;
				*///?}
				//? if >=1.10 {
				worldOf(drop).spawnEntity(item);
				//?} else {
				/*worldOf(drop).spawnEntityInWorld(item);
				*///?}
			}
		} finally {
			spawningExtra = false;
		}
	}

	private static World worldOf(EntityLivingBase entity) {
		//? if >=1.10 {
		return entity.world;
		//?} else {
		/*return entity.worldObj;
		*///?}
	}

	/** /xcraft test: records the item entities its scenarios drop (after xCraft multiplied them). */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onJoinWorld(EntityJoinWorldEvent event) {
		//? if >=1.9 {
		Object entity = event.getEntity();
		//?} else {
		/*Object entity = event.entity;
		*///?}
		if (!TestCapture.active() || !(entity instanceof EntityItem)) return;
		ItemStack stack = itemOf((EntityItem) entity);
		if (empty(stack)) return;
		//? if >=1.9 {
		Item beef = Items.BEEF, leather = Items.LEATHER;
		//?} else {
		/*Item beef = Items.beef, leather = Items.leather;
		*///?}
		Item item = stack.getItem();
		TestCapture.record(item == beef ? TestCapture.BEEF : item == leather ? TestCapture.LEATHER : TestCapture.OTHER, count(stack));
	}

	/** XP: Forge's access transformer makes the orb's value public on every version. */
	@SubscribeEvent(priority = EventPriority.LOW)
	public void onPickupXp(PlayerPickupXpEvent event) {
		if (Config.xp() == 1) return;
		//? if >=1.9 {
		event.getOrb().xpValue = Xcraft.multiplyXp(event.getOrb().xpValue);
		//?} else {
		/*event.orb.xpValue = Xcraft.multiplyXp(event.orb.xpValue);
		*///?}
	}

	/** Furnaces: after the world ticked its tile entities, push every smelting furnace forward. */
	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		World world = event.world;
		if (event.phase != TickEvent.Phase.END || world.isRemote) return;
		if (Xcraft.DEBUG) ServerThread.tick();
		if (Config.furnace() == 1) return;
		List<?> tiles = world.loadedTileEntityList;
		for (int i = 0; i < tiles.size(); i++) {
			Object tile = tiles.get(i);
			if (!(tile instanceof TileEntityFurnace) || ((TileEntity) tile).isInvalid()) continue;
			TileEntityFurnace furnace = (TileEntityFurnace) tile;
			//? if >=1.8 {
			if (!world.isBlockLoaded(furnace.getPos())) continue;
			furnace.setField(2, Xcraft.boostCookTime(furnace.getField(0), furnace.getField(2), furnace.getField(3)));
			//?} else {
			/*if (!world.blockExists(furnace.xCoord, furnace.yCoord, furnace.zCoord)) continue;
			// 1.7 has no total cook time: an item is done when the cook time reaches 200
			furnace.furnaceCookTime = Xcraft.boostCookTime(furnace.furnaceBurnTime, furnace.furnaceCookTime, 200);
			*///?}
		}
	}

	/** The block's registry name, e.g. "minecraft:coal_ore". */
	private static String blockId(Block block) {
		//? if >=1.9 {
		return String.valueOf(Block.REGISTRY.getNameForObject(block));
		//?} else {
		/*return String.valueOf(Block.blockRegistry.getNameForObject(block));
		*///?}
	}

	private static List<ItemStack> equipment(EntityLivingBase entity) {
		List<ItemStack> out = new ArrayList<ItemStack>();
		//? if >=1.9 {
		for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) out.add(entity.getItemStackFromSlot(slot));
		//?} else {
		/*for (int slot = 0; slot < 5; slot++) out.add(entity.getEquipmentInSlot(slot));
		*///?}
		return out;
	}

	private static boolean containsSame(List<ItemStack> stacks, ItemStack stack) {
		for (ItemStack s : stacks) if (s == stack) return true;
		return false;
	}

	private static World worldOf(EntityItem item) {
		//? if >=1.10 {
		return item.world;
		//?} else {
		/*return item.worldObj;
		*///?}
	}

	private static ItemStack itemOf(EntityItem item) {
		//? if >=1.11 {
		return item.getItem();
		//?} else {
		/*return item.getEntityItem();
		*///?}
	}

	private static void setItem(EntityItem item, ItemStack stack) {
		//? if >=1.11 {
		item.setItem(stack);
		//?} else {
		/*item.setEntityItemStack(stack);
		*///?}
	}

	private static boolean empty(ItemStack stack) {
		//? if >=1.11 {
		return stack == null || stack.isEmpty();
		//?} else {
		/*return stack == null || stack.stackSize <= 0;
		*///?}
	}

	private static int count(ItemStack stack) {
		//? if >=1.11 {
		return stack.getCount();
		//?} else {
		/*return stack.stackSize;
		*///?}
	}

	private static void setCount(ItemStack stack, int count) {
		//? if >=1.11 {
		stack.setCount(count);
		//?} else {
		/*stack.stackSize = count;
		*///?}
	}
}
