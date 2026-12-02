package dev.hideclanbysemi.rendering;

import net.minecraft.client.render.VertexConsumer;

public final class AlphaVertexConsumer implements VertexConsumer {
  private final VertexConsumer delegate;
  private final double alpha;

  public AlphaVertexConsumer(VertexConsumer delegate, double alpha) {
    this.delegate = delegate;
    this.alpha = alpha;
  }

  public VertexConsumer vertex(double x, double y, double z) {
    delegate.vertex(x, y, z);
    return this;
  }

  public VertexConsumer color(int r, int g, int b, int a) {
    delegate.color(r, g, b, (int) (a * alpha));
    return this;
  }

  public VertexConsumer texture(float u, float v) {
    delegate.texture(u, v);
    return this;
  }

  public VertexConsumer overlay(int u, int v) {
    delegate.overlay(u, v);
    return this;
  }

  public VertexConsumer light(int u, int v) {
    delegate.light(u, v);
    return this;
  }

  public VertexConsumer normal(float x, float y, float z) {
    delegate.normal(x, y, z);
    return this;
  }

  public void next() {
    delegate.next();
  }

  public void fixedColor(int r, int g, int b, int a) {
    delegate.fixedColor(r, g, b, (int) (a * alpha));
  }

  public void unfixColor() {
    delegate.unfixColor();
  }
}
