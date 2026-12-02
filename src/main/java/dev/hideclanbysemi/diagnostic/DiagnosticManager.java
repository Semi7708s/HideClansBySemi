package dev.hideclanbysemi.diagnostic;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import java.time.Instant;

public final class DiagnosticManager {
  public static String report() {
    var app = HideClanBySemiClient.INSTANCE;
    var c = HideClanBySemiClient.config();
    var d = app.detection;
    StringBuilder text = new StringBuilder("HideClanBySemi 1.0.0 | Minecraft 1.20.1\n");
    text.append("Server: ")
        .append(app.server())
        .append("\nProfile: ")
        .append(c.name)
        .append("\nTag: ")
        .append(d.localTag)
        .append("\nEnabled: ")
        .append(c.enabled)
        .append("\nMode: ")
        .append(c.mode)
        .append("\nReveal: ")
        .append(app.revealing());
    text.append("\nCombat protection: ")
        .append(app.combat.mode())
        .append(" | Suspended: ")
        .append(app.combat.suspended());
    text.append("\nStrategies: scoreboard=")
        .append(c.detection.scoreboard)
        .append(" tab=")
        .append(c.detection.tab)
        .append(" nametag=")
        .append(c.detection.nametag);
    text.append("\nPlayers: ")
        .append(d.players.size())
        .append(" | Cache: ")
        .append(d.cache.size())
        .append(" | Updated: ")
        .append(d.cache.updatedAt == 0 ? "—" : Instant.ofEpochMilli(d.cache.updatedAt));
    if (d.local != null)
      text.append("\nLocal: ")
          .append(d.local.name())
          .append(" | Team: ")
          .append(d.local.team())
          .append(" | Prefix: ")
          .append(d.local.prefix())
          .append(" | Suffix: ")
          .append(d.local.suffix())
          .append(" | TAB: ")
          .append(d.local.tab())
          .append(" | Name: ")
          .append(d.local.nametag());
    if (!dev.hideclanbysemi.config.ConfigValidator.validRegex(c.detection.regex))
      text.append("\nWARNING: invalid custom regex");
    for (var k : app.keys.all)
      if (app.keys.conflict(k)) text.append("\nKey conflict: ").append(k.getTranslationKey());
    if (c.distance.proximity && c.distance.limited && c.distance.radius >= c.distance.maximum)
      text.append("\nWARNING: proximity zone covers maximum distance");
    for (var p : d.players) {
      var r = d.cache.get(p.uuid());
      text.append("\n")
          .append(p.name())
          .append(" | ")
          .append(r.confidence())
          .append(" | ")
          .append(r.reason())
          .append(" | tag=")
          .append(r.tag());
    }
    return text.toString();
  }
}
