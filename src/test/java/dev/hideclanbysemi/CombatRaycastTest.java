package dev.hideclanbysemi;

import static org.junit.jupiter.api.Assertions.*;

import dev.hideclanbysemi.combat.*;
import dev.hideclanbysemi.detection.*;
import java.util.*;
import java.util.function.Predicate;
import net.minecraft.util.math.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CombatRaycastTest {
  DetectionResult result(DetectionConfidence confidence, boolean excluded) {
    return new DetectionResult(confidence, "test", "", false, excluded);
  }

  @Test
  void survivalEntityRangeRemainsThreeBlocks() {
    var budget = CombatRules.budget(4.5, false, 4.5 * 4.5);
    assertTrue(budget.allows(9));
    assertFalse(budget.allows(9.00001));
    assertEquals(4.5, budget.segmentLength());
  }

  @Test
  void respectsShorterOriginalReach() {
    var budget = CombatRules.budget(2, false, 4);
    assertTrue(budget.allows(3.99));
    assertFalse(budget.allows(4));
    assertFalse(budget.allows(5));
  }

  @Test
  void creativeUsesVanillaSegmentAndBlockLimit() {
    var budget = CombatRules.budget(5, true, 25);
    assertEquals(6, budget.segmentLength());
    assertTrue(budget.allows(24.99));
    assertFalse(budget.allows(25));
    assertFalse(budget.allows(30));
  }

  @Test
  void wallIsAnInclusiveBarrier() {
    var budget = CombatRules.budget(4.5, false, 2.5 * 2.5);
    assertTrue(budget.allows(2.4 * 2.4));
    assertFalse(budget.allows(2.5 * 2.5));
    assertFalse(budget.allows(2.7 * 2.7));
  }

  @Test
  void cameraInsideObstacleSelectsNothing() {
    var budget = CombatRules.budget(4.5, false, 0);
    assertFalse(budget.allows(0));
    assertFalse(budget.allows(1));
  }

  @ParameterizedTest
  @ValueSource(doubles = {-1, 0, 4.6, 6, 100, Double.NaN, Double.POSITIVE_INFINITY})
  void unsupportedReachFallsBackToBlock(double reach) {
    assertNull(CombatRules.budget(reach, false, 0));
  }

  @Test
  void unsupportedCreativeReachFallsBack() {
    assertNull(CombatRules.budget(5.1, true, 0));
  }

  @Test
  void invalidObstructionDistanceFallsBack() {
    assertNull(CombatRules.budget(4.5, false, Double.NaN));
    assertNull(CombatRules.budget(4.5, false, -1));
    assertNull(CombatRules.budget(4.5, false, 100));
  }

  @Test
  void invalidEntityDistancesAreRejected() {
    var budget = CombatRules.budget(4.5, false, 20.25);
    assertFalse(budget.allows(Double.NaN));
    assertFalse(budget.allows(Double.POSITIVE_INFINITY));
    assertFalse(budget.allows(-1));
  }

  @Test
  void roundingNeverExpandsBlockReach() {
    var budget = CombatRules.budget(5, true, 25 + 1e-8);
    assertFalse(budget.allows(25));
  }

  @Test
  void multipleConfirmedAlliesAreSkipped() {
    var ally = result(DetectionConfidence.CONFIRMED, false);
    var unknown = result(DetectionConfidence.UNKNOWN, false);
    Predicate<DetectionResult> predicate =
        CombatRules.targetPredicate(r -> true, CombatRules::protectedAlly);
    assertEquals(
        List.of(unknown), List.of(ally, ally, unknown).stream().filter(predicate).toList());
  }

  @Test
  void noRemainingTargetProducesNoSelection() {
    var ally = result(DetectionConfidence.CONFIRMED, false);
    assertTrue(
        List.of(ally, ally).stream()
            .filter(CombatRules.targetPredicate(r -> true, CombatRules::protectedAlly))
            .findFirst()
            .isEmpty());
  }

  @Test
  void unknownProbableAndExceptionsAreNotSkipped() {
    var unknown = result(DetectionConfidence.UNKNOWN, false);
    var probable = result(DetectionConfidence.PROBABLE, false);
    var exception = result(DetectionConfidence.CONFIRMED, true);
    var list = List.of(unknown, probable, exception);
    assertEquals(
        list,
        list.stream()
            .filter(CombatRules.targetPredicate(r -> true, CombatRules::protectedAlly))
            .toList());
  }

  @Test
  void vanillaPredicateAlwaysWins() {
    var unknown = result(DetectionConfidence.UNKNOWN, false);
    assertFalse(
        CombatRules.targetPredicate((DetectionResult r) -> false, CombatRules::protectedAlly)
            .test(unknown));
  }

  @Test
  void vanillaBoxRaycastDoesNotSelectOffAxisOrBehindCamera() {
    Vec3d start = new Vec3d(0, 1.6, 0), end = new Vec3d(0, 1.6, 4.5);
    assertTrue(new Box(1, 0, 1, 2, 2, 2).raycast(start, end).isEmpty());
    assertTrue(new Box(-.3, 0, -2, .3, 2, -1).raycast(start, end).isEmpty());
    var hit = new Box(-.3, 0, 2, .3, 2, 2.6).raycast(start, end);
    assertTrue(hit.isPresent());
    assertTrue(
        CombatRules.budget(4.5, false, 20.25).allows(start.squaredDistanceTo(hit.orElseThrow())));
  }

  @Test
  void sameOnAxisIntersectionCannotPassSolidBarrier() {
    Vec3d start = new Vec3d(0, 1.6, 0), end = new Vec3d(0, 1.6, 4.5);
    var wall = new Box(-1, 0, 1, 1, 3, 1.2).raycast(start, end).orElseThrow();
    var target = new Box(-.3, 0, 2, .3, 2, 2.6).raycast(start, end).orElseThrow();
    assertFalse(
        CombatRules.budget(4.5, false, start.squaredDistanceTo(wall))
            .allows(start.squaredDistanceTo(target)));
  }
}
