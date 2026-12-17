package com.example.helper.client;

import com.example.helper.network.HelperActionPayload;
import com.example.helper.network.HelperStatePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class HelperModClient implements ClientModInitializer {
	private static KeyMapping menu;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath("helper", "controls"));

		menu = register("menu", GLFW.GLFW_KEY_H, category);
		ClientPlayNetworking.registerGlobalReceiver(HelperStatePayload.TYPE,
			(payload, context) -> context.client().execute(
				() -> HelperScreen.updateServerState(payload.workersJson(), payload.message())));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menu.consumeClick()) {
				if (client.player != null) {
					if (ClientPlayNetworking.canSend(HelperActionPayload.TYPE)) {
						ClientPlayNetworking.send(new HelperActionPayload("status", "", ""));
					}
					client.setScreenAndShow(new HelperScreen());
				}
			}
		});
	}

	private static KeyMapping register(String action, int key, KeyMapping.Category category) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.helper." + action,
			key,
			category));
	}
}
