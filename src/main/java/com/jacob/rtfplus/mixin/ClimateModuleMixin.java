package com.jacob.rtfplus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.jacob.rtfplus.Settings;
import raccoonman.reterraforged.data.worldgen.preset.settings.ClimateSettings;
import raccoonman.reterraforged.world.worldgen.cell.climate.ClimateModule;
import raccoonman.reterraforged.world.worldgen.noise.module.LegacyTemperature;
import raccoonman.reterraforged.world.worldgen.noise.module.Noise;
import raccoonman.reterraforged.world.worldgen.noise.module.Noises;
import raccoonman.reterraforged.world.worldgen.util.Seed;

@Mixin(value = ClimateModule.class, remap = false)
public class ClimateModuleMixin {
	@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lraccoonman/reterraforged/data/worldgen/preset/settings/ClimateSettings$RangeValue;apply"))
	private Noise rtfplus$regional(ClimateSettings.RangeValue range, Noise noise, Operation<Noise> original, @Local(argsOnly = true) Seed seed, @Local(argsOnly = true) ClimateSettings settings) {
		if (noise instanceof LegacyTemperature && Settings.active().regionalTemperature) {
			Noise patches = Noises.simplex(seed.offset(settings.temperature.seedOffset).offset(1337).next(), Math.max(1, settings.temperature.scale * 3), 2);
			noise = Noises.clamp(Noises.add(Noises.mul(patches, 1.6F), -0.3F), 0.0F, 1.0F);
		}
		return original.call(range, noise);
	}
}
