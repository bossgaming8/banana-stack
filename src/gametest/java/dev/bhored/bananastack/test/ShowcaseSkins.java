package dev.bhored.bananastack.test;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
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

	private static PlayerSkin load(Path file, int index) {
		Identifier id = Identifier.fromNamespaceAndPath("bananastack-test", "showcase_skin_" + index);
		try (InputStream in = Files.newInputStream(file)) {
			NativeImage image = NativeImage.read(in);
			Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(file::toString, image));
		} catch (IOException e) {
			throw new IllegalStateException("Could not read skin " + file, e);
		}
		// texturePath is the id the texture was registered under, so the renderer finds it.
		return PlayerSkin.insecure(new ClientAsset.ResourceTexture(id, id), null, null, PlayerModelType.WIDE);
	}
}
