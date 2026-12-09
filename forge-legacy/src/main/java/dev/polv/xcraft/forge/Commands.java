package dev.polv.xcraft.forge;

import java.util.Map;

/** /xcraft logic shared by the pre-1.13 command class and the Brigadier registration. */
public final class Commands {
	public static final String USAGE = "/xcraft [ores|mobs|hostile|passive|xp|furnace] [0-1000] | /xcraft <block|mob> [id] [0-1000|remove] | /xcraft reload";
	// Section-sign colour codes: the one text format every version understands
	private static final String GOLD = "§6", GREEN = "§a", AQUA = "§b", RED = "§c", GRAY = "§7";

	private Commands() {
	}

	/** Where a command's feedback goes. */
	public interface Reply {
		void send(String message);
	}

	/** The loader-specific {@code /xcraft test} (see SelfTest); only used with -Dxcraft.debug=true. */
	public interface Test {
		String run();
	}

	public static Test selfTest;

	/** Runs the command; sends feedback through {@code reply}. */
	public static void run(String[] args, Reply reply) {
		if (args.length == 0) {
			reply.send(GOLD + "xCraft multipliers");
			for (int i = 0; i < Config.MULTIPLIERS.length; i++) reply.send(line(i));
			for (int i = 0; i < Config.OVERRIDES.length; i++) if (!Config.overrides(i).isEmpty()) reply.send(overrides(i));
			return;
		}
		if (args.length == 1 && args[0].equals("test") && Xcraft.DEBUG && selfTest != null) {
			reply.send(ServerThread.call(selfTest));
			return;
		}
		if (args.length == 1 && args[0].equals("reload")) {
			Config.reload();
			reply.send(GREEN + "xCraft config reloaded: " + Config.summary());
			return;
		}
		int list = Config.overrideIndexOf(args[0]);
		if (list >= 0) {
			runOverride(list, args, reply);
			return;
		}
		int index = Config.indexOf(args[0]);
		if (index < 0 || args.length > 2) {
			reply.send(RED + "Usage: " + USAGE);
			return;
		}
		if (args.length == 1) {
			reply.send(line(index));
			return;
		}
		double value = Config.parse(args[1]);
		if (Double.isNaN(value)) {
			reply.send(RED + "The value must be between " + Config.format(Config.min(index)) + " and " + Config.format(Config.MAX));
			return;
		}
		Config.set(index, value);
		reply.send(AQUA + "Set " + Config.MULTIPLIERS[index][0] + " multiplier to " + describe(index, value));
	}

	/** /xcraft block|mob [id] [value|remove]: lists the overrides, shows one, sets one (0 = drops nothing) or removes it. */
	private static void runOverride(int list, String[] args, Reply reply) {
		String name = Config.OVERRIDES[list][0];
		if (args.length == 1) {
			reply.send(Config.overrides(list).isEmpty() ? GRAY + " No " + name + " overrides" : overrides(list));
			return;
		}
		if (args.length > 3) {
			reply.send(RED + "Usage: /xcraft " + name + " [id] [0-" + Config.format(Config.MAX) + "|remove]");
			return;
		}
		String id = args[1];
		if (args.length == 2) {
			Double value = Config.override(list, id);
			reply.send(value == null ? GRAY + " " + name + " " + id + ": no override" : AQUA + " " + name + " " + id + ": x" + Config.format(value));
			return;
		}
		if (args[2].equalsIgnoreCase("remove")) {
			Config.setOverride(list, id, null);
			reply.send(AQUA + "Removed the " + name + " override for " + id);
			return;
		}
		double value = Config.parse(args[2]);
		if (Double.isNaN(value)) {
			reply.send(RED + "The value must be between " + Config.format(Config.MIN) + " and " + Config.format(Config.MAX));
			return;
		}
		Config.setOverride(list, id, value);
		reply.send(AQUA + "Set " + name + " " + id + " multiplier to x" + Config.format(value));
	}

	private static String describe(int index, double value) {
		return Config.inheritsMobs(index) && value == 0 ? "0 (same as mobs)" : Config.describe(index, value);
	}

	private static String line(int index) {
		double value = Config.get(index);
		boolean active = value != 1 && !(Config.inheritsMobs(index) && value == 0);
		return (active ? AQUA : GRAY) + " " + Config.MULTIPLIERS[index][0] + ": " + Config.describe(index, value);
	}

	private static String overrides(int list) {
		StringBuilder s = new StringBuilder(AQUA + " " + Config.OVERRIDES[list][0] + ":");
		for (Map.Entry<String, Double> entry : Config.overrides(list).entrySet()) {
			s.append(' ').append(entry.getKey()).append(" x").append(Config.format(entry.getValue()));
		}
		return s.toString();
	}
}
