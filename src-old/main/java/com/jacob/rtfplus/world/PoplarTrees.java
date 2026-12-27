package com.jacob.rtfplus.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import raccoonman.reterraforged.world.worldgen.feature.template.TemplateFeature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import raccoonman.reterraforged.data.worldgen.preset.PresetConfiguredFeatures;
import raccoonman.reterraforged.data.worldgen.preset.PresetTemplatePaths;
import raccoonman.reterraforged.world.worldgen.feature.template.template.FeatureTemplate;
import raccoonman.reterraforged.world.worldgen.feature.template.template.TemplateContext;

/** VanillaBackport's poplars grown during world generation take the shapes of this mod's oaks */
public final class PoplarTrees {

	private PoplarTrees() {
	}

	/** null to leave the tree as it is: not a poplar, a sapling, or a world without this mod's trees */
	public static Boolean place(FeaturePlaceContext<TreeConfiguration> context) {
		if (!(context.level() instanceof WorldGenRegion level)) {
			return null;
		}
		RandomSource random = context.random();
		ResourceLocation trunk = BuiltInRegistries.BLOCK.getKey(context.config().trunkProvider.getState(random, context.origin()).getBlock());
		if (!trunk.getPath().equals("poplar_log")) {
			return null;
		}
		String leaves = BuiltInRegistries.BLOCK.getKey(context.config().foliageProvider.getState(random, context.origin()).getBlock()).getPath();
		String color = leaves.replace("_poplar_leaves", "");
		if (!color.equals("red") && !color.equals("orange") && !color.equals("yellow")) {
			return null;
		}
		// there only with the preset's custom biome features
		ConfiguredFeature<?, ?> oak = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(PresetConfiguredFeatures.OAK_FOREST);
		if (oak == null || !(oak.config() instanceof TemplateFeature.Config<?> config)) {
			return null;
		}
		// mostly the forest oaks, with a large one now and then
		List<ResourceLocation> oaks = random.nextInt(8) == 0 ? PresetTemplatePaths.OAK_LARGE : config.templates();
		// a template does not report where its trunk went: the logs that are new around the origin
		Set<BlockPos> before = logs(context);
		boolean placed = paste(context, recolor(oaks, color), config);
		if (placed) {
			Set<BlockPos> logs = logs(context);
			logs.removeAll(before);
			// the poplar's own decorators: its shelf mushrooms
			TreeDecorator.Context decoration = new TreeDecorator.Context(level, (pos, state) -> level.setBlock(pos, state, 19), random, logs, new HashSet<>(), new HashSet<>());
			for (TreeDecorator decorator : context.config().decorators) {
				decorator.place(decoration);
			}
		}
		return placed;
	}

	private static Set<BlockPos> logs(FeaturePlaceContext<TreeConfiguration> context) {
		Set<BlockPos> logs = new HashSet<>();
		BlockPos origin = context.origin();
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-6, 0, -6), origin.offset(6, 24, 6))) {
			if (BuiltInRegistries.BLOCK.getKey(context.level().getBlockState(pos).getBlock()).getPath().equals("poplar_log")) {
				logs.add(pos.immutable());
			}
		}
		return logs;
	}

	private static List<ResourceLocation> recolor(List<ResourceLocation> oaks, String color) {
		List<ResourceLocation> poplars = new ArrayList<>(oaks.size());
		for (ResourceLocation oak : oaks) {
			poplars.add(oak.withPath(oak.getPath().replace("trees/oak/", "trees/poplar/" + color + "/oak/")));
		}
		return poplars;
	}

	private static <T extends TemplateContext> boolean paste(FeaturePlaceContext<?> context, List<ResourceLocation> templates, TemplateFeature.Config<T> config) {
		RandomSource random = context.random();
		Mirror mirror = Mirror.values()[random.nextInt(Mirror.values().length)];
		Rotation rotation = Rotation.values()[random.nextInt(Rotation.values().length)];
		TemplateFeature.Config<T> poplar = new TemplateFeature.Config<>(templates, config.placement(), config.paste(), config.decorator(), config.variety());
		return TemplateFeature.paste(context.level(), random, context.origin(), mirror, rotation, poplar, FeatureTemplate.WORLD_GEN);
	}
}
