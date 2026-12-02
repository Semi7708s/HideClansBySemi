package dev.hideclanbysemi.keybind;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.gui.screen.HideClanBySemiScreen;
import java.util.*;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KeybindManager {
  public final KeyBinding menu = register("menu", GLFW.GLFW_KEY_RIGHT_SHIFT),
      toggle = register("toggle", GLFW.GLFW_KEY_H),
      mode = register("mode", GLFW.GLFW_KEY_J),
      reveal = register("reveal", GLFW.GLFW_KEY_LEFT_ALT),
      refresh = register("refresh", GLFW.GLFW_KEY_UNKNOWN),
      hud = register("hud", GLFW.GLFW_KEY_UNKNOWN),
      suspendProtection = register("suspendProtection", GLFW.GLFW_KEY_UNKNOWN);
  public final List<KeyBinding> all =
      List.of(menu, toggle, mode, reveal, refresh, hud, suspendProtection);
  private final Map<String, String> legacy =
      LegacyKeybindings.read(FabricLoader.getInstance().getGameDir().resolve("options.txt"));

  public void migrateLegacyBindings(MinecraftClient client) {
    int migrated = 0;
    for (int i = 0; i < LegacyKeybindings.ACTIONS.size(); i++) {
      String value = legacy.get(LegacyKeybindings.ACTIONS.get(i));
      if (value == null) continue;
      try {
        all.get(i).setBoundKey(InputUtil.fromTranslationKey(value));
        migrated++;
      } catch (IllegalArgumentException invalid) {
        org.slf4j.LoggerFactory.getLogger("hideclanbysemi")
            .warn("Ignored invalid legacy keybinding for {}", LegacyKeybindings.ACTIONS.get(i));
      }
    }
    if (migrated > 0) {
      KeyBinding.updateKeysByCode();
      client.options.write();
      org.slf4j.LoggerFactory.getLogger("hideclanbysemi")
          .info(
              "Migrated {} native keybindings to HideClanBySemi; original options backup preserved",
              migrated);
    }
  }

  private KeyBinding register(String name, int key) {
    return KeyBindingHelper.registerKeyBinding(
        new KeyBinding(
            "key.hideclanbysemi." + name, InputUtil.Type.KEYSYM, key, "category.hideclanbysemi"));
  }

  public void tick(MinecraftClient client) {
    if (client.currentScreen != null || client.player == null || !client.isWindowFocused()) {
      drain();
      return;
    }
    var app = HideClanBySemiClient.INSTANCE;
    while (menu.wasPressed()) client.setScreen(new HideClanBySemiScreen(null));
    if (client.currentScreen != null) {
      drain();
      return;
    }
    while (toggle.wasPressed()) app.toggle();
    while (mode.wasPressed()) app.cycleMode();
    while (refresh.wasPressed()) app.detection.invalidate();
    while (hud.wasPressed()) {
      HideClanBySemiClient.config().hud.enabled = !HideClanBySemiClient.config().hud.enabled;
      app.save();
    }
  }

  private void drain() {
    for (KeyBinding key : all) while (key.wasPressed()) {}
  }

  public boolean held(MinecraftClient client) {
    return held(client, reveal);
  }

  public boolean held(MinecraftClient client, KeyBinding binding) {
    if (!binding.isPressed()) return false;
    InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(binding);
    // Poll the native state too, avoiding a stuck binding after a lost release event.
    if (key.getCategory() == InputUtil.Type.MOUSE)
      return GLFW.glfwGetMouseButton(client.getWindow().getHandle(), key.getCode())
          == GLFW.GLFW_PRESS;
    if (key.getCategory() == InputUtil.Type.KEYSYM && key.getCode() != GLFW.GLFW_KEY_UNKNOWN)
      return InputUtil.isKeyPressed(client.getWindow().getHandle(), key.getCode());
    return binding.isPressed();
  }

  public void bind(KeyBinding key, InputUtil.Key input) {
    key.setBoundKey(input);
    KeyBinding.updateKeysByCode();
    MinecraftClient.getInstance().options.write();
  }

  public void defaults() {
    for (KeyBinding key : all) key.setBoundKey(key.getDefaultKey());
    KeyBinding.updateKeysByCode();
    MinecraftClient.getInstance().options.write();
  }

  public boolean conflict(KeyBinding key) {
    var client = MinecraftClient.getInstance();
    if (key.isUnbound()) return false;
    return Arrays.stream(client.options.allKeys)
        .anyMatch(other -> other != key && key.equals(other));
  }
}
