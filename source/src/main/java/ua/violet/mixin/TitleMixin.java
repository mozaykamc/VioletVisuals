package ua.violet.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.violet.*;
@Mixin(value=class_442.class,remap=false)
public abstract class TitleMixin extends class_437 {
  protected TitleMixin(class_2561 t){super(t);}
  @Inject(method="method_25426",at=@At("TAIL"),remap=false)
  private void violet$title(CallbackInfo ci){
    if(!Opt.PLACEMENT.on())return;
    int delta=Seasons.offset(field_22789);
    for(var child:method_25396())if(child instanceof class_339 b&&b.method_46427()>=field_22790/4+48&&b.method_46427()<field_22790-15){
      int nx=b.method_46426()+delta;
      if(nx>=0&&nx+b.method_25368()<=field_22789)b.method_46421(nx);
    }
    method_37063(class_4185.method_46430(class_2561.method_43470("Violet"),b->field_22787.method_1507(new VisualMenu(this))).method_46434(field_22789-67,6,61,19).method_46431());
  }
}
