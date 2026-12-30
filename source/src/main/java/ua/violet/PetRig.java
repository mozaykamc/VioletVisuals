package ua.violet;

import static java.lang.Math.*;

/** Local axes: +Z nose, +Y up. Each segment rotates around a shoulder or tail hinge. */
final class PetRig {
  interface Sink { void point(double x,double y,double z,int color); }
  private static final int[][] QUADS = {
    {0,4,6,2},{1,3,7,5},{0,1,5,4},{2,6,7,3},{0,2,3,1},{4,5,7,6}
  };
  private static final double[] LIGHT={.73,.86,.54,1,.65,.94};
  private final double[] x=new double[8],y=new double[8],z=new double[8];
  private double c,s,t,scale,ox,oy,oz;
  private Sink out;
  private int accent;
  private static final int INK=0x15203a, ICE=0xf6fdff, GOLD=0xffce67;
  void draw(Sink sink,int kind,double time,double yaw,double size,double px,double py,double pz,int tone){
    out=sink;t=time;c=cos(yaw);s=sin(yaw);scale=size;ox=px;oy=py;oz=pz;accent=tone&0xffffff;
    switch(kind){
      case 1->bot();
      case 2->ghost();
      case 3->whale();
      case 4->angel();
      case 5->dragon();
    }
    out=null;
  }
  private void box(int rgb,double a,double b,double d,double w,double h,double l){
    joint(rgb,a,b,d,0,0,0,w,h,l,0,0);
  }
  private void joint(int rgb,double a,double b,double d,double dx,double dy,double dz,
                     double w,double h,double l,double roll,double pitch){
    double cr=cos(roll),sr=sin(roll),cp=cos(pitch),sp=sin(pitch);
    for(int i=0;i<8;i++){
      double u=dx+((i&1)-.5)*w,v=dy+(((i>>1)&1)-.5)*h,q=dz+((i>>2)-.5)*l;
      double X=a+cr*u-sr*v,Y=sr*u+cr*v,Z=d+q*cp+Y*sp;
      x[i]=ox+scale*(X*c+Z*s);
      y[i]=oy+scale*(b+Y*cp-q*sp);
      z[i]=oz+scale*(Z*c-X*s);
    }
    for(int f=0;f<6;f++){
      int[] face=QUADS[f];int i=face[0],j=face[1],k=face[3];
      double u=x[j]-x[i],v=y[j]-y[i],wz=z[j]-z[i],p=x[k]-x[i],q=y[k]-y[i],r=z[k]-z[i];
      if((v*r-wz*q)*x[i]+(wz*p-u*r)*y[i]+(u*q-v*p)*z[i]>=0)continue;
      int col=shade(rgb,LIGHT[f]);
      for(int index:face)out.point(x[index],y[index],z[index],col);
    }
  }
  private static int shade(int rgb,double f){
    return 0xff000000|((int)((rgb>>16&255)*f)<<16)|((int)((rgb>>8&255)*f)<<8)|(int)((rgb&255)*f);
  }
  private void eyes(double w,double h,double depth,int color){
    boolean blink=t%87>84;
    for(int side=-1;side<=1;side+=2){
      box(color,side*w,h,depth,1.27,blink?.29:1.9,.34);
      if(!blink)box(ICE,side*w-.26,h+.51,depth+.19,.52,.54,.16);
    }
  }
  private void bot(){
    box(0x374563,0,0,0,9,7,6);
    box(0xcbddef,0,.4,0,8.6,7.3,6.4);
    box(INK,0,.2,3.26,8,4.7,.5);
    eyes(2,.3,3.65,0x44f9ec);
    box(INK,0,4.8,0,.52,2,.6);
    box(accent,0,5.9,0,1.65,1.6,1.65);
    for(int side=-1;side<=1;side+=2){
      box(accent,side*4.78,.1,0,1.2,3.3,3.8);
      box(INK,side*2.7,-3.7,0,2,1.1,2);
      box(0x76f6ff,side*2.7,-4.5,0,1,.9+.45*sin(t*.85),1);
    }
  }
  private void ghost(){
    box(0xd6f4ff,0,0,0,8,7,7);
    box(ICE,0,3.9,0,6,1.1,5);
    eyes(1.9,.9,3.55,0x323556);
    box(0x623f83,0,-.65,3.58,1,.86,.2);
    for(int i=-2;i<=2;i++)box(0xabdcff,i*1.58,-3.8+.5*sin(t*.17+i),0,1.58,2,6.7);
    for(int side=-1;side<=1;side+=2){
      box(0xff9cc0,side*3,-.44,3.58,1,.54,.24);
      joint(ICE,side*3.8,0,0,side*1,0,.7,2.2,1.7,2.2,side*.5*sin(t*.12),0);
    }
  }
  private void whale(){
    int sea=0x437ecb;
    box(sea,0,.2,0,9,6.5,12);
    box(0x79b8ee,0,3.65,-.4,7,1,9);
    box(0xe1f5ff,0,-2.48,.35,8.7,2.1,11.7);
    box(INK,0,-1.5,6.18,6.8,.35,.25);
    eyes(3.12,.02,6.04,INK);
    double k=.26+.34*sin(t*.16);
    joint(sea,0,0,-5,0,0,-2,5,3,5,0,k);
    for(int side=-1;side<=1;side+=2){
      joint(0x64a7ed,0,0,-5,side*2.54,0,-5.4,5.15,1.1,3.5,side*.14,k);
      joint(0x2b65aa,side*4,-.6,1,side*1.8,0,0,4,1,3,side*(-.4+.28*sin(t*.17)),0);
      box(0xbcecff,side*4.5,1.5,2, .22,1,1);
      box(0xbcecff,side*4.5,1,-.5,.22,.65,.65);
    }
    for(int i=0;i<4;i++){
      double v=(t*.037+i*.25)%1;
      box(0x9beeff,sin(i*4)*v*3,4+12*v*(1-v),1-v,.59,.75,.59);
    }
  }
  private void angel(){
    box(ICE,0,-2.5,0,4,5,3);
    box(0xc1daff,0,-4.9,0,5,1.2,4);
    box(GOLD,0,-1.6,1.5,1.1,1.6,.48);
    box(0xffd3b3,0,2,0,6.4,5.5,5.7);
    box(0xf4b659,0,4.7,-.15,7,1.5,6.6);
    eyes(1.6,1.67,2.89,0x295389);
    for(int side=-1;side<=1;side+=2){
      box(GOLD,side*3.22,2.6,0,.8,3.6,6);
      box(GOLD,side*2.9,6.9,0,.54,.5,5.4);
      box(GOLD,0,6.9,side*2.5,5.6,.5,.54);
      box(ICE,side*2.7,-1.9,0,1.4,3,1.5);
      for(int i=0;i<5;i++){
        double len=6-i*.69;
        joint(i%2==0?ICE:0xc4e8ff,side*2.15,-.2,-1.5-i*.17,side*len*.5,-i*.8,0,len,1.35,1,side*(.31+.34*sin(t*.23)),0);
      }
    }
  }
  private void dragon(){
    int skin=0x564496,belly=0xba9ff7;
    box(skin,0,-1,-.5,6,5.5,8);
    box(belly,0,-2.1,1,4.2,3.4,5.5);
    box(0x7962c1,0,2,3.7,8,6,6);
    box(0x907cda,0,.6,7,5.2,2.3,2.8);
    box(belly,0,-.62,7,5,.55,2.7);
    eyes(2.6,2.35,6.75,0x182442);
    for(int j=0;j<3;j++)box(accent,0,2,-j*1.8,1,1.7,1.1);
    double flap=.34+.52*sin(t*.24);
    for(int side=-1;side<=1;side+=2){
      box(INK,side*1.47,1.45,8.4,.66,.46,.2);
      joint(GOLD,side*2.7,4.5,2,0,1.4,0,1.2,3,1.2,-side*.27,-.47);
      box(0xac87ff,side*4.18,2.7,2.3,1.2,1.7,2);
      for(int leg=-1;leg<=1;leg+=2){
        double y=-4.12+.38*sin(.19*t+leg*side);
        box(skin,side*2.1,y,leg*2.3-.4,1.7,2.4,2);
        box(GOLD,side*2.1,y-.78,leg*2.3+.63,1.5,.6,.45);
      }
      for(int j=0;j<6;j++){
        double len=8.7-j*.72+(j%2==0?.6:0);
        joint(j==0?skin:accent,side*2.45,.52,1,side*len*.5,0,-j*1.24,len,j==0?.95:.48,1.24,side*flap,-.86);
      }
      for(int j=1;j<=3;j++)
        joint(skin,side*2.45,.52,1,side*(j*1.67),0,-3.25, .38,.58,5.2,side*flap,-.86);
    }
    for(int i=0;i<7;i++){
      double r=2.7-i*.29;
      box(i==6?GOLD:skin,.34*i*sin(t*.12-i*.43),-.9+i*.23,-4.4-i*1.24,r,r,1.65);
    }
  }
}
