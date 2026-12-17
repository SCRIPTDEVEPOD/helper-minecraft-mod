package com.example.helper.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record HelperStatePayload(String workersJson, String message) implements CustomPacketPayload {
	public static final Type<HelperStatePayload> TYPE =
		new Type<>(Identifier.fromNamespaceAndPath("helper", "state"));

	public static final StreamCodec<RegistryFriendlyByteBuf, HelperStatePayload> CODEC =
		CustomPacketPayload.codec(
			(payload, buffer) -> {
				buffer.writeUtf(payload.workersJson, 32767);
				buffer.writeUtf(payload.message, 256);
			},
			buffer -> new HelperStatePayload(
				buffer.readUtf(32767),
				buffer.readUtf(256)));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
