package ua.violet.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.violet.*;

@Mixin(value=class_1163.class,remap=false)
public abstract class PlantMixin {
  @Inject(method={"method_4966","method_68163"},at=@At("RETURN"),cancellable=true,remap=false)
  private static void violet$leaves(class_1920 world,class_2338 pos,CallbackInfoReturnable<Integer> ci){
    if(Opt.TINT.on())ci.setReturnValue(Seasons.shade(ci.getReturnValue(),pos.method_10263(),pos.method_10260(),false));
  }
  @Inject(method="method_4962",at=@At("RETURN"),cancellable=true,remap=false)
  private static void violet$grass(class_1920 world,class_2338 pos,CallbackInfoReturnable<Integer> ci){
    if(Opt.TINT.on())ci.setReturnValue(Seasons.shade(ci.getReturnValue(),pos.method_10263(),pos.method_10260(),true));
  }
}
