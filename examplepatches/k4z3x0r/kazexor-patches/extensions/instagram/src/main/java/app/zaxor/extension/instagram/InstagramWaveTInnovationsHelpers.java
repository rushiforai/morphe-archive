package app.zaxor.extension.instagram;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 10 Original Wave T Instagram X0R Flagship Innovations:
 * 1. Reels Audio-Only Focus & Podcast Mode
 * 2. Smart Daily Reels & Feed Time Budget
 * 3. Media Resolution, Codec & CDN Metadata Inspector
 * 4. DM Link Phishing & Lookalike Domain Shield (O(N), zero backtracking)
 * 5. DM Sensitive Secret & Token Leak Guard (O(N), AWS/GitHub/API/JWT/PEM/PGP/Luhn+IIN)
 * 6. Comment & Caption Keyword Mute Filter (O(N), ReDoS-proof)
 * 7. High-Contrast Dyslexia & Reader Caption Typography (reversible view-tagged)
 * 8. Offline Saved-Collections Markdown Exporter (escaped, URL-allowlisted, toggle-gated)
 * 9. Hardware ColorMatrix Grayscale Bedtime Filter (non-redundant layer caching)
 * 10. One-Tap Curated X0R Quick-Profile Preset Switcher with Focus-Lock & App-PIN-safe Rollback
 *
 * Strictly 100% Non-Root, Android API 26+, zero network telemetry, Master-Pause aware.
 */
public final class InstagramWaveTInnovationsHelpers {

    private static final int MAX_MUTED_KEYWORDS = 64;
    private static final int MAX_SAVED_COLLECTIONS_ITEMS = 300;
    private static final int MAX_CAPTION_WALK_DEPTH = 14;
    private static final int MAX_SECRET_SCAN_CHARS = 32_768;
    private static final int MAX_ENTRY_NAME_CACHE = 1024;

    private static final int TAG_CAPTION_DIRTY = 0x5A585440;     // "ZXT@"
    private static final int TAG_CAP_ORIG_MULT = 0x5A585441;     // "ZXTA"
    private static final int TAG_CAP_ORIG_ADD = 0x5A585442;      // "ZXTB"
    private static final int TAG_CAP_ORIG_LETTER = 0x5A585443;   // "ZXTC"

    private static final Pattern OPAQUE_TOSTRING_RE = Pattern.compile("^[^\\s=,:()]+@[0-9a-fA-F]+$");
    private static final Pattern EXTRACT_URL_RE =
            Pattern.compile("(?:https?|javascript|data|file|intent):[^\\s<>\"'\\)\\]]+", Pattern.CASE_INSENSITIVE);

    private static final Set<String> SHORTENER_HOSTS = new HashSet<>();
    private static final Set<String> PROFILE_MANAGED_IDS = new LinkedHashSet<>();

    static {
        Collections.addAll(SHORTENER_HOSTS,
                "bit.ly", "tinyurl.com", "t.co", "rb.gy", "is.gd", "cutt.ly",
                "shorturl.at", "ow.ly", "buff.ly", "rebrand.ly", "tiny.cc");
        // Strictly excludes security controls (APP_BIOMETRIC_LOCK, ALLOW_SCREENSHOTS)
        Collections.addAll(PROFILE_MANAGED_IDS,
                "hide_feed_ads", "hide_reels_stories_ads", "hide_suggested_posts", "hide_explore_grid",
                "hide_reels_in_feed", "hide_like_buttons", "grayscale_bedtime_filter",
                "ghost_stories", "ghost_live", "ghost_dm_seen", "ghost_typing", "ghost_online_status",
                "block_screenshot_detection", "dm_phishing_link_shield", "dm_secret_leak_guard",
                "full_resolution_uploads", "upload_video_60fps_bitrate", "keep_hdr_uploads",
                "full_res_photo_loader", "media_metadata_inspector", "saved_collections_exporter",
                "hide_meta_ai", "block_ai_studio_characters", "block_genai_prompts",
                "hide_threads_crossposts", "sanitize_share_links", "sanitize_incoming_intents");
    }

    private static volatile int dailyReelsBudgetMinutes = 30;
    private static volatile int dailyReelsDayKey = -1;
    private static volatile long dailyReelsUsedMs = 0L;
    private static volatile long reelsForegroundStartMs = 0L;

    private static volatile String lastMediaSpecsSummary = "";
    private static volatile String lastRedactedMediaSpecsSummary = "";
    private static final Object KEYWORDS_LOCK = new Object();
    private static final List<String> MUTED_KEYWORDS = new ArrayList<>();

    private static final Object COLLECTIONS_LOCK = new Object();
    private static final Map<String, SavedCollectionRecord> SAVED_COLLECTION_VAULT =
            new LinkedHashMap<String, SavedCollectionRecord>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, SavedCollectionRecord> eldest) {
                    return size() > MAX_SAVED_COLLECTIONS_ITEMS;
                }
            };

    private static final Object PROFILE_LOCK = new Object();
    private static final Map<String, Boolean> PROFILE_ROLLBACK_SNAPSHOT = new HashMap<>();
    private static volatile String activeX0rProfile = "balanced_x0r";
    private static String previousX0rProfile = "balanced_x0r";

    private static final Map<Activity, Boolean> GRAYSCALE_OWNED_WINDOWS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final ConcurrentHashMap<Integer, String> ENTRY_NAME_CACHE = new ConcurrentHashMap<>();

    private InstagramWaveTInnovationsHelpers() {
    }

    public static final class SavedCollectionRecord {
        public final String collectionName;
        public final String mediaId;
        public final String author;
        public final String canonicalUrl;
        public final long savedAtMs;

        public SavedCollectionRecord(String collectionName, String mediaId, String author, String canonicalUrl, long savedAtMs) {
            this.collectionName = collectionName;
            this.mediaId = mediaId;
            this.author = author;
            this.canonicalUrl = canonicalUrl;
            this.savedAtMs = savedAtMs;
        }
    }

    private static boolean isActive(String id) {
        InstagramPatchFeature f = InstagramPatchFeature.byId(id);
        return f != null && InstagramSettings.isActive(f);
    }

    // ── 1. Reels Audio-Only Focus & Podcast Mode ───────────────────────────────

    public static boolean shouldUseAudioOnlyBandwidthMode() {
        return isActive("reels_audio_only_focus");
    }

    public static int selectAudioOnlyVideoCapBitrate(int requestedBitrateBps) {
        if (!isActive("reels_audio_only_focus")) {
            return requestedBitrateBps;
        }
        return Math.min(Math.max(120_000, requestedBitrateBps), 180_000);
    }

    // ── 2. Smart Daily Reels & Feed Time Budget ────────────────────────────────

    private static int currentLocalDayKey() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR);
    }

    public static void setDailyReelsBudgetMinutes(int minutes) {
        dailyReelsBudgetMinutes = Math.max(5, Math.min(minutes, 240));
    }

    public static int getDailyReelsBudgetMinutes() {
        return dailyReelsBudgetMinutes;
    }

    public static synchronized void onReelsForegroundTick(long deltaMs) {
        if (deltaMs <= 0L || deltaMs > 300_000L) {
            return;
        }
        int today = currentLocalDayKey();
        if (dailyReelsDayKey != today) {
            dailyReelsDayKey = today;
            dailyReelsUsedMs = 0L;
        }
        dailyReelsUsedMs += deltaMs;
    }

    public static synchronized int getDailyReelsUsedMinutes() {
        int today = currentLocalDayKey();
        if (dailyReelsDayKey != today) {
            return 0;
        }
        return (int) (dailyReelsUsedMs / 60_000L);
    }

    public static synchronized boolean isDailyReelsBudgetExceeded() {
        if (!isActive("daily_reels_time_budget")) {
            return false;
        }
        int today = currentLocalDayKey();
        if (dailyReelsDayKey != today) {
            dailyReelsDayKey = today;
            dailyReelsUsedMs = 0L;
            return false;
        }
        return dailyReelsUsedMs >= ((long) dailyReelsBudgetMinutes * 60_000L);
    }

    public static synchronized void resetDailyReelsBudgetForTest() {
        dailyReelsDayKey = currentLocalDayKey();
        dailyReelsUsedMs = 0L;
        reelsForegroundStartMs = 0L;
    }

    public static void flushReelsSessionClockIfRunning() {
        long start = reelsForegroundStartMs;
        if (start > 0L) {
            reelsForegroundStartMs = 0L;
            long delta = System.currentTimeMillis() - start;
            if (delta > 1_000L) {
                onReelsForegroundTick(Math.min(delta, 300_000L));
            }
        }
    }

    // ── 3. Media Resolution, Codec & CDN Metadata Inspector ────────────────────

    public static void captureMediaTechSpecs(String mediaId, int width, int height, String codec, long durationMs, String host) {
        if (!isActive("media_metadata_inspector")) {
            return;
        }
        String safeId = mediaId != null && !mediaId.isEmpty() ? sanitizeOneLine(mediaId, 48) : "media";
        String safeCodec = (codec != null && !codec.isEmpty()) ? sanitizeOneLine(codec, 24) : "auto";
        String safeHost = (host != null && !host.isEmpty()) ? sanitizeOneLine(host, 64) : "cdn";
        String dur = durationMs > 0L ? String.format(Locale.US, " %.1fs", durationMs / 1000.0) : "";
        String ratio = (width > 0 && height > 0) ? String.format(Locale.US, "%.2f", (double) width / (double) height) : "?";
        lastMediaSpecsSummary = safeId + " | " + width + "x" + height + " (" + ratio + ") | " + safeCodec + dur + " | " + safeHost;
        lastRedactedMediaSpecsSummary = width + "x" + height + " (" + ratio + ") | " + safeCodec + dur;
    }

    public static String getLastMediaSpecsSummary() {
        if (!isActive("media_metadata_inspector")) {
            return InstagramI18n.t("Trình kiểm tra thông số đang tắt.", "Media metadata inspector is disabled.");
        }
        return lastMediaSpecsSummary.isEmpty()
                ? InstagramI18n.t("Chưa có thông số phương tiện gần đây.", "No recent media specs captured yet.")
                : lastMediaSpecsSummary;
    }

    /** Redacted summary (omits mediaId and raw CDN host) safe for Diagnostics clipboard dumps. */
    public static String getRedactedMediaSpecsSummary() {
        if (!isActive("media_metadata_inspector")) {
            return InstagramI18n.t("Đang tắt", "Disabled");
        }
        return lastRedactedMediaSpecsSummary.isEmpty()
                ? InstagramI18n.t("Chưa có dữ liệu", "None captured yet")
                : lastRedactedMediaSpecsSummary;
    }

    // ── 4. DM Link Phishing & Lookalike Domain Shield (O(N), Zero ReDoS) ───────

    public static String inspectLinkSafety(String rawUrl) {
        if (!isActive("dm_phishing_link_shield") || rawUrl == null) {
            return null;
        }
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > 4096) {
            return "Oversized suspicious URL";
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("javascript:") || lower.startsWith("data:")
                || lower.startsWith("file:") || lower.startsWith("intent:")) {
            return "Dangerous non-HTTP URI scheme";
        }
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return null;
        }
        // Compute authority boundary on `trimmed` directly to avoid Unicode toLowerCase index-drift crashes
        int schemeEnd = trimmed.indexOf("://") + 3;
        int authorityEnd = trimmed.length();
        for (int i = schemeEnd; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c == '/' || c == '?' || c == '#' || c == '\\') {
                authorityEnd = i;
                break;
            }
        }
        if (authorityEnd < trimmed.length() && trimmed.charAt(authorityEnd) == '\\') {
            return "Backslash authority confusion URL";
        }
        String authorityRaw = trimmed.substring(schemeEnd, authorityEnd);
        String authorityLower = authorityRaw.toLowerCase(Locale.ROOT);
        if (authorityLower.contains("@")) {
            return "Userinfo @ authority spoof";
        }
        if (authorityLower.startsWith("[")) {
            return "Direct IPv6 address URL";
        }
        String host = authorityLower;
        int colonIdx = host.indexOf(':');
        if (colonIdx >= 0) {
            host = host.substring(0, colonIdx);
        }
        while (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        if (host.isEmpty()) {
            return "Empty URL host";
        }
        if (host.contains("xn--")) {
            return "Punycode / IDN homoglyph domain";
        }
        String hostRaw = authorityRaw;
        int rawColon = hostRaw.indexOf(':');
        if (rawColon >= 0) {
            hostRaw = hostRaw.substring(0, rawColon);
        }
        while (hostRaw.endsWith(".")) {
            hostRaw = hostRaw.substring(0, hostRaw.length() - 1);
        }
        if (hasMixedScriptHomoglyphLabel(hostRaw)) {
            return "Mixed-script homoglyph domain";
        }
        if (isDirectIpHost(host)) {
            return "Direct IP address URL";
        }
        for (String shortener : SHORTENER_HOSTS) {
            if (host.equals(shortener) || host.endsWith("." + shortener)) {
                return "Opaque URL shortener redirect";
            }
        }
        boolean isOfficialHost = host.equals("instagram.com") || host.endsWith(".instagram.com")
                || host.equals("facebook.com") || host.endsWith(".facebook.com")
                || host.equals("meta.com") || host.endsWith(".meta.com");
        if (!isOfficialHost && looksLikeImpersonatedBrandHost(host)) {
            return "Impersonated Meta/Instagram domain";
        }
        String tailLower = authorityEnd < trimmed.length()
                ? trimmed.substring(authorityEnd).toLowerCase(Locale.ROOT)
                : "";
        if (!isOfficialHost && (tailLower.contains("verify-badge") || tailLower.contains("copyright-appeal")
                || tailLower.contains("login-instagram") || tailLower.contains("meta-verified-free"))) {
            return "Suspicious credential-phishing path";
        }
        return null;
    }

    /**
     * Checks each DNS label independently using UnicodeScript (API 24+): legitimate accented Latin
     * domains (e.g. münchen.de, nhàhàng.vn) are pure LATIN and pass cleanly, while a single label
     * mixing LATIN with Cyrillic/Greek/Armenian/etc. homoglyphs is flagged.
     */
    private static boolean hasMixedScriptHomoglyphLabel(String hostRaw) {
        if (hostRaw == null || hostRaw.isEmpty()) {
            return false;
        }
        String[] labels = hostRaw.split("\\.");
        for (String label : labels) {
            boolean hasLatin = false;
            boolean hasOtherScript = false;
            for (int i = 0; i < label.length(); ) {
                int cp = label.codePointAt(i);
                i += Character.charCount(cp);
                if (!Character.isLetter(cp)) {
                    continue;
                }
                if (Build.VERSION.SDK_INT >= 24) {
                    Character.UnicodeScript script = Character.UnicodeScript.of(cp);
                    if (script == Character.UnicodeScript.LATIN) {
                        hasLatin = true;
                    } else if (script != Character.UnicodeScript.COMMON && script != Character.UnicodeScript.INHERITED) {
                        hasOtherScript = true;
                    }
                } else {
                    // Fallback for JVM unit-test runtime where Build.VERSION.SDK_INT == 0
                    Character.UnicodeScript script = Character.UnicodeScript.of(cp);
                    if (script == Character.UnicodeScript.LATIN) {
                        hasLatin = true;
                    } else if (script != Character.UnicodeScript.COMMON && script != Character.UnicodeScript.INHERITED) {
                        hasOtherScript = true;
                    }
                }
                if (hasLatin && hasOtherScript) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Detects dotted-quad IPv4, shorthand IPv4 (127.1, 192.168.1), integer decimal IP (2130706433),
     * hex IP (e.g. 0x0a000001), and octal IP (0177.0.0.1).
     */
    private static boolean isDirectIpHost(String host) {
        if (host == null || host.isEmpty()) {
            return false;
        }
        if (host.indexOf(':') >= 0) {
            return true;
        }
        String[] parts = host.split("\\.", -1);
        if (parts.length < 1 || parts.length > 4) {
            return false;
        }
        for (String part : parts) {
            if (part.isEmpty()) {
                return false;
            }
            if (!isNumericIpPart(part)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isNumericIpPart(String part) {
        if (part.startsWith("0x") || part.startsWith("0X")) {
            if (part.length() <= 2 || part.length() > 10) return false;
            for (int i = 2; i < part.length(); i++) {
                char c = part.charAt(i);
                boolean hex = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
                if (!hex) return false;
            }
            return true;
        }
        if (part.length() > 10) {
            return false;
        }
        for (int i = 0; i < part.length(); i++) {
            char c = part.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    /**
     * Label/token-boundary brand spoof detection: catches instagram-verify.com, login.meta.evil.com,
     * meta-support.net, facebook-appeal.xyz WITHOUT false-flagging metacritic.com or metamask.io.
     */
    private static boolean looksLikeImpersonatedBrandHost(String host) {
        String[] labels = host.split("\\.");
        for (String label : labels) {
            if (label.contains("instagram") || label.contains("facebook")) {
                return true;
            }
            if ("meta".equals(label)) {
                return true;
            }
            String[] tokens = label.split("[-_]");
            for (String tok : tokens) {
                if ("meta".equals(tok) || "instagrm".equals(tok) || "lnstagram".equals(tok)) {
                    return true;
                }
            }
        }
        return false;
    }

    // ── 5. DM Sensitive Secret & Token Leak Guard (O(N), Zero ReDoS) ───────────

    public static String detectSensitiveOutboundSecret(String text) {
        if (!isActive("dm_secret_leak_guard") || text == null || text.length() < 13) {
            return null;
        }
        String sample = text.length() > MAX_SECRET_SCAN_CHARS ? text.substring(0, MAX_SECRET_SCAN_CHARS) : text;
        if ((sample.contains("-----BEGIN ") && sample.contains("PRIVATE KEY-----"))
                || (sample.contains("-----BEGIN PGP ") && sample.contains("PRIVATE KEY BLOCK-----"))) {
            return "Private cryptographic key";
        }
        if (containsPrefixToken(sample, "AKIA", 16, true) || containsPrefixToken(sample, "ASIA", 16, true)) {
            return "AWS access key ID";
        }
        if (containsPrefixToken(sample, "ghp_", 24, false)
                || containsPrefixToken(sample, "gho_", 24, false)
                || containsPrefixToken(sample, "ghu_", 24, false)
                || containsPrefixToken(sample, "ghs_", 24, false)
                || containsPrefixToken(sample, "ghr_", 24, false)
                || containsPrefixToken(sample, "github_pat_", 20, false)) {
            return "GitHub personal access token";
        }
        if (containsPrefixToken(sample, "sk-proj-", 20, false)
                || containsPrefixToken(sample, "sk-ant-", 20, false)
                || containsPrefixToken(sample, "sk_live_", 20, false)
                || containsPrefixToken(sample, "AIza", 30, false)
                || containsPrefixToken(sample, "xoxb-", 20, false)
                || containsPrefixToken(sample, "xoxp-", 20, false)
                || containsPrefixToken(sample, "xoxa-", 20, false)
                || containsPrefixToken(sample, "xoxs-", 20, false)) {
            return "API secret key";
        }
        if (containsCaseInsensitivePrefixToken(sample, "bearer ", 24) || containsRawJwtToken(sample)) {
            return "Bearer authorization token";
        }
        if (containsLuhnPaymentCard(sample)) {
            return "Payment card number";
        }
        return null;
    }

    private static boolean containsPrefixToken(String text, String prefix, int minTailLen, boolean upperAlphaNumOnly) {
        int idx = 0;
        while ((idx = text.indexOf(prefix, idx)) >= 0) {
            int start = idx + prefix.length();
            int len = 0;
            while (start + len < text.length()) {
                char c = text.charAt(start + len);
                boolean ok = upperAlphaNumOnly
                        ? ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))
                        : isTokenChar(c);
                if (!ok) break;
                len++;
            }
            if (len >= minTailLen) {
                return true;
            }
            idx = start;
        }
        return false;
    }

    private static boolean containsCaseInsensitivePrefixToken(String text, String lowerPrefix, int minTailLen) {
        String lower = text.toLowerCase(Locale.ROOT);
        int idx = 0;
        while ((idx = lower.indexOf(lowerPrefix, idx)) >= 0) {
            int start = idx + lowerPrefix.length();
            while (start < text.length() && text.charAt(start) == ' ') {
                start++;
            }
            int len = 0;
            while (start + len < text.length() && isTokenChar(text.charAt(start + len))) {
                len++;
            }
            if (len >= minTailLen) {
                return true;
            }
            idx = start;
        }
        return false;
    }

    private static boolean isTokenChar(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '.';
    }

    private static boolean isBase64UrlChar(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                || (c >= '0' && c <= '9') || c == '_' || c == '-';
    }

    /** Linear-time O(N) 3-segment JWT detector (eyJ... . eyJ... . sig). */
    private static boolean containsRawJwtToken(String text) {
        int idx = 0;
        while ((idx = text.indexOf("eyJ", idx)) >= 0) {
            int p = idx;
            int seg1 = 0;
            while (p < text.length() && isBase64UrlChar(text.charAt(p))) {
                p++;
                seg1++;
            }
            if (seg1 >= 10 && p < text.length() && text.charAt(p) == '.') {
                p++;
                int seg2 = 0;
                while (p < text.length() && isBase64UrlChar(text.charAt(p))) {
                    p++;
                    seg2++;
                }
                if (seg2 >= 10 && p < text.length() && text.charAt(p) == '.') {
                    p++;
                    int seg3 = 0;
                    while (p < text.length() && isBase64UrlChar(text.charAt(p))) {
                        p++;
                        seg3++;
                    }
                    if (seg3 >= 8) {
                        return true;
                    }
                }
            }
            idx = Math.max(idx + 3, p);
        }
        return false;
    }

    /**
     * Bounded O(N) payment-card scanner with IIN prefix validation + expiry/CVV isolation:
     * evaluates contiguous digit runs (pure or 4-4-4-4 / 4-6-5 spaced/hyphenated groups)
     * BEFORE trailing expiry ("12/28") or CVV ("123"), and rejects dates/order-IDs.
     */
    private static boolean containsLuhnPaymentCard(String text) {
        int n = text.length();
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                i++;
                continue;
            }
            // Must not be embedded mid-word/alphanumeric token
            if (i > 0 && isTokenChar(text.charAt(i - 1)) && text.charAt(i - 1) != '-') {
                while (i < n && text.charAt(i) >= '0' && text.charAt(i) <= '9') i++;
                continue;
            }
            int[] digits = new int[19];
            int count = 0;
            int j = i;
            int sepCount = 0;
            boolean aborted = false;
            while (j < n && count < 19) {
                int gStart = j;
                while (j < n && text.charAt(j) >= '0' && text.charAt(j) <= '9') {
                    j++;
                }
                int gLen = j - gStart;
                // Stop before a date/expiry group like "12/28"
                if (j < n && text.charAt(j) == '/') {
                    break;
                }
                if (gLen == 0) {
                    break;
                }
                // Check if this first group is pure 13-19 digits
                if (count == 0 && gLen >= 13 && gLen <= 19) {
                    for (int k = 0; k < gLen; k++) {
                        digits[k] = text.charAt(gStart + k) - '0';
                    }
                    if (isValidCardIin(digits, gLen) && passesLuhn(digits, gLen)) {
                        return true;
                    }
                    aborted = true;
                    break;
                }
                // Grouped card formats use 3-6 digit chunks (e.g. 4-4-4-4 or 4-6-5); never accept 2-digit date fields like 05-01
                if (gLen < 3 || gLen > 6 || count + gLen > 19) {
                    break;
                }
                for (int k = 0; k < gLen; k++) {
                    digits[count++] = text.charAt(gStart + k) - '0';
                }
                if (count >= 13 && count <= 19 && isValidCardIin(digits, count) && passesLuhn(digits, count)) {
                    // Check next char isn't immediately another digit making a longer token
                    if (j >= n || text.charAt(j) < '0' || text.charAt(j) > '9') {
                        return true;
                    }
                }
                if (j < n && (text.charAt(j) == ' ' || text.charAt(j) == '-') && sepCount < 4) {
                    sepCount++;
                    j++;
                } else {
                    break;
                }
            }
            i = aborted ? j : Math.max(i + 1, j);
        }
        return false;
    }

    private static boolean isValidCardIin(int[] d, int len) {
        if (len < 13 || len > 19) return false;
        int d0 = d[0];
        int d2 = d[0] * 10 + d[1];
        int d4 = d2 * 100 + d[2] * 10 + d[3];
        if (d0 == 4 && (len == 13 || len == 16 || len == 19)) return true; // Visa
        if (((d2 >= 51 && d2 <= 55) || (d4 >= 2221 && d4 <= 2720)) && len == 16) return true; // Mastercard
        if ((d2 == 34 || d2 == 37) && len == 15) return true; // Amex
        if ((d4 == 6011 || d2 == 65) && (len == 16 || len == 19)) return true; // Discover
        if (d2 == 35 && len == 16) return true; // JCB
        if (d2 == 62 && len >= 16 && len <= 19) return true; // UnionPay
        return false;
    }

    private static boolean passesLuhn(int[] digits, int len) {
        int sum = 0;
        boolean alt = false;
        for (int i = len - 1; i >= 0; i--) {
            int n = digits[i];
            if (alt) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            alt = !alt;
        }
        return sum > 0 && (sum % 10) == 0;
    }

    // ── 6. Comment & Caption Keyword Mute Filter (Linear-Time O(N)) ────────────

    public static void setMutedKeywordsCsv(String csv) {
        synchronized (KEYWORDS_LOCK) {
            MUTED_KEYWORDS.clear();
            if (csv == null || csv.trim().isEmpty()) {
                return;
            }
            String[] parts = csv.split("[,;\n]");
            for (String p : parts) {
                String clean = p.trim().toLowerCase(Locale.ROOT);
                if (clean.length() >= 2 && clean.length() <= 64 && !MUTED_KEYWORDS.contains(clean)) {
                    MUTED_KEYWORDS.add(clean);
                    if (MUTED_KEYWORDS.size() >= MAX_MUTED_KEYWORDS) {
                        break;
                    }
                }
            }
        }
    }

    public static String getMutedKeywordsCsv() {
        synchronized (KEYWORDS_LOCK) {
            if (MUTED_KEYWORDS.isEmpty()) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < MUTED_KEYWORDS.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(MUTED_KEYWORDS.get(i));
            }
            return sb.toString();
        }
    }

    public static boolean shouldMuteTextByRules(String text) {
        if (!isActive("comment_keyword_mute_filter") || text == null || text.isEmpty()) {
            return false;
        }
        String sample = text.length() > 2048 ? text.substring(0, 2048).toLowerCase(Locale.ROOT) : text.toLowerCase(Locale.ROOT);
        synchronized (KEYWORDS_LOCK) {
            for (int i = 0; i < MUTED_KEYWORDS.size(); i++) {
                if (sample.contains(MUTED_KEYWORDS.get(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    // ── 7. High-Contrast Dyslexia & Reader Caption Typography (Reversible) ─────

    public static void applyReadableCaptionMetrics(TextView tv) {
        if (tv == null) {
            return;
        }
        try {
            boolean active = isActive("dyslexia_reader_captions");
            CharSequence cs = tv.getText();
            if (active && cs != null && cs.length() >= 60) {
                if (tv.getTag(TAG_CAP_ORIG_MULT) == null) {
                    tv.setTag(TAG_CAP_ORIG_MULT, tv.getLineSpacingMultiplier());
                    tv.setTag(TAG_CAP_ORIG_ADD, tv.getLineSpacingExtra());
                    if (Build.VERSION.SDK_INT >= 21) {
                        tv.setTag(TAG_CAP_ORIG_LETTER, tv.getLetterSpacing());
                    }
                }
                tv.setLineSpacing(0f, 1.28f);
                if (Build.VERSION.SDK_INT >= 21) {
                    tv.setLetterSpacing(0.03f);
                }
            } else if (tv.getTag(TAG_CAP_ORIG_MULT) instanceof Float) {
                float origMult = (Float) tv.getTag(TAG_CAP_ORIG_MULT);
                float origAdd = tv.getTag(TAG_CAP_ORIG_ADD) instanceof Float ? (Float) tv.getTag(TAG_CAP_ORIG_ADD) : 0f;
                tv.setLineSpacing(origAdd, origMult);
                if (Build.VERSION.SDK_INT >= 21 && tv.getTag(TAG_CAP_ORIG_LETTER) instanceof Float) {
                    tv.setLetterSpacing((Float) tv.getTag(TAG_CAP_ORIG_LETTER));
                }
                tv.setTag(TAG_CAP_ORIG_MULT, null);
                tv.setTag(TAG_CAP_ORIG_ADD, null);
                tv.setTag(TAG_CAP_ORIG_LETTER, null);
            }
        } catch (Throwable ignored) {
        }
    }

    // ── 8. Offline Saved-Collections Markdown Exporter (Escaped & Safe) ────────

    private static String sanitizeOneLine(String raw, int maxLen) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        int lim = Math.min(raw.length(), maxLen);
        StringBuilder sb = new StringBuilder(lim);
        for (int i = 0; i < lim; i++) {
            char c = raw.charAt(i);
            if (c < 0x20 || c == 0x7F || c == '\u2028' || c == '\u2029') {
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    private static String escapeMarkdown(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(raw.length() + 8);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' || c == '[' || c == ']' || c == '(' || c == ')'
                    || c == '*' || c == '_' || c == '`' || c == '<' || c == '>'
                    || c == '!' || c == '#' || c == '|') {
                sb.append('\\');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static String sanitizeExportUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) {
            return "";
        }
        String trimmed = rawUrl.trim();
        if (trimmed.length() > 2048) {
            return "";
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) {
            return "";
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c <= 0x20 || c == 0x7F || c == '(' || c == ')' || c == '<' || c == '>'
                    || c == '\u2028' || c == '\u2029') {
                return "";
            }
        }
        return InstagramWaveTSupersetHelpers.sanitizeIncomingUrlString(trimmed);
    }

    public static boolean recordSavedCollectionItem(String collectionName, String mediaId, String author, String canonicalUrl) {
        if (!isActive("saved_collections_exporter") || mediaId == null || mediaId.trim().isEmpty()) {
            return false;
        }
        String col = sanitizeOneLine(collectionName, 64);
        if (col.isEmpty() || OPAQUE_TOSTRING_RE.matcher(col).matches()) {
            col = "Saved";
        }
        String safeId = sanitizeOneLine(mediaId, 64);
        String safeAuthor = sanitizeOneLine(author, 48);
        if (safeAuthor.isEmpty()) {
            safeAuthor = "saved";
        }
        String safeUrl = sanitizeExportUrl(canonicalUrl);
        String key = col + "::" + safeId;
        synchronized (COLLECTIONS_LOCK) {
            SAVED_COLLECTION_VAULT.put(key, new SavedCollectionRecord(col, safeId, safeAuthor, safeUrl, System.currentTimeMillis()));
        }
        return true;
    }

    public static String exportSavedCollectionsMarkdown() {
        if (!isActive("saved_collections_exporter")) {
            return InstagramI18n.t("# Bộ sưu tập đã lưu\n_(Đang tắt trong X0R Settings)_",
                    "# Saved Collections\n_(Disabled in X0R Settings)_");
        }
        List<SavedCollectionRecord> snapshot;
        synchronized (COLLECTIONS_LOCK) {
            snapshot = new ArrayList<>(SAVED_COLLECTION_VAULT.values());
        }
        if (snapshot.isEmpty()) {
            return InstagramI18n.t("# Bộ sưu tập đã lưu\n_(Chưa có mục nào)_", "# Saved Collections\n_(Empty)_");
        }
        StringBuilder sb = new StringBuilder("# Saved Collections (Instagram X0R)\n\n");
        for (SavedCollectionRecord r : snapshot) {
            String colEsc = escapeMarkdown(sanitizeOneLine(r.collectionName, 64));
            String authEsc = escapeMarkdown(sanitizeOneLine(r.author, 48));
            String target = !r.canonicalUrl.isEmpty() ? r.canonicalUrl : escapeMarkdown(sanitizeOneLine(r.mediaId, 64));
            sb.append("- **[").append(colEsc).append("]** @").append(authEsc)
                    .append(" — ").append(target).append('\n');
        }
        return sb.toString().trim();
    }

    public static void clearSavedCollectionsVault() {
        synchronized (COLLECTIONS_LOCK) {
            SAVED_COLLECTION_VAULT.clear();
        }
    }

    // ── 9. Hardware ColorMatrix Grayscale Bedtime Filter ───────────────────────

    public static void applyBedtimeGrayscaleLayer(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) {
            return;
        }
        boolean wantGrayscale = isActive("grayscale_bedtime_filter");
        if (wantGrayscale) {
            if (Boolean.TRUE.equals(GRAYSCALE_OWNED_WINDOWS.get(activity))
                    && decor.getLayerType() == View.LAYER_TYPE_HARDWARE) {
                return;
            }
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(0f);
            Paint p = new Paint();
            p.setColorFilter(new ColorMatrixColorFilter(cm));
            decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
            GRAYSCALE_OWNED_WINDOWS.put(activity, Boolean.TRUE);
        } else if (Boolean.TRUE.equals(GRAYSCALE_OWNED_WINDOWS.remove(activity))) {
            decor.setLayerType(View.LAYER_TYPE_NONE, null);
        }
    }

    // ── 10. One-Tap Curated X0R Quick-Profile Preset Switcher (Hardened) ───────

    public static String getActiveX0rProfile() {
        return activeX0rProfile;
    }

    private static boolean canMutateProfiles() {
        if (!isActive("quick_profile_presets_engine")) {
            return false;
        }
        if (InstagramSettings.isFocusLockActive()) {
            return false;
        }
        if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
            return false;
        }
        return true;
    }

    public static boolean applyNamedX0rProfile(String profileId) {
        if (!canMutateProfiles() || profileId == null) {
            return false;
        }
        String norm = profileId.trim().toLowerCase(Locale.ROOT);
        if (!"minimalist".equals(norm) && !"ghost_max".equals(norm)
                && !"creator_hd".equals(norm) && !"balanced_x0r".equals(norm)) {
            return false;
        }
        synchronized (PROFILE_LOCK) {
            if (PROFILE_ROLLBACK_SNAPSHOT.isEmpty()) {
                previousX0rProfile = activeX0rProfile;
                for (String id : PROFILE_MANAGED_IDS) {
                    InstagramPatchFeature f = InstagramPatchFeature.byId(id);
                    if (f != null && f.isToggleable()
                            && f != InstagramPatchFeature.APP_BIOMETRIC_LOCK
                            && f != InstagramPatchFeature.ALLOW_SCREENSHOTS) {
                        PROFILE_ROLLBACK_SNAPSHOT.put(id, InstagramSettings.isFeatureEnabled(f));
                    }
                }
            }
            // Restore baseline on managed IDs before applying new profile so prior profile flags don't bleed over
            for (Map.Entry<String, Boolean> base : PROFILE_ROLLBACK_SNAPSHOT.entrySet()) {
                setProfileSafeFeature(base.getKey(), Boolean.TRUE.equals(base.getValue()));
            }
            if ("minimalist".equals(norm)) {
                setProfileSafeFeature("hide_feed_ads", true);
                setProfileSafeFeature("hide_suggested_posts", true);
                setProfileSafeFeature("hide_explore_grid", true);
                setProfileSafeFeature("hide_reels_in_feed", true);
                setProfileSafeFeature("hide_like_buttons", true);
                setProfileSafeFeature("grayscale_bedtime_filter", true);
            } else if ("ghost_max".equals(norm)) {
                setProfileSafeFeature("ghost_stories", true);
                setProfileSafeFeature("ghost_live", true);
                setProfileSafeFeature("ghost_dm_seen", true);
                setProfileSafeFeature("ghost_typing", true);
                setProfileSafeFeature("ghost_online_status", true);
                setProfileSafeFeature("block_screenshot_detection", true);
                setProfileSafeFeature("dm_phishing_link_shield", true);
                setProfileSafeFeature("dm_secret_leak_guard", true);
            } else if ("creator_hd".equals(norm)) {
                setProfileSafeFeature("full_resolution_uploads", true);
                setProfileSafeFeature("upload_video_60fps_bitrate", true);
                setProfileSafeFeature("keep_hdr_uploads", true);
                setProfileSafeFeature("full_res_photo_loader", true);
                setProfileSafeFeature("media_metadata_inspector", true);
                setProfileSafeFeature("saved_collections_exporter", true);
            } else {
                setProfileSafeFeature("hide_feed_ads", true);
                setProfileSafeFeature("hide_reels_stories_ads", true);
                setProfileSafeFeature("hide_meta_ai", true);
                setProfileSafeFeature("block_ai_studio_characters", true);
                setProfileSafeFeature("block_genai_prompts", true);
                setProfileSafeFeature("hide_threads_crossposts", true);
                setProfileSafeFeature("sanitize_share_links", true);
                setProfileSafeFeature("sanitize_incoming_intents", true);
            }
            activeX0rProfile = norm;
            return true;
        }
    }

    public static boolean rollbackNamedX0rProfile() {
        if (!canMutateProfiles()) {
            return false;
        }
        synchronized (PROFILE_LOCK) {
            if (PROFILE_ROLLBACK_SNAPSHOT.isEmpty()) {
                return false;
            }
            for (Map.Entry<String, Boolean> e : PROFILE_ROLLBACK_SNAPSHOT.entrySet()) {
                setProfileSafeFeature(e.getKey(), Boolean.TRUE.equals(e.getValue()));
            }
            PROFILE_ROLLBACK_SNAPSHOT.clear();
            activeX0rProfile = previousX0rProfile != null ? previousX0rProfile : "balanced_x0r";
            return true;
        }
    }

    private static void setProfileSafeFeature(String featureId, boolean enabled) {
        InstagramPatchFeature f = InstagramPatchFeature.byId(featureId);
        if (f == null || !f.isToggleable()) {
            return;
        }
        // Hard security invariant: Quick Profiles NEVER alter App PIN Lock or screenshot security shield
        if (f == InstagramPatchFeature.APP_BIOMETRIC_LOCK || f == InstagramPatchFeature.ALLOW_SCREENSHOTS) {
            return;
        }
        InstagramSettings.setFeatureEnabled(f, enabled);
    }

    public static void inspectAndGuardIntent(Activity activity) {
        if (activity == null) {
            return;
        }
        inspectAndGuardIntent(activity, activity.getIntent());
    }

    public static void inspectAndGuardIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null || !isActive("dm_phishing_link_shield")) {
            return;
        }
        try {
            String warning = null;
            Uri data = intent.getData();
            if (data != null) {
                warning = inspectLinkSafety(data.toString());
            }
            if (warning == null) {
                String extraText = intent.getStringExtra(Intent.EXTRA_TEXT);
                if (extraText != null && !extraText.isEmpty()) {
                    String bounded = extraText.length() > 4096 ? extraText.substring(0, 4096) : extraText;
                    Matcher m = EXTRACT_URL_RE.matcher(bounded);
                    while (m.find() && warning == null) {
                        warning = inspectLinkSafety(m.group());
                    }
                }
            }
            if (warning != null) {
                InstagramLogger.info("Phishing/Lookalike shield flagged incoming URL: " + warning);
                final Context appCtx = activity.getApplicationContext();
                final String msg = InstagramI18n.t("Cảnh báo liên kết đáng ngờ: ", "Suspicious link warning: ") + warning;
                if (appCtx != null) {
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        try {
                            android.widget.Toast.makeText(appCtx, msg, android.widget.Toast.LENGTH_LONG).show();
                        } catch (Throwable ignored) {
                        }
                    });
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static String extractCollectionDisplayName(Object collection) {
        if (collection == null) {
            return "Saved";
        }
        try {
            for (Field f : collection.getClass().getDeclaredFields()) {
                if (f.getType() == String.class) {
                    f.setAccessible(true);
                    Object v = f.get(collection);
                    if (v instanceof String) {
                        String s = sanitizeOneLine((String) v, 64);
                        if (!s.isEmpty() && !s.startsWith("http") && !s.matches("\\d{10,}")
                                && !OPAQUE_TOSTRING_RE.matcher(s).matches()) {
                            return s;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        String raw = sanitizeOneLine(collection.toString(), 64);
        if (!raw.isEmpty() && !OPAQUE_TOSTRING_RE.matcher(raw).matches()) {
            return raw;
        }
        return "Saved";
    }

    public static void onSavedCollectionAddMedia(Object collection, Object media) {
        if (!isActive("saved_collections_exporter") || collection == null || media == null) {
            return;
        }
        try {
            String colName = extractCollectionDisplayName(collection);
            String author = "saved";
            String url = "";
            try {
                String handle = InstagramMediaAndCreationHelpers.extractAuthorHandle(media);
                if (handle != null && !handle.isEmpty()) {
                    author = handle;
                }
                String bestUrl = InstagramMediaAndCreationHelpers.extractCdnMediaUrl(media);
                if (bestUrl != null && !bestUrl.isEmpty()) {
                    url = bestUrl;
                }
            } catch (Throwable ignored) {
            }
            Long takenAt = InstagramWaveOPlaybackStoriesHelpers.mediaTakenAt(media);
            String stableSeed = (!url.isEmpty() ? url : author) + ":" + (takenAt != null ? takenAt : 0L);
            String stableId = "col_" + Integer.toHexString(stableSeed.hashCode());
            recordSavedCollectionItem(colName, stableId, author, url);
        } catch (Throwable ignored) {
        }
    }

    // ── Lifecycle Coordinator Entry ────────────────────────────────────────────

    public static void onActivityResumed(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        applyBedtimeGrayscaleLayer(activity);
        // Track Reels dwell time for Smart Daily Reels Time Budget
        flushReelsSessionClockIfRunning();
        if (isActive("daily_reels_time_budget") && InstagramWaveOSystemInnovationsHelpers.isReelsScreenActive(activity)) {
            reelsForegroundStartMs = System.currentTimeMillis();
        }
        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        final boolean wantCaptions = isActive("dyslexia_reader_captions");
        final boolean wasDirty = Boolean.TRUE.equals(decor.getTag(TAG_CAPTION_DIRTY));
        if (!wantCaptions && !wasDirty) {
            return;
        }
        decor.setTag(TAG_CAPTION_DIRTY, wantCaptions ? Boolean.TRUE : null);
        decor.post(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                walkCaptionReader(activity, (ViewGroup) decor, 0);
            }
        });
    }

    public static void onActivityPaused(final Activity activity) {
        flushReelsSessionClockIfRunning();
    }

    private static String cachedEntryName(Activity act, int id) {
        if (id == View.NO_ID || id <= 0) {
            return "";
        }
        String cached = ENTRY_NAME_CACHE.get(id);
        if (cached != null) {
            return cached;
        }
        String resolved = "";
        try {
            String n = act.getResources().getResourceEntryName(id);
            if (n != null) {
                resolved = n.toLowerCase(Locale.ROOT);
            }
        } catch (Throwable ignored) {
        }
        if (ENTRY_NAME_CACHE.size() < MAX_ENTRY_NAME_CACHE) {
            ENTRY_NAME_CACHE.put(id, resolved);
        }
        return resolved;
    }

    private static void walkCaptionReader(Activity act, ViewGroup root, int depth) {
        if (root == null || depth > MAX_CAPTION_WALK_DEPTH) {
            return;
        }
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                String entry = cachedEntryName(act, child.getId());
                if (entry.contains("caption") || entry.contains("comment") || child.getTag(TAG_CAP_ORIG_MULT) != null) {
                    applyReadableCaptionMetrics((TextView) child);
                }
            } else if (child instanceof ViewGroup) {
                walkCaptionReader(act, (ViewGroup) child, depth + 1);
            }
        }
    }
}
