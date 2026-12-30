package ua.violet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1937; // World
import net.minecraft.class_2874; // DimensionType
import net.minecraft.class_304; // KeyBinding
import net.minecraft.class_310; // MinecraftClient
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nameprotect.NameProtect;

/** Client-only visual settings. LiteAPI play channel and local visual settings. */
public final class VioletVisuals implements ClientModInitializer {
  public static final Logger LOG = LoggerFactory.getLogger("Violet Visuals");
  public static final int ACCENT = 0xFFB999FF, BRIGHT = 0xFFD8C8FF, PANEL = 0xD91A1625;
  public static final Config config = new Config();
  private static class_304 menuKey;
  private static Path file;

  public static final class Config {
    public volatile boolean night = false,
        snowfall = false,
        information = false,
        armor = false,
        effects = false,
        cooldowns = false,
        crosshair = false,
        hotbar = false;
    public volatile int snowDensity = 1, skyTheme = 0, crosshairShape = 0, crosshairSize = 1;

    public int snowRadius() {
      return switch (snowDensity) {
        case 0 -> 5;
        case 2 -> 8;
        default -> 6;
      };
    }

    public float snowAlpha() {
      return switch (snowDensity) {
        case 0 -> .40f;
        case 2 -> .78f;
        default -> .60f;
      };
    }

    public int crossSize() {
      return switch (crosshairSize) {
        case 0 -> 3;
        case 2 -> 7;
        default -> 5;
      };
    }

    public int skyColor() {
      return skyTheme == 0 ? 0xFF151C37 : 0xFF231536;
    }
  }

  @Override
  public void onInitializeClient() {
    // Reuse the existing, tested NameProtect configuration and local command implementation.
    new NameProtect().onInitializeClient();
    Social.init();
    LiteControl.init();
    Opt.sync();
    file = FabricLoader.getInstance().getConfigDir().resolve(ua.violet.Edition.DIR+"violetvisuals.properties");
    Properties p = new Properties();
    try {
      if (Files.exists(file)) {
        try (var reader = Files.newBufferedReader(file)) {
          p.load(reader);
        }
        config.night = bool(p, "night", false);
        config.snowfall = bool(p, "snowfall", false);
        config.information = bool(p, "information", false);
        config.armor = bool(p, "armor", false);
        config.effects = bool(p, "effects", false);
        config.cooldowns = bool(p, "cooldowns", false);
        config.crosshair = bool(p, "crosshair", false);
        config.hotbar = bool(p, "hotbar", false);
        config.snowDensity = integer(p, "snowDensity", 1, 2);
        config.skyTheme = integer(p, "skyTheme", 0, 1);
        config.crosshairShape = integer(p, "crosshairShape", 0, 2);
        config.crosshairSize = integer(p, "crosshairSize", 1, 2);
      } else {
        Edition.firstRun();
        save();
        return;
      }
      Opt.load(p);
    } catch (IOException | IllegalArgumentException e) {
      LOG.warn("Could not read Violet Visuals config; using defaults.", e);
    }
  }

  static boolean bool(Properties p, String key, boolean fallback) {
    return Boolean.parseBoolean(p.getProperty(key, Boolean.toString(fallback)));
  }

  static int integer(Properties p, String key, int fallback, int max) {
    try {
      return Math.clamp(Integer.parseInt(p.getProperty(key, Integer.toString(fallback))), 0, max);
    } catch (NumberFormatException e) {
      return fallback;
    }
  }

  public static boolean save() {
    if (file == null) return false;
    Properties p = new Properties();
    Opt.store(p);
    try {
      Files.createDirectories(file.getParent());
      try (var w = Files.newBufferedWriter(file)) {
        p.store(w, "Violet Visuals - client-side cosmetic settings.");
      }
      return true;
    } catch (IOException e) {
      LOG.warn("Settings could not be saved.", e);
      return false;
    }
  }

  public static boolean overworldSky(class_1937 world) {
    return world != null && world.method_8597().comp_5220() == class_2874.class_12326.field_64386;
  }

  public static boolean snowActive(class_1937 world) {
    return (Seasons.snow() || Seasons.rain()) && overworldSky(world) && world.method_63020();
  }

  public static class_304 menuKey() {
    if (menuKey == null)
      menuKey =
          new class_304(
              "Violet Visuals", GLFW.GLFW_KEY_RIGHT_SHIFT, class_304.class_11900.field_62556);
    return menuKey;
  }

  public static void tick(class_310 client) {
    Seasons.tick(client); Stats.tick(client); Social.tick(client);
    WorldFx.tick(client);
    Dash.tick(client);
    CombatHud.tick(client);
    if (menuKey == null) return;
    boolean pressed = false;
    while (menuKey.method_1436()) pressed = true;
    if (pressed && Feature.visualmenu.available() && client.field_1755 == null && client.field_1772 != null)
      client.method_1507(new VisualMenu(null));
  }
}
