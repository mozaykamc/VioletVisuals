package ua.violet;
import net.minecraft.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import io.netty.buffer.Unpooled;

public class WireTest {
  public static void run(){
    Feature.apply(java.util.Set.of(Feature.zoom));
    if(!Layout.accessible()||!Layout.visible(1)||!Layout.visible(5))throw new AssertionError("editor");
    for(int i=0;i<11;i++){
      var block = switch(i){
        case 6 -> java.util.Set.of(Feature.coords,Feature.session,Feature.speed,Feature.compass);
        case 10 -> java.util.Set.of(Feature.targethud);
        default -> java.util.Set.of(Feature.of(Layout.xs[i]));
      };
      Feature.apply(block);
      for(int j=0;j<11;j++) if(Layout.visible(j)==(i==j))throw new AssertionError("filter "+i+" "+j);
    }
    Feature.apply(Protocol.ALL);
    if(Layout.accessible())throw new AssertionError("pending");
    Feature.apply(java.util.Set.of());
    System.out.println("HUD filter OK");
    var p=new Protocol();
    p.join();byte[] bytes=p.poll(1);
    var buf=new class_9129(Unpooled.buffer(),class_5455.field_40585);
    try{
      var outgoingRegistration=LiteMessage.registration();
      boolean withFabric=net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("fabric-networking-api-v1");
      if(withFabric!=outgoingRegistration.getClass().getName().equals("net.fabricmc.fabric.impl.networking.RegistrationPayload"))
        throw new AssertionError("registration payload type");
      class_2817.field_48646.encode(buf,new class_2817(outgoingRegistration));
      if(!buf.method_10810().toString().equals("minecraft:register")||!buf.toString(buf.readerIndex(),buf.readableBytes(),UTF_8).equals("liteapi:feature-control"))throw new AssertionError("register");buf.clear();
      class_2817.field_48646.encode(buf,new class_2817(new LiteMessage(bytes)));
      if(!buf.method_10810().equals(LiteMessage.CHANNEL)||!buf.toString(buf.readerIndex(),buf.readableBytes(),UTF_8).equals(new String(bytes,UTF_8)))throw new AssertionError("outgoing");
      buf.clear();
      buf.method_10812(LiteMessage.CHANNEL);
      buf.writeBytes(FeatureTest.reply(p.id,"[\"zoom\"]"));
      var reply=class_2658.field_48620.decode(buf).comp_1646();
      if(!(reply instanceof LiteMessage body)||buf.isReadable())throw new AssertionError("incoming");
      p.receive(body.bytes(),2);
      if(!p.denied.equals(java.util.Set.of(Feature.zoom)))throw new AssertionError("blocklist");
      buf.clear();
      buf.method_10812(class_2960.method_60655("minecraft","register"));
      buf.writeBytes("other:channel\0liteapi:feature-control".getBytes(UTF_8));
      var registration=class_2658.field_48620.decode(buf).comp_1646();
      if(!LiteMessage.advertises(registration))throw new AssertionError("registration");
      buf.clear();
      buf.method_10812(class_2960.method_60655("minecraft","register"));
      buf.writeBytes("other:channel".getBytes(UTF_8));
      if(LiteMessage.advertises(class_2658.field_48620.decode(buf).comp_1646()))throw new AssertionError("false advertisement");
      buf.clear();
      buf.method_10812(class_2960.method_60655("other","channel"));
      buf.writeBytes(bytes);
      if(!(class_2658.field_48620.decode(buf).comp_1646() instanceof class_8711)||buf.isReadable())throw new AssertionError("unrelated");
      System.out.println("Play codecs verified: checkFeatures, reply, register and unrelated channel.");
    }finally{buf.release();}
  }
}
