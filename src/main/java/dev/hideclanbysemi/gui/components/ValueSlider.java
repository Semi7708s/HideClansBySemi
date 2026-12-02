package dev.hideclanbysemi.gui.components;

import java.util.function.DoubleConsumer;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public final class ValueSlider extends SliderWidget {
  private final double min, max;
  private final boolean integer;
  private final DoubleConsumer setter;

  public ValueSlider(
      int x,
      int y,
      int width,
      double current,
      double min,
      double max,
      boolean integer,
      DoubleConsumer setter) {
    super(x, y, width, 20, Text.empty(), (current - min) / (max - min));
    this.min = min;
    this.max = max;
    this.integer = integer;
    this.setter = setter;
    updateMessage();
  }

  protected void updateMessage() {
    if (max > min)
      setMessage(
          Text.literal(
              integer
                  ? Long.toString(Math.round(min + value * (max - min)))
                  : String.format(java.util.Locale.ROOT, "%.2f", min + value * (max - min))));
  }

  protected void applyValue() {
    setter.accept(integer ? Math.round(min + value * (max - min)) : min + value * (max - min));
  }
}
