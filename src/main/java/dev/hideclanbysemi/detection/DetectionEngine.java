package dev.hideclanbysemi.detection;

import dev.hideclanbysemi.config.*;
import dev.hideclanbysemi.detection.strategy.*;
import java.util.*;

public final class DetectionEngine {
  private final ModConfig config;
  private final PatternDetector patterns;

  public DetectionEngine(ModConfig config) {
    this.config = config;
    patterns = new PatternDetector(config.detection);
  }

  public Set<String> tags(PlayerSnapshot p) {
    Set<String> tags = new LinkedHashSet<>();
    if (config.detection.tab) tags.addAll(new TabListDetector().tags(p, patterns));
    if (config.detection.nametag) tags.addAll(new NametagDetector().tags(p, patterns));
    if (config.detection.scoreboard)
      tags.addAll(patterns.tags(p.prefix() + p.name() + p.suffix(), p.name()));
    return tags;
  }

  public String localTag(PlayerSnapshot local) {
    if (!config.detection.manualTag.isBlank())
      return patterns.normalize(config.detection.manualTag);
    Set<String> tags = tags(local);
    return config.detection.autoTag && tags.size() == 1 ? tags.iterator().next() : "";
  }

  public String sources(PlayerSnapshot player) {
    List<String> sources = new ArrayList<>();
    if (config.detection.tab && !new TabListDetector().tags(player, patterns).isEmpty())
      sources.add("TAB");
    if (config.detection.nametag && !new NametagDetector().tags(player, patterns).isEmpty())
      sources.add("nametag");
    if (config.detection.scoreboard
        && !patterns
            .tags(player.prefix() + player.name() + player.suffix(), player.name())
            .isEmpty()) sources.add("scoreboard prefix/suffix");
    return sources.isEmpty() ? "—" : String.join(", ", sources);
  }

  public DetectionResult classify(PlayerSnapshot local, PlayerSnapshot p) {
    if (Objects.equals(local.uuid(), p.uuid()))
      return DetectionResult.unknown("Jogador local / Local player");
    if (ManualAllyManager.contains(config.exceptions, p))
      return new DetectionResult(
          DetectionConfidence.UNKNOWN, "Exceção manual / Manual exception", "", false, true);
    if (ManualAllyManager.contains(config.allies, p))
      return new DetectionResult(
          DetectionConfidence.CONFIRMED, "Aliado manual / Manual ally", "", true, false);
    if (!config.detection.automatic)
      return DetectionResult.unknown(
          "Detecção automática desativada / Automatic detection disabled");
    String tag = localTag(local);
    Set<String> theirs = tags(p), own = tags(local);
    if (theirs.size() > 1 || (config.detection.manualTag.isBlank() && own.size() > 1))
      return DetectionResult.unknown("Tags ambíguas / Ambiguous tags");
    if (!tag.isBlank() && !theirs.isEmpty() && !theirs.contains(tag))
      return DetectionResult.unknown("Tags conflitantes / Conflicting tags");
    boolean same = config.detection.scoreboard && new ScoreboardDetector().sameTeam(local, p);
    boolean match = !tag.isBlank() && theirs.contains(tag);
    // TAB, team decorations and nametags can all originate from one scoreboard packet.
    // They are corroboration, never independent votes toward CONFIRMED.
    if (match) {
      boolean manual = !config.detection.manualTag.isBlank();
      boolean strict = config.detection.sensitivity == ModConfig.Sensitivity.STRICT;
      var confidence =
          manual && (!strict || same)
              ? DetectionConfidence.CONFIRMED
              : DetectionConfidence.PROBABLE;
      return new DetectionResult(
          confidence,
          (manual ? "Tag configurada / Configured tag" : "Tag automática / Automatic tag")
              + " ("
              + sources(p)
              + "); "
              + (manual
                  ? "validação manual / manual validation"
                  : "fontes derivadas / derived sources"),
          tag,
          false,
          false);
    }
    if (same && config.detection.sensitivity != ModConfig.Sensitivity.STRICT)
      return new DetectionResult(
          DetectionConfidence.PROBABLE,
          "Mesma equipe; pode representar rank / Same team may be a rank",
          "",
          false,
          false);
    return DetectionResult.unknown("Sem evidência suficiente / Insufficient evidence");
  }
}
