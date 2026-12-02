package dev.hideclanbysemi.mixin;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class DetectionUpdatesMixin {
  private static void dirty() {
    if (HideClanBySemiClient.INSTANCE != null) HideClanBySemiClient.INSTANCE.detection.invalidate();
  }

  @Inject(method = "onTeam", at = @At("TAIL"))
  private void team(TeamS2CPacket packet, CallbackInfo ci) {
    dirty();
  }

  @Inject(method = "onPlayerList", at = @At("TAIL"))
  private void list(PlayerListS2CPacket packet, CallbackInfo ci) {
    dirty();
  }

  @Inject(method = "onPlayerRemove", at = @At("TAIL"))
  private void removed(PlayerRemoveS2CPacket packet, CallbackInfo ci) {
    dirty();
  }
}
