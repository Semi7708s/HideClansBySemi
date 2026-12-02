package dev.hideclanbysemi.reveal;

public final class TemporaryRevealManager {
  private boolean active;
  private Object world;

  public boolean update(
      boolean modEnabled,
      boolean featureEnabled,
      boolean pressed,
      boolean focused,
      boolean screenOpen,
      Object currentWorld) {
    boolean next =
        modEnabled
            && featureEnabled
            && pressed
            && focused
            && !screenOpen
            && currentWorld != null
            && (world == null || world == currentWorld);
    world = currentWorld;
    boolean changed = active != next;
    active = next;
    return changed;
  }

  public boolean active() {
    return active;
  }

  public void reset() {
    active = false;
    world = null;
  }
}
