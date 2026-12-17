package com.example.helper.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class HelperModClient implements ClientModInitializer {
	private static KeyMapping status;
	private static KeyMapping idle;
	private static KeyMapping follow;
	private static KeyMapping gather;
	private static KeyMapping mine;
	private static KeyMapping patrol;
	private static KeyMapping guard;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath("helper", "controls"));

		status = register("status", GLFW.GLFW_KEY_H, category);
		idle = register("idle", GLFW.GLFW_KEY_J, category);
		follow = register("follow", GLFW.GLFW_KEY_K, category);
		gather = register("gather", GLFW.GLFW_KEY_L, category);
		mine = register("mine", GLFW.GLFW_KEY_M, category);
		patrol = register("patrol", GLFW.GLFW_KEY_P, category);
		guard = register("guard", GLFW.GLFW_KEY_G, category);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (status.consumeClick()) {
				send(client, "/helper status");
			}
			while (idle.consumeClick()) {
				setBothWorkers(client, "idle");
			}
			while (follow.consumeClick()) {
				setBothWorkers(client, "follow");
			}
			while (gather.consumeClick()) {
				setBothWorkers(client, "gather");
			}
			while (mine.consumeClick()) {
				setBothWorkers(client, "mine");
			}
			while (patrol.consumeClick()) {
				setBothWorkers(client, "patrol");
			}
			while (guard.consumeClick()) {
				setBothWorkers(client, "guard");
			}
		});
	}

	private static KeyMapping register(String action, int key, KeyMapping.Category category) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.helper." + action,
			key,
			category));
	}

	private static void setBothWorkers(Minecraft client, String mode) {
		send(client, "/helper mode godzillaz " + mode);
		send(client, "/helper mode rg " + mode);
	}

	private static void send(Minecraft client, String command) {
		if (client.player != null && client.player.connection != null) {
			client.player.connection.sendCommand(command.startsWith("/") ? command.substring(1) : command);
		}
	}
}
