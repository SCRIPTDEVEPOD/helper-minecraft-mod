package com.example.helper;

import com.example.helper.network.HelperActionPayload;
import com.example.helper.network.HelperStatePayload;
import com.google.gson.Gson;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class HelperMod implements ModInitializer {
	public static final String MOD_ID = "helper";
	public static final String OWNER = "Autienova";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static final Gson GSON = new Gson();
	private static WorkerManager workers;

	@Override
	public void onInitialize() {
		workers = new WorkerManager(Path.of("config", "helper.json"));

		PayloadTypeRegistry.serverboundPlay().register(HelperActionPayload.TYPE, HelperActionPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(HelperStatePayload.TYPE, HelperStatePayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(HelperActionPayload.TYPE, HelperMod::handleAction);

		ServerTickEvents.END_SERVER_TICK.register(server -> workers.tick(server));
		LOGGER.info("HELPER initialized. Owner: {}, workers: {}", OWNER, workers.workerNames());
	}

	private static void handleAction(HelperActionPayload payload, ServerPlayNetworking.Context context) {
		context.server().execute(() -> {
			ServerPlayer player = context.player();
			if (!OWNER.equalsIgnoreCase(player.getGameProfile().name())) {
				sendState(context.server(), player, "Only " + OWNER + " can control HELPER.");
				return;
			}

			String message;
			try {
				switch (payload.action()) {
					case "status" -> message = "Worker status refreshed.";
					case "set_mode" -> {
						WorkerMode mode = WorkerMode.valueOf(payload.mode().toUpperCase(Locale.ROOT));
						if (!workers.setMode(payload.worker(), mode)) {
							message = "Unknown worker: " + payload.worker();
						} else {
							message = payload.worker() + " set to " + mode.name().toLowerCase(Locale.ROOT) + ".";
						}
					}
					default -> message = "Unknown HELPER menu action.";
				}
			} catch (IllegalArgumentException exception) {
				message = "Invalid worker mode.";
			}
			sendState(context.server(), player, message);
		});
	}

	private static void sendState(MinecraftServer server, ServerPlayer player, String message) {
		List<WorkerStatus> status = new ArrayList<>();
		for (Map.Entry<String, WorkerMode> worker : workers.snapshot().entrySet()) {
			status.add(new WorkerStatus(
				worker.getKey(),
				worker.getValue().name(),
				workers.isOnline(server, worker.getKey())));
		}
		ServerPlayNetworking.send(player, new HelperStatePayload(GSON.toJson(status), message));
	}

	public record WorkerStatus(String name, String mode, boolean online) {
	}
}
