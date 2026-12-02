package dev.hideclanbysemi.detection;

public record DetectionResult(
    DetectionConfidence confidence, String reason, String tag, boolean manual, boolean excluded) {
  public static DetectionResult unknown(String reason) {
    return new DetectionResult(DetectionConfidence.UNKNOWN, reason, "", false, false);
  }
}
