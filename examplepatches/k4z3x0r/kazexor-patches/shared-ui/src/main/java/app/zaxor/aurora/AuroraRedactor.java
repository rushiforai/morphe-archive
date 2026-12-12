/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import java.util.regex.Pattern;

/**
 * Privacy-preserving diagnostic & crash log redaction engine for the Aurora X0R Support Center.
 *
 * <p>Pure Java (zero Android framework dependencies) with strictly linear-time ($O(N)$) regexes
 * safe against ReDoS on mobile UI threads. Automatically strips authentication headers/tokens,
 * cookies, JWTs, cloud/AI/messaging keys, PEM private keys, proxy credentials, URL query & JSON
 * secrets, emails, phone numbers (including E.164), device IDs, UUIDs, user filesystem paths, and
 * contextual IPv4 addresses before any report is previewed, copied, emailed, or shared.
 */
public final class AuroraRedactor {
    private AuroraRedactor() { }

    public static final String REDACTED = "[REDACTED]";
    public static final String REDACTED_EMAIL = "[REDACTED_EMAIL]";
    public static final String REDACTED_PHONE = "[REDACTED_PHONE]";
    public static final String REDACTED_ID = "[REDACTED_ID]";
    public static final String REDACTED_UUID = "[REDACTED_UUID]";
    public static final String REDACTED_IP = "[REDACTED_IP]";
    public static final String REDACTED_KEY = "[REDACTED_PRIVATE_KEY]";

    private static final int MAX_PRE_REDACT_CRASH_CHARS = 32768;

    // 1. Multiline PEM private key blocks
    private static final Pattern PEM_PRIVATE_KEY = Pattern.compile(
        "(?s)-----BEGIN [A-Z0-9 ]*PRIVATE KEY-----.*?-----END [A-Z0-9 ]*PRIVATE KEY-----");

    // 2. HTTP / Auth / Cookie headers (matches start-of-line OR prefixed/indented log lines)
    private static final Pattern HEADER_SECRET = Pattern.compile(
        "(?im)(^|[\\s,;{\\[(])((?:authorization|proxy-authorization|cookie|set-cookie|x-auth-token|x-api-key|"
            + "x-access-token|x-session-token|x-csrf-token|x-ig-www-claim|x-fb-lsd|x-discord-token|"
            + "x-goog-spatula|x-firebase-appcheck)\\s*:\\s*)([^\\r\\n]+)");

    // 3. URL / Proxy Basic-Auth userinfo (https://user:pass@host, socks5://user:pass@host)
    private static final Pattern URL_USERINFO = Pattern.compile(
        "(?i)((?:https?|socks5h?)://)([^:@\\s/]{1,128}:[^@\\s/]{1,256})(@)");

    // 4. Bearer / Basic / OAuth / Bot authorization values inline
    private static final Pattern AUTH_SCHEME_TOKEN = Pattern.compile(
        "(?i)\\b(Bearer|Basic|OAuth|Bot|Token)\\s+[A-Za-z0-9._~+/=-]{12,}");

    // 5. JWT (header.payload.signature)
    private static final Pattern JWT_TOKEN = Pattern.compile(
        "\\beyJ[A-Za-z0-9_-]{8,}\\.eyJ[A-Za-z0-9_-]{8,}\\.[A-Za-z0-9_-]{6,}\\b");

    // 6. Meta / Facebook / Instagram tokens (EAA..., IGQ...)
    private static final Pattern META_TOKEN = Pattern.compile(
        "\\b(?:EAA|IGQ)[A-Za-z0-9_-]{20,}\\b");

    // 7. Discord tokens (standard M/N/O 3-segment and mfa.)
    private static final Pattern DISCORD_TOKEN = Pattern.compile(
        "\\b(?:mfa\\.[A-Za-z0-9_-]{20,}|[MNO][A-Za-z0-9_-]{23,28}\\.[A-Za-z0-9_-]{6}\\.[A-Za-z0-9_-]{25,})\\b");

    // 8. GitHub personal access tokens
    private static final Pattern GITHUB_TOKEN = Pattern.compile(
        "\\b(?:(?:ghp|gho|ghu|ghs|ghr)_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,})\\b");

    // 9. Cloud / AI / Messaging API keys (AWS, Google, sk-, Slack, Telegram bot token)
    private static final Pattern CLOUD_API_KEY = Pattern.compile(
        "\\b(?:(?:AKIA|ASIA)[0-9A-Z]{16}|AIza[0-9A-Za-z_-]{20,}|"
            + "sk-(?:proj-|ant-|live-|test-)?[A-Za-z0-9_-]{20,}|"
            + "xox[baprs]-[A-Za-z0-9-]{10,}|"
            + "\\d{8,10}:[A-Za-z0-9_-]{30,})\\b");

    // 10. URL query/fragment secret parameters
    private static final Pattern URL_QUERY_SECRET = Pattern.compile(
        "(?i)([?&#](?:access_token|refresh_token|id_token|token|auth|auth_token|session|"
            + "sessionid|session_id|sid|key|api_key|apikey|sig|signature|secret|password|"
            + "passwd|pwd|cookie|csrftoken|oauth_token|client_secret)=)([^&#\\s]+)");

    // 11. JSON key-value secrets (snake_case + camelCase + escaped quotes, strictly linear possessive matcher)
    private static final Pattern JSON_SECRET = Pattern.compile(
        "(?i)(\"(?:access_token|accessToken|refresh_token|refreshToken|id_token|idToken|"
            + "auth_token|authToken|session_token|sessionToken|token|secret|password|passwd|"
            + "cookie|session_id|sessionId|sessionid|api_key|apiKey|apikey|authorization|"
            + "private_key|privateKey|csrftoken|csrfToken|client_secret|clientSecret|"
            + "fcm_token|fcmToken|push_token|pushToken)\"\\s*:\\s*\")([^\"\\\\]*+(?:\\\\.[^\"\\\\]*+)*+)(\")");

    // 12. Key=value identifiers & plain secrets (IMEI, serial, Meta cookies, tokens, passwords)
    private static final Pattern KEY_VALUE_DEVICE_ID = Pattern.compile(
        "(?i)\\b(imei|meid|imsi|iccid|serial|serialno|android_id|advertising_id|ad_id|gaid|"
            + "device_id|fcm_token|push_token|session_id|sessionid|cookie|password|passwd|"
            + "access_token|refresh_token|id_token|auth_token|api_key|apikey|client_secret|"
            + "private_key|csrftoken|fb_dtsg|lsd|ds_user_id|c_user|xs|datr|token|secret)"
            + "\\s*([:=])\\s*([^\\s,;\\]\"]+)");

    // 13. Email addresses (negative lookbehind + possessive local part + RFC 5321 bounds guarantees O(N) linear scan, zero ReDoS)
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "(?<![A-Za-z0-9._%+-])[A-Za-z0-9._%+-]{1,64}+@[A-Za-z0-9.-]{1,253}\\.[A-Za-z]{2,24}\\b");

    // 14. International E.164 & formatted phone numbers (avoids dotted app versions & ISO dates)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "(?<![\\d.])(?:\\+\\d{8,15}|"
            + "\\+\\d{1,3}[\\s.-](?:\\(?\\d{2,4}\\)?[\\s.-]?){2,4}\\d{2,4}|"
            + "\\(\\d{3}\\)[\\s.-]?\\d{3}[\\s.-]?\\d{4}|"
            + "(?<!-)\\b\\d{3}[\\s.-]\\d{3}[\\s.-]\\d{4}\\b)(?![\\d.])");

    // 15. Standalone 14-18 digit IMEI / numeric account identifiers
    private static final Pattern LONG_NUMERIC_ID = Pattern.compile(
        "(?<![\\d.])\\b\\d{14,18}\\b(?![\\d.])");

    // 16. UUID / Advertising IDs
    private static final Pattern UUID_PATTERN = Pattern.compile(
        "\\b[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\b");

    // 17. User-scoped filesystem paths
    private static final Pattern ANDROID_USER_PATH = Pattern.compile(
        "(/data/user/)\\d+(/)");
    private static final Pattern ANDROID_STORAGE_PATH = Pattern.compile(
        "(/storage/emulated/)\\d+(/)");
    private static final Pattern DESKTOP_USER_PATH = Pattern.compile(
        "(?i)(/Users/|/home/|C:\\\\Users\\\\)([^/\\\\\\s]+)");

    // 18. IPv4 in URL/socket/log context (avoids corrupting 4-segment app versions like 25.12.0.1)
    private static final Pattern CONTEXTUAL_IPV4 = Pattern.compile(
        "(?i)((?:https?://|\\bip\\s*[:=]\\s*|\\bhost\\s*[:=]\\s*|\\baddr\\s*[:=]\\s*|\\bfrom\\s+))"
            + "((?:25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(?:25[0-5]|2[0-4]\\d|[01]?\\d\\d?)");
    private static final Pattern IPV4_WITH_PORT = Pattern.compile(
        "\\b(?:(?:25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(?:25[0-5]|2[0-4]\\d|[01]?\\d\\d?)(:\\d{1,5})\\b");

    /**
     * Full privacy redaction for untrusted diagnostic logs, crash stack traces, and free-form
     * error excerpts.
     */
    public static String redact(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String s = stripControlChars(raw);
        s = redactSecretsInternal(s);
        s = UUID_PATTERN.matcher(s).replaceAll(REDACTED_UUID);
        s = PHONE_PATTERN.matcher(s).replaceAll(REDACTED_PHONE);
        s = LONG_NUMERIC_ID.matcher(s).replaceAll(REDACTED_ID);
        s = CONTEXTUAL_IPV4.matcher(s).replaceAll("$1" + REDACTED_IP);
        s = IPV4_WITH_PORT.matcher(s).replaceAll(REDACTED_IP + "$1");
        s = ANDROID_USER_PATH.matcher(s).replaceAll("$1[USER]$2");
        s = ANDROID_STORAGE_PATH.matcher(s).replaceAll("$1[USER]$2");
        s = DESKTOP_USER_PATH.matcher(s).replaceAll("$1[USER]");
        return s;
    }

    /**
     * Secret & PII sweep safe to run on full structured reports without disturbing dotted version
     * quads, timestamps, or package names.
     */
    public static String redactSecrets(String raw) {
        return redact(raw);
    }

    /** Pre-caps raw crash input, redacts, and truncates safely at a UTF-16 codepoint boundary. */
    public static String redactCrashExcerpt(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String bounded = safeTruncate(raw, MAX_PRE_REDACT_CRASH_CHARS);
        String clean = redact(bounded).trim();
        if (clean.length() <= AuroraSupportConfig.MAX_CRASH_EXCERPT_CHARS) return clean;
        return safeTruncate(clean, AuroraSupportConfig.MAX_CRASH_EXCERPT_CHARS) + "\n... [truncated]";
    }

    /** Truncates {@code s} to at most {@code maxLen} chars without splitting a UTF-16 surrogate pair. */
    public static String safeTruncate(String s, int maxLen) {
        if (s == null || maxLen <= 0) return "";
        if (s.length() <= maxLen) return s;
        int end = maxLen;
        if (end > 0 && Character.isHighSurrogate(s.charAt(end - 1))) {
            end--;
        }
        return s.substring(0, end);
    }

    private static String redactSecretsInternal(String s) {
        if (s.contains("PRIVATE KEY")) {
            s = PEM_PRIVATE_KEY.matcher(s).replaceAll(REDACTED_KEY);
        }
        if (s.indexOf(':') >= 0) {
            s = HEADER_SECRET.matcher(s).replaceAll("$1$2" + REDACTED);
        }
        if (s.indexOf('@') >= 0 && s.contains("://")) {
            s = URL_USERINFO.matcher(s).replaceAll("$1" + REDACTED + "$3");
        }
        s = AUTH_SCHEME_TOKEN.matcher(s).replaceAll("$1 " + REDACTED);
        if (s.contains("eyJ")) {
            s = JWT_TOKEN.matcher(s).replaceAll(REDACTED);
        }
        s = META_TOKEN.matcher(s).replaceAll(REDACTED);
        s = DISCORD_TOKEN.matcher(s).replaceAll(REDACTED);
        s = GITHUB_TOKEN.matcher(s).replaceAll(REDACTED);
        s = CLOUD_API_KEY.matcher(s).replaceAll(REDACTED);
        if (s.indexOf('=') >= 0) {
            s = URL_QUERY_SECRET.matcher(s).replaceAll("$1" + REDACTED);
        }
        if (s.indexOf('"') >= 0 && s.indexOf(':') >= 0) {
            s = JSON_SECRET.matcher(s).replaceAll("$1" + REDACTED + "$3");
        }
        if (s.indexOf('=') >= 0 || s.indexOf(':') >= 0) {
            s = KEY_VALUE_DEVICE_ID.matcher(s).replaceAll("$1$2" + REDACTED);
        }
        if (s.indexOf('@') >= 0) {
            s = EMAIL_PATTERN.matcher(s).replaceAll(REDACTED_EMAIL);
        }
        return s;
    }

    private static String stripControlChars(String input) {
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '\n' || c == '\t' || c >= 0x20) {
                sb.append(c);
            } else if (c == '\r') {
                if (i + 1 >= input.length() || input.charAt(i + 1) != '\n') {
                    sb.append('\n');
                }
            }
        }
        return sb.toString();
    }
}
