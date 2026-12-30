package ua.violet;

import net.minecraft.*;
import net.fabricmc.loader.api.FabricLoader;
import java.util.List;

/** Vanilla play custom payload. The packet already delimits the UTF-8 body. */
public record LiteMessage(byte[] bytes) implements class_8710 {
  public static final class_2960 CHANNEL=class_2960.method_60655("liteapi","feature-control");
  private static final String FABRIC_REGISTRATION="net.fabricmc.fabric.impl.networking.RegistrationPayload";
  private static final class_2960 REGISTER=class_2960.method_60655("minecraft","register");

  /** Fabric API installs its own codec for minecraft:register. Match that
   * codec's actual payload type when present, rather than passing a vanilla
   * discarded-payload object to it. Keep the standalone path optional. */
  public static class_8710 registration(){
    if(FabricLoader.getInstance().isModLoaded("fabric-networking-api-v1")){
      try{
        Class<?> type=Class.forName(FABRIC_REGISTRATION);
        return (class_8710)type.getConstructor(class_8710.class_9154.class,List.class)
          .newInstance(type.getField("REGISTER").get(null),List.of(CHANNEL));
      }catch(ReflectiveOperationException|LinkageError e){
        throw new IllegalStateException("Fabric registration payload unavailable",e);
      }
    }
    var packet=new class_8711(REGISTER);
    ((Announcement)(Object)packet).violet$mark();return packet;
  }
  public static boolean advertises(class_8710 packet){
    if(!REGISTER.equals(packet.method_56479().comp_2242()))return false;
    if(packet instanceof Announcement a)return a.violet$hasChannel();
    if(packet.getClass().getName().equals(FABRIC_REGISTRATION)){
      try{
        Object channels=packet.getClass().getMethod("channels").invoke(packet);
        return channels instanceof List<?> list && list.contains(CHANNEL);
      }catch(ReflectiveOperationException|LinkageError e){return false;}
    }
    return false;
  }

  static final class_8710.class_9154<LiteMessage> TYPE=new class_8710.class_9154<>(CHANNEL);
  @Override public class_8710.class_9154<LiteMessage> method_56479(){return TYPE;}

  public static final class_9139<class_2540,LiteMessage> CODEC=class_8710.method_56484(
    (message,buffer)->buffer.writeBytes(message.bytes()),
    buffer->{
      int size=buffer.readableBytes();
      if(size>Protocol.MAX){buffer.skipBytes(size);return new LiteMessage(new byte[0]);}
      byte[] body=new byte[size];buffer.readBytes(body);
      return new LiteMessage(body);
    });
}
