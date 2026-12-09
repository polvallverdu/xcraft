package dev.polv.xcraft.legacy;

//? if >=1.13 {
/*import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.class_3915;
import net.minecraft.server.command.CommandManager;

/^* /xcraft on 1.13 (Brigadier). class_3915 is ServerCommandSource, which Legacy Yarn leaves unnamed. ^/
public final class BrigadierCommand {
	private BrigadierCommand() {
	}

	public static void register(CommandDispatcher<class_3915> dispatcher) {
		LiteralArgumentBuilder<class_3915> root = CommandManager.method_17529("xcraft");
		root.requires(source -> source.method_17575(2))
			.executes(ctx -> {
				Commands.run(new String[0], reply(ctx.getSource()));
				return 1;
			})
			.then(CommandManager.method_17529("reload").executes(ctx -> {
				Commands.run(new String[]{"reload"}, reply(ctx.getSource()));
				return 1;
			}));
		for (String[] multiplier : Config.MULTIPLIERS) {
			int index = Config.indexOf(multiplier[0]);
			root.then(CommandManager.method_17529(multiplier[0])
				.executes(ctx -> {
					Commands.line(index, reply(ctx.getSource()));
					return (int) Config.get(index);
				})
				.then(CommandManager.method_17530("value", DoubleArgumentType.doubleArg(Config.min(index), Config.MAX)).executes(ctx -> {
					double value = DoubleArgumentType.getDouble(ctx, "value");
					Commands.set(index, value, reply(ctx.getSource()));
					return (int) value;
				})));
		}
		// /xcraft block|mob [<id> [value|remove]]: ids contain ':', which Brigadier's word arguments reject, so take the rest
		for (String[] overrides : Config.OVERRIDES) {
			int list = Config.overrideIndexOf(overrides[0]);
			root.then(CommandManager.method_17529(overrides[0])
				.executes(ctx -> {
					Commands.override(list, new String[]{overrides[0]}, reply(ctx.getSource()));
					return 1;
				})
				.then(CommandManager.method_17530("id", StringArgumentType.greedyString()).executes(ctx -> {
					String args = overrides[0] + " " + StringArgumentType.getString(ctx, "id");
					Commands.override(list, args.trim().split("\\s+"), reply(ctx.getSource()));
					return 1;
				})));
		}
		dispatcher.register(root);
	}

	private static Commands.Reply reply(class_3915 source) {
		return (message, color, broadcast) -> source.method_17459(Chat.text(message, color), broadcast);
	}
}
*///?} else {
// Before 1.13 commands use XcraftCommand
public final class BrigadierCommand {
}
//?}
