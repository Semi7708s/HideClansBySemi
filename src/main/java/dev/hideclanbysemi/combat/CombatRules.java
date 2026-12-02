package dev.hideclanbysemi.combat;

import dev.hideclanbysemi.config.ModConfig;
import dev.hideclanbysemi.detection.*;
import java.util.function.Predicate;

public final class CombatRules {
  public enum Decision {
    VANILLA,
    BLOCK,
    PASSTHROUGH
  }

  private CombatRules() {}

  public static AttackProtectionMode mode(ModConfig.Combat config, boolean suspended) {
    return !config.enabled || suspended ? AttackProtectionMode.NORMAL : config.mode;
  }

  public static Decision decision(AttackProtectionMode mode, boolean protectedAlly) {
    if (!protectedAlly || mode == AttackProtectionMode.NORMAL) return Decision.VANILLA;
    return mode == AttackProtectionMode.BLOCK ? Decision.BLOCK : Decision.PASSTHROUGH;
  }

  public static boolean protectedAlly(DetectionResult result) {
    return result != null
        && !result.excluded()
        && result.confidence() == DetectionConfidence.CONFIRMED;
  }

  public static <T> Predicate<T> targetPredicate(Predicate<T> vanilla, Predicate<T> protectedAlly) {
    return vanilla.and(protectedAlly.negate());
  }

  public record RayBudget(
      double segmentLength, double blockLimitSquared, double entityRangeSquared) {
    public boolean allows(double distanceSquared) {
      return Double.isFinite(distanceSquared)
          && distanceSquared >= 0
          && distanceSquared < blockLimitSquared
          && distanceSquared <= entityRangeSquared
          && distanceSquared <= segmentLength * segmentLength;
    }
  }

  public static RayBudget budget(double blockReach, boolean extended, double blockDistanceSquared) {
    if (!Double.isFinite(blockReach)
        || blockReach <= 0
        || blockReach > (extended ? 5 : 4.5)
        || !Double.isFinite(blockDistanceSquared)
        || blockDistanceSquared < 0
        || blockDistanceSquared > blockReach * blockReach + 1.0e-6) return null;
    double segment = extended ? 6 : blockReach;
    double entityRange = extended ? segment : Math.min(3, blockReach);
    return new RayBudget(
        segment,
        Math.min(blockDistanceSquared, blockReach * blockReach),
        entityRange * entityRange);
  }
}
