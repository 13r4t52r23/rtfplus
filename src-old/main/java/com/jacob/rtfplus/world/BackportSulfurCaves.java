package com.jacob.rtfplus.world;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * VanillaBackport's sulfur caves ask for a weirdness this mod's land does not have, so they are placed here
 * instead: patches underground and inland, leaving the other cave biomes alone.
 */
public class BackportSulfurCaves {
	private static final ResourceLocation ID = ResourceLocation.withDefaultNamespace("sulfur_caves");
	private static final TagKey<Biome> CAVES = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", "is_cave"));

	private final SimplexNoise noise;
	private final Holder<Biome> biome;

	private BackportSulfurCaves(long seed, Holder<Biome> biome) {
		this.noise = new SimplexNoise(RandomSource.create(seed ^ 0x53554C46L));
		this.biome = biome;
	}

	/** null when the biome source does not have the biome (no VanillaBackport, or turned off in its config) */
	public static BackportSulfurCaves find(long seed, Iterable<Holder<Biome>> biomes) {
		for (Holder<Biome> biome : biomes) {
			if (biome.is(ID)) {
				return new BackportSulfurCaves(seed, biome);
			}
		}
		return null;
	}

	// x, y, z in biome (quarter block) coordinates
	public Holder<Biome> apply(int x, int y, int z, Climate.Sampler sampler, Holder<Biome> current) {
		// patches roughly 150 to 250 blocks across; raise the threshold to make them rarer
		if (this.noise.getValue(x / 60.0D, z / 60.0D) < 0.6D) {
			return current;
		}
		if (current.is(CAVES) || current.is(Biomes.LUSH_CAVES) || current.is(Biomes.DRIPSTONE_CAVES) || current.is(Biomes.DEEP_DARK)) {
			return current;
		}
		Climate.TargetPoint point = sampler.sample(x, y, z);
		float depth = Climate.unquantizeCoord(point.depth());
		boolean underground = depth >= 0.2F && depth <= 0.9F;
		return underground && Climate.unquantizeCoord(point.continentalness()) > -0.19F ? this.biome : current;
	}
}
