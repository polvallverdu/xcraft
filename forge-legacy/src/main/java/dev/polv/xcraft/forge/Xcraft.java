package dev.polv.xcraft.forge;

//? if >=1.7 {
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
//?} else {
/*import java.util.logging.Level;
import java.util.logging.Logger;
*///?}

import java.nio.file.Path;

/** Shared state of xCraft for Forge 1.3.2 - 1.16.5. The loader entrypoint is XcraftMod (ancient/, fml/ or ml/). */
public final class Xcraft {
	public static final String MOD_ID = "xcraft";
	public static final String VERSION = "2.1.0";
	// Minecraft ships Log4j from 1.7; before that the server logs through java.util.logging
	//? if >=1.7 {
	private static final Logger LOGGER = LogManager.getLogger("xCraft");
	//?} else {
	/*private static final Logger LOGGER = logger();

	/^* FML prints only its own logger's records: log through it (records keep the xCraft name). ^/
	private static Logger logger() {
		Logger logger = Logger.getLogger("xCraft");
		logger.setParent(Logger.getLogger("ForgeModLoader"));
		return logger;
	}
	*///?}
	/** -Dxcraft.debug=true logs every multiplication and enables /xcraft test (used by the CI server tests). */
	public static final boolean DEBUG = Boolean.getBoolean("xcraft.debug");

	private Xcraft() {
	}

	public static void info(String message) {
		LOGGER.info(message);
	}

	public static void error(String message, Throwable error) {
		//? if >=1.7 {
		LOGGER.error(message, error);
		//?} else {
		/*LOGGER.log(Level.SEVERE, message, error);
		*///?}
	}

	public static void debug(String message) {
		if (DEBUG) info("[xcraft-debug] " + message);
	}

	public static void init(Path configDir) {
		Config.init(configDir.resolve("xcraft.json"));
		// Plain concatenation: Minecraft 1.9-1.11 ship a Log4j beta without the (String, Object, Object) overload
		info("xCraft " + VERSION + " loaded (JSON config): " + Config.summary());
	}

	/**
	 * Vanilla adds 1 to the cook time each tick while smelting; add the remaining multiplier - 1 (rounded at random,
	 * negative below x1, so x0 never finishes), stopping one short of the total so vanilla still finishes the item on
	 * its next tick. Returns the new cook time.
	 */
	public static int boostCookTime(int burnTime, int cookTime, int totalCookTime) {
		double multiplier = Config.furnace();
		if (multiplier == 1 || burnTime <= 0 || cookTime <= 0 || cookTime >= totalCookTime - 1) return cookTime;
		int boosted = cookTime(cookTime, totalCookTime, multiplier);
		debug("furnace x" + Config.format(multiplier) + ": cook " + boosted + "/" + totalCookTime);
		return boosted;
	}

	/** {@code cookTime} plus a tick's extra progress at {@code multiplier}, kept within 0..total - 1. */
	public static int cookTime(int cookTime, int totalCookTime, double multiplier) {
		long boosted = cookTime + Config.roundRandomly(multiplier - 1);
		return (int) Math.max(0, Math.min(boosted, totalCookTime - 1));
	}

	public static int multiplyXp(int amount) {
		return (int) Math.min(Integer.MAX_VALUE, Config.scale(amount, Config.xp()));
	}

	/** Splits {@code count * multiplier} items (see {@link Config#scale}) into stack sizes no larger than {@code max}. */
	public static int[] split(int count, double multiplier, int max) {
		return split(Config.scale(count, multiplier), max);
	}

	/** Splits {@code total} items into stack sizes no larger than {@code max} (none for 0). */
	public static int[] split(long total, int max) {
		max = Math.max(1, max);
		total = Math.max(0, total);
		int[] parts = new int[(int) Math.min(Integer.MAX_VALUE - 8, (total + max - 1) / max)];
		for (int i = 0; i < parts.length; i++) {
			parts[i] = (int) Math.min(total, max);
			total -= parts[i];
		}
		return parts;
	}
}
