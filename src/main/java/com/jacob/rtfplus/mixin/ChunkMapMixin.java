package com.jacob.rtfplus.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import com.jacob.rtfplus.BiomeSourceHooks;
import com.jacob.rtfplus.Settings;
import com.jacob.rtfplus.world.StonyDesert;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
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
				Holder<Biome> caldera = null;
				if (Settings.active().calderas && this.level.dimension() == Level.OVERWORLD) {
					caldera = this.level.registryAccess().registryOrThrow(Registries.BIOME)
							.getHolder(ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("rtfplus", "caldera")))
							.orElse(null);
				}
				RTFRandomState state = (RTFRandomState) (Object) this.randomState;
				Holder<Biome> stony = null;
				if (Settings.active().stonyDesert && this.level.dimension() == Level.OVERWORLD) {
					stony = this.level.registryAccess().registryOrThrow(Registries.BIOME).getHolder(StonyDesert.KEY).orElse(null);
				}
				hooks.rtfplus$setup(this.level.getSeed(), caldera, stony, state::generatorContext);
			}
		}
	}

	@Shadow
	@Final
	private net.minecraft.world.level.levelgen.RandomState randomState;
}
