package app.prism.integration.twitter.api;

import java.util.regex.Pattern;

public final class PrismTitleTemplate {
    public static final String DEFAULT = "Post by {username} on X";
    private static final String USERNAME = "{username}";
    private static final String DISPLAY_NAME = "{display_name}";
    private static final Pattern SCREEN_NAME = Pattern.compile("[A-Za-z0-9_]{1,15}");
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{[^{}]*\\}|[{}]");
    private static final Pattern NON_PRINTING = Pattern.compile("[\\p{Cc}\\p{Cs}\\p{Zl}\\p{Zp}]");
    private static final int MAX_CHARACTERS = 500;

    private PrismTitleTemplate() {}

    public static boolean isValid(String template) {
        if (!PrismCaptureRequest.validTitle(template) || NON_PRINTING.matcher(template).find()) return false;
        var tokens = PLACEHOLDER.matcher(template);
        while (tokens.find()) {
            if (!USERNAME.equals(tokens.group()) && !DISPLAY_NAME.equals(tokens.group())) return false;
        }
        return true;
    }

    public static String render(String template, String screenName, String displayName) {
        String username = validScreenName(screenName) ? "@" + screenName : null;
        String fallback = username == null ? "Post on X" : "Post by " + username + " on X";
        if (!isValid(template)) return fallback;

        String name = displayName == null ? null : limit(NON_PRINTING.matcher(displayName).replaceAll(" ").trim());
        if (!PrismCaptureRequest.validTitle(name)) name = username;

        var tokens = PLACEHOLDER.matcher(template);
        var title = new StringBuilder();
        int copied = 0;
        while (tokens.find()) {
            String value = USERNAME.equals(tokens.group()) ? username : name;
            if (value == null) return fallback;
            title.append(template, copied, tokens.start()).append(value);
            copied = tokens.end();
        }
        String result = limit(title.append(template, copied, template.length()).toString()).trim();
        return PrismCaptureRequest.validTitle(result) ? result : fallback;
    }

    static boolean validScreenName(String screenName) {
        return screenName != null && SCREEN_NAME.matcher(screenName).matches();
    }

    private static String limit(String text) {
        if (text.codePointCount(0, text.length()) <= MAX_CHARACTERS) return text;
        return text.substring(0, text.offsetByCodePoints(0, MAX_CHARACTERS));
    }
}
