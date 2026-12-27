package com.jacob.rtfplus.mixin;

import java.util.LinkedHashSet;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.jacob.rtfplus.BiomeSourceHooks;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;

/** Lists this mod's biomes, so they get their plants and /locate finds them */
@Mixin(BiomeSource.class)
public class BiomeSourceListMixin {
	@Unique
	private Set<Holder<Biome>> rtfplus$biomes;

	@Inject(method = "possibleBiomes", at = @At("RETURN"), cancellable = true)
	private void rtfplus$addCaldera(CallbackInfoReturnable<Set<Holder<Biome>>> callback) {
		if ((Object) this instanceof BiomeSourceHooks hooks && !hooks.rtfplus$extraBiomes().isEmpty()) {
			Set<Holder<Biome>> biomes = this.rtfplus$biomes;
			if (biomes == null) {
				biomes = new LinkedHashSet<>(callback.getReturnValue());
				biomes.addAll(hooks.rtfplus$extraBiomes());
				this.rtfplus$biomes = biomes;
			}
			callback.setReturnValue(biomes);
		}
	}
}
