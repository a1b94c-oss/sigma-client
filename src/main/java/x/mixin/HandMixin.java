package x.mixin;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import x.Cfg;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
  @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
  private void size(AbstractClientPlayerEntity p, float td, float pitch, Hand hand, float swing, ItemStack item,
      float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
    m.push();
    Arm arm = hand == Hand.MAIN_HAND ? p.getMainArm() : p.getMainArm().getOpposite();
    float x = arm == Arm.RIGHT ? 0.56f : -0.56f, s = Cfg.c.handSize;
    m.translate(x, -0.52f, -0.72f);
    m.scale(s, s, s);
    m.translate(-x, 0.52f, 0.72f);
  }
  @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
  private void done(AbstractClientPlayerEntity p, float td, float pitch, Hand hand, float swing, ItemStack item,
      float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) { m.pop(); }
}
