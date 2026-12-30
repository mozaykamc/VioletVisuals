package ua.violet.mixin;

import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.violet.*;

@Mixin(value=class_4264.class, remap=false)
public abstract class TitleButtonMixin {
  @Unique private float violet$highlight;
  @Unique private long violet$last;
  @Inject(method="method_75794",at=@At("HEAD"),cancellable=true,remap=false)
  private void violet$button(class_332 draw, CallbackInfo ci) {
    if(!Opt.PLACEMENT.on())return;
    var c=class_310.method_1551();
    if(!(c.field_1755 instanceof class_442))return;
    var button=(class_339)(Object)this;
    long now=System.nanoTime();
    float goal=button.field_22763 && button.method_25367()?1:0;
    violet$highlight=(float)(goal+(violet$highlight-goal)*Math.exp(-Math.min(.08,(now-violet$last)*1e-9)*18));
    violet$last=now;
    Seasons.button(draw,button,violet$highlight);
    ci.cancel();
  }
}
