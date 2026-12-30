package ua.violet.mixin;

import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.violet.CooldownView;
import ua.violet.Hud;
import ua.violet.VioletVisuals;

@Mixin(value = class_332.class, remap = false)
public abstract class StackOverlayMixin {
  @Inject(
      method =
          "method_51432(Lnet/minecraft/class_327;Lnet/minecraft/class_1799;IILjava/lang/String;)V",
      at = @At("TAIL"),
      remap = false)
  private void violet$cooldown(
      class_327 font, class_1799 stack, int x, int y, String count, CallbackInfo ci) {
    ua.violet.Social.frame((class_332)(Object)this,stack,x,y);
    if (!VioletVisuals.config.cooldowns) return;
    var client = class_310.method_1551();
    if (client == null || client.field_1724 == null) return;
    int ticks = ((CooldownView) (Object) client.field_1724.method_7357()).violet$remaining(stack);
    if (ticks <= 0) return;
    ((class_332) (Object) this)
        .method_27534(
            font, class_2561.method_43470(Hud.cooldownText(ticks)), x + 8, y + 3, 0xFFFFD4FF);
  }
}
