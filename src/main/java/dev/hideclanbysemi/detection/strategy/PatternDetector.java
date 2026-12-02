package dev.hideclanbysemi.detection.strategy;

import dev.hideclanbysemi.config.*;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

public final class PatternDetector {
  private static final Pattern FORMAT = Pattern.compile("(?i)§[0-9a-fk-orx]");
  private static final Pattern BRACKETS =
      Pattern.compile("\\[([^]\\r\\n]{1,24})]|\\(([^)\\r\\n]{1,24})\\)|\\{([^}\\r\\n]{1,24})}");
  private static final Pattern SEPARATOR =
      Pattern.compile("^\\s*([\\p{L}\\p{N}_]{2,16})\\s*(?:»|\\||-)\\s*$");
  private final ModConfig.Detection config;
  private final Pattern custom;
  private final Set<String> ignored;

  public PatternDetector(ModConfig.Detection config) {
    this.config = config;
    custom =
        !config.regex.isBlank() && ConfigValidator.validRegex(config.regex)
            ? Pattern.compile(
                config.regex,
                config.caseSensitive ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)
            : null;
    ignored = new HashSet<>();
    for (String s : config.ignoredTags.split(",")) ignored.add(plain(s).toLowerCase(Locale.ROOT));
  }

  public static String plain(String text) {
    return Normalizer.normalize(
            FORMAT.matcher(text == null ? "" : text).replaceAll(""), Normalizer.Form.NFKC)
        .replaceAll("[\\p{Cf}\\p{Cc}]", "")
        .trim();
  }

  public String normalize(String text) {
    String s = plain(text).trim();
    return config.caseSensitive ? s : s.toLowerCase(Locale.ROOT);
  }

  public Set<String> tags(String formatted, String realName) {
    String text = plain(formatted);
    if (text.length() > 512) text = text.substring(0, 512);
    for (String affix : config.ignoredAffixes.split(","))
      if (!affix.isBlank()) text = text.replace(affix.trim(), "");
    Set<String> result = new LinkedHashSet<>();
    // Only inspect text outside the real account name; never infer a tag from the account itself.
    int index = accountIndex(text, realName);
    if (index < 0) return result;
    String before = text.substring(0, index), after = text.substring(index + realName.length());
    extract(before, result);
    extract(after, result);
    Matcher separator = SEPARATOR.matcher(before);
    if (separator.matches()) add(result, separator.group(1));
    if (config.sensitivity == ModConfig.Sensitivity.PERMISSIVE
        && before.trim().matches("[\\p{L}\\p{N}_]{2,16}")) add(result, before.trim());
    if (custom != null) {
      for (String side : List.of(before, after)) {
        Matcher m = custom.matcher(side);
        while (m.find()) add(result, m.group(1));
      }
    }
    return result;
  }

  private void extract(String text, Set<String> result) {
    Matcher m = BRACKETS.matcher(text);
    while (m.find()) for (int i = 1; i <= 3; i++) if (m.group(i) != null) add(result, m.group(i));
  }

  private static int accountIndex(String text, String name) {
    if (name == null || name.isEmpty()) return -1;
    String lower = text.toLowerCase(Locale.ROOT), account = name.toLowerCase(Locale.ROOT);
    for (int from = 0; from < text.length(); ) {
      int index = lower.indexOf(account, from);
      if (index < 0) return -1;
      int end = index + name.length();
      from = end;
      if (index > 0 && accountCharacter(text.charAt(index - 1))
          || end < text.length() && accountCharacter(text.charAt(end))) continue;
      Matcher brackets = BRACKETS.matcher(text);
      boolean inside = false;
      while (brackets.find())
        if (index >= brackets.start() && index < brackets.end()) {
          inside = true;
          break;
        }
      if (!inside) return index;
    }
    return -1;
  }

  private static boolean accountCharacter(char c) {
    return Character.isLetterOrDigit(c) || c == '_';
  }

  private void add(Set<String> result, String tag) {
    String normalized = normalize(tag);
    if (normalized.matches("[\\p{L}\\p{N}_]{2,16}")
        && !ignored.contains(normalized.toLowerCase(Locale.ROOT))) result.add(normalized);
  }
}
