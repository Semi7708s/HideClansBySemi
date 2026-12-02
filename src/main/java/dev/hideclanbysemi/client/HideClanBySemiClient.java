package dev.hideclanbysemi.client;

import dev.hideclanbysemi.command.ClientCommands;
import dev.hideclanbysemi.config.*;
import dev.hideclanbysemi.detection.ClanDetectionManager;
import dev.hideclanbysemi.hud.HideClanBySemiHud;
import dev.hideclanbysemi.keybind.KeybindManager;
import dev.hideclanbysemi.notification.NotificationManager;
import dev.hideclanbysemi.profile.ProfileManager;
import dev.hideclanbysemi.rendering.RenderMode;
import dev.hideclanbysemi.reveal.TemporaryRevealManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

public class HideClanBySemiClient implements ClientModInitializer {
  public static HideClanBySemiClient INSTANCE;
  public ConfigManager store;
  public ProfileManager profiles;
  public final ClanDetectionManager detection = new ClanDetectionManager();
  public final TemporaryRevealManager reveal = new TemporaryRevealManager();
  public final dev.hideclanbysemi.combat.CombatProtectionManager combat =
      new dev.hideclanbysemi.combat.CombatProtectionManager();
  public final NotificationManager notifications = new NotificationManager();
  public KeybindManager keys;
  private Object world;
  private Object connection;
  private String server = "";
  public int affectedCount;
  private boolean lastCombatEnabled;

  public static ModConfig config() {
    return INSTANCE.profiles.current;
  }

  @Override
  public void onInitializeClient() {
    INSTANCE = this;
    LegacyConfigMigration.migrate(FabricLoader.getInstance().getConfigDir());
    store = new ConfigManager(FabricLoader.getInstance().getConfigDir().resolve("hideclanbysemi"));
    profiles = new ProfileManager(store);
    lastCombatEnabled = config().combat.enabled;
    keys = new KeybindManager();
    ClientLifecycleEvents.CLIENT_STARTED.register(client -> keys.migrateLegacyBindings(client));
    // Activation is a session state: never activate merely by loading a saved file.
    config().enabled = false;
    ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    ClientLifecycleEvents.CLIENT_STOPPING.register(client -> save());
    HudRenderCallback.EVENT.register((context, delta) -> HideClanBySemiHud.render(context, false));
    ClientCommands.register();
  }

  public String server() {
    return server;
  }

  private void tick(MinecraftClient client) {
    if (connection != client.getNetworkHandler()) {
      if (connection != null) {
        if (config().advanced.disableDisconnect) config().enabled = false;
        save();
      }
      connection = client.getNetworkHandler();
      if (connection != null) {
        String address =
            client.getCurrentServerEntry() == null
                ? "singleplayer"
                : client.getCurrentServerEntry().address;
        profiles.forServer(address);
        server = address;
        config().enabled = config().advanced.autoEnable;
        notifications.emit("profile", "notice.profile", config().name);
      } else server = "";
    }
    if (world != client.world) {
      world = client.world;
      reveal.reset();
      combat.suspension.reset();
      detection.clear();
      dev.hideclanbysemi.util.LocalSkinCache.clear();
    }
    keys.tick(client);
    detection.tick(client);
    observeCombatActivation();
    combat.tick(client);
    boolean changed =
        reveal.update(
            config().enabled && config().mode != RenderMode.NORMAL,
            config().reveal.enabled,
            keys.held(client),
            client.isWindowFocused(),
            client.currentScreen != null,
            client.world);
    if (changed) {
      if (config().reveal.sound) notifications.sound();
      notifications.emit(
          reveal.active() ? "revealStart" : "revealEnd",
          reveal.active() ? "notice.reveal_start" : "notice.reveal_end");
    }
    affectedCount = 0;
    if (client.world != null && config().enabled)
      for (var player : client.world.getPlayers())
        if (dev.hideclanbysemi.rendering.RenderManager.state(player).mode() != RenderMode.NORMAL)
          affectedCount++;
  }

  public boolean revealing() {
    var client = MinecraftClient.getInstance();
    return reveal.active()
        && config().enabled
        && config().mode != RenderMode.NORMAL
        && config().reveal.enabled
        && client.world != null
        && client.currentScreen == null
        && client.isWindowFocused()
        && keys.held(client);
  }

  public void save() {
    profiles.save();
    detection.invalidate();
    observeCombatActivation();
  }

  private void observeCombatActivation() {
    if (lastCombatEnabled != config().combat.enabled) {
      lastCombatEnabled = config().combat.enabled;
      combat.suspension.reset();
      notifications.combatToggled(lastCombatEnabled);
    }
  }

  public void toggle() {
    config().enabled = !config().enabled;
    reveal.reset();
    combat.suspension.reset();
    save();
    notifications.emit("toggle", config().enabled ? "notice.on" : "notice.off");
  }

  public void cycleMode() {
    var c = config();
    c.mode = RenderMode.values()[(c.mode.ordinal() + 1) % RenderMode.values().length];
    save();
    notifications.emit("mode", "notice.mode", c.mode.name());
  }
}
