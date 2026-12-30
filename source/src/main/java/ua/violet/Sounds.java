package ua.violet;

import static ua.violet.Opt.*;
import net.minecraft.*;

final class Sounds {
  static void play(class_310 c,class_3414 event,float pitch,float gain){
    c.method_1483().method_4873(class_1109.method_4757(event,pitch,gain*NATUREVOL.v*.01f));
  }
  static void tick(class_310 c){
    if(!NATUREVOL.on()||!(DROPS.on()||STEPSFX.on()||BIRDS.on()||WINDNOISE.on()||ECHO.on()||BUBBLE.on()))return;
    var p=c.field_1724;
    var w=c.field_1687;
    if(w==null||c.method_1493())return;
    int t=p.field_6012;
    if(p.method_5869()){
      if(BUBBLE.on()&&t%55==0)play(c,class_3417.field_15161,.8f,.65f);
      return;
    }
    boolean sky=w.method_8311(p.method_24515());
    if((STEPSFX.on()||ECHO.on())&&p.method_24828()&&Dash.velocity>1&&t%8==0){
      var sound=w.method_8320(p.method_24515().method_10074()).method_26231().method_10594();
      if(STEPSFX.on())play(c,sound,.96f,.85f);
      if(ECHO.on()&&!sky&&p.method_23318()<55)play(c,sound,.62f,.4f);
    }
    if(!VioletVisuals.overworldSky(w))return;
    if(DROPS.on()&&(Seasons.rain()||w.method_8419())&&t%22==0)play(c,sky?class_3417.field_14946:class_3417.field_15020,1,.75f);
    if(BIRDS.on()&&w.method_8530()&&sky&&t%315==0)play(c,class_3417.field_15132,1.35f,.42f);
    if(WINDNOISE.on()&&sky&&t%95==0)play(c,class_3417.field_15020,.5f,.32f);
  }
}
