package x;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.lwjgl.glfw.GLFW;

public class Client implements ClientModInitializer {
  public static KeyBinding menu, zoom;
  static final int[] COLORS = {0x000000, 0xFF3333, 0x33FF66, 0x3399FF, 0xCC44FF, 0xFFFFFF};
  static boolean gaveVision;

  static KeyBinding key(String name, int code) {
    return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code, "Sigma Client"));
  }

  public void onInitializeClient() {
    menu = key("Menu", GLFW.GLFW_KEY_J);
    zoom = key("Zoom", GLFW.GLFW_KEY_C);

    ClientTickEvents.END_CLIENT_TICK.register(mc -> {
      while (menu.wasPressed()) mc.setScreen(new Menu());
      if (mc.player == null) return;
      if (Cfg.c.bright) {
        mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        gaveVision = true;
      } else if (gaveVision) {
        mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        gaveVision = false;
      }
    });

    HudRenderCallback.EVENT.register((ctx, tick) -> {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player == null || mc.options.hudHidden) return;
      int y = 4;
      if (Cfg.c.fps) { ctx.drawTextWithShadow(mc.textRenderer, "FPS " + mc.getCurrentFps(), 4, y, -1); y += 10; }
      if (Cfg.c.ping && mc.getNetworkHandler() != null) {
        var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        if (e != null) { ctx.drawTextWithShadow(mc.textRenderer, "Ping " + e.getLatency() + "ms", 4, y, -1); y += 10; }
      }
      if (Cfg.c.coords) {
        BlockPos p = mc.player.getBlockPos();
        ctx.drawTextWithShadow(mc.textRenderer, "XYZ " + p.getX() + " " + p.getY() + " " + p.getZ(), 4, y, -1); y += 10;
      }
      if (Cfg.c.keys) {
        var o = mc.options;
        String s = (o.forwardKey.isPressed() ? "W " : "_ ") + (o.leftKey.isPressed() ? "A " : "_ ")
          + (o.backKey.isPressed() ? "S " : "_ ") + (o.rightKey.isPressed() ? "D " : "_ ")
          + (o.jumpKey.isPressed() ? "SPACE" : "_");
        ctx.drawTextWithShadow(mc.textRenderer, s, 4, y, -1);
      }
    });

    WorldRenderEvents.BLOCK_OUTLINE.register((ctx, o) -> {
      if (Cfg.c.outline == 0) return true;
      int col = COLORS[Cfg.c.outline];
      BlockPos p = o.blockPos();
      for (Box b : o.blockState().getOutlineShape(ctx.world(), p).getBoundingBoxes()) {
        Box w = b.offset(p.getX() - o.cameraX(), p.getY() - o.cameraY(), p.getZ() - o.cameraZ()).expand(0.002);
        WorldRenderer.drawBox(ctx.matrixStack(), o.vertexConsumer(), w.minX, w.minY, w.minZ, w.maxX, w.maxY, w.maxZ,
          (col >> 16 & 255) / 255f, (col >> 8 & 255) / 255f, (col & 255) / 255f, 1f);
      }
      return false;
    });
  }
}
