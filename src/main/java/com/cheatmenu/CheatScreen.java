package com.cheatmenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Menu trackera otwierane klawiszem P. Ponowne wcisniecie P je zamyka.
 */
public class CheatScreen extends Screen {
	private Button tracersToggle;
	private Button listToggle;
	private Button coordsToggle;
	private Button rangeLabel;

	public CheatScreen() {
		super(Component.translatable("screen.cheatmenu.title"));
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int y = Math.max(30, this.height / 2 - 60);
		int gap = 24;

		tracersToggle = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
			Tracker.tracers = !Tracker.tracers;
			refresh();
		}).bounds(cx - 100, y, 200, 20).build());
		y += gap;

		listToggle = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
			Tracker.list = !Tracker.list;
			refresh();
		}).bounds(cx - 100, y, 200, 20).build());
		y += gap;

		coordsToggle = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
			Tracker.coords = !Tracker.coords;
			refresh();
		}).bounds(cx - 100, y, 200, 20).build());
		y += gap;

		// Zasieg: [-] etykieta [+]
		this.addRenderableWidget(Button.builder(Component.literal("-"), b -> {
			Tracker.range = Math.max(16, Tracker.range - 16);
			refresh();
		}).bounds(cx - 100, y, 20, 20).build());
		rangeLabel = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
		}).bounds(cx - 78, y, 156, 20).build());
		rangeLabel.active = false;
		this.addRenderableWidget(Button.builder(Component.literal("+"), b -> {
			Tracker.range = Math.min(256, Tracker.range + 16);
			refresh();
		}).bounds(cx + 80, y, 20, 20).build());
		y += gap + 6;

		this.addRenderableWidget(Button.builder(Component.literal("Wyłącz wszystko"), b -> {
			Tracker.disableAll();
			refresh();
		}).bounds(cx - 100, y, 98, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Zamknij"), b -> this.onClose())
				.bounds(cx + 2, y, 98, 20).build());

		refresh();
	}

	private void refresh() {
		tracersToggle.setMessage(state("Tracery (linie do graczy)", Tracker.tracers));
		listToggle.setMessage(state("Lista graczy na ekranie", Tracker.list));
		coordsToggle.setMessage(state("Koordynaty na liście", Tracker.coords));
		rangeLabel.setMessage(Component.literal("Zasięg: " + Tracker.range + " bloków"));
	}

	private static MutableComponent state(String name, boolean on) {
		return Component.literal(name + ": ")
				.append(Component.literal(on ? "WŁ." : "WYŁ.")
						.withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		String text = this.title.getString();
		int titleY = Math.max(30, this.height / 2 - 60) - 14;
		graphics.text(this.font, text, this.width / 2 - this.font.width(text) / 2, titleY, 0xFFFFFFFF, true);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (CheatMenuClient.openMenuKey != null && CheatMenuClient.openMenuKey.matches(event)) {
			this.onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
