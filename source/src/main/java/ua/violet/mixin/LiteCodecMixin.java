package ua.violet.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.violet.LiteMessage;

/** Only supply the fallback for this specific channel, in both directions. */
@Mixin(value=class_8711.class,remap=false)
public abstract class LiteCodecMixin implements ua.violet.Announcement {
  @org.spongepowered.asm.mixin.Unique private boolean violet$advertises;
  public boolean violet$hasChannel(){return violet$advertises;}
  public void violet$mark(){violet$advertises=true;}
  @Inject(method="method_56492",at=@At("HEAD"),cancellable=true,remap=false)
  private static void violet$codec(class_2960 channel,int limit,CallbackInfoReturnable<class_9139<?,?>> ci){
    if(LiteMessage.CHANNEL.equals(channel))ci.setReturnValue(LiteMessage.CODEC);
  }
  @Inject(method="method_56492",at=@At("RETURN"),cancellable=true,remap=false)
  private static <B extends class_2540> void violet$registered(class_2960 channel,int limit,
      CallbackInfoReturnable<class_9139<B,class_8711>> ci){
    if(!"minecraft:register".equals(channel.toString()))return;
    var original=ci.getReturnValue();
    ci.setReturnValue(class_8710.method_56484((payload,b)->{if(((ua.violet.Announcement)(Object)payload).violet$hasChannel())b.writeBytes(LiteMessage.CHANNEL.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));else original.encode(b,payload);},b->{
      int n=b.readableBytes();
      boolean announces=n>0&&n<=32767&&java.util.Arrays.asList(
          b.toString(b.readerIndex(),n,java.nio.charset.StandardCharsets.UTF_8).split("\0")).contains("liteapi:feature-control");
      class_8711 result=original.decode(b);
      if(announces)((ua.violet.Announcement)(Object)result).violet$mark();
      return result;
    }));
  }
}
