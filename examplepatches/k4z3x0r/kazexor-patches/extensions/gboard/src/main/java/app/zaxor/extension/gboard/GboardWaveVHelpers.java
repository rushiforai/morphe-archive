// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardWaveVHelpers.java
// Java / Android API 26+ / 10 Wave V Non-Root UX, Privacy Hygiene, Accessibility & Cache Guard Engines for Gboard X0R

package app.zaxor.extension.gboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.File;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class GboardWaveVHelpers {

    private static final String PREFS_NAME = "zaxor_gboard_wavev";
    private static final String KEY_COMPACT_STRIP_DP = "gb_wavev_compact_strip_dp";
    private static final String KEY_SENSITIVE_TTL_SEC = "gb_wavev_sensitive_ttl_sec";
    private static final String KEY_HAPTIC_CAP_MS = "gb_wavev_haptic_cap_ms";
    private static final String KEY_LANDSCAPE_SPLIT = "gb_wavev_landscape_split";
    private static final String KEY_SHORTCUTS_JSON = "gb_wavev_shortcuts_json";
    private static final String KEY_CACHE_CAP_MB = "gb_wavev_gif_cache_cap_mb";

    private static final int DEFAULT_COMPACT_STRIP_DP = 34;
    private static final int DEFAULT_SENSITIVE_TTL_SEC = 60;
    private static final int DEFAULT_HAPTIC_CAP_MS = 12;
    private static final int DEFAULT_CACHE_CAP_MB = 32;
    private static final int MAX_SHORTCUTS = 200;
    private static final int MAX_JSON_BYTES = 64 * 1024;
    private static final double WCAG_AA_RATIO = 4.5;

    private static final int DARK_KEY_BG_RGB = 0x181A1F;
    private static final int LIGHT_KEY_BG_RGB = 0xFFFFFF;
    private static final int DARK_HINT_HIGH_CONTRAST = 0xFFF5F7FA;
    private static final int LIGHT_HINT_HIGH_CONTRAST = 0xFF14181F;

    private static final Pattern OTP_RE = Pattern.compile("(?i)(?:otp|code|pin|verification|mã|xác\\s*minh)\\D{0,12}\\b\\d{4,8}\\b|\\b\\d{6}\\b");
    private static final Pattern TOKEN_RE = Pattern.compile("(?:eyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}|sk-[A-Za-z0-9]{16,}|ghp_[A-Za-z0-9]{20,}|AIza[0-9A-Za-z_-]{30,})");
    private static final Pattern CARD_CANDIDATE_RE = Pattern.compile("(?:\\d[ -]?){13,19}");

    private static final AtomicBoolean CACHE_TRIM_RUNNING = new AtomicBoolean(false);
    private static final AtomicBoolean CLIP_LISTENER_REGISTERED = new AtomicBoolean(false);

    private static volatile SharedPreferences prefs;
    private static volatile long lastSensitiveClipTimeMs = 0L;
    private static volatile int lastSensitiveClipHash = 0;

    private static final class Api28 {
        static void clearPrimaryClip(ClipboardManager cm) {
            cm.clearPrimaryClip();
        }
    }

    private GboardWaveVHelpers() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        if (prefs == null) {
            synchronized (GboardWaveVHelpers.class) {
                if (prefs == null) {
                    prefs = target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
    }

    static void initForTests(SharedPreferences testPrefs) {
        prefs = testPrefs;
    }

    static void clearForTests() {
        prefs = null;
        lastSensitiveClipTimeMs = 0L;
        lastSensitiveClipHash = 0;
        CACHE_TRIM_RUNNING.set(false);
        CLIP_LISTENER_REGISTERED.set(false);
    }

    public static void onApplicationCreate(Context app) {
        if (app == null) return;
        init(app);
        registerLiveClipboardAutoExpireListener(app);
        if (isGifStickerCacheCapActive()) {
            scheduleBackgroundGifStickerCacheTrim(app);
        }
    }

    public static boolean registerLiveClipboardAutoExpireListener(Context ctx) {
        if (ctx == null) return false;
        if (!CLIP_LISTENER_REGISTERED.compareAndSet(false, true)) return false;
        try {
            final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            final ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) {
                CLIP_LISTENER_REGISTERED.set(false);
                return false;
            }
            cm.addPrimaryClipChangedListener(() -> {
                try {
                    if (!isSensitiveClipboardAutoExpireActive()) {
                        lastSensitiveClipHash = 0;
                        lastSensitiveClipTimeMs = 0L;
                        return;
                    }
                    String text = readPrimaryClipPlainText(appCtx, cm);
                    scheduleSensitiveClipboardAutoExpire(appCtx, text);
                } catch (Throwable ignored) {
                }
            });
            return true;
        } catch (Throwable ignored) {
            CLIP_LISTENER_REGISTERED.set(false);
            return false;
        }
    }

    public static boolean scheduleBackgroundGifStickerCacheTrim(Context ctx) {
        if (ctx == null || !isGifStickerCacheCapActive()) return false;
        if (!CACHE_TRIM_RUNNING.compareAndSet(false, true)) return false;
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        try {
            Thread worker = new Thread(() -> {
                try {
                    File cacheDir = appCtx.getCacheDir();
                    if (cacheDir != null && isGifStickerCacheCapActive()) {
                        enforceGifStickerCacheCap(cacheDir);
                    }
                } catch (Throwable ignored) {
                } finally {
                    CACHE_TRIM_RUNNING.set(false);
                }
            }, "GboardX0R-CacheCap");
            worker.setDaemon(true);
            worker.start();
            return true;
        } catch (Throwable ignored) {
            CACHE_TRIM_RUNNING.set(false);
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // 1. DISABLE_AI_PROOFREAD_NAGS
    // -------------------------------------------------------------------------

    public static boolean isDisableAiProofreadNagsActive() {
        boolean on = GboardSettings.isFeatureActive(GboardPatchFeature.DISABLE_AI_PROOFREAD_NAGS);
        if (on) GboardHooks.recordHit(GboardPatchFeature.DISABLE_AI_PROOFREAD_NAGS.featureId);
        return on;
    }

    public static boolean shouldSuppressProofreadNag(String label) {
        if (label == null || !GboardSettings.isFeatureActive(GboardPatchFeature.DISABLE_AI_PROOFREAD_NAGS)) {
            return false;
        }
        String low = label.trim().toLowerCase(Locale.ROOT);
        boolean match = low.contains("proofread")
                || low.contains("magic rewrite")
                || low.contains("writing tools")
                || low.contains("fix grammar with ai");
        if (match) GboardHooks.recordHit(GboardPatchFeature.DISABLE_AI_PROOFREAD_NAGS.featureId);
        return match;
    }

    // -------------------------------------------------------------------------
    // 2. COMPACT_SUGGESTION_STRIP
    // -------------------------------------------------------------------------

    public static boolean isCompactSuggestionStripActive() {
        return GboardSettings.isFeatureActive(GboardPatchFeature.COMPACT_SUGGESTION_STRIP);
    }

    public static int getCompactStripHeightDp() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_COMPACT_STRIP_DP, DEFAULT_COMPACT_STRIP_DP) : DEFAULT_COMPACT_STRIP_DP;
        return Math.max(28, Math.min(44, raw));
    }

    public static void setCompactStripHeightDp(int dp) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_COMPACT_STRIP_DP, Math.max(28, Math.min(44, dp))).commit();
        }
    }

    public static int resolveSuggestionStripHeightDp(int stockHeightDp) {
        if (!isCompactSuggestionStripActive()) {
            return stockHeightDp;
        }
        GboardHooks.recordHit(GboardPatchFeature.COMPACT_SUGGESTION_STRIP.featureId);
        return Math.min(stockHeightDp, getCompactStripHeightDp());
    }

    public static float getSuggestionStripScale() {
        if (!isCompactSuggestionStripActive()) return 1.0f;
        return Math.max(0.70f, Math.min(1.0f, getCompactStripHeightDp() / 42.0f));
    }

    // -------------------------------------------------------------------------
    // 3. HIGH_CONTRAST_LONGPRESS_HINTS (WCAG AA >= 4.5:1)
    // -------------------------------------------------------------------------

    public static boolean isHighContrastLongPressHintsActive() {
        return GboardSettings.isFeatureActive(GboardPatchFeature.HIGH_CONTRAST_LONGPRESS_HINTS);
    }

    public static double computeContrastRatio(int fgRgb, int bgRgb) {
        double l1 = relativeLuminance(fgRgb);
        double l2 = relativeLuminance(bgRgb);
        return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
    }

    private static double relativeLuminance(int argb) {
        double r = lin(((argb >> 16) & 0xFF) / 255.0);
        double g = lin(((argb >> 8) & 0xFF) / 255.0);
        double b = lin((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double lin(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static int resolveLongPressHintColor(int stockColor, boolean isDarkTheme) {
        if (!isHighContrastLongPressHintsActive()) {
            return stockColor;
        }
        int bg = isDarkTheme ? DARK_KEY_BG_RGB : LIGHT_KEY_BG_RGB;
        if (computeContrastRatio(stockColor, bg) >= WCAG_AA_RATIO) {
            return stockColor;
        }
        GboardHooks.recordHit(GboardPatchFeature.HIGH_CONTRAST_LONGPRESS_HINTS.featureId);
        return isDarkTheme ? DARK_HINT_HIGH_CONTRAST : LIGHT_HINT_HIGH_CONTRAST;
    }

    public static float resolveLongPressHintAlpha(float stockAlpha) {
        if (!isHighContrastLongPressHintsActive()) {
            return stockAlpha;
        }
        if (stockAlpha < 0.88f) {
            GboardHooks.recordHit(GboardPatchFeature.HIGH_CONTRAST_LONGPRESS_HINTS.featureId);
            return 0.92f;
        }
        return stockAlpha;
    }

    // -------------------------------------------------------------------------
    // 4. SENSITIVE_CLIPBOARD_AUTO_EXPIRE (60s guard)
    // -------------------------------------------------------------------------

    public static boolean isSensitiveClipboardAutoExpireActive() {
        return GboardSettings.isFeatureActive(GboardPatchFeature.SENSITIVE_CLIPBOARD_AUTO_EXPIRE);
    }

    public static int getSensitiveClipboardTtlSeconds() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_SENSITIVE_TTL_SEC, DEFAULT_SENSITIVE_TTL_SEC) : DEFAULT_SENSITIVE_TTL_SEC;
        return Math.max(15, Math.min(300, raw));
    }

    public static void setSensitiveClipboardTtlSeconds(int seconds) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_SENSITIVE_TTL_SEC, Math.max(15, Math.min(300, seconds))).commit();
        }
    }

    public static boolean looksLikeSensitiveText(String text) {
        if (text == null) return false;
        String trimmed = text.trim();
        if (trimmed.isEmpty() || trimmed.length() > 2048) return false;
        if (TOKEN_RE.matcher(trimmed).find()) return true;
        if (OTP_RE.matcher(trimmed).find()) return true;
        if (CARD_CANDIDATE_RE.matcher(trimmed).find() && passesLuhnDigits(trimmed)) return true;
        return false;
    }

    private static boolean passesLuhnDigits(String input) {
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') digits.append(c);
        }
        if (digits.length() < 13 || digits.length() > 19) return false;
        int sum = 0;
        boolean dbl = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int n = digits.charAt(i) - '0';
            if (dbl) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            dbl = !dbl;
        }
        return (sum % 10) == 0;
    }

    public static boolean isSensitiveClipExpired(long copiedAtMs, long nowMs) {
        if (!isSensitiveClipboardAutoExpireActive()) {
            return false;
        }
        long ttlMs = getSensitiveClipboardTtlSeconds() * 1000L;
        boolean expired = copiedAtMs > 0L && nowMs >= copiedAtMs + ttlMs;
        if (expired) GboardHooks.recordHit(GboardPatchFeature.SENSITIVE_CLIPBOARD_AUTO_EXPIRE.featureId);
        return expired;
    }

    public static boolean onClipboardTextObserved(String text, long nowMs) {
        if (!isSensitiveClipboardAutoExpireActive() || text == null || !looksLikeSensitiveText(text)) {
            lastSensitiveClipHash = 0;
            lastSensitiveClipTimeMs = 0L;
            return false;
        }
        lastSensitiveClipHash = text.hashCode();
        lastSensitiveClipTimeMs = nowMs;
        return true;
    }

    public static boolean shouldClearPrimaryClipNow(int expectedHash, long expectedCopiedAtMs, String currentPrimaryClipText) {
        if (!isSensitiveClipboardAutoExpireActive()) return false;
        if (expectedHash == 0 || lastSensitiveClipHash != expectedHash || lastSensitiveClipTimeMs != expectedCopiedAtMs) {
            return false;
        }
        return currentPrimaryClipText != null && currentPrimaryClipText.hashCode() == expectedHash;
    }

    static int getLastSensitiveClipHashForTests() {
        return lastSensitiveClipHash;
    }

    static long getLastSensitiveClipTimeMsForTests() {
        return lastSensitiveClipTimeMs;
    }

    private static String readPrimaryClipPlainText(Context ctx, ClipboardManager cm) {
        if (cm == null || !cm.hasPrimaryClip()) return null;
        ClipData clip = cm.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) return null;
        ClipData.Item item = clip.getItemAt(0);
        if (item == null) return null;
        CharSequence cs = item.getText();
        if (cs == null && ctx != null) {
            cs = item.coerceToText(ctx);
        }
        return cs != null ? cs.toString() : null;
    }

    public static void scheduleSensitiveClipboardAutoExpire(Context ctx, String text) {
        if (!isSensitiveClipboardAutoExpireActive()) {
            lastSensitiveClipHash = 0;
            lastSensitiveClipTimeMs = 0L;
            return;
        }
        if (text == null || !looksLikeSensitiveText(text)) {
            lastSensitiveClipHash = 0;
            lastSensitiveClipTimeMs = 0L;
            return;
        }
        final int expectedHash = text.hashCode();
        final long copiedAt = System.currentTimeMillis();
        lastSensitiveClipTimeMs = copiedAt;
        lastSensitiveClipHash = expectedHash;
        GboardHooks.recordHit(GboardPatchFeature.SENSITIVE_CLIPBOARD_AUTO_EXPIRE.featureId);
        if (ctx == null) return;
        try {
            final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            long delayMs = getSensitiveClipboardTtlSeconds() * 1000L;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (!isSensitiveClipboardAutoExpireActive()) return;
                if (lastSensitiveClipHash != expectedHash || lastSensitiveClipTimeMs != copiedAt) return;
                try {
                    ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm == null) return;
                    String currentText = readPrimaryClipPlainText(appCtx, cm);
                    if (!shouldClearPrimaryClipNow(expectedHash, copiedAt, currentText)) {
                        return;
                    }
                    if (Build.VERSION.SDK_INT >= 28) {
                        Api28.clearPrimaryClip(cm);
                    } else {
                        cm.setPrimaryClip(ClipData.newPlainText("", ""));
                    }
                    lastSensitiveClipHash = 0;
                    lastSensitiveClipTimeMs = 0L;
                } catch (Throwable ignored) {
                }
            }, delayMs);
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // 5. HIDE_STICKER_EMOJI_PROMOS
    // -------------------------------------------------------------------------

    public static boolean isHideStickerEmojiPromosActive() {
        boolean on = GboardSettings.isFeatureActive(GboardPatchFeature.HIDE_STICKER_EMOJI_PROMOS);
        if (on) GboardHooks.recordHit(GboardPatchFeature.HIDE_STICKER_EMOJI_PROMOS.featureId);
        return on;
    }

    public static boolean isStickerEmojiPromoBadge(String textOrTag) {
        if (textOrTag == null || !GboardSettings.isFeatureActive(GboardPatchFeature.HIDE_STICKER_EMOJI_PROMOS)) {
            return false;
        }
        String low = textOrTag.trim().toLowerCase(Locale.ROOT);
        boolean match = low.contains("emoji_kitchen_promo")
                || low.contains("sticker_promo")
                || low.contains("bitmoji_promo")
                || low.contains("try sticker")
                || low.contains("new stickers");
        if (match) GboardHooks.recordHit(GboardPatchFeature.HIDE_STICKER_EMOJI_PROMOS.featureId);
        return match;
    }

    // -------------------------------------------------------------------------
    // 6. CUSTOM_HAPTIC_DURATION_CAP
    // -------------------------------------------------------------------------

    public static boolean isCustomHapticDurationCapActive() {
        return GboardSettings.isFeatureActive(GboardPatchFeature.CUSTOM_HAPTIC_DURATION_CAP);
    }

    public static int getHapticDurationCapMs() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_HAPTIC_CAP_MS, DEFAULT_HAPTIC_CAP_MS) : DEFAULT_HAPTIC_CAP_MS;
        return Math.max(1, Math.min(40, raw));
    }

    public static void setHapticDurationCapMs(int ms) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_HAPTIC_CAP_MS, Math.max(1, Math.min(40, ms))).commit();
        }
    }

    public static int clampHapticDurationMs(int requestedMs) {
        if (!isCustomHapticDurationCapActive() || requestedMs <= 0) {
            return requestedMs;
        }
        int cap = getHapticDurationCapMs();
        if (requestedMs > cap) {
            GboardHooks.recordHit(GboardPatchFeature.CUSTOM_HAPTIC_DURATION_CAP.featureId);
            return cap;
        }
        return requestedMs;
    }

    public static long clampHapticDurationLong(long requestedMs) {
        if (!isCustomHapticDurationCapActive() || requestedMs <= 0L) {
            return requestedMs;
        }
        long cap = getHapticDurationCapMs();
        if (requestedMs > cap) {
            GboardHooks.recordHit(GboardPatchFeature.CUSTOM_HAPTIC_DURATION_CAP.featureId);
            return cap;
        }
        return requestedMs;
    }

    // -------------------------------------------------------------------------
    // 7. BLOCK_VOICE_FEEDBACK_TELEMETRY
    // -------------------------------------------------------------------------

    public static boolean isBlockVoiceFeedbackTelemetryActive() {
        boolean on = GboardSettings.isFeatureActive(GboardPatchFeature.BLOCK_VOICE_FEEDBACK_TELEMETRY);
        if (on) GboardHooks.recordHit(GboardPatchFeature.BLOCK_VOICE_FEEDBACK_TELEMETRY.featureId);
        return on;
    }

    public static boolean shouldBlockVoiceFeedbackEvent(String eventName) {
        if (eventName == null || !GboardSettings.isFeatureActive(GboardPatchFeature.BLOCK_VOICE_FEEDBACK_TELEMETRY)) {
            return false;
        }
        String low = eventName.trim().toLowerCase(Locale.ROOT);
        boolean block = low.contains("voice_feedback")
                || low.contains("voice_donation")
                || low.contains("dictation_survey")
                || low.contains("speech_hats");
        if (block) GboardHooks.recordHit(GboardPatchFeature.BLOCK_VOICE_FEEDBACK_TELEMETRY.featureId);
        return block;
    }

    // -------------------------------------------------------------------------
    // 8. LANDSCAPE_SPLIT_PREF_GUARD
    // -------------------------------------------------------------------------

    public static boolean isLandscapeSplitPrefGuardActive() {
        return GboardSettings.isFeatureActive(GboardPatchFeature.LANDSCAPE_SPLIT_PREF_GUARD);
    }

    public static boolean isPreferredLandscapeSplitMode() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_LANDSCAPE_SPLIT, true);
    }

    public static void setPreferredLandscapeSplitMode(boolean split) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(KEY_LANDSCAPE_SPLIT, split).commit();
        }
    }

    public static boolean resolveLandscapeSplitState(boolean isLandscape, boolean stockSplit) {
        if (!isLandscape || !isLandscapeSplitPrefGuardActive()) {
            return stockSplit;
        }
        GboardHooks.recordHit(GboardPatchFeature.LANDSCAPE_SPLIT_PREF_GUARD.featureId);
        return isPreferredLandscapeSplitMode();
    }

    // -------------------------------------------------------------------------
    // 9. LOCAL_SHORTCUT_BACKUP_JSON
    // -------------------------------------------------------------------------

    public static boolean isLocalShortcutBackupActive() {
        return GboardSettings.isFeatureActive(GboardPatchFeature.LOCAL_SHORTCUT_BACKUP_JSON);
    }

    public static Map<String, String> getPersonalShortcuts() {
        Map<String, String> out = new LinkedHashMap<>();
        SharedPreferences p = prefs;
        if (p == null) return out;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_SHORTCUTS_JSON, "{}"));
            Iterator<String> it = obj.keys();
            while (it.hasNext() && out.size() < MAX_SHORTCUTS) {
                String k = it.next();
                String v = obj.optString(k, "").trim();
                if (k != null && !k.trim().isEmpty() && !v.isEmpty()) {
                    out.put(k.trim(), v);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean addPersonalShortcut(String shortcut, String phrase) {
        SharedPreferences p = prefs;
        if (p == null || shortcut == null || phrase == null) return false;
        String k = shortcut.trim();
        String v = phrase.trim();
        if (k.isEmpty() || k.length() > 32 || v.isEmpty() || v.length() > 600) return false;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_SHORTCUTS_JSON, "{}"));
            if (!obj.has(k) && obj.length() >= MAX_SHORTCUTS) return false;
            obj.put(k, v);
            return p.edit().putString(KEY_SHORTCUTS_JSON, obj.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static boolean removePersonalShortcut(String shortcut) {
        SharedPreferences p = prefs;
        if (p == null || shortcut == null) return false;
        String k = shortcut.trim();
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_SHORTCUTS_JSON, "{}"));
            if (!obj.has(k)) return false;
            obj.remove(k);
            return p.edit().putString(KEY_SHORTCUTS_JSON, obj.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    public static String resolvePersonalShortcut(String token) {
        if (token == null || !isLocalShortcutBackupActive()) return null;
        String resolved = getPersonalShortcuts().get(token.trim());
        if (resolved != null) {
            GboardHooks.recordHit(GboardPatchFeature.LOCAL_SHORTCUT_BACKUP_JSON.featureId);
        }
        return resolved;
    }

    public static String exportShortcutsJson() {
        if (!isLocalShortcutBackupActive()) return "{}";
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-gboard-shortcuts-v1");
            JSONObject map = new JSONObject();
            for (Map.Entry<String, String> e : getPersonalShortcuts().entrySet()) {
                map.put(e.getKey(), e.getValue());
            }
            root.put("shortcuts", map);
            GboardHooks.recordHit(GboardPatchFeature.LOCAL_SHORTCUT_BACKUP_JSON.featureId);
            return root.toString(2);
        } catch (Throwable e) {
            return "{}";
        }
    }

    public static boolean importShortcutsJson(String json) {
        if (!isLocalShortcutBackupActive() || json == null || json.length() > MAX_JSON_BYTES || json.trim().isEmpty()) {
            return false;
        }
        SharedPreferences p = prefs;
        if (p == null) return false;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-gboard-shortcuts-v1".equals(root.optString("schema"))) return false;
            JSONObject map = root.optJSONObject("shortcuts");
            if (map == null) return false;
            JSONObject clean = new JSONObject();
            Iterator<String> it = map.keys();
            int count = 0;
            while (it.hasNext() && count < MAX_SHORTCUTS) {
                String k = it.next();
                String v = map.optString(k, "").trim();
                if (k != null && !k.trim().isEmpty() && k.trim().length() <= 32 && !v.isEmpty() && v.length() <= 600) {
                    clean.put(k.trim(), v);
                    count++;
                }
            }
            GboardHooks.recordHit(GboardPatchFeature.LOCAL_SHORTCUT_BACKUP_JSON.featureId);
            return p.edit().putString(KEY_SHORTCUTS_JSON, clean.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // 10. GIF_STICKER_CACHE_CAP (Symlink-safe oldest-first cache limiter)
    // -------------------------------------------------------------------------

    public static boolean isGifStickerCacheCapActive() {
        return GboardSettings.isFeatureActive(GboardPatchFeature.GIF_STICKER_CACHE_CAP);
    }

    public static int getGifStickerCacheCapMb() {
        SharedPreferences p = prefs;
        int raw = p != null ? p.getInt(KEY_CACHE_CAP_MB, DEFAULT_CACHE_CAP_MB) : DEFAULT_CACHE_CAP_MB;
        return Math.max(8, Math.min(256, raw));
    }

    public static void setGifStickerCacheCapMb(int mb) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putInt(KEY_CACHE_CAP_MB, Math.max(8, Math.min(256, mb))).commit();
        }
    }

    public static long computeBytesToEvict(long currentBytes) {
        if (!isGifStickerCacheCapActive() || currentBytes <= 0L) {
            return 0L;
        }
        long capBytes = getGifStickerCacheCapMb() * 1024L * 1024L;
        return currentBytes > capBytes ? (currentBytes - capBytes) : 0L;
    }

    private static final class CacheEntry {
        final Path path;
        final long size;
        final long mtime;

        CacheEntry(Path path, long size, long mtime) {
            this.path = path;
            this.size = size;
            this.mtime = mtime;
        }
    }

    public static long enforceGifStickerCacheCap(File cacheRoot) {
        if (cacheRoot == null || !isGifStickerCacheCapActive()) return 0L;
        long capBytes = getGifStickerCacheCapMb() * 1024L * 1024L;
        return enforceCacheCapBytes(cacheRoot, capBytes);
    }

    static long enforceCacheCapBytes(File cacheRoot, long capBytes) {
        if (cacheRoot == null || !isGifStickerCacheCapActive() || capBytes < 0L) return 0L;
        try {
            Path rootPath = cacheRoot.toPath();
            if (!Files.exists(rootPath, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(rootPath)) return 0L;
            Path canonRoot = rootPath.toRealPath();
            List<CacheEntry> entries = new ArrayList<>();
            long total = collectCacheEntries(canonRoot, canonRoot, entries, 0);
            if (total <= capBytes) return 0L;
            Collections.sort(entries, new Comparator<CacheEntry>() {
                @Override
                public int compare(CacheEntry a, CacheEntry b) {
                    return Long.compare(a.mtime, b.mtime);
                }
            });
            long freed = 0L;
            long remaining = total;
            for (CacheEntry e : entries) {
                if (remaining <= capBytes) break;
                try {
                    if (Files.deleteIfExists(e.path)) {
                        freed += e.size;
                        remaining -= e.size;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (freed > 0L) {
                GboardHooks.recordHit(GboardPatchFeature.GIF_STICKER_CACHE_CAP.featureId);
            }
            return freed;
        } catch (Throwable e) {
            return 0L;
        }
    }

    private static long collectCacheEntries(Path canonRoot, Path dir, List<CacheEntry> out, int depth) {
        if (dir == null || depth > 6) return 0L;
        long sum = 0L;
        try {
            if (Files.isSymbolicLink(dir) || !dir.toRealPath().startsWith(canonRoot)) return 0L;
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
                for (Path child : ds) {
                    try {
                        BasicFileAttributes a = Files.readAttributes(child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                        if (a.isSymbolicLink() || !child.toRealPath(LinkOption.NOFOLLOW_LINKS).startsWith(canonRoot)) continue;
                        if (a.isDirectory()) {
                            String name = child.getFileName() != null ? child.getFileName().toString().toLowerCase(Locale.ROOT) : "";
                            if (depth > 0 || name.contains("gif") || name.contains("sticker") || name.contains("tenor") || name.contains("image_manager")) {
                                sum += collectCacheEntries(canonRoot, child, out, depth + 1);
                            }
                        } else if (a.isRegularFile() && depth > 0) {
                            long sz = a.size();
                            out.add(new CacheEntry(child, sz, a.lastModifiedTime().toMillis()));
                            sum += sz;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return sum;
    }
}
