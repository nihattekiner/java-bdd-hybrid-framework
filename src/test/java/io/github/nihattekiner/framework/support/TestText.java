package io.github.nihattekiner.framework.support;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns readable placeholders used in feature files into the real text that is typed or sent.
 *
 * <p>Gherkin trims every table cell, so a value such as {@code " standard_user"} (leading space) cannot be
 * written directly. Feature files use these placeholders instead:
 * <ul>
 *     <li>{@code [space]} becomes one space character, e.g. {@code [space]standard_user}</li>
 *     <li>{@code [ax300]} becomes the character {@code a} repeated 300 times (any single character works)</li>
 * </ul>
 */
public final class TestText {

    private static final String SPACE = "[space]";
    private static final Pattern REPEAT = Pattern.compile("\\[(.)x(\\d+)]");

    private TestText() {
    }

    /** Returns the text with every placeholder replaced; {@code null} becomes an empty string. */
    public static String expand(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw.replace(SPACE, " ");
        Matcher matcher = REPEAT.matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String repeated = matcher.group(1).repeat(Integer.parseInt(matcher.group(2)));
            matcher.appendReplacement(result, Matcher.quoteReplacement(repeated));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
