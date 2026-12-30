package ua.violet;

import java.util.*;
public enum Feature {
  zoom,
  targetesp,
  targethud,
  hitparticles,
  hitsound,
  hitmarker,
  damage,
  combo,
  totemcounter,
  pearlcounter,
  combattimer,
  potionwarning,
  lowhp,
  attackindicator,
  friends,
  mentions,
  chatsound,
  chathistory,
  chattime,
  itemstyler,
  inventoryhud,
  cooldowns,
  armorhud,
  effects,
  watermark,
  coords,
  speed,
  compass,
  session,
  keystrokes,
  keybinds,
  notifications,
  hotbar,
  crosshair,
  monitor,
  fpsgraph,
  pinggraph,
  statistics,
  pet,
  wings,
  halo,
  crown,
  crystals,
  chinahat,
  trails,
  jumpcircles,
  hands,
  totemanimation,
  eating,
  cameratilt,
  bobbing,
  footsteps,
  steps,
  water,
  seasons,
  weather,
  ambientparticles,
  ambientsounds,
  sky,
  fog,
  performance,
  visualmenu,
  nameprotect;

  public static final List<String> IDS=Arrays.stream(values()).map(Enum::name).toList();
  private static volatile Set<Feature> blocked=Set.of();

  public static Feature of(Opt o){
    return switch(o){
      case ZOOM, WHEEL, POWERZOOM -> zoom;
      case TARGET, MODE, RADIUS, RATE, DOT -> targetesp;
      case CARD -> targethud;
      case HIT, KIND, NUM, POWER -> hitparticles;
      case SOUND, VOLUME -> hitsound;
      case MARK -> hitmarker;
      case DMG -> damage;
      case COMBO -> combo;
      case TOTEMS -> totemcounter;
      case PEARLS -> pearlcounter;
      case COMBAT, SECONDS -> combattimer;
      case POTWARN -> potionwarning;
      case LOWHP -> lowhp;
      case ARC -> attackindicator;
      case FRIENDS, MIDDLE, ROSTER -> friends;
      case MENTION -> mentions;
      case CHIME -> chatsound;
      case HISTORY -> chathistory;
      case CLOCKCHAT -> chattime;
      case ITEM -> itemstyler;
      case INV, GRID, SCALE, VX, VY -> inventoryhud;
      case CD, TABLE, BARS, COP, ROWS, TX, TY, ZOOM5 -> cooldowns;
      case ARMOR, DUR, AOP, WARN, AX, AY, ZOOM1 -> armorhud;
      case EFFECTS, EMODE, EOP, EX, EY, ZOOM2 -> effects;
      case INFO, CLOCK, OP, IX, IY, ZOOM0 -> watermark;
      case COORD, PRECISE, DIGITS -> coords;
      case VELOCITY, SMART -> speed;
      case COMPASS -> compass;
      case SESSION -> session;
      case KEYSHOW, PX7, PY7, ZOOM7 -> keystrokes;
      case BINDS, PX8, PY8, ZOOM8 -> keybinds;
      case NOTIFY, ISLAND, PX9, PY9, ZOOM9 -> notifications;
      case BAR, STYLEBAR, BX, BY, ZOOM3 -> hotbar;
      case AIM, SHAPE, SIZE -> crosshair;
      case MONITOR -> monitor;
      case FPSLINE -> fpsgraph;
      case PINGLINE -> pinggraph;
      case STATS -> statistics;
      case PET, PETSIDE, PETSPACE, PETHEIGHT, PETPACE, PETSIZE -> pet;
      case WINGS -> wings;
      case HALO -> halo;
      case CROWN -> crown;
      case CRYSTAL -> crystals;
      case HAT, HIGH, WIDE, FIRST, TRANS -> chinahat;
      case TRAIL, ARROW, LEN, FADE -> trails;
      case JUMP, WAVE, EXPAND, LIFE -> jumpcircles;
      case HAND, OFFHAND, OX, OY, OZ, STYLE, SPEED, X, Y, Z -> hands;
      case TOTEMFX, TSIZE, TPOS -> totemanimation;
      case EAT -> eating;
      case TILT -> cameratilt;
      case BOB, DEPTH -> bobbing;
      case STEPSFX, ECHO -> footsteps;
      case STEPS -> steps;
      case WATER, BUBBLE -> water;
      case SEASON, TINT, TINTICE, BREATH, TRACKS, THEMEUI -> seasons;
      case WEATHER, SNOW, COUNT, FLAKE, FALL, WIND, SPIN, ALPHA, DETAIL, FLAIR, SPLASH, DROPS -> weather;
      case AMB, AMOUNT, DRIFT, BLOOM -> ambientparticles;
      case WINDNOISE, BIRDS, NATUREVOL -> ambientsounds;
      case SKY, HOUR, THEME, STARS, SUNSET, CYCLE, DAYMIN, AURORA, METEOR -> sky;
      case FOG, FOGMIX, FOGR, FOGG, FOGB -> fog;
      case AFK, ADAPT, QUALITY -> performance;
      case GUIDES, PANELS, PLACEMENT, IMAGE, MENU, BUTTON, FROST, SMOOTH, GRAD, COLOR, R, G, B, R2, G2, B2, PULSE, GLASS, PANEL, IOP, PX6, PY6, ZOOM6, PX10, PY10, ZOOM10 -> visualmenu;
    };
  }
  public static boolean allowed(Opt o){return blocked.isEmpty() || !blocked.contains(of(o));}
  public static boolean restricted(){return !blocked.isEmpty();}
  public boolean available(){return !blocked.contains(this);}
  static void apply(Set<Feature> denied){blocked=Set.copyOf(denied);Opt.sync();}
}
