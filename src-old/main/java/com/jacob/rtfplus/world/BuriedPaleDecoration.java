package com.jacob.rtfplus.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

/** Dresses the caves of the buried pale garden */
public final class BuriedPaleDecoration {

	private BuriedPaleDecoration() {
	}

	public static void decorate(WorldGenLevel level, ChunkAccess chunk) {
		if (!hasPaleGarden(chunk)) {
			return;
		}
		BlockState moss = block("pale_moss_block");
		BlockState carpet = block("pale_moss_carpet");
		BlockState hanging = block("pale_hanging_moss");
		BlockState flower = block("closed_eyeblossom");
		if (moss.isAir()) {
			return;
		}
		int startX = chunk.getPos().getMinBlockX(), startZ = chunk.getPos().getMinBlockZ();
		RandomSource random = RandomSource.create(level.getSeed() ^ chunk.getPos().toLong() * 0x50414C45L);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = startX; x < startX + 16; x++) {
			for (int z = startZ; z < startZ + 16; z++) {
				int top = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 16;
				for (int y = level.getMinBuildHeight() + 6; y < top; y++) {
					pos.set(x, y, z);
					if (!level.getBlockState(pos).isAir()) {
						continue;
					}
					BlockPos below = pos.below(), above = pos.above();
					boolean floor = level.getBlockState(below).is(BlockTags.MOSS_REPLACEABLE);
					boolean ceiling = level.getBlockState(above).is(BlockTags.MOSS_REPLACEABLE);
					if (!floor && !ceiling || !level.getBiome(pos).is(BuriedPaleGarden.ID)) {
						continue;
					}
					if (floor) {
						if (random.nextFloat() < 0.85F) {
							level.setBlock(below, moss, 2);
						}
						if (level.getBlockState(below).is(moss.getBlock())) {
							float roll = random.nextFloat();
							if (roll < 0.006F) {
								tree(level, pos.immutable(), random);
							} else if (roll < 0.03F) {
								level.setBlock(pos, flower, 2);
							} else if (roll < 0.18F) {
								level.setBlock(pos, carpet, 2);
							}
						}
					} else if (random.nextFloat() < 0.5F) {
						level.setBlock(above, moss, 2);
						if (random.nextFloat() < 0.35F) {
							hang(level, pos.immutable(), hanging, 1 + random.nextInt(4));
						}
					}
				}
			}
		}
	}

	private static boolean hasPaleGarden(ChunkAccess chunk) {
		for (LevelChunkSection section : chunk.getSections()) {
			if (section.getBiomes().maybeHas((biome) -> biome.is(BuriedPaleGarden.ID))) {
				return true;
			}
		}
		return false;
	}

	// a small pale oak, one in five with a creaking heart in its trunk
	private static void tree(WorldGenLevel level, BlockPos base, RandomSource random) {
		BlockState log = block("pale_oak_log");
		BlockState leaves = with(block("pale_oak_leaves"), "persistent", true);
		int height = 4 + random.nextInt(3);
		for (int i = 0; i <= height + 1; i++) {
			if (!level.getBlockState(base.above(i)).isAir()) {
				return;
			}
		}
		for (int i = 0; i < height; i++) {
			level.setBlock(base.above(i), log, 2);
		}
		BlockState heart = block("creaking_heart");
		if (!heart.isAir() && random.nextInt(5) == 0) {
			level.setBlock(base.above(2), with(heart, "natural", true), 2);
		}
		BlockPos crown = base.above(height - 1);
		for (BlockPos leaf : BlockPos.betweenClosed(crown.offset(-2, 0, -2), crown.offset(2, 2, 2))) {
			int spread = Math.abs(leaf.getX() - crown.getX()) + Math.abs(leaf.getZ() - crown.getZ()) + leaf.getY() - crown.getY();
			if (spread <= 3 && level.getBlockState(leaf).isAir()) {
				level.setBlock(leaf, leaves, 2);
				if (leaf.getY() == crown.getY() && random.nextInt(3) == 0) {
					hang(level, leaf.below(), block("pale_hanging_moss"), 1 + random.nextInt(2));
				}
			}
		}
	}

	private static void hang(WorldGenLevel level, BlockPos start, BlockState moss, int length) {
		BlockPos pos = start;
		for (int i = 0; i < length && level.getBlockState(pos).isAir(); i++) {
			boolean tip = i == length - 1 || !level.getBlockState(pos.below()).isAir();
			level.setBlock(pos, with(moss, "tip", tip), 2);
			pos = pos.relative(Direction.DOWN);
		}
	}

	// air when the block is not there (no VanillaBackport)
	private static BlockState block(String name) {
		return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.withDefaultNamespace(name)).map(Block::defaultBlockState).orElse(Blocks.AIR.defaultBlockState());
	}

	private static BlockState with(BlockState state, String name, boolean value) {
		for (Property<?> property : state.getProperties()) {
			if (property instanceof BooleanProperty flag && property.getName().equals(name)) {
				return state.setValue(flag, value);
			}
		}
		return state;
	}
}
