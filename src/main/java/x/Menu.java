package x;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

public class Menu extends Screen {
  private int i;
  public Menu() { super(Text.literal("Sigma Client")); }

  private void add(String label, Runnable run) {
    int x = width / 2 - 155 + (i % 2) * 160, y = 40 + (i / 2) * 24;
    i++;
    addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> { run.run(); Cfg.save(); clearAndInit(); })
      .dimensions(x, y, 150, 20).build());
  }
  private static String on(boolean b) { return b ? "AN" : "AUS"; }
  private static float next(float v, float min, float max) {
    float n = Math.round((v + 0.1f) * 10) / 10f;
    return n > max ? min : n;
  }

  @Override protected void init() {
    i = 0;
    Cfg c = Cfg.c;
    add("FPS HUD: " + on(c.fps), () -> c.fps = !c.fps);
    add("Ping HUD: " + on(c.ping), () -> c.ping = !c.ping);
    add("Coords: " + on(c.coords), () -> c.coords = !c.coords);
    add("Keystrokes: " + on(c.keys), () -> c.keys = !c.keys);
    add("Low Fire: " + on(c.lowFire), () -> c.lowFire = !c.lowFire);
    add("Fullbright: " + on(c.bright), () -> c.bright = !c.bright);
    add("Blockrand: " + new String[]{"normal", "rot", "gruen", "blau", "lila", "weiss"}[c.outline],
      () -> c.outline = (c.outline + 1) % 6);
    add("Stretch: " + c.stretch, () -> c.stretch = next(c.stretch, 1f, 1.6f));
    add("Hand Groesse: " + c.handSize, () -> c.handSize = next(c.handSize, 0.5f, 1.5f));
    add("FPS Boost anwenden", () -> {
      var o = client.options;
      o.getViewDistance().setValue(8);
      o.getEntityShadows().setValue(false);
      o.getParticles().setValue(ParticlesMode.MINIMAL);
      o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
      o.getEnableVsync().setValue(false);
      o.write();
    });
  }

  @Override public void render(DrawContext ctx, int mx, int my, float delta) {
    super.render(ctx, mx, my, delta);
    ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, -1);
  }
  @Override public boolean shouldPause() { return false; }
}
