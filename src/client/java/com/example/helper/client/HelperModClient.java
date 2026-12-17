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
	private static KeyMapping menu;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath("helper", "controls"));

		menu = register("menu", GLFW.GLFW_KEY_H, category);
		status = register("status", GLFW.GLFW_KEY_UNKNOWN, category);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (status.consumeClick()) {
				send(client, "/helper status");
			}
			while (menu.consumeClick()) {
				client.setScreenAndShow(new HelperScreen());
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
