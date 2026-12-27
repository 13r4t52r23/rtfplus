package com.jacob.rtfplus.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.jacob.rtfplus.client.AddonPage;

import raccoonman.reterraforged.client.gui.screen.page.LinkedPageScreen.Page;
import raccoonman.reterraforged.client.gui.screen.presetconfig.CaveSettingsPage;
import raccoonman.reterraforged.client.gui.screen.presetconfig.PresetConfigScreen;
import raccoonman.reterraforged.client.gui.screen.presetconfig.PresetEditorPage;

@Mixin(value = CaveSettingsPage.class, remap = false)
public class CavePageMixin {
	@Inject(method = "next", at = @At("RETURN"), cancellable = true)
	private void rtfplus$addPage(CallbackInfoReturnable<Optional<Page>> callback) {
		PresetConfigScreen screen = (PresetConfigScreen) ((BisectedPageAccessor) this).rtfplus$screen();
		callback.setReturnValue(Optional.of(new AddonPage(screen, ((PresetEditorPage) (Object) this).getPreset())));
	}
}
