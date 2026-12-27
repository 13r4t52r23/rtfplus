package com.jacob.rtfplus;

import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod("rtfplus")
public class RTFPlus {
	public RTFPlus() {
		NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> {
			var server = event.getServer();
			boolean newWorld = server.getWorldData().overworldData().getGameTime() == 0L;
			Settings.openWorld(server.getWorldPath(LevelResource.ROOT).resolve("rtfplus.json"), newWorld);
		});
		NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> Settings.closeWorld());
	}
}
