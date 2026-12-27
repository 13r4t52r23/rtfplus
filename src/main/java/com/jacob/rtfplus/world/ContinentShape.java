package com.jacob.rtfplus.world;

/**
 * Shapes of the VARIED continents, in units of one grid square. Each continent is a union of
 * meandering thick chains, side arms and island chains, with gulfs cut out, then warped. No Minecraft types, so it can be previewed alone.
 */
public final class ContinentShape {
	// blob: from (ax, ay) to (bx, by), radius ra at the start, rb at the end
	private record Blob(float ax, float ay, float bx, float by, float ra, float rb) {
		float depth(float x, float y) {
			float dx = bx - ax, dy = by - ay;
			float len = dx * dx + dy * dy;
			float t = len > 0 ? Math.max(0, Math.min(1, ((x - ax) * dx + (y - ay) * dy) / len)) : 0;
			float ox = x - ax - dx * t, oy = y - ay - dy * t;
			return ra + (rb - ra) * t - (float) Math.sqrt(ox * ox + oy * oy);
		}
	}

	public static final class Plate {
		public final int cellX, cellY;
		public final float x, y;
		private final Blob[] land, water;
		private final float ragged;

		private Plate(int cellX, int cellY, float x, float y, Blob[] land, Blob[] water, float ragged) {
			this.cellX = cellX; this.cellY = cellY; this.x = x; this.y = y;
			this.land = land; this.water = water; this.ragged = ragged;
		}

		/** How far inside this continent a point is, negative in the sea */
		private float depth(float px, float py) {
			float depth = -1.0F;
			for (Blob blob : land) depth = smoothMax(depth, blob.depth(px, py), 0.04F);
			for (Blob gulf : water) depth = Math.min(depth, -gulf.depth(px, py));
			return depth;
		}
	}

	public record Sample(float depth, Plate plate) {}

	private final int seed, octaves;
	private final float jitter, skipping, variance, gain, lacunarity;
	private final java.util.concurrent.ConcurrentHashMap<Long, Plate> plates = new java.util.concurrent.ConcurrentHashMap<>();

	public ContinentShape(int seed, float jitter, float skipping, float variance, int octaves, float gain, float lacunarity) {
		this.seed = seed; this.jitter = jitter; this.skipping = skipping; this.variance = variance;
		this.octaves = Math.max(1, octaves); this.gain = gain; this.lacunarity = lacunarity;
	}

	public Sample sample(float x, float y) {
		// broad warp bends whole landmasses, fine warp details the coast
		float bx = x + 0.2F * noise(x * 1.6F, y * 1.6F, 1), by = y + 0.2F * noise(x * 1.6F, y * 1.6F, 2);
		float fx = 0, fy = 0, amp = 1, freq = 5;
		for (int i = 0; i < octaves; i++) {
			fx += amp * noise(bx * freq, by * freq, 3 + i * 2);
			fy += amp * noise(bx * freq, by * freq, 4 + i * 2);
			amp *= Math.min(0.6F, Math.max(0.35F, gain * 1.8F));
			freq *= Math.min(2.5F, Math.max(1.8F, lacunarity));
		}
		int cx = (int) Math.floor(bx), cy = (int) Math.floor(by);
		float best = -1.0F;
		Plate owner = null;
		for (int dy = -2; dy <= 2; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				Plate plate = plate(cx + dx, cy + dy);
				// no lobe reaches further than this
				if (plate.land.length == 0 || Math.abs(bx - plate.x) > 1.65F || Math.abs(by - plate.y) > 1.65F) continue;
				float depth = plate.depth(bx + fx * 0.06F * plate.ragged, by + fy * 0.06F * plate.ragged);
				if (owner == null || depth > best) { best = depth; owner = plate; }
			}
		}
		return new Sample(best, owner != null ? owner : plate(cx, cy));
	}

	/** Where the middle of a continent ends up after the broad warp, in grid squares */
	public float[] center(Plate plate) {
		float x = plate.x, y = plate.y;
		for (int i = 0; i < 8; i++) {
			float nx = plate.x - 0.2F * noise(x * 1.6F, y * 1.6F, 1);
			float ny = plate.y - 0.2F * noise(x * 1.6F, y * 1.6F, 2);
			x = (x + nx) * 0.5F;
			y = (y + ny) * 0.5F;
		}
		return new float[] { x, y };
	}

	private Plate plate(int cx, int cy) {
		long key = (long) cx << 32 | cy & 0xFFFFFFFFL;
		Plate plate = plates.get(key);
		if (plate == null) {
			if (plates.size() > 4096) plates.clear();
			plate = create(cx, cy);
			plates.put(key, plate);
		}
		return plate;
	}

	private Plate create(int cx, int cy) {
		java.util.Random random = new java.util.Random(seed * 341873128712L + cx * 132897987541L + cy * 42317861L);
		random.nextInt();
		float x = cx + 0.5F + (random.nextFloat() - 0.5F) * jitter;
		float y = cy + 0.5F + (random.nextFloat() - 0.5F) * jitter;
		boolean origin = cx == 0 && cy == 0;
		if (!origin && random.nextFloat() < skipping) return new Plate(cx, cy, x, y, new Blob[0], new Blob[0], 1);

		float size = origin ? 1 : 1 - variance * random.nextFloat() * 1.6F;
		size = Math.max(0.35F, size) * 1.1F;
		float ragged = 0.5F + random.nextFloat();

		// as in EXPERIMENTAL: a meandering main chain whose thickness changes from joint to joint
		java.util.List<Blob> land = new java.util.ArrayList<>();
		float angle = random.nextFloat() * 6.2831855F;
		float core = (0.13F + random.nextFloat() * 0.09F) * size;
		float length = (0.2F + random.nextFloat() * 0.12F) * size;
		float px = x - (float) Math.cos(angle) * length, py = y - (float) Math.sin(angle) * length;
		float radius = core * (0.5F + random.nextFloat());
		float[][] joints = new float[4][];
		joints[0] = new float[] { px, py, angle + 3.1415927F };
		for (int i = 1; i < 4; i++) {
			// the second joint is the middle of the continent
			float ex = i == 1 ? x : px + (float) Math.cos(angle) * length;
			float ey = i == 1 ? y : py + (float) Math.sin(angle) * length;
			float next = i == 1 ? core * 1.3F : core * (0.4F + random.nextFloat() * 1.1F);
			land.add(new Blob(px, py, ex, ey, radius, next));
			joints[i] = new float[] { ex, ey, angle };
			px = ex;
			py = ey;
			radius = next;
			angle += (random.nextFloat() - 0.5F) * 2.6F;
		}
		// side arms, as in the first VARIED shapes
		for (int i = random.nextInt(3); i > 0; i--) {
			float a = random.nextFloat() * 6.2831855F, reach = (0.2F + random.nextFloat() * 0.3F) * size;
			land.add(new Blob(x, y, x + (float) Math.cos(a) * reach, y + (float) Math.sin(a) * reach, core, core * 0.25F));
		}
		// chains of ever smaller islands trailing off the ends, as in EXPERIMENTAL
		for (int chain = random.nextInt(3); chain > 0; chain--) {
			float[] joint = joints[random.nextBoolean() ? 0 : 3];
			float a = joint[2] + (random.nextFloat() - 0.5F) * 1.6F;
			float ix = joint[0], iy = joint[1], r = core * 0.6F, gap = core * 1.7F;
			for (int i = 0; i < 3; i++) {
				ix += (float) Math.cos(a) * gap;
				iy += (float) Math.sin(a) * gap;
				if (Math.abs(ix - x) > 1.3F || Math.abs(iy - y) > 1.3F) break;
				float tail = r * 1.1F;
				land.add(new Blob(ix, iy, ix + (float) Math.cos(a + 0.8F) * tail, iy + (float) Math.sin(a + 0.8F) * tail, r, r * 0.5F));
				a += (random.nextFloat() - 0.5F) * 0.9F;
				r *= 0.75F;
				gap *= 0.85F;
			}
		}

		// gulfs: narrow wedges from outside toward the middle, stopping short of the center
		Blob[] water = new Blob[random.nextInt(3)];
		for (int i = 0; i < water.length; i++) {
			float a = random.nextFloat() * 6.2831855F;
			float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
			float inner = (0.12F + random.nextFloat() * 0.12F) * size, outer = 0.65F * size;
			water[i] = new Blob(x + cos * outer, y + sin * outer, x + cos * inner, y + sin * inner,
					(0.07F + random.nextFloat() * 0.1F) * size, 0.01F);
		}
		return new Plate(cx, cy, x, y, land.toArray(new Blob[0]), water, ragged);
	}

	private static float smoothMax(float a, float b, float k) {
		float h = Math.max(k - Math.abs(a - b), 0) / k;
		return Math.max(a, b) + h * h * k * 0.25F;
	}

	// value noise, -1 to 1
	private float noise(float x, float y, int layer) {
		int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
		float tx = x - ix, ty = y - iy;
		tx = tx * tx * (3 - 2 * tx);
		ty = ty * ty * (3 - 2 * ty);
		float top = hash(ix, iy, layer) + (hash(ix + 1, iy, layer) - hash(ix, iy, layer)) * tx;
		float bottom = hash(ix, iy + 1, layer) + (hash(ix + 1, iy + 1, layer) - hash(ix, iy + 1, layer)) * tx;
		return top + (bottom - top) * ty;
	}

	private float hash(int x, int y, int layer) {
		int h = (seed + layer * 1013) ^ x * 501125321 ^ y * 1136930381;
		h *= 0x27D4EB2D;
		h ^= h >>> 15;
		return (h & 0xFFFF) / 32767.5F - 1;
	}
}
