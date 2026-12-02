package dev.hideclanbysemi.mixin;

import dev.hideclanbysemi.client.HideClanBySemiClient;
import dev.hideclanbysemi.rendering.*;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.feature.PlayerHeldItemFeatureRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.*;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HeldItemFeatureRenderer.class, PlayerHeldItemFeatureRenderer.class})
public abstract class HeldItemMixin {
  @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
  private void item(
      LivingEntity entity,
      ItemStack stack,
      ModelTransformationMode mode,
      Arm arm,
      MatrixStack matrices,
      VertexConsumerProvider vertices,
      int light,
      CallbackInfo ci) {
    if (RenderManager.state(entity).mode() == RenderMode.CUSTOM) {
      var visual = HideClanBySemiClient.config().visual;
      if (stack.isOf(Items.SHIELD) ? !visual.shields : !visual.items) ci.cancel();
    }
  }
}
