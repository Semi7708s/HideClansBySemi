package dev.hideclanbysemi.config;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;

public final class ConfigManager {
  public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  public final Path directory;
  public String lastError = "";

  public ConfigManager(Path directory) {
    this.directory = directory;
  }

  public ModConfig load(Path file) {
    if (!Files.exists(file)) return new ModConfig();
    try {
      if (Files.size(file) > 2_000_000) throw new IOException("Arquivo excede 2 MB");
      try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
        ModConfig config = GSON.fromJson(reader, ModConfig.class);
        if (config != null && config.formatVersion > 1)
          throw new IOException("Formato futuro não suportado");
        return ConfigValidator.validate(config);
      }
    } catch (Exception e) {
      lastError = "Configuração inválida: " + file.getFileName();
      try {
        Files.copy(
            file,
            file.resolveSibling(file.getFileName() + ".invalid-" + Instant.now().toEpochMilli()));
      } catch (IOException ignored) {
      }
      return new ModConfig();
    }
  }

  public boolean save(Path file, Object value) {
    try {
      Files.createDirectories(file.toAbsolutePath().getParent());
      Path temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "hcbs-", ".tmp");
      try {
        Files.writeString(temporary, GSON.toJson(value), StandardCharsets.UTF_8);
        try (var channel =
            java.nio.channels.FileChannel.open(temporary, StandardOpenOption.WRITE)) {
          channel.force(true);
        }
        try {
          Files.move(
              temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
          Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
      } finally {
        Files.deleteIfExists(temporary);
      }
      lastError = "";
      return true;
    } catch (Exception e) {
      lastError = "Não foi possível salvar " + file.getFileName() + ": " + e.getMessage();
      return false;
    }
  }

  public ModConfig copy(ModConfig config) {
    return ConfigValidator.validate(GSON.fromJson(GSON.toJson(config), ModConfig.class));
  }
}
