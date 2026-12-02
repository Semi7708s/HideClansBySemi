package dev.hideclanbysemi.hud;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.rendering.RenderManager;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class HideClanBySemiHud {
  public static int drawnX, drawnY, drawnWidth, drawnHeight;

  private static String t(String key) {
    return Text.translatable(key).getString();
  }

  public static void render(DrawContext ctx, boolean editor) {
    if (editor) {
      drawnWidth = 0;
      drawnHeight = 0;
    }
    var app = HideClanBySemiClient.INSTANCE;
    var client = MinecraftClient.getInstance();
    if (app == null) return;
    var c = HideClanBySemiClient.config();
    var h = c.hud;
    boolean revealing = app.revealing();
    if (!editor
        && (client.world == null
            || client.options.hudHidden
            || !h.enabled
            || (h.onlyActive && !c.enabled && !c.combat.enabled)
            || (h.onlyReveal && !revealing))) return;
    List<String> lines = new ArrayList<>();
    if (h.title) lines.add("HideClanBySemi | " + (c.enabled ? "ON" : "OFF"));
    if (h.mode) lines.add(t("status.mode") + ": " + t("value." + c.mode));
    if (h.tag)
      lines.add(
          t("status.tag")
              + ": "
              + (app.detection.localTag.isBlank() ? "—" : app.detection.localTag));
    if (h.detected) lines.add(t("status.detected") + ": " + app.detection.allies());
    if (h.hidden) lines.add(t("status.hidden") + ": " + RenderManager.hiddenCount());
    if (h.profile) lines.add(t("status.profile") + ": " + c.name);
    if (h.reveal && c.reveal.indicator && revealing) lines.add(t("notice.reveal_start"));
    if (c.combat.hud) {
      String status = app.combat.suspended() ? "SUSPENDED" : app.combat.mode().name();
      if (status.equals("NORMAL")) status = "OFF";
      lines.add(t("combat.hud") + ": " + t("combat.status." + status));
    }
    if (lines.isEmpty()) return;
    int w = lines.stream().mapToInt(client.textRenderer::getWidth).max().orElse(0) + 12,
        height = lines.size() * 12 + 8;
    double scale = h.scale;
    int x = Math.max(0, Math.min(h.x, client.getWindow().getScaledWidth() - (int) (w * scale))),
        y =
            Math.max(
                0, Math.min(h.y, client.getWindow().getScaledHeight() - (int) (height * scale)));
    var matrices = ctx.getMatrices();
    matrices.push();
    matrices.translate(x, y, 0);
    matrices.scale((float) scale, (float) scale, 1);
    int alpha = (int) (h.opacity * 255);
    if (alpha < 4) {
      matrices.pop();
      return;
    }
    if (editor) {
      drawnX = x;
      drawnY = y;
      drawnWidth = (int) (w * scale);
      drawnHeight = (int) (height * scale);
    }
    if (h.background) ctx.fill(0, 0, w, height, (alpha << 24) | (h.backgroundColor & 0xffffff));
    if (h.border) ctx.drawBorder(0, 0, w, height, (alpha << 24) | 0x39c6ad);
    for (int i = 0; i < lines.size(); i++)
      ctx.drawTextWithShadow(
          client.textRenderer,
          lines.get(i),
          6,
          5 + i * 12,
          (alpha << 24) | (h.textColor & 0xffffff));
    matrices.pop();
  }
}
