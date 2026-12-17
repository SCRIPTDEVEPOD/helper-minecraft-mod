package com.example.helper.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public final class HelperScreen extends Screen {
	private static final int PANEL = 0xF014161F;
	private static final int PANEL_DARK = 0xF0080A10;
	private static final int BORDER = 0xFF303746;
	private static final int TEXT = 0xFFF2F5FF;
	private static final int MUTED = 0xFF9CA6B8;
	private static final int ACCENT = 0xFF7C5CFF;

	private final Map<String, Mode> selected = new java.util.LinkedHashMap<>();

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
	}

	@Override
	protected void init() {
		clearWidgets();
		int panelWidth = Math.min(520, width - 40);
		int panelX = (width - panelWidth) / 2;
		int panelTop = Math.max(28, (height - 330) / 2);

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
		selected.put(worker, mode);
		sendCommand("helper mode " + worker + " " + mode.name().toLowerCase(Locale.ROOT));
		clearWidgets();
		init();
	}

	private void setBoth(Mode mode) {
		setMode("godzillaz", mode);
		setMode("rg", mode);
	}

	private void sendCommand(String command) {
		if (minecraft != null && minecraft.player != null) {
			minecraft.player.connection.sendCommand(command);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fill(0, 0, width, height, 0xE50A0C12);

		int panelWidth = Math.min(520, width - 40);
		int panelX = (width - panelWidth) / 2;
		int panelTop = Math.max(28, (height - 330) / 2);

		graphics.fill(panelX, panelTop, panelX + panelWidth, panelTop + 354, PANEL);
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
			Component.literal("Worker automation"));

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
			Component.literal(selected.get(worker).label));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
