package dev.hideclanbysemi.detection;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;

public final class ClanDetectionManager {
  public final DetectionCache cache = new DetectionCache();
  public List<PlayerSnapshot> players = List.of();
  public String localTag = "";
  public PlayerSnapshot local;
  private int ticks;
  private boolean dirty = true;
  private int allies;

  public void invalidate() {
    dirty = true;
  }

  public void clear() {
    cache.clear();
    players = List.of();
    local = null;
    localTag = "";
    ticks = 0;
    dirty = true;
    allies = 0;
  }

  public void tick(MinecraftClient client) {
    if (client.world == null || client.player == null || client.getNetworkHandler() == null) {
      clear();
      return;
    }
    if (dirty || ++ticks >= HideClanBySemiClient.config().advanced.updateTicks) refresh(client);
  }

  public void refresh(MinecraftClient client) {
    if (client.getNetworkHandler() == null || client.player == null || client.world == null) {
      clear();
      return;
    }
    var c = HideClanBySemiClient.config();
    List<PlayerSnapshot> snapshots = new ArrayList<>();
    for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
      String name = entry.getProfile().getName();
      Team team = entry.getScoreboardTeam();
      Text tab = entry.getDisplayName();
      var entity = client.world.getPlayerByUuid(entry.getProfile().getId());
      String decorated = Team.decorateName(team, Text.literal(name)).getString();
      snapshots.add(
          new PlayerSnapshot(
              entry.getProfile().getId(),
              name,
              team == null ? "" : team.getName(),
              team == null ? "" : team.getPrefix().getString(),
              team == null ? "" : team.getSuffix().getString(),
              tab == null ? decorated : tab.getString(),
              entity == null ? decorated : entity.getDisplayName().getString()));
    }
    local =
        snapshots.stream()
            .filter(p -> p.uuid().equals(client.player.getUuid()))
            .findFirst()
            .orElse(null);
    Map<UUID, DetectionResult> results = new HashMap<>();
    boolean resolved = false;
    if (local != null) {
      DetectionEngine engine = new DetectionEngine(c);
      String previous = localTag;
      localTag = engine.localTag(local);
      if (!localTag.equals(previous) && !localTag.isBlank())
        HideClanBySemiClient.INSTANCE.notifications.emit("tag", "notice.tag", localTag);
      if (localTag.isBlank() && cache.updatedAt == 0 && c.detection.automatic)
        HideClanBySemiClient.INSTANCE.notifications.emit("failure", "notice.no_tag");
      for (PlayerSnapshot p : snapshots) {
        resolved |= ManualAllyManager.resolve(c.allies, p);
        resolved |= ManualAllyManager.resolve(c.exceptions, p);
        results.put(p.uuid(), engine.classify(local, p));
      }
    }
    players = List.copyOf(snapshots);
    cache.replace(results);
    ticks = 0;
    dirty = false;
    allies =
        (int)
            results.values().stream()
                .filter(r -> r.confidence().meets(c.detection.minimum) && !r.excluded())
                .count();
    if (resolved) HideClanBySemiClient.INSTANCE.profiles.save();
  }

  public int allies() {
    return allies;
  }
}
