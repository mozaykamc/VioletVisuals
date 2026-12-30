package ua.violet.mixin;

import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.violet.*;

@Mixin(value = class_9976.class, remap = false)
public abstract class WeatherMixin {
  @Inject(method = "method_62315", at = @At("HEAD"), cancellable = true, remap = false)
  private void violet$visualWeather(
      class_1937 w, int t, float dt, class_243 pos, class_12077 state, CallbackInfo ci) {
    if (VioletVisuals.snowActive(w)) {
      state.field_63103 = 0;
      ci.cancel();
    }
  }

  @Inject(method = "method_62320", at = @At("TAIL"), remap = false)
  private void violet$world(
      class_4597 buffers, class_243 camera, class_12077 state, CallbackInfo ci) {
    WorldFx.render(buffers, camera);
  }
}
