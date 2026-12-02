package dev.hideclanbysemi.combat;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.detection.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class CombatProtectionManager {
  public final ProtectionSuspensionManager suspension = new ProtectionSuspensionManager();
  private boolean targetingFailureLogged;

  public void tick(MinecraftClient client) {
    var app = HideClanBySemiClient.INSTANCE;
    var c = HideClanBySemiClient.config();
    suspension.update(
        c.combat.enabled && c.combat.mode != AttackProtectionMode.NORMAL && c.combat.suspendEnabled,
        app.keys.held(client, app.keys.suspendProtection),
        client.isWindowFocused(),
        client.currentScreen != null,
        client.world,
        c);
  }

  public boolean suspended() {
    var app = HideClanBySemiClient.INSTANCE;
    var client = MinecraftClient.getInstance();
    tick(client);
    var c = HideClanBySemiClient.config();
    return c.combat.enabled
        && c.combat.suspendEnabled
        && client.currentScreen == null
        && client.isWindowFocused()
        && client.world != null
        && suspension.active(client.world, c)
        && app.keys.held(client, app.keys.suspendProtection);
  }

  public AttackProtectionMode mode() {
    return CombatRules.mode(HideClanBySemiClient.config().combat, suspended());
  }

  public boolean protectedAlly(Entity entity) {
    var app = HideClanBySemiClient.INSTANCE;
    var client = MinecraftClient.getInstance();
    if (!(entity instanceof PlayerEntity) || entity == client.player) return false;
    var c = HideClanBySemiClient.config();
    if (c.exceptions.containsKey(
            ManualAllyManager.key(entity.getUuid(), entity.getName().getString()))
        || c.exceptions.containsKey(ManualAllyManager.key(null, entity.getName().getString())))
      return false;
    return CombatRules.protectedAlly(app.detection.cache.get(entity.getUuid()));
  }

  public void attack(
      ClientPlayerInteractionManager interaction, PlayerEntity player, Entity original) {
    var settings = HideClanBySemiClient.config().combat;
    if (!settings.enabled || settings.mode == AttackProtectionMode.NORMAL) {
      interaction.attackEntity(player, original);
      return;
    }
    var client = MinecraftClient.getInstance();
    AttackProtectionMode currentMode = mode();
    if (player != client.player
        || client.world == null
        || player.isSpectator()
        || CombatRules.decision(currentMode, protectedAlly(original))
            == CombatRules.Decision.VANILLA) {
      interaction.attackEntity(player, original);
      return;
    }
    if (currentMode == AttackProtectionMode.PASSTHROUGH
        && client.currentScreen == null
        && client.isWindowFocused()) {
      Entity replacement = null;
      try {
        replacement = CombatTargeting.passthrough(client, original, this::protectedAlly);
      } catch (RuntimeException failure) {
        if (!targetingFailureLogged) {
          targetingFailureLogged = true;
          org.slf4j.LoggerFactory.getLogger("hideclanbysemi")
              .warn(
                  "PASSTHROUGH targeting failed ({}); BLOCK fallback used",
                  failure.getClass().getSimpleName());
        }
      }
      if (replacement != null && !protectedAlly(replacement)) {
        interaction.attackEntity(player, replacement);
        return;
      }
    }
    HideClanBySemiClient.INSTANCE.notifications.combatBlocked();
  }
}
