package ua.violet;

import static java.lang.Math.*;
import static ua.violet.Opt.*;

import java.util.Random;
import net.minecraft.*;

final class Snow {
  static final Random rng = new Random(717);

  static final class Flake {
    double x, y, z, dx, dy, dz, phase = rng.nextDouble() * 6.28, s = .45 + rng.nextDouble() * .8;
    int ground, age;

    void place(class_746 p, boolean initial) {
      x = p.method_23317() + rng.nextDouble() * 18 - 9;
      z = p.method_23321() + rng.nextDouble() * 18 - 9;
      y = p.method_23318() + (initial ? rng.nextDouble() * 12 - 3 : 8 + rng.nextDouble());
      age = 0;
    }
  }

  final Flake[] pool = new Flake[900];
  int count;

  void step(class_638 w, class_746 p, int t) {
    if (!VioletVisuals.snowActive(w)) {
      count = 0;
      return;
    }
    int limit = Math.min(COUNT.v, Seasons.slow() || QUALITY.v == 0 ? 135 : QUALITY.v == 1 ? 420 : 900);
    for (int i = 0; i < limit; i++) {
      Flake f = pool[i];
      if (f == null) pool[i] = f = new Flake();
      if (i >= count
          || abs(f.x - p.method_23317()) > 9.5
          || abs(f.z - p.method_23321()) > 9.5
          || f.y > p.method_23318() + 10) f.place(p, true);
      else if (f.y < p.method_23318() - 3) f.place(p, false);
      f.dx = .00062 * WIND.v + .016 * sin(t * .045 + f.phase);
      f.dy = (Seasons.rain()?-.0038:-.00074) * FALL.v * f.s;
      f.dz = .013 * cos(t * .033 + f.phase);
      f.x += f.dx;
      f.y += f.dy;
      f.z += f.dz;
      if (f.age++ == 0 || (t + i) % 4 == 0) {
        int x = (int) floor(f.x), z = (int) floor(f.z);
        f.ground =
            w.method_8398().method_12123(x >> 4, z >> 4)
                ? w.method_8624(class_2902.class_2903.field_13197, x, z)
                : Integer.MAX_VALUE;
      }
    }
    count = limit;
  }

  void draw(WorldFx g, float dt, double t) {
    if (!Seasons.snow() && !Seasons.rain()) return;
    for (int i = 0; i < count; i++) {
      var f = pool[i];
      double x = f.x + f.dx * dt - g.cx, y = f.y + f.dy * dt - g.cy, z = f.z + f.dz * dt - g.cz;
      if (y + g.cy <= f.ground) continue;
      double d = x * x + y * y + z * z;
      if (d > 92 || d < .14 || x * g.fx + y * g.fy + z * g.fz < .15) continue;
      double a =
          min(1, f.age * .13) * min(1, (92 - d) / 32) * min(1, (d - .14) * 1.8) * ALPHA.v * .01;
      double r = .00098 * FLAKE.v * f.s;
      int col = WorldFx.alpha(0xe4efff, a);
      if(Seasons.rain()){g.line(x,y,z,x-f.dx,y+.23,z-f.dz,.007, WorldFx.alpha(0xa1c8f5,a*.72)); if(SPLASH.on()&&y+g.cy-f.ground<.32)g.ring(x,f.ground+.025-g.cy,z,.1,.013,0,.55,0);continue;}
      if (d < 36 && DETAIL.v != 1 && (DETAIL.v == 0 || i % 2 == 0) && f.s > .7) {
        double ang = f.phase + t * SPIN.v * .00064 * (i % 2 == 0 ? 1 : -1);
        g.disc(x, y, z, r * .46, WorldFx.alpha(col, a * .17));
        for (int j = 0; j < 6; j++) {
          double u = cos(ang + j * PI / 3) * r, v = sin(ang + j * PI / 3) * r;
          g.stroke(x, y, z, 0, 0, u, v, r * .046, col);
          if (d < 19)
            for (int k = -1; k <= 1; k += 2)
              g.stroke(
                  x,
                  y,
                  z,
                  u * .55,
                  v * .55,
                  u * .75 - v * .21 * k,
                  v * .75 + u * .21 * k,
                  r * .038,
                  col);
        }
      } else {
        g.disc(x, y, z, r * .43, WorldFx.alpha(col, a * .24));
        g.disc(x, y, z, r * .23, col);
      }
    }
  }
}
