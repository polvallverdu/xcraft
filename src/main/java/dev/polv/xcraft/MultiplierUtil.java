package dev.polv.xcraft;

import dev.polv.xcraft.config.XcraftConfig;
//? if >=1.19.3 {
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {
/*import net.minecraft.core.Registry;
*///?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public final class MultiplierUtil {
	/**
	 * Set by a charged creeper when its victim is about to drop its head (outside the victim's loot table); the
	 * victim's next item drop is that head. Cleared once used and at the end of every death drop.
	 */
	public static final ThreadLocal<Boolean> MOB_HEAD = ThreadLocal.withInitial(() -> false);
	/** True while the Wither drops its nether star (outside its loot table), so DropSpawnMixin multiplies it. */
	public static final ThreadLocal<Boolean> WITHER_STAR = ThreadLocal.withInitial(() -> false);

	private MultiplierUtil() {
	}

	/** A mob's drop multiplier: its mobDropMultipliers entry, else hostile (Enemy) or passive, else mobs. */
	public static double mobMultiplier(LivingEntity entity) {
		//? if >=1.19.3 {
		String id = String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
		//?} else {
		/*String id = String.valueOf(Registry.ENTITY_TYPE.getKey(entity.getType()));
		*///?}
		return XcraftConfig.mobMultiplier(id, entity instanceof Enemy);
	}

	/**
	 * {@code count} items multiplied by {@code multiplier}. A fraction left over adds one more item with that
	 * chance: 1 item at x1.5 gives 1 or 2 (50/50), 3 items at x0.5 give 1 or 2, so drops average out to the
	 * multiplier. Whole multipliers are exact.
	 */
	public static long scale(long count, double multiplier) {
		if (multiplier == 1) return count;
		return Math.max(0, roundRandomly(count * multiplier));
	}

	/** {@code value} rounded down or up at random, up with a chance equal to its fraction (e.g. 0.3 for 2.3). */
	public static long roundRandomly(double value) {
		double floor = Math.floor(value);
		return (long) floor + (ThreadLocalRandom.current().nextDouble() < value - floor ? 1 : 0);
	}

	/**
	 * Emits {@code stack} multiplied by {@code multiplier} (see {@link #scale}), split into stacks that respect the
	 * max stack size. Emits nothing if that rounds to 0 items.
	 */
	public static void multiply(ItemStack stack, double multiplier, Consumer<ItemStack> output) {
		if (multiplier == 1 || stack.isEmpty()) {
			output.accept(stack);
			return;
		}
		split(stack, scale(stack.getCount(), multiplier), output);
	}

	/** Emits {@code total} copies of {@code stack}'s item, split into stacks that respect the max stack size. */
	public static void split(ItemStack stack, long total, Consumer<ItemStack> output) {
		long remaining = total;
		int max = Math.max(1, stack.getMaxStackSize());
		while (remaining > 0) {
			int count = (int) Math.min(remaining, max);
			ItemStack copy = stack.copy();
			copy.setCount(count);
			output.accept(copy);
			remaining -= count;
		}
	}
}
