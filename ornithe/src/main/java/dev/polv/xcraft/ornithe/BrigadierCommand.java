package dev.polv.xcraft.ornithe;

//? if >=1.13 {
/*import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;

// /xcraft on 1.13 (Brigadier)
public final class BrigadierCommand {
	private BrigadierCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> root = CommandManager.literal("xcraft");
		root.requires(source -> source.hasPermissions(2))
			.executes(ctx -> {
				Commands.run(new String[0], text -> ctx.getSource().sendSuccess(text, false));
				return 1;
			})
			.then(CommandManager.literal("reload").executes(ctx -> {
				Commands.run(new String[]{"reload"}, text -> ctx.getSource().sendSuccess(text, true));
				return 1;
			}));
		for (String[] multiplier : Config.MULTIPLIERS) {
			int index = Config.indexOf(multiplier[0]);
			root.then(CommandManager.literal(multiplier[0])
				.executes(ctx -> {
					ctx.getSource().sendSuccess(Commands.line(index), false);
					return (int) Config.get(index);
				})
				.then(CommandManager.argument("value", DoubleArgumentType.doubleArg(Config.min(index), Config.MAX)).executes(ctx -> {
					double value = DoubleArgumentType.getDouble(ctx, "value");
					Commands.set(index, value, text -> ctx.getSource().sendSuccess(text, true));
					return (int) value;
				})));
		}
		// /xcraft block|mob [<id> [value|remove]]: ids contain ':', which Brigadier's word arguments reject, so take the rest
		for (String[] overrides : Config.OVERRIDES) {
			int list = Config.overrideIndexOf(overrides[0]);
			root.then(CommandManager.literal(overrides[0])
				.executes(ctx -> {
					Commands.override(list, new String[]{overrides[0]}, text -> ctx.getSource().sendSuccess(text, false));
					return 1;
				})
				.then(CommandManager.argument("id", StringArgumentType.greedyString()).executes(ctx -> {
					String args = overrides[0] + " " + StringArgumentType.getString(ctx, "id");
					Commands.override(list, args.trim().split("\\s+"), text -> ctx.getSource().sendSuccess(text, true));
					return 1;
				})));
		}
		dispatcher.register(root);
	}
}
*///?} else {
// Before 1.13 commands use XcraftCommand
public final class BrigadierCommand {
}
//?}
