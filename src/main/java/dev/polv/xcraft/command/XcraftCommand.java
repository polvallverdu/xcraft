package dev.polv.xcraft.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.polv.xcraft.config.Multiplier;
import dev.polv.xcraft.config.Overrides;
import dev.polv.xcraft.config.XcraftConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
//? if >=1.16 {
import net.minecraft.network.chat.MutableComponent;
//?}
//? if <1.19 {
/*import net.minecraft.network.chat.TextComponent;
*///?}

import java.util.Map;

/**
 * {@code /xcraft} shows all multipliers, {@code /xcraft <name> [value]} reads or sets one (decimals allowed),
 * {@code /xcraft <block|mob> [<id> [value|remove]]} lists, reads, sets or removes per-id multipliers,
 * {@code /xcraft reload} re-reads the config file. Requires permission level 2 (operators).
 */
public final class XcraftCommand {
	private XcraftCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("xcraft")
			//? if >=1.21.11 {
			/*.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
			*///?} else {
			.requires(source -> source.hasPermission(2))
			//?}
			.executes(ctx -> {
				send(ctx.getSource(), text("xCraft multipliers").withStyle(ChatFormatting.GOLD), false);
				for (Multiplier m : Multiplier.values()) line(ctx.getSource(), m);
				for (Overrides list : Overrides.values()) {
					if (!XcraftConfig.overrides(list).isEmpty()) overrides(ctx.getSource(), list);
				}
				return 1;
			})
			.then(Commands.literal("reload").executes(ctx -> {
				XcraftConfig.reload();
				send(ctx.getSource(), text("xCraft config reloaded: " + XcraftConfig.summary()).withStyle(ChatFormatting.GREEN), true);
				return 1;
			}));

		for (Multiplier m : Multiplier.values()) root.then(multiplier(m));
		for (Overrides list : Overrides.values()) root.then(overrides(list));

		dispatcher.register(root);
	}

	private static LiteralArgumentBuilder<CommandSourceStack> multiplier(Multiplier m) {
		return Commands.literal(m.commandName)
			.executes(ctx -> {
				line(ctx.getSource(), m);
				return (int) XcraftConfig.get(m);
			})
			.then(Commands.argument("value", DoubleArgumentType.doubleArg(XcraftConfig.MIN, XcraftConfig.MAX)).executes(ctx -> {
				double value = DoubleArgumentType.getDouble(ctx, "value");
				XcraftConfig.set(m, value);
				send(ctx.getSource(), text("Set " + m.commandName + " multiplier to ")
					.append(text(describe(m, value)).withStyle(ChatFormatting.AQUA)), true);
				return (int) value;
			}));
	}

	/** {@code /xcraft block|mob [<id> [value|remove]]}. Ids contain ':', which Brigadier's word arguments reject: the rest of the line is parsed here. */
	private static LiteralArgumentBuilder<CommandSourceStack> overrides(Overrides list) {
		return Commands.literal(list.commandName)
			.executes(ctx -> {
				if (XcraftConfig.overrides(list).isEmpty()) {
					send(ctx.getSource(), text(" No " + list.commandName + " overrides").withStyle(ChatFormatting.GRAY), false);
				} else {
					overrides(ctx.getSource(), list);
				}
				return XcraftConfig.overrides(list).size();
			})
			.then(Commands.argument("id", StringArgumentType.greedyString()).executes(ctx -> {
				CommandSourceStack source = ctx.getSource();
				String[] args = StringArgumentType.getString(ctx, "id").trim().split("\\s+");
				String id = args[0];
				if (args.length == 1) {
					Double value = XcraftConfig.override(list, id);
					send(source, text(" " + list.commandName + " " + id + ": ").withStyle(ChatFormatting.GRAY)
						.append(value == null ? text("no override").withStyle(ChatFormatting.WHITE) : text("x" + XcraftConfig.format(value)).withStyle(ChatFormatting.AQUA)), false);
					return value == null ? 0 : (int) (double) value;
				}
				if (args.length == 2 && args[1].equalsIgnoreCase("remove")) {
					XcraftConfig.setOverride(list, id, null);
					send(source, text("Removed the " + list.commandName + " override for " + id), true);
					return 1;
				}
				double value = args.length == 2 ? parse(args[1]) : Double.NaN;
				if (Double.isNaN(value)) {
					send(source, text("Usage: /xcraft " + list.commandName + " [<id> [0-" + XcraftConfig.format(XcraftConfig.MAX) + "|remove]]")
						.withStyle(ChatFormatting.RED), false);
					return 0;
				}
				XcraftConfig.setOverride(list, id, value);
				send(source, text("Set " + list.commandName + " " + id + " multiplier to ")
					.append(text("x" + XcraftConfig.format(value)).withStyle(ChatFormatting.AQUA)), true);
				return (int) value;
			}));
	}

	private static String describe(Multiplier m, double value) {
		return m.inheritsMobs() && value == 0 ? "0 (same as mobs)" : XcraftConfig.describe(m, value);
	}

	/** A typed multiplier, or NaN if it is not a number from {@link XcraftConfig#MIN} to {@link XcraftConfig#MAX}. */
	private static double parse(String value) {
		try {
			double parsed = Double.parseDouble(value);
			return parsed >= XcraftConfig.MIN && parsed <= XcraftConfig.MAX ? parsed : Double.NaN;
		} catch (NumberFormatException e) {
			return Double.NaN;
		}
	}

	private static void line(CommandSourceStack source, Multiplier m) {
		double value = XcraftConfig.get(m);
		send(source, text(" " + m.commandName + ": ").withStyle(ChatFormatting.GRAY)
			.append(text(XcraftConfig.describe(m, value)).withStyle(value != 1 ? ChatFormatting.AQUA : ChatFormatting.WHITE)), false);
	}

	private static void overrides(CommandSourceStack source, Overrides list) {
		StringBuilder s = new StringBuilder();
		for (Map.Entry<String, Double> entry : XcraftConfig.overrides(list).entrySet()) {
			s.append(' ').append(entry.getKey()).append(" x").append(XcraftConfig.format(entry.getValue()));
		}
		send(source, text(" " + list.commandName + ":").withStyle(ChatFormatting.GRAY)
			.append(text(s.toString()).withStyle(ChatFormatting.AQUA)), false);
	}

	// MutableComponent arrived in 1.16; before that withStyle/append live on Component itself
	//? if >=1.16 {
	private static MutableComponent text(String s) {
	//?} else {
	/*private static Component text(String s) {
	*///?}
		//? if >=1.19 {
		return Component.literal(s);
		//?} else {
		/*return new TextComponent(s);
		*///?}
	}

	private static void send(CommandSourceStack source, Component text, boolean broadcast) {
		//? if >=1.20 {
		source.sendSuccess(() -> text, broadcast);
		//?} else {
		/*source.sendSuccess(text, broadcast);
		*///?}
	}
}
