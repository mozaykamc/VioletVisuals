package ua.nameprotect.mixin;

import net.minecraft.class_310; // MinecraftClient
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.nameprotect.NameProtect;
import ua.violet.VioletVisuals;

@Mixin(value = class_310.class, remap = false)
public abstract class MinecraftClientMixin {
  @Inject(method = "method_1574()V", at = @At("TAIL"), remap = false)
  private void nameProtect$tick(CallbackInfo ci) {
    ua.violet.LiteControl.tick((class_310)(Object)this);
    NameProtect.tick((class_310) (Object) this);
    VioletVisuals.tick((class_310) (Object) this);
  }
}
