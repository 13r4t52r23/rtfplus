package com.jacob.rtfplus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import net.neoforged.fml.loading.FMLPaths;

/** The menu edits config/rtfplus.json; each world keeps the copy it was created with */
public class Settings {
	public boolean variedContinents = true;
	public boolean regionalTemperature = true;
	public boolean sulfurCaves = true;
	public boolean poplarOaks = true;
	public boolean buriedPaleGarden = true;
	// off by default, so worlds made before it stay as they were
	public boolean calderas = false;
	public boolean stonyDesert = false;

	private static final Gson GSON = new Gson();
	private static final Path GLOBAL = FMLPaths.CONFIGDIR.get().resolve("rtfplus.json");
	private static Settings menu;
	private static volatile Settings world;

	public static Settings menu() {
		if (menu == null) {
			Settings read = read(GLOBAL);
			menu = read != null ? read : new Settings();
		}
		return menu;
	}

	public static Settings active() {
		Settings open = world;
		return open != null ? open : menu();
	}

	public static void save() {
		write(GLOBAL, menu());
	}

	static void openWorld(Path file, boolean newWorld) {
		Settings saved = read(file);
		if (saved == null) {
			saved = new Settings();
			if (newWorld) {
				saved = GSON.fromJson(GSON.toJson(menu()), Settings.class);
			} else {
				// a world made without this mod stays as it was
				saved.variedContinents = saved.regionalTemperature = saved.sulfurCaves = saved.poplarOaks = saved.buriedPaleGarden = false;
			}
			write(file, saved);
		}
		world = saved;
	}

	static void closeWorld() {
		world = null;
	}

	private static Settings read(Path file) {
		try {
			return Files.exists(file) ? GSON.fromJson(Files.readString(file), Settings.class) : null;
		} catch (IOException | JsonParseException e) {
			throw new IllegalStateException("Could not read " + file, e);
		}
	}

	private static void write(Path file, Settings settings) {
		try {
			Files.writeString(file, GSON.toJson(settings));
		} catch (IOException e) {
			throw new IllegalStateException("Could not write " + file, e);
		}
	}
}
