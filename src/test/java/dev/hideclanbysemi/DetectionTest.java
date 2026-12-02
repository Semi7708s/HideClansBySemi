package dev.hideclanbysemi;

import static org.junit.jupiter.api.Assertions.*;

import dev.hideclanbysemi.config.*;
import dev.hideclanbysemi.detection.*;
import dev.hideclanbysemi.detection.strategy.PatternDetector;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class DetectionTest {
  @Test
  void ignoredRanksRemainCaseInsensitive() {
    var c = new ModConfig();
    c.detection.caseSensitive = true;
    assertTrue(new PatternDetector(c.detection).tags("[VIP] Other", "Other").isEmpty());
  }

  @Test
  void tagCanMatchAccountName() {
    var c = new ModConfig();
    assertEquals(Set.of("abc"), new PatternDetector(c.detection).tags("[ABC] ABC", "ABC"));
  }

  @Test
  void accountMustBeACompleteName() {
    var c = new ModConfig();
    assertTrue(new PatternDetector(c.detection).tags("[ABC] OtherName", "Other").isEmpty());
  }

  private ModConfig c;
  private final UUID localId = UUID.fromString("11111111-1111-1111-1111-111111111111"),
      otherId = UUID.fromString("22222222-2222-2222-2222-222222222222");

  @BeforeEach
  void setup() {
    c = new ModConfig();
  }

  PlayerSnapshot p(UUID id, String name, String team, String text) {
    return new PlayerSnapshot(id, name, team, "", "", text, text);
  }

  PlayerSnapshot local() {
    return p(localId, "Local", "clan", "[ABC] Local");
  }

  PlayerSnapshot other() {
    return p(otherId, "Other", "clan", "[ABC] Other");
  }

  DetectionResult result() {
    return new DetectionEngine(c).classify(local(), other());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "[ABC] Other",
        "(ABC) Other",
        "{ABC} Other",
        "ABC » Other",
        "ABC | Other",
        "ABC - Other",
        "Other [ABC]",
        "Other (ABC)",
        "§a[ABC] §rOther"
      })
  void recognizedFormats(String text) {
    assertEquals(Set.of("abc"), new PatternDetector(c.detection).tags(text, "Other"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "[VIP] Other",
        "[ADMIN] Other",
        "[MVP] Other",
        "[Mod] Other",
        "[Staff] Other",
        "Other",
        "§cOther"
      })
  void ranksAndColorsAreNotClans(String text) {
    assertTrue(new PatternDetector(c.detection).tags(text, "Other").isEmpty());
  }

  @Test
  void normalizesUnicodeAndFormatting() {
    assertEquals("[ABC] Other", PatternDetector.plain("§x§a§b§c§d§e§f[ＡＢＣ] \u200bOther"));
  }

  @Test
  void preservesCaseWhenRequested() {
    c.detection.caseSensitive = true;
    assertEquals(Set.of("ABC"), new PatternDetector(c.detection).tags("[ABC] Other", "Other"));
  }

  @Test
  void customRegexCaptures() {
    c.detection.regex = "<([A-Z][A-Z][A-Z])>";
    assertEquals(Set.of("abc"), new PatternDetector(c.detection).tags("<ABC> Other", "Other"));
  }

  @Test
  void ignoresConfiguredAffixes() {
    c.detection.ignoredAffixes = "[VIP]";
    assertEquals(
        Set.of("abc"), new PatternDetector(c.detection).tags("[VIP] [ABC] Other", "Other"));
  }

  @Test
  void doesNotUseRealNameAsTag() {
    assertTrue(new PatternDetector(c.detection).tags("[ABC]", "ABC").isEmpty());
  }

  @Test
  void permissiveAcceptsBarePrefix() {
    c.detection.sensitivity = ModConfig.Sensitivity.PERMISSIVE;
    assertEquals(Set.of("abc"), new PatternDetector(c.detection).tags("ABC Other", "Other"));
  }

  @Test
  void automaticSourcesAreNotIndependent() {
    assertEquals(DetectionConfidence.PROBABLE, result().confidence());
  }

  @Test
  void manualTagConfirms() {
    c.detection.manualTag = "ABC";
    assertEquals(DetectionConfidence.CONFIRMED, result().confidence());
  }

  @Test
  void manualAllyConfirmsWithoutInformation() {
    ManualAllyManager.put(c.allies, otherId, "Other");
    assertEquals(DetectionConfidence.CONFIRMED, result().confidence());
    assertTrue(result().manual());
  }

  @Test
  void exceptionBeatsManualAndAutomatic() {
    ManualAllyManager.put(c.allies, otherId, "Other");
    ManualAllyManager.put(c.exceptions, null, "Other");
    assertTrue(result().excluded());
    assertEquals(DetectionConfidence.UNKNOWN, result().confidence());
  }

  @Test
  void localIsNeverAlly() {
    ManualAllyManager.put(c.allies, localId, "Local");
    assertEquals(
        DetectionConfidence.UNKNOWN,
        new DetectionEngine(c).classify(local(), local()).confidence());
  }

  @Test
  void noTeamIsNotSharedTeam() {
    assertEquals(
        DetectionConfidence.UNKNOWN,
        new DetectionEngine(c)
            .classify(p(localId, "Local", "", "Local"), p(otherId, "Other", "", "Other"))
            .confidence());
  }

  @Test
  void teamAloneOnlyProbable() {
    assertEquals(
        DetectionConfidence.PROBABLE,
        new DetectionEngine(c)
            .classify(p(localId, "Local", "rank", "Local"), p(otherId, "Other", "rank", "Other"))
            .confidence());
  }

  @Test
  void strictTeamAloneUnknown() {
    c.detection.sensitivity = ModConfig.Sensitivity.STRICT;
    assertEquals(
        DetectionConfidence.UNKNOWN,
        new DetectionEngine(c)
            .classify(p(localId, "Local", "rank", "Local"), p(otherId, "Other", "rank", "Other"))
            .confidence());
  }

  @Test
  void conflictingTagsStayVisible() {
    c.detection.manualTag = "ABC";
    assertEquals(
        DetectionConfidence.UNKNOWN,
        new DetectionEngine(c)
            .classify(local(), p(otherId, "Other", "clan", "[XYZ] Other"))
            .confidence());
  }

  @Test
  void ambiguousTagsStayUnknown() {
    assertEquals(
        DetectionConfidence.UNKNOWN,
        new DetectionEngine(c)
            .classify(local(), p(otherId, "Other", "clan", "[ABC] [XYZ] Other"))
            .confidence());
  }

  @Test
  void disagreementBetweenStrategiesStaysUnknown() {
    var other = new PlayerSnapshot(otherId, "Other", "clan", "", "", "[ABC] Other", "[XYZ] Other");
    assertEquals(
        DetectionConfidence.UNKNOWN, new DetectionEngine(c).classify(local(), other).confidence());
  }

  @Test
  void disablingAutomaticStillAllowsManual() {
    c.detection.automatic = false;
    assertEquals(DetectionConfidence.UNKNOWN, result().confidence());
    ManualAllyManager.put(c.allies, null, "Other");
    assertTrue(result().manual());
  }

  @Test
  void disabledStrategiesProduceNoTag() {
    c.detection.tab = false;
    c.detection.nametag = false;
    c.detection.scoreboard = false;
    assertEquals(DetectionConfidence.UNKNOWN, result().confidence());
  }

  @Test
  void namesResolveToUuid() {
    ManualAllyManager.put(c.allies, null, "Other");
    ManualAllyManager.resolve(c.allies, other());
    assertTrue(c.allies.containsKey(otherId.toString()));
    assertFalse(c.allies.containsKey("name:other"));
  }

  @Test
  void removalClearsNameAndUuid() {
    ManualAllyManager.put(c.allies, otherId, "Other");
    ManualAllyManager.remove(c.allies, otherId, "Other");
    assertTrue(c.allies.isEmpty());
  }

  @Test
  void uuidSurvivesAccountRename() {
    ManualAllyManager.put(c.allies, otherId, "OldName");
    assertTrue(ManualAllyManager.contains(c.allies, other()));
  }

  @Test
  void confidenceThreshold() {
    assertFalse(DetectionConfidence.UNKNOWN.meets(DetectionConfidence.UNKNOWN));
    assertFalse(DetectionConfidence.PROBABLE.meets(DetectionConfidence.CONFIRMED));
    assertTrue(DetectionConfidence.CONFIRMED.meets(DetectionConfidence.PROBABLE));
  }

  @Test
  void cacheReplacementAndClear() {
    var cache = new DetectionCache();
    cache.replace(Map.of(otherId, result()));
    assertEquals(1, cache.size());
    assertEquals(result(), cache.get(otherId));
    cache.replace(Map.of());
    assertEquals(DetectionConfidence.UNKNOWN, cache.get(otherId).confidence());
    cache.clear();
    assertEquals(0, cache.updatedAt);
  }
}
