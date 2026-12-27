package com.jacob.rtfplus.mixin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.jacob.rtfplus.client.AddonPage;

import raccoonman.reterraforged.client.gui.screen.presetconfig.CaveSettingsPage;
import raccoonman.reterraforged.client.gui.screen.presetconfig.PresetConfigScreen;
import raccoonman.reterraforged.client.gui.screen.presetconfig.PresetListPage.PresetEntry;

/** Adds the RTFplus side tab under Caves */
@Mixin(value = PresetConfigScreen.class, remap = false)
public class PresetTabsMixin {
	@Shadow
	@Final
	@Mutable
	private static List<Object> TABS;

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void rtfplus$addTab(CallbackInfo callback) {
		try {
			// PresetConfigScreen.Tab is a private detail of ReTerraForged, hence the reflection
			Class<?> tabClass = TABS.get(0).getClass();
			Constructor<?> constructor = tabClass.getDeclaredConstructor(String.class, Class.class, BiFunction.class);
			constructor.setAccessible(true);
			Method type = tabClass.getDeclaredMethod("type");
			type.setAccessible(true);

			int index = TABS.size();
			for (int i = 0; i < TABS.size(); i++) {
				if (type.invoke(TABS.get(i)) == CaveSettingsPage.class) {
					index = i + 1;
					break;
				}
			}

			BiFunction<PresetConfigScreen, PresetEntry, AddonPage> page = AddonPage::new;
			List<Object> tabs = new ArrayList<>(TABS);
			tabs.add(index, constructor.newInstance("RTFplus", AddonPage.class, page));
			TABS = List.copyOf(tabs);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Could not add the RTFplus tab", e);
		}
	}
}
