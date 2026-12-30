package ua.violet.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.violet.*;

@Mixin(value=class_437.class,remap=false)
public abstract class BackdropMixin {
  @Inject(method="method_57728",at=@At("HEAD"),cancellable=true,remap=false)
  private void violet$backdrop(class_332 d,float delta,CallbackInfo ci){
    if(Opt.MENU.on()||Opt.IMAGE.on()||((Object)this instanceof class_442&&Opt.PLACEMENT.on())){Seasons.menu(d);ci.cancel();}
    if((Object)this instanceof class_442&&Opt.PLACEMENT.on()){Seasons.glass(d);ci.cancel();}
  }
  @Inject(method="method_47413",at=@At("TAIL"),remap=false)
  private void violet$trim(class_332 d,int x,int y,float dt,CallbackInfo ci){
    if(Opt.PANELS.on())Seasons.trim((class_437)(Object)this,d);
  }
}
