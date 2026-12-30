package ua.violet.mixin;

import static ua.violet.Opt.*;

import net.minecraft.class_12076; // SkyRenderState
import net.minecraft.class_12131; // MoonPhase
import net.minecraft.class_4184; // Camera
import net.minecraft.class_638; // ClientWorld
import net.minecraft.class_9975; // SkyRendering
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.violet.VioletVisuals;

@Mixin(value = class_9975.class, remap = false)
public abstract class SkyMixin {
  @Inject(
      method =
          "method_74926(Lnet/minecraft/class_638;FLnet/minecraft/class_4184;Lnet/minecraft/class_12076;)V",
      at = @At("TAIL"),
      remap = false)
  private void violet$nightSky(
      class_638 world, float delta, class_4184 camera, class_12076 state, CallbackInfo ci) {
    if (!VioletVisuals.config.night || !VioletVisuals.overworldSky(world)) return;
    float a = (float) ((ua.violet.Atmos.hour() - 12) * Math.PI / 12);
    double light = Math.cos(a), day = Math.clamp(light * 2.6 + .48, 0., 1.);
    double dusk = Math.max(0, 1 - Math.abs(light) * 2.1);
    int sky = mix(THEME.v == 0 ? 0xff0c1632 : 0xff201539, 0xff70abeb, day);
    state.field_63097 = mix(sky, THEME.v == 0 ? 0xffaa789c : 0xffda739e, dusk * .71);
    state.field_63091 = a;
    state.field_64465 = a + (float) Math.PI + .21f;
    state.field_64466 = a + .25f;
    state.field_63096 = class_12131.field_63425;
    state.field_63095 =
        ((int) (dusk * SUNSET.v * 2.4) << 24) | (THEME.v == 0 ? 0xff9862 : 0xff799d);
    state.field_63094 = (float) ((1 - day) * STARS.v * .01);
    state.field_63093 = Math.max(state.field_63093, .82f);
  }
}
