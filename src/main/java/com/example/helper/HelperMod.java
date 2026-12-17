package com.example.helper;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class HelperMod implements ModInitializer {
	public static final String MOD_ID = "helper";
	public static final String OWNER = "Autienova";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static WorkerManager workers;

	@Override
	public void onInitialize() {
		workers = new WorkerManager(Path.of("config", "helper.json"));

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(literal("helper")
				.executes(HelperMod::status)
				.then(literal("status").executes(HelperMod::status))
				.then(literal("add")
					.then(argument("name", StringArgumentType.word())
						.executes(context -> ownerAction(context, () -> {
							String name = StringArgumentType.getString(context, "name");
							if (workers.addWorker(name)) {
								context.getSource().sendSuccess(() -> Component.literal("Added worker " + name), false);
							} else {
								context.getSource().sendSuccess(() -> Component.literal("Worker already exists: " + name), false);
							}
							return 1;
						}))))
				.then(literal("remove")
					.then(argument("name", StringArgumentType.word())
						.executes(context -> ownerAction(context, () -> {
							String name = StringArgumentType.getString(context, "name");
							if (workers.removeWorker(name)) {
								context.getSource().sendSuccess(() -> Component.literal("Removed worker " + name), false);
							} else {
								context.getSource().sendSuccess(() -> Component.literal("Unknown worker: " + name), false);
							}
							return 1;
						}))))
				.then(literal("mode")
					.then(workerArgument("name")
						.then(modeArgument("mode")))));
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> workers.tick(server));
		LOGGER.info("HELPER initialized. Owner: {}, workers: {}", OWNER, workers.workerNames());
	}

	private static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> workerArgument(String name) {
		return argument(name, StringArgumentType.word())
			.suggests((context, builder) -> {
				for (String worker : workers.workerNames()) {
					if (worker.toLowerCase(java.util.Locale.ROOT).startsWith(builder.getRemainingLowerCase())) {
						builder.suggest(worker);
					}
				}
				return builder.buildFuture();
			});
	}

	private static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> modeArgument(String name) {
		return argument(name, StringArgumentType.word())
			.suggests((context, builder) -> {
				for (WorkerMode mode : WorkerMode.values()) {
					if (mode.name().toLowerCase(java.util.Locale.ROOT).startsWith(builder.getRemainingLowerCase())) {
						builder.suggest(mode.name().toLowerCase(java.util.Locale.ROOT));
					}
				}
				return builder.buildFuture();
			})
			.executes(context -> ownerAction(context, () -> {
				String worker = StringArgumentType.getString(context, "name");
				String modeName = StringArgumentType.getString(context, "mode");
				try {
					WorkerMode mode = WorkerMode.valueOf(modeName.toUpperCase(java.util.Locale.ROOT));
					if (!workers.setMode(worker, mode)) {
						context.getSource().sendSuccess(() -> Component.literal("Unknown worker: " + worker), false);
						return 0;
					}
					context.getSource().sendSuccess(() -> Component.literal(
						"Worker " + worker + " mode set to " + mode.name()), false);
					return 1;
				} catch (IllegalArgumentException exception) {
					context.getSource().sendSuccess(() -> Component.literal(
						"Invalid mode. Use idle, follow, gather, mine, patrol, or guard"), false);
					return 0;
				}
			}));
	}

	private static int status(CommandContext<CommandSourceStack> context) {
		StringBuilder body = new StringBuilder("HELPER workers:");
		for (var entry : workers.snapshot().entrySet()) {
			body.append(" ").append(entry.getKey()).append("=").append(entry.getValue().name().toLowerCase(java.util.Locale.ROOT));
		}
		context.getSource().sendSuccess(() -> Component.literal(body.toString()), false);
		return 1;
	}

	private static int ownerAction(CommandContext<CommandSourceStack> context, OwnerAction action) {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayer();
		if (player != null && !OWNER.equalsIgnoreCase(player.getGameProfile().name())) {
			source.sendSuccess(() -> Component.literal("Only " + OWNER + " can use this command."), false);
			return 0;
		}
		return action.run();
	}

	private interface OwnerAction {
		int run();
	}
}
