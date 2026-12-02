package dev.hideclanbysemi.mixin;

import dev.hideclanbysemi.rendering.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerRendererMixin {
  private static final String RENDER =
      "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

  @Inject(method = RENDER, at = @At("HEAD"), cancellable = true)
  private void hide(
      AbstractClientPlayerEntity player,
      float yaw,
      float delta,
      MatrixStack matrices,
      VertexConsumerProvider vertices,
      int light,
      CallbackInfo ci) {
    if (RenderManager.state(player).hidden()) ci.cancel();
  }

  @ModifyVariable(method = RENDER, at = @At("HEAD"), argsOnly = true)
  private VertexConsumerProvider translucent(
      VertexConsumerProvider vertices,
      AbstractClientPlayerEntity player,
      float yaw,
      float delta,
      MatrixStack matrices,
      VertexConsumerProvider original,
      int light) {
    var state = RenderManager.state(player);
    return state.mode() == RenderMode.TRANSPARENT
        ? new TransparentProvider(vertices, state.alpha())
        : vertices;
  }

  @Inject(
      method =
          "renderLabelIfPresent(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at = @At("HEAD"),
      cancellable = true)
  private void label(
      AbstractClientPlayerEntity player,
      Text text,
      MatrixStack matrices,
      VertexConsumerProvider vertices,
      int light,
      CallbackInfo ci) {
    if (RenderManager.hideLabel(player)) ci.cancel();
  }
}
