package com.jacob.rtfplus.client;

import java.util.Optional;
import java.util.function.Consumer;

import com.jacob.rtfplus.Settings;

import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import raccoonman.reterraforged.client.gui.screen.page.LinkedPageScreen.Page;
import raccoonman.reterraforged.client.gui.screen.presetconfig.PresetConfigScreen;
import raccoonman.reterraforged.client.gui.screen.presetconfig.PresetEditorPage;
import raccoonman.reterraforged.client.gui.screen.presetconfig.PresetListPage.PresetEntry;

public class AddonPage extends PresetEditorPage {
	private final Page previous, next;

	public AddonPage(PresetConfigScreen screen, PresetEntry preset, Page previous, Page next) {
		super(screen, preset);
		this.previous = previous;
		this.next = next;
	}

	@Override
	public Component title() {
		return Component.literal("RTF Plus");
	}

	@Override
	public void init() {
		super.init();
		Settings settings = Settings.menu();
		this.toggle("Varied Continents", "Irregular continents with island chains. Replaces the Continent Type.", settings.variedContinents, (v) -> settings.variedContinents = v);
		this.toggle("Regional Temperature", "Patches of warm and cold instead of bands.", settings.regionalTemperature, (v) -> settings.regionalTemperature = v);
		this.toggle("Sulfur Caves Fix", "Places VanillaBackport's sulfur caves.", settings.sulfurCaves, (v) -> settings.sulfurCaves = v);
		this.toggle("Oak-shaped Poplars", "Dappled forest trees take oak shapes. Needs Custom Biome Features.", settings.poplarOaks, (v) -> settings.poplarOaks = v);
		this.toggle("Buried Pale Garden", "Experimental: pale garden only underground.", settings.buriedPaleGarden, (v) -> settings.buriedPaleGarden = v);
	}

	private void toggle(String name, String tooltip, boolean value, Consumer<Boolean> setter) {
		CycleButton<Boolean> button = CycleButton.onOffBuilder(value)
				.withTooltip((v) -> Tooltip.create(Component.literal(tooltip)))
				.create(0, 0, 200, 20, Component.literal(name), (b, v) -> {
					setter.accept(v);
					Settings.save();
					this.regenerate();
				});
		this.left.addWidget(button);
	}

	@Override
	public Optional<Page> previous() {
		return Optional.of(this.previous);
	}

	@Override
	public Optional<Page> next() {
		return Optional.of(this.next);
	}
}
