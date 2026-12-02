package dev.hideclanbysemi.gui.screen;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.hud.HideClanBySemiHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HudEditorScreen extends Screen {
  private final Screen parent;
  private boolean dragging;
  private double offsetX, offsetY;

  public HudEditorScreen(Screen parent) {
    super(Text.translatable("action.hud_edit"));
    this.parent = parent;
  }

  @Override
  protected void init() {
    addDrawableChild(
        ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
            .dimensions(width / 2 - 50, height - 30, 100, 20)
            .build());
  }

  @Override
  public void render(DrawContext ctx, int mx, int my, float delta) {
    ctx.fill(0, 0, width, height, 0x70101924);
    ctx.drawCenteredTextWithShadow(
        textRenderer, Text.translatable("hud.drag"), width / 2, 12, 0xff72e5cb);
    HideClanBySemiHud.render(ctx, true);
    super.render(ctx, mx, my, delta);
  }

  @Override
  public boolean mouseClicked(double x, double y, int button) {
    if (super.mouseClicked(x, y, button)) return true;
    if (button == 0
        && x >= HideClanBySemiHud.drawnX
        && y >= HideClanBySemiHud.drawnY
        && x < HideClanBySemiHud.drawnX + HideClanBySemiHud.drawnWidth
        && y < HideClanBySemiHud.drawnY + HideClanBySemiHud.drawnHeight) {
      var h = HideClanBySemiClient.config().hud;
      h.x = HideClanBySemiHud.drawnX;
      h.y = HideClanBySemiHud.drawnY;
      dragging = true;
      offsetX = x - h.x;
      offsetY = y - h.y;
      return true;
    }
    return false;
  }

  @Override
  public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
    if (dragging) {
      var h = HideClanBySemiClient.config().hud;
      h.x = Math.max(0, Math.min(width - 20, (int) (x - offsetX)));
      h.y = Math.max(0, Math.min(height - 20, (int) (y - offsetY)));
      return true;
    }
    return super.mouseDragged(x, y, button, dx, dy);
  }

  @Override
  public boolean mouseReleased(double x, double y, int button) {
    dragging = false;
    HideClanBySemiClient.INSTANCE.save();
    return super.mouseReleased(x, y, button);
  }

  @Override
  public void close() {
    HideClanBySemiClient.INSTANCE.save();
    client.setScreen(parent);
  }

  @Override
  public boolean shouldPause() {
    return false;
  }
}
