package ua.violet.mixin;
import net.minecraft.*;
import static ua.violet.Opt.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=class_4603.class,remap=false)
public abstract class TotemMixin {
  @Inject(method="method_70939",at=@At("HEAD"),remap=false)
  private void violet$totem(class_4587 m,float dt,class_11659 queue,CallbackInfo ci){
    m.method_22903();
    if(!TOTEMFX.on())return;
    float f=TSIZE.v*.01f;
    m.method_46416(0,TPOS.v*.01f,0);
    m.method_22905(f,f,f);
    if(TOTEMFX.v==2)m.method_22907(new org.joml.Quaternionf().rotateZ((System.nanoTime()%1000000000L)*6.2831853e-9f));
  }
  @Inject(method="method_70939",at=@At("RETURN"),remap=false)
  private void violet$popItem(class_4587 m,float dt,class_11659 queue,CallbackInfo ci){m.method_22909();}
}
