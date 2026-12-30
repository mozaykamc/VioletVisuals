package ua.violet;

import static java.lang.Math.*;
import static ua.violet.Opt.*;

import java.util.*;
import net.minecraft.*;
import org.joml.Vector3f;

public final class WorldFx {
  static final WorldFx g = new WorldFx();
  final Snow snow = new Snow();
  final Vector3f right = new Vector3f(), up = new Vector3f(), forward = new Vector3f();
  double cx, cy, cz, fx, fy, fz;
  class_4588 buf;
  class_638 world;
  class_1309 target;
  int clock, until;
  boolean ground;

  record Point(class_243 pos, int tick) {}

  record Spark(class_243 pos, int tick, double vx, double vy, double vz) {}

  final Deque<Point> waves = new ArrayDeque<>();
  final List<Spark> sparks = new ArrayList<>();
  final Map<class_1297, Deque<Point>> paths = new HashMap<>();

  static int alpha(int c, double a) {
    return (c & 0xffffff) | ((int) (255 * Math.clamp(a, 0., 1.)) << 24);
  }

  static class_243 pos(class_1297 e) {
    return new class_243(e.method_23317(), e.method_23318(), e.method_23321());
  }

  public static void tick(class_310 c) {
    g.update(c);
  }

  void update(class_310 c) {
    var p = c.field_1724;
    clock++;
    if (world != c.field_1687 || p == null) {
      world = c.field_1687;
      Cosmetics.lastTick=-1;
      paths.clear();
      waves.clear();
      sparks.clear();
      snow.count = 0;
      target = null;
      ground = false;
    }
    if (p == null || world == null) return;
    snow.step(world, p, clock);
    Nature.tick(p,clock);
    if (JUMP.on() && ground && !p.method_24828() && p.method_18798().field_1351 > .13)
      waves.add(new Point(pos(p).method_1031(0, -p.method_18798().field_1351 + .015, 0), clock));
    ground = p.method_24828();
    waves.removeIf(v -> clock - v.tick > LIFE.v);
    sparks.removeIf(v -> clock - v.tick >= 18);
    if (!JUMP.on()) waves.clear();
    if (!HIT.on()) sparks.clear();
    if (TARGET.on() && c.field_1692 instanceof class_1309 e && e != p && !e.method_5767()) {
      target = e;
      until = clock + 6;
    }
    if (target != null
        && (!TARGET.on()
            || clock > until
            || !target.method_5805()
            || target.method_5767()
            || !p.method_6057(target)
            || p.method_5858(target) > 100)) target = null;
    if (TRAIL.on()) paths.computeIfAbsent(p, k -> new ArrayDeque<>());
    else paths.remove(p);
    if (ARROW.on() && clock % 3 == 0)
      for (var e : world.method_18112()) {
        if (paths.size() >= (QUALITY.v == 0 ? 4 : QUALITY.v == 1 ? 8 : 13)) break;
        if (e instanceof class_1665 a
            && a.method_24921() == p
            && p.method_5858(e) < 2304
            && e.method_18798().method_1027() > .02)
          paths.computeIfAbsent(e, k -> new ArrayDeque<>());
      }
    for (var it = paths.entrySet().iterator(); it.hasNext(); ) {
      var en = it.next();
      var e = en.getKey();
      var q = en.getValue();
      if (e != p && (!ARROW.on() || !e.method_5805() || p.method_5858(e) > 2500)) {
        it.remove();
        continue;
      }
      var v = pos(e);
      if (!q.isEmpty() && q.getLast().pos.method_1025(v) > 64) q.clear();
      if (q.isEmpty() || q.getLast().pos.method_1025(v) > .0008) q.add(new Point(v, clock));
      while (!q.isEmpty() && q.getFirst().tick <= clock - LEN.v) q.remove();
      if (q.isEmpty() && e != p) it.remove();
    }
  }

  public static void attack(class_1297 e) {
    if (!(e instanceof class_1309 living) || e.method_5767()) return;
    var client = class_310.method_1551();
    var p = client.field_1724;
    if (p == null || !p.method_6057(e)) return;
    Dash.attack(living);
    if (TARGET.on()) {
      g.target = living;
      g.until = g.clock + 26;
    }
    if (!HIT.on()) return;
    var v = pos(e).method_1031(0, e.method_17682() * .65, 0);
    for (int i = 0;
        i < NUM.v && g.sparks.size() < (QUALITY.v == 0 ? 24 : QUALITY.v == 1 ? 60 : 96);
        i++) {
      double a = random() * 6.283, s = (.035 + random() * .065) * POWER.v * .01;
      g.sparks.add(new Spark(v, g.clock, cos(a) * s, (random() + .25) * s, sin(a) * s));
    }
  }

  public static void render(class_4597 b, class_243 camera) {
    var client=class_310.method_1551(); if(!AFK.on()||client.method_1569())g.draw(b, camera);
  }

  void draw(class_4597 b, class_243 cam) {
    var c = class_310.method_1551();
    var p = c.field_1724;
    if (p == null || world == null || world != c.field_1687) return;
    var camera = c.field_1773.method_19418();
    var q = camera.method_23767();
    right.set(1, 0, 0).rotate(q);
    up.set(0, 1, 0).rotate(q);
    forward.set(0, 0, -1).rotate(q);
    fx = forward.x;
    fy = forward.y;
    fz = forward.z;
    cx = cam.field_1352;
    cy = cam.field_1351;
    cz = cam.field_1350;
    float dt = c.method_61966().method_60637(false);
    double t = clock + dt;
    buf = b.method_73477(class_12249.method_76023());
    snow.draw(this, dt, t);
    Atmos.draw(this, t);
    Nature.draw(this,p,dt,t,camera.method_19333());
    Cosmetics.draw(this,p,cam,dt,t,camera.method_19333());
    if (HAT.on() && (FIRST.on() || camera.method_19333()) && !p.method_5767()) {
      var v = p.method_30950(dt).method_1020(cam);
      double x = v.field_1352,
          y = v.field_1351 + p.method_17682() + .05,
          z = v.field_1350,
          r = WIDE.v * .01;
      for (int i = 0; i < 40; i++) {
        double a = i * PI / 20, j = a + PI / 20;
        int color = alpha(tint(i / 40.), TRANS.v * .01);
        vertex(x, y + HIGH.v * .01, z, color);
        vertex(x + r * cos(a), y, z + r * sin(a), color);
        vertex(x + r * cos(j), y, z + r * sin(j), color);
        vertex(x, y + HIGH.v * .01, z, color);
      }
      ring(x, y, z, r, .015, 0, 1, 0);
    }
    if (target != null && TARGET.on() && target.method_5805() && !target.method_5767()) {
      var v = target.method_30950(dt).method_1020(cam);
      double x = v.field_1352,
          y = v.field_1351,
          z = v.field_1350,
          r = RADIUS.v * .01,
          h = target.method_17682(),
          a = t * RATE.v * .0014;
      double fade = min(1, max(0, (until - t) / 5.));
      switch (MODE.v) {
        case 1 -> {
          for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++) {
              double k = a + i * 2 * PI / 3 - j * .13, s = DOT.v * .01 * (1 - j * .09);
              double xx = x + r * cos(k),
                  yy = y + h * (.52 + .35 * sin(k * 2 + t * .04)),
                  zz = z + r * sin(k);
              int col = tint(i / 3. + j * .025);
              disc(xx, yy, zz, s * 1.5, alpha(col, .14 * fade));
              disc(xx, yy, zz, s, alpha(col, fade * (1 - j * .1)));
            }
        }
        case 2 -> {
          for (int i = 0; i < 4; i++) {
            double u = i < 2 ? -r : r, w = (i == 0 || i == 3) ? -r : r;
            line(x + u, y, z + w, x + u, y + h, z + w, .012, alpha(tint(i * .25), fade));
            for (int l = 0; l < 2; l++)
              line(
                  x + u,
                  y + l * h,
                  z + w,
                  x - w,
                  y + l * h,
                  z + u,
                  .012,
                  alpha(tint(i * .25), fade));
          }
        }
        default -> ring(x, y + (MODE.v == 0 ? h + .18 : .025), z, r, DOT.v * .004, a, fade, 2);
      }
    }
    if(JUMP.on())for (Point e : waves) {
      double age = (t - e.tick) / LIFE.v;
      if (age >= 1) continue;
      var v = e.pos.method_1020(cam);
      double r = (1 - pow(1 - age, 2)) * EXPAND.v * .021;
      ring(v.field_1352, v.field_1351, v.field_1350, r, .045, t * .04, 1 - age, WAVE.v);
      if (WAVE.v == 1)
        ring(v.field_1352, v.field_1351, v.field_1350, r * .79, .02, t * .04, 1 - age, 0);
    }
    for (var en : paths.entrySet()) {
      if(en.getKey()==p?!TRAIL.on():!ARROW.on())continue;
      Point last = null;
      for (var e : en.getValue()) {
        if (last != null) {
          var a = last.pos.method_1020(cam);
          var v = e.pos.method_1020(cam);
          double k = Math.clamp(1 - (t - e.tick) / LEN.v, 0., 1.), s = en.getKey() == p ? .45 : .08;
          int color = alpha(tint(k), FADE.on() ? k * .68 : .66);
          if (en.getKey() == p) {
            vertex(a.field_1352, a.field_1351 + .1, a.field_1350, color);
            vertex(v.field_1352, v.field_1351 + .1, v.field_1350, color);
            vertex(v.field_1352, v.field_1351 + s, v.field_1350, color);
            vertex(a.field_1352, a.field_1351 + s, a.field_1350, color);
          } else
            line(
                a.field_1352,
                a.field_1351,
                a.field_1350,
                v.field_1352,
                v.field_1351,
                v.field_1350,
                .026,
                color);
        }
        last = e;
      }
    }
    if(HIT.on())for (var e : sparks) {
      double age = t - e.tick;
      var v = e.pos.method_1020(cam);
      double x = v.field_1352 + e.vx * age,
          y = v.field_1351 + e.vy * age - .003 * age * age,
          z = v.field_1350 + e.vz * age;
      glyph(x, y, z, .075, alpha(tint(e.vx * 8), 1 - age / 18));
    }
    buf = null;
  }

  void vertex(double x, double y, double z, int c) {
    buf.method_22912((float) x, (float) y, (float) z).method_39415(c);
  }

  void uv(double x, double y, double z, double u, double v, int c) {
    vertex(x + right.x * u + up.x * v, y + right.y * u + up.y * v, z + right.z * u + up.z * v, c);
  }

  void stroke(
      double x, double y, double z, double a, double b, double u, double v, double w, int c) {
    double l = w / max(1e-7, hypot(u - a, v - b)), dx = (b - v) * l, dy = (u - a) * l;
    uv(x, y, z, a + dx, b + dy, c);
    uv(x, y, z, u + dx, v + dy, c);
    uv(x, y, z, u - dx, v - dy, c);
    uv(x, y, z, a - dx, b - dy, c);
  }

  void disc(double x, double y, double z, double r, int c) {
    uv(x, y, z, -r, 0, c);
    uv(x, y, z, 0, r, c);
    uv(x, y, z, r, 0, c);
    uv(x, y, z, 0, -r, c);
  }

  void line(double x, double y, double z, double a, double b, double d, double w, int c) {
    double u = (b - y) * fz - (d - z) * fy,
        v = (d - z) * fx - (a - x) * fz,
        k = (a - x) * fy - (b - y) * fx,
        l = w / max(1e-6, sqrt(u * u + v * v + k * k));
    u *= l;
    v *= l;
    k *= l;
    vertex(x + u, y + v, z + k, c);
    vertex(a + u, b + v, d + k, c);
    vertex(a - u, b - v, d - k, c);
    vertex(x - u, y - v, z - k, c);
  }

  void ring(double x, double y, double z, double r, double w, double angle, double fade, int mode) {
    for (int i = 0; i < 48; i++) {
      if (mode == 2 && i % 12 >= 10) continue;
      double a = i * PI / 24 + angle, b = a + PI / 24, s = max(0, r - w);
      int c = alpha(tint(i / 48.), fade);
      vertex(x + cos(a) * r, y, z + sin(a) * r, c);
      vertex(x + cos(b) * r, y, z + sin(b) * r, c);
      vertex(x + cos(b) * s, y, z + sin(b) * s, c);
      vertex(x + cos(a) * s, y, z + sin(a) * s, c);
    }
  }

  static final double[][] symbols = {
    {0, -1, -1, 0, -.86, .65, -.46, .84, 0, .46, .46, .84, .86, .65, 1, 0, 0, -1},
    {0, 1, .23, .23, 1, 0, .23, -.23, 0, -1, -.23, -.23, -1, 0, -.23, .23, 0, 1},
    {.5, 1, -.5, 0, .15, 0, -.5, -1}
  };

  void glyph(double x, double y, double z, double r, int c) {
    if (KIND.v == 3) {
      for (int i = 0; i < 12; i++) {
        double a = i * PI / 6, b = a + PI / 6;
        stroke(x, y, z, cos(a) * r, sin(a) * r, cos(b) * r, sin(b) * r, r * .2, c);
      }
      disc(x, y, z, r * .6, c);
      return;
    }
    double[] s = symbols[KIND.v];
    for (int i = 2; i < s.length; i += 2)
      stroke(x, y, z, r * s[i - 2], r * s[i - 1], r * s[i], r * s[i + 1], r * .14, c);
  }
}
