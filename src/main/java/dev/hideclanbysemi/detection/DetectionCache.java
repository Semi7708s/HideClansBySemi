package dev.hideclanbysemi.detection;

import java.util.*;

public final class DetectionCache {
  private static final DetectionResult NOT_ANALYZED =
      DetectionResult.unknown("Ainda não analisado / Not analyzed");
  private Map<UUID, DetectionResult> results = Map.of();
  public long updatedAt;

  public void replace(Map<UUID, DetectionResult> values) {
    results = Map.copyOf(values);
    updatedAt = System.currentTimeMillis();
  }

  public DetectionResult get(UUID id) {
    return results.getOrDefault(id, NOT_ANALYZED);
  }

  public Map<UUID, DetectionResult> all() {
    return results;
  }

  public int size() {
    return results.size();
  }

  public void clear() {
    results = Map.of();
    updatedAt = 0;
  }
}
