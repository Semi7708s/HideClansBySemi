package dev.hideclanbysemi;

import static org.junit.jupiter.api.Assertions.*;

import dev.hideclanbysemi.config.*;
import dev.hideclanbysemi.keybind.LegacyKeybindings;
import dev.hideclanbysemi.profile.ProfileManager;
import dev.hideclanbysemi.rendering.RenderMode;
import dev.hideclanbysemi.reveal.RevealMode;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class LegacyMigrationTest {
  @TempDir Path root;

  Path old() {
    return root.resolve("hideclanlula");
  }

  Path modern() {
    return root.resolve("hideclanbysemi");
  }

  ProfileManager original() {
    return new ProfileManager(new ConfigManager(old()));
  }

  @Test
  void noLegacyDoesNotCreateAnything() {
    assertEquals(
        LegacyConfigMigration.Status.NO_LEGACY, LegacyConfigMigration.migrate(root).status());
    assertFalse(Files.exists(modern()));
  }

  @Test
  void allProfileSectionsAndIdsSurvive() throws Exception {
    var profiles = original();
    var c = profiles.current;
    UUID id = UUID.fromString("22222222-2222-2222-2222-222222222222");
    c.name = "Meu clã / My clan";
    c.enabled = true;
    c.mode = RenderMode.CUSTOM;
    c.opacity = .35;
    c.allies.put(id.toString(), "Ally");
    c.exceptions.put("name:visible", "Visible");
    c.detection.manualTag = "ABC";
    c.detection.regex = "<([A-Z][A-Z][A-Z])>";
    c.detection.caseSensitive = true;
    c.detection.ignoredTags = "vip,admin,rank";
    c.distance.limited = true;
    c.distance.maximum = 128;
    c.distance.proximity = true;
    c.distance.radius = 3;
    c.visual.armor = true;
    c.visual.shields = true;
    c.hud.x = 120;
    c.hud.y = 60;
    c.hud.scale = 1.5;
    c.hud.textColor = 0xff123456;
    c.reveal.mode = RevealMode.NAMETAG_ONLY;
    c.reveal.opacity = .7;
    c.reveal.sound = true;
    c.notices.channel = ModConfig.NoticeChannel.CHAT;
    c.notices.revealEnd = true;
    c.advanced.updateTicks = 35;
    c.advanced.affectSpectator = true;
    profiles.associate("server.example:25565");
    profiles.save();
    byte[] original = Files.readAllBytes(old().resolve("profiles/default.json"));
    String expected = ConfigManager.GSON.toJson(c);
    assertEquals(
        LegacyConfigMigration.Status.MIGRATED, LegacyConfigMigration.migrate(root).status());
    assertArrayEquals(original, Files.readAllBytes(old().resolve("profiles/default.json")));
    assertArrayEquals(original, Files.readAllBytes(modern().resolve("profiles/default.json")));
    var next = new ProfileManager(new ConfigManager(modern()));
    assertEquals(expected, ConfigManager.GSON.toJson(next.current));
    assertEquals("default", next.index.servers.get("server.example:25565"));
    assertTrue(Files.exists(modern().resolve(LegacyConfigMigration.MARKER)));
  }

  @Test
  void customActiveProfileAndAssociationPreserved() {
    var p = original();
    String id = p.create("Servidor", false);
    p.current.detection.manualTag = "XYZ";
    p.associate("server.example");
    LegacyConfigMigration.migrate(root);
    var next = new ProfileManager(new ConfigManager(modern()));
    assertEquals(id, next.index.active);
    assertEquals("XYZ", next.current.detection.manualTag);
    assertEquals(id, next.index.servers.get("server.example"));
  }

  @Test
  void newConfigurationAlwaysWins() throws Exception {
    original().save();
    Files.createDirectories(modern());
    Files.writeString(modern().resolve("config.json"), "new bytes");
    assertEquals(
        LegacyConfigMigration.Status.NEW_EXISTS, LegacyConfigMigration.migrate(root).status());
    assertEquals("new bytes", Files.readString(modern().resolve("config.json")));
    assertFalse(Files.exists(modern().resolve("profiles")));
  }

  @Test
  void evenEmptyNewDirectoryIsRespected() throws Exception {
    original();
    Files.createDirectories(modern());
    assertEquals(
        LegacyConfigMigration.Status.NEW_EXISTS, LegacyConfigMigration.migrate(root).status());
    try (var files = Files.list(modern())) {
      assertEquals(0, files.count());
    }
  }

  @Test
  void existingTargetFileIsNotOverwritten() throws Exception {
    original();
    Files.writeString(modern(), "keep");
    assertEquals(
        LegacyConfigMigration.Status.NEW_EXISTS, LegacyConfigMigration.migrate(root).status());
    assertEquals("keep", Files.readString(modern()));
  }

  @Test
  void repeatedMigrationDoesNotRecopyDeletedProfiles() throws Exception {
    original();
    LegacyConfigMigration.migrate(root);
    Files.delete(modern().resolve("profiles/default.json"));
    assertEquals(
        LegacyConfigMigration.Status.NEW_EXISTS, LegacyConfigMigration.migrate(root).status());
    assertFalse(Files.exists(modern().resolve("profiles/default.json")));
  }

  @Test
  void corruptJsonIsPreservedAndRecovered() throws Exception {
    original();
    Files.writeString(old().resolve("profiles/default.json"), "{broken");
    var result = LegacyConfigMigration.migrate(root);
    assertEquals(LegacyConfigMigration.Status.MIGRATED, result.status());
    assertEquals(1, result.invalidJson());
    assertEquals("{broken", Files.readString(modern().resolve("profiles/default.json")));
    var next = new ProfileManager(new ConfigManager(modern()));
    assertNotNull(next.current);
    assertFalse(next.current.enabled);
    assertEquals("{broken", Files.readString(old().resolve("profiles/default.json")));
    try (var files = Files.list(modern().resolve("profiles"))) {
      assertTrue(
          files.anyMatch(p -> p.getFileName().toString().startsWith("default.json.invalid-")));
    }
  }

  @Test
  void corruptIndexDoesNotCrashOrDeleteProfiles() throws Exception {
    original();
    Files.writeString(old().resolve("config.json"), "{broken");
    LegacyConfigMigration.migrate(root);
    assertDoesNotThrow(() -> new ProfileManager(new ConfigManager(modern())));
    assertEquals("{broken", Files.readString(old().resolve("config.json")));
    assertTrue(Files.exists(modern().resolve("profiles/default.json")));
  }

  @Test
  void extraFilesIncludingExportsArePreserved() throws Exception {
    original();
    Files.writeString(old().resolve("export.json"), "{}");
    Files.writeString(old().resolve("notes.txt"), "keep bytes");
    LegacyConfigMigration.migrate(root);
    assertEquals("keep bytes", Files.readString(modern().resolve("notes.txt")));
    assertTrue(Files.exists(modern().resolve("export.json")));
  }

  @Test
  void invalidSourceTypeFailsWithoutBlockingStartup() throws Exception {
    Files.writeString(old(), "file");
    assertEquals(LegacyConfigMigration.Status.FAILED, LegacyConfigMigration.migrate(root).status());
    assertEquals("file", Files.readString(old()));
    assertFalse(Files.exists(modern()));
  }

  @Test
  void interruptedMigrationPublishesNoPartialDirectory() throws Exception {
    original();
    Files.writeString(old().resolve(LegacyConfigMigration.MARKER), "{}");
    assertEquals(LegacyConfigMigration.Status.FAILED, LegacyConfigMigration.migrate(root).status());
    assertFalse(Files.exists(modern()));
    assertTrue(Files.exists(old().resolve("profiles/default.json")));
    try (var files = Files.list(root)) {
      assertEquals(1, files.count());
    }
  }

  @Test
  void missingOptionsReturnsEmpty() {
    assertTrue(LegacyKeybindings.read(root.resolve("options.txt")).isEmpty());
  }

  @Test
  void migratesAllSixKeybindingsAndBacksUpBytes() throws Exception {
    Path file = root.resolve("options.txt");
    StringBuilder text = new StringBuilder("fullscreen:false\n");
    for (String action : LegacyKeybindings.ACTIONS)
      text.append("key_key.hideclanlula.").append(action).append(":key.keyboard.g\n");
    Files.writeString(file, text);
    var migrated = LegacyKeybindings.read(file);
    assertEquals(6, migrated.size());
    assertEquals("key.keyboard.g", migrated.get("menu"));
    assertEquals(text.toString(), Files.readString(file));
    assertEquals(text.toString(), Files.readString(root.resolve(LegacyKeybindings.BACKUP)));
  }

  @Test
  void newNativeBindingWinsIndividually() throws Exception {
    Path file = root.resolve("options.txt");
    Files.writeString(
        file,
        "key_key.hideclanlula.menu:key.keyboard.k\n"
            + "key_key.hideclanbysemi.menu:key.keyboard.p\n"
            + "key_key.hideclanlula.reveal:key.mouse.4\n");
    var migrated = LegacyKeybindings.read(file);
    assertFalse(migrated.containsKey("menu"));
    assertEquals("key.mouse.4", migrated.get("reveal"));
  }

  @Test
  void unboundLegacyBindingIsPreserved() throws Exception {
    Path file = root.resolve("options.txt");
    Files.writeString(file, "key_key.hideclanlula.reveal:key.keyboard.unknown\n");
    assertEquals("key.keyboard.unknown", LegacyKeybindings.read(file).get("reveal"));
  }

  @Test
  void corruptOptionsLinesAreIgnored() throws Exception {
    Path file = root.resolve("options.txt");
    Files.writeString(
        file, "broken\nkey_key.hideclanlula.menu:not-a-key\nkey_key.hideclanlula.reveal:\n");
    assertTrue(LegacyKeybindings.read(file).isEmpty());
    assertFalse(Files.exists(root.resolve(LegacyKeybindings.BACKUP)));
  }

  @Test
  void optionsBackupNeverOverwritten() throws Exception {
    Path file = root.resolve("options.txt");
    Files.writeString(file, "key_key.hideclanlula.menu:key.keyboard.k\n");
    Files.writeString(root.resolve(LegacyKeybindings.BACKUP), "original backup");
    assertEquals("key.keyboard.k", LegacyKeybindings.read(file).get("menu"));
    assertEquals("original backup", Files.readString(root.resolve(LegacyKeybindings.BACKUP)));
  }

  @Test
  void newUnboundNativeBindingStillWins() throws Exception {
    Path file = root.resolve("options.txt");
    Files.writeString(
        file,
        "key_key.hideclanlula.menu:key.keyboard.k\n"
            + "key_key.hideclanbysemi.menu:key.keyboard.unknown\n");
    assertTrue(LegacyKeybindings.read(file).isEmpty());
  }
}
