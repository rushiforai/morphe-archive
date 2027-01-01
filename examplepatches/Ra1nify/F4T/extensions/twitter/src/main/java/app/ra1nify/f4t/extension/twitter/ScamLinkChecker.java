package app.ra1nify.f4t.extension.twitter;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import java.util.Locale;
import java.util.Set;

/** DM link safety checker for syntax, dangerous domains, and untrusted hosts. */
final class ScamLinkChecker {

    private static final int MAX_URL_LENGTH = 16384;
    private static final int MAX_DISPLAY_HOST_LENGTH = 128;
    private static final long NEW_CONV_WINDOW_MS = 10L * 24L * 60L * 60L * 1000L;

    private ScamLinkChecker() {
    }

    /** Returns a warning for unsafe URLs, or null. */
    static BackendTypes.DmLinkWarning check(String url, Set<String> dangerousDomains,
                                            boolean isRequest, long earliestConvTimestampMs) {
        return check(url, dangerousDomains, isRequest, earliestConvTimestampMs,
                System.currentTimeMillis());
    }

    /** Overload with explicit clock for deterministic checks. */
    static BackendTypes.DmLinkWarning check(String url, Set<String> dangerousDomains,
                                            boolean isRequest, long earliestConvTimestampMs,
                                            long nowMs) {
        if (url == null) return null;
        String cleaned = stripInvisibleChars(url).trim();
        if (cleaned.isEmpty()) return null;

        int authStart = findAuthorityStart(cleaned);
        if (authStart < 0) {
            // Non-http(s) explicit scheme such as mailto: or tel:.
            return null;
        }

        String authority = extractAuthority(cleaned, authStart);
        int at = authority.lastIndexOf('@');
        boolean hasUserinfo = at >= 0;
        String hostPort = hasUserinfo ? authority.substring(at + 1) : authority;
        String displayHost = stripPortAndTrailingDots(hostPort).toLowerCase(Locale.ROOT);
        String shownHost = truncateHost(displayHost);

        if (url.length() > MAX_URL_LENGTH || cleaned.length() > MAX_URL_LENGTH || hasUserinfo) {
            return new BackendTypes.DmLinkWarning(
                    BackendTypes.DmLinkWarning.REASON_UNRECOGNIZED, shownHost);
        }

        if (!isValidDomainSyntax(displayHost)) {
            return new BackendTypes.DmLinkWarning(
                    BackendTypes.DmLinkWarning.REASON_UNRECOGNIZED, shownHost);
        }

        if (matchesDomainSet(displayHost, dangerousDomains)) {
            return new BackendTypes.DmLinkWarning(
                    BackendTypes.DmLinkWarning.REASON_LISTED, shownHost);
        }

        if (!isTrustedHost(displayHost)) {
            boolean isNewConv = earliestConvTimestampMs > 0L
                    && (nowMs - earliestConvTimestampMs) < NEW_CONV_WINDOW_MS;
            if (isRequest || isNewConv) {
                return new BackendTypes.DmLinkWarning(
                        BackendTypes.DmLinkWarning.REASON_NEW_CONV, shownHost);
            }
        }

        return null;
    }

    /** Extracts a cleaned, userinfo-free, port-free host suitable for warning dialogs. */
    static String extractDisplayHost(String url) {
        if (url == null) return "";
        String cleaned = stripInvisibleChars(url).trim();
        if (cleaned.isEmpty()) return "";
        int authStart = findAuthorityStart(cleaned);
        if (authStart < 0) return "";
        String authority = extractAuthority(cleaned, authStart);
        int at = authority.lastIndexOf('@');
        String hostPort = at >= 0 ? authority.substring(at + 1) : authority;
        return truncateHost(stripPortAndTrailingDots(hostPort).toLowerCase(Locale.ROOT));
    }

    /** Strips invisible formatting and bidi override code points. */
    static String stripInvisibleChars(String input) {
        if (input == null || input.isEmpty()) return "";
        StringBuilder sb = null;
        int len = input.length();
        for (int i = 0; i < len; i++) {
            char c = input.charAt(i);
            if (isInvisibleOrBidi(c)) {
                if (sb == null) {
                    sb = new StringBuilder(len - 1);
                    sb.append(input, 0, i);
                }
            } else if (sb != null) {
                sb.append(c);
            }
        }
        return sb != null ? sb.toString() : input;
    }

    private static boolean isInvisibleOrBidi(int c) {
        return c == 133
                || c == 173
                || c == 1564
                || c == 65279
                || (c >= 8203 && c <= 8207)
                || (c >= 8232 && c <= 8238)
                || (c >= 8288 && c <= 8297);
    }

    /** Hardcoded trusted allowlist for first-party X / Twitter hosts. */
    static boolean isTrustedHost(String lowerHost) {
        if (lowerHost == null || lowerHost.isEmpty()) return false;
        return "x.com".equals(lowerHost)
                || "twitter.com".equals(lowerHost)
                || lowerHost.endsWith(".x.com")
                || lowerHost.endsWith(".twitter.com");
    }

    /** Validates ASCII domain syntax. */
    static boolean isValidDomainSyntax(String host) {
        if (host == null || host.isEmpty() || host.length() > 253) return false;
        if (host.charAt(0) == '.' || host.charAt(host.length() - 1) == '.') return false;

        int labelStart = 0;
        int labelCount = 0;
        int len = host.length();
        String lastLabel = "";
        for (int i = 0; i <= len; i++) {
            if (i == len || host.charAt(i) == '.') {
                int labelLen = i - labelStart;
                if (labelLen < 1 || labelLen > 63) return false;
                char first = host.charAt(labelStart);
                char last = host.charAt(i - 1);
                if (first == '-' || last == '-') return false;
                for (int j = labelStart; j < i; j++) {
                    char ch = host.charAt(j);
                    boolean isAsciiLower = ch >= 'a' && ch <= 'z';
                    boolean isAsciiUpper = ch >= 'A' && ch <= 'Z';
                    boolean isDigit = ch >= '0' && ch <= '9';
                    if (!isAsciiLower && !isAsciiUpper && !isDigit && ch != '-') {
                        return false;
                    }
                }
                if (i == len) {
                    lastLabel = host.substring(labelStart, i);
                }
                labelCount++;
                labelStart = i + 1;
            }
        }
        if (labelCount < 2) return false;
        return !isAllDigits(lastLabel);
    }

    private static boolean isAllDigits(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    private static boolean matchesDomainSet(String lowerHost, Set<String> domains) {
        if (lowerHost == null || lowerHost.isEmpty() || domains == null || domains.isEmpty()) {
            return false;
        }
        if (domains.contains(lowerHost)) return true;
        int dot = lowerHost.indexOf('.');
        while (dot >= 0 && dot + 1 < lowerHost.length()) {
            String suffix = lowerHost.substring(dot + 1);
            if (domains.contains(suffix)) return true;
            dot = lowerHost.indexOf('.', dot + 1);
        }
        return false;
    }

    /** Returns the index immediately after "http://" or "https://", 0 for schemeless, or -1 otherwise. */
    private static int findAuthorityStart(String cleaned) {
        int schemeSep = cleaned.indexOf("://");
        if (schemeSep >= 0) {
            String scheme = cleaned.substring(0, schemeSep).toLowerCase(Locale.ROOT);
            if ("http".equals(scheme) || "https".equals(scheme)) {
                return schemeSep + 3;
            }
            return -1;
        }
        // Reject non-web schemes.
        int colon = cleaned.indexOf(':');
        int slash = cleaned.indexOf('/');
        int dot = cleaned.indexOf('.');
        if (colon > 0 && (slash < 0 || colon < slash) && (dot < 0 || colon < dot)) {
            return -1;
        }
        return 0;
    }

    private static String extractAuthority(String cleaned, int start) {
        int len = cleaned.length();
        int end = len;
        for (int i = start; i < len; i++) {
            char c = cleaned.charAt(i);
            if (c == '/' || c == '?' || c == '#' || c == '\\') {
                end = i;
                break;
            }
        }
        return cleaned.substring(start, end);
    }

    private static String stripPortAndTrailingDots(String hostPort) {
        if (hostPort == null || hostPort.isEmpty()) return "";
        String host = hostPort;
        if (host.charAt(0) == '[') {
            int close = host.indexOf(']');
            if (close > 0) {
                host = host.substring(0, close + 1);
            }
        } else {
            int colon = host.indexOf(':');
            if (colon >= 0) {
                host = host.substring(0, colon);
            }
        }
        while (host.length() > 1 && host.charAt(host.length() - 1) == '.') {
            host = host.substring(0, host.length() - 1);
        }
        return host;
    }

    private static String truncateHost(String host) {
        if (host == null) return "";
        if (host.length() <= MAX_DISPLAY_HOST_LENGTH) return host;
        return host.substring(0, MAX_DISPLAY_HOST_LENGTH);
    }
}
