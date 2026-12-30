package ua.nameprotect;

import java.util.Locale;

/** Commands are intercepted before ChatScreen can send a packet or add server command history. */
public final class LocalCommand {
  private LocalCommand() {}

  public enum Action {
    MENU,
    SET,
    ON,
    OFF,
    TOGGLE,
    STATUS,
    RESET,
    BAD
  }

  public record Parsed(Action action, String value) {}

  public static Parsed parse(String message) {
    if (message == null) return null;
    String trimmed = message.strip();
    String root = "/nameprotect";
    if (!trimmed.regionMatches(true, 0, root, 0, root.length())) return null;
    if (trimmed.length() == root.length()) return new Parsed(Action.MENU, "");
    if (!Character.isWhitespace(trimmed.charAt(root.length()))) return null;
    String rest = trimmed.substring(root.length()).strip();
    if (rest.isEmpty()) return new Parsed(Action.MENU, "");
    String lower = rest.toLowerCase(Locale.ROOT);
    return switch (lower) {
      case "on" -> new Parsed(Action.ON, "");
      case "off" -> new Parsed(Action.OFF, "");
      case "toggle" -> new Parsed(Action.TOGGLE, "");
      case "status" -> new Parsed(Action.STATUS, "");
      case "reset" -> new Parsed(Action.RESET, "");
      case "set" -> new Parsed(Action.BAD, "");
      default -> {
        if (lower.startsWith("set ")) {
          String alias = rest.substring(4).strip();
          yield alias.isEmpty() ? new Parsed(Action.BAD, "") : new Parsed(Action.SET, alias);
        }
        yield new Parsed(Action.SET, rest);
      }
    };
  }

  public static boolean handle(String message) {
    Parsed parsed = parse(message);
    if (parsed == null) return false;
    if (!ua.violet.Feature.nameprotect.available())return true;
    boolean enabled = NameProtect.enabled();
    String alias = NameProtect.alias();
    boolean saved;
    switch (parsed.action()) {
      case MENU -> NameProtect.requestSettings();
      case BAD -> NameProtect.feedback("Использование: /nameprotect set <ник>");
      case STATUS ->
          NameProtect.feedback(
              (enabled ? "Включён" : "Выключен") + "; ник: " + NameProtect.effectiveAlias());
      case SET, RESET, ON, OFF, TOGGLE -> {
        switch (parsed.action()) {
          case SET -> {
            alias = parsed.value();
            enabled = true;
          }
          case RESET -> {
            alias = "Player";
            enabled = true;
          }
          case ON -> enabled = true;
          case OFF -> enabled = false;
          case TOGGLE -> enabled = !enabled;
          default -> {}
        }
        saved = NameProtect.apply(enabled, alias, NameProtect.caseSensitive());
        NameProtect.feedback(
            (enabled ? "Включён. Ник: " + NameProtect.effectiveAlias() : "Выключен.")
                + (saved ? "" : " Настройки не удалось сохранить на диск."));
      }
    }
    return true;
  }
}
