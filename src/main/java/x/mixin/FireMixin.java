package x.mixin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import x.Cfg;

@Mixin(InGameOverlayRenderer.class)
public class FireMixin {
  @Inject(method = "renderFireOverlay", at = @At("HEAD"))
  private static void down(MinecraftClient mc, MatrixStack m, CallbackInfo ci) {
    m.push();
    if (Cfg.c.lowFire) m.translate(0f, -0.3f, 0f);
  }
  @Inject(method = "renderFireOverlay", at = @At("RETURN"))
  private static void back(MinecraftClient mc, MatrixStack m, CallbackInfo ci) { m.pop(); }
}
