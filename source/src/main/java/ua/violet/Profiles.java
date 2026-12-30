package ua.violet;

import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class Profiles {
  static Properties undo;

  static Path path(int i) {
    return FabricLoader.getInstance()
        .getConfigDir()
        .resolve(ua.violet.Edition.DIR+"profile-" + (i + 1) + ".properties");
  }

  static Properties snapshot() {
    Properties p = new Properties();
    Opt.store(p);
    return p;
  }

  static void save(Path file) throws Exception {
    Files.createDirectories(file.getParent());
    Path tmp = Files.createTempFile(file.getParent(), "violet", ".tmp");
    try {
      try (var w = Files.newBufferedWriter(tmp)) {
        snapshot().store(w, "Violet Visuals 1.0 Release");
      }
      Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(tmp);
    }
  }

  static void load(Path file) throws Exception {
    Properties p = new Properties();
    try (var r = Files.newBufferedReader(file)) {
      p.load(r);
    }
    if (!p.containsKey("QUALITY")) throw new IllegalArgumentException();
    undo = snapshot();
    Opt.load(p);
  }

  static boolean revert() {
    if (undo == null) return false;
    Properties old = undo;
    undo = null;
    Opt.load(old);
    return true;
  }
}
