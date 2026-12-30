package ua.violet;

import static ua.violet.Opt.*;

import net.minecraft.*;

public final class Layout extends class_437 {
  final VisualMenu back;
  static final Opt[] xs = {IX, AX, EX, BX, VX, TX, PX6, PX7, PX8, PX9, PX10},
      ys = {IY, AY, EY, BY, VY, TY, PY6, PY7, PY8, PY9, PY10};
  static final String[] names = {
    "FPS",
    "Броня",
    "Эффекты",
    "Хотбар",
    "Инвентарь",
    "Кулдауны",
    "Координаты",
    "WASD",
    "Бинды",
    "Уведомления",
    "Цель"
  };
  static boolean visible(int i) {
    if (!Feature.visualmenu.available()) return false;
    return switch (i) {
      case 6 -> Feature.coords.available() || Feature.speed.available()
          || Feature.compass.available() || Feature.session.available();
      case 10 -> Feature.targethud.available();
      default -> Feature.allowed(xs[i]);
    };
  }

  static boolean accessible() {
    for (int i=0;i<names.length;i++) if (visible(i)) return true;
    return false;
  }

  int active = -1, dx, dy;

  Layout(VisualMenu b) {
    super(class_2561.method_43470("HUD"));
    back = b;
  }

  static int rawWidth(int i) {
    return switch (i) {
      case 0 -> 196;
      case 1 -> DUR.v==2&&FROST.on()&&AOP.on()?118:DUR.v == 2 ? 102 : 79;
      case 2 -> EMODE.v == 0 ? 136 : EMODE.v == 1 ? 74 : 22;
      case 3 -> 182;
      case 4 -> 166;
      case 6 -> 196;
      case 7 -> 62;
      case 8 -> 128;
      case 9 -> 148;
      case 10 -> 138;
      default -> 142;
    };
  }

  static int rawHeight(int i) {
    return switch (i) {
      case 0 -> 20;
      case 1 -> DUR.v==2&&FROST.on()&&AOP.on()?19:DUR.v == 2 ? 30 : DUR.v == 1 ? 23 : 20;
      case 2 -> EMODE.v==2?61:80;
      case 3 -> 23;
      case 4 -> 58;
      case 6 -> 24;
      case 7 -> 70;
      case 8 -> 71;
      case 9 -> 18;
      case 10 -> 36;
      default -> ROWS.v * 20 + 23;
    };
  }

  static final Opt[] zoom = {
    ZOOM0, ZOOM1, ZOOM2, ZOOM3, SCALE, ZOOM5, ZOOM6, ZOOM7, ZOOM8, ZOOM9, ZOOM10
  };

  public static float factor(int i) {
    return zoom[i].v / 100f;
  }

  static int width(int i) {
    return Math.round(rawWidth(i) * factor(i));
  }

  static int height(int i) {
    return Math.round(rawHeight(i) * factor(i));
  }

  static void begin(class_332 d, int i) {
    begin(d, i, x(d, i), y(d, i));
  }

  static void begin(class_332 d, int i, int x, int y) {
    var m = d.method_51448();
    m.pushMatrix();
    m.translate(x, y);
    m.scale(factor(i));
  }

  static void end(class_332 d) {
    d.method_51448().popMatrix();
  }

  @Override
  public boolean method_25401(double x, double y, double h, double v) {
    for (int i = names.length - 1; i >= 0; i--) {
      if (!visible(i)) continue;
      int a = at(field_22789 - width(i), xs[i]), b = at(field_22790 - height(i), ys[i]);
      if (x >= a && y >= b && x < a + width(i) && y < b + height(i)) {
        var z = zoom[i];
        z.v = Math.clamp(z.v + (int) Math.signum(v) * 5, z.min, z.max);
        back.save();
        return true;
      }
    }
    return false;
  }

  static int at(int space, Opt value) {
    return Math.round(Math.max(0, space) * value.v / 1000f);
  }

  public static int x(class_332 d, int i) {
    return at(d.method_51421() - width(i), xs[i]);
  }

  public static int y(class_332 d, int i) {
    return at(d.method_51443() - height(i), ys[i]);
  }

  @Override
  public void method_25420(class_332 d, int a, int b, float t) {}

  @Override
  public void method_25394(class_332 d, int mx, int my, float t) {
    d.method_25294(0, 0, field_22789, field_22790, 0x37000000);
    if (field_22787.field_1724 != null) {
      Hud.display(d, field_22787, true);
      if (EFFECTS.on()) Hud.effectList(d, field_22787);
    }
    for (int i = 0; i < names.length; i++) {
      if (!visible(i)) continue;
      int a = x(d, i), b = y(d, i), r = a + width(i), z = b + height(i);
      boolean hover = active == i || active < 0 && mx >= a && my >= b && mx < r && my < z;
      int color = hover ? tint(.15) : 0x72d5c8ff;
      d.method_25294(a, b, r, b + 1, color);
      d.method_25294(a, z - 1, r, z, color);
      d.method_25294(a, b, a + 1, z, color);
      d.method_25294(r - 1, b, r, z, color);
      if (hover
          || i == 3
          || i == 2
              && field_22787.field_1724 != null
              && field_22787.field_1724.method_6026().isEmpty()
          || i == 1
          || i == 4) {
        int yy = b >= 13 ? b - 11 : z + 2;
        d.method_25303(
            field_22793,
            (i==6 && !Feature.coords.available() ? "Инфо" : names[i]) + " " + zoom[i].v + "%",
            Math.min(a, field_22789 - field_22793.method_1727(names[i]) - 32),
            yy,
            hover ? color : 0xffdfd9ef);
      }
    }
    if(active>=0&&GUIDES.on()){
      int cx=field_22789/2,cy=field_22790/2;
      d.method_25294(cx,0,cx+1,field_22790,xs[active].v==500?Ink.ac():0x66b9dfff);
      d.method_25294(0,cy,field_22789,cy+1,ys[active].v==500?Ink.ac():0x66b9dfff);
    }
    if (active < 0)
      d.method_25300(
          field_22793,
          "ЛКМ двигать  •  Колесо размер  •  ПКМ сброс",
          field_22789 / 2,
          field_22790 / 2,
          0xfff3edff);
  }

  @Override
  public boolean method_25402(class_11909 e, boolean dbl) {
    for (int i = names.length - 1; i >= 0; i--) {
      if (!visible(i)) continue;
      int a = (int) e.comp_4798() - at(field_22789 - width(i), xs[i]),
          b = (int) e.comp_4799() - at(field_22790 - height(i), ys[i]);
      if (a >= 0 && b >= 0 && a < width(i) && b < height(i)) {
        if (e.method_74245() == 1) {
          zoom[i].v = zoom[i].def;
          xs[i].v = xs[i].def;
          ys[i].v = ys[i].def;
          back.save();
        } else {
          active = i;
          dx = a;
          dy = b;
        }
        return true;
      }
    }
    return false;
  }

  static int snap(double p, int space) {
    if (space <= 0) return 0;
    if (Math.abs(p - space * .5) < 3) return 500;
    return Math.clamp((int) Math.round(p * 1000 / space), 0, 1000);
  }

  @Override
  public boolean method_25403(class_11909 e, double a, double b) {
    int i = active;
    if (i < 0 || !visible(i)) return false;
    xs[i].v = snap(e.comp_4798() - dx, field_22789 - width(i));
    ys[i].v = snap(e.comp_4799() - dy, field_22790 - height(i));
    return true;
  }

  @Override
  public boolean method_25406(class_11909 e) {
    active = -1;
    back.save();
    return true;
  }

  @Override
  public void method_25419() {
    back.save();
    field_22787.method_1507(back);
  }

  @Override
  public boolean method_25421() {
    return false;
  }
}
