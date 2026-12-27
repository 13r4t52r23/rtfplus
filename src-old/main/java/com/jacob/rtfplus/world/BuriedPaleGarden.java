package com.jacob.rtfplus.world;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/** Experimental: the pale garden only underground, in inland patches; dark forest where it was on the surface */
public class BuriedPaleGarden {
	public static final ResourceLocation ID = ResourceLocation.withDefaultNamespace("pale_garden");

	private final SimplexNoise noise;
	private final Holder<Biome> pale, surface;

	private BuriedPaleGarden(long seed, Holder<Biome> pale, Holder<Biome> surface) {
		this.noise = new SimplexNoise(RandomSource.create(seed ^ 0x50414C45L));
		this.pale = pale;
		this.surface = surface;
	}

	/** null without the pale garden or the dark forest */
	public static BuriedPaleGarden find(long seed, Iterable<Holder<Biome>> biomes) {
		Holder<Biome> pale = null, surface = null;
		for (Holder<Biome> biome : biomes) {
			if (biome.is(ID)) pale = biome;
			if (biome.is(Biomes.DARK_FOREST)) surface = biome;
		}
		return pale != null && surface != null ? new BuriedPaleGarden(seed, pale, surface) : null;
	}

	// x, y, z in biome (quarter block) coordinates
	public Holder<Biome> apply(int x, int y, int z, Climate.Sampler sampler, Holder<Biome> current) {
		boolean patch = this.noise.getValue(x / 80.0D, z / 80.0D) > 0.55D;
		if (!patch && !current.is(ID)) {
			return current;
		}
		Climate.TargetPoint point = sampler.sample(x, y, z);
		float depth = Climate.unquantizeCoord(point.depth());
		boolean buried = patch && depth >= 0.2F && depth <= 0.9F && Climate.unquantizeCoord(point.continentalness()) > -0.11F;
		boolean otherCave = current.is(Biomes.LUSH_CAVES) || current.is(Biomes.DRIPSTONE_CAVES) || current.is(Biomes.DEEP_DARK)
				|| current.is(ResourceLocation.withDefaultNamespace("sulfur_caves"));
		if (buried && !otherCave) {
			return this.pale;
		}
		return current.is(ID) ? this.surface : current;
	}
}
