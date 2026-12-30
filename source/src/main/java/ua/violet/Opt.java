package ua.violet;

import java.util.Properties;

public enum Opt {
  FROST(7, "Заголовки HUD", 0),
  SMOOTH(7, "Плавность", 75, 0, 100),
  WINDNOISE(2,"Шум ветра",0),
  DROPS(2,"Звук дождя",0),
  BIRDS(2,"Птицы",0),
  STEPSFX(5,"Звук шагов",0),
  BUBBLE(5,"Под водой",0),
  ECHO(5,"Гул под землёй",0),
  NATUREVOL(2,"Громкость мира",20,0,100),
  DMG(8,"Изменение HP",0),
  COMBO(8,"Серия атак",0),
  AFK(10,"Пауза 3D в фоне",0),
  GRAD(6,"Тема",0,"Своя","Violet","Frost","Crimson","Minimal","Sakura","Aurora"),
  GUIDES(7,"Направляющие",0),
  ISLAND(9,"Уведомления сверху",0),
  MIDDLE(0,"Друг на СКМ",0),
  ROSTER(0,"Вход друзей",0),
  WHEEL(5,"Колесо зума",0),
  TILT(5,"Наклон камеры",0),
  BOB(5,"Своя качка",0),
  DEPTH(5,"Сила качки",35,0,100),
  EAT(5,"Анимация еды",0),
  OFFHAND(5,"Вторая рука",0),
  OX(5,"Вторая X",0,-60,60),
  OY(5,"Вторая Y",0,-60,60),
  OZ(5,"Вторая Z",0,-60,60),
  TOTEMFX(5,"Тотем",0,"Выкл","Плавный","Поворот"),
  TSIZE(5,"Размер тотема",65,20,130),
  TPOS(5,"Высота тотема",0,-60,60),
  TINTICE(2,"Мороз",0),
  AURORA(1,"Сияние",0),
  METEOR(1,"Звездопад",0),
  BREATH(2,"Пар дыхания",0),
  TRACKS(2,"Следы шагов",0),
  SEASON(2,"Сезон",0,"Выкл","Зима","Весна","Лето","Осень","По дате"),
  TINT(2,"Листва и трава",0),
  WEATHER(2,"Осадки",0,"Выкл","По сезону","Дождь","Снег"),
  BLOOM(2,"Частицы сезона",0),
  SPLASH(2,"Брызги дождя",0),
  FLAIR(2,"Капли на экране",0),
  ADAPT(10,"Автонагрузка",0),
  PANELS(0,"Стиль экранов",0),
  PLACEMENT(0,"Стартовое меню",0,"Выкл","Стекло","Слева","По центру"),
  IMAGE(0,"Фон из РП",0),
  MENU(0,"Фон меню",0),
  THEMEUI(6,"Цвет сезона",0),
  PRECISE(9,"Плавные XYZ",0),
  DIGITS(9,"Знаков XYZ",2,0,3),
  SMART(9,"Скрыть 0 BPS",0),
  MONITOR(9,"Время отрисовки",0),
  PINGLINE(9,"График пинга",0),
  FPSLINE(9,"График FPS",0),
  STATS(9,"Путь и урон",0),
  FRIENDS(0,"Друзья",0),
  MENTION(0,"Упоминания",0),
  CHIME(0,"Звук чата",0),
  HISTORY(0,"Журнал чата",0),
  CLOCKCHAT(0,"Время в чате",0),
  BUTTON(0,"Звук меню",0),
  ITEM(0,"Рамка предмета",0),
  PET(4,"Питомец",0,"Выкл","Дрон","Призрак","Кит","Ангел","Дракон"),
  PETSIDE(4,"Сторона",0,"Справа","Слева"),
  PETSPACE(4,"Дистанция",105,75,165),
  PETHEIGHT(4,"Высота спутника",124,65,210),
  PETPACE(4,"Темп питомца",100,30,160),
  PETSIZE(4,"Размер спутника",100,40,170),
  WINGS(4,"Крылья",0),
  HALO(4,"Нимб",0),
  CROWN(4,"Корона",0),
  CRYSTAL(4,"Кристаллы",0),
  ZOOM(5,"Зум на C",0),
  POWERZOOM(5,"Зум, кратность",3,2,8),
  STEPS(5,"Пыль шагов",0),
  WATER(5,"Всплеск воды",0),
  TOTEMS(8,"Тотемы",0),
  PEARLS(8,"Жемчуг",0),
  COMBAT(8,"Таймер боя",0),
  POTWARN(8,"Конец эффекта",0),
  LOWHP(8,"Мало здоровья",0),
  MARK(8,"Метка атаки",0),
  ARC(8,"Готовность удара",0),
  INFO(0, "Логотип и FPS", 0),
  CLOCK(0, "Часы", 0),
  STYLEBAR(0, "Стиль слотов", 1, "Классика", "Стекло", "Острова", "Линия"),
  COORD(9, "Координаты", 0),
  VELOCITY(9, "Скорость", 0),
  COMPASS(9, "Направление", 0),
  SESSION(9, "Время игры", 0),
  KEYSHOW(9, "WASD и CPS", 0),
  BINDS(9, "Активные клавиши", 0),
  NOTIFY(9, "Уведомления", 0),
  PANEL(9, "Фон виджетов", 58, 0, 100),
  CARD(8, "Карточка цели", 0),
  SOUND(8, "Звук атаки", 0, "Выкл", "Колокол", "Стекло", "Щелчок"),
  VOLUME(8, "Громкость", 28, 0, 100),
  QUALITY(10, "Качество", 1, "FPS", "Баланс", "Красота"),
  GLASS(10, "Фон меню", 82, 45, 100),
  AMB(10, "Частицы", 0, "Выкл", "Светлячки", "Листья", "Звёзды", "Снежинки"),
  AMOUNT(10, "Количество", 90, 10, 280),
  DRIFT(10, "Скорость", 70, 10, 180),
  SUNSET(1, "Свечение", 80, 0, 100),
  CYCLE(1, "Смена суток", 0),
  DAYMIN(1, "Цикл, мин", 15, 2, 60),

  PX6(-1, "", 12, 0, 1000),
  PY6(-1, "", 112, 0, 1000),
  PX7(-1, "", 990, 0, 1000),
  PY7(-1, "", 485, 0, 1000),
  PX8(-1, "", 985, 0, 1000),
  PY8(-1, "", 235, 0, 1000),
  PX9(-1, "", 15, 0, 1000),
  PY9(-1, "", 720, 0, 1000),
  PX10(-1, "", 510, 0, 1000),
  PY10(-1, "", 697, 0, 1000),
  ZOOM0(-1, "", 100, 50, 150),
  ZOOM1(-1, "", 100, 50, 150),
  ZOOM2(-1, "", 100, 50, 150),
  ZOOM3(-1, "", 100, 50, 150),
  ZOOM5(-1, "", 100, 50, 150),
  ZOOM6(-1, "", 100, 50, 150),
  ZOOM7(-1, "", 100, 50, 150),
  ZOOM8(-1, "", 100, 50, 150),
  ZOOM9(-1, "", 100, 50, 150),
  ZOOM10(-1, "", 100, 50, 150),
  ARMOR(0, "Прочность брони", 0),
  EFFECTS(0, "Эффекты", 0),
  CD(0, "КД на предметах", 0),
  BAR(0, "Хотбар", 0),
  AIM(0, "Прицел", 0),
  SHAPE(0, "Форма", 0, "Крест", "Точка", "Плюс"),
  SIZE(0, "Размер", 5, 2, 10),
  OP(7, "Фон FPS", 0, 0, 100),
  AOP(7, "Фон брони", 0, 0, 100),
  EOP(7, "Фон эффектов", 0, 0, 100),
  IOP(7, "Фон сумки", 18, 0, 100),
  COP(7, "Фон таймеров", 0, 0, 100),
  DUR(7, "Броня", 1, "Только иконки", "Полоски", "Проценты"),
  EMODE(7, "Эффекты", 1, "Названия", "Иконка и время", "Только иконки"),
  WARN(7, "Порог износа", 15, 0, 50),
  INV(8, "Инвентарь", 0, "Выкл", "В бою", "Всегда"),
  SECONDS(8, "В бою, сек", 12, 3, 40),
  SCALE(8, "Масштаб, %", 80, 55, 120),
  GRID(8, "Сетка слотов", 0),
  TABLE(8, "Таблица КД", 0),
  BARS(8, "Прогресс КД", 0),
  ROWS(8, "Строк КД", 4, 1, 8),
  VX(-1, "", 980, 0, 1000),
  VY(-1, "", 40, 0, 1000),
  TX(-1, "", 12, 0, 1000),
  TY(-1, "", 630, 0, 1000),
  SKY(1, "Своё небо", 0),
  HOUR(1, "Время суток", 0, 0, 23),
  THEME(1, "Палитра", 0, "Полярная", "Сиреневая"),
  STARS(1, "Звёзды", 77, 0, 100),
  FOG(1, "Цвет тумана", 0),
  FOGMIX(1, "Сила оттенка", 65, 0, 100),
  FOGR(1, "Туман R", 47, 0, 255),
  FOGG(1, "Туман G", 59, 0, 255),
  FOGB(1, "Туман B", 100, 0, 255),
  SNOW(2, "Снегопад", 0),
  COUNT(2, "Снежинки", 320, 40, 900),
  FLAKE(2, "Размер", 100, 35, 220),
  FALL(2, "Скорость", 100, 15, 250),
  WIND(2, "Ветер", 25, -100, 100),
  SPIN(2, "Вращение", 45, 0, 150),
  ALPHA(2, "Яркость", 75, 10, 100),
  DETAIL(2, "Рисунок", 0, "Кристаллы", "Хлопья", "Смешанный"),
  TARGET(3, "Видимая цель", 0),
  MODE(3, "Форма", 1, "Нимб", "Орбиты", "Бокс", "Под ногами"),
  RADIUS(3, "Радиус", 65, 25, 150),
  RATE(3, "Вращение", 100, 0, 300),
  DOT(3, "Размер частиц", 8, 2, 22),
  HIT(3, "Частицы атаки", 0),
  KIND(3, "Фигура", 1, "Сердце", "Звезда", "Молния", "Сфера"),
  NUM(3, "Количество", 8, 1, 24),
  POWER(3, "Разлёт", 100, 10, 240),
  HAT(4, "Коническая шляпа", 0),
  FIRST(4, "От первого лица", 0),
  HIGH(4, "Высота", 24, 5, 65),
  WIDE(4, "Радиус", 54, 25, 100),
  TRANS(4, "Непрозрачность", 55, 10, 100),
  TRAIL(4, "След игрока", 0),
  ARROW(4, "Свои стрелы", 0),
  LEN(4, "Длина следа", 14, 3, 36),
  FADE(4, "Затухание", 0),
  JUMP(5, "Круг прыжка", 0),
  WAVE(5, "Узор", 0, "Волна", "Двойной", "Сегменты"),
  EXPAND(5, "Скорость", 100, 30, 200),
  LIFE(5, "Длительность", 22, 8, 60),
  HAND(5, "Своя анимация", 0),
  STYLE(5, "Стиль", 0, "Smooth", "Block", "Spin"),
  SPEED(5, "Скорость взмаха", 100, 40, 240),
  X(5, "Рука X", 0, -60, 60),
  Y(5, "Рука Y", 0, -60, 60),
  Z(5, "Рука Z", 0, -60, 60),
  COLOR(6, "Режим", 1, "Статичный", "Градиент", "Пульсация"),
  R(6, "Первый R", 183, 0, 255),
  G(6, "Первый G", 146, 0, 255),
  B(6, "Первый B", 255, 0, 255),
  R2(6, "Второй R", 105, 0, 255),
  G2(6, "Второй G", 196, 0, 255),
  B2(6, "Второй B", 255, 0, 255),
  PULSE(6, "Скорость", 65, 0, 200),
  IX(-1, "", 10, 0, 1000),
  IY(-1, "", 12, 0, 1000),
  AX(-1, "", 985, 0, 1000),
  AY(-1, "", 780, 0, 1000),
  EX(-1, "", 10, 0, 1000),
  EY(-1, "", 270, 0, 1000),
  BX(-1, "", 500, 0, 1000),
  BY(-1, "", 1000, 0, 1000);
  public final int page, def, min, max;
  public final String label;
  public final String[] modes;
  public volatile int v;

  Opt(int p, String l, int d) {
    this(p, l, d, 0, 1);
  }

  Opt(int p, String l, int d, String... m) {
    this(p, l, d, 0, m.length - 1, m);
  }

  Opt(int p, String l, int d, int lo, int hi, String... m) {
    page = p;
    label = l;
    v = def = d;
    min = lo;
    max = hi;
    modes = m;
  }

  public boolean on() {
    return v != 0 && Feature.allowed(this);
  }

  public boolean slider() {
    return modes.length == 0 && max > 1;
  }

  public static void load(Properties p) {
    for (var o : values()) {
      try {
        o.v = Math.clamp(Integer.parseInt(p.getProperty(o.name(), "" + o.def)), o.min, o.max);
      } catch (NumberFormatException e) {
        o.v = o.def;
      }
    }
    if (!p.containsKey("FROST") && (p.containsKey("QUALITY"))) {
      FROST.v=1; if (!p.containsKey("QUALITY")
          || p.getProperty("R", "183").equals("183")
              && p.getProperty("G", "146").equals("146")
              && p.getProperty("B", "255").equals("255")) {
        R.v = 137;
        G.v = 178;
        B.v = 255;
        R2.v = 166;
        G2.v = 218;
        B2.v = 255;
      }
      OP.v = EOP.v = COP.v = AOP.v = 72;
      PANEL.v = 74;
      if (PY6.v == 935) PY6.v = 112;
      if (EY.v == 130) EY.v = 270;
      if (TY.v == 542) TY.v = 630;
      if (EMODE.v == 1) EMODE.v = 0;
      if (DUR.v == 1) DUR.v = 2;
    }
    if (!p.containsKey("AOP") && !p.isEmpty()) OP.v = 0;
    if (!p.containsKey("SKY") && p.containsKey("night")) {
      var c = VioletVisuals.config;
      SKY.v = c.night ? 1 : 0;
      SNOW.v = c.snowfall ? 1 : 0;
      ARMOR.v = c.armor ? 1 : 0;
      INFO.v = c.information ? 1 : 0;
      CD.v = c.cooldowns ? 1 : 0;
      EFFECTS.v = c.effects ? 1 : 0;
      AIM.v = c.crosshair ? 1 : 0;
      BAR.v = c.hotbar ? 1 : 0;
      THEME.v = c.skyTheme;
      SHAPE.v = c.crosshairShape;
      SIZE.v = 3 + c.crosshairSize * 2;
      COUNT.v = 160 + c.snowDensity * 160;
    }
    sync();
  }

  public static void store(Properties p) {
    for (var o : values()) p.setProperty(o.name(), "" + o.v);
  }

  public static void sync() {
    var c = VioletVisuals.config;
    c.night = SKY.on();
    c.snowfall = SNOW.on();
    c.information = INFO.on();
    c.armor = ARMOR.on();
    c.effects = EFFECTS.on();
    c.cooldowns = CD.on();
    c.crosshair = AIM.on();
    c.hotbar = BAR.on();
    c.crosshairShape = SHAPE.v;
    c.skyTheme = THEME.v;
  }

  public static int mix(int a, int b, double t) {
    int c = 0xff000000;
    for (int i = 0; i <= 16; i += 8)
      c |= (int) (((a >> i) & 255) * (1 - t) + ((b >> i) & 255) * t) << i;
    return c;
  }

  public static int tint(double k) {
    switch(GRAD.v){
      case 1:return 0xffbc9cff;case 2:return 0xff93caff;case 3:return 0xffff4568;case 4:return 0xffeff3ff;case 5:return 0xffff94c5;case 6:return mix(0x58f4bd,0xb498ff,.5+.5*Math.sin(k*6.28+System.nanoTime()*1e-9));default:break;
    }
    int a = R.v << 16 | G.v << 8 | B.v, b = R2.v << 16 | G2.v << 8 | B2.v;
    double s = System.nanoTime() * 1e-9 * PULSE.v * .025;
    return COLOR.v == 0
        ? a | 0xff000000
        : mix(a, COLOR.v == 1 ? b : 0x372843, .5 + .5 * Math.sin(s + k * 6.283));
  }
}
