package x.mixin;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import x.*;

@Mixin(GameRenderer.class)
public class GameMixin {
  @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
  private void stretch(double fov, CallbackInfoReturnable<Matrix4f> cir) {
    cir.getReturnValue().scale(Cfg.c.stretch, 1f, 1f);
  }
  @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
  private void zoom(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Double> cir) {
    if (changing && Client.zoom.isPressed()) cir.setReturnValue(cir.getReturnValue() / 4);
  }
}
