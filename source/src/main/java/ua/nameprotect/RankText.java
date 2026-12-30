package ua.nameprotect;

import net.minecraft.*;

// Map common server small caps and full-width forms without changing the rest of a line.
public final class RankText {
  private static final String SMALL = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘꞯʀꜱᴛᴜᴠᴡxʏᴢ";

  static char fold(char c) {
    if (c >= 0xff01 && c <= 0xff5e) c -= 0xfee0;
    int i = SMALL.indexOf(c);
    return i < 0 ? Character.toLowerCase(c) : (char) ('a' + i);
  }

  static boolean ignore(char c) {
    return Character.isSpaceChar(c)
        || Character.isWhitespace(c)
        || Character.getType(c) == Character.FORMAT
        || c == '\ufe0f';
  }

  static boolean word(char c) {
    return Character.isLetterOrDigit(c) || c == '_';
  }

  static int match(CharSequence s, int start, String key) {
    int n = exact(s, start, key);
    if (n >= 0) return n;
    if (key.equalsIgnoreCase("wither") || key.equalsIgnoreCase("визер")) {
      n = exact(s, start, "визер");
      if (n < 0) n = exact(s, start, "wither");
    }
    return n;
  }

  static int exact(CharSequence s, int start, String key) {
    if (key.isBlank()
        || start >= s.length()
        || ignore(s.charAt(start))
        || start > 0 && word(s.charAt(start - 1)) && word(key.charAt(0))) return -1;
    int j = start;
    for (int k = 0; k < key.length(); k++) {
      char c = key.charAt(k);
      if (ignore(c)) continue;
      while (j < s.length() && ignore(s.charAt(j))) j++;
      if (j == s.length() || fold(c) != fold(s.charAt(j++))) return -1;
    }
    if (j <= start || j < s.length() && word(s.charAt(j - 1)) && word(s.charAt(j))) return -1;
    return j;
  }

  static boolean owner(CharSequence s, int end, NameMask.Rule r) {
    for (int i = end; i < s.length() && i - end <= 36; i++) {
      char c = s.charAt(i);
      if (!word(c) || Character.isDigit(c)) continue;
      if (NameMask.tokenAt(s, r.original(), r.caseSensitive(), i)
          || r.hideName() && NameMask.tokenAt(s, r.alias(), r.caseSensitive(), i)) return true;
      return false;
    }
    return false;
  }

  public static class_2561 board(class_2561 label) {
    return board(label, NameProtect.rule());
  }

  static class_2561 board(class_2561 label, NameMask.Rule r) {
    if (r == null || r.rank().isBlank() || r.shown().isBlank()) return label;
    String text = label.getString();
    boolean found = false;
    for (int i = 0; i < text.length(); i++)
      if (match(text, i, r.rank()) > i) {
        found = true;
        break;
      }
    if (!found) return label;
    var result = class_2561.method_43470("");
    var masked =
        NameMask.maskVisitable(
            label,
            new NameMask.Rule(
                r.original(),
                r.alias(),
                r.caseSensitive(),
                r.rank(),
                r.shown(),
                r.hideName(),
                true));
    masked.<Void>method_27658(
        (style, part) -> {
          result.method_10852(class_2561.method_43470(part).method_10862(style));
          return java.util.Optional.empty();
        },
        class_2583.field_24360);
    return result;
  }
}
