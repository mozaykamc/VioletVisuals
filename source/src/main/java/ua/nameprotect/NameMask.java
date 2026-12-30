package ua.nameprotect;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import net.minecraft.class_2583; // Style
import net.minecraft.class_5223; // TextVisitFactory
import net.minecraft.class_5224; // CharacterVisitor
import net.minecraft.class_5348; // StringVisitable
import net.minecraft.class_5481; // OrderedText

/** Replaces the user's complete username in display text, while preserving surrounding styles. */
public final class NameMask {
  private NameMask() {}

  public record Rule(
      String original,
      String alias,
      boolean caseSensitive,
      String rank,
      String shown,
      boolean hideName,
      boolean sidebar) {
    public Rule(
        String original, String alias, boolean sensitive, String rank, String shown, boolean hide) {
      this(original, alias, sensitive, rank, shown, hide, false);
    }

    public Rule(String original, String alias, boolean sensitive) {
      this(original, alias, sensitive, "", "", true);
    }

    public Rule {
      if (original == null || original.isBlank())
        throw new IllegalArgumentException("Empty username");
      alias = NameProtect.sanitize(alias);
      if (!hideName) alias = original;
      // Prevent an alias that still contains a complete copy of the real username.
      // Also prevents repeated masking on the width, chat-wrap and rendering paths.
      if (hideName && containsToken(alias, original, caseSensitive)) {
        alias = containsToken("Hidden", original, caseSensitive) ? "Anonymous" : "Hidden";
        if (containsToken(alias, original, caseSensitive)) alias = "•••";
      }
    }

    public int find(CharSequence value, int start) {
      if (rank.isEmpty()) return hideName ? findToken(value, original, caseSensitive, start) : -1;
      int name = findToken(value, original, caseSensitive, start);
      if (name < 0 && !sidebar && (!hideName || findToken(value, alias, caseSensitive, start) < 0))
        return -1;
      for (int i = start; i < value.length(); i++) if (matches(value, i)) return i;
      return -1;
    }

    boolean rankAt(CharSequence v, int i) {
      if (rank.isEmpty() || shown.isEmpty()) return false;
      int end = RankText.match(v, i, rank);
      return end > i && (sidebar || RankText.owner(v, end, this));
    }

    String replacement(CharSequence v, int i) {
      return rankAt(v, i) ? shown : alias;
    }

    int span(CharSequence v, int i) {
      return rankAt(v, i) ? RankText.match(v, i, rank) - i : original.length();
    }

    public boolean matches(CharSequence value, int offset) {
      return (hideName && tokenAt(value, original, caseSensitive, offset)) || rankAt(value, offset);
    }
  }

  private static boolean containsToken(CharSequence text, String needle, boolean sensitive) {
    return findToken(text, needle, sensitive, 0) >= 0;
  }

  private static int findToken(CharSequence text, String needle, boolean sensitive, int start) {
    int end = text.length() - needle.length();
    for (int i = Math.max(0, start); i <= end; i++) {
      if (tokenAt(text, needle, sensitive, i)) return i;
    }
    return -1;
  }

  static boolean tokenAt(CharSequence text, String needle, boolean sensitive, int offset) {
    int end = offset + needle.length();
    if (offset < 0 || end > text.length()) return false;
    if (offset > 0 && usernameChar(text.charAt(offset - 1))) return false;
    if (end < text.length() && usernameChar(text.charAt(end))) return false;
    for (int j = 0; j < needle.length(); j++) {
      char a = text.charAt(offset + j), b = needle.charAt(j);
      if (a == b) continue;
      if (sensitive
          || (Character.toLowerCase(a) != Character.toLowerCase(b)
              && Character.toUpperCase(a) != Character.toUpperCase(b))) return false;
    }
    return true;
  }

  private static boolean usernameChar(char c) {
    // Minecraft usernames use letters, digits and underscores. Do not mask another player's
    // longer username merely because it contains the user's username.
    return c == '_' || Character.isLetterOrDigit(c);
  }

  public static String maskString(String value) {
    return maskString(value, NameProtect.rule());
  }

  public static class_5481 maskOrdered(class_5481 value) {
    return maskOrdered(value, NameProtect.rule());
  }

  public static class_5348 maskVisitable(class_5348 value) {
    return maskVisitable(value, NameProtect.rule());
  }

  public static String maskString(String value, Rule rule) {
    if (value == null || rule == null || value.isEmpty()) return value;
    if (!rule.rank.isEmpty() && value.indexOf('§') < 0 && rule.find(value, 0) < 0) return value;
    if (value.indexOf('§') < 0) {
      int match = rule.find(value, 0);
      if (match < 0) return value;
      StringBuilder out = new StringBuilder(value.length());
      int from = 0;
      do {
        out.append(value, from, match).append(rule.replacement(value, match));
        from = match + rule.span(value, match);
        match = rule.find(value, from);
      } while (match >= 0);
      return out.append(value, from, value.length()).toString();
    }
    // Plain String-based renderers may contain legacy § formatting inside the username.
    // Capture the raw offsets of visible UTF-16 units, and keep the formatting changes
    // that follow the replacement so neighboring text remains styled as before.
    StringBuilder visible = new StringBuilder(value.length());
    int[] offsets = new int[value.length()];
    for (int i = 0; i < value.length(); i++) {
      if (value.charAt(i) == '§' && i + 1 < value.length()) {
        i++;
        continue;
      }
      offsets[visible.length()] = i;
      visible.append(value.charAt(i));
    }
    int match = rule.find(visible, 0);
    if (match < 0) return value;
    StringBuilder result = new StringBuilder(value.length());
    int fromRaw = 0;
    do {
      int startRaw = offsets[match];
      int end = match + rule.span(visible, match);
      int endRaw = offsets[end - 1] + 1;
      result.append(value, fromRaw, startRaw).append(rule.replacement(visible, match));
      // Preserve color/reset transitions inside the removed name for subsequent text.
      for (int i = startRaw; i + 1 < endRaw; i++) {
        if (value.charAt(i) == '§') {
          result.append('§').append(value.charAt(++i));
        }
      }
      fromRaw = endRaw;
      match = rule.find(visible, end);
    } while (match >= 0);
    return result.append(value, fromRaw, value.length()).toString();
  }

  private static final class Cache {
    Rule rule;
    final IdentityHashMap<class_5481, class_5481> ordered = new IdentityHashMap<>(512);
  }

  // OrderedText is a rendered snapshot; a bounded identity cache avoids scanning each chat line
  // every frame, without retaining every historic chat message or touching underlying messages.
  private static final ThreadLocal<Cache> CACHE = ThreadLocal.withInitial(Cache::new);

  public static class_5481 maskOrdered(class_5481 value, Rule rule) {
    if (rule == null || value == null) return value;
    Cache cache = CACHE.get();
    if (cache.rule != rule) {
      cache.ordered.clear();
      cache.rule = rule;
    }
    class_5481 hit = cache.ordered.get(value);
    if (hit != null) return hit;
    StringBuilder visible = new StringBuilder(64);
    value.accept(
        (index, style, cp) -> {
          visible.appendCodePoint(cp);
          return true;
        });
    class_5481 result = value;
    if (rule.find(visible, 0) >= 0) {
      StyledBuffer styled = new StyledBuffer();
      value.accept(styled);
      List<Run> runs = replace(styled, rule);
      // Use monotonic UTF-16 indices for a replaced rendered snapshot, including surrogate pairs.
      result =
          visitor -> {
            int offset = 0;
            for (Run run : runs) {
              String s = run.text();
              for (int i = 0; i < s.length(); ) {
                int cp = s.codePointAt(i);
                if (!visitor.accept(offset + i, run.style(), cp)) return false;
                i += Character.charCount(cp);
              }
              offset += s.length();
            }
            return true;
          };
    }
    if (cache.ordered.size() >= 1024) cache.ordered.clear();
    cache.ordered.put(value, result);
    return result;
  }

  public static class_5348 maskVisitable(class_5348 value, Rule rule) {
    if (rule == null || value == null) return value;
    // StringVisitable can be mutable; do not cache an old value that may reveal a changed name.
    StringBuilder visible = new StringBuilder(64);
    visitFormatted(
        value,
        (index, style, cp) -> {
          visible.appendCodePoint(cp);
          return true;
        });
    if (rule.find(visible, 0) < 0) return value;
    StyledBuffer styled = new StyledBuffer();
    visitFormatted(value, styled);
    List<Run> runs = replace(styled, rule);
    List<class_5348> parts = new ArrayList<>(runs.size());
    for (Run run : runs) parts.add(class_5348.method_29431(run.text(), run.style()));
    return class_5348.method_29432(parts);
  }

  private static void visitFormatted(class_5348 value, class_5224 visitor) {
    value.<Void>method_27658(
        (style, segment) -> {
          class_5223.method_27479(segment, style, visitor);
          return Optional.empty();
        },
        class_2583.field_24360);
  }

  private static final class StyledBuffer implements class_5224 {
    final StringBuilder text = new StringBuilder(64);
    final List<class_2583> styles = new ArrayList<>(64);

    @Override
    public boolean accept(int index, class_2583 style, int cp) {
      text.appendCodePoint(cp);
      for (int i = 0; i < Character.charCount(cp); i++) styles.add(style);
      return true;
    }
  }

  private record Run(String text, class_2583 style) {}

  private static List<Run> replace(StyledBuffer input, Rule rule) {
    List<Run> result = new ArrayList<>();
    class_2583 current = null;
    StringBuilder run = new StringBuilder();
    for (int offset = 0; offset < input.text.length(); ) {
      class_2583 style = input.styles.get(offset);
      if (current != null && !current.equals(style)) {
        result.add(new Run(run.toString(), current));
        run.setLength(0);
      }
      current = style;
      if (rule.rankAt(input.text, offset)) {
        if (!run.isEmpty()) {
          result.add(new Run(run.toString(), current));
          run.setLength(0);
        }
        int n = rule.shown.codePointCount(0, rule.shown.length()), idx = 0;
        for (int j = 0; j < rule.shown.length(); ) {
          int cp = rule.shown.codePointAt(j);
          int rgb =
              ua.violet.Opt.mix(
                  NameProtect.colorA, NameProtect.colorB, idx++ / (double) Math.max(1, n - 1));
          result.add(
              new Run(Character.toString(cp), class_2583.field_24360.method_36139(rgb & 0xffffff)));
          j += Character.charCount(cp);
        }
        offset += rule.span(input.text, offset);
        current = null;
      } else if (rule.matches(input.text, offset)) {
        run.append(rule.replacement(input.text, offset));
        offset += rule.span(input.text, offset);
      } else {
        int cp = input.text.codePointAt(offset);
        run.appendCodePoint(cp);
        offset += Character.charCount(cp);
      }
    }
    if (!run.isEmpty()) result.add(new Run(run.toString(), current));
    return List.copyOf(result);
  }
}
