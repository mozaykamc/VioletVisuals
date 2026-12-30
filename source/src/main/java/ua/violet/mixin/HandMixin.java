package ua.violet.mixin;

import static ua.violet.Opt.*;

import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_759.class, remap = false)
public abstract class HandMixin {
  @Inject(method = "method_3228", at = @At("HEAD"), remap = false)
  private void violet$hand(
      class_742 p,
      float tick,
      float pitch,
      class_1268 hand,
      float swing,
      class_1799 stack,
      float equip,
      class_4587 m,
      class_11659 q,
      int light,
      CallbackInfo ci) {
    m.method_22903();
    if(OFFHAND.on()&&hand!=class_1268.field_5808)m.method_46416(OX.v*.01f,OY.v*.01f,OZ.v*.01f);
    if(EAT.on()&&p.method_6115()&&p.method_6058()==hand&&(stack.method_7976()==class_1839.field_8950||stack.method_7976()==class_1839.field_8946)){
      float chew=(float)Math.sin((p.method_6048()+tick)*1.4);
      m.method_46416(.018f*chew,.035f*chew,0);
      m.method_22907(new org.joml.Quaternionf().rotateZ(.06f*chew));
    }
    if (!HAND.on() || hand != class_1268.field_5808) return;
    m.method_46416(X.v * .01f, Y.v * .01f, Z.v * .01f);
    float f = (float) Math.pow(swing, 100. / SPEED.v), k = (float) Math.sin(f * Math.PI);
    if (k > 0) {
      var rot = new org.joml.Quaternionf();
      switch (STYLE.v) {
        case 1 -> rot.rotateXYZ(-.42f * k, .31f * k, 1.1f * k);
        case 2 -> rot.rotateZ(f * 6.2831853f);
        default -> rot.rotateXYZ(.25f * k, -.35f * k, -.25f * k);
      }
      m.method_22907(rot);
    }
  }

  @Inject(method = "method_3228", at = @At("RETURN"), remap = false)
  private void violet$pop(
      class_742 p,
      float tick,
      float pitch,
      class_1268 hand,
      float swing,
      class_1799 stack,
      float equip,
      class_4587 m,
      class_11659 q,
      int light,
      CallbackInfo ci) {
    m.method_22909();
  }
}
