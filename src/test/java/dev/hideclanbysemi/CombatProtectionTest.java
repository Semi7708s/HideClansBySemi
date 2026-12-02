package dev.hideclanbysemi;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.*;
import dev.hideclanbysemi.combat.*;
import dev.hideclanbysemi.config.*;
import dev.hideclanbysemi.detection.*;
import dev.hideclanbysemi.profile.ProfileManager;
import dev.hideclanbysemi.rendering.*;
import dev.hideclanbysemi.reveal.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class CombatProtectionTest {
  @TempDir Path dir;
  final DetectionResult ally =
      new DetectionResult(DetectionConfidence.CONFIRMED, "manual", "", true, false);

  CombatRules.Decision decision(ModConfig c, DetectionResult result, boolean suspended) {
    return CombatRules.decision(
        CombatRules.mode(c.combat, suspended), CombatRules.protectedAlly(result));
  }

  ModConfig block() {
    var c = new ModConfig();
    c.combat.enabled = true;
    c.combat.mode = AttackProtectionMode.BLOCK;
    return c;
  }

  @Test
  void defaultsPreserveVanilla() {
    var c = new ModConfig();
    assertFalse(c.combat.enabled);
    assertEquals(AttackProtectionMode.NORMAL, c.combat.mode);
    assertFalse(c.combat.notifications);
    assertFalse(c.combat.sound);
    assertFalse(c.combat.hud);
    assertFalse(c.combat.suspendEnabled);
    assertEquals(CombatRules.Decision.VANILLA, decision(c, ally, false));
  }

  @Test
  void normalAllowsConfirmedAlly() {
    var c = block();
    c.combat.mode = AttackProtectionMode.NORMAL;
    assertEquals(CombatRules.Decision.VANILLA, decision(c, ally, false));
  }

  @Test
  void blockProtectsConfirmedAlly() {
    assertEquals(CombatRules.Decision.BLOCK, decision(block(), ally, false));
  }

  @Test
  void passthroughRequestsFilteredPicking() {
    var c = block();
    c.combat.mode = AttackProtectionMode.PASSTHROUGH;
    assertEquals(CombatRules.Decision.PASSTHROUGH, decision(c, ally, false));
  }

  @ParameterizedTest
  @EnumSource(AttackProtectionMode.class)
  void unknownAndEnemiesKeepVanilla(AttackProtectionMode mode) {
    var c = block();
    c.combat.mode = mode;
    assertEquals(
        CombatRules.Decision.VANILLA,
        decision(c, DetectionResult.unknown("No matching clan / enemy"), false));
  }

  @Test
  void exceptionWinsEvenWithConfirmedResult() {
    var result = new DetectionResult(DetectionConfidence.CONFIRMED, "exception", "", true, true);
    assertEquals(CombatRules.Decision.VANILLA, decision(block(), result, false));
  }

  @Test
  void probableNotProtectedEvenIfVisualThresholdLowered() {
    var c = block();
    c.detection.minimum = DetectionConfidence.PROBABLE;
    assertEquals(
        CombatRules.Decision.VANILLA,
        decision(
            c, new DetectionResult(DetectionConfidence.PROBABLE, "team", "", false, false), false));
  }

  @Test
  void missingCacheEntryKeepsVanilla() {
    assertFalse(CombatRules.protectedAlly(null));
    assertEquals(
        CombatRules.Decision.VANILLA,
        decision(block(), new DetectionCache().get(UUID.randomUUID()), false));
  }

  @Test
  void realDetectionConflictRemainsUnknown() {
    var c = block();
    c.detection.manualTag = "ABC";
    var local =
        new PlayerSnapshot(
            UUID.randomUUID(), "Local", "team", "", "", "[ABC] Local", "[ABC] Local");
    var target =
        new PlayerSnapshot(
            UUID.randomUUID(), "Other", "team", "", "", "[ABC] Other", "[XYZ] Other");
    var result = new DetectionEngine(c).classify(local, target);
    assertEquals(DetectionConfidence.UNKNOWN, result.confidence());
    assertEquals(CombatRules.Decision.VANILLA, decision(c, result, false));
  }

  @Test
  void manualUuidAllyUsesExistingDetection() {
    var c = block();
    UUID id = UUID.randomUUID();
    ManualAllyManager.put(c.allies, id, "Other");
    var local = new PlayerSnapshot(UUID.randomUUID(), "Local", "", "", "", "Local", "Local");
    var target = new PlayerSnapshot(id, "Other", "", "", "", "Other", "Other");
    var result = new DetectionEngine(c).classify(local, target);
    assertEquals(CombatRules.Decision.BLOCK, decision(c, result, false));
    ManualAllyManager.put(c.exceptions, id, "Other");
    assertEquals(
        CombatRules.Decision.VANILLA,
        decision(c, new DetectionEngine(c).classify(local, target), false));
  }

  @ParameterizedTest
  @EnumSource(RenderMode.class)
  void protectionIndependentOfEveryVisualMode(RenderMode mode) {
    var c = block();
    c.mode = mode;
    c.enabled = false;
    assertEquals(CombatRules.Decision.BLOCK, decision(c, ally, false));
    assertEquals(
        RenderMode.NORMAL, VisibilityController.resolve(c, ally, false, false, 1, false).mode());
  }

  @Test
  void visualHidingWorksWithoutProtection() {
    var c = new ModConfig();
    c.enabled = true;
    assertTrue(VisibilityController.resolve(c, ally, false, false, 1, false).hidden());
    assertEquals(CombatRules.Decision.VANILLA, decision(c, ally, false));
  }

  @ParameterizedTest
  @EnumSource(RevealMode.class)
  void revealDoesNotSuspendProtection(RevealMode reveal) {
    var c = block();
    c.enabled = true;
    c.reveal.mode = reveal;
    VisibilityController.resolve(c, ally, false, false, 1, true);
    assertEquals(CombatRules.Decision.BLOCK, decision(c, ally, false));
    assertEquals(AttackProtectionMode.BLOCK, c.combat.mode);
  }

  @Test
  void temporarySuspensionPreservesConfiguredMode() {
    var c = block();
    assertEquals(CombatRules.Decision.VANILLA, decision(c, ally, true));
    assertEquals(AttackProtectionMode.BLOCK, c.combat.mode);
    assertEquals(CombatRules.Decision.BLOCK, decision(c, ally, false));
  }

  @Test
  void changedModeDuringSuspensionRestoresNewMode() {
    var c = block();
    assertEquals(CombatRules.Decision.VANILLA, decision(c, ally, true));
    c.combat.mode = AttackProtectionMode.PASSTHROUGH;
    assertEquals(CombatRules.Decision.PASSTHROUGH, decision(c, ally, false));
  }

  @ParameterizedTest
  @EnumSource(AttackProtectionMode.class)
  void disabledAlwaysPreservesOriginalBehavior(AttackProtectionMode mode) {
    var c = block();
    c.combat.enabled = false;
    c.combat.mode = mode;
    assertEquals(CombatRules.Decision.VANILLA, decision(c, ally, false));
  }

  @Test
  void lowerConfidenceNeverBecomesConfirmedThroughCombat() {
    var c = block();
    var result =
        new DetectionResult(DetectionConfidence.PROBABLE, "Automatic tag", "abc", false, false);
    decision(c, result, false);
    assertEquals(DetectionConfidence.PROBABLE, result.confidence());
  }

  @Test
  void oldJsonWithoutCombatSectionLoadsDisabled() {
    var json = ConfigManager.GSON.toJsonTree(new ModConfig()).getAsJsonObject();
    json.remove("combat");
    var c = ConfigValidator.validate(ConfigManager.GSON.fromJson(json, ModConfig.class));
    assertNotNull(c.combat);
    assertFalse(c.combat.enabled);
    assertEquals(AttackProtectionMode.NORMAL, c.combat.mode);
  }

  @Test
  void nullOrInvalidSectionRecoversSafely() {
    var c = new ModConfig();
    c.combat = null;
    assertFalse(ConfigValidator.validate(c).combat.enabled);
    var invalid =
        ConfigManager.GSON.fromJson(
            "{\"combat\":{\"enabled\":true,\"mode\":\"INVALID\"}}", ModConfig.class);
    ConfigValidator.validate(invalid);
    assertEquals(AttackProtectionMode.NORMAL, invalid.combat.mode);
    assertEquals(CombatRules.Decision.VANILLA, decision(invalid, ally, false));
  }

  @Test
  void combatSettingsRoundTrip() {
    var c = block();
    c.combat.mode = AttackProtectionMode.PASSTHROUGH;
    c.combat.notifications = true;
    c.combat.sound = true;
    c.combat.hud = true;
    c.combat.suspendEnabled = true;
    var store = new ConfigManager(dir);
    assertTrue(store.save(dir.resolve("profile.json"), c));
    assertEquals(
        ConfigManager.GSON.toJson(c.combat),
        ConfigManager.GSON.toJson(store.load(dir.resolve("profile.json")).combat));
  }

  @Test
  void perServerProfilesKeepIndependentProtection() {
    var p = new ProfileManager(new ConfigManager(dir));
    String first = p.create("First", false);
    p.current.combat.enabled = true;
    p.current.combat.mode = AttackProtectionMode.BLOCK;
    p.associate("first.example");
    String second = p.create("Second", false);
    p.current.combat.enabled = true;
    p.current.combat.mode = AttackProtectionMode.PASSTHROUGH;
    p.associate("second.example");
    p.select("default");
    assertFalse(p.current.combat.enabled);
    p.forServer("first.example");
    assertEquals(first, p.index.active);
    assertEquals(AttackProtectionMode.BLOCK, p.current.combat.mode);
    p.forServer("second.example");
    assertEquals(second, p.index.active);
    assertEquals(AttackProtectionMode.PASSTHROUGH, p.current.combat.mode);
  }

  @Test
  void exportImportAndDuplicatePreserveCombat() throws Exception {
    var p = new ProfileManager(new ConfigManager(dir));
    p.current.combat.enabled = true;
    p.current.combat.mode = AttackProtectionMode.BLOCK;
    p.current.combat.hud = true;
    p.exportProfile();
    Files.copy(dir.resolve("export.json"), dir.resolve("import.json"));
    assertTrue(p.importProfile());
    assertEquals(AttackProtectionMode.BLOCK, p.current.combat.mode);
    p.create("Copy", true);
    p.current.combat.mode = AttackProtectionMode.NORMAL;
    p.select("default");
    assertEquals(AttackProtectionMode.BLOCK, p.current.combat.mode);
  }

  @Test
  void combatTranslationsAndNinthTabExist() throws Exception {
    for (String language : List.of("pt_br", "en_us")) {
      try (var input =
          getClass().getResourceAsStream("/assets/hideclanbysemi/lang/" + language + ".json")) {
        var json =
            JsonParser.parseReader(
                    new java.io.InputStreamReader(input, java.nio.charset.StandardCharsets.UTF_8))
                .getAsJsonObject();
        assertTrue(json.has("tab.combat"));
        assertTrue(json.has("key.hideclanbysemi.suspendProtection"));
        for (var field : ModConfig.Combat.class.getFields()) {
          assertTrue(json.has("setting.combat." + field.getName()));
          assertTrue(json.has("setting.combat." + field.getName() + ".tip"));
        }
        for (String state : List.of("OFF", "BLOCK", "PASSTHROUGH", "SUSPENDED"))
          assertTrue(json.has("combat.status." + state));
      }
    }
  }
}
