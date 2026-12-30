package ua.violet.mixin;

import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_312.class, remap = false)
public abstract class MouseMixin {
  @Inject(method = "method_1601", at = @At("HEAD"), remap = false)
  private void violet$mouse(long window, class_11910 input, int action, CallbackInfo ci) {
    if (action == 1) ua.violet.Dash.click(input.comp_4801());
    if(action==1&&input.comp_4801()==2)ua.violet.Social.middle();
  }
  @Inject(method="method_1598",at=@At("HEAD"),cancellable=true,remap=false)
  private void violet$wheel(long window,double horizontal,double vertical,CallbackInfo ci){
    var client=class_310.method_1551();
    if(ua.violet.Opt.ZOOM.on()&&ua.violet.Opt.WHEEL.on()&&client.field_1755==null&&vertical!=0&&org.lwjgl.glfw.GLFW.glfwGetKey(window,67)==1){
      var op=ua.violet.Opt.POWERZOOM;
      op.v=Math.clamp(op.v+(vertical>0?1:-1),op.min,op.max);ci.cancel();
    }
  }
}
