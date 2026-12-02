package dev.hideclanbysemi.mixin;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.rendering.*;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingRendererMixin {
  @Inject(method = "getRenderLayer", at = @At("HEAD"), cancellable = true)
  private void layer(
      LivingEntity entity,
      boolean body,
      boolean translucent,
      boolean outline,
      CallbackInfoReturnable<RenderLayer> cir) {
    var s = RenderManager.state(entity);
    if (s.nametagOnly()
        || s.mode() == RenderMode.CUSTOM && !HideClanBySemiClient.config().visual.model)
      cir.setReturnValue(null);
  }

  @Redirect(
      method =
          "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/render/entity/feature/FeatureRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/Entity;FFFFFF)V"))
  @SuppressWarnings({"rawtypes", "unchecked"})
  private void feature(
      FeatureRenderer feature,
      MatrixStack matrices,
      VertexConsumerProvider vertices,
      int light,
      Entity entity,
      float a,
      float b,
      float c,
      float d,
      float e,
      float f) {
    var s = RenderManager.state(entity);
    if (s.nametagOnly()) return;
    if (s.mode() == RenderMode.CUSTOM) {
      var v = HideClanBySemiClient.config().visual;
      boolean visible =
          feature instanceof ArmorFeatureRenderer || feature instanceof HeadFeatureRenderer
              ? v.armor
              : feature instanceof HeldItemFeatureRenderer
                  ? (v.items || v.shields)
                  : feature instanceof CapeFeatureRenderer
                      ? v.cape
                      : feature instanceof ElytraFeatureRenderer
                          ? v.elytra
                          : feature instanceof StuckArrowsFeatureRenderer ? v.arrows : v.layers;
      if (!visible) return;
    }
    feature.render(matrices, vertices, light, entity, a, b, c, d, e, f);
  }
}
