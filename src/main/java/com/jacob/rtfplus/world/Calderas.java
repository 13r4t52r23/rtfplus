package com.jacob.rtfplus.world;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import raccoonman.reterraforged.world.worldgen.cell.Cell;
import raccoonman.reterraforged.world.worldgen.cell.heightmap.Heightmap;
import raccoonman.reterraforged.world.worldgen.cell.heightmap.Levels;
import raccoonman.reterraforged.world.worldgen.cell.terrain.TerrainType;
import raccoonman.reterraforged.world.worldgen.noise.module.Noise;
import raccoonman.reterraforged.world.worldgen.noise.module.Noises;

/** Collapsed volcanoes: a high rim, steep inner walls, a crater lake and a small central island */
public class Calderas {
	private static final Logger LOGGER = LogUtils.getLogger();
	// at most one caldera per square of this size, kept far enough from its edges to never cross them
	private static final int SPACING = 2500;
	private static final int MARGIN = 600;
	private static final float CHANCE = 0.6F;
	private static final float OUTER = 1.8F;

	private final int seed;
	private final Heightmap heightmap;
	private final Noise wobble;
	private final Map<Long, Optional<Site>> sites = new ConcurrentHashMap<>();

	private record Site(int x, int z, float radius, float base) {
	}

	public Calderas(int seed, Heightmap heightmap) {
		this.seed = seed;
		this.heightmap = heightmap;
		this.wobble = Noises.simplex(seed + 7331, 90, 2);
	}

	/** changes the terrain height of one column */
	public void apply(Cell cell, float x, float z) {
		Site site = this.site(x, z);
		if (site == null) {
			return;
		}
		float distance = this.distance(site, x, z);
		if (distance >= OUTER) {
			return;
		}
		Levels levels = this.heightmap.levels();
		float rim = site.base() + 35 * levels.unit;
		float floor = levels.water - 10 * levels.unit;
		float height;
		if (distance < 0.15F) {
			height = floor + (1.0F - distance / 0.15F) * 22 * levels.unit;
		} else if (distance < 0.55F) {
			height = floor;
		} else if (distance < 1.0F) {
			height = lerp(floor, rim, smooth((distance - 0.55F) / 0.45F));
		} else {
			height = lerp(rim, cell.height, smooth((distance - 1.0F) / (OUTER - 1.0F)));
		}
		cell.height = height;
		if (height < levels.water) {
			cell.terrain = TerrainType.LAKE;
		} else if (cell.terrain.isRiver()) {
			cell.terrain = TerrainType.FLATS;
		}
	}

	/** whether a block column gets the caldera biome */
	public boolean contains(int x, int z) {
		Site site = this.site(x, z);
		return site != null && this.distance(site, x, z) < 1.1F;
	}

	private float distance(Site site, float x, float z) {
		float dx = x - site.x();
		float dz = z - site.z();
		float radius = site.radius() * (1.0F + (this.wobble.compute(x, z, 0) - 0.5F) * 0.3F);
		return (float) Math.sqrt(dx * dx + dz * dz) / radius;
	}

	private Site site(float x, float z) {
		int gridX = (int) Math.floor(x / SPACING);
		int gridZ = (int) Math.floor(z / SPACING);
		long key = ((long) gridX << 32) | (gridZ & 0xFFFFFFFFL);
		Optional<Site> site = this.sites.get(key);
		if (site == null) {
			site = Optional.ofNullable(this.create(gridX, gridZ));
			if (this.sites.putIfAbsent(key, site) == null) {
				site.ifPresent((s) -> LOGGER.info("Caldera at x={} z={}", s.x(), s.z()));
			}
		}
		return site.orElse(null);
	}

	private Site create(int gridX, int gridZ) {
		java.util.Random random = new java.util.Random(this.seed * 31L + gridX * 341873128712L + gridZ * 132897987541L);
		random.nextLong();
		if (random.nextFloat() >= CHANCE) {
			return null;
		}
		int x = gridX * SPACING + MARGIN + random.nextInt(SPACING - 2 * MARGIN);
		int z = gridZ * SPACING + MARGIN + random.nextInt(SPACING - 2 * MARGIN);
		float radius = 170 + random.nextInt(90);

		// only well inland: the center and four points around it
		int reach = (int) (radius * OUTER);
		Levels levels = this.heightmap.levels();
		float base = 0.0F;
		int[][] offsets = { { 0, 0 }, { reach, 0 }, { -reach, 0 }, { 0, reach }, { 0, -reach } };
		for (int i = 0; i < offsets.length; i++) {
			Cell cell = new Cell();
			this.heightmap.applyTerrain(cell, x + offsets[i][0], z + offsets[i][1]);
			if (cell.continentEdge < this.heightmap.controlPoints().inland) {
				return null;
			}
			if (i == 0) {
				base = cell.height;
			}
		}
		float aboveWater = (base - levels.water) / levels.unit;
		return aboveWater >= 3 && aboveWater <= 60 ? new Site(x, z, radius, base) : null;
	}

	private static float smooth(float t) {
		return t * t * (3.0F - 2.0F * t);
	}

	private static float lerp(float from, float to, float t) {
		return from + (to - from) * t;
	}
}
