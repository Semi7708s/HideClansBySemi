package dev.hideclanbysemi.detection.strategy;

import dev.hideclanbysemi.detection.PlayerSnapshot;
import java.util.Set;

public final class NametagDetector {
  public Set<String> tags(PlayerSnapshot p, PatternDetector patterns) {
    return patterns.tags(p.nametag(), p.name());
  }
}
