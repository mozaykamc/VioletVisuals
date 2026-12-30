package ua.nameprotect.mixin;

import net.minecraft.class_341; // ChatMessages
import net.minecraft.class_5348; // StringVisitable
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ua.nameprotect.NameMask;

/**
 * Change only the wrapped, visible copy. Chat signing, original messages, history and logs remain
 * unchanged.
 */
@Mixin(value = class_341.class, remap = false)
public abstract class ChatMessagesMixin {
  @ModifyVariable(
      method = "method_1850(Lnet/minecraft/class_5348;ILnet/minecraft/class_327;)Ljava/util/List;",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false)
  private static class_5348 nameProtect$chat(class_5348 text) {
    return NameMask.maskVisitable(text);
  }
}
