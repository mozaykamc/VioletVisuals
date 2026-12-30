package ua.violet.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.violet.*;
@Mixin(value=class_634.class,remap=false)
public abstract class LitePlayMixin {
  @Inject(method="method_11120",at=@At("TAIL"),remap=false)
  private void violet$join(class_2678 packet,CallbackInfo ci){
    LiteControl.join((class_634)(Object)this);
  }
  @Inject(method="method_11152",at=@At("HEAD"),cancellable=true,remap=false)
  private void violet$reply(class_8710 payload,CallbackInfo ci){
    if(payload instanceof LiteMessage m){
      LiteControl.reply((class_634)(Object)this,m.bytes());ci.cancel();
    }
  }
}
