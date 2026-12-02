package dev.hideclanbysemi.profile;

import dev.hideclanbysemi.config.*;
import java.nio.file.*;
import java.util.*;

public final class ProfileManager {
  public static class Index {
    public int formatVersion = 1;
    public String active = "default";
    public Map<String, String> servers = new LinkedHashMap<>();
  }

  private final ConfigManager store;
  public Index index = new Index();
  public ModConfig current;

  public ProfileManager(ConfigManager store) {
    this.store = store;
    try (var reader = Files.newBufferedReader(store.directory.resolve("config.json"))) {
      Index read = ConfigManager.GSON.fromJson(reader, Index.class);
      if (read == null || read.formatVersion != 1 || read.servers == null || !validId(read.active))
        throw new java.io.IOException("Índice inválido");
      read.servers.entrySet().removeIf(e -> e.getKey() == null || !validId(e.getValue()));
      index = read;
    } catch (Exception ignored) {
      Path file = store.directory.resolve("config.json");
      if (Files.exists(file))
        try {
          Files.copy(
              file, file.resolveSibling("config.json.invalid-" + System.currentTimeMillis()));
        } catch (Exception backupError) {
        }
    }
    current = store.load(path(index.active));
    save();
  }

  private static boolean validId(String id) {
    return id != null && id.matches("[a-zA-Z0-9_-]{1,64}");
  }

  private Path path(String id) {
    if (!validId(id)) throw new IllegalArgumentException("Perfil inválido");
    return store.directory.resolve("profiles").resolve(id + ".json");
  }

  public void save() {
    if (store.save(path(index.active), ConfigValidator.validate(current)))
      store.save(store.directory.resolve("config.json"), index);
  }

  public List<String> ids() {
    try (var files = Files.list(store.directory.resolve("profiles"))) {
      return files
          .map(p -> p.getFileName().toString())
          .filter(s -> s.endsWith(".json"))
          .map(s -> s.substring(0, s.length() - 5))
          .filter(ProfileManager::validId)
          .sorted()
          .toList();
    } catch (Exception e) {
      return List.of("default");
    }
  }

  public void select(String id) {
    save();
    current = store.load(path(id));
    index.active = id;
    save();
  }

  public String create(String name, boolean duplicate) {
    String id = UUID.randomUUID().toString();
    ModConfig c = duplicate ? store.copy(current) : new ModConfig();
    c.name = name.isBlank() ? "Perfil" : name;
    store.save(path(id), c);
    select(id);
    return id;
  }

  public void delete(String id) throws java.io.IOException {
    if (id.equals("default"))
      throw new IllegalArgumentException("O perfil padrão não pode ser excluído");
    if (id.equals(index.active)) select("default");
    Files.deleteIfExists(path(id));
    index.servers.values().removeIf(id::equals);
    save();
  }

  public void associate(String server) {
    if (!server.isBlank()) {
      index.servers.put(server.toLowerCase(Locale.ROOT), index.active);
      save();
    }
  }

  public void forServer(String server) {
    String id = index.servers.get(server.toLowerCase(Locale.ROOT));
    if (id != null && validId(id) && Files.exists(path(id))) select(id);
  }

  public Path exportProfile() {
    Path file = store.directory.resolve("export.json");
    store.save(file, current);
    return file;
  }

  public boolean importProfile() {
    Path file = store.directory.resolve("import.json");
    if (!Files.exists(file)) return false;
    store.lastError = "";
    ModConfig imported = store.load(file);
    if (!store.lastError.isBlank()) return false;
    String id = UUID.randomUUID().toString();
    store.save(path(id), imported);
    select(id);
    return true;
  }
}
