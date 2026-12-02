package dev.hideclanbysemi.rendering;

import net.minecraft.client.render.*;

public final class TransparentProvider implements VertexConsumerProvider {
  private final VertexConsumerProvider delegate;
  private final double alpha;

  public TransparentProvider(VertexConsumerProvider delegate, double alpha) {
    this.delegate = delegate;
    this.alpha = alpha;
  }

  @Override
  public VertexConsumer getBuffer(RenderLayer layer) {
    // Keep text, outlines and non-entity buffers on their vanilla pipeline.
    if (layer instanceof RenderLayer.MultiPhase multi
        && (layer.getVertexFormat() == VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL
            || layer.getVertexFormat() == VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL)) {
      var texture = multi.getPhases().texture.getId();
      if (texture.isPresent() && !layer.isOutline())
        return new AlphaVertexConsumer(
            delegate.getBuffer(RenderLayer.getEntityTranslucent(texture.get())), alpha);
    }
    return delegate.getBuffer(layer);
  }
}
