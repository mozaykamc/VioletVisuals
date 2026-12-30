package ua.violet.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.violet.Social;

@Mixin(value=class_338.class,remap=false)
public abstract class JournalMixin {
  @Inject(method="method_44811",at=@At("HEAD"),remap=false)
  private void violet$journal(class_2561 msg,class_7469 signature,class_7591 indicator,CallbackInfo ci){
    Social.message(msg);
  }
  @ModifyVariable(method="method_1815",at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
  private class_303 violet$display(class_303 line){return Social.display(line);}
}
