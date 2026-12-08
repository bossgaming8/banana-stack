package dev.bhored.bananastack.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;

/**
 * Skins for the showcase players, read from the PNGs in the folder named by {@code -Dbananastack.skins} (showcase/skins,
 * not in git) in file-name order. Showcase player n wears skin n modulo the number of skins. Without the property the
 * players keep Minecraft's default skins.
 */
public final class ShowcaseSkins {
	private static final Map<String, PlayerSkin> BY_NAME = new HashMap<>();
	private static @Nullable List<Path> files;

	private ShowcaseSkins() {
	}

	/** The skin for showcase player {@code name}, or null to keep the normal one. Client thread only. */
	public static @Nullable PlayerSkin forName(String name) {
		List<Path> skins = files();
		int index = ShowcaseRecorder.indexOf(name);
		if (skins.isEmpty() || index < 0) {
			return null;
		}
		return BY_NAME.computeIfAbsent(name, n -> load(skins.get(index % skins.size()), index));
	}

	private static List<Path> files() {
		if (files == null) {
			String folder = System.getProperty("bananastack.skins");
			files = new ArrayList<>();
			if (folder != null && Files.isDirectory(Path.of(folder))) {
				try (Stream<Path> list = Files.list(Path.of(folder))) {
					list.filter(p -> p.toString().endsWith(".png")).sorted().forEach(files::add);
				} catch (IOException e) {
					throw new IllegalStateException(e);
				}
			}
		}
		return files;
	}

	private static @Nullable PlayerSkin load(Path file, int index) {
		// 26.4 replaced DynamicTexture with the TextureProvider system. Custom showcase skins are not ported yet (they
		// are only used to film the page pictures), so the players keep their default skins on 26.4.
		return null;
	}
}
