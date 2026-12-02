package dev.hideclanbysemi.detection;

import java.util.*;

public final class ManualAllyManager {
  public static String key(UUID uuid, String name) {
    return uuid == null ? "name:" + name.toLowerCase(Locale.ROOT) : uuid.toString();
  }

  public static boolean contains(Map<String, String> entries, PlayerSnapshot p) {
    return entries.containsKey(key(p.uuid(), p.name())) || entries.containsKey(key(null, p.name()));
  }

  public static void put(Map<String, String> entries, UUID uuid, String name) {
    entries.remove(key(null, name));
    entries.put(key(uuid, name), name);
  }

  public static void remove(Map<String, String> entries, UUID uuid, String name) {
    entries.remove(key(uuid, name));
    entries.remove(key(null, name));
  }

  public static boolean resolve(Map<String, String> entries, PlayerSnapshot p) {
    if (p.uuid() != null && entries.containsKey(key(null, p.name()))) {
      put(entries, p.uuid(), p.name());
      return true;
    }
    return false;
  }
}
