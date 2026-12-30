package ua.nameprotect;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561; // Text
import net.minecraft.class_304; // KeyBinding
import net.minecraft.class_310; // MinecraftClient
import net.minecraft.class_320; // Session
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Display-only streamer privacy. Never edits a Session, messages, or network data. */
public final class NameProtect implements ClientModInitializer {
  public static final Logger LOG = LoggerFactory.getLogger("NameProtect");
  private static volatile boolean enabled = false;
  private static volatile String alias = "Player";
  private static volatile boolean caseSensitive = false;
  private static volatile NameMask.Rule active;
  private static volatile Path configFile;
  private static class_304 settingsKey;
  private static boolean pendingOpen;
  static int colorA = 0xbc91ff, colorB = 0x77e1ff;

  static String hex(int c) {
    return String.format("%06X", c & 0xffffff);
  }

  static int rgb(String s, int fallback) {
    try {
      String v = s.strip().replace("#", "");
      return v.matches("[a-fA-F0-9]{6}") ? Integer.parseInt(v, 16) : fallback;
    } catch (Exception ex) {
      return fallback;
    }
  }

  static String rank = "", shown = "";

  static String clean(String v) {
    return v == null ? "" : v.replace("§", "").strip();
  }

  @Override
  public void onInitializeClient() {
    Path file = FabricLoader.getInstance().getConfigDir().resolve(ua.violet.Edition.DIR+"nameprotect.properties");
    configFile = file;
    Properties defaults = properties(false, "Player", false);
    Properties values = new Properties(defaults);
    try {
      Files.createDirectories(file.getParent());
      if (Files.exists(file)) {
        try (var reader = Files.newBufferedReader(file)) {
          values.load(reader);
        }
      } else {
        store(file, defaults);
      }
      colorA = rgb(values.getProperty("colorA"), 0xbc91ff);
      colorB = rgb(values.getProperty("colorB"), 0x77e1ff);
      rank = clean(values.getProperty("rank"));
      shown = clean(values.getProperty("shown"));
      enabled = Boolean.parseBoolean(values.getProperty("enabled"));
      alias = sanitize(values.getProperty("alias"));
      caseSensitive = Boolean.parseBoolean(values.getProperty("caseSensitive"));
    } catch (IOException | IllegalArgumentException e) {
      LOG.warn("NameProtect could not load configuration; defaults will be used.");
    }
    active = null;
    LOG.info("NameProtect initialized (enabled={})", enabled);
  }

  private static Properties properties(boolean enabled, String alias, boolean caseSensitive) {
    Properties p = new Properties();
    p.setProperty("colorA", hex(colorA));
    p.setProperty("colorB", hex(colorB));
    p.setProperty("rank", rank);
    p.setProperty("shown", shown);
    p.setProperty("enabled", Boolean.toString(enabled));
    p.setProperty("alias", alias);
    p.setProperty("caseSensitive", Boolean.toString(caseSensitive));
    return p;
  }

  private static void store(Path file, Properties values) throws IOException {
    Files.createDirectories(file.getParent());
    Path temporary = Files.createTempFile(file.getParent(), "nameprotect-", ".tmp");
    try {
      try (var writer = Files.newBufferedWriter(temporary)) {
        values.store(writer, "NameProtect - local display settings.");
      }
      try {
        Files.move(
            temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException e) {
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
      }
    } finally {
      Files.deleteIfExists(temporary);
    }
  }

  public static void disableAll(){rank=shown="";apply(false,alias,caseSensitive);}
  public static boolean enabled() {
    return enabled;
  }

  public static String alias() {
    return alias;
  }

  public static boolean caseSensitive() {
    return caseSensitive;
  }

  public static String effectiveAlias() {
    NameMask.Rule r = rule();
    return r == null || !enabled ? alias : r.alias();
  }

  /** Called only on the client thread, from the settings screen or the local chat command. */
  public static boolean apply(boolean newEnabled, String newAlias, boolean newCaseSensitive) {
    alias = sanitize(newAlias);
    enabled = newEnabled;
    caseSensitive = newCaseSensitive;
    // Discard the previous masking rule instantly so cached OrderedText is rebuilt.
    active = null;
    class_310 client = class_310.method_1551();
    if (client != null && client.field_1705 != null) {
      // Visible chat lines are a copy. Rebuild them from original messages immediately,
      // so previous messages change alias too and disabling restores the original name.
      client.field_1705.method_1743().method_1817();
    }
    try {
      Path file = configFile;
      if (file == null)
        file = FabricLoader.getInstance().getConfigDir().resolve(ua.violet.Edition.DIR+"nameprotect.properties");
      store(file, properties(enabled, alias, caseSensitive));
      return true;
    } catch (IOException | RuntimeException e) {
      LOG.warn("NameProtect settings changed in memory, but saving failed.", e);
      return false;
    }
  }

  static String sanitize(String input) {
    if (input == null) return "Player";
    String result = input.replaceAll("[\\p{Cntrl}§]", "").strip();
    if (result.isEmpty()) return "Player";
    if (result.codePointCount(0, result.length()) > 24) {
      result = result.substring(0, result.offsetByCodePoints(0, 24));
    }
    return result;
  }

  static NameMask.Rule rule() {
    if (!ua.violet.Feature.nameprotect.available())return null;
    if (!enabled && (rank.isEmpty() || shown.isEmpty())) return null;
    NameMask.Rule existing = active;
    if (existing != null) return existing;
    class_310 client = class_310.method_1551();
    if (client == null) return null;
    class_320 session = client.method_1548();
    if (session == null) return null;
    String username = session.method_1676();
    if (username == null || username.isBlank()) return null;
    existing =
        new NameMask.Rule(
            username, alias, caseSensitive, shown.isEmpty() ? "" : rank, shown, enabled);
    active = existing;
    return existing;
  }

  /** Registered once in vanilla GameOptions before options.txt is loaded. */
  public static class_304 settingsKey() {
    if (settingsKey == null) {
      settingsKey =
          new class_304("NameProtect", GLFW.GLFW_KEY_F8, class_304.class_11900.field_62556);
    }
    return settingsKey;
  }

  public static void requestSettings() {
    pendingOpen = true;
  }

  public static void tick(class_310 client) {
    boolean open = pendingOpen;
    pendingOpen = false;
    if (settingsKey != null) {
      boolean pressed = false;
      while (settingsKey.method_1436()) pressed = true;
      if (pressed && client.field_1755 == null) open = true;
    }
    if (ua.violet.Feature.nameprotect.available() && open && !(client.field_1755 instanceof SettingsScreen) && client.field_1772 != null) {
      client.method_1507(new SettingsScreen(client.field_1755));
    }
  }

  public static void feedback(String message) {
    class_310 client = class_310.method_1551();
    if (client != null && client.field_1705 != null) {
      class_2561 formatted =
          class_2561
              .method_43470("[NameProtect] ")
              .method_54663(0x55FFFF)
              .method_10852(class_2561.method_43470(message).method_54663(0xFFFFFF));
      client.field_1705.method_1743().method_1812(formatted);
    }
  }
}
