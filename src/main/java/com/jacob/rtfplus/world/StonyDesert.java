package com.jacob.rtfplus.world;

import java.util.function.BiFunction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/** Rock and gravel desert on the fringes of the sand deserts and in patches inside them */
public class StonyDesert {
	public static final ResourceKey<Biome> KEY = ResourceKey.create(Registries.BIOME,
			ResourceLocation.fromNamespaceAndPath("rtfplus", "stony_desert"));

	private final SimplexNoise noise;

	public StonyDesert(long seed) {
		this.noise = new SimplexNoise(RandomSource.create(seed ^ 0x53544F4EL));
	}

	/** x, z in biome (quarter block) coordinates; biomeAt gives the unchanged biome nearby */
	public boolean covers(int x, int z, BiFunction<Integer, Integer, Holder<Biome>> biomeAt) {
		if (this.noise.getValue(x / 90.0D, z / 90.0D) > 0.25D) {
			return true;
		}
		// the outer 96 blocks or so of a desert
		return !biomeAt.apply(x + 24, z).is(Biomes.DESERT) || !biomeAt.apply(x - 24, z).is(Biomes.DESERT)
				|| !biomeAt.apply(x, z + 24).is(Biomes.DESERT) || !biomeAt.apply(x, z - 24).is(Biomes.DESERT);
	}

	/** repaints the ground of this biome, before plants are placed on it */
	public static void decorate(WorldGenLevel level, ChunkAccess chunk) {
		SimplexNoise noise = new SimplexNoise(RandomSource.create(level.getSeed() ^ 0x524F434BL));
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = minX + dx;
				int z = minZ + dz;
				int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, dx, dz);
				pos.set(x, top, z);
				if (!isSoil(level.getBlockState(pos)) || !level.getBiome(pos).is(KEY)) {
					continue;
				}
				double patch = noise.getValue(x / 48.0D, z / 48.0D) + 0.3D * noise.getValue(x / 9.0D, z / 9.0D);
				BlockState surface;
				if (patch > 0.55D) {
					surface = Blocks.STONE.defaultBlockState();
				} else if (patch > 0.35D) {
					surface = Blocks.TERRACOTTA.defaultBlockState();
				} else if (patch < -0.55D) {
					surface = Blocks.SAND.defaultBlockState();
				} else if (patch < -0.1D) {
					surface = Blocks.COARSE_DIRT.defaultBlockState();
				} else {
					surface = Blocks.GRAVEL.defaultBlockState();
				}
				level.setBlock(pos, surface, 2);
				for (int depth = 1; depth <= 3; depth++) {
					pos.set(x, top - depth, z);
					if (isSoil(level.getBlockState(pos))) {
						level.setBlock(pos, Blocks.SANDSTONE.defaultBlockState(), 2);
					}
				}
			}
		}
		boulder(level, chunk, noise);
	}

	// kept inside its own chunk
	private static void boulder(WorldGenLevel level, ChunkAccess chunk, SimplexNoise noise) {
		RandomSource random = RandomSource.create(level.getSeed() ^ chunk.getPos().toLong() * 341873128712L);
		if (random.nextInt(5) != 0) {
			return;
		}
		int dx = 3 + random.nextInt(10);
		int dz = 3 + random.nextInt(10);
		int radius = 1 + random.nextInt(2);
		BlockPos center = new BlockPos(chunk.getPos().getMinBlockX() + dx,
				chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, dx, dz), chunk.getPos().getMinBlockZ() + dz);
		BlockState ground = level.getBlockState(center);
		if (!level.getBiome(center).is(KEY) || !ground.getFluidState().isEmpty()) {
			return;
		}
		BlockState rock = (random.nextBoolean() ? Blocks.STONE : Blocks.TERRACOTTA).defaultBlockState();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, radius, radius))) {
			if (pos.distSqr(center) <= radius * radius + 0.5D) {
				level.setBlock(pos, rock, 2);
			}
		}
	}

	private static boolean isSoil(BlockState state) {
		return state.is(Blocks.SAND) || state.is(Blocks.RED_SAND) || state.is(Blocks.GRASS_BLOCK)
				|| state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.SANDSTONE);
	}
}
