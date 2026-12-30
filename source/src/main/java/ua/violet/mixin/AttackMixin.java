package ua.violet.mixin;

import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_636.class, remap = false)
public abstract class AttackMixin {
  @Inject(method = "method_2918", at = @At("HEAD"), remap = false)
  private void violet$attack(class_1657 player, class_1297 e, CallbackInfo ci) {
    if (e instanceof class_1309) ua.violet.CombatHud.engage();
    ua.violet.WorldFx.attack(e);
  }
}
