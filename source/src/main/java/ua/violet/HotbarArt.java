package ua.violet;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.class_1011; // NativeImage
import net.minecraft.class_1043; // NativeImageBackedTexture
import net.minecraft.class_1060; // TextureManager
import net.minecraft.class_10799; // RenderPipelines
import net.minecraft.class_2960; // Identifier
import net.minecraft.class_310; // MinecraftClient
import net.minecraft.class_332; // DrawContext

/** Four small GPU textures, generated once. No resource pack required. */
public final class HotbarArt {
  private static class_1060 manager;
  private static final class_2960 BASE = class_2960.method_60655("violetvisuals", "dynamic/hotbar");
  private static final class_2960 SELECT =
      class_2960.method_60655("violetvisuals", "dynamic/hotbar_selection");
  private static final class_2960 LEFT =
      class_2960.method_60655("violetvisuals", "dynamic/offhand_left");
  private static final class_2960 RIGHT =
      class_2960.method_60655("violetvisuals", "dynamic/offhand_right");

  private HotbarArt() {}

  static float lastSlot;
  static long lastFrame;

  static int ease(int x) {
    long now = System.nanoTime();
    double dt = (now - lastFrame) * 1e-9;
    lastFrame = now;
    lastSlot = dt > .32 ? x : Ink.approach(lastSlot, x, dt, Ink.rate());
    return Math.round(lastSlot);
  }

  public static void draw(
      class_332 ctx, RenderPipeline pipeline, class_2960 sprite, int x, int y, int w, int h) {
    if (!VioletVisuals.config.hotbar) {
      ctx.method_52706(pipeline, sprite, x, y, w, h);
      return;
    }
    class_2960 texture =
        switch (sprite.method_12832()) {
          case "hud/hotbar" -> BASE;
          case "hud/hotbar_selection" -> SELECT;
          case "hud/hotbar_offhand_left" -> LEFT;
          case "hud/hotbar_offhand_right" -> RIGHT;
          default -> null;
        };
    if (texture == null) {
      ctx.method_52706(pipeline, sprite, x, y, w, h);
      return;
    }
    if (texture == SELECT) x = ease(x);
    int mode = Opt.STYLEBAR.v;
    if (texture == LEFT || texture == RIGHT) {
      // Relative item origins in the vanilla 29x24 offhand sprite: (3,4) and (10,4).
      int u = x + (texture == LEFT ? 0 : 7), v = y + 1;
      if (mode != 3) ctx.method_25296(u, v, u + 22, v + 22, 0xb52b223b, 0xd5191724);
      ctx.method_25294(u + 2, v + 20, u + 20, v + 22, Opt.tint(.35));
      return;
    }
    if (mode > 0) {
      if (texture == BASE) {
        if (mode == 1) Ink.panel(ctx, x, y, w, h, 176);
        for (int i = 0; i < 9; i++) {
          int a = x + 1 + 20 * i;
          if (mode == 2) ctx.method_25294(a + 1, y + 1, a + 19, y + 21, 0xb61a1625);
          if (mode == 1 && i != 0) ctx.method_25294(a, y + 4, a + 1, y + 18, 0x328d86ab);
          if (mode == 3) ctx.method_25294(a + 1, y + 21, a + 19, y + 22, 0x77dedbec);
        }
      } else {
        int ac = Opt.tint(0);
        ctx.method_25296(x + 2, y + 1, x + 22, y + 23, 0x0affffff, 0x52000000 | (ac & 0xffffff));
        ctx.method_25294(x + 3, y + 21, x + 21, y + 23, ac);
        if (mode == 2) ctx.method_25294(x + 3, y + 1, x + 21, y + 2, ac);
      }
      return;
    }
    ensure();
    ctx.method_25291(
        class_10799.field_56883,
        texture,
        x,
        y,
        0f,
        0f,
        w,
        h,
        w,
        h,
        texture == SELECT ? Opt.tint(0) : 0xFFFFFFFF);
  }

  private static void ensure() {
    class_1060 current = class_310.method_1551().method_1531();
    if (current == manager) return;
    register(current, BASE, 182, 22, 0);
    register(current, SELECT, 24, 23, 1);
    register(current, LEFT, 29, 24, 2);
    register(current, RIGHT, 29, 24, 3);
    manager = current;
  }

  private static void register(class_1060 tm, class_2960 id, int w, int h, int kind) {
    class_1011 img = new class_1011(w, h, true);
    for (int y = 0; y < h; y++)
      for (int x = 0; x < w; x++) img.method_61941(x, y, pixel(x, y, w, h, kind));
    tm.method_4616(id, new class_1043(() -> "Violet Visuals " + kind, img));
  }

  static int pixel(int x, int y, int w, int h, int kind) {
    if (kind == 1) {
      // The 24px vanilla selected sprite is wider than the 20px slot. Inset the rim.
      if (x == 1 || x == w - 2 || y == 1 || y == h - 2) {
        if (x > 0 && x < w - 1 && y > 0 && y < h - 1) return 0xFFFFFFFF;
      }
      if (x > 1 && x < w - 2 && y > 1 && y < h - 2) return 0x557E54B9;
      return 0;
    }
    if (x == 0 || y == 0 || x == w - 1 || y == h - 1) return 0xCC58466F;
    if (kind == 0) {
      if (x >= 2 && x < w - 2 && y >= 2 && y < h - 2 && (x - 2) % 20 < 18) return 0xD6191425;
      return 0xE61E182C;
    }
    boolean inside = y >= 3 && y < h - 3 && (kind == 2 ? x >= 3 && x < 21 : x >= 9 && x < 27);
    return inside ? 0xD6191425 : 0xE61E182C;
  }
}
