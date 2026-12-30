package ua.violet;

import java.util.Properties;
import static ua.violet.Opt.*;

/** Identical classes in both builds. The marker selects only the config folder and first-run defaults. */
public final class Edition {
  public static final boolean PERSONAL=Edition.class.getResource("/violet-personal.flag")!=null;
  public static final String DIR=PERSONAL?"violet-1-personal/":"violet-1-review/";

  static void firstRun(){
    Opt.load(new Properties());
    if(!PERSONAL)return;
    for(Opt o:new Opt[]{MENU,PLACEMENT,PANELS,INFO,CLOCK,COORD,VELOCITY,PRECISE,SMART,
        COMPASS,FROST,ARMOR,EFFECTS,CD,BAR,AIM,TABLE,BARS,INV,NOTIFY,CARD,GUIDES,
        SKY,FOG,WEATHER,ADAPT,AFK,FRIENDS,THEMEUI,MARK,COMBAT,PEARLS,TOTEMS})o.v=1;
    PET.v=5;PETSIZE.v=91;SEASON.v=1;HOUR.v=18;STARS.v=83;FOGMIX.v=24;
    COUNT.v=115;FLAKE.v=90;FALL.v=80;WIND.v=12;ALPHA.v=62;DIGITS.v=2;
    QUALITY.v=1;SMOOTH.v=82;SCALE.v=75;PANEL.v=65;OP.v=65;COP.v=60;
    AOP.v=0;EOP.v=0;IOP.v=0;DUR.v=2;EMODE.v=1;STYLEBAR.v=1;
    R.v=138;G.v=190;B.v=255;R2.v=189;G2.v=145;B2.v=255;
    VX.v=972;VY.v=440;TY.v=510;EY.v=184;AY.v=790;AX.v=985;
    PX6.v=12;PY6.v=114;PX10.v=610;PY10.v=640;
    Opt.sync();
  }
}
