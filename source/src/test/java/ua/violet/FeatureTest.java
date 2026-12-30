package ua.violet;

import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import com.google.gson.JsonParser;
import static ua.violet.Opt.*;

public class FeatureTest {
  static int passed;
  static void check(boolean b){if(!b)throw new AssertionError("check "+(passed+1));passed++;}
  static byte[] reply(String id,String body){
    return ("{\"id\":\""+id+"\",\"ok\":true,\"payload\":{\"blocklist\":"+body+"}}").getBytes(UTF_8);
  }
  public static void main(String[] args){
    check(Protocol.matches("LITE.holyworld.me:25565"));
    check(Protocol.matches("mc.holyworld.ru."));
    check(!Protocol.matches("notholyworld.ru")&&!Protocol.matches("holyworld.me.example.com"));
    check(!Protocol.matches("127.0.0.1"));
    check(Protocol.host("[2001:db8::1]:25565").equals("2001:db8::1"));
    check(Protocol.host("203.0.113.1:25565").equals("203.0.113.1"));
    var protocol=new Protocol();
    protocol.join();
    check(protocol.denied.size()==Feature.values().length);
    String json=new String(protocol.poll(1),UTF_8);
    var req=JsonParser.parseString(json).getAsJsonObject();
    var data=req.getAsJsonObject("payload");
    check(req.size()==3&&data.size()==2&&req.get("method").getAsString().equals("checkFeatures"));
    check(data.get("client").getAsString().equals("violetvisuals"));
    check(data.getAsJsonArray("features").size()==Feature.values().length);
    String id=UUID.fromString(req.get("id").getAsString()).toString();
    protocol.receive(reply("other","[]"),2);
    protocol.receive("{\"event\":\"test\",\"payload\":{}}".getBytes(UTF_8),3);
    check(protocol.phase==Protocol.Phase.WAITING&&protocol.poll(5)==null);
    protocol.receive(reply(id,"[\"zoom\",\"friends\",\"nameprotect\",\"sky\",\"targetesp\"]"),6);
    check(protocol.denied.size()==5&&protocol.phase==Protocol.Phase.READY);
    protocol.receive(reply(id,"[]"),7);
    Feature.apply(protocol.denied);
    ZOOM.v=FRIENDS.v=SKY.v=TARGET.v=PET.v=1;
    Opt.sync();
    check(!ZOOM.on()&&!FRIENDS.on()&&!TARGET.on()&&PET.on()&&!VioletVisuals.config.night);
    check(!Feature.allowed(POWERZOOM)&&!Feature.allowed(MODE)&&!Feature.nameprotect.available());
    var props=Profiles.snapshot();
    Opt.load(props);
    check(!ZOOM.on()&&ZOOM.v==1&&!SKY.on());
    check(Social.command(".friend add Test123")&&!Social.friends.contains("Test123"));
    check(ua.nameprotect.LocalCommand.handle("/nameprotect on")&&!ua.nameprotect.NameProtect.enabled());
    protocol.leave();Feature.apply(protocol.denied);
    check(ZOOM.on()&&FRIENDS.on()&&SKY.on()&&VioletVisuals.config.night);
    protocol.join();
    check(protocol.poll(1000)==null);
    long now=Protocol.INTERVAL+1;
    check(protocol.poll(now)!=null&&!protocol.id.equals(id));
    protocol.receive(reply(id,"[]"),now+1);
    check(protocol.phase==Protocol.Phase.WAITING);
    protocol.receive(reply(protocol.id,"[]"),now+2);
    check(protocol.phase==Protocol.Phase.READY&&protocol.denied.isEmpty());
    for(String bad:new String[]{"null","{}","[true]","[123]","[\"unknown\"]"}){
      protocol.join();protocol.poll(now+=Protocol.INTERVAL);
      protocol.receive(reply(protocol.id,bad),now+1);
      check(protocol.phase==Protocol.Phase.FAILED&&protocol.denied.size()==Feature.values().length);
    }
    for(String code:List.of("RATE_LIMITED","INTERNAL_ERROR","BAD_REQUEST","NOT_FOUND")){
      protocol.join();protocol.poll(now+=Protocol.INTERVAL);
      protocol.receive(("{\"id\":\""+protocol.id+"\",\"ok\":false,\"error\":\""+code+"\"}").getBytes(UTF_8),now+1);
      check(protocol.error.equals(code)&&protocol.poll(now+20000000000L)==null&&protocol.denied.size()==Feature.values().length);
    }
    protocol.join();protocol.poll(now+=Protocol.INTERVAL);
    check(protocol.poll(now+Protocol.TIMEOUT)==null&&protocol.phase==Protocol.Phase.FAILED);
    for(var f:Feature.values()){
      Feature.apply(Set.of(f));
      for(var o:Opt.values())if(Feature.of(o)==f)check(!Feature.allowed(o)&&!o.on());
    }
    Feature.apply(Set.of());
    System.out.println("Passed "+passed+" Feature Control checks");
  }
}
