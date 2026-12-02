package dev.hideclanbysemi.combat;

/** A context change requires a fresh press; no held key leaks into another world or profile. */
public final class ProtectionSuspensionManager {
  private Object world, profile;
  private boolean active, requireRelease;

  public void update(
      boolean enabled,
      boolean pressed,
      boolean focused,
      boolean screenOpen,
      Object currentWorld,
      Object currentProfile) {
    boolean changed = world != currentWorld || profile != currentProfile;
    world = currentWorld;
    profile = currentProfile;
    if (!pressed) requireRelease = false;
    if (changed || !enabled || !focused || screenOpen || world == null || profile == null) {
      active = false;
      if (pressed) requireRelease = true;
      return;
    }
    active = pressed && !requireRelease;
  }

  public boolean active(Object currentWorld, Object currentProfile) {
    return active && world == currentWorld && profile == currentProfile;
  }

  public void reset() {
    active = false;
    requireRelease = true;
  }
}
