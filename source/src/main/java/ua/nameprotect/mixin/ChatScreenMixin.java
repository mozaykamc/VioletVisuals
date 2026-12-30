package ua.nameprotect.mixin;

import net.minecraft.class_408; // ChatScreen
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.nameprotect.LocalCommand;

@Mixin(value = class_408.class, remap = false)
public abstract class ChatScreenMixin {
  @Inject(
      method = "method_44056(Ljava/lang/String;Z)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false)
  private void nameProtect$localCommand(String text, boolean addToHistory, CallbackInfo ci) {
    if (ua.violet.Social.command(text) || LocalCommand.handle(text)) ci.cancel();
  }
}
