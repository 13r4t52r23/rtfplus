package com.jacob.rtfplus.world;

import raccoonman.reterraforged.data.worldgen.preset.settings.WorldSettings;
import raccoonman.reterraforged.world.worldgen.GeneratorContext;
import raccoonman.reterraforged.world.worldgen.cell.Cell;
import raccoonman.reterraforged.world.worldgen.cell.continent.SimpleContinent;
import raccoonman.reterraforged.world.worldgen.cell.rivermap.Rivermap;
import raccoonman.reterraforged.world.worldgen.noise.NoiseUtil;
import raccoonman.reterraforged.world.worldgen.noise.NoiseUtil.Vec2f;
import raccoonman.reterraforged.world.worldgen.noise.domain.Domain;
import raccoonman.reterraforged.world.worldgen.noise.domain.Domains;
import raccoonman.reterraforged.world.worldgen.noise.module.Line;
import raccoonman.reterraforged.world.worldgen.noise.module.Noise;
import raccoonman.reterraforged.world.worldgen.noise.module.Noises;
import raccoonman.reterraforged.world.worldgen.util.PosUtil;
import raccoonman.reterraforged.world.worldgen.util.Seed;
import raccoonman.reterraforged.world.worldgen.cell.continent.advanced.AdvancedContinentGenerator;

/** Irregular continents (see ContinentShape), with the coasts and river layout of the advanced continents */
public class VariedContinentGenerator extends AdvancedContinentGenerator {
	private final ContinentShape shape;

	public VariedContinentGenerator(Seed seed, GeneratorContext context) {
		super(seed, context);
		WorldSettings.Continent settings = context.preset.world().continent;
		this.shape = new ContinentShape(seed.next(), this.jitter, this.skipThreshold, this.variance,
				settings.continentNoiseOctaves, settings.continentNoiseGain, settings.continentNoiseLacunarity);
	}

	@Override
	public void apply(Cell cell, float x, float z) {
		ContinentShape.Sample sample = this.shape.sample(x * this.frequency, z * this.frequency);
		ContinentShape.Plate plate = sample.plate();
		float depth = Math.max(0.0F, sample.depth());
		float[] center = this.shape.center(plate);
		cell.continentX = (int) (center[0] / this.frequency);
		cell.continentZ = (int) (center[1] / this.frequency);
		cell.continentId = getCellValue(this.seed, plate.cellX, plate.cellY);
		cell.continentDistance = depth;
		float edge = Math.min(1.0F, depth / 0.2F);
		cell.continentEdge = this.getCoastalDistanceValue(x * this.frequency, z * this.frequency, edge);
	}

	// bays can lie between the center and the far coast, so walk outward and stop at the first water
	@Override
	public float getDistanceToOcean(int cx, int cz, float dx, float dz) {
		float limit = this.getDistanceToEdge(cx, cz, dx, dz);
		for (float distance = 32.0F; distance < limit; distance += 32.0F) {
			if (this.getEdgeValue(cx + dx * distance, cz + dz * distance) <= this.controlPoints.shallowOcean) {
				return distance;
			}
		}
		return limit;
	}
}
