package com.jacob.rtfplus.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.spongepowered.asm.mixin.Mixin;
import com.jacob.rtfplus.Settings;
import com.jacob.rtfplus.world.StonyDesert;
import com.jacob.rtfplus.world.BuriedPaleDecoration;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import raccoonman.reterraforged.world.worldgen.RTFRandomState;

@Mixin(ChunkGenerator.class)
public class DecorationMixin {
	@Inject(method = "applyBiomeDecoration", at = @At("HEAD"))
	private void rtfplus$stony(WorldGenLevel level, ChunkAccess chunk, StructureManager structures, CallbackInfo callback) {
		if (Settings.active().stonyDesert && (Object) level.getLevel().getChunkSource().randomState() instanceof RTFRandomState) {
			StonyDesert.decorate(level, chunk);
		}
	}

	@Inject(method = "applyBiomeDecoration", at = @At("TAIL"))
	private void rtfplus$pale(WorldGenLevel level, ChunkAccess chunk, StructureManager structures, CallbackInfo callback) {
		if (Settings.active().buriedPaleGarden && (Object) level.getLevel().getChunkSource().randomState() instanceof RTFRandomState) {
			BuriedPaleDecoration.decorate(level, chunk);
		}
	}
}
