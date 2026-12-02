package dev.hideclanbysemi.gui.screen;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.config.*;
import dev.hideclanbysemi.gui.components.ValueSlider;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.*;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

public final class HideClanBySemiScreen extends PanelScreen {
  private static final String[] TABS = {
    "general", "detection", "players", "visual", "reveal", "combat", "keys", "profiles", "advanced"
  };
  private String tab = "general", profileName = "";
  private KeyBinding binding;
  private int navigationOffset;

  private int navigationCapacity() {
    return height >= 240 ? TABS.length : Math.max(1, Math.min(TABS.length, (height - 100) / 17));
  }

  public HideClanBySemiScreen(Screen parent) {
    super(parent, "screen.main");
  }

  @Override
  protected boolean sidebar() {
    return true;
  }

  @Override
  protected void navigation() {
    int gap = Math.max(17, Math.min(26, (height - 80) / TABS.length));
    int capacity = navigationCapacity();
    navigationOffset = Math.min(navigationOffset, Math.max(0, TABS.length - capacity));
    for (int i = navigationOffset; i < Math.min(TABS.length, navigationOffset + capacity); i++) {
      String name = TABS[i];
      var b =
          addDrawableChild(
              ButtonWidget.builder(
                      Text.translatable("tab." + name),
                      button -> {
                        binding = null;
                        tab = name;
                        scroll = 0;
                        init();
                      })
                  .dimensions(8, 54 + (i - navigationOffset) * gap, left - 20, gap - 2)
                  .build());
      b.active = !tab.equals(name);
      b.setTooltip(Tooltip.of(Text.translatable("tab." + name)));
    }
    if (capacity < TABS.length) {
      var previous =
          addDrawableChild(
              ButtonWidget.builder(
                      Text.literal("↑"),
                      b -> {
                        navigationOffset = Math.max(0, navigationOffset - 1);
                        init();
                      })
                  .dimensions(8, height - 48, (left - 24) / 2, 18)
                  .build());
      previous.active = navigationOffset > 0;
      previous.setTooltip(Tooltip.of(Text.translatable("nav.previous")));
      var next =
          addDrawableChild(
              ButtonWidget.builder(
                      Text.literal("↓"),
                      b -> {
                        navigationOffset = Math.min(TABS.length - capacity, navigationOffset + 1);
                        init();
                      })
                  .dimensions(12 + (left - 24) / 2, height - 48, (left - 24) / 2, 18)
                  .build());
      next.active = navigationOffset + capacity < TABS.length;
      next.setTooltip(Tooltip.of(Text.translatable("nav.next")));
    }
  }

  @Override
  public boolean mouseScrolled(double x, double y, double amount) {
    if (x < left && navigationCapacity() < TABS.length) {
      navigationOffset =
          Math.max(
              0,
              Math.min(
                  TABS.length - navigationCapacity(),
                  navigationOffset - (int) Math.signum(amount)));
      init();
      return true;
    }
    return super.mouseScrolled(x, y, amount);
  }

  @Override
  protected void content() {
    var app = HideClanBySemiClient.INSTANCE;
    var c = HideClanBySemiClient.config();
    switch (tab) {
      case "general" -> {
        fields(c, "", Set.of("enabled", "mode", "opacity"));
        fields(c.distance, "distance", null);
        info(tr("status.detected") + ": " + app.detection.allies());
        info(tr("status.hidden") + ": " + dev.hideclanbysemi.rendering.RenderManager.hiddenCount());
        info(
            tr("status.tag")
                + ": "
                + (app.detection.localTag.isBlank() ? "—" : app.detection.localTag));
        info(tr("status.profile") + ": " + c.name);
        action(
            tr("tab.reveal"),
            () -> {
              tab = "reveal";
              scroll = 0;
              init();
            });
      }
      case "detection" -> {
        fields(c.detection, "detection", null);
        if (!ConfigValidator.validRegex(c.detection.regex)) info(tr("warning.regex"));
        info(tr("status.tag") + ": " + app.detection.localTag);
        if (app.detection.local != null)
          info(
              "Origem / Source: "
                  + new dev.hideclanbysemi.detection.DetectionEngine(c)
                      .sources(app.detection.local));
        info(tr("warning.evidence"));
        action(
            tr("action.refresh"),
            () -> {
              app.detection.refresh(client);
              init();
            });
      }
      case "players" ->
          action(
              tr("action.manage_players"),
              () -> client.setScreen(new PlayerManagementScreen(this)));
      case "visual" -> {
        info(tr("visual.help"));
        fields(c.visual, "visual", null);
        action(tr("action.hud_edit"), () -> client.setScreen(new HudEditorScreen(this)));
        fields(c.hud, "hud", null);
        action(
            tr("action.reset_hud"),
            () ->
                confirm(
                    tr("action.reset_hud"),
                    () -> {
                      c.hud = new ModConfig.Hud();
                      changed();
                    }));
      }
      case "reveal" -> {
        info(tr("reveal.help"));
        fields(c.reveal, "reveal", null);
        key(app.keys.reveal);
        action(
            tr("action.reset_reveal"),
            () ->
                confirm(
                    tr("action.reset_reveal"),
                    () -> {
                      c.reveal = new ModConfig.Reveal();
                      app.keys.bind(app.keys.reveal, app.keys.reveal.getDefaultKey());
                      changed();
                    }));
      }
      case "combat" -> {
        info(tr("combat.help"));
        fields(c.combat, "combat", null);
        key(app.keys.suspendProtection);
        var servers =
            action(
                tr("combat.server_profiles"),
                () -> {
                  tab = "profiles";
                  scroll = 0;
                  init();
                });
        if (servers != null)
          servers.setTooltip(Tooltip.of(Text.translatable("combat.server_profiles.tip")));
        action(
            tr("combat.reset"),
            () ->
                confirm(
                    tr("combat.reset"),
                    () -> {
                      c.combat = new ModConfig.Combat();
                      app.combat.suspension.reset();
                      app.keys.bind(
                          app.keys.suspendProtection, app.keys.suspendProtection.getDefaultKey());
                      changed();
                    }));
      }
      case "keys" -> {
        info(tr("keys.help"));
        for (var k : app.keys.all) key(k);
        action(
            tr("action.reset_keys"),
            () -> confirm(tr("action.reset_keys"), () -> app.keys.defaults()));
      }
      case "profiles" -> {
        text("profile.name", profileName, s -> profileName = s, 64);
        action(
            tr("profile.create"),
            () -> {
              app.profiles.create(profileName, false);
              profileChanged();
            });
        action(
            tr("profile.duplicate"),
            () -> {
              app.profiles.create(profileName, true);
              profileChanged();
            });
        action(
            tr("profile.rename"),
            () -> {
              if (!profileName.isBlank()) {
                c.name = profileName;
                changed();
                init();
              }
            });
        action(
            tr("profile.associate") + " [" + app.server() + "]",
            () -> {
              app.profiles.associate(app.server());
              init();
            });
        action(
            tr("profile.export"),
            () -> {
              app.profiles.exportProfile();
              init();
            });
        action(
            tr("profile.import"),
            () -> {
              if (!app.profiles.importProfile()) app.store.lastError = tr("profile.import_error");
              profileChanged();
            });
        var delete =
            action(
                tr("profile.delete"),
                () ->
                    confirm(
                        tr("profile.delete") + ": " + c.name,
                        () -> {
                          try {
                            app.profiles.delete(app.profiles.index.active);
                          } catch (Exception e) {
                            app.store.lastError = e.getMessage();
                          }
                          profileChanged();
                        }));
        if (delete != null) delete.active = !app.profiles.index.active.equals("default");
        for (String id : app.profiles.ids()) {
          String name =
              app.store.load(app.store.directory.resolve("profiles").resolve(id + ".json")).name;
          action(
              (id.equals(app.profiles.index.active) ? "● " : "○ ") + name,
              () -> {
                app.profiles.select(id);
                profileChanged();
              });
        }
      }
      case "advanced" -> {
        fields(c.advanced, "advanced", null);
        fields(c.notices, "notices", null);
        action(
            tr("action.cache"),
            () -> {
              app.detection.clear();
              init();
            });
        action(tr("action.diagnostic"), () -> client.setScreen(new DiagnosticScreen(this)));
        action(
            tr("action.reset"),
            () ->
                confirm(
                    tr("action.reset"),
                    () -> {
                      app.profiles.current = new ModConfig();
                      changed();
                    }));
      }
    }
    if (!app.store.lastError.isBlank()) info(app.store.lastError);
  }

  private void profileChanged() {
    var app = HideClanBySemiClient.INSTANCE;
    app.reveal.reset();
    app.combat.suspension.reset();
    app.detection.clear();
    app.notifications.emit("profile", "notice.profile", HideClanBySemiClient.config().name);
    init();
  }

  private void key(KeyBinding k) {
    var keys = HideClanBySemiClient.INSTANCE.keys;
    action(
        Text.translatable(k.getTranslationKey()).getString()
            + ": "
            + (binding == k ? tr("keys.wait") : k.getBoundKeyLocalizedText().getString())
            + (keys.conflict(k) ? " ⚠" : ""),
        () -> {
          binding = k;
          init();
        });
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (binding != null) {
      HideClanBySemiClient.INSTANCE.keys.bind(
          binding,
          keyCode == 256 || keyCode == 259
              ? InputUtil.UNKNOWN_KEY
              : InputUtil.fromKeyCode(keyCode, scanCode));
      binding = null;
      init();
      return true;
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  @Override
  public boolean mouseClicked(double x, double y, int button) {
    if (binding != null) {
      HideClanBySemiClient.INSTANCE.keys.bind(binding, InputUtil.Type.MOUSE.createFromCode(button));
      binding = null;
      init();
      return true;
    }
    return super.mouseClicked(x, y, button);
  }

  private void fields(Object object, String prefix, Set<String> allow) {
    for (Field f : object.getClass().getFields()) {
      if (allow != null && !allow.contains(f.getName())) continue;
      if (f.getName().equals("formatVersion") || f.getName().equals("name")) continue;
      String path = prefix.isEmpty() ? f.getName() : prefix + "." + f.getName(),
          key = "setting." + path;
      try {
        Class<?> type = f.getType();
        if (type == boolean.class)
          bool(
              key,
              () -> {
                try {
                  return f.getBoolean(object);
                } catch (Exception e) {
                  throw new IllegalStateException(e);
                }
              },
              v -> set(f, object, v));
        else if (type == String.class)
          text(
              key,
              (String) f.get(object),
              s -> set(f, object, s),
              path.endsWith("regex") ? 256 : 4096);
        else if (type.isEnum()) {
          int y = next(tr(key));
          if (y < 0) continue;
          Enum<?> value = (Enum<?>) f.get(object);
          var b =
              addDrawableChild(
                  ButtonWidget.builder(
                          Text.translatable("value." + value.name()),
                          button -> {
                            Object[] options = type.getEnumConstants();
                            int next = (value.ordinal() + 1) % options.length;
                            if (path.equals("detection.minimum") && next == 0) next = 1;
                            set(f, object, options[next]);
                            changed();
                            init();
                          })
                      .dimensions(left + panelWidth / 2, y + 8, panelWidth / 2, 20)
                      .build());
          b.setTooltip(Tooltip.of(Text.translatable(key + ".tip")));
        } else if (type == double.class || type == int.class) {
          int y = next(tr(key));
          if (y < 0) continue;
          double[] range = range(path);
          boolean integer = type == int.class;
          if (path.endsWith("Color")) {
            TextFieldWidget field =
                new TextFieldWidget(
                    textRenderer,
                    left + panelWidth / 2,
                    y + 8,
                    panelWidth / 2,
                    20,
                    Text.translatable(key));
            field.setMaxLength(8);
            field.setText(String.format("%08X", f.getInt(object)));
            field.setChangedListener(
                s -> {
                  try {
                    set(f, object, (int) Long.parseLong(s, 16));
                    changed();
                  } catch (Exception ignored) {
                  }
                });
            addDrawableChild(field);
          } else {
            var slider =
                addDrawableChild(
                    new ValueSlider(
                        left + panelWidth / 2,
                        y + 8,
                        panelWidth / 2,
                        ((Number) f.get(object)).doubleValue(),
                        range[0],
                        range[1],
                        integer,
                        v -> {
                          if (integer) set(f, object, (int) v);
                          else set(f, object, v);
                          changed();
                        }));
            slider.setTooltip(Tooltip.of(Text.translatable(key + ".tip")));
            var c = HideClanBySemiClient.config();
            slider.active =
                !(path.equals("reveal.opacity")
                        && c.reveal.mode != dev.hideclanbysemi.reveal.RevealMode.TRANSPARENT)
                    && !(path.equals("distance.maximum") && !c.distance.limited)
                    && !(path.equals("distance.radius") && !c.distance.proximity);
          }
        }
      } catch (ReflectiveOperationException e) {
        throw new IllegalStateException(e);
      }
    }
  }

  private static void set(Field field, Object target, Object value) {
    try {
      field.set(target, value);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  private static double[] range(String p) {
    return switch (p) {
      case "distance.maximum" -> new double[] {1, 512};
      case "distance.radius" -> new double[] {0, 32};
      case "advanced.updateTicks" -> new double[] {5, 200};
      case "hud.scale" -> new double[] {.5, 2};
      case "hud.x", "hud.y" -> new double[] {0, 1000};
      case "hud.opacity" -> new double[] {0, 1};
      default -> new double[] {.05, .9};
    };
  }
}
