package dev.hideclanbysemi.config;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Copies the unchanged v1 format before normal configuration loading can create defaults. */
public final class LegacyConfigMigration {
  public static final String LEGACY_ID = "hideclanlula";
  public static final String MOD_ID = "hideclanbysemi";
  public static final String MARKER = ".legacy-migration-v1.json";
  private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  public enum Status {
    NO_LEGACY,
    NEW_EXISTS,
    MIGRATED,
    FAILED
  }

  public record Result(Status status, int files, int invalidJson) {}

  private LegacyConfigMigration() {}

  public static Result migrate(Path configRoot) {
    Path staging = null;
    int[] count = {0, 0};
    try {
      Path source = configRoot.resolve(LEGACY_ID), destination = configRoot.resolve(MOD_ID);
      if (Files.exists(destination, LinkOption.NOFOLLOW_LINKS)) {
        LOGGER.debug("HideClanBySemi configuration already exists; legacy files left untouched");
        return new Result(Status.NEW_EXISTS, 0, 0);
      }
      if (!Files.exists(source, LinkOption.NOFOLLOW_LINKS))
        return new Result(Status.NO_LEGACY, 0, 0);
      if (!Files.isDirectory(source, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(source))
        throw new IOException("Legacy configuration is not a regular directory");
      staging = Files.createTempDirectory(configRoot, ".hideclanbysemi-migration-");
      Path working = staging;
      Files.walkFileTree(
          source,
          new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs)
                throws IOException {
              Files.createDirectories(working.resolve(source.relativize(dir)));
              return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                throws IOException {
              if (!attrs.isRegularFile() || attrs.isSymbolicLink())
                throw new IOException("Unsupported legacy file type");
              Path target = working.resolve(source.relativize(file));
              Files.copy(file, target, LinkOption.NOFOLLOW_LINKS);
              if (Files.isSymbolicLink(target))
                throw new IOException("Legacy file changed during migration");
              count[0]++;
              if (file.getFileName().toString().endsWith(".json")) {
                try {
                  if (Files.size(target) > 2_000_000) throw new IOException("Oversized JSON");
                  try (var reader = Files.newBufferedReader(target)) {
                    JsonParser.parseReader(reader);
                  }
                } catch (Exception invalid) {
                  count[1]++;
                }
              }
              return FileVisitResult.CONTINUE;
            }
          });
      Files.writeString(
          working.resolve(MARKER),
          "{\"formatVersion\":1,\"source\":\""
              + LEGACY_ID
              + "\",\"files\":"
              + count[0]
              + ",\"invalidJson\":"
              + count[1]
              + "}",
          StandardOpenOption.CREATE_NEW);
      // No REPLACE_EXISTING: a new configuration created concurrently always wins.
      Files.move(working, destination);
      staging = null;
      LOGGER.info(
          "HideClanBySemi migrated {} legacy files; {} JSON files need normal recovery. Originals"
              + " preserved.",
          count[0],
          count[1]);
      return new Result(Status.MIGRATED, count[0], count[1]);
    } catch (Exception failure) {
      LOGGER.warn(
          "HideClanBySemi legacy migration failed ({}); originals preserved; startup will continue",
          failure.getClass().getSimpleName());
      return new Result(Status.FAILED, count[0], count[1]);
    } finally {
      if (staging != null) {
        try (var entries = Files.walk(staging)) {
          for (Path path : entries.sorted(Comparator.reverseOrder()).toList())
            Files.deleteIfExists(path);
        } catch (Exception cleanup) {
          LOGGER.warn("HideClanBySemi could not clean its migration staging directory");
        }
      }
    }
  }
}
