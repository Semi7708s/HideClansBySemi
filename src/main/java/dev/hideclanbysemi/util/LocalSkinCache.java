package dev.hideclanbysemi.util;

import java.util.*;
import net.minecraft.util.Identifier;

public final class LocalSkinCache {
  private static final Map<UUID, Identifier> TEXTURES = new HashMap<>();

  private LocalSkinCache() {}

  public static void remember(UUID id, Identifier textures) {
    if (TEXTURES.size() > 2048) TEXTURES.clear();
    TEXTURES.put(id, textures);
  }

  public static Identifier get(UUID id) {
    return TEXTURES.get(id);
  }

  public static void clear() {
    TEXTURES.clear();
  }
}
