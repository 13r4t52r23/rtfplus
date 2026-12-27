package com.jacob.rtfplus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import com.jacob.rtfplus.BiomeSourceHooks;
import com.jacob.rtfplus.Settings;
import com.jacob.rtfplus.world.BackportSulfurCaves;
import com.jacob.rtfplus.world.BuriedPaleGarden;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;

@Mixin(MultiNoiseBiomeSource.class)
public class BiomeSourceMixin implements BiomeSourceHooks {
	@Unique
	private volatile BackportSulfurCaves rtfplus$sulfur;
	@Unique
	private volatile BuriedPaleGarden rtfplus$pale;

	@Override
	public void rtfplus$setup(long seed) {
		var biomes = ((BiomeSource) (Object) this).possibleBiomes();
		this.rtfplus$sulfur = Settings.active().sulfurCaves ? BackportSulfurCaves.find(seed, biomes) : null;
		this.rtfplus$pale = Settings.active().buriedPaleGarden ? BuriedPaleGarden.find(seed, biomes) : null;
	}

	@WrapMethod(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;")
	private Holder<Biome> rtfplus$biome(int x, int y, int z, Climate.Sampler sampler, Operation<Holder<Biome>> original) {
		Holder<Biome> biome = original.call(x, y, z, sampler);
		BackportSulfurCaves sulfur = this.rtfplus$sulfur;
		if (sulfur != null) {
			biome = sulfur.apply(x, y, z, sampler, biome);
		}
		BuriedPaleGarden pale = this.rtfplus$pale;
		return pale != null ? pale.apply(x, y, z, sampler, biome) : biome;
	}
}
