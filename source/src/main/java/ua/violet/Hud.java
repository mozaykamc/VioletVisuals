package ua.violet;

import static ua.violet.Opt.*;

import net.minecraft.class_1293; // StatusEffectInstance
import net.minecraft.class_1304; // EquipmentSlot
import net.minecraft.class_1799; // ItemStack
import net.minecraft.class_310; // MinecraftClient
import net.minecraft.class_327; // TextRenderer
import net.minecraft.class_332; // DrawContext
import net.minecraft.class_408; // ChatScreen

public final class Hud {
  static final class_1304[] SLOTS = {
    class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166
  };

  private Hud() {}

  static boolean visible(class_310 c) {
    return c != null
        && c.field_1724 != null
        && !c.field_1690.field_1842
        && (c.field_1755 == null || c.field_1755 instanceof class_408);
  }

  public static void render(class_332 ctx) {
    var c = class_310.method_1551();
    if (!visible(c)) return;
    long start=MONITOR.on()?System.nanoTime():0;
    display(ctx, c, false); Stats.draw(ctx,c);
    if(MONITOR.on())Stats.cost=Stats.cost*.9+(System.nanoTime()-start)*.0000001;
  }

  static void display(class_332 ctx, class_310 c, boolean preview) {
    CombatHud.draw(ctx, c, preview);
    class_327 font = c.field_1772;
    Dash.draw(ctx, c, preview);
    if (VioletVisuals.config.armor) {
      boolean any = false;
      for (var slot : SLOTS) {
        if (!c.field_1724.method_6118(slot).method_7960()) {
          any = true;
          break;
        }
      }
      if (any) {
        Layout.begin(ctx, 1);
        int x = 0, y = 0;
        panel(ctx, x, y, Layout.rawWidth(1), Layout.rawHeight(1), AOP);
        boolean minimal = DUR.v == 2 && FROST.on() && AOP.on();
        if (minimal) Ink.icon(ctx, 8, 5, 4, 11, Ink.ac());
        for (int i = 0; i < SLOTS.length; i++) {
          class_1799 stack = c.field_1724.method_6118(SLOTS[i]);
          int ix = x + 3 + i * (DUR.v == 2 ? 24 : 19);
          if (stack.method_7960()) continue;
          if (!minimal) ctx.method_51427(stack, ix + (DUR.v == 2 ? 3 : 0), y + 2);
          if (stack.method_7963() && stack.method_7936() > 0) {
            int pct =
                Math.clamp(
                    (int)
                        Math.round(
                            100.0
                                * (stack.method_7936() - stack.method_7919())
                                / stack.method_7936()),
                    0,
                    100);
            int color = pct <= WARN.v ? 0xFFFF7777 : pct <= 45 ? 0xFFFFCF87 : 0xFFD8C8FF;
            if (minimal) Ink.label(ctx, pct + "%", 20 + i * 24, 6, color);
            else if (DUR.v == 2) ctx.method_25300(font, pct + "%", ix + 11, y + 19, color);
            else if (DUR.v == 1) {
              ctx.method_25294(ix, y + 19, ix + 16, y + 21, 0x90090910);
              ctx.method_25294(
                  ix,
                  y + 19,
                  ix + Math.max(1, Math.round(16 * pct * .01f)),
                  y + 21,
                  pct <= WARN.v ? 0xffff6369 : pct <= 45 ? 0xffffcf87 : tint(i * .15));
            }
          }
        }
        Layout.end(ctx);
      }
    }
  }

  /** Returns false to fall back to vanilla status icons when the custom list cannot fit. */
  public static boolean effects(class_332 ctx) {
    var c = class_310.method_1551();
    if (!VioletVisuals.config.effects || !visible(c)) return false;
    return effectList(ctx, c);
  }

  static boolean effectList(class_332 ctx, class_310 c) {
    var effects = c.field_1724.method_6026();
    int count = 0;
    for (var e : effects) if (e.method_5592()) count++;
    if (count == 0) return true;
    int step = EMODE.v == 0 ? 16 : 19;
    int header = FROST.on() && EOP.on() && EMODE.v != 2 ? 19 : 0;
    int height = step * count + 6 + header;
    if (height * Layout.factor(2) > ctx.method_51443() - 10) return false;
    Layout.begin(
        ctx,
        2,
        Layout.x(ctx, 2),
        Math.min(Layout.y(ctx, 2), ctx.method_51443() - Math.round(height * Layout.factor(2))));
    int w = Layout.rawWidth(2);
    panel(ctx, 0, 0, w, height, EOP);
    if (header > 0) Ink.title(ctx, 13, "Эффекты", w);
    int line = 0;
    for (class_1293 effect : effects) {
      if (!effect.method_5592()) continue;
      int y = header + 3 + line++ * step;
      String duration = effect.method_48559() ? "∞" : durationText(effect.method_5584());
      int size = EMODE.v == 0 ? 12 : 16;
      ctx.method_52706(
          net.minecraft.class_10799.field_56883,
          net.minecraft.class_329.method_71644(effect.method_5579()),
          EMODE.v == 0 ? 6 : 3,
          y + 1,
          size,
          size);
      if (EMODE.v == 2) continue;
      String name = EMODE.v == 0 ? effect.method_5579().comp_349().method_5560().getString() : "";
      if (effect.method_5578() > 0) name += " " + (effect.method_5578() + 1);
      int end = w - 7 - Ink.width(duration, 8, false);
      Ink.label(ctx, Ink.trim(name, end - 26, 8, false), 22, y + 3, Ink.WHITE);
      Ink.label(
          ctx,
          duration,
          end,
          y + 3,
          !effect.method_48559() && effect.method_5584() <= 100 ? 0xffffaf86 : Ink.ac());
      if (!effect.method_48559() && EOP.on()) {
        int bar = Math.round((w - 28) * Math.min(1, effect.method_5584() / 1200f));
        if (bar > 0)
          ctx.method_25294(22, y + 14, 22 + bar, y + 15, 0x70000000 | (Ink.ac() & 0xffffff));
      }
    }
    Layout.end(ctx);
    return true;
  }

  static int opacity(Opt o) {
    return o.v * 255 / 100;
  }

  static void panel(class_332 d, int x, int y, int w, int h, Opt o) {
    int a = opacity(o);
    if (a == 0) return;
    Ink.panel(d, x, y, w, h, a);
  }

  public static String durationText(int ticks) {
    int seconds = (int) Math.ceil(Math.max(0, ticks) / 20.0);
    return (seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + (seconds % 60);
  }

  public static String cooldownText(int ticks) {
    if (ticks <= 0) return "";
    if (ticks >= 1200) return ((ticks + 1199) / 1200) + "m";
    if (ticks >= 20) return Integer.toString((ticks + 19) / 20);
    return "0." + Math.min(9, (ticks + 1) / 2);
  }

  public static void crosshair(class_332 draw, int x, int y, int w, int h) {
    int cx = x + w / 2, cy = y + h / 2, s = Opt.SIZE.v;
    int color = Opt.tint(0);
    switch (VioletVisuals.config.crosshairShape) {
      case 1 -> {
        int r = s / 4;
        draw.method_25294(cx - r, cy - r, cx + r + 1, cy + r + 1, color);
      }
      case 2 -> {
        draw.method_25294(cx - s, cy, cx + s + 1, cy + 1, color);
        draw.method_25294(cx, cy - s, cx + 1, cy + s + 1, color);
      }
      default -> {
        int g = 2;
        draw.method_25294(cx - s - 1, cy, cx - g, cy + 1, color);
        draw.method_25294(cx + g + 1, cy, cx + s + 2, cy + 1, color);
        draw.method_25294(cx, cy - s - 1, cx + 1, cy - g, color);
        draw.method_25294(cx, cy + g + 1, cx + 1, cy + s + 2, color);
      }
    }
  }
}
