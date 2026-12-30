package ua.violet;

import java.util.*;
import net.minecraft.*;
import static ua.violet.Ink.*;

public final class FriendsScreen extends class_437 {
  final VisualMenu back;
  int x,y,offset;
  String query="";
  class_342 field;
  List<String> visible=List.of();

  FriendsScreen(VisualMenu back){
    super(class_2561.method_43470("Друзья"));
    this.back=back;
  }
  void filter(){
    visible=Social.friends.stream().filter(n->n.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))).toList();
    offset=0;
  }
  @Override protected void method_25426(){
    x=(field_22789-284)/2;y=(field_22790-220)/2;
    field=new class_342(field_22793,x+14,y+38,166,13,class_2561.method_43470("Ник"));
    field.method_1858(false);field.method_1868(WHITE);field.method_1880(16);
    field.method_1852(query);field.method_1863(s->{query=s.strip();filter();});
    method_37063(field);filter();
  }
  @Override public void method_25394(class_332 d,int mx,int my,float delta){
    int a=ac();
    box(d,x,y,284,220,10,0xf5091120);
    head(d,"Друзья   "+Social.friends.size(),x+10,y+11,a);
    label(d,Opt.FRIENDS.on()?"Подсветка включена":"Подсветка выключена",x+158,y+11,Opt.FRIENDS.on()?0xff5bf595:SOFT);
    box(d,x+8,y+29,175,24,5,0xff1a2539);
    if(query.isBlank()&&!field.method_25370())label(d,"Поиск или новый ник",x+14,y+37,SOFT);
    box(d,x+188,y+29,87,24,5,0xff243755);
    head(d,"Добавить",x+208,y+37,Social.valid(query)?a:SOFT);
    super.method_25394(d,mx,my,delta);
    var net=field_22787.method_1562();
    for(int i=0;i<6&&offset+i<visible.size();i++){
      String n=visible.get(i+offset);int b=y+60+22*i;
      box(d,x+8,b,267,20,4,0xbb162137);
      var entry=net==null?null:net.method_2874(n);
      if(entry!=null)class_7532.method_44443(d,entry.method_52810(),x+13,b+3,14,-1);
      else icon(d,3,x+14,b+4,12,SOFT);
      label(d,n,x+34,b+6,WHITE);label(d,"Удалить",x+228,b+6,0xffff98ad);
    }
    label(d,"Колесо для прокрутки",x+11,y+200,SOFT);
    head(d,"Назад",x+238,y+200,a);
  }
  @Override public boolean method_25402(class_11909 e,boolean dbl){
    int u=(int)e.comp_4798()-x,v=(int)e.comp_4799()-y;
    if(u<0||u>=284||v<0||v>=220)return false;
    if(v<26&&u>=150){Opt.FRIENDS.v=1-Opt.FRIENDS.v;back.save();}
    else if(v>=29&&v<=53&&u>=188&&Social.valid(query)){
      Social.friends.add(query);Social.save();field.method_1852("");filter();
    }else if(v>=60&&v<192&&u>=223){
      int i=offset+(v-60)/22;
      if(i<visible.size()){Social.friends.remove(visible.get(i));Social.save();filter();}
    }else if(v>=194&&u>210)method_25419();
    else return super.method_25402(e,dbl);
    return true;
  }
  @Override public boolean method_25401(double mx,double my,double h,double v){
    offset=Math.clamp(offset-(int)Math.signum(v),0,Math.max(0,visible.size()-6));return true;
  }
  @Override public void method_25419(){field_22787.method_1507(back);}
  @Override public boolean method_25421(){return false;}
}
