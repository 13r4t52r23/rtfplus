package com.jacob.rtfplus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.jacob.rtfplus.Settings;
import com.jacob.rtfplus.world.VariedContinentGenerator;
import raccoonman.reterraforged.data.worldgen.preset.settings.ContinentType;
import raccoonman.reterraforged.world.worldgen.GeneratorContext;
import raccoonman.reterraforged.world.worldgen.cell.continent.Continent;
import raccoonman.reterraforged.world.worldgen.cell.heightmap.Heightmap;
import raccoonman.reterraforged.world.worldgen.util.Seed;

@Mixin(value = Heightmap.class, remap = false)
public class HeightmapMixin {
	@WrapOperation(method = "make", at = @At(value = "INVOKE", target = "Lraccoonman/reterraforged/data/worldgen/preset/settings/ContinentType;create"))
	private static Continent rtfplus$continent(ContinentType type, Seed seed, GeneratorContext context, Operation<Continent> original) {
		return Settings.active().variedContinents ? new VariedContinentGenerator(seed, context) : original.call(type, seed, context);
	}
}
