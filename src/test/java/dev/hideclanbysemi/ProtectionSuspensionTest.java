package dev.hideclanbysemi;

import static org.junit.jupiter.api.Assertions.*;

import dev.hideclanbysemi.combat.*;
import org.junit.jupiter.api.*;

class ProtectionSuspensionTest {
  final Object world = new Object(), profile = new Object();
  ProtectionSuspensionManager manager;

  @BeforeEach
  void setup() {
    manager = new ProtectionSuspensionManager();
    update(false, true, false);
  }

  void update(boolean pressed, boolean focused, boolean screen) {
    manager.update(true, pressed, focused, screen, world, profile);
  }

  boolean active() {
    return manager.active(world, profile);
  }

  @Test
  void holdAndRelease() {
    update(true, true, false);
    assertTrue(active());
    update(false, true, false);
    assertFalse(active());
  }

  @Test
  void featureDisabled() {
    manager.update(false, true, true, false, world, profile);
    assertFalse(active());
  }

  @Test
  void focusLossRestoresAndRequiresFreshPress() {
    update(true, true, false);
    assertTrue(active());
    update(true, false, false);
    assertFalse(active());
    update(true, true, false);
    assertFalse(active());
    update(false, true, false);
    update(true, true, false);
    assertTrue(active());
  }

  @Test
  void menuOpeningRestoresAndLatches() {
    update(true, true, false);
    update(true, true, true);
    assertFalse(active());
    update(true, true, false);
    assertFalse(active());
  }

  @Test
  void disconnectionRestores() {
    update(true, true, false);
    manager.update(true, true, true, false, null, profile);
    assertFalse(active());
    assertFalse(manager.active(null, profile));
  }

  @Test
  void worldChangeRestoresImmediately() {
    update(true, true, false);
    Object other = new Object();
    assertFalse(manager.active(other, profile));
    manager.update(true, true, true, false, other, profile);
    assertFalse(manager.active(other, profile));
    manager.update(true, false, true, false, other, profile);
    manager.update(true, true, true, false, other, profile);
    assertTrue(manager.active(other, profile));
  }

  @Test
  void profileChangeRestoresImmediately() {
    update(true, true, false);
    Object other = new Object();
    assertFalse(manager.active(world, other));
    manager.update(true, true, true, false, world, other);
    assertFalse(manager.active(world, other));
  }

  @Test
  void missingProfileCannotSuspend() {
    manager.update(true, true, true, false, world, null);
    assertFalse(manager.active(world, null));
  }

  @Test
  void resetOnModToggleRestoresWithoutChangingSettings() {
    update(true, true, false);
    manager.reset();
    assertFalse(active());
    update(true, true, false);
    assertFalse(active());
    update(false, true, false);
    update(true, true, false);
    assertTrue(active());
  }

  @Test
  void disableAndReenableRequiresRelease() {
    update(true, true, false);
    manager.update(false, true, true, false, world, profile);
    update(true, true, false);
    assertFalse(active());
    update(false, true, false);
    update(true, true, false);
    assertTrue(active());
  }

  @Test
  void heldKeyAtInitialConnectionIsNotInherited() {
    var fresh = new ProtectionSuspensionManager();
    fresh.update(true, true, true, false, world, profile);
    assertFalse(fresh.active(world, profile));
  }

  @Test
  void independentFromVisualRevealManager() {
    var reveal = new dev.hideclanbysemi.reveal.TemporaryRevealManager();
    reveal.update(true, true, true, true, false, world);
    assertFalse(active());
    update(true, true, false);
    assertTrue(active());
    reveal.reset();
    assertTrue(active());
    manager.reset();
    assertFalse(active());
    assertFalse(reveal.active());
  }
}
