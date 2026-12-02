package dev.hideclanbysemi;

import static org.junit.jupiter.api.Assertions.*;

import dev.hideclanbysemi.config.*;
import dev.hideclanbysemi.profile.ProfileManager;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PersistenceTest {
  @TempDir Path dir;

  @Test
  void missingFileUsesDefaults() {
    assertFalse(new ConfigManager(dir).load(dir.resolve("missing.json")).enabled);
  }

  @Test
  void roundTripAllSections() {
    var s = new ConfigManager(dir);
    var c = new ModConfig();
    c.reveal.opacity = .75;
    c.allies.put("name:other", "Other");
    c.exceptions.put("name:visible", "Visible");
    c.detection.manualTag = "ABC";
    c.hud.x = 99;
    c.visual.armor = true;
    assertTrue(s.save(dir.resolve("config.json"), c));
    var loaded = s.load(dir.resolve("config.json"));
    assertEquals(ConfigManager.GSON.toJson(c), ConfigManager.GSON.toJson(loaded));
  }

  @Test
  void invalidFileBackedUp() throws Exception {
    Files.writeString(dir.resolve("bad.json"), "{broken");
    var s = new ConfigManager(dir);
    assertNotNull(s.load(dir.resolve("bad.json")));
    assertFalse(s.lastError.isBlank());
    try (var files = Files.list(dir)) {
      assertEquals(2, files.count());
    }
  }

  @Test
  void invalidValuesClamped() {
    var c = new ModConfig();
    c.opacity = Double.NaN;
    c.distance.maximum = -1;
    c.distance.radius = 999;
    c.hud.scale = 100;
    c.advanced.updateTicks = 0;
    ConfigValidator.validate(c);
    assertEquals(.05, c.opacity);
    assertEquals(1, c.distance.maximum);
    assertEquals(32, c.distance.radius);
    assertEquals(2, c.hud.scale);
    assertEquals(5, c.advanced.updateTicks);
  }

  @Test
  void nullSectionsRepaired() {
    var c = new ModConfig();
    c.detection = null;
    c.distance = null;
    c.reveal = null;
    c.hud = null;
    c.notices = null;
    c.visual = null;
    c.advanced = null;
    c.allies = null;
    c.exceptions = null;
    assertNotNull(ConfigValidator.validate(c).detection);
    assertNotNull(c.hud);
    assertNotNull(c.allies);
  }

  @ParameterizedTest
  @ValueSource(strings = {"(a+)+", "(a*)*", "(a|aa)", "[", "(?=test)", "(a)\\1", "abc"})
  void unsafeOrInvalidRegexRejected(String regex) {
    assertFalse(ConfigValidator.validRegex(regex));
  }

  @Test
  void safeRegexAccepted() {
    assertTrue(ConfigValidator.validRegex("\\[([A-Z][A-Z][A-Z])\\]"));
  }

  @Test
  void profileIsolation() {
    var p = new ProfileManager(new ConfigManager(dir));
    p.current.detection.manualTag = "ABC";
    p.save();
    String id = p.create("Other", false);
    assertEquals("", p.current.detection.manualTag);
    p.current.detection.manualTag = "XYZ";
    p.select("default");
    assertEquals("ABC", p.current.detection.manualTag);
    p.select(id);
    assertEquals("XYZ", p.current.detection.manualTag);
  }

  @Test
  void duplicateIsDeepCopy() {
    var p = new ProfileManager(new ConfigManager(dir));
    p.current.allies.put("name:other", "Other");
    p.create("Copy", true);
    p.current.allies.clear();
    p.select("default");
    assertEquals(1, p.current.allies.size());
  }

  @Test
  void serverAssociationPersists() {
    var store = new ConfigManager(dir);
    var p = new ProfileManager(store);
    String id = p.create("Server", false);
    p.associate("Example.org:25565");
    p.select("default");
    var next = new ProfileManager(store);
    next.forServer("example.org:25565");
    assertEquals(id, next.index.active);
  }

  @Test
  void deleteRemovesAssociations() throws Exception {
    var p = new ProfileManager(new ConfigManager(dir));
    String id = p.create("Delete", false);
    p.associate("server");
    p.delete(id);
    assertEquals("default", p.index.active);
    assertFalse(p.ids().contains(id));
    assertTrue(p.index.servers.isEmpty());
  }

  @Test
  void defaultProfileProtected() {
    var p = new ProfileManager(new ConfigManager(dir));
    assertThrows(IllegalArgumentException.class, () -> p.delete("default"));
  }

  @Test
  void profilePathTraversalRejected() {
    var p = new ProfileManager(new ConfigManager(dir));
    assertThrows(IllegalArgumentException.class, () -> p.select("../outside"));
  }

  @Test
  void exportImport() {
    var p = new ProfileManager(new ConfigManager(dir));
    p.current.detection.manualTag = "ABC";
    Files.exists(p.exportProfile());
    assertTrue(Files.exists(dir.resolve("export.json")));
    assertDoesNotThrow(() -> Files.copy(dir.resolve("export.json"), dir.resolve("import.json")));
    assertTrue(p.importProfile());
    assertEquals("ABC", p.current.detection.manualTag);
    assertNotEquals("default", p.index.active);
  }

  @Test
  void corruptImportDoesNotReplaceProfile() throws Exception {
    var p = new ProfileManager(new ConfigManager(dir));
    Files.writeString(dir.resolve("import.json"), "broken");
    assertFalse(p.importProfile());
    assertEquals("default", p.index.active);
  }

  @Test
  void atomicSaveLeavesNoTemporaryFiles() throws Exception {
    var s = new ConfigManager(dir);
    assertTrue(s.save(dir.resolve("config.json"), new ModConfig()));
    try (var files = Files.list(dir)) {
      assertEquals(1, files.count());
    }
  }
}
