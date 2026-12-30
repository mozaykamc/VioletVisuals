package ua.violet.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import ua.violet.CooldownEntryView;

@Mixin(targets = "net.minecraft.class_1796$class_1797", remap = false)
public abstract class CooldownEntryMixin implements CooldownEntryView {
  @Shadow @Final int comp_3084;
  @Shadow @Final int comp_3083;

  public int violet$startTick() {
    return comp_3083;
  }

  @Override
  public int violet$endTick() {
    return comp_3084;
  }
}
