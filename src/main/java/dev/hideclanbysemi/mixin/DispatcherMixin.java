package dev.hideclanbysemi.mixin;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.rendering.*;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class DispatcherMixin {
  @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
  private static void shadow(
      MatrixStack matrices,
      VertexConsumerProvider vertices,
      Entity entity,
      float opacity,
      float delta,
      WorldView world,
      float radius,
      CallbackInfo ci) {
    var s = RenderManager.state(entity);
    if (s.hidden()
        || s.nametagOnly()
        || s.mode() == RenderMode.CUSTOM && !HideClanBySemiClient.config().visual.shadow)
      ci.cancel();
  }

  @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
  private void fire(
      MatrixStack matrices, VertexConsumerProvider vertices, Entity entity, CallbackInfo ci) {
    var s = RenderManager.state(entity);
    if (s.hidden()
        || s.nametagOnly()
        || s.mode() == RenderMode.CUSTOM && !HideClanBySemiClient.config().visual.layers)
      ci.cancel();
  }
}
