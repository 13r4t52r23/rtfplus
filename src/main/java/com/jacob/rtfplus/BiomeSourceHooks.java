package com.jacob.rtfplus;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import raccoonman.reterraforged.world.worldgen.GeneratorContext;

public interface BiomeSourceHooks {
	/** caldera and stony are null when this source does not get them */
	void rtfplus$setup(long seed, Holder<Biome> caldera, Holder<Biome> stony, Supplier<GeneratorContext> context);

	/** the biomes of this mod that the source can give */
	List<Holder<Biome>> rtfplus$extraBiomes();
}
