package com.jacob.rtfplus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import com.jacob.rtfplus.BiomeSourceHooks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import com.jacob.rtfplus.world.StonyDesert;
import net.minecraft.world.level.biome.Biomes;

import com.jacob.rtfplus.CalderaHolder;
import com.jacob.rtfplus.Settings;
import com.jacob.rtfplus.world.Calderas;
import raccoonman.reterraforged.world.worldgen.GeneratorContext;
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

	@Unique
	private volatile Holder<Biome> rtfplus$caldera;
	@Unique
	private volatile Supplier<GeneratorContext> rtfplus$context;

	@Unique
	private volatile Holder<Biome> rtfplus$stony;
	@Unique
	private volatile StonyDesert rtfplus$stonyPatches;

	@Override
	public List<Holder<Biome>> rtfplus$extraBiomes() {
		List<Holder<Biome>> extra = new ArrayList<>();
		if (this.rtfplus$caldera != null) extra.add(this.rtfplus$caldera);
		if (this.rtfplus$stony != null) extra.add(this.rtfplus$stony);
		return extra;
	}

	@Override
	public void rtfplus$setup(long seed, Holder<Biome> caldera, Holder<Biome> stony, Supplier<GeneratorContext> context) {
		this.rtfplus$context = context;
		var biomes = ((BiomeSource) (Object) this).possibleBiomes();
		this.rtfplus$sulfur = Settings.active().sulfurCaves ? BackportSulfurCaves.find(seed, biomes) : null;
		this.rtfplus$pale = Settings.active().buriedPaleGarden ? BuriedPaleGarden.find(seed, biomes) : null;
		this.rtfplus$caldera = caldera;
		this.rtfplus$stonyPatches = new StonyDesert(seed);
		this.rtfplus$stony = stony;
	}

	@WrapMethod(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;")
	private Holder<Biome> rtfplus$biome(int x, int y, int z, Climate.Sampler sampler, Operation<Holder<Biome>> original) {
		Holder<Biome> biome = original.call(x, y, z, sampler);
		BackportSulfurCaves sulfur = this.rtfplus$sulfur;
		if (sulfur != null) {
			biome = sulfur.apply(x, y, z, sampler, biome);
		}
		BuriedPaleGarden pale = this.rtfplus$pale;
		if (pale != null) {
			biome = pale.apply(x, y, z, sampler, biome);
		}
		// x, y, z are quarter block coordinates; caves below y 40 keep their biomes
		Holder<Biome> caldera = this.rtfplus$caldera;
		if (caldera != null && y >= 10) {
			GeneratorContext context = this.rtfplus$context.get();
			if (context != null) {
				Calderas calderas = ((CalderaHolder) (Object) context.lookup.getHeightmap()).rtfplus$calderas();
				if (calderas != null && calderas.contains((x << 2) + 2, (z << 2) + 2)) {
					return caldera;
				}
			}
		}
		Holder<Biome> stony = this.rtfplus$stony;
		if (stony != null && y >= 10 && biome.is(Biomes.DESERT)
				&& this.rtfplus$stonyPatches.covers(x, z, (nx, nz) -> original.call(nx, y, nz, sampler))) {
			return stony;
		}
		return biome;
	}
}
