package ua.nameprotect.mixin;

import net.minecraft.class_327; // TextRenderer
import net.minecraft.class_5348; // StringVisitable
import net.minecraft.class_5481; // OrderedText
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ua.nameprotect.NameMask;

@Mixin(value = class_327.class, remap = false)
public abstract class TextRendererMixin {
  // Main glyph preparation path is used by the GUI, tab list, scoreboard, tooltips, and world
  // labels.
  // Width/outline methods use the same replacement to keep layout and glyph outlines consistent.
  @ModifyVariable(
      method = {
        "method_71795(Lnet/minecraft/class_5481;FFIZZI)Lnet/minecraft/class_327$class_11465;",
        "method_30880(Lnet/minecraft/class_5481;)I",
        "method_37296(Lnet/minecraft/class_5481;FFIILorg/joml/Matrix4f;Lnet/minecraft/class_4597;I)V"
      },
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false)
  private class_5481 nameProtect$ordered(class_5481 text) {
    return ua.violet.Social.color(NameMask.maskOrdered(text));
  }

  @ModifyVariable(
      method = {
        "method_71796(Ljava/lang/String;FFIZI)Lnet/minecraft/class_327$class_11465;",
        "method_1727(Ljava/lang/String;)I"
      },
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false)
  private String nameProtect$string(String text) {
    return NameMask.maskString(text);
  }

  // Mask before the display text is measured, trimmed, or wrapped, so names don't leak if a
  // formatted name happens to straddle a line break. Raw editable String trimming stays untouched.
  @ModifyVariable(
      method = {
        "method_27525(Lnet/minecraft/class_5348;)I",
        "method_1714(Lnet/minecraft/class_5348;I)Lnet/minecraft/class_5348;",
        "method_44378(Lnet/minecraft/class_5348;I)I",
        "method_1728(Lnet/minecraft/class_5348;I)Ljava/util/List;",
        "method_72101(Lnet/minecraft/class_5348;I)Ljava/util/List;"
      },
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false)
  private class_5348 nameProtect$visitable(class_5348 text) {
    return NameMask.maskVisitable(text);
  }
}
