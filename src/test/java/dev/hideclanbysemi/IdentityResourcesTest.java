package dev.hideclanbysemi;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.*;
import dev.hideclanbysemi.keybind.LegacyKeybindings;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class IdentityResourcesTest {
  String resource(String path) throws Exception {
    try (var input = getClass().getResourceAsStream("/" + path)) {
      assertNotNull(input, "Missing resource: " + path);
      return new String(input.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  JsonObject json(String path) throws Exception {
    return JsonParser.parseString(resource(path)).getAsJsonObject();
  }

  @Test
  void exactModIdentityAndClientEnvironment() throws Exception {
    var metadata = json("fabric.mod.json");
    assertEquals("hideclanbysemi", metadata.get("id").getAsString());
    assertEquals("HideClanBySemi", metadata.get("name").getAsString());
    assertEquals("1.0.0", metadata.get("version").getAsString());
    assertEquals("client", metadata.get("environment").getAsString());
  }

  @Test
  void minecraftAndRequiredDependencies() throws Exception {
    var dependencies = json("fabric.mod.json").getAsJsonObject("depends");
    assertEquals("1.20.1", dependencies.get("minecraft").getAsString());
    assertEquals(">=17", dependencies.get("java").getAsString());
    assertEquals(">=0.15.11", dependencies.get("fabricloader").getAsString());
    assertEquals(">=0.92.2+1.20.1", dependencies.get("fabric-api").getAsString());
  }

  @Test
  void renamedEntrypointIsPackaged() throws Exception {
    String entrypoint =
        json("fabric.mod.json")
            .getAsJsonObject("entrypoints")
            .getAsJsonArray("client")
            .get(0)
            .getAsString();
    assertEquals("dev.hideclanbysemi.client.HideClanBySemiClient", entrypoint);
    try (var file = getClass().getResourceAsStream("/" + entrypoint.replace('.', '/') + ".class")) {
      assertNotNull(file);
    }
  }

  @Test
  void allOriginalAndCombatMixinClassesArePackaged() throws Exception {
    var mixins = json("hideclanbysemi.mixins.json");
    assertEquals("dev.hideclanbysemi.mixin", mixins.get("package").getAsString());
    assertEquals(7, mixins.getAsJsonArray("client").size());
    for (String original :
        List.of(
            "PlayerRendererMixin",
            "LivingRendererMixin",
            "HeldItemMixin",
            "DispatcherMixin",
            "PlayerListEntryMixin",
            "DetectionUpdatesMixin"))
      assertTrue(mixins.getAsJsonArray("client").asList().contains(new JsonPrimitive(original)));
    for (var value : mixins.getAsJsonArray("client")) {
      try (var file =
          getClass()
              .getResourceAsStream("/dev/hideclanbysemi/mixin/" + value.getAsString() + ".class")) {
        assertNotNull(file);
      }
    }
  }

  @Test
  void metadataReferencesExistingRenamedResources() throws Exception {
    var metadata = json("fabric.mod.json");
    for (var mixin : metadata.getAsJsonArray("mixins"))
      assertFalse(resource(mixin.getAsString()).isBlank());
    assertTrue(
        resource(metadata.get("accessWidener").getAsString()).startsWith("accessWidener v2 named"));
  }

  @Test
  void translationsHaveIdenticalKeysAndNoBlankValues() throws Exception {
    var english = json("assets/hideclanbysemi/lang/en_us.json");
    var portuguese = json("assets/hideclanbysemi/lang/pt_br.json");
    assertEquals(english.keySet(), portuguese.keySet());
    for (String key : english.keySet()) {
      assertFalse(english.get(key).getAsString().isBlank(), key);
      assertFalse(portuguese.get(key).getAsString().isBlank(), key);
    }
  }

  @Test
  void newNativeKeyIdentifiersAreTranslatedInBothLanguages() throws Exception {
    for (String language : List.of("en_us", "pt_br")) {
      var translations = json("assets/hideclanbysemi/lang/" + language + ".json");
      assertEquals("HideClanBySemi", translations.get("category.hideclanbysemi").getAsString());
      for (String action : LegacyKeybindings.ACTIONS)
        assertTrue(translations.has("key.hideclanbysemi." + action));
    }
  }

  @Test
  void allEightTabsAndRevealModesRemainTranslated() throws Exception {
    for (String language : List.of("en_us", "pt_br")) {
      var translations = json("assets/hideclanbysemi/lang/" + language + ".json");
      for (String tab :
          List.of(
              "general",
              "detection",
              "players",
              "visual",
              "reveal",
              "keys",
              "profiles",
              "advanced")) assertTrue(translations.has("tab." + tab));
      for (String mode :
          List.of("NORMAL", "HIDDEN", "TRANSPARENT", "CUSTOM", "FULL", "NAMETAG_ONLY"))
        assertTrue(translations.has("value." + mode));
    }
  }

  @Test
  void obsoleteResourceNamespaceIsAbsent() throws Exception {
    assertNull(getClass().getResource("/assets/hideclanlula/lang/en_us.json"));
    assertNull(getClass().getResource("/hideclanlula.mixins.json"));
    assertFalse(resource("fabric.mod.json").toLowerCase(Locale.ROOT).contains("hideclanlula"));
    for (String language : List.of("en_us", "pt_br"))
      assertFalse(
          resource("assets/hideclanbysemi/lang/" + language + ".json")
              .toLowerCase(Locale.ROOT)
              .contains("hideclanlula"));
  }
}
