package ua.violet;

import com.google.gson.*;
import java.util.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.charset.CharacterCodingException;

final class Protocol {
  static final int MAX=32767;
  static final String CLIENT="violetvisuals";
  static final long INTERVAL=10_100_000_000L;
  static final long TIMEOUT=10_000_000_000L;
  static final Set<Feature> ALL=Set.copyOf(EnumSet.allOf(Feature.class));
  static final Gson JSON=new GsonBuilder().setStrictness(Strictness.STRICT).create();
  enum Phase { LOCAL, QUEUED, WAITING, READY, FAILED }
  Phase phase=Phase.LOCAL;
  long next,deadline;
  String id, error="";
  Set<Feature> denied=Set.of();

  static String host(String address){
    if(address==null)return "";
    String value=address.strip().toLowerCase(Locale.ROOT);
    if(value.startsWith("[")&&value.contains("]"))return value.substring(1,value.indexOf(']'));
    if(value.indexOf(':')==value.lastIndexOf(':'))value=value.replaceFirst(":[0-9]{1,5}$","");
    return value.replaceFirst("\\.$","");
  }
  static boolean matches(String address){
    String host=host(address);
    return host.equals("holyworld.me")||host.equals("holyworld.ru")||host.endsWith(".holyworld.me")||host.endsWith(".holyworld.ru");
  }

  void join(){
    denied=ALL;phase=Phase.QUEUED;id=null;error="";
  }
  void leave(){phase=Phase.LOCAL;denied=Set.of();id=null;error="";}
  void fail(String reason){phase=Phase.FAILED;denied=ALL;id=null;error=reason;}

  byte[] poll(long now){
    if(phase==Phase.WAITING && now-deadline>=0)fail("TIMEOUT");
    if(phase!=Phase.QUEUED || next!=0&&now-next<0)return null;
    id=UUID.randomUUID().toString();
    next=now+INTERVAL;deadline=now+TIMEOUT;phase=Phase.WAITING;
    JsonObject body=new JsonObject(),payload=new JsonObject();
    body.addProperty("id",id);body.addProperty("method","checkFeatures");
    payload.addProperty("client",CLIENT);payload.add("features",JSON.toJsonTree(Feature.IDS));
    body.add("payload",payload);
    return JSON.toJson(body).getBytes(StandardCharsets.UTF_8);
  }
  static boolean string(JsonElement e){return e!=null&&e.isJsonPrimitive()&&e.getAsJsonPrimitive().isString();}
  void receive(byte[] bytes,long now){
    if(phase!=Phase.WAITING)return;
    if(now-deadline>=0){fail("TIMEOUT");return;}
    if(bytes.length==0||bytes.length>MAX)return;
    try{
      String raw=StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
      JsonObject obj=JSON.fromJson(raw,JsonObject.class);
      if(obj==null||obj.has("event")||!string(obj.get("id"))||!id.equals(obj.get("id").getAsString()))return;
      var ok=obj.get("ok");
      if(ok==null||!ok.isJsonPrimitive()||!ok.getAsJsonPrimitive().isBoolean()){fail("INVALID");return;}
      if(!ok.getAsBoolean()){
        String code=string(obj.get("error"))?obj.get("error").getAsString():"";
        fail(switch(code){case "BAD_REQUEST","NOT_FOUND","RATE_LIMITED","INTERNAL_ERROR"->code;default->"INVALID";});
        return;
      }
      if(obj.has("error")||!obj.has("payload")||!obj.get("payload").isJsonObject()){fail("INVALID");return;}
      var list=obj.getAsJsonObject("payload").get("blocklist");
      if(list==null||!list.isJsonArray()){fail("INVALID");return;}
      EnumSet<Feature> set=EnumSet.noneOf(Feature.class);
      for(var element:list.getAsJsonArray()){
        if(!string(element)){fail("INVALID");return;}
        set.add(Feature.valueOf(element.getAsString()));
      }
      denied=Set.copyOf(set);phase=Phase.READY;id=null;
    }catch(RuntimeException|CharacterCodingException ex){fail("INVALID");}
  }
}
