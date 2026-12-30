package ua.nameprotect;

import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_5348;
import net.minecraft.class_5481;

public final class NameMaskTest {
  static int checks;

  static void eq(Object actual, Object expected) {
    checks++;
    if (!java.util.Objects.equals(actual, expected))
      throw new AssertionError("actual=" + actual + " expected=" + expected);
  }

  private static String plain(class_5481 text) {
    StringBuilder out = new StringBuilder();
    text.accept(
        (index, style, cp) -> {
          out.appendCodePoint(cp);
          return true;
        });
    return out.toString();
  }

  public static void main(String[] args) {
    var rule = new NameMask.Rule("RealNick", "Player", false);
    eq(NameMask.maskString("§a[RealNick] §fпривет", rule), "§a[Player] §fпривет");
    eq(NameMask.maskString("REALNICK RealNick realnick", rule), "Player Player Player");
    eq(
        NameMask.maskString("AnotherRealNick RealNick_2 XRealNick RealNick", rule),
        "AnotherRealNick RealNick_2 XRealNick Player");
    eq(NameMask.maskString("RealNick", rule), "Player");
    eq(NameMask.maskString("rEaLnIcK", new NameMask.Rule("RealNick", "Hidden", true)), "rEaLnIcK");
    eq(NameMask.maskString("§aReal§bNick §r!", rule), "§aPlayer§b §r!");
    eq(NameMask.maskString("No username here", rule), "No username here");
    eq(NameMask.maskString("🚀 RealNick!", rule), "🚀 Player!");
    eq(new NameMask.Rule("Player", "Player", false).alias(), "Hidden");
    eq(NameProtect.sanitize("  Alias\n  "), "Alias");
    var green = class_2583.field_24360.method_36139(0x00FF00);
    var blue = class_2583.field_24360.method_36139(0x0000FF);
    var rank = new NameMask.Rule("RealNick", "Player", false, "VIP", "Legend", true);
    eq(NameMask.maskString("[VIP] RealNick: Hi", rank), "[Legend] Player: Hi");
    eq(NameMask.maskString("[VIP] Other: RealNick", rank), "[VIP] Other: Player");
    eq(NameMask.maskString("VIP Other / VIP RealNick", rank), "VIP Other / Legend Player");
    eq(NameMask.maskString("VIP RealNick_2", rank), "VIP RealNick_2");
    eq(NameMask.maskString("§aVI§cP §bRealNick", rank), "§aLegend§c §bPlayer");
    eq(
        NameMask.maskString(
            "VIP RealNick", new NameMask.Rule("RealNick", "P", false, "VIP", "Hero", false)),
        "Hero RealNick");
    eq(
        NameMask.maskString(
            "VIP RealNick", new NameMask.Rule("RealNick", "P", false, "", "", true)),
        "VIP P");
    eq(
        NameMask.maskString(
            "[VIP+] » RealNick",
            new NameMask.Rule("RealNick", "Player", false, "VIP+", "KING", true)),
        "[KING] » Player");
    eq(
        plain(
            NameMask.maskOrdered(
                class_5481.method_30742(
                    class_5481.method_30747("[VI", green),
                    class_5481.method_30747("P] RealNick", blue)),
                rank)),
        "[Legend] Player");
    eq(
        NameMask.maskVisitable(class_5348.method_29430("[VIP] RealNick"), rank).getString(),
        "[Legend] Player");
    var wither = new NameMask.Rule("RealNick", "Player", false, "Wither", "Nova", true);
    eq(NameMask.maskString("Визер » RealNick", wither), "Nova » Player");
    eq(NameMask.maskString("[ᴡɪᴛʜᴇʀ] ┃ RealNick", wither), "[Nova] ┃ Player");
    eq(NameMask.maskString("ＷＩＴＨＥＲ • RealNick", wither), "Nova • Player");
    eq(NameMask.maskString("WITHER Other: RealNick", wither), "WITHER Other: Player");
    eq(NameMask.maskString("Wither Player", wither), "Nova Player");
    eq(NameMask.maskString("WitherMax RealNick", wither), "WitherMax Player");
    eq(NameMask.maskString("Wither ➜  RealNick", wither), "Nova ➜  Player");
    eq(
        NameMask.maskString(
            "Визер: RealNick",
            new NameMask.Rule("RealNick", "Player", false, "Wither", "Nova", false)),
        "Nova: RealNick");
    var board =
        class_2561
            .method_43470("Донат: ")
            .method_10852(class_2561.method_43470("Ви").method_10862(green))
            .method_10852(class_2561.method_43470("зер").method_10862(blue));
    eq(RankText.board(board, wither).getString(), "Донат: Nova");
    eq(board.getString(), "Донат: Визер");
    var chat =
        class_5481.method_30742(
            class_5481.method_30747("Wi", green), class_5481.method_30747("ther » RealNick", blue));
    var output = NameMask.maskOrdered(chat, wither);
    eq(plain(output), "Nova » Player");
    java.util.List<class_2583> styles = new java.util.ArrayList<>();
    output.accept(
        (idx, sty, cp) -> {
          styles.add(sty);
          return true;
        });
    eq(styles.get(0), class_2583.field_24360.method_36139(NameProtect.colorA));
    eq(styles.get(3), class_2583.field_24360.method_36139(NameProtect.colorB));
    eq(NameProtect.rgb("#12AD3F", 0), 0x12ad3f);
    eq(NameProtect.rgb("abcd", -1), -1);
    var original =
        class_5481.method_30742(
            class_5481.method_30747("[Real", green), class_5481.method_30747("Nick] hi", blue));
    var masked = NameMask.maskOrdered(original, rule);
    eq(plain(masked), "[Player] hi");
    eq(plain(original), "[RealNick] hi");
    eq(NameMask.maskOrdered(original, rule) == masked, true);
    StringBuilder allGreen = new StringBuilder();
    masked.accept(
        (i, style, cp) -> {
          if (style.equals(green)) allGreen.appendCodePoint(cp);
          return true;
        });
    eq(allGreen.toString(), "[Player");
    class_5348 text =
        class_2561
            .method_43470("Real")
            .method_10862(green)
            .method_10852(class_2561.method_43470("Nick world").method_10862(blue));
    eq(NameMask.maskVisitable(text, rule).getString(), "Player world");
    eq(text.getString(), "RealNick world");
    eq(NameMask.maskVisitable(class_5348.method_29430("§aReal§bNick"), rule).getString(), "Player");
    eq(plain(NameMask.maskOrdered(class_5481.method_30747("RealNick", green), rule)), "Player");
    System.out.println("Passed " + checks + " checks.");
  }
}
