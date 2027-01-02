package dev.jason.gboardpatches.extension.helpfeedback;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic privacy redactor for anonymous in-app diagnostic reports.
 * Only allowlisted extension warnings/errors and crash tags survive filtering,
 * and every surviving line is scrubbed of Unicode user text, secrets, PII,
 * third-party package names, paths, URIs, IPs, MACs, and long numbers.
 */
public final class GboardAnonymousLogSanitizer {
    public static final int MAX_LINE_LENGTH = 220;
    public static final int MAX_DEVICE_MODEL_LENGTH = 64;

    static final Set<String> ALLOWLISTED_LOGCAT_TAGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "GboardAddSymbols",
            "GboardClipboard",
            "GboardClipboardSelectAll",
            "GboardLanFtp",
            "GboardPatches",
            "GboardPatchesBlur",
            "GboardRamblerAutoStop",
            "GboardThemeZipImport",
            "GboardTileSettings",
            "GboardTopRowSwipe",
            "GboardWebClipboard",
            "GboardZhuyinBottomRow",
            "HexInlineMenuView",
            "RamblerAsrModels",
            "RamblerBangla",
            "RamblerBanglaLlm",
            "RamblerBorderPreview",
            "RamblerBtAudio",
            "RamblerByokCleanup",
            "RamblerContacts",
            "RamblerDict",
            "RamblerDirectAsr",
            "RamblerDirectAsrCtrl",
            "RamblerEnhancements",
            "RamblerOfflineClient",
            "RamblerOfflineNative",
            "RamblerOfflineVoice",
            "RamblerOfflineVoiceSel",
            "RamblerScriptFix",
            "RamblerTinyAsr",
            "RamblerUpdater",
            "RamblerVoiceCmd",
            "RamblerVoiceOrb",
            "RamblerVoiceToolbar",
            "RamblerVoiceTranslate",
            "RamblerWaveform",
            "RamblerXmlCacheGuard"
    )));

    static final Set<String> CRASH_LOGCAT_TAGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "AndroidRuntime",
            "art",
            "DEBUG",
            "libc"
    )));

    private static final Set<String> PRESERVED_PACKAGES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "com.google.android.inputmethod.latin",
            "com.aidev2024.ramblerbangla",
            "com.aidev2024.ramblerbangla.dev"
    )));

    private static final String PRESERVED_REPO_URL_PREFIX = "https://github.com/muhib-karim/Rambler-Bangla";

    private static final Pattern CONTROL_AND_BIDI_CHARS =
            Pattern.compile("[\\u0000-\\u001F\\u007F\\u200B-\\u200F\\u202A-\\u202E\\u2060-\\u206F\\uFEFF]");
    private static final Pattern MULTI_SPACE = Pattern.compile(" {2,}");
    private static final Pattern NON_ASCII_RUN = Pattern.compile("[^\\u0020-\\u007E]+");
    private static final Pattern TOKEN_PREFIXES = Pattern.compile(
            "\\b(?:sk-[A-Za-z0-9_-]{12,}|AIza[0-9A-Za-z_-]{20,}|gh[pousr]_[A-Za-z0-9]{20,}|eyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,})\\b");
    private static final Pattern AUTH_SCHEME_TOKEN = Pattern.compile(
            "(?i)\\b(?:Bearer|Basic)\\s+[A-Za-z0-9._~+/=-]{8,}");
    private static final Pattern SECRET_KV = Pattern.compile(
            "(?i)\\b(password|passwd|pwd|secret|token|api[_-]?key|authorization|auth|bearer|cookie|session[_-]?id|pairing[_-]?code|passcode|otp)(\\s*[:=]\\s*)(\"[^\"]*\"|'[^']*'|\\S+)");
    private static final Pattern USER_TEXT_KV = Pattern.compile(
            "(?i)\\b(text|input|output|query|clip|clipboard|word|words|prompt|instruction|snippet|script|spoken|transcript|utterance|before|after|body)(\\s*[:=]\\s*)(\"[^\"]*\"|'[^']*'|\\S+)");
    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern HANDLE = Pattern.compile(
            "(?<![A-Za-z0-9._%+-])@[A-Za-z0-9_]{2,}");
    private static final Pattern HTTP_URL = Pattern.compile(
            "https?://[^\\s)\\]\"'<>]+");
    private static final Pattern CONTENT_URI = Pattern.compile(
            "content://[^\\s:,;)\\]\"']+");
    private static final Pattern FS_PATH = Pattern.compile(
            "/(?:storage|sdcard|mnt|data/user/\\d+|data/data|Users|home)/(?:[^=\\r\\n:,;)\\]\"']*?\\.[A-Za-z0-9]{1,8}(?=$|[\\s:,;)\\]\"'])|[^\\s:,;)\\]\"']+)");
    private static final Pattern MAC_ADDR = Pattern.compile(
            "\\b(?:[0-9a-fA-F]{2}:){5}[0-9a-fA-F]{2}\\b");
    private static final Pattern IPV6_ADDR = Pattern.compile(
            "(?<![0-9A-Fa-f:])(?:(?:[0-9A-Fa-f]{1,4}:){7}[0-9A-Fa-f]{1,4}|(?:[0-9A-Fa-f]{1,4}:){1,7}(?::[0-9A-Fa-f]{1,4}){1,6}|(?:[0-9A-Fa-f]{1,4}:){3,7}[0-9A-Fa-f]{1,4}|(?:[0-9A-Fa-f]{1,4}:){1,7}:|::(?:[0-9A-Fa-f]{1,4}:){0,6}[0-9A-Fa-f]{1,4})(?![0-9A-Fa-f:])");
    private static final Pattern IPV4_ADDR = Pattern.compile(
            "\\b(?:\\d{1,3}\\.){3}\\d{1,3}(?::\\d{1,5})?\\b");
    private static final Pattern PACKAGE_KV = Pattern.compile(
            "(?i)\\b(pkg|package|packageName)(\\s*[:=]\\s*)([A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z0-9_]+)+)");
    private static final Pattern PHONE_INTL = Pattern.compile(
            "\\+\\d[\\d\\s\\-()]{6,}\\d");
    private static final Pattern LONG_DIGITS = Pattern.compile(
            "\\b\\d{7,}\\b");
    private static final Pattern LONG_HEX_BLOB = Pattern.compile(
            "\\b[A-Fa-f0-9]{32,}\\b");
    private static final Pattern LONG_BASE64_BLOB = Pattern.compile(
            "(?<![A-Za-z0-9+/])[A-Za-z0-9+/]{26,}={1,2}(?![A-Za-z0-9+/=])");
    private static final Pattern LONG_QUOTED_DOUBLE = Pattern.compile(
            "\"([^\"\\r\\n]{16,})\"");
    private static final Pattern LONG_QUOTED_SINGLE = Pattern.compile(
            "'([^'\\r\\n]{16,})'");
    // logcat -v brief pads tags shorter than 8 columns before '(', e.g. "F/libc    (  123): ..."
    private static final Pattern LOGCAT_BRIEF_HEADER = Pattern.compile(
            "^([VDIWEFA])/([^(:\\s]+)(?:\\s*\\(\\s*\\d+\\))?:\\s*(.*)$");
    private static final Pattern JAVA_DESCRIPTOR_LIKE = Pattern.compile(
            "^[\\[(]*L[A-Za-z0-9_/$]+;.*$");
    private static final Pattern SAFE_DEVICE_CHARS = Pattern.compile(
            "[^A-Za-z0-9 ._+-]");

    private GboardAnonymousLogSanitizer() { }

    public static String sanitizeLine(String raw) {
        if (raw == null) return "";
        String s = CONTROL_AND_BIDI_CHARS.matcher(raw).replaceAll(" ");
        s = MULTI_SPACE.matcher(s).replaceAll(" ").trim();
        if (s.isEmpty()) return "";

        s = NON_ASCII_RUN.matcher(s).replaceAll("[redacted-text]");
        s = AUTH_SCHEME_TOKEN.matcher(s).replaceAll("<redacted>");
        s = TOKEN_PREFIXES.matcher(s).replaceAll("<redacted>");
        s = SECRET_KV.matcher(s).replaceAll("$1$2<redacted>");
        s = USER_TEXT_KV.matcher(s).replaceAll("$1$2<redacted>");
        s = EMAIL.matcher(s).replaceAll("<email>");
        s = HANDLE.matcher(s).replaceAll("<handle>");
        s = redactUrls(s);
        s = CONTENT_URI.matcher(s).replaceAll("<uri>");
        s = FS_PATH.matcher(s).replaceAll("<path>");
        s = MAC_ADDR.matcher(s).replaceAll("<mac>");
        s = IPV6_ADDR.matcher(s).replaceAll("<ip>");
        s = IPV4_ADDR.matcher(s).replaceAll("<ip>");
        s = redactExternalPackages(s);
        s = PHONE_INTL.matcher(s).replaceAll("<num>");
        s = redactLongNumbers(s);
        s = LONG_HEX_BLOB.matcher(s).replaceAll("<redacted>");
        s = LONG_BASE64_BLOB.matcher(s).replaceAll("<redacted>");
        s = redactLongQuoted(s, LONG_QUOTED_DOUBLE, '"');
        s = redactLongQuoted(s, LONG_QUOTED_SINGLE, '\'');
        s = MULTI_SPACE.matcher(s).replaceAll(" ").trim();

        if (s.length() > MAX_LINE_LENGTH) {
            return s.substring(0, MAX_LINE_LENGTH - 3) + "...";
        }
        return s;
    }

    public static List<String> sanitizeAndDeduplicateLogLines(List<String> rawLines, int maxLines) {
        if (rawLines == null || rawLines.isEmpty() || maxLines <= 0) {
            return Collections.emptyList();
        }
        List<String> filtered = new ArrayList<>();
        for (String raw : rawLines) {
            if (raw == null) continue;
            Matcher m = LOGCAT_BRIEF_HEADER.matcher(raw.trim());
            if (!m.matches()) continue;
            String level = m.group(1);
            String tag = m.group(2);
            String msg = m.group(3);
            if (!isAllowedLevelForTag(level, tag)) continue;
            String sanitizedMsg = sanitizeLine(msg);
            if (sanitizedMsg.isEmpty()) continue;
            String line = level + "/" + tag + ": " + sanitizedMsg;
            if (line.length() > MAX_LINE_LENGTH) {
                line = line.substring(0, MAX_LINE_LENGTH - 3) + "...";
            }
            filtered.add(line);
        }
        if (filtered.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> deduped = new ArrayList<>();
        String prev = null;
        int count = 0;
        for (String line : filtered) {
            if (line.equals(prev)) {
                count++;
            } else {
                if (prev != null) deduped.add(formatCollapsed(prev, count));
                prev = line;
                count = 1;
            }
        }
        if (prev != null) deduped.add(formatCollapsed(prev, count));

        if (deduped.size() > maxLines) {
            return Collections.unmodifiableList(new ArrayList<>(deduped.subList(deduped.size() - maxLines, deduped.size())));
        }
        return Collections.unmodifiableList(deduped);
    }

    public static String sanitizeDeviceModel(String manufacturer, String model) {
        String mfg = cleanDevicePart(manufacturer);
        String mdl = cleanDevicePart(model);
        String combined;
        if (mfg.isEmpty()) {
            combined = mdl;
        } else if (mdl.isEmpty()) {
            combined = mfg;
        } else if (mdl.toLowerCase(Locale.ROOT).startsWith(mfg.toLowerCase(Locale.ROOT))) {
            combined = mdl;
        } else {
            combined = mfg + " " + mdl;
        }
        combined = MULTI_SPACE.matcher(combined).replaceAll(" ").trim();
        if (combined.isEmpty()) return "Unknown device";
        if (combined.length() > MAX_DEVICE_MODEL_LENGTH) {
            return combined.substring(0, MAX_DEVICE_MODEL_LENGTH).trim();
        }
        return combined;
    }

    static boolean isAllowedLevelForTag(String level, String tag) {
        if (level == null || tag == null) return false;
        if (ALLOWLISTED_LOGCAT_TAGS.contains(tag)) {
            return "W".equals(level) || "E".equals(level) || "F".equals(level) || "A".equals(level);
        }
        if (CRASH_LOGCAT_TAGS.contains(tag)) {
            return "E".equals(level) || "F".equals(level) || "A".equals(level);
        }
        return false;
    }

    private static String cleanDevicePart(String raw) {
        if (raw == null) return "";
        return MULTI_SPACE.matcher(SAFE_DEVICE_CHARS.matcher(raw).replaceAll(" ")).replaceAll(" ").trim();
    }

    private static String formatCollapsed(String line, int count) {
        if (count <= 1) return line;
        String suffix = " (x" + count + ")";
        if (line.length() + suffix.length() <= MAX_LINE_LENGTH) {
            return line + suffix;
        }
        int keep = Math.max(16, MAX_LINE_LENGTH - suffix.length() - 3);
        return line.substring(0, keep) + "..." + suffix;
    }

    private static String redactUrls(String input) {
        Matcher m = HTTP_URL.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String url = m.group();
            String replacement = "<url>";
            if (url.startsWith(PRESERVED_REPO_URL_PREFIX)) {
                int cut = url.length();
                int q = url.indexOf('?');
                if (q >= 0 && q < cut) cut = q;
                int h = url.indexOf('#');
                if (h >= 0 && h < cut) cut = h;
                replacement = url.substring(0, cut);
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String redactExternalPackages(String input) {
        Matcher m = PACKAGE_KV.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String pkg = m.group(3);
            if (PRESERVED_PACKAGES.contains(pkg)) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group()));
            } else {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + m.group(2) + "<app>"));
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String redactLongNumbers(String input) {
        Matcher m = LONG_DIGITS.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            int start = m.start();
            boolean preserve = false;
            if (start > 0 && input.charAt(start - 1) == '.') {
                preserve = true;
            } else if (start >= 2 && input.charAt(start - 2) == '0'
                    && (input.charAt(start - 1) == 'x' || input.charAt(start - 1) == 'X')) {
                preserve = true;
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(preserve ? m.group() : "<num>"));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String redactLongQuoted(String input, Pattern pattern, char quote) {
        Matcher m = pattern.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String inner = m.group(1);
            boolean hasWhitespace = inner.indexOf(' ') >= 0 || inner.indexOf('\t') >= 0;
            if (hasWhitespace && !JAVA_DESCRIPTOR_LIKE.matcher(inner).matches()) {
                m.appendReplacement(sb, Matcher.quoteReplacement(quote + "<redacted>" + quote));
            } else {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group()));
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
