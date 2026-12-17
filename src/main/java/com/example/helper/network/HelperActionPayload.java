package com.example.helper.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record HelperActionPayload(String action, String worker, String mode) implements CustomPacketPayload {
	public static final Type<HelperActionPayload> TYPE =
		new Type<>(Identifier.fromNamespaceAndPath("helper", "action"));

	public static final StreamCodec<RegistryFriendlyByteBuf, HelperActionPayload> CODEC =
		CustomPacketPayload.codec(
			(payload, buffer) -> {
				buffer.writeUtf(payload.action, 32);
				buffer.writeUtf(payload.worker, 64);
				buffer.writeUtf(payload.mode, 32);
			},
			buffer -> new HelperActionPayload(
				buffer.readUtf(32),
				buffer.readUtf(64),
				buffer.readUtf(32)));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
