package ua.violet;
import static java.lang.Math.*;
import static ua.violet.Opt.*;
import net.minecraft.*;
import java.util.*;

final class Nature {
  record Mark(double x,double y,double z,double a,int created){}
  static final Deque<Mark> prints=new ArrayDeque<>();
  static class_746 owner;
  static void tick(class_746 p,int t){
    if(owner!=p||!TRACKS.on()){prints.clear();owner=p;}
    if(!TRACKS.on())return;
    while(!prints.isEmpty()&&prints.peekFirst().created+65<t)prints.removeFirst();
    if(t%4==0&&p.method_24828()&&Dash.velocity>.8){
      double a=toRadians(p.method_36454()),r=t%8==0?.115:-.115;
      prints.add(new Mark(p.method_23317()+cos(a)*r,p.method_23318()+.017,p.method_23321()+sin(a)*r,a,t));
    }
  }
  static void draw(WorldFx g,class_746 p,float dt,double t,boolean third){
    if(!VioletVisuals.overworldSky(g.world))return;
    if(TRACKS.on())for(var m:prints){
      double x=m.x-g.cx,y=m.y-g.cy,z=m.z-g.cz;
      g.line(x,y,z,x-.2*sin(m.a),y,z+.2*cos(m.a),.052,WorldFx.alpha(0x6580ac,.62*(1-(t-m.created)/65)));
    }
    if(BREATH.on()&&third&&Seasons.season()==1&&!p.method_5767()){
      var v=p.method_30950(dt);double a=toRadians(p.method_36454());
      for(int j=0;j<5;j++){
        double k=((t+j*1.5)%48)/20;
        if(k<1)g.disc(v.field_1352-g.cx-(.31+.43*k)*sin(a),v.field_1351-g.cy+p.method_17682()-.24+.22*k,v.field_1350-g.cz+(.31+.43*k)*cos(a),.045+.09*k,WorldFx.alpha(0xecffff,.44*(1-k)));
      }
    }
    if(!(AURORA.on()||METEOR.on()))return;
    double h=SKY.on()?Atmos.hour():floorMod(g.world.method_8532(),24000)/1000.+6;
    if(h>=6&&h<18.5)return;
    if(AURORA.on())for(int i=0;i<64;i++){
      double x=i-32,y=15+sin(i*.21+t*.013)*3,z=-34+sin(i*.13)*6;
      int color=Opt.mix(0x53ffbe,0x8664f5,.5+.5*sin(t*.017+i*.15));
      double b=y+6+sin(i*.43+t*.04)*3;
      g.vertex(x,y,z,WorldFx.alpha(color,.24));g.vertex(x+1.06,y,z,WorldFx.alpha(color,.24));
      g.vertex(x+1.06,b,z,WorldFx.alpha(color,0));g.vertex(x,b,z,WorldFx.alpha(color,0));
    }
    if(METEOR.on())for(int i=0;i<5;i++){
      double f=(t+i*59)%250/35;
      if(f>1)continue;
      double a=i*2.4+floor((t+i*59)/250),x=26*cos(a)+f*11,y=22-11*f,z=26*sin(a);
      g.line(x,y,z,x-2,y+2,z,.031,WorldFx.alpha(0xd8efff,sin(PI*f)));
    }
  }
}
