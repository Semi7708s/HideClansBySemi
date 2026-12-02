package dev.hideclanbysemi.gui.screen;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.detection.*;
import java.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;

public final class PlayerManagementScreen extends PanelScreen {
  private String query = "", nickname = "";
  private final Set<UUID> selected = new HashSet<>();
  private int filter;
  private boolean byConfidence;
  private final Map<UUID, Integer> heads = new LinkedHashMap<>();

  public PlayerManagementScreen(Screen parent) {
    super(parent, "tab.players");
  }

  @Override
  protected void content() {
    heads.clear();
    var app = HideClanBySemiClient.INSTANCE;
    var c = HideClanBySemiClient.config();
    text("players.search", query, s -> query = s, 16);
    action(
        tr("players.search_apply"),
        () -> {
          scroll = 0;
          init();
        });
    action(
        tr("players.filter")
            + ": "
            + List.of("ALL", "CONFIRMED", "PROBABLE", "UNKNOWN", "MANUAL", "EXCEPTION").get(filter),
        () -> {
          filter = (filter + 1) % 6;
          init();
        });
    action(
        tr("players.sort")
            + ": "
            + (byConfidence ? tr("players.confidence") : tr("players.nickname")),
        () -> {
          byConfidence = !byConfidence;
          init();
        });
    text("players.nickname", nickname, s -> nickname = s, 16);
    action(
        tr("players.add_name"),
        () -> {
          if (nickname.matches("[A-Za-z0-9_]{1,16}")) {
            var p =
                app.detection.players.stream()
                    .filter(it -> it.name().equalsIgnoreCase(nickname))
                    .findFirst();
            ManualAllyManager.put(c.allies, p.map(PlayerSnapshot::uuid).orElse(null), nickname);
            changed();
            init();
          }
        });
    action(
        tr("players.exclude_name"),
        () -> {
          if (nickname.matches("[A-Za-z0-9_]{1,16}")) {
            var p =
                app.detection.players.stream()
                    .filter(it -> it.name().equalsIgnoreCase(nickname))
                    .findFirst();
            ManualAllyManager.put(c.exceptions, p.map(PlayerSnapshot::uuid).orElse(null), nickname);
            changed();
            init();
          }
        });
    action(
        tr("players.select_all"),
        () -> {
          visible().forEach(p -> selected.add(p.uuid()));
          init();
        });
    action(
        tr("players.clear_selection") + " (" + selected.size() + ")",
        () -> {
          selected.clear();
          init();
        });
    action(tr("players.add"), () -> apply(0));
    action(tr("players.remove"), () -> apply(1));
    action(tr("players.exclude"), () -> apply(2));
    action(tr("players.unexclude"), () -> apply(3));
    for (PlayerSnapshot p : visible()) {
      var r = app.detection.cache.get(p.uuid());
      var button =
          action(
              (selected.contains(p.uuid()) ? "☑ " : "☐ ")
                  + p.name()
                  + " • "
                  + r.confidence()
                  + (r.manual() ? " ★" : "")
                  + (r.excluded() ? " !" : ""),
              () -> {
                if (!selected.remove(p.uuid())) selected.add(p.uuid());
                init();
              });
      if (button != null)
        button.setTooltip(
            net.minecraft.client.gui.tooltip.Tooltip.of(
                Text.literal(r.reason() + " | " + r.tag())));
      if (button != null) heads.put(p.uuid(), button.getY() + 2);
    }
    // Offline entries remain manageable without requiring a server connection.
    for (var entry : new LinkedHashMap<>(c.allies).entrySet())
      action(
          tr("players.saved") + ": " + entry.getValue() + " ×",
          () ->
              confirm(
                  tr("players.remove") + ": " + entry.getValue(),
                  () -> {
                    c.allies.remove(entry.getKey());
                    changed();
                  }));
    for (var entry : new LinkedHashMap<>(c.exceptions).entrySet())
      action(
          tr("players.exception") + ": " + entry.getValue() + " ×",
          () ->
              confirm(
                  tr("players.unexclude") + ": " + entry.getValue(),
                  () -> {
                    c.exceptions.remove(entry.getKey());
                    changed();
                  }));
  }

  @Override
  public void render(DrawContext context, int mx, int my, float delta) {
    super.render(context, mx, my, delta);
    for (var entry : heads.entrySet()) {
      var skin = dev.hideclanbysemi.util.LocalSkinCache.get(entry.getKey());
      if (skin == null) continue;
      context.drawTexture(skin, left + 3, entry.getValue(), 20, 20, 8, 8, 8, 8, 64, 64);
      context.drawTexture(skin, left + 3, entry.getValue(), 20, 20, 40, 8, 8, 8, 64, 64);
    }
  }

  private List<PlayerSnapshot> visible() {
    var app = HideClanBySemiClient.INSTANCE;
    Comparator<PlayerSnapshot> comparator =
        Comparator.comparing(PlayerSnapshot::name, String.CASE_INSENSITIVE_ORDER);
    if (byConfidence)
      comparator =
          Comparator.<PlayerSnapshot>comparingInt(
                  p -> -app.detection.cache.get(p.uuid()).confidence().ordinal())
              .thenComparing(comparator);
    return app.detection.players.stream()
        .filter(p -> p.name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
        .filter(
            p -> {
              var r = app.detection.cache.get(p.uuid());
              return switch (filter) {
                case 1 -> r.confidence() == DetectionConfidence.CONFIRMED;
                case 2 -> r.confidence() == DetectionConfidence.PROBABLE;
                case 3 -> r.confidence() == DetectionConfidence.UNKNOWN;
                case 4 -> r.manual();
                case 5 -> r.excluded();
                default -> true;
              };
            })
        .sorted(comparator)
        .toList();
  }

  private void apply(int operation) {
    if (operation == 1 || operation == 3) {
      confirm(
          tr(operation == 1 ? "players.remove" : "players.unexclude")
              + " ("
              + selected.size()
              + ")?",
          () -> applyConfirmed(operation));
      return;
    }
    applyConfirmed(operation);
  }

  private void applyConfirmed(int operation) {
    var c = HideClanBySemiClient.config();
    for (var p : HideClanBySemiClient.INSTANCE.detection.players)
      if (selected.contains(p.uuid()))
        switch (operation) {
          case 0 -> ManualAllyManager.put(c.allies, p.uuid(), p.name());
          case 1 -> ManualAllyManager.remove(c.allies, p.uuid(), p.name());
          case 2 -> ManualAllyManager.put(c.exceptions, p.uuid(), p.name());
          case 3 -> ManualAllyManager.remove(c.exceptions, p.uuid(), p.name());
        }
    changed();
    HideClanBySemiClient.INSTANCE.detection.refresh(client);
    init();
  }
}
