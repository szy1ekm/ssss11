package com.cheatmenu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class CheatMenuClient implements ClientModInitializer {
	public static final String MOD_ID = "cheatmenu";

	/** Klawisz otwierajacy menu (domyslnie P, mozna zmienic w Opcje > Sterowanie). */
	public static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		KeyMapping key = new KeyMapping(
				"key.cheatmenu.open",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_P,
				category
		);
		KeyMappingHelper.registerKeyMapping(key);
		openMenuKey = key;

		// consumeClick() nie odpala sie, gdy jest otwarty jakis ekran (czat, menu), wiec P w czacie nic nie robi
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.consumeClick()) {
				if (client.player != null) {
					client.gui.setScreen(new CheatScreen());
				}
			}
		});

		HudElementRegistry.addLast(
				Identifier.fromNamespaceAndPath(MOD_ID, "tracker"),
				Tracker::extract
		);
	}
}
