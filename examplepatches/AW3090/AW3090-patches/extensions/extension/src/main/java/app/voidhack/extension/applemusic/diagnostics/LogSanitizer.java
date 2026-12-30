package app.voidhack.extension.applemusic.diagnostics;

import java.util.IdentityHashMap;
import java.util.regex.Pattern;

public final class LogSanitizer {
    private static final String MASK = "[redacted]";
    private static final Pattern PEM = Pattern.compile(
            "(?is)-----BEGIN [A-Z0-9 ]*PRIVATE KEY-----.*?(?:-----END [A-Z0-9 ]*PRIVATE KEY-----|\\z)");
    private static final Pattern HEADER = Pattern.compile(
            "(?i)(\\b(?:authorization|media-user-token|(?:set-)?cookie|x-api-key)\\h*[:=]\\h*)[^\\r\\n]*");
    private static final String QUOTED =
            "\\\\[\"'][^\\r\\n]*|\"(?:[^\"\\\\]++|\\\\.)*+\"?|'(?:[^'\\\\]++|\\\\.)*+'?";
    // Only scan variable-length parameter names from their start, even for long hyphenated strings.
    private static final String KEY =
            "(?:(?<![a-z0-9_-])(?:oauth[-_][a-z0-9_-]++|[a-z0-9_-]+[-_](?:token|secret|key))"
            + "|\\b(?:(?:access|refresh|session|id|media[-_]?user)[-_]?token|token|(?:client[-_]?)?secret"
            + "|password|(?:x[-_]?)?api[-_]?key|code(?:[-_]?verifier)?|state|authorization|(?:set-)?cookie))";
    private static final Pattern AUTH = Pattern.compile(
            "(?i)(\\b(?:Bearer|Bot|Discogs)\\h++(?:(?:" + KEY + "|key)\\h*+[:=]\\h*+)?+)"
            + "(?:" + QUOTED + "|[^\\r\\n&,;\"']+)");
    private static final Pattern ESCAPED_KEY = Pattern.compile(
            "(?i)(" + KEY + "\\\\[\"']\\s*[:=]\\s*)[^\\r\\n]*");
    private static final Pattern SECRET = Pattern.compile(
            "(?i)(" + KEY + "[\"']?\\s*[:=]\\s*)(?:" + QUOTED + "|[^\\s&,;}'\"]+)");
    private static final Pattern TOKEN = Pattern.compile(
            "\\b(?:eyJ[A-Za-z0-9_-]+(?:\\.[A-Za-z0-9_-]+){1,2}|mfa\\.[A-Za-z0-9_-]{60,}"
            + "|[A-Za-z0-9_-]{23,30}\\.[A-Za-z0-9_-]{6}\\.[A-Za-z0-9_-]{25,})");
    private static final Pattern LOCATION = Pattern.compile(
            "(?i)(?:((?:content|file):\\\\?/\\\\?/)|/(?:storage|sdcard|data/user(?:_de)?|data/data)/)"
            + "[^\\r\\n\"'<>]*");

    private LogSanitizer() {}

    public static String sanitizeText(String value) {
        if (value == null || value.isEmpty()) return "";
        String safe = PEM.matcher(value).replaceAll(MASK);
        safe = HEADER.matcher(safe).replaceAll("$1" + MASK);
        safe = AUTH.matcher(safe).replaceAll("$1" + MASK);
        safe = ESCAPED_KEY.matcher(safe).replaceAll("$1" + MASK);
        safe = SECRET.matcher(safe).replaceAll("$1" + MASK);
        safe = TOKEN.matcher(safe).replaceAll(MASK);
        return LOCATION.matcher(safe).replaceAll("$1" + MASK);
    }

    public static String formatThrowable(Throwable error) {
        StringBuilder out = new StringBuilder();
        append(out, error, "", 0, new IdentityHashMap<>());
        return sanitizeText(out.toString());
    }

    private static void append(StringBuilder out, Throwable error, String prefix, int depth,
                               IdentityHashMap<Throwable, Boolean> seen) {
        if (error == null || depth >= 6 || seen.size() >= 24 || seen.put(error, true) != null) return;
        out.append(prefix).append(error.getClass().getName());
        String message = error.getMessage();
        if (message != null) out.append(": ").append(sanitizeText(message));
        out.append('\n');
        for (StackTraceElement frame : error.getStackTrace()) {
            if (out.length() >= 96000) return;
            out.append("\tat ").append(frame).append('\n');
        }
        for (Throwable other : error.getSuppressed()) append(out, other, "Suppressed: ", depth + 1, seen);
        append(out, error.getCause(), "Caused by: ", depth + 1, seen);
    }
}
