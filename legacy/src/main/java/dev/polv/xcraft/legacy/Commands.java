package dev.polv.xcraft.legacy;

import java.util.Map;

/** /xcraft logic shared by the pre-1.13 command class and the 1.13 Brigadier registration. */
public final class Commands {
	public static final String USAGE = "/xcraft [ores|mobs|hostile|passive|xp|furnace] [0-1000] | /xcraft <block|mob> [id] [0-1000|remove] | /xcraft reload";
	// Formatting codes; each command class turns them into its version's chat colours
	public static final char GOLD = '6';
	public static final char GREEN = 'a';
	public static final char RED = 'c';
	public static final char AQUA = 'b';
	public static final char GRAY = '7';

	/** Sends one line of feedback; {@code broadcast} tells operators (Brigadier only). */
	public interface Reply {
		void send(String message, char color, boolean broadcast);
	}

	private Commands() {
	}

	/** Runs the command; sends feedback through {@code reply}. */
	public static void run(String[] args, Reply reply) {
		if (args.length == 0) {
			reply.send("xCraft multipliers", GOLD, false);
			for (int i = 0; i < Config.MULTIPLIERS.length; i++) line(i, reply);
			for (int i = 0; i < Config.OVERRIDES.length; i++) if (!Config.overrides(i).isEmpty()) overrides(i, reply);
			return;
		}
		if (args.length == 1 && args[0].equals("reload")) {
			Config.reload();
			reply.send("xCraft config reloaded: " + Config.summary(), GREEN, true);
			return;
		}
		// Dev-only self test (-Dxcraft.debug=true): builds the scenarios in the world and reports the results
		if (args.length == 1 && args[0].equals("test") && LegacyXcraft.DEBUG) {
			reply.send(SelfTest.run(), GREEN, false);
			return;
		}
		int list = Config.overrideIndexOf(args[0]);
		if (list >= 0) {
			override(list, args, reply);
			return;
		}
		int index = Config.indexOf(args[0]);
		if (index < 0 || args.length > 2) {
			reply.send("Usage: " + USAGE, RED, false);
			return;
		}
		if (args.length == 1) {
			line(index, reply);
			return;
		}
		double value = Config.parse(args[1]);
		if (Double.isNaN(value) || value < Config.min(index)) {
			reply.send(range(Config.min(index)), RED, false);
			return;
		}
		set(index, value, reply);
	}

	public static void set(int index, double value, Reply reply) {
		Config.set(index, value);
		String shown = Config.inheritsMobs(index) && value == 0 ? "0 (same as mobs)" : "x" + Config.format(value);
		reply.send("Set " + Config.MULTIPLIERS[index][0] + " multiplier to " + shown, AQUA, true);
	}

	public static void line(int index, Reply reply) {
		double value = Config.get(index);
		boolean active = value != 1 && !(Config.inheritsMobs(index) && value == 0);
		reply.send(" " + Config.MULTIPLIERS[index][0] + ": " + Config.describe(index, value), active ? AQUA : GRAY, false);
	}

	/** /xcraft block|mob [id] [value|remove]: lists the overrides, shows one, sets one (0 = drops nothing) or removes it. */
	public static void override(int list, String[] args, Reply reply) {
		String name = Config.OVERRIDES[list][0];
		if (args.length == 1) {
			if (Config.overrides(list).isEmpty()) reply.send(" No " + name + " overrides", GRAY, false);
			else overrides(list, reply);
			return;
		}
		if (args.length > 3) {
			reply.send("Usage: /xcraft " + name + " [id] [" + Config.format(Config.MIN) + "-" + Config.format(Config.MAX) + "|remove]", RED, false);
			return;
		}
		String id = args[1];
		if (args.length == 2) {
			Double value = Config.override(list, id);
			if (value == null) reply.send(" " + name + " " + id + ": no override", GRAY, false);
			else reply.send(" " + name + " " + id + ": x" + Config.format(value), value != 1 ? AQUA : GRAY, false);
			return;
		}
		if (args[2].equalsIgnoreCase("remove")) {
			Config.setOverride(list, id, null);
			reply.send("Removed the " + name + " override for " + id, AQUA, true);
			return;
		}
		double value = Config.parse(args[2]);
		if (Double.isNaN(value)) {
			reply.send(range(Config.MIN) + " (or \"remove\")", RED, false);
			return;
		}
		Config.setOverride(list, id, value);
		reply.send("Set " + name + " " + id + " multiplier to x" + Config.format(value), AQUA, true);
	}

	private static void overrides(int list, Reply reply) {
		StringBuilder s = new StringBuilder(" " + Config.OVERRIDES[list][0] + ":");
		for (Map.Entry<String, Double> entry : Config.overrides(list).entrySet()) {
			s.append(' ').append(entry.getKey()).append(" x").append(Config.format(entry.getValue()));
		}
		reply.send(s.toString(), AQUA, false);
	}

	private static String range(double min) {
		return "The value must be between " + Config.format(min) + " and " + Config.format(Config.MAX);
	}
}
