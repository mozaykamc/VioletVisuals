package ua.violet;

import java.nio.file.*;
import java.util.*;
import net.minecraft.*;
import net.fabricmc.loader.api.FabricLoader;

/** Client-thread state. No server-supplied values are used for paths or user messages. */
public final class LiteControl {
  private static final Protocol api=new Protocol();
  private static class_634 owner, announced;
  private static Protocol.Phase previous=Protocol.Phase.LOCAL;
  private static final Set<String> extras=new HashSet<>();

  public static void init(){
    Path p=FabricLoader.getInstance().getConfigDir().resolve(Edition.DIR+"servers.txt");
    try {
      Files.createDirectories(p.getParent());
      if(!Files.exists(p)) Files.writeString(p,"# Дополнительные серверы LiteAPI. Один хост или IP на строку, без порта.\n",StandardOpenOption.CREATE_NEW);
      try(var lines=Files.lines(p)){
        lines.limit(512).map(String::strip).filter(s->!s.isEmpty()&&!s.startsWith("#"))
          .map(Protocol::host).forEach(extras::add);
      }
    }catch(Exception e){VioletVisuals.LOG.warn("LiteAPI server list could not be loaded");}
  }

  public static void join(class_634 handler){
    var c=class_310.method_1551();
    boolean advertised=announced==handler;
    announced=null;
    if(owner!=null&&owner!=handler)leave();
    if(c.method_1542())return;
    var info=handler.method_45734();
    if(info==null)info=c.method_1558();
    String addr=info==null?"":info.field_3761;
    if(!advertised&&!Protocol.matches(addr)&&!extras.contains(Protocol.host(addr))&&owner!=handler)return;
    owner=handler;api.join();previous=Protocol.Phase.LOCAL;send();
  }

  static String remember(){
    var c=class_310.method_1551();
    var handler=c.method_1562();
    if(handler==null||c.method_1542())return "Нужен сетевой сервер";
    var info=handler.method_45734();
    if(info==null)info=c.method_1558();
    String host=info==null?"":Protocol.host(info.field_3761);
    if(!host.matches("[a-z0-9._:-]{1,253}"))return "Добавь адрес в servers.txt вручную";
    if(!Protocol.matches(host)&&!extras.contains(host)){
      try{
        Path p=FabricLoader.getInstance().getConfigDir().resolve(Edition.DIR+"servers.txt");
        Files.writeString(p,"\n"+host+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        extras.add(host);
      }catch(Exception e){return "Ошибка записи servers.txt";}
    }
    if(owner==null)join(handler);
    return "Адрес учтён • "+status();
  }

  public static void registered(class_634 handler){
    var c=class_310.method_1551();
    c.execute(()->{
      if(c.method_1542()||handler==owner||c.method_1562()!=handler)return;
      announced=handler;
      if(c.field_1724!=null&&c.field_1687!=null)join(handler);
    });
  }

  public static void tick(class_310 c){
    if(owner==null)return;
    if(c.method_1562()!=owner){leave();return;}
    if(api.phase==Protocol.Phase.QUEUED||api.phase==Protocol.Phase.WAITING)send();
  }
  static void leave(){
    owner=null;api.leave();changed();
  }
  static void retry(){
    if(owner!=null && class_310.method_1551().method_1562()==owner && api.phase==Protocol.Phase.FAILED){api.join();send();}
  }
  private static void send(){
    byte[] body=api.poll(System.nanoTime());
    if(body!=null){
      try{owner.method_52787(new class_2817(LiteMessage.registration()));owner.method_52787(new class_2817(new LiteMessage(body)));}
      catch(RuntimeException e){api.fail("SEND_ERROR");}
    }
    if(previous!=api.phase)changed();
  }
  public static void reply(class_634 sender,byte[] bytes){
    if(owner!=sender||api.phase!=Protocol.Phase.WAITING)return;
    api.receive(bytes,System.nanoTime());
    if(previous!=api.phase)changed();
  }
  static void changed(){
    previous=api.phase;
    Feature.apply(api.denied);
    var c=class_310.method_1551();
    Dash.coords=Dash.motion=Dash.notice="";Dash.ttl=0;Dash.target=null;
    Social.cache.clear();Social.me="";Social.online.clear();Social.history.clear();Social.times.clear();
    WorldFx.g.paths.clear();WorldFx.g.waves.clear();WorldFx.g.sparks.clear();WorldFx.g.target=null;
    int tint=Opt.TINT.on()?Seasons.season():0;
    if(tint!=Seasons.previous){
      Seasons.previous=tint;
      if(c.field_1687!=null&&c.field_1769!=null)c.field_1769.method_3279();
    }
    if(c.field_1755 instanceof VisualMenu||c.field_1755 instanceof FriendsScreen||
       c.field_1755 instanceof Layout||c.field_1755 instanceof ua.nameprotect.SettingsScreen)c.method_1507(null);
    if(c.field_1705!=null)c.field_1705.method_1743().method_1817();
    VioletVisuals.LOG.info("LiteAPI {} client=violetvisuals features={} denied={} {}",api.phase,
        Feature.IDS.size(),api.phase==Protocol.Phase.READY?api.denied.size():"-",api.error);
  }
  static String status(){
    return "LiteAPI • violetvisuals • "+switch(api.phase){
      case LOCAL -> "вне подключения";
      case QUEUED -> "пауза перед запросом";
      case WAITING -> "ожидание ответа";
      case FAILED -> "модули отключены • "+api.error;
      case READY -> "checkFeatures OK • проверено "+Feature.IDS.size()+" • заблокировано "+api.denied.size();
    };
  }
  public static boolean showKey(class_304 key){
    return switch(key.method_1431()){
      case "NameProtect" -> Feature.nameprotect.available();
      case "Violet Visuals" -> Feature.visualmenu.available();
      default -> true;
    };
  }
}
