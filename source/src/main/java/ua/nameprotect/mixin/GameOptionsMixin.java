package ua.nameprotect.mixin;

import java.io.File;
import java.util.Arrays;
import net.minecraft.class_304; // KeyBinding
import net.minecraft.class_310; // MinecraftClient
import net.minecraft.class_315; // GameOptions
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.nameprotect.NameProtect;
import ua.violet.VioletVisuals;

@Mixin(value = class_315.class, remap = false)
public abstract class GameOptionsMixin {
  @Shadow @Final @Mutable public class_304[] field_1839;

  // Append before options.txt is loaded so rebinding in Controls survives a restart.
  @Inject(
      method = "<init>(Lnet/minecraft/class_310;Ljava/io/File;)V",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/class_315;method_1636()V",
              shift = At.Shift.BEFORE),
      remap = false)
  private void nameProtect$registerKey(class_310 client, File directory, CallbackInfo ci) {
    for (class_304 key : new class_304[] {NameProtect.settingsKey(), VioletVisuals.menuKey()}) {
      boolean found = false;
      for (class_304 existing : field_1839)
        if (existing == key) {
          found = true;
          break;
        }
      if (!found) {
        field_1839 = Arrays.copyOf(field_1839, field_1839.length + 1);
        field_1839[field_1839.length - 1] = key;
      }
    }
  }
}
