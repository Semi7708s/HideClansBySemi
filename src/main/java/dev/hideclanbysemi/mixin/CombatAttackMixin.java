package dev.hideclanbysemi.mixin;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(MinecraftClient.class)
public abstract class CombatAttackMixin {
  @Redirect(
      method = "doAttack()Z",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/network/ClientPlayerInteractionManager;attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"))
  private void manualAttack(
      ClientPlayerInteractionManager interaction, PlayerEntity player, Entity target) {
    var app = HideClanBySemiClient.INSTANCE;
    if (app == null) interaction.attackEntity(player, target);
    else app.combat.attack(interaction, player, target);
  }
}
