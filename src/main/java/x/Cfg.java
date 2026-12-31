package x;
import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Cfg {
  public boolean fps = true, ping = true, coords = false, keys = false, lowFire = false, bright = false;
  public int outline = 0;
  public float stretch = 1f, handSize = 1f;
  public static Cfg c = load();
  static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("sigma.json"); }
  static Cfg load() {
    try { Cfg v = new Gson().fromJson(Files.readString(path()), Cfg.class); return v == null ? new Cfg() : v; }
    catch (Exception e) { return new Cfg(); }
  }
  public static void save() {
    try { Files.writeString(path(), new Gson().toJson(c)); } catch (Exception ignored) {}
  }
}
