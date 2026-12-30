package ua.violet;

import net.minecraft.*;

final class Ink {
  static final class_2960 skin = class_2960.method_60655("violetvisuals", "skin.png"),
      type = class_2960.method_60655("violetvisuals", "type.png");
  static final int WHITE = 0xffedf3ff, SOFT = 0xffa4b2ca, MUTED = 0xff8896b2;

  static float approach(float current, float goal, double seconds, double rate) {
    return (float) (goal + (current - goal) * Math.exp(-Math.max(0, seconds) * rate));
  }

  static double rate() {
    return Opt.SMOOTH.v == 0 ? 1e6 : 2200. / (40 + Opt.SMOOTH.v);
  }

  static void title(class_332 d, int index, String name, int w) {
    icon(d, index, 6, 4, 10, ac());
    head(d, name, 21, 5, WHITE);
    d.method_25294(6, 17, w - 6, 18, 0x2aadc9f3);
  }

  static int ac() {
    return Opt.THEMEUI.on()?Seasons.accent():Opt.tint(.08);
  }

  static void tile(class_332 d, int x, int y, int w, int h, int u, int v, int sw, int sh, int c) {
    if (w > 0 && h > 0)
      d.method_25293(class_10799.field_56883, skin, x, y, u, v, w, h, sw, sh, 256, 256, c);
  }

  static void icon(class_332 d, int k, int x, int y, int size, int c) {
    tile(d, x, y, size, size, k % 8 * 32, 112 + k / 8 * 32, 32, 32, c);
  }

  static void dot(class_332 d, int x, int y, int size, int c) {
    tile(d, x, y, size, size, 104, 0, 48, 48, c);
  }

  static void box(class_332 d, int x, int y, int w, int h, int radius, int c) {
    if (w < 1 || h < 1 || (c >>> 24) == 0) return;
    int r = Math.min(radius, Math.min(w, h) / 2);
    if (r < 2) {
      d.method_25294(x, y, x + w, y + h, c);
      return;
    }
    int u = 0;
    tile(d, x, y, r, r, u, 0, 24, 24, c);
    tile(d, x + w - r, y, r, r, u + 72, 0, 24, 24, c);
    tile(d, x, y + h - r, r, r, u, 72, 24, 24, c);
    tile(d, x + w - r, y + h - r, r, r, u + 72, 72, 24, 24, c);
    tile(d, x + r, y, w - 2 * r, h, 36, 32, 16, 16, c);
    tile(d, x, y + r, r, h - 2 * r, 8, 32, 12, 12, c);
    tile(d, x + w - r, y + r, r, h - 2 * r, 8, 32, 12, 12, c);
  }

  static void shadow(class_332 d, int x, int y, int w, int h, int c) {
    if (Opt.QUALITY.v == 0) return;
    int r = Math.min(12, Math.min(w, h) / 2 + 5), a = x - 5, b = y - 4, v = w + 10, z = h + 10;
    for (int i = 0; i < 3; i++)
      for (int j = 0; j < 3; j++)
        tile(
            d,
            a + (i == 0 ? 0 : i == 1 ? r : v - r),
            b + (j == 0 ? 0 : j == 1 ? r : z - r),
            i == 1 ? v - 2 * r : r,
            j == 1 ? z - 2 * r : r,
            160 + (i == 0 ? 0 : i == 1 ? 36 : 60),
            (j == 0 ? 0 : j == 1 ? 36 : 60),
            i == 1 ? 24 : 36,
            j == 1 ? 24 : 36,
            c);
  }

  static void panel(class_332 d, int x, int y, int w, int h, int opacity) {
    if (opacity <= 0) return;
    shadow(d, x, y, w, h, (opacity / 2) << 24 | 0x030616);
    box(d, x, y, w, h, 5, (opacity << 24) | 0x0b1223);
  }

  static int id(char ch, boolean bold) {
    int n = ch >= 32 && ch < 127 ? ch - 32 : Metrics.chars.indexOf(ch);
    return (n < 0 ? 31 : n) + (bold ? 256 : 0);
  }

  static int width(String s, int size, boolean bold) {
    int w = 0;
    for (int i = 0; i < s.length(); i++) w += Metrics.widths[id(s.charAt(i), bold)];
    return Math.round(w * size / 32f);
  }

  static String trim(String s, int max, int size, boolean bold) {
    if (width(s, size, bold) <= max) return s;
    int len = 0;
    for (int i = 0; i < s.length(); i++) {
      len += Metrics.widths[id(s.charAt(i), bold)];
      if (len * size / 32 + size > max) return s.substring(0, i) + "…";
    }
    return s;
  }

  static void text(class_332 d, String s, int x, int y, int size, int color, boolean bold) {
    var m = d.method_51448();
    m.pushMatrix();
    m.translate(x, y);
    m.scale(size / 32f);
    int px = 0;
    for (int j = 0; j < s.length(); j++) {
      char ch = s.charAt(j);
      int i = id(ch, bold);
      if (ch != ' ')
        d.method_25293(
            class_10799.field_56883,
            type,
            px - 3,
            -4,
            (i % 25) * 40,
            (i / 25) * 46,
            40,
            46,
            40,
            46,
            1024,
            1024,
            color);
      px += Metrics.widths[i];
    }
    m.popMatrix();
  }

  static void label(class_332 d, String s, int x, int y, int c) {
    text(d, s, x, y, 8, c, false);
  }

  static void head(class_332 d, String s, int x, int y, int c) {
    text(d, s, x, y, 8, c, true);
  }

  static void right(class_332 d, String s, int x, int y, int c) {
    label(d, s, x - width(s, 8, false), y, c);
  }
}
