package ua.violet;

import java.util.*;
import java.util.regex.*;
import java.nio.file.*;
import static ua.violet.Opt.*;
import net.minecraft.*;
import ua.nameprotect.NameMask;
import net.fabricmc.loader.api.FabricLoader;

public final class Social {
  static final Pattern WORD=Pattern.compile("[a-zA-Z0-9_]+");
  static final TreeSet<String> friends=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
  static final ArrayDeque<String> history=new ArrayDeque<>();
  static final IdentityHashMap<class_5481,class_5481> cache=new IdentityHashMap<>();
  static String item="",me="";
  static boolean internal;
  static Path path;
  static class_638 world;
  static final java.time.format.DateTimeFormatter time=java.time.format.DateTimeFormatter.ofPattern("HH:mm");
  static void init(){
    path=FabricLoader.getInstance().getConfigDir().resolve(ua.violet.Edition.DIR+"local.properties");
    if(!Files.isRegularFile(path))return;
    Properties props=new Properties();
    try(var r=Files.newBufferedReader(path)){
      props.load(r);
      for(String n:props.getProperty("friends","").split(","))if(valid(n))friends.add(n);
      item=props.getProperty("item","");
    }catch(Exception ex){VioletVisuals.LOG.warn("Cannot read local list");}
  }
  static boolean valid(String n){return n.length()<=16 && WORD.matcher(n).matches();}
  static void save(){
    cache.clear();
    Properties props=new Properties();
    props.setProperty("friends",String.join(",",friends));props.setProperty("item",item);
    try(var out=Files.newBufferedWriter(path)){props.store(out,"Local only");}
    catch(Exception e){say("Ошибка сохранения");}
  }
  static void say(String s){
    internal=true;
    try{var client=class_310.method_1551();client.field_1705.method_1743().method_1812(class_2561.method_43470("[Violet] "+s));}
    finally{internal=false;}
  }
  public static boolean command(String raw){
    String[] args=raw.strip().split("\\s+",3);
    String op=args[0].toLowerCase(Locale.ROOT), key=args.length>1?args[1]:"",val=args.length>2?args[2]:"";
    if(op.equals(".friend")){
      if(!Feature.friends.available())return true;
      if(key.equals("list"))say(friends.isEmpty()?"Список пуст":String.join(", ",friends));
      else if(key.equals("clear")&&val.equals("yes")){friends.clear();save();say("Список очищен");}
      else if(valid(val)&&(key.equals("add")||key.equals("remove"))){
        if(key.equals("add"))friends.add(val);else friends.remove(val);
        save();say(val+(friends.contains(val)?" добавлен":" удалён")+(FRIENDS.on()?"":" • Подсветка отключена"));
      }else say(".friend add Ник / remove Ник / list / clear yes");
    }else if(op.equals(".vv")){
      if(key.equals("addserver")){say(LiteControl.remember());return true;}
      if(key.equals("api")){if(val.equals("retry"))LiteControl.retry();say(LiteControl.status());return true;}
      if(key.equals("item")&&!Feature.itemstyler.available())return true;
      if(key.equals("friends")&&!Feature.friends.available())return true;
      if((key.equals("copy")||key.equals("friends")||key.equals("find"))&&!Feature.chathistory.available())return true;
      switch(key){
        case "item"->{item=normalize(val);save();say(item.isBlank()?"Фильтр снят":"Фильтр: "+item);}
        case "find","friends"->{
          int n=0;
          for(String line:history)if(key.equals("friends")?containsFriend(line):normalize(line).contains(normalize(val))){
            say(line);if(++n==8)break;
          }
          if(n==0)say("Нет совпадений • включи журнал чата");
        }
        case "copy"->{if(!history.isEmpty()){var client=class_310.method_1551();client.field_1774.method_1455(history.peek());say("Скопировано");}}
        case "off"->{
          for(Opt o:Opt.values())o.v=o.def;
          Opt.sync();VioletVisuals.save();ua.nameprotect.NameProtect.disableAll();cache.clear();history.clear();
          say("Настройки сброшены.");
        }
        default->say(".vv api / off");
      }
    }else return false;
    return true;
  }
  static String normalize(String s){return s.replaceAll("§.","").toLowerCase(Locale.ROOT).strip();}
  static boolean containsFriend(String s){
    var m=WORD.matcher(s);while(m.find())if(friends.contains(m.group()))return true;return false;
  }
  static final Set<String> online=new HashSet<>();
  static boolean lastFriends;
  public static void middle(){
    if(!MIDDLE.on())return;
    var c=class_310.method_1551();
    if(c.field_1755==null&&c.field_1692 instanceof class_1657 p&&p!=c.field_1724){
      String nick=p.method_5477().getString();
      if(valid(nick))command(".friend "+(friends.contains(nick)?"remove ":"add ")+nick);
    }
  }
  static void tick(class_310 c){
    if(lastFriends!=FRIENDS.on()){cache.clear();lastFriends=FRIENDS.on();}
    if(world!=c.field_1687||!ROSTER.on())online.clear();
    if(ROSTER.on()&&!friends.isEmpty()&&c.field_1724!=null&&c.method_1562()!=null&&c.field_1724.field_6012%40==0){
      Set<String> seen=new HashSet<>();
      for(var entry:c.method_1562().method_2880()){
        String name=entry.method_2966().name();
        if(friends.contains(name)){
          seen.add(name);
          if(!online.contains(name))say("В TAB появился "+name);
        }
      }
      online.clear();online.addAll(seen);
    }
    String name=MENTION.on()?c.method_1548().method_1676():"";
    if(world!=c.field_1687||!me.equals(name)){times.clear();history.clear();cache.clear();me=name;world=c.field_1687;}
    if(!CLOCKCHAT.on()||world!=c.field_1687)times.clear();
    if(!HISTORY.on())history.clear();
    if(!FRIENDS.on()&&!MENTION.on())cache.clear();
  }
  public static class_5481 color(class_5481 text){
    if(text==null||(!FRIENDS.on()||friends.isEmpty())&&me.isEmpty())return text;
    class_5481 hit=cache.get(text);
    if(hit!=null)return hit;
    StringBuilder s=new StringBuilder();
    text.accept((i,style,cp)->{s.appendCodePoint(cp);return true;});
    int[] rgb=null;
    var m=WORD.matcher(s);
    while(m.find()){
      String word=m.group();
      int c=FRIENDS.on()&&friends.contains(word)?0x5bf595:word.equalsIgnoreCase(me)?0xffc861:0;
      if(c==0)continue;
      if(rgb==null)rgb=new int[s.length()];
      Arrays.fill(rgb,m.start(),m.end(),c);
    }
    final int[] colors=rgb;
    class_5481 out=colors==null?text:visitor->{
      int[] pos={0};
      return text.accept((index,style,cp)->{
        int i=pos[0];pos[0]+=Character.charCount(cp);
        return visitor.accept(index,i<colors.length&&colors[i]!=0?style.method_36139(colors[i]):style,cp);
      });
    };
    if(cache.size()>=512)cache.clear();cache.put(text,out);return out;
  }
  static final Map<class_2561,String> times=new IdentityHashMap<>();
  public static void message(class_2561 msg){
    if(internal)return;
    if(HISTORY.on()){
      if(history.size()>=100)history.removeLast();
      history.addFirst(NameMask.maskString(msg.getString()));
    }
    if(CHIME.on())ding("glass");
    if(CLOCKCHAT.on()){
      if(times.size()>=150)times.clear();
      times.put(msg,java.time.LocalTime.now().format(time));
    }
  }
  public static class_303 display(class_303 line){
    if(!CLOCKCHAT.on())return line;
    String stamp=times.get(line.comp_893());
    if(stamp==null)return line;
    var copy=class_2561.method_43470("").method_10852(class_2561.method_43470("["+stamp+"] ").method_54663(0x879dbd)).method_10852(line.comp_893());
    return new class_303(line.comp_892(),copy,line.comp_915(),line.comp_894());
  }
  static void ding(String id){
    class_310.method_1551().method_1483().method_4873(class_1109.method_4757(
      class_3414.method_47908(class_2960.method_60655("violetvisuals",id)),1f,VOLUME.v*.01f));
  }
  public static void frame(class_332 d,class_1799 stack,int x,int y){
    if(!ITEM.on()||item.isEmpty()||stack.method_7960()||!normalize(stack.method_7964().getString()).contains(item))return;
    int color=Ink.ac();
    d.method_25294(x-1,y-1,x+17,y,color);d.method_25294(x-1,y+16,x+17,y+17,color);
    d.method_25294(x-1,y,x,y+16,color);d.method_25294(x+16,y,x+17,y+16,color);
  }
}
