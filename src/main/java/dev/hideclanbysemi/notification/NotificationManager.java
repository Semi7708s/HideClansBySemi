package dev.hideclanbysemi.notification;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.config.ModConfig;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public final class NotificationManager {
  private final Map<String, Long> last = new HashMap<>();

  public void emit(String event, String translation, Object... args) {
    var c = HideClanBySemiClient.config();
    var n = c.notices;
    boolean allowed =
        switch (event) {
          case "toggle" -> n.toggle;
          case "mode" -> n.mode;
          case "tag" -> n.tag;
          case "failure" -> n.failure;
          case "profile" -> n.profile;
          case "revealStart" -> n.revealStart;
          case "revealEnd" -> n.revealEnd;
          default -> false;
        };
    long now = System.currentTimeMillis();
    if (!allowed || !c.advanced.notifications || now - last.getOrDefault(event, 0L) < 750) return;
    last.put(event, now);
    var client = MinecraftClient.getInstance();
    Text message = Text.literal("HideClanBySemi • ").append(Text.translatable(translation, args));
    if (n.channel == ModConfig.NoticeChannel.CHAT)
      client.inGameHud.getChatHud().addMessage(message);
    if (n.channel == ModConfig.NoticeChannel.OVERLAY)
      client.inGameHud.setOverlayMessage(message, false);
    if (c.advanced.sound) sound();
  }

  public void sound() {
    MinecraftClient.getInstance()
        .getSoundManager()
        .play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), 1f, .25f));
  }
}
