package ua.violet.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.class_2960; // Identifier
import net.minecraft.class_329; // InGameHud
import net.minecraft.class_332; // DrawContext
import net.minecraft.class_9779; // RenderTickCounter
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.violet.HotbarArt;
import ua.violet.Hud;
import ua.violet.VioletVisuals;

@Mixin(value = class_329.class, remap = false)
public abstract class HudMixin {
  @Inject(
      method = "method_1753(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V",
      at = @At("TAIL"),
      remap = false)
  private void violet$hud(class_332 draw, class_9779 tick, CallbackInfo ci) {
    Hud.render(draw);
  }

  @Inject(
      method = "method_1765(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false)
  private void violet$effects(class_332 draw, class_9779 tick, CallbackInfo ci) {
    if (Hud.effects(draw)) ci.cancel();
  }

  // Replace only the vanilla center sprite. Preserve spectator/camera checks and attack indicator.
  @Redirect(
      method = "method_1736(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V",
              ordinal = 0),
      remap = false)
  private void violet$crosshair(
      class_332 draw, RenderPipeline pipeline, class_2960 sprite, int x, int y, int w, int h) {
    if (VioletVisuals.config.crosshair) Hud.crosshair(draw, x, y, w, h);
    else draw.method_52706(pipeline, sprite, x, y, w, h);
  }

  @Inject(method = "method_1759", at = @At("HEAD"), remap = false)
  private void violet$move(class_332 d, class_9779 t, CallbackInfo ci) {
    var m = d.method_51448();
    m.pushMatrix();
    if (VioletVisuals.config.hotbar) {
      m.translate(ua.violet.Layout.x(d, 3), ua.violet.Layout.y(d, 3));
      m.scale(ua.violet.Layout.factor(3));
      m.translate(91 - d.method_51421() / 2, 23 - d.method_51443());
    }
  }

  @Inject(method = "method_1759", at = @At("RETURN"), remap = false)
  private void violet$restore(class_332 d, class_9779 t, CallbackInfo ci) {
    d.method_51448().popMatrix();
  }

  // Only replace the four hotbar background sprites, keep vanilla items, counts and timers.
  @Redirect(
      method = "method_1759(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V"),
      remap = false)
  private void violet$hotbar(
      class_332 draw, RenderPipeline pipeline, class_2960 sprite, int x, int y, int w, int h) {
    HotbarArt.draw(draw, pipeline, sprite, x, y, w, h);
  }

  @org.spongepowered.asm.mixin.injection.ModifyArg(
      method = "method_1757",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)V"),
      index = 1,
      remap = false)
  private net.minecraft.class_2561 violet$board(net.minecraft.class_2561 line) {
    return ua.nameprotect.RankText.board(line);
  }

  @org.spongepowered.asm.mixin.injection.ModifyArg(
      method = "method_1757",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/class_327;method_27525(Lnet/minecraft/class_5348;)I"),
      index = 0,
      remap = false)
  private net.minecraft.class_5348 violet$measureBoard(net.minecraft.class_5348 line) {
    return line instanceof net.minecraft.class_2561 t ? ua.nameprotect.RankText.board(t) : line;
  }
}
