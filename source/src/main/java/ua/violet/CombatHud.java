package ua.violet;

import static ua.violet.Opt.*;

import java.util.*;
import net.minecraft.*;

public final class CombatHud {
  public interface Sink {
    void add(class_2960 key, int remaining, int total);
  }

  private static final class Row {
    final class_1799 icon;
    final String name;
    int remaining, total;

    Row(class_2960 key, class_1799 stack) {
      icon = stack;
      name =
          stack.method_7960()
              ? key.method_12832().replace('_', ' ')
              : stack.method_7964().getString();
    }
  }

  static int combat;
  static class_746 owner;
  static final Map<class_2960, Row> cache = new HashMap<>();
  static final List<Row> rows = new ArrayList<>();
  static final Comparator<Row> order = Comparator.comparingInt(r -> r.remaining);
  static final Sink sink =
      (key, left, total) -> {
        Row r = cache.get(key);
        if (r == null) {
          var manager = owner.method_7357();
          var base = class_7923.field_41178.method_63535(key);
          var stack = base == null ? class_1799.field_8037 : base.method_7854();
          for (int i = 0; i <= 36; i++) {
            var v = i == 36 ? owner.method_6079() : owner.method_31548().method_5438(i);
            if (!v.method_7960() && manager.method_62836(v).equals(key)) {
              stack = v.method_7972();
              break;
            }
          }
          r = new Row(key, stack);
          cache.put(key, r);
        }
        r.remaining = left;
        r.total = total;
        rows.add(r);
      };

  public static void engage() {
    combat = SECONDS.v * 20;
  }

  static boolean show(int mode, int ticks) {
    return mode == 2 || mode == 1 && ticks > 0;
  }

  static void tick(class_310 c) {
    var p = c.field_1724;
    if (p != owner) {
      owner = p;
      combat = 0;
      cache.clear();
      rows.clear();
    }
    if (p == null) return;
    if (combat > 0) combat--;
    if (p.field_6235 > 0) engage();
    for (var r : rows) r.remaining = 0;
    rows.clear();
    if (TABLE.on()) ((CooldownView) (Object) p.method_7357()).violet$collect(sink);
    if (!cache.isEmpty()) cache.values().removeIf(r -> r.remaining == 0);
    if (rows.size() > 1) rows.sort(order);
  }

  static int size(int pixels) {
    return Math.round(pixels * SCALE.v / 100f);
  }

  static void draw(class_332 d, class_310 c, boolean preview) {
    var font = c.field_1772;
    if (INV.on() && (preview || show(INV.v, combat))) {
      int x = Layout.x(d, 4), y = Layout.y(d, 4);
      var m = d.method_51448();
      m.pushMatrix();
      m.translate(x, y);
      m.scale(SCALE.v * .01f);
      Hud.panel(d, 0, 0, 166, 58, IOP);
      for (int i = 0; i < 27; i++) {
        int u = 3 + 18 * (i % 9), v = 3 + 18 * (i / 9);
        if (GRID.on()) d.method_25294(u, v, u + 16, v + 16, 0x26ffffff);
        var stack = c.field_1724.method_31548().method_5438(i + 9);
        if (stack.method_7960()) continue;
        d.method_51427(stack, u, v);
        d.method_51431(font, stack, u, v);
      }
      m.popMatrix();
    }
    if (!TABLE.on()) return;
    int count = Math.min(rows.size(), ROWS.v);
    if (count == 0 && !preview) return;
    Layout.begin(d, 5);
    int x = 0, y = FROST.on() && COP.on() ? 19 : 0;
    Hud.panel(d, x, 0, 142, Math.max(1, count) * 20 + 4 + y, COP);
    if (y > 0) Ink.title(d, 14, "Кулдауны", 142);
    if (count == 0) {
      d.method_25303(font, "Кулдауны", x + 5, y + 7, 0xffddd4ff);
      d.method_25303(font, "3.5 с", x + 104, y + 7, 0xffccc0ff);
      Layout.end(d);
      return;
    }
    for (int i = 0; i < count; i++) {
      var r = rows.get(i);
      int v = y + 3 + i * 20;
      if (!r.icon.method_7960()) d.method_51427(r.icon, x + 3, v);
      String time = timer(r.remaining);
      int right = x + 136 - Ink.width(time, 8, false);
      Ink.label(
          d,
          Ink.trim(ua.nameprotect.NameMask.maskString(r.name), right - 26, 8, false),
          22,
          v + 3,
          Ink.WHITE);
      int col = r.remaining <= 20 ? 0xff83f4c4 : tint(i * .15);
      Ink.label(d, time, right, v + 3, col);
      if (BARS.on())
        d.method_25294(
            x + 22,
            v + 14,
            x + 22 + Math.clamp(Math.round(115f * r.remaining / r.total), 1, 115),
            v + 15,
            col);
    }
    Layout.end(d);
  }

  static String timer(int t) {
    if (t >= 1200) return Hud.durationText(t);
    int ds = (t + 1) / 2;
    return ds / 10 + "." + ds % 10 + " с";
  }
}
