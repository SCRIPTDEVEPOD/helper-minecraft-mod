package com.example.helper.client;

import com.example.helper.network.HelperActionPayload;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class HelperScreen extends Screen {
	private static final Gson GSON = new Gson();
	private static final Map<String, WorkerState> serverWorkers = new LinkedHashMap<>();
	private static HelperScreen openScreen;
	private static String serverMessage = "Connecting to HELPER server...";

	private static final int PANEL = 0xF014161F;
	private static final int PANEL_DARK = 0xF0080A10;
	private static final int BORDER = 0xFF303746;
	private static final int TEXT = 0xFFF2F5FF;
	private static final int MUTED = 0xFF9CA6B8;
	private static final int ACCENT = 0xFF7C5CFF;

	private final Map<String, Mode> selected = new LinkedHashMap<>();
	private final Map<String, Boolean> online = new LinkedHashMap<>();

	private enum Mode {
		IDLE("Idle"),
		FOLLOW("Follow"),
		GATHER("Gather"),
		MINE("Mine"),
		PATROL("Patrol"),
		GUARD("Guard");

		final String label;
		Mode(String label) {
			this.label = label;
		}
	}

	public HelperScreen() {
		super(Component.literal("HELPER"));
		selected.put("godzillaz", Mode.IDLE);
		selected.put("rg", Mode.IDLE);
		if (!ClientPlayNetworking.canSend(HelperActionPayload.TYPE)) {
			serverMessage = "Install HELPER on this server to control workers.";
		} else {
			serverMessage = "Loading worker status...";
		}
		openScreen = this;
		applyServerState();
	}

	public static void updateServerState(String workersJson, String message) {
		try {
			WorkerState[] received = GSON.fromJson(workersJson, WorkerState[].class);
			serverWorkers.clear();
			if (received != null) {
				for (WorkerState worker : received) {
					if (worker != null && worker.name != null && worker.mode != null) {
						serverWorkers.put(worker.name.toLowerCase(Locale.ROOT), worker);
					}
				}
			}
			serverMessage = message;
			if (openScreen != null) {
				openScreen.applyServerState();
				openScreen.rebuildWidgets();
			}
		} catch (JsonParseException exception) {
			serverMessage = "Could not read HELPER server status.";
		}
	}

	private void applyServerState() {
		for (Map.Entry<String, WorkerState> entry : serverWorkers.entrySet()) {
			try {
				selected.put(entry.getKey(), Mode.valueOf(entry.getValue().mode));
				online.put(entry.getKey(), entry.getValue().online);
			} catch (IllegalArgumentException ignored) {
				selected.put(entry.getKey(), Mode.IDLE);
				online.put(entry.getKey(), false);
			}
		}
	}

	@Override
	protected void init() {
		clearWidgets();
		int panelWidth = Math.min(520, width - 40);
		int panelX = (width - panelWidth) / 2;
		int panelTop = Math.max(18, (height - 374) / 2);

		int closeWidth = 86;
		addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
			.bounds(panelX + panelWidth - closeWidth - 16, panelTop + 16, closeWidth, 22)
			.build());

		int cardGap = 12;
		int cardWidth = (panelWidth - 16 * 2 - cardGap) / 2;
		int cardY = panelTop + 56;
		int cardHeight = 250;

		addWorkerCard(panelX + 16, cardY, cardWidth, cardHeight, "godzillaz");
		addWorkerCard(panelX + 16 + cardWidth + cardGap, cardY, cardWidth, cardHeight, "rg");

		addRenderableWidget(Button.builder(Component.literal("Set Both Idle"), button -> setBoth(Mode.IDLE))
			.bounds(panelX + 16, panelTop + 318, cardWidth, 24)
			.build());
		addRenderableWidget(Button.builder(Component.literal("Set Both Guard"), button -> setBoth(Mode.GUARD))
			.bounds(panelX + 16 + cardWidth + cardGap, panelTop + 318, cardWidth, 24)
			.build());
		addRenderableWidget(Button.builder(Component.literal("Refresh"), button -> requestStatus())
			.bounds(panelX + 16, panelTop + 346, panelWidth - 32, 22)
			.build());
	}

	private void addWorkerCard(int x, int y, int cardWidth, int cardHeight, String worker) {
		int buttonWidth = (cardWidth - 36) / 2;
		int buttonHeight = 30;
		int startX = x + 12;
		int startY = y + 46;
		int index = 0;
		for (Mode mode : Mode.values()) {
			int column = index % 2;
			int row = index / 2;
			int bx = startX + column * (buttonWidth + 12);
			int by = startY + row * (buttonHeight + 8);
			addRenderableWidget(Button.builder(modeLabel(worker, mode),
					button -> setMode(worker, mode))
				.bounds(bx, by, buttonWidth, buttonHeight)
				.build());
			index++;
		}
	}

	private Component modeLabel(String worker, Mode mode) {
		boolean active = selected.get(worker) == mode;
		return Component.literal((active ? "> " : "") + mode.label);
	}

	private void setMode(String worker, Mode mode) {
		if (!sendAction(new HelperActionPayload("set_mode", worker, mode.name()))) {
			serverMessage = "This server does not have HELPER installed.";
		} else {
			serverMessage = "Sending " + mode.label.toLowerCase(Locale.ROOT) + " to " + worker + "...";
		}
	}

	private void setBoth(Mode mode) {
		setMode("godzillaz", mode);
		setMode("rg", mode);
	}

	private boolean sendAction(HelperActionPayload payload) {
		if (minecraft != null && minecraft.player != null && ClientPlayNetworking.canSend(payload.type())) {
			ClientPlayNetworking.send(payload);
			return true;
		}
		return false;
	}

	private void requestStatus() {
		if (!sendAction(new HelperActionPayload("status", "", ""))) {
			serverMessage = "Install HELPER on this server to control workers.";
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fill(0, 0, width, height, 0xE50A0C12);

		int panelWidth = Math.min(520, width - 40);
		int panelX = (width - panelWidth) / 2;
		int panelTop = Math.max(18, (height - 374) / 2);

		graphics.fill(panelX, panelTop, panelX + panelWidth, panelTop + 374, PANEL);
		graphics.fill(panelX, panelTop, panelX + panelWidth, panelTop + 3, ACCENT);

		graphics.textRenderer().accept(
			net.minecraft.client.gui.TextAlignment.LEFT,
			panelX + 16,
			panelTop + 20,
			Component.literal("HELPER"));

		graphics.textRenderer().accept(
			net.minecraft.client.gui.TextAlignment.LEFT,
			panelX + 16,
			panelTop + 40,
			Component.literal(serverMessage));

		int cardGap = 12;
		int cardWidth = (panelWidth - 16 * 2 - cardGap) / 2;
		int cardY = panelTop + 56;
		int cardHeight = 250;

		drawWorkerCard(graphics, panelX + 16, cardY, cardWidth, cardHeight, "godzillaz");
		drawWorkerCard(graphics, panelX + 16 + cardWidth + cardGap, cardY, cardWidth, cardHeight, "rg");

		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	private void drawWorkerCard(GuiGraphicsExtractor graphics, int x, int y, int cardWidth, int cardHeight, String worker) {
		graphics.fill(x, y, x + cardWidth, y + cardHeight, BORDER);
		graphics.fill(x + 1, y + 1, x + cardWidth - 1, y + cardHeight - 1, PANEL_DARK);
		graphics.textRenderer().accept(
			net.minecraft.client.gui.TextAlignment.LEFT,
			x + 12,
			y + 14,
			Component.literal(worker));
		graphics.textRenderer().accept(
			net.minecraft.client.gui.TextAlignment.LEFT,
			x + 12,
			y + 32,
			Component.literal((online.getOrDefault(worker, false) ? "Online" : "Offline")
				+ "  -  " + selected.get(worker).label));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void removed() {
		if (openScreen == this) {
			openScreen = null;
		}
		super.removed();
	}

	private static final class WorkerState {
		private String name;
		private String mode;
		private boolean online;
	}
}
