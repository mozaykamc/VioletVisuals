package ua.violet.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.violet.*;

@Mixin(value=class_757.class,remap=false)
public abstract class ZoomMixin {
  @Inject(method="method_3196",at=@At("RETURN"),cancellable=true,remap=false)
  private void violet$zoom(class_4184 camera,float delta,boolean changing,CallbackInfoReturnable<Float> ci){
    if(changing && Opt.ZOOM.on())ci.setReturnValue(Seasons.fov(ci.getReturnValue()));
  }
  @Inject(method="method_3186",at=@At("HEAD"),cancellable=true,remap=false)
  private void violet$bob(class_4587 m,float dt,CallbackInfo ci){
    if(!Opt.BOB.on()&&!Opt.TILT.on())return;
    var c=class_310.method_1551();
    if(c.field_1724==null)return;
    double t=(c.field_1724.field_6012+dt)*.73;
    if(Opt.TILT.on()){
      float tilt=(c.field_1690.field_1913.method_1434()?1:0)-(c.field_1690.field_1849.method_1434()?1:0);
      m.method_22907(new org.joml.Quaternionf().rotateZ(.023f*tilt));
    }
    if(Opt.BOB.on()){
      double v=Math.min(.1,c.field_1724.method_18798().method_37267())*Opt.DEPTH.v*.005;
      m.method_46416((float)(v*Math.sin(t)),(float)(v*Math.sin(t*2)),0);ci.cancel();
    }
  }
}
