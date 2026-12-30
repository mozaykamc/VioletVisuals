package ua.violet.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.violet.*;

@Mixin(value=class_8673.class,remap=false,priority=1100)
public abstract class AnnouncementMixin {
  @Inject(method="method_52780",at=@At("HEAD"),remap=false)
  private void violet$announce(class_2658 packet,CallbackInfo ci){
    if((Object)this instanceof class_634 handler && LiteMessage.advertises(packet.comp_1646()))
      LiteControl.registered(handler);
  }
}
