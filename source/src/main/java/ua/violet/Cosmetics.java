package ua.violet;

import net.minecraft.*;
import static java.lang.Math.*;
import static ua.violet.Opt.*;

final class Cosmetics {
  static void cube(WorldFx g,double x,double y,double z,double r,double t,int col){
    for(int i=0;i<4;i++){
      double a=t+i*PI/2,u=x+r*cos(a),v=z+r*sin(a),q=x-r*sin(a),p=z+r*cos(a);
      g.line(u,y-r,v,u,y+r,v,.007,col);
      g.line(u,y-r,v,q,y-r,p,.007,col);
      g.line(u,y+r,v,q,y+r,p,.007,col);
      int c=WorldFx.alpha(col,.18);
      g.vertex(u,y-r,v,c);g.vertex(q,y-r,p,c);g.vertex(q,y+r,p,c);g.vertex(u,y+r,v,c);
    }
  }
  static void draw(WorldFx g,class_746 p,class_243 cam,float dt,double t,boolean third){
    if(p.method_5767()||!(WINGS.on()||HALO.on()||CROWN.on()||CRYSTAL.on()||PET.on()||STEPS.on()||WATER.on()))return;
    var v=p.method_30950(dt).method_1020(cam);
    double x=v.field_1352,y=v.field_1351,z=v.field_1350,h=y+p.method_17682(),a=toRadians(p.method_36454()),u=cos(a),w=sin(a);
    int color=tint(.1);
    if(third&&HALO.on())g.ring(x,h+.22+.03*sin(t*.1),z,.31,.025,t*.04,1,0);
    if(third&&CROWN.on()){
      g.ring(x,h,z,.34,.045,0,1,0);
      for(int i=0;i<8;i++){
        double b=i*PI/4;
        g.line(x+.31*cos(b),h,z+.31*sin(b),x+.36*cos(b),h+.17,z+.36*sin(b),.028,tint(i*.125));
      }
    }
    if(third&&WINGS.on())for(int side=-1;side<=1;side+=2)for(int i=0;i<10;i++){
      double k=i*.1,r=side*(1.12-.45*k),back=.38+.31*sin(t*.18+k);
      g.line(x+w*.2,h-.52-k*.48,z-u*.2,x+u*r+w*back,h+.16-k*1.38,z+w*r-u*back,.04,WorldFx.alpha(tint(k),.8));
    }
    if(CRYSTAL.on())for(int i=0;i<6;i++){
      double b=i*PI/3+t*.033;
      cube(g,x+cos(b),y+.24+sin(2*b)*.09,z+sin(b),.064,b,color);
    }
    if(STEPS.on()&&p.method_24828()&&Dash.velocity>1)for(int i=0;i<6;i++){
      double k=(t*.08+i*.17)%1;
      g.disc(x+w*k+.17*cos(i*4),y+.21*k,z-u*k+.17*sin(i*4),.035,WorldFx.alpha(0xdec6a3,1-k));
    }
    if(WATER.on()&&Stats.spray>0){
      double k=1-(Stats.spray-dt)*.1;
      for(int i=0;i<14;i++)g.disc(x+k*cos(i*2.4),y+.16+1.7*k*(1-k),z+k*sin(i*2.4),.045,0xb895daff);
    }
    if(!PET.on()){lastTick=-1;return;}
    // Follow in world coordinates. The rig never changes player motion or targeting.
    double side=(PETSIDE.on()?1:-1)*PETSPACE.v*.01;
    double tx=x+cam.field_1352+u*side+w*.62,tz=z+cam.field_1350+w*side-u*.62;
    double ty=y+cam.field_1351+PETHEIGHT.v*.01;
    double elapsed=t-lastTick;
    double weight=lastTick<0||elapsed<0||elapsed>5||abs(tx-px)+abs(tz-pz)>4?1:1-exp(-elapsed*.52);
    px+=(tx-px)*weight;py+=(ty-py)*weight;pz+=(tz-pz)*weight;lastTick=t;
    double time=t*PETPACE.v*.01;
    double rx=px-cam.field_1352,ry=py-cam.field_1351+.083*sin(time*.115),rz=pz-cam.field_1350;
    if(rx*rx+ry*ry+rz*rz<.58||rx*g.fx+ry*g.fy+rz*g.fz<.18)return;
    double yaw=atan2(-rx,-rz)+.44+.22*sin(time*.065);
    double size=(PET.v==5?.036:PET.v==3?.043:.048)*PETSIZE.v*.01;
    rig.draw(points,PET.v,time,yaw,size,rx,ry,rz,color);
  }
  static double lastTick=-1,px,py,pz;
  static final PetRig rig=new PetRig();
  static final PetRig.Sink points=WorldFx.g::vertex;
}
