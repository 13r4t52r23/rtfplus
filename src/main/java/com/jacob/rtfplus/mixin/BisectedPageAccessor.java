package com.jacob.rtfplus.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.client.gui.screens.Screen;
import raccoonman.reterraforged.client.gui.screen.page.BisectedPage;

@Mixin(value = BisectedPage.class, remap = false)
public interface BisectedPageAccessor {
	@Accessor("screen")
	Screen rtfplus$screen();
}
