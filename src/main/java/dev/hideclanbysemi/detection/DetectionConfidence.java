package dev.hideclanbysemi.detection;

public enum DetectionConfidence {
  UNKNOWN,
  PROBABLE,
  CONFIRMED;

  public boolean meets(DetectionConfidence minimum) {
    return this != UNKNOWN && ordinal() >= minimum.ordinal();
  }
}
