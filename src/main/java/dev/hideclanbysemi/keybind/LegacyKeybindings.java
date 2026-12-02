package dev.hideclanbysemi.keybind;

import java.nio.file.*;
import java.util.*;
import org.slf4j.LoggerFactory;

/** Reads native options without registering duplicate bindings or replacing modern entries. */
public final class LegacyKeybindings {
  public static final List<String> ACTIONS =
      List.of("menu", "toggle", "mode", "reveal", "refresh", "hud");
  public static final String BACKUP = "options.txt.hideclanbysemi-legacy.bak";

  private LegacyKeybindings() {}

  public static Map<String, String> read(Path options) {
    try {
      if (!Files.isRegularFile(options, LinkOption.NOFOLLOW_LINKS)
          || Files.size(options) > 2_000_000) return Map.of();
      Map<String, String> entries = new HashMap<>();
      for (String line : Files.readAllLines(options)) {
        int colon = line.indexOf(':');
        if (colon > 0) entries.put(line.substring(0, colon), line.substring(colon + 1).trim());
      }
      Map<String, String> migrated = new LinkedHashMap<>();
      for (String action : ACTIONS) {
        String old = "key_key.hideclanlula." + action, modern = "key_key.hideclanbysemi." + action;
        String value = entries.get(old);
        if (!entries.containsKey(modern)
            && value != null
            && value.matches("key\\.(keyboard|mouse)\\.[a-z0-9._-]{1,80}"))
          migrated.put(action, value);
      }
      if (!migrated.isEmpty()) {
        Path backup = options.resolveSibling(BACKUP);
        if (!Files.exists(backup, LinkOption.NOFOLLOW_LINKS)) Files.copy(options, backup);
      }
      return Map.copyOf(migrated);
    } catch (Exception failure) {
      LoggerFactory.getLogger("hideclanbysemi")
          .warn(
              "Legacy keybindings could not be read/backed up ({}); native defaults retained",
              failure.getClass().getSimpleName());
      return Map.of();
    }
  }
}
