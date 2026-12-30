package ua.violet.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.violet.*;
import java.util.Arrays;

@Mixin(value=class_459.class,remap=false)
public abstract class ControlKeysMixin {
  @Redirect(method="<init>",at=@At(value="FIELD",target="Lnet/minecraft/class_315;field_1839:[Lnet/minecraft/class_304;"),remap=false)
  private class_304[] violet$keys(class_315 options){
    if(!Feature.restricted())return options.field_1839;
    return Arrays.stream(options.field_1839).filter(LiteControl::showKey).toArray(class_304[]::new);
  }
}
