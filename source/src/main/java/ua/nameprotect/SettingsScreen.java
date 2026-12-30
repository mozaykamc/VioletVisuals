package ua.nameprotect;

import net.minecraft.class_2561; // Text
import net.minecraft.class_332; // DrawContext
import net.minecraft.class_342; // TextFieldWidget
import net.minecraft.class_4185; // ButtonWidget
import net.minecraft.class_437; // Screen

/** Accessible settings with vanilla widgets; no resource-pack or Fabric API dependencies. */
public final class SettingsScreen extends class_437 {
  private final class_437 parent;
  private String first = NameProtect.hex(NameProtect.colorA),
      last = NameProtect.hex(NameProtect.colorB);
  private boolean draftEnabled;
  private boolean draftCase;
  private String draftAlias, real = NameProtect.rank, display = NameProtect.shown;
  private class_342 aliasField;
  private String notice = "";
  private int left, top, panelWidth;

  public SettingsScreen(class_437 parent) {
    super(class_2561.method_43470("Violet  /  Ник и донат"));
    this.parent = parent;
    draftEnabled = NameProtect.enabled();
    draftCase = NameProtect.caseSensitive();
    draftAlias = NameProtect.alias();
  }

  @Override
  protected void method_25426() {
    panelWidth = Math.min(260, field_22789 - 24);
    left = (field_22789 - panelWidth) / 2;
    top = Math.max(10, (field_22790 - 218) / 2);
    aliasField =
        new class_342(
            field_22793,
            left,
            top + 31,
            panelWidth,
            20,
            class_2561.method_43470("Отображаемый ник"));
    aliasField.method_1880(48);
    aliasField.method_1852(draftAlias);
    aliasField.method_1863(value -> draftAlias = value);
    method_37063(aliasField);
    method_37063(
        class_4185
            .method_46430(
                enabledLabel(),
                button -> {
                  draftEnabled = !draftEnabled;
                  button.method_25355(enabledLabel());
                })
            .method_46434(left, top + 61, panelWidth, 20)
            .method_46431());
    method_37063(
        class_4185
            .method_46430(
                caseLabel(),
                button -> {
                  draftCase = !draftCase;
                  button.method_25355(caseLabel());
                })
            .method_46434(left, top + 86, panelWidth, 20)
            .method_46431());
    int half = (panelWidth - 6) / 2;
    method_37063(
        class_4185
            .method_46430(class_2561.method_43470("Сохранить"), button -> save())
            .method_46434(left, top + 181, half, 20)
            .method_46431());
    method_37063(
        class_4185
            .method_46430(class_2561.method_43470("Отмена"), button -> method_25419())
            .method_46434(left + half + 6, top + 181, panelWidth - half - 6, 20)
            .method_46431());
    var from =
        new class_342(
            field_22793, left, top + 126, half, 20, class_2561.method_43470("Свой донат"));
    var to =
        new class_342(
            field_22793,
            left + half + 6,
            top + 126,
            half,
            20,
            class_2561.method_43470("Видимый донат"));
    from.method_1880(32);
    to.method_1880(32);
    from.method_1852(real);
    to.method_1852(display);
    from.method_1863(v -> real = v);
    to.method_1863(v -> display = v);
    method_37063(from);
    method_37063(to);
    var start =
        new class_342(field_22793, left, top + 158, half, 18, class_2561.method_43470("HEX 1"));
    var end =
        new class_342(
            field_22793, left + half + 6, top + 158, half, 18, class_2561.method_43470("HEX 2"));
    start.method_1880(7);
    end.method_1880(7);
    start.method_1852(first);
    end.method_1852(last);
    start.method_1863(v -> first = v);
    end.method_1863(v -> last = v);
    method_37063(start);
    method_37063(end);
    method_48265(aliasField);
  }

  private class_2561 enabledLabel() {
    return class_2561
        .method_43470("NameProtect: " + (draftEnabled ? "ВКЛ" : "ВЫКЛ"))
        .method_54663(draftEnabled ? 0x55FF55 : 0xFF5555);
  }

  private class_2561 caseLabel() {
    return class_2561.method_43470("Учитывать регистр: " + (draftCase ? "Да" : "Нет"));
  }

  private void save() {
    int a = NameProtect.rgb(first, -1), b = NameProtect.rgb(last, -1);
    if (a < 0 || b < 0) {
      notice = "HEX: 6 цифр, например BF91FF";
      return;
    }
    NameProtect.colorA = a;
    NameProtect.colorB = b;
    NameProtect.rank = NameProtect.clean(real);
    NameProtect.shown = NameProtect.clean(display);
    boolean saved = NameProtect.apply(draftEnabled, draftAlias, draftCase);
    if (saved) method_25419();
    else notice = "Применено, но не удалось сохранить файл.";
  }

  @Override
  public void method_25394(class_332 draw, int mouseX, int mouseY, float delta) {
    int mid = field_22789 / 2;
    draw.method_25303(field_22793, "Свой донат", left, top + 115, 0xffcfbbff);
    draw.method_25303(field_22793, "Видимый донат", mid + 3, top + 115, 0xffcfbbff);
    draw.method_27534(field_22793, method_25440(), mid, top, 0xFFFFFFFF);
    draw.method_27535(
        field_22793, class_2561.method_43470("Отображаемый ник"), left, top + 19, 0xFFE5E7EB);
    draw.method_25303(field_22793, "HEX 1", left, top + 147, 0xffeeeeee);
    draw.method_25303(field_22793, "HEX 2", mid + 3, top + 147, 0xffeeeeee);
    int a = NameProtect.rgb(first, 0xffffff), b = NameProtect.rgb(last, 0xffffff);
    for (int i = 0; i < 68; i++)
      draw.method_25294(
          mid - 76 + i, top + 149, mid - 75 + i, top + 154, ua.violet.Opt.mix(a, b, i / 67.));
    if (notice.isEmpty())
      draw.method_25303(field_22793, "Один цвет = одинаковые HEX", left, top + 205, 0xffd0c6ee);
    if (!notice.isEmpty())
      draw.method_27534(field_22793, class_2561.method_43470(notice), mid, top + 205, 0xFFFF7777);
    super.method_25394(draw, mouseX, mouseY, delta);
  }

  @Override
  public void method_25419() {
    field_22787.method_1507(parent);
  }

  @Override
  public boolean method_25421() {
    return false;
  }
}
