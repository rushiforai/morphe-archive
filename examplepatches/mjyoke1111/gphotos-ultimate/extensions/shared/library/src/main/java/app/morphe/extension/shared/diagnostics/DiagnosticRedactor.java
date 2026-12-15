package app.morphe.extension.shared.diagnostics;

import java.util.regex.Pattern;

/** Best-effort linear-time redaction of credentials, tokens, keys, paths, and PII from diagnostics. */
public final class DiagnosticRedactor {
    private static final int MAX_SCAN_CHARS = 49152;
    private static final int MAX_OUTPUT_CHARS = 32768;

    private static final Pattern CONTROL_CHARS = Pattern.compile("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u007F]");
    private static final Pattern PEM_KEY = Pattern.compile(
            "-----BEGIN [A-Z0-9 ]{1,32}PRIVATE KEY-----[\\s\\S]{1,16384}?-----END [A-Z0-9 ]{1,32}PRIVATE KEY-----");
    private static final Pattern URL = Pattern.compile("(?i)\\b(?:https?|content|file)://[^\\s<>\"']{1,2048}");
    private static final Pattern USERINFO_URI = Pattern.compile(
            "(?i)\\b(?:[a-z][a-z0-9+.-]{0,15}://)?[^/\\s:@\"'<]{1,64}:[^/\\s@\"'<]{1,128}@[^\\s<>\"']{1,512}");
    private static final Pattern EMAIL = Pattern.compile("[a-zA-Z0-9_.+-]{1,64}@[a-zA-Z0-9-]{1,128}\\.[a-zA-Z0-9-.]{1,64}");
    private static final Pattern HEADER = Pattern.compile(
            "(?im)\\b(?:authorization|proxy-authorization|cookie|set-cookie|x-api-key|x-auth-token|x-goog-api-key)[\"']?\\s*[:=][^\\r\\n]{0,2048}");
    private static final Pattern BEARER = Pattern.compile("(?i)\\b(?:bearer|basic)\\s+[^\\s,;\"']{1,2048}");
    private static final Pattern TOKEN = Pattern.compile(
            "(?i)\\b(auth_?token|access_?token|refresh_?token|id_?token|session_?token|api_?key|client_?secret|private_?key|passwd|password|secret|rapt|SAPISID|APISID|HSID|SSID|SID|NID|bearer)[\"']?\\s*[:=]\\s*(?:\"[^\"\\r\\n]{0,2048}\"|'[^'\\r\\n]{0,2048}'|[^\\s,;\"'}]{1,2048})");
    private static final Pattern JWT = Pattern.compile("\\beyJ[A-Za-z0-9_-]{4,512}\\.[A-Za-z0-9_-]{4,2048}\\.[A-Za-z0-9_-]{4,512}\\b");
    private static final Pattern GOOGLE_OAUTH = Pattern.compile("\\bya29\\.[A-Za-z0-9_.-]{20,2048}\\b");
    private static final Pattern CLOUD_AI_TOKEN = Pattern.compile(
            "\\b(?:AIza[0-9A-Za-z_-]{30,64}|sk-(?:proj-|ant-|live-|test-)?[A-Za-z0-9_-]{20,256}|(?:ghp|gho|ghu|ghs|ghr)_[A-Za-z0-9]{20,255}|github_pat_[A-Za-z0-9_]{20,255}|(?:AKIA|ASIA)[0-9A-Z]{16}|[MN][A-Za-z0-9_-]{23,28}\\.[A-Za-z0-9_-]{6}\\.[A-Za-z0-9_-]{27,64})\\b");
    private static final Pattern PATH = Pattern.compile("(?:/storage/|/sdcard/|/data/|/mnt/)[^\\r\\n<>\"]{1,1024}");
    private static final Pattern PHONE_E164 = Pattern.compile("(?<!\\w)\\+[1-9][0-9]{7,14}\\b");
    private static final Pattern UUID = Pattern.compile(
            "\\b[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\b");
    private static final Pattern IPV4 = Pattern.compile(
            "(?<![vV\\d.])\\b(?:(?:25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(?:25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\b");

    private DiagnosticRedactor() {}

    public static String sanitize(String input) {
        if (input == null) return null;
        boolean preTruncated = input.length() > MAX_SCAN_CHARS;
        String work = preTruncated ? input.substring(0, MAX_SCAN_CHARS) : input;

        work = CONTROL_CHARS.matcher(work).replaceAll("");
        work = PEM_KEY.matcher(work).replaceAll("[REDACTED_PRIVATE_KEY]");
        work = URL.matcher(work).replaceAll("[REDACTED_URL]");
        work = USERINFO_URI.matcher(work).replaceAll("[REDACTED_URI_CREDENTIAL]");
        work = EMAIL.matcher(work).replaceAll("[REDACTED_EMAIL]");
        work = HEADER.matcher(work).replaceAll("[REDACTED_AUTH_HEADER]");
        work = BEARER.matcher(work).replaceAll("[REDACTED_CREDENTIAL]");
        work = TOKEN.matcher(work).replaceAll("$1=[REDACTED_TOKEN]");
        work = PATH.matcher(work).replaceAll("[REDACTED_PATH]");
        work = JWT.matcher(work).replaceAll("[REDACTED_TOKEN]");
        work = GOOGLE_OAUTH.matcher(work).replaceAll("[REDACTED_TOKEN]");
        work = CLOUD_AI_TOKEN.matcher(work).replaceAll("[REDACTED_TOKEN]");
        work = PHONE_E164.matcher(work).replaceAll("[REDACTED_PHONE]");
        work = UUID.matcher(work).replaceAll("[REDACTED_UUID]");
        work = IPV4.matcher(work).replaceAll("[REDACTED_IP]");

        if (work.length() > MAX_OUTPUT_CHARS) {
            return work.substring(0, MAX_OUTPUT_CHARS) + " [TRUNCATED]";
        }
        return preTruncated ? work + " [TRUNCATED]" : work;
    }
}
