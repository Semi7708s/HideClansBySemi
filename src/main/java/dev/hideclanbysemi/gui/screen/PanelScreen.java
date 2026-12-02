package dev.hideclanbysemi.gui.screen;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import java.util.*;
import java.util.function.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;

public abstract class PanelScreen extends Screen {
  protected final Screen parent;
  protected int scroll, left, panelWidth, row;
  protected final List<String> labels = new ArrayList<>();
  protected final List<Integer> labelY = new ArrayList<>();
  private long openedAt;

  protected PanelScreen(Screen parent, String title) {
    super(Text.translatable(title));
    this.parent = parent;
  }

  protected abstract void content();

  protected void navigation() {}

  protected boolean sidebar() {
    return false;
  }

  @Override
  protected void init() {
    clearChildren();
    labels.clear();
    labelY.clear();
    row = 0;
    openedAt = System.currentTimeMillis();
    left = sidebar() ? Math.min(130, width / 3) : 16;
    panelWidth = width - left - 16;
    navigation();
    content();
    addDrawableChild(
        ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
            .dimensions(width - 78, height - 26, 66, 20)
            .build());
  }

  protected int next(String label) {
    int y = 55 + (row++ - scroll) * 36;
    if (y < 55 || y + 32 > height - 34) return -1;
    labels.add(label);
    labelY.add(y);
    return y;
  }

  protected void info(String text) {
    next(text);
  }

  protected ButtonWidget action(String label, Runnable callback) {
    int y = next("");
    if (y < 0) return null;
    return addDrawableChild(
        ButtonWidget.builder(Text.literal(label), b -> callback.run())
            .dimensions(left, y + 6, panelWidth, 24)
            .build());
  }

  protected void bool(String key, BooleanSupplier getter, Consumer<Boolean> setter) {
    int y = next(tr(key));
    if (y < 0) return;
    var button =
        addDrawableChild(
            ButtonWidget.builder(
                    Text.literal(getter.getAsBoolean() ? "ON" : "OFF"),
                    b -> {
                      setter.accept(!getter.getAsBoolean());
                      changed();
                      init();
                    })
                .dimensions(left + panelWidth - 68, y + 8, 68, 20)
                .build());
    button.setTooltip(Tooltip.of(Text.translatable(key + ".tip")));
  }

  protected void text(String key, String value, Consumer<String> setter, int max) {
    int y = next(tr(key));
    if (y < 0) return;
    TextFieldWidget input =
        new TextFieldWidget(
            textRenderer, left + panelWidth / 2, y + 8, panelWidth / 2, 20, Text.translatable(key));
    input.setMaxLength(max);
    input.setText(value);
    input.setChangedListener(
        s -> {
          setter.accept(s);
          changed();
        });
    input.setTooltip(Tooltip.of(Text.translatable(key + ".tip")));
    addDrawableChild(input);
  }

  protected void changed() {
    HideClanBySemiClient.INSTANCE.save();
  }

  protected static String tr(String key) {
    return Text.translatable(key).getString();
  }

  protected void confirm(String message, Runnable action) {
    client.setScreen(
        new net.minecraft.client.gui.screen.ConfirmScreen(
            ok -> {
              if (ok) action.run();
              client.setScreen(this);
            },
            Text.literal("HideClanBySemi"),
            Text.literal(message)));
  }

  @Override
  public boolean mouseScrolled(double x, double y, double amount) {
    int max = Math.max(0, row - Math.max(1, (height - 90) / 36));
    scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(amount) * 2));
    init();
    return true;
  }

  @Override
  public void render(DrawContext context, int mx, int my, float delta) {
    String hovered = null;
    context.fill(0, 0, width, height, 0xf20b1019);
    context.fill(0, 0, width, 42, 0xff142332);
    double progress =
        HideClanBySemiClient.config().advanced.animations
            ? Math.min(1, (System.currentTimeMillis() - openedAt) / 140.0)
            : 1;
    context.fill(0, 40, (int) (width * progress), 42, 0xff39c6ad);
    context.drawTextWithShadow(textRenderer, Text.literal("HideClanBySemi"), 16, 10, 0xff72e5cb);
    context.drawTextWithShadow(textRenderer, title, 16, 26, 0xffb5c5d6);
    for (int i = 0; i < labels.size(); i++) {
      int y = labelY.get(i);
      context.fill(left - 4, y - 1, width - 12, y + 33, 0xff15202d);
      String label = labels.get(i);
      int available = panelWidth / 2 - 8;
      if (textRenderer.getWidth(label) > available)
        label = textRenderer.trimToWidth(label, Math.max(20, available - 10)) + "…";
      context.drawTextWithShadow(textRenderer, label, left + 2, y + 13, 0xffdbe7ee);
      if (!labels.get(i).isBlank()
          && mx >= left
          && mx < left + panelWidth / 2
          && my >= y
          && my < y + 32) hovered = labels.get(i);
    }
    if (row > Math.max(1, (height - 90) / 36)) {
      int span = height - 90;
      int thumb = Math.max(8, span * Math.max(1, (height - 90) / 36) / row);
      int max = Math.max(1, row - Math.max(1, (height - 90) / 36));
      int pos = 55 + (span - thumb) * scroll / max;
      context.fill(width - 8, 55, width - 5, height - 35, 0xff203240);
      context.fill(width - 8, pos, width - 5, pos + thumb, 0xff39c6ad);
    }
    super.render(context, mx, my, delta);
    if (hovered != null) context.drawTooltip(textRenderer, Text.literal(hovered), mx, my);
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
