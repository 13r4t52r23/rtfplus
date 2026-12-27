package com.jacob.rtfplus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import com.jacob.rtfplus.Settings;
import com.jacob.rtfplus.world.PoplarTrees;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

@Mixin(TreeFeature.class)
public class TreeFeatureMixin {
	@WrapMethod(method = "place(Lnet/minecraft/world/level/levelgen/feature/FeaturePlaceContext;)Z")
	private boolean rtfplus$poplar(FeaturePlaceContext<TreeConfiguration> context, Operation<Boolean> original) {
		Boolean placed = Settings.active().poplarOaks ? PoplarTrees.place(context) : null;
		return placed != null ? placed : original.call(context);
	}
}
