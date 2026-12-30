package ua.violet.mixin;

import static ua.violet.Opt.*;

import net.minecraft.class_1294; // StatusEffects
import net.minecraft.class_1309; // LivingEntity
import net.minecraft.class_4184; // Camera
import net.minecraft.class_5636; // CameraSubmersionType
import net.minecraft.class_638; // ClientWorld
import net.minecraft.class_758; // FogRenderer
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.violet.VioletVisuals;

@Mixin(value = class_758.class, remap = false)
public abstract class FogColorMixin {
  @Inject(
      method =
          "method_62185(Lnet/minecraft/class_4184;FLnet/minecraft/class_638;IF)Lorg/joml/Vector4f;",
      at = @At("RETURN"),
      cancellable = true,
      remap = false)
  private void violet$nightHorizon(
      class_4184 camera,
      float delta,
      class_638 world,
      int viewDistance,
      float dark,
      CallbackInfoReturnable<Vector4f> ci) {
    if (!FOG.on()
        || !VioletVisuals.overworldSky(world)
        || camera.method_19334() != class_5636.field_27888) return;
    if (camera.method_19331() instanceof class_1309 living
        && (living.method_6059(class_1294.field_5919)
            || living.method_6059(class_1294.field_38092))) return;
    Vector4f c = ci.getReturnValue();
    float a = FOGMIX.v * .01f;
    float day =
        SKY.on()
            ? (float)
                Math.clamp(
                    Math.cos((ua.violet.Atmos.hour() - 12) * Math.PI / 12) * 2.6 + .48, 0., 1.)
            : 1;
    float keep = (1 - a) * (.25f + .75f * day);
    ci.setReturnValue(
        new Vector4f(
            c.x() * keep + a * FOGR.v / 255,
            c.y() * keep + a * FOGG.v / 255,
            c.z() * keep + a * FOGB.v / 255,
            c.w()));
  }
}
