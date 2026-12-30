package ua.violet;

import net.minecraft.*;
import static ua.violet.Opt.*;
import static java.lang.Math.*;

final class Stats {
  static class_746 player;
  static double x,z,travel,hurt,cost;
  static float hp;
  static int totems,pearls,shortest,timer,head;
  static int[] pings=new int[60],fps=new int[60];
  static long attack;
  static class_1309 target;
  static int combo,id;
  static float initial,difference;
  static void attack(class_1309 t){
    long now=System.nanoTime();
    combo=now-attack<1300000000L&&t.method_5628()==id?combo+1:1;
    id=t.method_5628();attack=now;
    if(DMG.on()){target=t;initial=t.method_6032();difference=0;}
  }
  static boolean wet;
  static int spray;
  static void tick(class_310 c){
    var p=c.field_1724;
    if(player!=p){
      player=p;target=null;combo=0;velocity=0;travel=hurt=0;hp=0;timer=head=0;attack=0;wet=false;spray=0;
      java.util.Arrays.fill(pings,0);java.util.Arrays.fill(fps,0);
      if(p!=null){x=p.method_23317();z=p.method_23321();}
    }
    if(p==null)return;
    Sounds.tick(c);
    if(target!=null){
      if(!DMG.on()||target.method_5767()||!p.method_6057(target)||System.nanoTime()-attack>1200000000L)target=null;
      else difference=target.method_6032()-initial;
    }
    if(STATS.on()){
      double step=hypot(p.method_23317()-x,p.method_23321()-z);
      if(step<12)travel+=step;
      hurt+=max(0,hp-p.method_6032());
      hp=p.method_6032();x=p.method_23317();z=p.method_23321();
    }else{travel=hurt=hp=0;x=p.method_23317();z=p.method_23321();}
    if(WATER.on()&&!wet&&p.method_5799())spray=10;
    wet=p.method_5799();if(spray>0)spray--;
    if(timer++%4!=0)return;
    totems=pearls=0;shortest=101;
    if(TOTEMS.on()||PEARLS.on())for(int i=0;i<=36;i++){
      var s=i==36?p.method_6079():p.method_31548().method_5438(i);
      if(s.method_31574(class_1802.field_8288))totems+=s.method_7947();
      if(s.method_31574(class_1802.field_8634))pearls+=s.method_7947();
    }
    if(POTWARN.on())for(var e:p.method_6026())if(e.method_5592()&&!e.method_48559())shortest=min(shortest,e.method_5584());
    if(FPSLINE.on()||PINGLINE.on()){
      var net=c.method_1562();var e=net==null?null:net.method_2871(p.method_5667());
      pings[head]=e==null?0:e.method_2959();fps[head]=c.method_47599();head=(head+1)%60;
    }
  }
  static String fixed(double v,int n){
    int k=n==0?1:n==1?10:n==2?100:1000;
    long q=round(v*k),m=abs(q);
    return (q<0?"-":"")+m/k+(n==0?"":"."+Long.toString(k+m%k).substring(1));
  }
  static void position(class_310 c,double dt){
    var p=c.field_1724;
    if(p==null)return;
    if(COORD.on()&&PRECISE.on()){
      var v=p.method_30950(c.method_61966().method_60637(false));int n=DIGITS.v;
      Dash.coords=fixed(v.field_1352,n)+"  "+fixed(v.field_1351,n)+"  "+fixed(v.field_1350,n)
        +(COMPASS.on()?"  "+Dash.DIR[Math.round(p.method_36454()/45)&7]:"");
    }
    if(VELOCITY.on()){
      velocity=Ink.approach(velocity,(float)Dash.velocity,dt,15);
      Dash.motion=(SMART.on()&&velocity<.05?"":fixed(velocity,1)+" BPS")+(SESSION.on()?"  "+Hud.durationText((int)((System.currentTimeMillis()-Dash.joined)/50)):"");
    }
  }
  static float velocity;
  static int line(class_332 d,int y,String s,int color){
    int x=(d.method_51421()-Ink.width(s,8,false))/2;
    Ink.panel(d,x-5,y-3,d.method_51421()-2*x+10,14,Hud.opacity(PANEL));
    Ink.label(d,s,x,y,color);return y+16;
  }
  static void graph(class_332 d,int[] data,int y,int col,String name){
    int x=d.method_51421()-77;
    Ink.panel(d,x,y,70,30,170);Ink.label(d,name+" "+data[(head+59)%60],x+5,y+3,col);
    for(int i=0;i<60;i++){
      int v=min(13,data[(head+i)%60]/10);
      if(v>0)d.method_25294(x+i+5,y+27-v,x+i+6,y+27,col);
    }
  }
  static void draw(class_332 d,class_310 c){
    int w=d.method_51421(),h=d.method_51443(),cx=w/2,cy=h/2,a=Ink.ac(),y=7;
    double t=System.nanoTime()*1e-9;
    if(FLAIR.on()&&Seasons.rain()&&VioletVisuals.snowActive(c.field_1687)&&c.field_1687.method_8624(class_2902.class_2903.field_13197,c.field_1724.method_31477(),c.field_1724.method_31479())<=c.field_1724.method_23318()+1)
      for(int i=0;i<16;i++)Ink.dot(d,(i*73)%w,(int)((i*313+t*(7+i))%h),3+i%4,0x55b3ddff);
    if(TINTICE.on()&&Seasons.season()==1){
      d.method_25296(0,0,w,28,0x889adfff,0x009adfff);d.method_25296(0,h-28,w,h,0x009adfff,0x889adfff);
    }
    if(LOWHP.on()&&c.field_1724.method_6032()<=6){
      int red=((int)(75+40*sin(t*6))<<24)|0xff364e;
      d.method_25296(0,0,w,24,red,0x00ff364e);d.method_25296(0,h-24,w,h,0x00ff364e,red);
    }
    if(TOTEMS.on()||PEARLS.on())y=line(d,y,(TOTEMS.on()?"Тотемы "+totems:"")+(PEARLS.on()?"  Жемчуг "+pearls:""),a);
    if(COMBAT.on()&&CombatHud.combat>0)y=line(d,y,"Бой  "+fixed(CombatHud.combat/20.,1)+" с",a);
    if(POTWARN.on()&&shortest<=100)y=line(d,y,"Эффект  "+(shortest+19)/20+" с",0xffffb662);
    if(STATS.on())y=line(d,y,"Путь "+(int)travel+" м   Урон "+fixed(hurt,1),Ink.WHITE);
    if(COMBO.on()&&combo>0&&System.nanoTime()-attack<1300000000L)y=line(d,y,"Атаки × "+combo,a);
    if(DMG.on()&&target!=null&&difference!=0)line(d,cy-28-(int)((System.nanoTime()-attack)*1e-8),fixed(difference,1)+" HP",difference<0?0xffff8899:0xff84ffbc);
    if(MONITOR.on())line(d,y,"HUD  "+fixed(cost,2)+" мс",Ink.SOFT);
    if(FPSLINE.on())graph(d,fps,6,a,"FPS");
    if(PINGLINE.on())graph(d,pings,FPSLINE.on()?39:6,0xff76edc1,"MS");
    if(ARC.on()){
      float progress=c.field_1724.method_7261(0);
      if(progress<1)for(int i=0;i<32*progress;i++)Ink.dot(d,cx-1+(int)round(10*sin(i*PI/16)),cy-1-(int)round(10*cos(i*PI/16)),2,a);
    }
    if(MARK.on()&&System.nanoTime()-attack<180000000L)
      for(int i=0;i<4;i++)for(int j=5;j<9;j++)d.method_25294(cx+((i&1)==0?j:-j),cy+((i&2)==0?j:-j),cx+((i&1)==0?j:-j)+1,cy+((i&2)==0?j:-j)+1,a);
  }
}
