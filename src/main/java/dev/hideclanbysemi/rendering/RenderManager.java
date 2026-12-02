package dev.hideclanbysemi.rendering;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class RenderManager {
  public static VisibilityController.State state(Entity entity) {
    var app = HideClanBySemiClient.INSTANCE;
    var client = MinecraftClient.getInstance();
    if (app == null || !(entity instanceof PlayerEntity) || client.player == null)
      return VisibilityController.State.NORMAL;
    return VisibilityController.resolve(
        HideClanBySemiClient.config(),
        app.detection.cache.get(entity.getUuid()),
        entity == client.player,
        client.player.isSpectator(),
        Math.sqrt(client.player.squaredDistanceTo(entity)),
        app.revealing());
  }

  public static boolean hideLabel(Entity entity) {
    var s = state(entity);
    return !s.nametagOnly()
        && (s.hidden()
            || s.mode() == RenderMode.CUSTOM && !HideClanBySemiClient.config().visual.nametag);
  }

  public static int hiddenCount() {
    return HideClanBySemiClient.INSTANCE == null ? 0 : HideClanBySemiClient.INSTANCE.affectedCount;
  }
}
