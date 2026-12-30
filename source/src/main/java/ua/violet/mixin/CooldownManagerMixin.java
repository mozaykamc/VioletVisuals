package ua.violet.mixin;

import java.util.Map;
import net.minecraft.class_1796; // ItemCooldownManager
import net.minecraft.class_1799; // ItemStack
import net.minecraft.class_2960; // Identifier
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import ua.violet.CooldownEntryView;
import ua.violet.CooldownView;

@Mixin(value = class_1796.class, remap = false)
public abstract class CooldownManagerMixin implements CooldownView {
  @Shadow @Final private Map<class_2960, ?> field_8024;
  @Shadow private int field_8025;

  public void violet$collect(ua.violet.CombatHud.Sink sink) {
    if (field_8024.isEmpty()) return;
    for (var row : field_8024.entrySet()) {
      if (row.getValue() instanceof CooldownEntryView e && e.violet$endTick() > field_8025)
        sink.add(
            row.getKey(),
            e.violet$endTick() - field_8025,
            Math.max(1, e.violet$endTick() - e.violet$startTick()));
    }
  }

  @Shadow
  public abstract class_2960 method_62836(class_1799 stack);

  @Override
  public int violet$remaining(class_1799 stack) {
    if (field_8024.isEmpty() || stack == null || stack.method_7960()) return 0;
    Object value = field_8024.get(method_62836(stack));
    return value instanceof CooldownEntryView entry
        ? Math.max(0, entry.violet$endTick() - field_8025)
        : 0;
  }
}
