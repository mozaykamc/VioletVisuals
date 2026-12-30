package ua.violet;

import static java.lang.Math.*;
import static ua.violet.Opt.*;

public final class Atmos {
  static final long start = System.nanoTime();

  public static double hour() {
    return (HOUR.v + (CYCLE.on() ? (System.nanoTime() - start) * 1e-9 * 24 / (DAYMIN.v * 60) : 0))
        % 24;
  }

  static double wrap(double p) {
    return p - 16 * floor((p + 8) / 16);
  }

  static void draw(WorldFx g, double tick) {
    int kind=AMB.on()?AMB.v:BLOOM.on()?switch(Seasons.season()){case 2,4->2;case 3->1;default->0;}:0; if (kind==0 || !VioletVisuals.overworldSky(g.world)) return;
    double t = tick * DRIFT.v * .0005;
    int count = min(AMOUNT.v, Seasons.slow() || QUALITY.v == 0 ? 40 : QUALITY.v == 1 ? 125 : 280);
    for (int i = 0; i < count; i++) {
      double phase = i * 2.39996, sw = t + phase;
      double x = wrap(i * 39.987 + sin(sw) * .62 - g.cx),
          z = wrap(i * 17.325 + cos(sw * .87) * .47 - g.cz);
      double y = wrap(i * 23.198 + (kind == 2 || kind == 4 ? -t * 1.7 : sin(sw) * .35) - g.cy);
      double ds = x * x + y * y + z * z;
      if (ds > 60 || ds < .32 || x * g.fx + y * g.fy + z * g.fz < .15) continue;
      double a = (1 - ds / 60) * (.63 + .32 * sin(sw * 1.5));
      int c =
          WorldFx.alpha(
              kind == 1 ? 0xffe698 : kind == 2 ? (Seasons.season()==2?0xffbada:0xffad62) : kind == 4 ? 0xeeefff : tint(i * .1),
              a);
      if (kind == 1) {
        g.disc(x, y, z, .105, WorldFx.alpha(c, a * .12));
        g.disc(x, y, z, .035, c);
      } else if (kind == 2) {
        double u = .1 * cos(sw), v = .09 * sin(sw);
        g.stroke(x, y, z, -u, -v, u, v, .036, c);
        g.stroke(x, y, z, 0, 0, u * 1.5, v * 1.5, .008, c);
      } else {
        int n = kind == 4 ? 3 : 2;
        for (int j = 0; j < n; j++) {
          double k = j * PI / n + sw * .25, u = .084 * cos(k), v = .084 * sin(k);
          g.stroke(x, y, z, -u, -v, u, v, .008, c);
        }
        g.disc(x, y, z, .035, c);
      }
    }
  }
}
