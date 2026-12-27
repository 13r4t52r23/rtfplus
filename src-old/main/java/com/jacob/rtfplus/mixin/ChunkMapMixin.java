package com.jacob.rtfplus.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import com.jacob.rtfplus.BiomeSourceHooks;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import raccoonman.reterraforged.world.worldgen.RTFRandomState;

@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {
	@Shadow
	@Final
	ServerLevel level;

	@Shadow
	protected abstract ChunkGenerator generator();

	@Inject(method = "<init>", at = @At("TAIL"))
	private void rtfplus$setup(CallbackInfo callback) {
		if ((Object) this.generator().getBiomeSource() instanceof BiomeSourceHooks hooks) {
			if ((Object) this.randomState instanceof RTFRandomState) {
				hooks.rtfplus$setup(this.level.getSeed());
			}
		}
	}

	@Shadow
	@Final
	private net.minecraft.world.level.levelgen.RandomState randomState;
}
