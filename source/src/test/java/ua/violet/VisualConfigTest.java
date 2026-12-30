package ua.violet;

import java.util.Properties;

public final class VisualConfigTest {
  private static int passed = 0;

  private static void check(boolean ok, String what) {
    if (!ok) throw new AssertionError(what);
    passed++;
  }

  public static void main(String[] args) {
    for(int[] shape:new int[][]{{320,240},{1920,1080},{2560,1080},{1280,1024}}){
      int[] crop=Seasons.crop(shape[0],shape[1]);
      check(crop[0]<=1672&&crop[1]<=941&&Math.abs(crop[0]/ (double)crop[1]-shape[0]/ (double)shape[1])<.003,"cover crop");
    }
    Opt.load(new Properties());
    for(Opt option:Opt.values()){
      if(option.page>=0&&option.min==0&&option.max==1&&option.modes.length==0)
        check(!option.on(),"toggle must start off: "+option.name());
      if(option.modes.length>0&&option.modes[0].equals("Выкл"))
        check(!option.on(),"module must start off: "+option.name());
    }
    check(!ua.nameprotect.NameProtect.enabled(),"privacy off");
    check(Stats.fixed(-.046,2).equals("-0.05")&&Stats.fixed(2.0051,2).equals("2.01"),"signed decimals");
    check(Stats.fixed(0,3).equals("0.000")&&Stats.fixed(9.9999,2).equals("10.00"),"rounding");
    check(Seasons.month(12)==1&&Seasons.month(1)==1&&Seasons.month(3)==2&&Seasons.month(6)==3&&Seasons.month(11)==4,"calendar");
    check(!Seasons.snow()&&!Seasons.rain(),"no initial rain");
    Opt.SEASON.v=4;Opt.WEATHER.v=1;
    check(Seasons.rain()&&!Seasons.snow(),"autumn");
    Opt.SEASON.v=1;check(!Seasons.rain()&&Seasons.snow(),"winter");
    check(Social.normalize("§eIn§bFiNiTy").equals("infinity"),"item formatting");
    check(!Social.command("hello")&&!Social.command(".friendship")&&!Social.command("/msg test"),"ordinary chat");
    check(!Social.valid("a b")&&!Social.valid("x".repeat(17))&&Social.valid("A_b123"),"nickname format");
    Social.friends.add("Fox");
    check(Social.containsFriend("[VIP] fOx!")&&!Social.containsFriend("RedFox"),"nickname boundary");
    var style=net.minecraft.class_2583.field_24360.method_36139(0xff0000);
    var raw=net.minecraft.class_5481.method_30742(net.minecraft.class_5481.method_30747("§ F",style),net.minecraft.class_5481.method_30747("ox!",style));
    check(Social.color(raw)==raw,"friend opt-out");
    Opt.FRIENDS.v=1;
    StringBuilder marks=new StringBuilder();
    Social.color(raw).accept((i,st,cp)->{marks.append(st.method_10973().method_27716()==0x5bf595?"G":"-");return true;});
    check(marks.toString().equals("--GGG-"),"split colored nickname");
    Social.friends.clear();
    Opt.load(new Properties());
    float low = 0, high = 0;
    for (int i = 0; i < 15; i++) low = Ink.approach(low, 1, 1.0 / 30, 6);
    for (int i = 0; i < 72; i++) high = Ink.approach(high, 1, 1.0 / 144, 6);
    check(Math.abs(low - high) < 0.00001 && low > 0.94 && low < 0.96, "time based easing");
    Properties legacy = new Properties();
    legacy.setProperty("QUALITY", "1");
    legacy.setProperty("AOP", "0");
    Opt.load(legacy);
    check(Opt.OP.v == 72 && Opt.FROST.on(), "migration");
    Opt.OP.v = 0;
    Opt.store(legacy);
    Opt.load(legacy);
    check(Opt.OP.v == 0, "retain transparent HUD");
    Opt.load(new Properties());
    try {
      var tmp = java.nio.file.Files.createTempFile("violet-profile", ".properties");
      Opt.ZOOM10.v = 120;
      Opt.QUALITY.v = 2;
      Profiles.save(tmp);
      Opt.QUALITY.v = 0;
      Opt.ZOOM10.v = 60;
      Profiles.load(tmp);
      check(Opt.QUALITY.v == 2 && Opt.ZOOM10.v == 120, "profile");
      check(Profiles.revert() && Opt.QUALITY.v == 0 && Opt.ZOOM10.v == 60, "undo");
      check(!Profiles.revert(), "single undo");
      java.nio.file.Files.delete(tmp);
      Opt.load(new Properties());
    } catch (Exception ex) {
      throw new AssertionError(ex);
    }
    check(Atmos.wrap(19) == 3 && Atmos.wrap(-19) == -3, "particle wrap");
    var c = new VioletVisuals.Config();
    check(
        !CombatHud.show(0, 100)
            && !CombatHud.show(1, 0)
            && CombatHud.show(1, 1)
            && CombatHud.show(2, 0),
        "combat visibility");
    check(
        CombatHud.timer(69).equals("3.5 с") && CombatHud.timer(1200).equals("1:00"), "table timer");
    var old = new Properties();
    old.setProperty("OP", "62");
    old.setProperty("AX", "721");
    old.setProperty("SNOW", "0");
    Opt.load(old);
    check(
        Opt.AX.v == 721
            && !Opt.SNOW.on()
            && Hud.opacity(Opt.OP) == 0
            && Hud.opacity(Opt.AOP) == 0
            && Hud.opacity(Opt.EOP) == 0,
        "2.0 migration");
    Opt.AOP.v = 57;
    Opt.EOP.v = 0;
    check(Hud.opacity(Opt.AOP) == 145 && Hud.opacity(Opt.EOP) == 0, "independent opacity");
    Opt.load(new Properties());
    check(!c.night && !c.snowfall && !c.hotbar && !c.crosshair, "defaults");
    for (int i = 0; i < 3; i++) {
      c.snowDensity = i;
      check(c.snowRadius() >= 1 && c.snowRadius() <= 8, "bounded radius");
      check(c.snowAlpha() > 0 && c.snowAlpha() <= 1, "bounded alpha");
      c.crosshairSize = i;
      check(c.crossSize() >= 3 && c.crossSize() <= 7, "bounded crosshair");
    }
    Properties p = new Properties();
    p.setProperty("number", "999");
    check(VioletVisuals.integer(p, "number", 1, 2) == 2, "high clamp");
    p.setProperty("number", "-1");
    check(VioletVisuals.integer(p, "number", 1, 2) == 0, "low clamp");
    p.setProperty("number", "garbage");
    check(VioletVisuals.integer(p, "number", 1, 2) == 1, "malformed fallback");
    check(VioletVisuals.bool(p, "missing", true), "boolean fallback");
    check(Hud.durationText(1201).equals("1:01"), "effect duration");
    check(Hud.durationText(0).equals("0:00"), "expired effect");
    check(Hud.cooldownText(80).equals("4"), "cooldown seconds");
    check(Hud.cooldownText(10).equals("0.5"), "subsecond");
    check(Hud.cooldownText(0).isEmpty(), "no cooldown");
    check(HotbarArt.pixel(1, 1, 24, 23, 1) == 0xFFFFFFFF, "selection rim");
    check(HotbarArt.pixel(0, 0, 24, 23, 1) == 0, "transparent selection corner");
    check((HotbarArt.pixel(3, 3, 182, 22, 0) >>> 24) > 0, "hotbar fill");
    Properties settings = new Properties();
    Opt.X.v = -33;
    Opt.COUNT.v = 412;
    Opt.BX.v = 212;
    Opt.WIND.v = -80;
    Opt.store(settings);
    Opt.load(new Properties());
    Opt.load(settings);
    check(Opt.X.v == -33 && Opt.WIND.v == -80, "signed values");
    check(Opt.COUNT.v == 412 && Opt.BX.v == 212, "HUD and snow roundtrip");
    settings.setProperty("COUNT", "20000");
    Opt.load(settings);
    check(Opt.COUNT.v == 900, "particle cap");
    settings.setProperty("COUNT", "abc");
    Opt.load(settings);
    check(Opt.COUNT.v == 320, "bad particle count");
    Opt.SNOW.v=1;
    WorldFx g = new WorldFx();
    int[] vertices = {0};
    g.buf =
        (net.minecraft.class_4588)
            java.lang.reflect.Proxy.newProxyInstance(
                VisualConfigTest.class.getClassLoader(),
                new Class[] {net.minecraft.class_4588.class},
                (obj, m, a) -> {
                  if (m.getName().equals("method_22912")) {
                    vertices[0]++;
                    for (Object value : a)
                      if (!Float.isFinite((float) value)) throw new AssertionError("bad vertex");
                  }
                  return obj;
                });
    g.right.set(1, 0, 0);
    g.up.set(0, 1, 0);
    g.fz = -1;
    var f = new Snow.Flake();
    f.z = -3;
    f.y = 1;
    f.ground = 0;
    f.age = 10;
    f.s = 1;
    g.snow.pool[0] = f;
    g.snow.count = 1;
    g.snow.draw(g, .5f, 1);
    check(vertices[0] == 76, "six arms and 12 branches");
    f.ground = 2;
    vertices[0] = 0;
    g.snow.draw(g, .5f, 1);
    check(vertices[0] == 0, "below roof");
    f.ground = 0;
    f.z = -8;
    g.snow.draw(g, .5f, 1);
    check(vertices[0] == 8, "distant snow");
    f.z = 3;
    vertices[0] = 0;
    g.snow.draw(g, .5f, 1);
    check(vertices[0] == 0, "behind camera");
    System.out.println("Passed " + passed + " visual configuration/formatting/art checks.");
  }
}
