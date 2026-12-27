package com.jacob.rtfplus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.jacob.rtfplus.CalderaHolder;
import com.jacob.rtfplus.Settings;
import com.jacob.rtfplus.world.Calderas;
import raccoonman.reterraforged.world.worldgen.cell.Cell;
import raccoonman.reterraforged.world.worldgen.cell.rivermap.Rivermap;
import com.jacob.rtfplus.world.VariedContinentGenerator;
import raccoonman.reterraforged.data.worldgen.preset.settings.ContinentType;
import raccoonman.reterraforged.world.worldgen.GeneratorContext;
import raccoonman.reterraforged.world.worldgen.cell.continent.Continent;
import raccoonman.reterraforged.world.worldgen.cell.heightmap.Heightmap;
import raccoonman.reterraforged.world.worldgen.util.Seed;

@Mixin(value = Heightmap.class, remap = false)
public class HeightmapMixin implements CalderaHolder {
	@Unique
	private volatile Calderas rtfplus$calderas;

	@Override
	public Calderas rtfplus$calderas() {
		return this.rtfplus$calderas;
	}

	@Override
	public void rtfplus$calderas(Calderas calderas) {
		this.rtfplus$calderas = calderas;
	}

	@Inject(method = "make", at = @At("RETURN"))
	private static void rtfplus$addCalderas(GeneratorContext context, CallbackInfoReturnable<Heightmap> callback) {
		if (Settings.active().calderas) {
			Heightmap heightmap = callback.getReturnValue();
			((CalderaHolder) (Object) heightmap).rtfplus$calderas(new Calderas(context.seed.root(), heightmap));
		}
	}

	// after the rivers, so they do not cut the rim
	@Inject(method = "applyRivers", at = @At("TAIL"))
	private void rtfplus$caldera(Cell cell, float x, float z, Rivermap rivermap, CallbackInfo callback) {
		Calderas calderas = this.rtfplus$calderas;
		if (calderas != null) {
			calderas.apply(cell, x, z);
		}
	}

	@WrapOperation(method = "make", at = @At(value = "INVOKE", target = "Lraccoonman/reterraforged/data/worldgen/preset/settings/ContinentType;create"))
	private static Continent rtfplus$continent(ContinentType type, Seed seed, GeneratorContext context, Operation<Continent> original) {
		return Settings.active().variedContinents ? new VariedContinentGenerator(seed, context) : original.call(type, seed, context);
	}
}
