package dev.hideclanbysemi.combat;

import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.*;

public final class CombatTargeting {
  private CombatTargeting() {}

  public static Entity passthrough(
      MinecraftClient client, Entity original, Predicate<Entity> protectedAlly) {
    Entity camera = client.getCameraEntity();
    if (camera != client.player
        || client.world == null
        || client.interactionManager == null
        || !(client.crosshairTarget instanceof EntityHitResult current)
        || current.getEntity() != original) return null;
    double reach = client.interactionManager.getReachDistance();
    if (CombatRules.budget(reach, client.interactionManager.hasExtendedReach(), 0) == null)
      return null;
    float delta = client.getTickDelta();
    Vec3d start = camera.getCameraPosVec(delta);
    HitResult block = camera.raycast(reach, delta, false);
    if (block == null) return null;
    var budget =
        CombatRules.budget(
            reach,
            client.interactionManager.hasExtendedReach(),
            start.squaredDistanceTo(block.getPos()));
    if (budget == null) return null;
    Vec3d direction = camera.getRotationVec(1.0f);
    Vec3d end = start.add(direction.multiply(budget.segmentLength()));
    Box search =
        camera.getBoundingBox().stretch(direction.multiply(budget.segmentLength())).expand(1);
    Predicate<Entity> vanilla = entity -> !entity.isSpectator() && entity.canHit();
    EntityHitResult baseline =
        ProjectileUtil.raycast(camera, start, end, search, vanilla, budget.blockLimitSquared());
    // A changed camera/targeting pipeline is not assumed equivalent to vanilla picking.
    if (baseline == null
        || baseline.getEntity() != original
        || !budget.allows(start.squaredDistanceTo(baseline.getPos()))) return null;
    EntityHitResult selected =
        ProjectileUtil.raycast(
            camera,
            start,
            end,
            search,
            CombatRules.targetPredicate(vanilla, protectedAlly),
            budget.blockLimitSquared());
    if (selected == null || !budget.allows(start.squaredDistanceTo(selected.getPos()))) return null;
    return selected.getEntity();
  }
}
