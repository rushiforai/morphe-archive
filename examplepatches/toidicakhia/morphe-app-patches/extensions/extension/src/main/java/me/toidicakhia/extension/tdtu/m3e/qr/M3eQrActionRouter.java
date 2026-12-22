package me.toidicakhia.extension.tdtu.m3e.qr;

import java.net.URI;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.m3e.screens.M3eScreenKit;

/**
 * Pure-Java classifier for decoded QR/barcode payloads.
 *
 * <p>Blocks unsafe URI schemes and spoofed lookalike domains, extracts metadata from TDTU Web
 * Login JSON payloads without touching Android {@code org.json} stubs, and reuses
 * {@link M3eScreenKit#isAllowedTdtuPortalUrl(String)} / {@link M3eScreenKit#isSafeHttpUrl(String)}.
 */
public final class M3eQrActionRouter {

    public static final int MAX_PAYLOAD_LENGTH = 4096;

    private static final String[] UNSAFE_SCHEMES = {
            "javascript:",
            "file:",
            "intent:",
            "content:",
            "data:",
            "vbscript:"
    };

    private static final Pattern ATTENDANCE_PIN_PATTERN =
            Pattern.compile("^[A-Za-z0-9_-]{4,16}$");
    private static final Pattern NUMERIC_STUDENT_OR_BARCODE_PATTERN =
            Pattern.compile("^\\d{8,16}$");

    private M3eQrActionRouter() {
    }

    public enum Kind {
        TDTU_PORTAL_URL,
        TDTU_WEB_LOGIN,
        ATTENDANCE_CODE,
        EXTERNAL_HTTP_URL,
        PLAIN_TEXT
    }

    public static final class ParsedQr {
        public final Kind kind;
        public final String rawValue;
        public final String primaryText;
        public final String device;
        public final String time;
        public final String location;
        public final String codeOrToken;

        public ParsedQr(
                Kind kind,
                String rawValue,
                String primaryText,
                String device,
                String time,
                String location,
                String codeOrToken
        ) {
            this.kind = kind != null ? kind : Kind.PLAIN_TEXT;
            this.rawValue = safeTrim(rawValue);
            this.primaryText = safeTrim(primaryText);
            this.device = safeTrim(device);
            this.time = safeTrim(time);
            this.location = safeTrim(location);
            this.codeOrToken = safeTrim(codeOrToken);
        }
    }

    public static ParsedQr classify(String rawValue) {
        if (rawValue == null) {
            return plain("");
        }
        String trimmed = rawValue.trim();
        if (trimmed.isEmpty()) {
            return plain("");
        }
        if (trimmed.length() > MAX_PAYLOAD_LENGTH) {
            return plain(trimmed.substring(0, MAX_PAYLOAD_LENGTH).trim());
        }

        // Immediately downgrade unsafe URI schemes to PLAIN_TEXT (never treated as URLs).
        if (startsWithUnsafeScheme(trimmed)) {
            return plain(trimmed);
        }

        if (M3eScreenKit.isAllowedTdtuPortalUrl(trimmed)) {
            String code = extractAttendanceQueryParam(trimmed);
            return new ParsedQr(Kind.TDTU_PORTAL_URL, trimmed, trimmed, "", "", "", code);
        }

        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            ParsedQr webLogin = tryParseWebLoginJson(trimmed);
            if (webLogin != null) {
                return webLogin;
            }
        }

        if (ATTENDANCE_PIN_PATTERN.matcher(trimmed).matches()
                && !NUMERIC_STUDENT_OR_BARCODE_PATTERN.matcher(trimmed).matches()) {
            return new ParsedQr(Kind.ATTENDANCE_CODE, trimmed, trimmed, "", "", "", trimmed);
        }

        if (M3eScreenKit.isSafeHttpUrl(trimmed)) {
            return new ParsedQr(Kind.EXTERNAL_HTTP_URL, trimmed, trimmed, "", "", "", "");
        }

        return plain(trimmed);
    }

    private static ParsedQr plain(String value) {
        return new ParsedQr(Kind.PLAIN_TEXT, value, value, "", "", "", "");
    }

    private static String safeTrim(String value) {
        return value != null ? value.trim() : "";
    }

    private static boolean startsWithUnsafeScheme(String trimmed) {
        String lower = trimmed.toLowerCase(Locale.ROOT);
        for (String scheme : UNSAFE_SCHEMES) {
            if (lower.startsWith(scheme)) {
                return true;
            }
        }
        return false;
    }

    private static String extractAttendanceQueryParam(String url) {
        try {
            URI uri = new URI(url);
            String query = uri.getRawQuery();
            if (query == null || query.isEmpty()) {
                return "";
            }
            String shortCode = "";
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                if (pair.isEmpty()) {
                    continue;
                }
                int eq = pair.indexOf('=');
                if (eq <= 0 || eq >= pair.length() - 1) {
                    continue;
                }
                String key = pair.substring(0, eq).toLowerCase(Locale.ROOT);
                if ("code".equals(key)) {
                    String decoded = decodeQueryComponent(pair.substring(eq + 1));
                    if (!decoded.isEmpty()) {
                        return decoded;
                    }
                } else if ("c".equals(key) && shortCode.isEmpty()) {
                    shortCode = decodeQueryComponent(pair.substring(eq + 1));
                }
            }
            return shortCode;
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String decodeQueryComponent(String raw) {
        try {
            return URLDecoder.decode(raw, "UTF-8").trim();
        } catch (Exception ignored) {
            return raw.trim();
        }
    }

    private static ParsedQr tryParseWebLoginJson(String json) {
        Map<String, String> fields = extractTopLevelJsonFields(json);
        if (fields.isEmpty()) {
            return null;
        }

        String token = firstNonEmpty(fields, "token");
        String code = firstNonEmpty(fields, "code");
        String action = firstNonEmpty(fields, "action");
        String device = firstNonEmpty(fields, "thietbi", "device");
        String location = firstNonEmpty(fields, "diadiem", "location");
        String time = firstNonEmpty(fields, "thoigian", "time");

        boolean matched = !token.isEmpty()
                || !code.isEmpty()
                || !action.isEmpty();
        if (!matched) {
            return null;
        }

        String codeOrToken = !token.isEmpty() ? token : (!code.isEmpty() ? code : action);
        String primaryText = buildLoginPrimaryText(device, location, time, action, codeOrToken, json);
        return new ParsedQr(Kind.TDTU_WEB_LOGIN, json, primaryText, device, time, location, codeOrToken);
    }

    private static String firstNonEmpty(Map<String, String> fields, String... keys) {
        for (String key : keys) {
            String value = fields.get(key);
            if (value != null) {
                String trimmed = value.trim();
                if (!trimmed.isEmpty()) {
                    return trimmed;
                }
            }
        }
        return "";
    }

    private static String buildLoginPrimaryText(
            String device,
            String location,
            String time,
            String action,
            String codeOrToken,
            String fallback
    ) {
        StringBuilder sb = new StringBuilder();
        appendSegment(sb, device);
        appendSegment(sb, location);
        appendSegment(sb, time);
        if (sb.length() > 0) {
            return sb.toString();
        }
        if (!action.isEmpty()) {
            return action;
        }
        if (!codeOrToken.isEmpty()) {
            return codeOrToken;
        }
        return fallback;
    }

    private static void appendSegment(StringBuilder sb, String part) {
        if (part == null || part.isEmpty()) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(" • ");
        }
        sb.append(part);
    }

    /**
     * Minimal pure-Java JSON object field extractor for top-level keys.
     * Supports escaped strings, primitive values (captured as text), and skipping nested containers.
     * Keys are normalized to lower-case {@link Locale#ROOT}.
     */
    private static Map<String, String> extractTopLevelJsonFields(String json) {
        HashMap<String, String> result = new HashMap<>();
        int n = json.length();
        int i = skipWs(json, 0, n);
        if (i >= n || json.charAt(i) != '{') {
            return result;
        }
        i++;
        boolean hasPair = false;
        boolean expectPairOrClose = true;
        boolean needComma = false;
        while (i < n) {
            i = skipWs(json, i, n);
            if (i >= n) {
                break;
            }
            char c = json.charAt(i);
            if (c == '}') {
                if (expectPairOrClose && hasPair) {
                    return new HashMap<>();
                }
                if (skipWs(json, i + 1, n) != n) {
                    return new HashMap<>();
                }
                return result;
            }
            if (c == ',') {
                if (!needComma) {
                    return new HashMap<>();
                }
                needComma = false;
                expectPairOrClose = true;
                i++;
                continue;
            }
            if (needComma) {
                return new HashMap<>();
            }
            if (c != '"') {
                return new HashMap<>();
            }
            String[] keyOut = new String[1];
            int afterKey = readJsonString(json, i, n, keyOut);
            if (afterKey < 0) {
                return new HashMap<>();
            }
            i = skipWs(json, afterKey, n);
            if (i >= n || json.charAt(i) != ':') {
                return new HashMap<>();
            }
            i = skipWs(json, i + 1, n);
            if (i >= n) {
                return new HashMap<>();
            }

            String lowerKey = keyOut[0].trim().toLowerCase(Locale.ROOT);
            char valStart = json.charAt(i);
            if (valStart == '"') {
                String[] valOut = new String[1];
                int afterVal = readJsonString(json, i, n, valOut);
                if (afterVal < 0) {
                    return new HashMap<>();
                }
                if (!lowerKey.isEmpty()) {
                    result.put(lowerKey, valOut[0]);
                }
                i = afterVal;
            } else if (valStart == '{' || valStart == '[') {
                int afterNested = skipNested(json, i, n);
                if (afterNested < 0) {
                    return new HashMap<>();
                }
                i = afterNested;
            } else {
                int valEnd = i;
                while (valEnd < n) {
                    char vc = json.charAt(valEnd);
                    if (vc == ',' || vc == '}') {
                        break;
                    }
                    valEnd++;
                }
                String rawPrimitive = json.substring(i, valEnd).trim();
                if (!lowerKey.isEmpty() && !"null".equalsIgnoreCase(rawPrimitive)) {
                    result.put(lowerKey, rawPrimitive);
                }
                i = valEnd;
            }
            hasPair = true;
            needComma = true;
            expectPairOrClose = false;
        }
        return new HashMap<>();
    }

    private static int skipWs(String s, int pos, int end) {
        while (pos < end) {
            char c = s.charAt(pos);
            if (c != ' ' && c != '\t' && c != '\r' && c != '\n') {
                break;
            }
            pos++;
        }
        return pos;
    }

    private static int readJsonString(String s, int startQuote, int end, String[] out) {
        if (startQuote >= end || s.charAt(startQuote) != '"') {
            return -1;
        }
        StringBuilder sb = new StringBuilder();
        int i = startQuote + 1;
        while (i < end) {
            char c = s.charAt(i++);
            if (c == '"') {
                out[0] = sb.toString();
                return i;
            }
            if (c == '\\') {
                if (i >= end) {
                    return -1;
                }
                char esc = s.charAt(i++);
                switch (esc) {
                    case '"':
                        sb.append('"');
                        break;
                    case '\\':
                        sb.append('\\');
                        break;
                    case '/':
                        sb.append('/');
                        break;
                    case 'b':
                        sb.append('\b');
                        break;
                    case 'f':
                        sb.append('\f');
                        break;
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case 'u':
                        if (i + 4 > end) {
                            return -1;
                        }
                        int codePoint = parseHex4(s, i);
                        if (codePoint < 0) {
                            return -1;
                        }
                        sb.append((char) codePoint);
                        i += 4;
                        break;
                    default:
                        sb.append(esc);
                        break;
                }
            } else {
                sb.append(c);
            }
        }
        return -1;
    }

    private static int parseHex4(String s, int offset) {
        int val = 0;
        for (int j = 0; j < 4; j++) {
            char c = s.charAt(offset + j);
            int d;
            if (c >= '0' && c <= '9') {
                d = c - '0';
            } else if (c >= 'a' && c <= 'f') {
                d = 10 + (c - 'a');
            } else if (c >= 'A' && c <= 'F') {
                d = 10 + (c - 'A');
            } else {
                return -1;
            }
            val = (val << 4) | d;
        }
        return val;
    }

    private static int skipNested(String s, int start, int end) {
        int depth = 0;
        boolean inString = false;
        int i = start;
        while (i < end) {
            char c = s.charAt(i++);
            if (inString) {
                if (c == '\\') {
                    if (i >= end) {
                        return -1;
                    }
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (c == '"') {
                inString = true;
            } else if (c == '{' || c == '[') {
                depth++;
            } else if (c == '}' || c == ']') {
                depth--;
                if (depth == 0) {
                    return i;
                }
                if (depth < 0) {
                    return -1;
                }
            }
        }
        return -1;
    }
}
