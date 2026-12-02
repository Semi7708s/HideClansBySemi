package dev.hideclanbysemi.config;

import dev.hideclanbysemi.detection.DetectionConfidence;
import dev.hideclanbysemi.rendering.RenderMode;
import dev.hideclanbysemi.reveal.RevealMode;
import java.util.*;
import java.util.regex.Pattern;

public final class ConfigValidator {
  private ConfigValidator() {}

  public static ModConfig validate(ModConfig c) {
    if (c == null) c = new ModConfig();
    c.formatVersion = 1;
    if (c.name == null || c.name.isBlank()) c.name = "Padrão";
    if (c.mode == null) c.mode = RenderMode.HIDDEN;
    c.opacity = clamp(c.opacity, .05, .9);
    if (c.detection == null) c.detection = new ModConfig.Detection();
    var d = c.detection;
    if (d.minimum == null || d.minimum == DetectionConfidence.UNKNOWN)
      d.minimum = DetectionConfidence.CONFIRMED;
    if (d.sensitivity == null) d.sensitivity = ModConfig.Sensitivity.BALANCED;
    d.manualTag = safe(d.manualTag, 64);
    d.regex = safe(d.regex, 256);
    d.ignoredTags = safe(d.ignoredTags, 4096);
    d.ignoredAffixes = safe(d.ignoredAffixes, 4096);
    if (c.distance == null) c.distance = new ModConfig.Distance();
    c.distance.maximum = clamp(c.distance.maximum, 1, 512);
    c.distance.radius = clamp(c.distance.radius, 0, 32);
    if (c.reveal == null) c.reveal = new ModConfig.Reveal();
    c.reveal.opacity = clamp(c.reveal.opacity, .05, .9);
    if (c.reveal.mode == null) c.reveal.mode = RevealMode.FULL;
    if (c.visual == null) c.visual = new ModConfig.Visual();
    if (c.hud == null) c.hud = new ModConfig.Hud();
    c.hud.scale = clamp(c.hud.scale, .5, 2);
    c.hud.opacity = clamp(c.hud.opacity, 0, 1);
    c.hud.x = Math.max(0, c.hud.x);
    c.hud.y = Math.max(0, c.hud.y);
    if (c.advanced == null) c.advanced = new ModConfig.Advanced();
    c.advanced.updateTicks = Math.max(5, Math.min(200, c.advanced.updateTicks));
    if (c.notices == null) c.notices = new ModConfig.Notices();
    if (c.combat == null) c.combat = new ModConfig.Combat();
    if (c.combat.mode == null)
      c.combat.mode = dev.hideclanbysemi.combat.AttackProtectionMode.NORMAL;
    if (c.notices.channel == null) c.notices.channel = ModConfig.NoticeChannel.OVERLAY;
    if (c.allies == null) c.allies = new LinkedHashMap<>();
    if (c.exceptions == null) c.exceptions = new LinkedHashMap<>();
    c.allies.entrySet().removeIf(e -> e.getKey() == null || e.getValue() == null);
    c.exceptions.entrySet().removeIf(e -> e.getKey() == null || e.getValue() == null);
    return c;
  }

  public static boolean validRegex(String regex) {
    if (regex.isBlank()) return true;
    // Restrict custom patterns to a bounded, linear subset: no repetition, alternation or
    // lookarounds.
    if (regex.length() > 256
        || regex.matches(".*[+*{|].*")
        || regex.contains("(?")
        || regex.matches(".*\\\\[1-9].*")) return false;
    try {
      return Pattern.compile(regex).matcher("").groupCount() >= 1;
    } catch (Exception e) {
      return false;
    }
  }

  public static double clamp(double v, double low, double high) {
    return Double.isFinite(v) ? Math.max(low, Math.min(high, v)) : low;
  }

  private static String safe(String s, int max) {
    return s == null ? "" : s.substring(0, Math.min(max, s.length()));
  }
}
