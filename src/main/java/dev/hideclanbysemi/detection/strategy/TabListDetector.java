package dev.hideclanbysemi.detection.strategy;

import dev.hideclanbysemi.detection.PlayerSnapshot;
import java.util.Set;

public final class TabListDetector {
  public Set<String> tags(PlayerSnapshot p, PatternDetector patterns) {
    return patterns.tags(p.tab(), p.name());
  }
}
