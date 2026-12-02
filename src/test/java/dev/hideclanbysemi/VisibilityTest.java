package dev.hideclanbysemi;

import static org.junit.jupiter.api.Assertions.*;

import dev.hideclanbysemi.config.ModConfig;
import dev.hideclanbysemi.detection.*;
import dev.hideclanbysemi.rendering.*;
import dev.hideclanbysemi.reveal.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class VisibilityTest {
  ModConfig c;
  DetectionResult ally =
      new DetectionResult(DetectionConfidence.CONFIRMED, "manual", "", true, false);

  VisibilityController.State state(boolean reveal, double distance) {
    return VisibilityController.resolve(c, ally, false, false, distance, reveal);
  }

  @BeforeEach
  void setup() {
    c = new ModConfig();
    c.enabled = true;
  }

  @Test
  void disabledIsNormal() {
    c.enabled = false;
    assertEquals(RenderMode.NORMAL, state(false, 10).mode());
  }

  @Test
  void activationRestoresHidden() {
    c.enabled = false;
    assertEquals(RenderMode.NORMAL, state(false, 10).mode());
    c.enabled = true;
    assertTrue(state(false, 10).hidden());
  }

  @Test
  void localNeverHidden() {
    assertEquals(
        RenderMode.NORMAL, VisibilityController.resolve(c, ally, true, false, 1, false).mode());
  }

  @Test
  void unknownNeverHidden() {
    assertEquals(
        RenderMode.NORMAL,
        VisibilityController.resolve(c, DetectionResult.unknown(""), false, false, 1, false)
            .mode());
  }

  @Test
  void exceptionNeverHidden() {
    var excluded = new DetectionResult(DetectionConfidence.CONFIRMED, "", "", true, true);
    assertEquals(
        RenderMode.NORMAL,
        VisibilityController.resolve(c, excluded, false, false, 1, false).mode());
  }

  @Test
  void probableRespectsThreshold() {
    var probable = new DetectionResult(DetectionConfidence.PROBABLE, "", "", false, false);
    assertEquals(
        RenderMode.NORMAL,
        VisibilityController.resolve(c, probable, false, false, 1, false).mode());
    c.detection.minimum = DetectionConfidence.PROBABLE;
    assertTrue(VisibilityController.resolve(c, probable, false, false, 1, false).hidden());
  }

  @Test
  void spectatorOption() {
    assertEquals(
        RenderMode.NORMAL, VisibilityController.resolve(c, ally, false, true, 1, false).mode());
    c.advanced.affectSpectator = true;
    assertTrue(VisibilityController.resolve(c, ally, false, true, 1, false).hidden());
  }

  @Test
  void maximumDistanceBoundary() {
    c.distance.limited = true;
    c.distance.maximum = 64;
    assertTrue(state(false, 64).hidden());
    assertEquals(RenderMode.NORMAL, state(false, 64.1).mode());
  }

  @Test
  void unlimitedDistance() {
    assertTrue(state(false, 10000).hidden());
  }

  @Test
  void proximityBoundary() {
    c.distance.proximity = true;
    assertEquals(RenderMode.NORMAL, state(false, 2).mode());
    assertTrue(state(false, 2.01).hidden());
  }

  @Test
  void partialProximity() {
    c.distance.proximity = true;
    c.distance.proximityPartial = true;
    assertEquals(RenderMode.TRANSPARENT, state(false, 1).mode());
    assertEquals(.2, state(false, 1).alpha());
  }

  @Test
  void revealOverridesDistance() {
    c.distance.limited = true;
    c.distance.maximum = 1;
    c.reveal.mode = RevealMode.TRANSPARENT;
    assertEquals(RenderMode.TRANSPARENT, state(true, 100).mode());
  }

  @Test
  void revealDisabled() {
    c.reveal.enabled = false;
    assertTrue(state(true, 10).hidden());
  }

  @Test
  void nametagReveal() {
    c.reveal.mode = RevealMode.NAMETAG_ONLY;
    assertTrue(state(true, 10).nametagOnly());
    assertFalse(state(true, 10).hidden());
  }

  @Test
  void transparentRevealOpacity() {
    c.reveal.mode = RevealMode.TRANSPARENT;
    c.reveal.opacity = .7;
    assertEquals(.7, state(true, 10).alpha());
  }

  @ParameterizedTest
  @EnumSource(RenderMode.class)
  void fullRevealRestoresEveryMode(RenderMode mode) {
    c.mode = mode;
    assertEquals(RenderMode.NORMAL, state(true, 10).mode());
    assertEquals(mode, c.mode);
    assertEquals(mode, state(false, 10).mode());
  }

  @Test
  void modeChangedDuringRevealIsPreserved() {
    assertEquals(RenderMode.NORMAL, state(true, 10).mode());
    c.mode = RenderMode.CUSTOM;
    assertEquals(RenderMode.NORMAL, state(true, 10).mode());
    assertEquals(RenderMode.CUSTOM, state(false, 10).mode());
  }

  @Test
  void holdReleaseAndFocus() {
    var r = new TemporaryRevealManager();
    Object world = new Object();
    assertTrue(r.update(true, true, true, true, false, world));
    assertTrue(r.active());
    assertFalse(r.update(true, true, true, true, false, world));
    assertTrue(r.update(true, true, false, true, false, world));
    assertFalse(r.active());
    r.update(true, true, true, true, false, world);
    r.update(true, true, true, false, false, world);
    assertFalse(r.active());
  }

  @Test
  void menusCancelReveal() {
    var r = new TemporaryRevealManager();
    Object world = new Object();
    r.update(true, true, true, true, false, world);
    r.update(true, true, true, true, true, world);
    assertFalse(r.active());
  }

  @Test
  void disconnectCancelsReveal() {
    var r = new TemporaryRevealManager();
    r.update(true, true, true, true, false, new Object());
    r.update(true, true, true, true, false, null);
    assertFalse(r.active());
  }

  @Test
  void worldChangeCancelsReveal() {
    var r = new TemporaryRevealManager();
    r.update(true, true, true, true, false, new Object());
    r.update(true, true, true, true, false, new Object());
    assertFalse(r.active());
  }

  @Test
  void featureDisableCancelsReveal() {
    var r = new TemporaryRevealManager();
    Object world = new Object();
    r.update(true, true, true, true, false, world);
    r.update(true, false, true, true, false, world);
    assertFalse(r.active());
  }

  @Test
  void modDisableCancelsReveal() {
    var r = new TemporaryRevealManager();
    Object world = new Object();
    r.update(true, true, true, true, false, world);
    r.update(false, true, true, true, false, world);
    assertFalse(r.active());
  }

  @Test
  void resetClearsWorldAndState() {
    var r = new TemporaryRevealManager();
    r.update(true, true, true, true, false, new Object());
    r.reset();
    assertFalse(r.active());
    assertTrue(r.update(true, true, true, true, false, new Object()));
  }
}
