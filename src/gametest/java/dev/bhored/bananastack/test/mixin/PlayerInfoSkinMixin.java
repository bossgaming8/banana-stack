package dev.bhored.bananastack.test.mixin;

import com.mojang.authlib.GameProfile;
import dev.bhored.bananastack.test.ShowcaseSkins;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Dresses the showcase players in the skins from ShowcaseSkins (test client only). */
@Mixin(PlayerInfo.class)
abstract class PlayerInfoSkinMixin {
	@Shadow
	@Final
	private GameProfile profile;

	@Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
	private void bananastack$showcaseSkin(CallbackInfoReturnable<PlayerSkin> cir) {
		if (Boolean.getBoolean("bananastack.showcase")) {
			PlayerSkin skin = ShowcaseSkins.forName(this.profile.name());
			if (skin != null) {
				cir.setReturnValue(skin);
			}
		}
	}
}
