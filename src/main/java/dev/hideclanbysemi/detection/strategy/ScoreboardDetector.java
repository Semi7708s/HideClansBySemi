package dev.hideclanbysemi.detection.strategy;

import dev.hideclanbysemi.detection.PlayerSnapshot;

public final class ScoreboardDetector {
  public boolean sameTeam(PlayerSnapshot a, PlayerSnapshot b) {
    return !a.team().isBlank() && a.team().equals(b.team());
  }
}
