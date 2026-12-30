package ua.violet;

import static ua.violet.Opt.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import net.minecraft.*;

public final class Dash {
  static final class_2960 ICON = class_2960.method_60655("violetvisuals", "icon.png");
  static final String[] DIR = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};
  static final long[][] clicks = new long[2][128];
  static int[] head = {0, 0};
  static String info = "", coords = "", motion = "", notice = "";
  static int ttl, tick, remain;
  static boolean low;
  static double px, pz, velocity;
  static float health, bar, cardProgress, toastProgress;
  static long frame, toastStart;
  static class_1309 lastTarget;
  static String ping = "";
  static class_746 owner;
  static class_1309 target;
  static long joined;
  static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

  public static void click(int b) {
    var c = class_310.method_1551();
    if (b >= 0 && b < 2 && c != null && c.field_1755 == null && c.field_1724 != null)
      clicks[b][head[b]++ & 127] = System.nanoTime();
  }

  static int cps(int b) {
    long now = System.nanoTime();
    int n = 0;
    for (long t : clicks[b]) if (t != 0 && now - t < 1000000000L) n++;
    return n;
  }

  static void notifyUser(String s) {
    toastStart = System.nanoTime();
    notice = s;
    ttl = 55;
  }

  static void sound() {
    if (!SOUND.on() || VOLUME.v == 0) return;
    String id =
        switch (SOUND.v) {
          case 1 -> "bell";
          case 2 -> "glass";
          default -> "tap";
        };
    var client = class_310.method_1551();
    client
        .method_1483()
        .method_4873(
            class_1109.method_4757(
                class_3414.method_47908(class_2960.method_60655("violetvisuals", id)),
                1f,
                VOLUME.v * .01f));
  }

  static void attack(class_1309 t) {
    Stats.attack(t);
    sound();
    if (CARD.on()) {
      if (t != target) health = t.method_6032();
      target = t;
      remain = 60;
    }
  }

  static void tick(class_310 c) {
    var p = c.field_1724;
    if (owner != p) {
      owner = p;
      low = false;
      target = null;
      joined = System.currentTimeMillis();
      velocity = 0;
      tick = 0;
      if (p != null) {
        px = p.method_23317();
        pz = p.method_23321();
        notifyUser("Violet  •  " + QUALITY.modes[QUALITY.v]);
      }
    }
    if (p == null) return;
    if (ttl > 0 && c.field_1755 == null) ttl--;
    if (target != null
        && (--remain <= 0
            || !CARD.on()
            || !target.method_5805()
            || target.method_5767()
            || p.method_5858(target) > 225
            || !p.method_6057(target))) target = null;
    if (target != null) health += (target.method_6032() - health) * .34f;
    double x = p.method_23317(), z = p.method_23321(), v = Math.hypot(x - px, z - pz) * 20;
    px = x;
    pz = z;
    velocity = v > 100 ? 0 : velocity * .65 + v * .35;
    if (tick++ % 4 != 0) return;
    if (NOTIFY.on() && WARN.on()) {
      boolean warn = false;
      for (var slot : Hud.SLOTS) {
        var item = p.method_6118(slot);
        if (item.method_7960() || !item.method_7963() || item.method_7936() <= 0) continue;
        int pct = (int) (100.0 * (item.method_7936() - item.method_7919()) / item.method_7936());
        if (pct <= WARN.v) {
          warn = true;
          if (!low) notifyUser("Износ брони  •  " + pct + "% осталось");
          break;
        }
      }
      low = warn;
    }

    var net = c.method_1562();
    var entry = net == null ? null : net.method_2871(p.method_5667());
    ping = entry == null ? "" : entry.method_2959() + " ms";
    info =
        c.method_47599()
            + " FPS   "
            + (entry == null ? "" : entry.method_2959() + " ms   ")
            + (CLOCK.on() ? LocalTime.now().format(fmt) : "");
    coords =
        (COORD.on()
                ? "XYZ  "
                    + (int) Math.floor(x)
                    + "  "
                    + (int) Math.floor(p.method_23318())
                    + "  "
                    + (int) Math.floor(z)
                : "")
            + (COMPASS.on() ? "  " + DIR[Math.round(p.method_36454() / 45) & 7] : "");
    motion =
        (VELOCITY.on() ? Math.round(velocity * 10) / 10. + " блок/с" : "")
            + (SESSION.on()
                ? "  " + Hud.durationText((int) ((System.currentTimeMillis() - joined) / 50))
                : "");
  }

  static void logo(class_332 d, int x, int y, int size) {
    d.method_25291(class_10799.field_56883, ICON, x, y, 0f, 0f, size, size, size, size, -1);
  }

  static void draw(class_332 d, class_310 c, boolean preview) {
    var f = c.field_1772;
    var o = c.field_1690;
    int ac = Ink.ac();
    long now = System.nanoTime();
    double dt = Math.min(.1, (now - frame) * 1e-9);
    frame = now;
    Stats.position(c,dt);
    if (INFO.on()) {
      Layout.begin(d, 0);
      String nick =
          Ink.trim(ua.nameprotect.NameMask.maskString(c.method_1548().method_1676()), 55, 8, true);
      int end = 27 + Ink.width(nick, 8, true);
      String perf = Ink.trim(info, 196 - end - 23, 8, false);
      Hud.panel(d, 0, 0, Math.min(196, end + 22 + Ink.width(perf, 8, false)), 20, OP);
      logo(d, 3, 2, 16);
      Ink.head(d, nick, 23, 6, Ink.WHITE);
      d.method_25294(end, 5, end + 1, 15, 0x559fbce5);
      Ink.icon(d, 0, end + 5, 5, 10, ac);
      Ink.label(d, perf, end + 18, 6, Ink.WHITE);
      Layout.end(d);
    }
    if (COORD.on() || COMPASS.on() || VELOCITY.on() || SESSION.on()) {
      Layout.begin(d, 6);
      int a = coords.isBlank() ? 0 : PRECISE.on()&&COORD.on()?Math.max(112,Math.min(196,Ink.width(coords,8,false)+22)):Ink.width(coords,8,false)+22;
      int b = motion.isBlank() ? 0 : Ink.width(motion, 8, false) + 24;
      Ink.panel(d, 0, 0, Math.min(196, a + b), 19, Hud.opacity(PANEL));
      if (a > 0) {
        Ink.icon(d, 15, 5, 4, 11, ac);
        Ink.label(d, Ink.trim(coords,174,8,false), 18, 5, Ink.WHITE);
      }
      if (b > 0 && a<168) {
        if (a > 0) d.method_25294(a, 4, a + 1, 15, 0x559fbce5);
        Ink.icon(d, 16, a + 5, 4, 11, ac);
        Ink.label(d, Ink.trim(motion, 173 - a, 8, false), a + 18, 5, Ink.WHITE);
      }
      Layout.end(d);
    }
    if (KEYSHOW.on()) {
      Layout.begin(d, 7);
      class_304[] keys = {
        o.field_1894, o.field_1913, o.field_1881, o.field_1849, o.field_1886, o.field_1904
      };
      for (int i = 0; i < 6; i++) {
        int x = i == 0 ? 21 : i < 4 ? (i - 1) * 21 : (i - 4) * 32,
            y = i == 0 ? 0 : i < 4 ? 20 : 40,
            w = i < 4 ? 19 : 30;
        boolean down = keys[i].method_1434();
        d.method_25294(x, y, x + w, y + 18, down ? ac : (PANEL.v * 255 / 100 << 24) | 0x151324);
        d.method_25300(
            f,
            i < 4 ? f.method_27523(keys[i].method_16007().getString(), 17) : "" + cps(i - 4),
            x + w / 2,
            y + 5,
            down ? 0xff14131c : -1);
      }
      d.method_25300(f, "CPS", 31, 60, ac);
      Layout.end(d);
    }
    if (BINDS.on()) {
      Layout.begin(d, 8);
      int j = 0;
      for (var k : o.field_1839)
        if (k != null && LiteControl.showKey(k)
            && k.method_1434()
            && k != o.field_1894
            && k != o.field_1913
            && k != o.field_1881
            && k != o.field_1849
            && k != o.field_1886
            && k != o.field_1904) j++;
      if (j > 0 || preview) {
        Hud.panel(d, 0, 0, 128, 21 + 12 * Math.clamp(j, 1, 4), PANEL);
        Ink.title(d, 17, "Бинды", 128);
      }
      j = 0;
      for (var key : o.field_1839) {
        if (key == null || !LiteControl.showKey(key)
            || !key.method_1434()
            || key == o.field_1894
            || key == o.field_1913
            || key == o.field_1881
            || key == o.field_1849
            || key == o.field_1886
            || key == o.field_1904) continue;
        String name = class_2561.method_43471(key.method_1431()).getString(),
            bind = f.method_27523(key.method_16007().getString(), 43);
        Ink.label(d, Ink.trim(name, 76, 8, false), 6, j * 12 + 20, Ink.WHITE);
        Ink.right(d, bind, 122, j * 12 + 20, ac);
        if (++j == 4) break;
      }
      if (preview && j == 0) d.method_25303(f, "Активные клавиши", 6, 20, ac);
      Layout.end(d);
    }
    if (NOTIFY.on() && (preview || ttl > 0)) {
      if(ISLAND.on()&&!preview)Layout.begin(d,9,(d.method_51421()-Layout.width(9))/2,4);else Layout.begin(d, 9);
      toastProgress = preview ? 1 : Ink.approach(toastProgress, ttl < 5 ? 0 : 1, dt, Ink.rate());
      d.method_51448().translate(0, 10 * (1 - toastProgress));
      int w = preview ? 148 : Math.round(148 * toastProgress);
      if(ISLAND.on())d.method_51448().translate((148-w)*.5f,0);
      if (w > 22) {
        Hud.panel(d, 0, 0, w, 18, PANEL);
        Ink.icon(d, 20, 5, 4, 10, ac);
        Ink.label(
            d, Ink.trim(preview ? "Уведомления" : notice, w - 24, 8, false), 18, 5, Ink.WHITE);
        int len = preview ? 132 : Math.round((w - 14) * ttl / 55f);
        if (len > 0) d.method_25294(7, 16, 7 + len, 17, ac);
      }
      Layout.end(d);
    } else toastProgress = 0;
    if (CARD.on() && (preview || target != null)) {
      var e = preview ? c.field_1724 : target;
      Layout.begin(d, 10);
      float hp = e.method_6032(), max = Math.max(1, e.method_6063());
      if (lastTarget != e) {
        lastTarget = e;
        bar = hp;
        cardProgress = 0;
      }
      bar = Ink.approach(bar, hp, dt, Ink.rate() * .68);
      cardProgress = preview ? 1 : Ink.approach(cardProgress, remain <= 5 ? 0 : 1, dt, Ink.rate());
      float scale = .8f + .2f * cardProgress;
      var m = d.method_51448();
      m.translate(69 * (1 - scale), 18 * (1 - scale));
      m.scale(scale);
      Hud.panel(d, 0, 0, 138, 36, PANEL);
      var net = c.method_1562();
      var entry = net == null ? null : net.method_2871(e.method_5667());
      if (entry != null) class_7532.method_44443(d, entry.method_52810(), 6, 6, 24, -1);
      else Ink.icon(d, 3, 6, 6, 24, ac);
      String nick = ua.nameprotect.NameMask.maskString(e.method_5477().getString());
      Ink.head(d, Ink.trim(nick, 60, 8, true), 36, 7, FRIENDS.on()&&Social.friends.contains(nick)?0xff5bf595:Ink.WHITE);
      Ink.right(d, Math.round(hp * 10) / 10f + " hp", 132, 7, Ink.SOFT);
      int len = Math.clamp(Math.round(bar * 96 / max), 0, 96);
      Ink.box(d, 36, 21, 96, 4, 2, 0x55b5c8ec);
      if (len > 0) Ink.box(d, 36, 21, len, 4, 2, ac);
      int gold = Math.clamp(Math.round(96 * e.method_6067() / max), 0, 96);
      if (gold > 0) d.method_25294(36, 28, 36 + gold, 30, 0xfffacc73);
      Layout.end(d);
    } else lastTarget = null;
  }
}
