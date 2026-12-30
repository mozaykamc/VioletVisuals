package ua.violet;

import static ua.violet.Opt.*;
import static java.lang.Math.*;
import net.minecraft.*;

public final class Seasons {
  static int calendar;
  static volatile int previous;
  static long next;
  public static int season(){return !SEASON.on()?0:SEASON.v==5?calendar:SEASON.v;}
  static int month(int m){return 1+(m%12)/3;}
  static void tick(class_310 c){
    if(SEASON.v==5 && System.currentTimeMillis()>=next){
      calendar=month(java.time.LocalDate.now().getMonthValue());
      next=System.currentTimeMillis()+60000;
    }
    int desired=TINT.on()?season():0;
    if(previous!=desired && c.field_1755==null){
      previous=desired;
      if(c.field_1687!=null)c.field_1769.method_3279();
    }
  }
  static int accent(){
    return switch(season()){case 1->0xff9adfff;case 2->0xffffb9dc;case 3->0xff64f4cd;case 4->0xffffb558;default->Opt.tint(.08);};
  }
  public static int shade(int rgb,int x,int z,boolean grass){
    int target=switch(previous){
      case 1->0xd1e8f3;
      case 2->grass?0x9ed756:0xb0df7a;
      case 3->grass?0x5fbb43:0x36a747;
      case 4->grass?0xcca052:(((x>>3)*31+(z>>3)*17)&3)==0?0xd85328:0xffbd30;
      default->-1;
    };
    if(target<0)return rgb;
    int out=rgb&0xff000000;
    for(int i=0;i<=16;i+=8)out|=((((rgb>>i)&255)+3*((target>>i)&255))/4)<<i;
    return out;
  }
  static boolean rain(){return WEATHER.on()&&(WEATHER.v==2||WEATHER.v==1&&(season()==4||season()==2));}
  static boolean snow(){return SNOW.on()||WEATHER.on()&&(WEATHER.v==3||WEATHER.v==1&&season()==1);}
  static boolean slow(){return ADAPT.on() && class_310.method_1551().method_47599()<45;}
  static final class_2960 BACKGROUND=class_2960.method_60655("violetvisuals","background.png");
  public static int offset(int w){return PLACEMENT.v==2?146-w/2:0;}
  public static void glass(class_332 d){
    int w=d.method_51421(),h=d.method_51443(),x=w/2+offset(w)-135,y=h/4+39;
    if(PLACEMENT.v==3)return;
    Ink.shadow(d,x,y,270,121,0x9c040c1b);Ink.box(d,x,y,270,121,10,0xac10192f);
    Ink.box(d,x+85,y+1,100,2,1,Ink.ac());
  }
  public static void trim(class_437 s,class_332 d){
    String title=s instanceof class_433?"Пауза":s instanceof class_418?"Итог":s instanceof class_500?"Серверы":s instanceof class_412?"Подключение":s instanceof class_3928?"Загрузка":"";
    if(title.isEmpty())return;
    Ink.box(d,5,5,Ink.width(title,8,true)+28,18,5,0xc510172a);Dash.logo(d,8,7,14);Ink.head(d,title,25,10,Ink.ac());
    d.method_25294(0,0,d.method_51421(),1,Ink.ac());
  }
  private static final class_2960 ALPINE=class_2960.method_60655("violetvisuals","alpine.png");

  public static void button(class_332 d,class_339 b,float hover){
    int x=b.method_46426(),y=b.method_46427(),w=b.method_25368(),h=b.method_25364();
    int rgb=Opt.mix(0x101a30,0x384f74,hover);
    int edge=Opt.mix(0x536589,Ink.ac(),hover);
    Ink.box(d,x,y,w,h,5,(edge&0xffffff)|0xa0000000);
    Ink.box(d,x+1,y+1,w-2,h-2,4,b.field_22763?rgb:0xff232737);
    int span=Math.round((w-14)*hover);
    if(span>0)Ink.box(d,x+(w-span)/2,y+h-2,span,2,1,Ink.ac());
  }

  static int[] crop(int w,int h){
    double k=min(1672.0/w,941.0/h);
    return new int[]{max(1,(int)round(k*w)),max(1,(int)round(k*h))};
  }

  public static void menu(class_332 d){
    int w=d.method_51421(),h=d.method_51443();
    var client=class_310.method_1551();
    if(IMAGE.on()&&client.method_1478().method_14486(BACKGROUND).isPresent()){
      d.method_25293(class_10799.field_56883,BACKGROUND,0,0,0,0,w,h,1,1,1,1,-1);
    }else{
      int[] region=crop(w,h);
      d.method_25293(class_10799.field_56883,ALPINE,0,0,(1672-region[0])*.5f,
          (941-region[1])*.5f,w,h,region[0],region[1],1672,941,-1);
    }
    d.method_25296(0,0,w,h/3,0x50050d21,0x00050d21);
    d.method_25296(0,2*h/3,w,h,0x00050d21,0x92050d21);
    if(client.field_1755 instanceof class_442){
      Ink.box(d,7,6,111,23,6,0xc40c1427);
      Dash.logo(d,10,9,17);
      Ink.head(d,"Violet Visuals",31,13,Ink.WHITE);
      Ink.label(d,"1.0",96,13,Ink.ac());
    }
  }
  static float zoom=1;
  static long last;
  public static float fov(float original){
    var c=class_310.method_1551();
    if(!ZOOM.on()||c.field_1755!=null||!c.method_1569()){zoom=1;return original;}
    long now=System.nanoTime();
    boolean down=org.lwjgl.glfw.GLFW.glfwGetKey(c.method_22683().method_4490(),67)==1;
    zoom=Ink.approach(zoom,down?1f/POWERZOOM.v:1,min(.05,(now-last)*1e-9),17);
    last=now;
    return original*zoom;
  }
}
