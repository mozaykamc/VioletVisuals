package ua.violet;

import static ua.violet.Ink.*;
import static ua.violet.Opt.*;

import java.util.*;
import net.minecraft.*;
import ua.nameprotect.SettingsScreen;

public final class VisualMenu extends class_437 {
  static final String[] tabs = {
    "Интерфейс",
    "Небо",
    "Сезоны",
    "Цель",
    "Персонаж",
    "Движение",
    "Цвет",
    "Стиль HUD",
    "Бой",
    "Виджеты",
    "Качество",
    "Профили"
  };
  static final int[] order = {0, 9, 7, 8, 3, 4, 5, 1, 2, 6, 10, 11};
  final class_437 parent;
  final float[] anim = new float[Opt.values().length], hover = new float[anim.length];
  final ArrayList<Opt> rows = new ArrayList<>();
  static int previous;
  int pending = -1;
  String status = "", term = "";
  final boolean[] occupied = new boolean[3];
  int page, left, top, w, h, n, row, side, cw, step;
  float scroll, desired, highlight = -1;
  Opt drag;
  int dragX;
  long start = System.nanoTime(), last = start;
  boolean fail;
  class_342 search;

  public VisualMenu(class_437 p) {
    super(class_2561.method_43470("Violet"));
    parent = p;
    for (var o : Opt.values()) anim[o.ordinal()] = o.v;
    for (int i = 0; i < 3; i++) occupied[i] = java.nio.file.Files.exists(Profiles.path(i));
    select(previous);
  }

  @Override
  protected void method_25426() {
    w = Math.min(522, field_22789 - 12);
    h = Math.min(326, field_22790 - 10);
    left = (field_22789 - w) / 2;
    top = (field_22790 - h) / 2;
    side = Math.min(109, w / 4 + 3);
    step = (h - 70) / 12;
    cw = (w - side - 25) / 2;
    n = Math.min(6, (h - 73) / 35);
    row = Math.min(44, (h - 73) / n);
    search =
        new class_342(
            field_22793,
            left + side + 29,
            top + 14,
            w - side - 68,
            13,
            class_2561.method_43470("Поиск"));
    search.method_1858(false);
    search.method_1868(WHITE);
    search.method_1880(42);
    search.method_1852(term);
    search.method_1863(
        s -> {
          term = s;
          filter();
        });
    method_37063(search);
    filter();
  }

  static String desc(Opt o) {
    return switch (o) {
      case FRIENDS -> ".friend add Ник";
      case ITEM -> ".vv item Название";
      case HISTORY -> ".vv find Текст";
      case INFO -> "Имя, FPS и задержка";
      case CLOCK -> "Время на компьютере";
      case ARMOR -> "Экипировка и прочность";
      case EFFECTS -> "Зелья и время действия";
      case CD -> "Секунды на предметах";
      case BAR -> "Оформление слотов";
      case AIM -> "Метка в центре экрана";
      case KEYSHOW -> "Клавиши и клики в секунду";
      case BINDS -> "Удерживаемые клавиши";
      case TABLE -> "Активные перезарядки";
      case CARD -> "Здоровье после атаки";
      case NOTIFY -> "Всплывающие сообщения";
      case SKY -> "Локальное время и цвет";
      case SNOW -> "Кристаллы в обычном мире";
      case CYCLE -> "Плавная смена времени";
      case TARGET -> "Только в поле зрения";
      case FIRST -> "Шляпа при взгляде вверх";
      case TRAIL -> "Лента за персонажем";
      case GRID -> "Границы ячеек";
      case COORD -> "Положение XYZ";
      case VELOCITY -> "Блоков в секунду";
      case COMPASS -> "Стороны света";
      case SESSION -> "С момента входа";
      case JUMP -> "Волны под ногами";
      case HAND -> "Взмах основной руки";
      case HIT -> "В момент атаки";
      default -> o.on() ? "Включено" : "Выключено";
    };
  }

  static String tags(Opt o) {
    return switch (o) {
      case INFO -> "watermark fps пинг ник";
      case CARD -> "targethud таргет";
      case EFFECTS -> "potions зелья";
      case BINDS -> "keybinds бинды";
      case CD, TABLE -> "cooldowns кулдауны";
      case INV -> "inventory сумка";
      case ARMOR -> "armor броня";
      case NOTIFY -> "notifications";
      case AIM -> "crosshair";
      case KEYSHOW -> "keystrokes";
      default -> "";
    };
  }

  static String title(int p){
    if(p==3&&!Feature.targetesp.available())return "Частицы";
    if(p==2&&!Feature.seasons.available())return "Мир";
    if(p==1&&!Feature.sky.available())return "Мир";
    return tabs[p];
  }
  void filter() {
    rows.clear();
    desired = scroll = 0;
    drag = null;
    String q = term.strip().toLowerCase(Locale.ROOT);
    for (var o : Opt.values())
      if (o.page >= 0 && Feature.allowed(o)
          && (q.isEmpty()
              ? o.page == page
              : (o.label + " " + title(o.page) + " " + tags(o) + " " + o.name())
                  .toLowerCase(Locale.ROOT)
                  .contains(q))) rows.add(o);
  }

  void select(int i) {
    pending = -1;
    status = "";
    page = previous = i;
    term = "";
    if (search != null) {
      search.method_1852("");
      search.method_25365(false);
    }
    filter();
  }

  int yrow(int index) {
    return top + 46 + (index / 2) * row - Math.round(scroll * row);
  }

  int col(int index) {
    return left + side + 9 + (index % 2) * (cw + 7);
  }

  int maxScroll() {
    return Math.max(0, (rows.size() + 1) / 2 - n);
  }

  boolean profiles() {
    return page == 11 && term.isBlank();
  }

  @Override
  public void method_25420(class_332 d, int x, int y, float t) {
    d.method_25296(0, 0, field_22789, field_22790, 0x43051124, 0x82050814);
  }

  @Override
  public void method_25394(class_332 d, int mx, int my, float dt) {
    long now = System.nanoTime();
    double seconds = Math.min(.12, (now - last) * 1e-9);
    last = now;
    int x = left, y = top, r = x + w, a = x + side + 9, accent = ac(), alpha = GLASS.v * 255 / 100;
    var m = d.method_51448();
    m.pushMatrix();
    m.translate(0, (float) (10 * Math.exp(-(now - start) * 2.4e-8)));
    shadow(d, x, y, w, h, 0xb0000414);
    box(d, x, y, w, h, 10, (alpha << 24) | 0x080d18);
    box(d, x + 1, y + 1, side - 1, h - 2, 9, 0x99151e30);
    Dash.logo(d, x + 9, y + 7, 19);
    text(d, "Violet", x + 32, y + 11, 11, WHITE, true);
    int selected = 0;
    for (int i = 0; i < 12; i++) if (order[i] == page) selected = i;
    highlight = highlight < 0 ? selected : approach(highlight, selected, seconds, rate());
    if (term.isBlank())
      box(
          d,
          x + 5,
          y + 30 + Math.round(highlight * step),
          side - 10,
          step - 1,
          4,
          (accent & 0xffffff) | 0x30000000);
    for (int i = 0; i < 12; i++) {
      int yy = y + 30 + i * step, k = order[i];
      boolean sel = k == page && term.isBlank();
      boolean over = mx > x && mx < x + side && my >= yy && my < yy + step;
      int c = sel ? accent : over ? WHITE : SOFT;
      icon(d, k, x + 10, yy + (step - 11) / 2, 11, c);
      text(d, title(k), x + 25, yy + (step - 8) / 2, 8, c, sel);
    }
    if(Layout.accessible())box(d, x + 5, y + h - 37, side - 10, 15, 4, 0x282f70bf);
    if(Layout.accessible())head(d, "Двигать HUD", x + 10, y + h - 34, accent);
    if(Feature.nameprotect.available())label(d, "Ник и донат", x + 10, y + h - 16, SOFT);
    box(d, a, y + 7, w - side - 42, 21, 6, 0x991e293d);
    icon(d, 12, a + 5, y + 12, 11, SOFT);
    if (term.isEmpty() && !search.method_25370()) label(d, "Поиск настроек", a + 21, y + 13, MUTED);
    icon(d, 21, r - 22, y + 11, 12, SOFT);
    super.method_25394(d, mx, my, dt);
    head(d, term.isBlank() ? title(page) : "Найдено  " + rows.size(), a + 1, y + 33, WHITE);
    if(Feature.friends.available()&&page==0&&term.isBlank())head(d,"Список друзей",r-82,y+33,accent);
    if (profiles()) {
      for (int i = 0; i < 3; i++) {
        int yy = y + 49 + i * 38;
        box(d, a, yy, r - a - 9, 33, 6, 0xbd1a2335);
        head(d, "Профиль " + (i + 1), a + 6, yy + 6, WHITE);
        label(d, occupied[i] ? "Сохранён" : "Пусто", a + 6, yy + 18, SOFT);
        label(d, pending == i ? "Заменить?" : "Сохранить", r - 138, yy + 12, accent);
        label(d, "Загрузить", r - 71, yy + 12, occupied[i] ? accent : MUTED);
      }
      label(d, "Отменить загрузку", a + 5, y + 173, Profiles.undo == null ? MUTED : accent);
      label(d, status, a + 5, y + 189, WHITE);
    } else {
      if (!Feature.restricted() && term.isBlank() && page == 7) {
        label(d, "Чистый", r - 132, y + 33, accent);
        label(d, "Лёгкий", r - 88, y + 33, accent);
        label(d, "Стекло", r - 44, y + 33, accent);
      }
      if (term.isBlank() && page == 6)
        for (int k = 0; k < 4; k++)
          dot(d, r - 80 + k * 17, y + 31, 11, 0xff000000 | palettes[k][0]);
      scroll = approach(scroll, desired, seconds, rate());
      if (rows.isEmpty()) label(d, "Попробуй другое название", a + 3, y + 60, SOFT);
      d.method_44379(a, y + 46, r - 5, y + 46 + n * row);
      for (int i = 0; i < rows.size(); i++) {
        int yy = yrow(i), u = col(i);
        if (yy + row <= y + 46 || yy >= y + 46 + n * row) continue;
        Opt o = rows.get(i);
        int k = o.ordinal();
        boolean over = mx >= u && mx < u + cw && my >= yy && my < yy + row - 5;
        hover[k] = approach(hover[k], over ? 1 : 0, seconds, rate());
        anim[k] = approach(anim[k], o.v, seconds, rate());
        int bg = (0xb7000000 | (mix(0x182233, 0x293954, hover[k]) & 0xffffff));
        box(d, u, yy, cw, row - 5, 6, bg);
        int mid = yy + row - 18;
        int avail = cw - (o.slider() ? 39 : o.modes.length > 0 ? 12 : 32);
        head(d, trim(o.label, avail, 8, true), u + 7, yy + 5, WHITE);
        if (o.slider()) {
          right(d, "" + o.v, u + cw - 7, yy + 5, accent);
          int pos = Math.round((cw - 18) * (anim[k] - o.min) / (o.max - o.min));
          d.method_25294(u + 9, mid + 3, u + cw - 9, mid + 5, 0xff39465d);
          if (pos > 0) d.method_25294(u + 9, mid + 3, u + 9 + pos, mid + 5, accent);
          dot(d, u + 6 + pos, mid + 1, 6, WHITE);
        } else if (o.modes.length > 0) {
          label(d, o.modes[o.v], u + 7, mid, accent);
          right(d, "→", u + cw - 8, mid, SOFT);
        } else {
          text(d, trim(desc(o), cw - 14, 7, false), u + 7, mid, 7, SOFT, false);
          box(d, u + cw - 24, yy + 5, 18, 9, 4, mix(0x39465a, accent, anim[k]));
          dot(d, u + cw - 23 + Math.round(9 * anim[k]), yy + 6, 7, WHITE);
        }
      }
      d.method_44380();
      if (maxScroll() > 0) {
        int len = n * row, bar = len * n / (n + maxScroll());
        int v = y + 46 + Math.round((len - bar) * scroll / maxScroll());
        box(d, r - 5, v, 2, bar, 1, accent);
      }
      if (term.isBlank()) label(d, "Сброс раздела", r - 122, y + h - 17, SOFT);
    }
    if (fail) label(d, "Ошибка записи", a, y + h - 17, 0xffff9988);
    box(d, r - 49, y + h - 22, 41, 17, 5, 0x352f94ff);
    head(d, "Готово", r - 43, y + h - 18, accent);
    m.popMatrix();
  }

  static final int[][] palettes = {
    {0xb792ff, 0x69c4ff}, {0x68e7c1, 0x8ca5ff}, {0xff9878, 0xf36ab4}, {0xf2f4ff, 0x95aac5}
  };

  static void applyPalette(int i) {
    int a = palettes[i][0], b = palettes[i][1];
    R.v = a >> 16;
    G.v = a >> 8 & 255;
    B.v = a & 255;
    R2.v = b >> 16;
    G2.v = b >> 8 & 255;
    B2.v = b & 255;
    COLOR.v = 1;
  }

  static void preset(int index) {
    int alpha = index == 0 ? 0 : index == 1 ? 22 : 57;
    OP.v = AOP.v = EOP.v = COP.v = IOP.v = alpha;
    DUR.v = index;
    FROST.v = index == 2 ? 1 : 0;
    PANEL.v = alpha;
    EMODE.v = 2 - index;
    GRID.v = index == 2 ? 1 : 0;
    BARS.v = index == 0 ? 0 : 1;
  }

  void save() {
    if(BUTTON.on())Social.ding("tap");
    sync();
    fail = !VioletVisuals.save();
  }

  void slide(double x) {
    drag.v =
        drag.min
            + (int)
                Math.round(Math.clamp((x - dragX - 9) / (cw - 18), 0., 1.) * (drag.max - drag.min));
    sync();
  }

  @Override
  public boolean method_25402(class_11909 e, boolean dbl) {
    int x = (int) e.comp_4798() - left, y = (int) e.comp_4799() - top;
    if (x < 0 || x >= w || y < 0 || y >= h) return false;
    if (x < side) {
      if (y >= h - 20) { if(Feature.nameprotect.available())field_22787.method_1507(new SettingsScreen(this)); }
      else if (y >= h - 39) { if(Layout.accessible())field_22787.method_1507(new Layout(this)); }
      else if (y >= 30 && (y - 30) / step < 12) select(order[(y - 30) / step]);
      return true;
    }
    if (y < 30) {
      if (x >= w - 30) {
        if (term.isEmpty()) method_25419();
        else search.method_1852("");
      } else {
        super.method_25402(e, dbl);
        method_25395(search);
        search.method_25365(true);
      }
      return true;
    }
    search.method_25365(false);
    if(Feature.friends.available()&&page==0&&term.isBlank()&&y>=30&&y<46&&x>=w-86){field_22787.method_1507(new FriendsScreen(this));return true;}
    if (y >= h - 24) {
      if (x >= w - 52) method_25419();
      else if (!profiles() && term.isBlank() && x >= w - 127) {
        for (var o : rows) o.v = o.def;
        save();
      }
      return true;
    }
    if (profiles()) {
      y -= 18;
      try {
        if (y >= 147 && y < 169 && Profiles.revert()) {
          save();
          status = "Восстановлено";
        }
        if (y >= 31 && y < 145 && (y - 31) % 38 < 33 && x >= w - 143) {
          int i = (y - 31) / 38;
          if (x >= w - 76) {
            if (!occupied[i]) {
              status = "Сначала сохраните профиль";
              return true;
            }
            Profiles.load(Profiles.path(i));
            save();
            status = "Загружен профиль " + (i + 1);
          } else {
            if (occupied[i] && pending != i) {
              pending = i;
              status = "Нажмите ещё раз для замены";
              return true;
            }
            Profiles.save(Profiles.path(i));
            occupied[i] = true;
            status = "Сохранён профиль " + (i + 1);
          }
          pending = -1;
          Dash.notifyUser(status);
        }
      } catch (Exception err) {
        status = "Ошибка файла профиля";
      }
      return true;
    }

    if (y < 46) {
      if (term.isBlank() && page == 6 && x >= w - 80 && x < w - 12) {
        applyPalette((x - w + 80) / 17);
        save();
      }
      if (!Feature.restricted() && term.isBlank() && page == 7 && x >= w - 134) {
        preset(x < w - 90 ? 0 : x < w - 48 ? 1 : 2);
        save();
      }
      return true;
    }
    if (y >= 46 + n * row) return false;
    for (int i = 0; i < rows.size(); i++) {
      int dx = x + left - col(i), dy = y + top - yrow(i);
      if (dx < 0 || dx >= cw || dy < 0 || dy >= row - 5) continue;
      Opt o = rows.get(i);
      if (o.slider()) {
        drag = o;
        dragX = col(i);
        slide(e.comp_4798());
      } else {
        o.v = Math.floorMod(o.v + (e.method_74245() == 1 ? -1 : 1), o.max + 1);
        save();
        if (o == SOUND) Dash.sound();
        Dash.notifyUser(
            o.label + "  " + (o.modes.length > 0 ? o.modes[o.v] : o.on() ? "Вкл" : "Выкл"));
      }
      return true;
    }
    return false;
  }

  @Override
  public boolean method_25403(class_11909 e, double a, double b) {
    if (drag == null) return super.method_25403(e, a, b);
    slide(e.comp_4798());
    return true;
  }

  @Override
  public boolean method_25406(class_11909 e) {
    if (drag != null) {
      drag = null;
      save();
    }
    return true;
  }

  @Override
  public boolean method_25401(double x, double y, double a, double b) {
    if (x < left + side) {
      int i = 0;
      while (i < 11 && order[i] != page) i++;
      select(order[Math.floorMod(i - (int) Math.signum(b), 12)]);
    } else desired = Math.clamp(desired - (float) Math.signum(b), 0, maxScroll());
    return true;
  }

  @Override
  public void method_25419() {
    save();
    field_22787.method_1507(parent);
  }

  @Override
  public boolean method_25421() {
    return false;
  }
}
