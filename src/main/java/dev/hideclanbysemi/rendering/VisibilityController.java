package dev.hideclanbysemi.rendering;

import dev.hideclanbysemi.config.ModConfig;
import dev.hideclanbysemi.detection.*;

public final class VisibilityController {
  public record State(RenderMode mode, double alpha, boolean nametagOnly) {
    public static final State NORMAL = new State(RenderMode.NORMAL, 1, false);
    public static final State HIDDEN = new State(RenderMode.HIDDEN, 1, false);
    public static final State CUSTOM = new State(RenderMode.CUSTOM, 1, false);
    public static final State LABEL = new State(RenderMode.HIDDEN, 1, true);

    public boolean hidden() {
      return mode == RenderMode.HIDDEN && !nametagOnly;
    }
  }

  public static State resolve(
      ModConfig c,
      DetectionResult result,
      boolean local,
      boolean spectator,
      double distance,
      boolean revealing) {
    if (!c.enabled
        || local
        || (spectator && !c.advanced.affectSpectator)
        || result.excluded()
        || !result.confidence().meets(c.detection.minimum)) return State.NORMAL;
    if (c.mode == RenderMode.NORMAL) return State.NORMAL;
    if (revealing && c.reveal.enabled)
      return switch (c.reveal.mode) {
        case FULL -> State.NORMAL;
        case TRANSPARENT -> new State(RenderMode.TRANSPARENT, c.reveal.opacity, false);
        case NAMETAG_ONLY -> State.LABEL;
      };
    if (c.distance.proximity && distance <= c.distance.radius)
      return c.distance.proximityPartial
          ? new State(RenderMode.TRANSPARENT, c.opacity, false)
          : State.NORMAL;
    if (c.distance.limited && distance > c.distance.maximum) return State.NORMAL;
    return switch (c.mode) {
      case NORMAL -> State.NORMAL;
      case HIDDEN -> State.HIDDEN;
      case CUSTOM -> State.CUSTOM;
      case TRANSPARENT -> new State(RenderMode.TRANSPARENT, c.opacity, false);
    };
  }
}
