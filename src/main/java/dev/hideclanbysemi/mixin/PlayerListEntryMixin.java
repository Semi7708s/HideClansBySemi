package dev.hideclanbysemi.mixin;

import com.mojang.authlib.GameProfile;
import dev.hideclanbysemi.util.LocalSkinCache;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListEntry.class)
public abstract class PlayerListEntryMixin {
  @Shadow
  public abstract GameProfile getProfile();

  // Observe textures already requested by vanilla. The GUI never initiates a skin request.
  @Inject(method = "getSkinTexture", at = @At("RETURN"))
  private void skin(CallbackInfoReturnable<Identifier> cir) {
    LocalSkinCache.remember(getProfile().getId(), cir.getReturnValue());
  }
}
