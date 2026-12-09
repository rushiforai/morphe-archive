// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookWaveOInnovationsHooks.java
// Java / Android API 26+ / 12 Original KazeXor Facebook Innovations (100% Local, Policy-Clean, API-26 Pure)

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.media.ExifInterface;
import android.media.audiofx.LoudnessEnhancer;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class FacebookWaveOInnovationsHooks {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService BG_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "FacebookX0R-Innov");
        t.setDaemon(true);
        return t;
    });

    // Doomscroll Guard counters
    private static final AtomicLong FOREGROUND_ACC_MS = new AtomicLong(0L);
    private static final AtomicLong RESUMED_AT_MS = new AtomicLong(0L);
    private static final AtomicInteger REELS_VIEWED_TODAY = new AtomicInteger(0);
    private static volatile java.lang.ref.WeakReference<Activity> activeResumedActivityRef = new java.lang.ref.WeakReference<>(null);
    private static volatile int lastCountDayOfYear = -1;
    private static volatile long lastDoomscrollPromptMs = 0L;

    // Audio Tools state
    private static final Object AUDIO_LOCK = new Object();
    private static volatile LoudnessEnhancer activeLoudnessEnhancer;
    private static volatile int activeAudioSessionId = -1;
    private static volatile long sleepTimerDeadlineMs = 0L;

    // Smart Cache Trimmer cooldown
    private static final AtomicLong LAST_CACHE_TRIM_MS = new AtomicLong(0L);
    private static final long CACHE_TRIM_COOLDOWN_MS = 15L * 60L * 1000L;

    // EXIF tags cleared before upload
    private static final String[] EXIF_TAGS_TO_STRIP = {
            ExifInterface.TAG_GPS_LATITUDE,
            ExifInterface.TAG_GPS_LATITUDE_REF,
            ExifInterface.TAG_GPS_LONGITUDE,
            ExifInterface.TAG_GPS_LONGITUDE_REF,
            ExifInterface.TAG_GPS_ALTITUDE,
            ExifInterface.TAG_GPS_ALTITUDE_REF,
            ExifInterface.TAG_GPS_TIMESTAMP,
            ExifInterface.TAG_GPS_DATESTAMP,
            ExifInterface.TAG_GPS_PROCESSING_METHOD,
            ExifInterface.TAG_MAKE,
            ExifInterface.TAG_MODEL,
            ExifInterface.TAG_DATETIME,
            ExifInterface.TAG_DATETIME_DIGITIZED,
            ExifInterface.TAG_SUBSEC_TIME,
            ExifInterface.TAG_SOFTWARE,
            ExifInterface.TAG_USER_COMMENT
    };

    private FacebookWaveOInnovationsHooks() {}

    // ==================== 1. Focus Reading Mode & Grayscale ====================

    public static void applyFocusModeToActivity(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            boolean active = isWaveOActive("fb_focus_reading_mode");
            if (active) {
                ColorMatrix cm = new ColorMatrix();
                cm.setSaturation(0.0f);
                Paint paint = new Paint();
                paint.setColorFilter(new ColorMatrixColorFilter(cm));
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, paint);
                FacebookLogger.recordHit("focus_grayscale_applied");
            } else if (decor.getLayerType() == View.LAYER_TYPE_HARDWARE) {
                decor.setLayerType(View.LAYER_TYPE_NONE, null);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isFocusQuietFeedActive() {
        return isWaveOActive("fb_focus_reading_mode");
    }

    // ==================== 2. Offline Private Bookmark Vault ====================

    public static void saveStoryToPrivateVault(Context ctx, Object storyObj) {
        if (ctx == null) return;
        String text = storyObj == null ? "Saved Post" : String.valueOf(storyObj);
        String snippet = text.length() > 180 ? text.substring(0, 180) + "..." : text;
        String url = extractFirstUrl(text);
        saveVaultEntry(snippet, "Facebook", url != null ? url : "", "default");
        FacebookLogger.recordHit("private_vault_saved");
        MAIN.post(() -> Toast.makeText(ctx,
                FacebookI18n.t("Đã lưu bài vào Két riêng tư X0R!", "Saved to X0R Private Vault!"),
                Toast.LENGTH_SHORT).show());
    }

    public static boolean saveVaultEntry(String excerpt, String author, String url, String tag) {
        try {
            JSONArray arr = getVaultArray();
            JSONObject obj = new JSONObject();
            obj.put("id", System.currentTimeMillis());
            obj.put("excerpt", excerpt == null ? "" : excerpt);
            obj.put("author", author == null ? "" : author);
            obj.put("url", url == null ? "" : url);
            obj.put("tag", tag == null || tag.isEmpty() ? "default" : tag);
            obj.put("savedAt", System.currentTimeMillis());
            arr.put(obj);
            while (arr.length() > 200) {
                JSONArray trimmed = new JSONArray();
                for (int i = 1; i < arr.length(); i++) trimmed.put(arr.opt(i));
                arr = trimmed;
            }
            FacebookSettings.setStringSetting(FacebookSettings.KEY_BOOKMARK_VAULT_JSON, arr.toString(), 131_072);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static JSONArray getVaultArray() {
        String raw = FacebookSettings.getStringSetting(FacebookSettings.KEY_BOOKMARK_VAULT_JSON, "[]");
        if (raw.isEmpty()) return new JSONArray();
        try {
            return new JSONArray(raw);
        } catch (Throwable ignored) {
            return new JSONArray();
        }
    }

    public static void showPrivateVaultDialog(Activity host) {
        if (host == null || host.isFinishing()) return;
        JSONArray arr = getVaultArray();
        if (arr.length() == 0) {
            Toast.makeText(host,
                    FacebookI18n.t("Két riêng tư đang trống. Mở menu 3 chấm trên bài viết để lưu!",
                            "Private Vault is empty. Use a post's 3-dot menu to save locally!"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        String[] labels = new String[arr.length()];
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            String ex = o != null ? o.optString("excerpt", "Post") : "Post";
            String tag = o != null ? o.optString("tag", "default") : "default";
            labels[i] = "[" + tag + "] " + (ex.length() > 64 ? ex.substring(0, 64) + "..." : ex);
        }
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(FacebookI18n.t("Két Bài viết Riêng tư (" + arr.length() + ")",
                        "Private Bookmark Vault (" + arr.length() + ")"))
                .setItems(labels, (d, idx) -> {
                    JSONObject o = arr.optJSONObject(idx);
                    if (o == null) return;
                    String url = o.optString("url", "");
                    String copy = url.isEmpty() ? o.optString("excerpt", "") : url;
                    ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        ClipData clip = ClipData.newPlainText("x0r_vault_item", copy);
                        markSensitiveClip(clip);
                        cm.setPrimaryClip(clip);
                        Toast.makeText(host,
                                FacebookI18n.t("Đã sao chép mục đã lưu!", "Copied saved vault item!"),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton(FacebookI18n.t("Sao chép JSON", "Copy JSON"), (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        ClipData clip = ClipData.newPlainText("x0r_vault_json", arr.toString());
                        markSensitiveClip(clip);
                        cm.setPrimaryClip(clip);
                        Toast.makeText(host, FacebookI18n.t("Đã xuất Két JSON!", "Exported Vault JSON!"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(FacebookI18n.t("Đóng", "Close"), null)
                .create();
        FacebookAppLock.secureDialog(dlg);
        dlg.show();
    }

    // ==================== 3. Anti-Doomscroll Session Budget & Reel Limiter ====================

    public static void onActivityResumed(Activity activity) {
        if (activity == null) return;
        rollDayIfNeeded();
        activeResumedActivityRef = new java.lang.ref.WeakReference<>(activity);
        RESUMED_AT_MS.set(SystemClock.elapsedRealtime());
        applyFocusModeToActivity(activity);
        applyA11yErgonomics(activity);
        applyRecentsAppIconIfEnabled(activity);
        applyWavePActivityUiFilters(activity);
        checkDoomscrollBudget(activity);
    }

    public static void onActivityPaused(Activity activity) {
        Activity current = activeResumedActivityRef.get();
        if (activity != null && current != null && current != activity) {
            return;
        }
        long start = RESUMED_AT_MS.getAndSet(0L);
        if (start > 0L) {
            long delta = Math.max(0L, SystemClock.elapsedRealtime() - start);
            FOREGROUND_ACC_MS.addAndGet(delta);
        }
        releaseLoudnessNormalizer();
    }

    public static void onVideoPlayStarted(Object player) {
        rollDayIfNeeded();
        if (isWaveOActive("fb_doomscroll_guard")) {
            int reels = REELS_VIEWED_TODAY.incrementAndGet();
            int maxReels = FacebookSettings.getIntSetting(FacebookSettings.KEY_DOOMSCROLL_MAX_REELS, 30, 5, 500);
            if (reels > maxReels) {
                Context ctx = FacebookRuntime.getAppContext();
                long now = SystemClock.uptimeMillis();
                if (ctx != null && now - lastDoomscrollPromptMs > 60_000L) {
                    lastDoomscrollPromptMs = now;
                    FacebookLogger.recordHit("doomscroll_reel_limit");
                    MAIN.post(() -> Toast.makeText(ctx,
                            FacebookI18n.t("Bạn đã xem " + reels + " video hôm nay — nghỉ mắt chút nhé!",
                                    "You reached " + reels + " videos today — time for a quick break!"),
                            Toast.LENGTH_LONG).show());
                }
            }
        }
        if (isWaveOActive("fb_media_audio_tools")) {
            attachLoudnessNormalizer(0);
        }
    }

    private static void checkDoomscrollBudget(Activity activity) {
        if (!isWaveOActive("fb_doomscroll_guard")) return;
        int min = getSessionMinutesToday();
        int maxMin = FacebookSettings.getIntSetting(FacebookSettings.KEY_DOOMSCROLL_MAX_MIN, 45, 5, 360);
        long now = SystemClock.uptimeMillis();
        if (min >= maxMin && now - lastDoomscrollPromptMs > 180_000L) {
            lastDoomscrollPromptMs = now;
            FacebookLogger.recordHit("doomscroll_time_limit");
            MAIN.post(() -> Toast.makeText(activity,
                    FacebookI18n.t("Hạn mức " + maxMin + " phút hôm nay đã chạm ngưỡng!",
                            "Daily " + maxMin + "-minute session budget reached!"),
                    Toast.LENGTH_LONG).show());
        }
    }

    public static int getSessionMinutesToday() {
        long ms = FOREGROUND_ACC_MS.get();
        long start = RESUMED_AT_MS.get();
        if (start > 0L) ms += Math.max(0L, SystemClock.elapsedRealtime() - start);
        return (int) (ms / 60_000L);
    }

    public static int getReelsViewedToday() {
        return REELS_VIEWED_TODAY.get();
    }

    private static void rollDayIfNeeded() {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        if (lastCountDayOfYear != day) {
            lastCountDayOfYear = day;
            FOREGROUND_ACC_MS.set(0L);
            REELS_VIEWED_TODAY.set(0);
        }
    }

    // ==================== 4. Quiet Hours & Scheduled Profile Automator ====================

    public static boolean isQuietHoursNow() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return isHourInRange(hour,
                FacebookSettings.getIntSetting(FacebookSettings.KEY_QUIET_START_HOUR, 22, 0, 23),
                FacebookSettings.getIntSetting(FacebookSettings.KEY_QUIET_END_HOUR, 7, 0, 23));
    }

    static boolean isHourInRange(int hour, int start, int end) {
        if (start == end) return false;
        if (start < end) return hour >= start && hour < end;
        return hour >= start || hour < end;
    }

    public static boolean isElevatedByQuietHours(FacebookPatchFeature feature) {
        if (feature == null || !isQuietHoursNow()) return false;
        return feature == FacebookPatchFeature.fromId("keep_feed_videos_muted")
                || feature == FacebookPatchFeature.HIDE_FEED_REELS
                || feature == FacebookPatchFeature.HIDE_REELS_TAB_DOT
                || feature == FacebookPatchFeature.DISABLE_HDR_BRIGHTNESS;
    }

    // ==================== 5. Spoiler Shield & Auto-Expiring Regex Mutes ====================

    public static boolean matchesSpoilerRules(String text) {
        if (text == null || text.isEmpty()
                || !isWaveOActive("fb_spoiler_shield_mutes")) {
            return false;
        }
        String raw = FacebookSettings.getStringSetting(FacebookSettings.KEY_SPOILER_RULES, "");
        if (raw.isEmpty()) return false;
        return evaluateSpoilerRules(text, raw, System.currentTimeMillis());
    }

    public static boolean evaluateSpoilerRules(String text, String rulesBlock, long nowMs) {
        if (text == null || text.isEmpty() || rulesBlock == null || rulesBlock.trim().isEmpty()) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        for (String rawLine : rulesBlock.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int pipe = line.lastIndexOf('|');
            if (pipe > 0) {
                try {
                    long exp = Long.parseLong(line.substring(pipe + 1).trim());
                    if (exp > 0L && nowMs > exp) continue; // Auto-expired!
                    line = line.substring(0, pipe).trim();
                } catch (Throwable ignored) {}
            }
            if (line.isEmpty()) continue;
            if (matchesSingleSpoilerRule(text, lower, line)) {
                FacebookLogger.recordHit("spoiler_shield_matched");
                return true;
            }
        }
        return false;
    }

    private static final java.util.Map<String, Pattern> SPOILER_REGEX_CACHE =
            java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<String, Pattern>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(java.util.Map.Entry<String, Pattern> eldest) {
                    return size() > 32;
                }
            });

    private static boolean isSafeSpoilerRegex(String pat) {
        if (pat == null || pat.isEmpty() || pat.length() > 128) return false;
        // Reject backreferences (\1-\9), stacked quantifiers, nested groups, quantified alternation/quantifier groups,
        // and excessive chained quantifiers (>3) that trigger exponential or polynomial ReDoS backtracking.
        if (pat.matches(".*\\\\[1-9].*")) return false;
        if (pat.contains("++") || pat.contains("**") || pat.contains("+*") || pat.contains("*+")) return false;
        int groupDepth = 0;
        int totalQuantifiers = 0;
        boolean groupHasQuantOrAlt = false;
        for (int i = 0; i < pat.length(); i++) {
            char c = pat.charAt(i);
            if (c == '\\') { i++; continue; }
            if (c == '(') {
                if (++groupDepth > 1) return false;
                groupHasQuantOrAlt = false;
            } else if (c == ')') {
                if (groupDepth == 0) return false;
                if (groupHasQuantOrAlt && i + 1 < pat.length()) {
                    char next = pat.charAt(i + 1);
                    if (next == '+' || next == '*' || next == '{') return false;
                }
                groupDepth--;
            } else if (c == '+' || c == '*' || c == '{') {
                if (++totalQuantifiers > 3) return false;
                if (groupDepth > 0) groupHasQuantOrAlt = true;
            } else if (c == '|' && groupDepth > 0) {
                groupHasQuantOrAlt = true;
            }
        }
        return groupDepth == 0;
    }

    private static boolean matchesSingleSpoilerRule(String orig, String lower, String rule) {
        // Regex syntax: /pattern/i (bounded & ReDoS-safe with cached compiled Pattern)
        if (rule.startsWith("/") && rule.length() >= 3) {
            int lastSlash = rule.lastIndexOf('/');
            if (lastSlash > 0) {
                String pat = rule.substring(1, lastSlash);
                if (!isSafeSpoilerRegex(pat)) return false;
                String flags = rule.substring(lastSlash + 1);
                int f = flags.indexOf('i') >= 0 ? Pattern.CASE_INSENSITIVE : 0;
                String cacheKey = f + ":" + pat;
                try {
                    Pattern compiled = SPOILER_REGEX_CACHE.get(cacheKey);
                    if (compiled == null) {
                        compiled = Pattern.compile(pat, f);
                        SPOILER_REGEX_CACHE.put(cacheKey, compiled);
                    }
                    String slice = orig.length() > 2048 ? orig.substring(0, 2048) : orig;
                    return compiled.matcher(slice).find();
                } catch (Throwable ignored) {
                    return false;
                }
            }
        }
        // Boolean syntax: termA AND termB NOT termC
        String[] notSplit = rule.split("\\s+NOT\\s+");
        if (notSplit.length == 2) {
            String excluded = notSplit[1].trim().toLowerCase(Locale.ROOT);
            if (!excluded.isEmpty() && lower.contains(excluded)) return false;
        }
        String[] andTerms = notSplit[0].split("\\s+AND\\s+");
        for (String term : andTerms) {
            String t = term.trim().toLowerCase(Locale.ROOT);
            if (t.isEmpty() || !lower.contains(t)) return false;
        }
        return andTerms.length > 0;
    }

    // ==================== 6. Pre-Upload Photo EXIF & GPS Stripper ====================

    public static void stripExifFromFile(File jpegFile) {
        if (jpegFile == null || !jpegFile.isFile()
                || !isWaveOActive("fb_upload_exif_stripper")) {
            return;
        }
        try {
            ExifInterface exif = new ExifInterface(jpegFile.getAbsolutePath());
            for (String tag : EXIF_TAGS_TO_STRIP) {
                exif.setAttribute(tag, null);
            }
            exif.saveAttributes();
            FacebookLogger.recordHit("upload_exif_stripped");
        } catch (Throwable ignored) {}
    }

    /** Toggle-gated entry point called from DefaultMediaTranscoder.transcodeImage return hook. */
    public static byte[] stripExifFromUploadedJpegBytes(byte[] jpeg) {
        if (jpeg == null || !isWaveOActive("fb_upload_exif_stripper")) return jpeg;
        return stripExifFromJpegBytes(jpeg);
    }

    /** Binary JPEG APP1 (0xFFE1 Exif/XMP) & COM (0xFFFE) stripper — zero dependencies, works in RAM before upload! */
    public static byte[] stripExifFromJpegBytes(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 4) return jpeg;
        if ((jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) return jpeg;
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length);
            out.write(0xFF);
            out.write(0xD8);
            int i = 2;
            boolean strippedAny = false;
            while (i + 1 < jpeg.length) {
                if ((jpeg[i] & 0xFF) != 0xFF) {
                    out.write(jpeg, i, jpeg.length - i);
                    break;
                }
                int marker = jpeg[i + 1] & 0xFF;
                if (marker == 0xDA || marker == 0xD9) {
                    // SOS (Start of Scan) or EOI: copy rest verbatim
                    out.write(jpeg, i, jpeg.length - i);
                    break;
                }
                if (marker == 0x00 || marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) {
                    out.write(jpeg, i, 2);
                    i += 2;
                    continue;
                }
                if (i + 3 >= jpeg.length) {
                    out.write(jpeg, i, jpeg.length - i);
                    break;
                }
                int segLen = ((jpeg[i + 2] & 0xFF) << 8) | (jpeg[i + 3] & 0xFF);
                if (segLen < 2 || i + 2 + segLen > jpeg.length) {
                    out.write(jpeg, i, jpeg.length - i);
                    break;
                }
                if (marker == 0xE1 || marker == 0xFE) {
                    strippedAny = true;
                    i += 2 + segLen;
                    continue;
                }
                out.write(jpeg, i, 2 + segLen);
                i += 2 + segLen;
            }
            if (strippedAny) {
                FacebookLogger.recordHit("upload_exif_stripped");
                return out.toByteArray();
            }
            return jpeg;
        } catch (Throwable ignored) {
            return jpeg;
        }
    }

    // ==================== 7. Video Audio Loudness Normalizer & Sleep Timer ====================

    public static void attachLoudnessNormalizer(int audioSessionId) {
        if (!isWaveOActive("fb_media_audio_tools")) {
            releaseLoudnessNormalizer();
            return;
        }
        synchronized (AUDIO_LOCK) {
            try {
                if (activeLoudnessEnhancer != null && activeAudioSessionId == audioSessionId) return;
                if (activeLoudnessEnhancer != null) {
                    try { activeLoudnessEnhancer.release(); } catch (Throwable ignored) {}
                    activeLoudnessEnhancer = null;
                    activeAudioSessionId = -1;
                }
                LoudnessEnhancer le = new LoudnessEnhancer(audioSessionId);
                le.setTargetGain(350); // Gentle +3.5 dB loudness floor leveling
                le.setEnabled(true);
                activeLoudnessEnhancer = le;
                activeAudioSessionId = audioSessionId;
                FacebookLogger.recordHit("audio_loudness_normalized");
            } catch (Throwable ignored) {}
        }
    }

    public static void releaseLoudnessNormalizer() {
        synchronized (AUDIO_LOCK) {
            if (activeLoudnessEnhancer != null) {
                try { activeLoudnessEnhancer.setEnabled(false); } catch (Throwable ignored) {}
                try { activeLoudnessEnhancer.release(); } catch (Throwable ignored) {}
                activeLoudnessEnhancer = null;
                activeAudioSessionId = -1;
            }
        }
    }

    public static void startSleepTimerMinutes(int minutes) {
        if (minutes <= 0) {
            sleepTimerDeadlineMs = 0L;
        } else {
            sleepTimerDeadlineMs = SystemClock.elapsedRealtime() + (minutes * 60_000L);
        }
        FacebookSettings.setIntSetting(FacebookSettings.KEY_SLEEP_TIMER_MIN, Math.max(0, minutes), 0, 240);
    }

    public static boolean isSleepTimerExpired() {
        long deadline = sleepTimerDeadlineMs;
        return deadline > 0L && SystemClock.elapsedRealtime() >= deadline;
    }

    // ==================== 8. Link Forensics & Clean-URL Preview Sheet ====================

    public static List<String> extractStrippedTrackers(String rawUrl) {
        List<String> stripped = new ArrayList<>();
        if (rawUrl == null || rawUrl.isEmpty()) return stripped;
        try {
            if (rawUrl.contains("l.facebook.com/l.php") || rawUrl.contains("lm.facebook.com/l.php")) {
                stripped.add("l.facebook.com redirect wrapper");
            }
            int q = rawUrl.indexOf('?');
            if (q >= 0) {
                int h = rawUrl.indexOf('#', q);
                String query = h >= 0 ? rawUrl.substring(q + 1, h) : rawUrl.substring(q + 1);
                for (String pair : query.split("&")) {
                    int eq = pair.indexOf('=');
                    String k = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
                    if (k.startsWith("utm_") || k.startsWith("__cft__") || "fbclid".equals(k)
                            || "mibextid".equals(k) || "sfnsn".equals(k) || "extid".equals(k) || "gclid".equals(k)) {
                        stripped.add(k);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return stripped;
    }

    public static boolean showLinkForensicsSheet(Activity activity, String rawUrl, String cleanUrl) {
        if (activity == null || cleanUrl == null || cleanUrl.isEmpty()
                || !isWaveOActive("fb_link_forensics_sheet")) {
            return false;
        }
        try {
            List<String> trackers = extractStrippedTrackers(rawUrl);
            StringBuilder msg = new StringBuilder();
            msg.append(FacebookI18n.t("URL đích sạch:\n", "Clean destination URL:\n")).append(cleanUrl);
            if (!trackers.isEmpty()) {
                msg.append("\n\n").append(FacebookI18n.t("Đã cắt mã theo dõi: ", "Stripped trackers: "));
                for (int i = 0; i < trackers.size(); i++) {
                    if (i > 0) msg.append(", ");
                    msg.append(trackers.get(i));
                }
            }
            MAIN.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                AlertDialog dlg = new AlertDialog.Builder(activity)
                        .setTitle(FacebookI18n.t("Giám định Liên kết X0R", "X0R Link Forensics"))
                        .setMessage(msg.toString())
                        .setPositiveButton(FacebookI18n.t("Mở Trình duyệt", "Open Browser"), (d, w) -> {
                            try {
                                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl));
                                ext.addCategory(Intent.CATEGORY_BROWSABLE);
                                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                activity.startActivity(ext);
                                activity.finish();
                            } catch (Throwable ignored) {}
                        })
                        .setNeutralButton(FacebookI18n.t("Chép Link sạch", "Copy Clean URL"), (d, w) -> {
                            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) {
                                cm.setPrimaryClip(ClipData.newPlainText("clean_url", cleanUrl));
                                Toast.makeText(activity, FacebookI18n.t("Đã sao chép URL sạch!", "Copied clean URL!"), Toast.LENGTH_SHORT).show();
                            }
                            activity.finish();
                        })
                        .setNegativeButton(FacebookI18n.t("Hủy", "Cancel"), (d, w) -> activity.finish())
                        .create();
                FacebookAppLock.secureDialog(dlg);
                dlg.show();
            });
            FacebookLogger.recordHit("link_forensics_shown");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ==================== 9. Local Per-Group & VIP Feed Focus Lenses ====================

    public static boolean hideFeedUnitByInnovations(Object feedUnitObj) {
        if (feedUnitObj == null) return false;
        try {
            String repr = String.valueOf(feedUnitObj);
            if (isWaveOActive("fb_focus_reading_mode")) {
                String lower = repr.toLowerCase(Locale.ROOT);
                if (lower.contains("stories") || lower.contains("reels") || lower.contains("shorts") || lower.contains("pymk")) {
                    FacebookLogger.recordHit("focus_mode_hidden");
                    return true;
                }
            }
            if (isWaveOActive("fb_spoiler_shield_mutes")
                    && matchesSpoilerRules(repr)) {
                return true;
            }
            if (isWaveOActive("fb_feed_focus_lenses")) {
                String lens = FacebookSettings.getStringSetting(FacebookSettings.KEY_FEED_LENS, "all");
                if (hideByFeedLens(repr, lens, FacebookSettings.getStringSetting(FacebookSettings.KEY_VIP_AUTHORS, ""))) {
                    FacebookLogger.recordHit("feed_lens_filtered");
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean hideByFeedLens(String repr, String lens, String vipCsv) {
        if (repr == null || lens == null || lens.isEmpty() || "all".equalsIgnoreCase(lens)) return false;
        String lower = repr.toLowerCase(Locale.ROOT);
        if ("groups".equalsIgnoreCase(lens)) {
            return !lower.contains("group");
        }
        if ("text_only".equalsIgnoreCase(lens)) {
            return lower.contains("video") || lower.contains("shorts") || lower.contains("reel") || lower.contains("photo");
        }
        if ("vip".equalsIgnoreCase(lens) && vipCsv != null && !vipCsv.trim().isEmpty()) {
            for (String vip : vipCsv.split(",")) {
                String t = vip.trim().toLowerCase(Locale.ROOT);
                if (t.length() >= 2 && lower.contains(t)) return false;
            }
            return true;
        }
        return false;
    }

    // ==================== 10. Thermal & Low-Battery Adaptive Governor ====================

    public static boolean isAdaptiveThrottleActive() {
        if (!isWaveOActive("fb_battery_thermal_governor")) return false;
        Context ctx = FacebookRuntime.getAppContext();
        return ctx != null && isPowerThermalThrottled(ctx);
    }

    public static boolean isPowerThermalThrottled(Context ctx) {
        if (ctx == null) return false;
        try {
            Intent batt = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (batt != null) {
                int level = batt.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = batt.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                int status = batt.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                        || status == BatteryManager.BATTERY_STATUS_FULL;
                if (!charging && level >= 0 && scale > 0 && (level * 100 / scale) <= 20) {
                    return true;
                }
            }
            PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                if (pm.isPowerSaveMode()) return true;
                if (Build.VERSION.SDK_INT >= 29) {
                    Method m = PowerManager.class.getMethod("getCurrentThermalStatus");
                    Object val = m.invoke(pm);
                    if (val instanceof Integer && ((Integer) val) >= 3) { // THERMAL_STATUS_SEVERE+
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    // ==================== 11. Smart Cache & Media Disk Budget Trimmer ====================

    public static void maybeTrimCacheToBudgetAsync(Context ctx) {
        if (ctx == null || !isWaveOActive("fb_smart_cache_trimmer")) return;
        long now = SystemClock.uptimeMillis();
        long last = LAST_CACHE_TRIM_MS.get();
        if (last > 0L && (now - last) < CACHE_TRIM_COOLDOWN_MS) return;
        if (!LAST_CACHE_TRIM_MS.compareAndSet(last, now)) return;

        final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final long budgetBytes = FacebookSettings.getIntSetting(FacebookSettings.KEY_CACHE_BUDGET_MB, 250, 32, 2048) * 1024L * 1024L;
        BG_EXEC.execute(() -> {
            try {
                File cacheDir = app.getCacheDir();
                if (cacheDir == null || !cacheDir.isDirectory()) return;
                List<File> files = new ArrayList<>();
                long total = collectCacheFiles(cacheDir, files, 0);
                if (total <= budgetBytes) return;
                Collections.sort(files, Comparator.comparingLong(File::lastModified));
                long target = (budgetBytes * 80L) / 100L;
                for (File f : files) {
                    if (total <= target) break;
                    long sz = f.length();
                    if (f.delete()) {
                        total -= sz;
                        FacebookLogger.recordHit("smart_cache_file_trimmed");
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    private static long collectCacheFiles(File dir, List<File> out, int depth) {
        if (dir == null || depth > 8 || out.size() > 8_000) return 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        long sum = 0L;
        for (File f : children) {
            try {
                if (java.nio.file.Files.isSymbolicLink(f.toPath())) continue;
                if (f.isDirectory()) {
                    sum += collectCacheFiles(f, out, depth + 1);
                } else if (f.isFile()) {
                    out.add(f);
                    sum += f.length();
                }
            } catch (Throwable ignored) {}
        }
        return sum;
    }

    // ==================== 12. Accessibility Contrast & One-Handed Touch-Target Enlarger ====================

    public static void applyA11yErgonomics(Activity activity) {
        if (activity == null || activity.getWindow() == null
                || !isWaveOActive("fb_a11y_ergonomics")) {
            return;
        }
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            final int minPx = Math.round(48f * activity.getResources().getDisplayMetrics().density);
            decor.post(() -> expandSmallClickTargets(decor, minPx, 0));
        } catch (Throwable ignored) {}
    }

    private static final class CompositeTouchDelegate extends TouchDelegate {
        private final List<TouchDelegate> delegates = new ArrayList<>();

        CompositeTouchDelegate(View host) {
            super(new Rect(), host);
        }

        void add(TouchDelegate d) {
            if (d != null) delegates.add(d);
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {
            float x = event.getX();
            float y = event.getY();
            for (TouchDelegate d : delegates) {
                event.setLocation(x, y);
                if (d.onTouchEvent(event)) return true;
            }
            return false;
        }
    }

    private static void expandSmallClickTargets(View view, int minPx, int depth) {
        if (!(view instanceof ViewGroup) || depth > 7) return;
        ViewGroup parent = (ViewGroup) view;
        CompositeTouchDelegate group = null;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child.isClickable() && child.getVisibility() == View.VISIBLE
                    && child.getWidth() > 0 && child.getHeight() > 0
                    && (child.getWidth() < minPx || child.getHeight() < minPx)) {
                Rect r = new Rect();
                child.getHitRect(r);
                int dx = Math.max(0, (minPx - r.width()) / 2);
                int dy = Math.max(0, (minPx - r.height()) / 2);
                r.inset(-dx, -dy);
                if (group == null) group = new CompositeTouchDelegate(parent);
                group.add(new TouchDelegate(r, child));
                FacebookLogger.recordHit("a11y_touch_target_enlarged");
            } else if (child instanceof ViewGroup) {
                expandSmallClickTargets(child, minPx, depth + 1);
            }
        }
        if (group != null) {
            parent.setTouchDelegate(group);
        }
    }

    private static String extractFirstUrl(String text) {
        int idx = text.indexOf("https://");
        if (idx < 0) return null;
        int end = idx;
        while (end < text.length()) {
            char c = text.charAt(end);
            if (c <= 0x20 || c == '"' || c == '\'' || c == ',' || c == '}') break;
            end++;
        }
        return text.substring(idx, end);
    }

    private static boolean isWaveOActive(String id) {
        FacebookPatchFeature f = FacebookPatchFeature.fromId(id);
        return f != null && FacebookSettings.isFeatureActive(f);
    }

    // ==================== Wave P Fresh Upstream Sync Helpers & Runtime Wiring ====================

    private static void markSensitiveClip(ClipData clip) {
        if (clip == null) return;
        try {
            android.content.ClipDescription desc = clip.getDescription();
            if (desc == null) return;
            android.os.PersistableBundle extras = desc.getExtras();
            if (extras == null) extras = new android.os.PersistableBundle();
            String key = Build.VERSION.SDK_INT >= 33 ? Api33Clip.extraIsSensitive() : "android.content.extra.IS_SENSITIVE";
            extras.putBoolean(key, true);
            desc.setExtras(extras);
        } catch (Throwable ignored) {}
    }

    private static final class Api33Clip {
        static String extraIsSensitive() {
            return android.content.ClipDescription.EXTRA_IS_SENSITIVE;
        }
    }

    private static final class Api28TaskDesc {
        static void apply(Activity activity, String label, int iconRes) {
            activity.setTaskDescription(new android.app.ActivityManager.TaskDescription(label, iconRes));
        }
    }

    /** Applies the app's launcher icon on Android Recents cards when fb_app_icon_in_recents is active. */
    public static void applyRecentsAppIconIfEnabled(Activity activity) {
        if (activity == null || !isWaveOActive("fb_app_icon_in_recents")) return;
        try {
            android.content.pm.ApplicationInfo ai = activity.getApplicationInfo();
            if (ai == null) return;
            CharSequence lblCs = activity.getPackageManager().getApplicationLabel(ai);
            String label = lblCs != null && lblCs.length() > 0 ? lblCs.toString() : "Facebook X0R";
            if (Build.VERSION.SDK_INT >= 28 && ai.icon != 0) {
                Api28TaskDesc.apply(activity, label, ai.icon);
                FacebookLogger.recordHit("fb_app_icon_in_recents");
            }
        } catch (Throwable ignored) {}
    }

    /** Applies live View-Only Comments & Stars Support Pill filtering on resumed Activities. */
    public static void applyWavePActivityUiFilters(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        final boolean viewOnlyComments = isWaveOActive("fb_view_only_comments");
        final boolean hideStars = isWaveOActive("fb_hide_stars_support_pill");
        if (!viewOnlyComments && !hideStars) return;
        try {
            final View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            decor.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    walkWavePUiFilters(activity, (ViewGroup) decor, viewOnlyComments, hideStars, 0);
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static void walkWavePUiFilters(
            Context ctx, ViewGroup root, boolean viewOnlyComments, boolean hideStars, int depth) {
        if (root == null || depth > 9) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child == null || child.getVisibility() == View.GONE) continue;
            if (hideStars) {
                CharSequence txt = (child instanceof android.widget.TextView) ? ((android.widget.TextView) child).getText() : null;
                CharSequence desc = child.getContentDescription();
                if ((txt != null && isStarsSupportPillLabel(txt.toString()))
                        || (desc != null && isStarsSupportPillLabel(desc.toString()))) {
                    child.setVisibility(View.GONE);
                    FacebookLogger.recordHit("fb_hide_stars_support_pill");
                    continue;
                }
            }
            if (viewOnlyComments && child.getId() != View.NO_ID && child.getId() > 0) {
                try {
                    String name = ctx.getResources().getResourceEntryName(child.getId());
                    if (name != null) {
                        String low = name.toLowerCase(Locale.ROOT);
                        if (low.contains("comment_composer") || low.contains("comment_like")
                                || low.contains("comment_reply") || low.contains("ufi_reply_button")) {
                            child.setVisibility(View.GONE);
                            FacebookLogger.recordHit("fb_view_only_comments");
                            continue;
                        }
                    }
                } catch (Throwable ignored) {}
            }
            if (child instanceof ViewGroup) {
                walkWavePUiFilters(ctx, (ViewGroup) child, viewOnlyComments, hideStars, depth + 1);
            }
        }
    }

    /** Launches Facebook's Likes & Reactions Activity Log shortcut when fb_likes_reactions_shortcut is active. */
    public static boolean openLikesReactionsActivityLog(Activity host) {
        if (host == null || !isWaveOActive("fb_likes_reactions_shortcut")) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://m.facebook.com/allactivity?category_key=LIKEDPOSTS"));
            intent.setPackage(host.getPackageName());
            if (intent.resolveActivity(host.getPackageManager()) == null) {
                intent.setPackage(null);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            host.startActivity(intent);
            FacebookLogger.recordHit("fb_likes_reactions_shortcut");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Returns true when a Reel should be filtered out for having fewer than minLikes (clamped 1..999_999). */
    public static boolean shouldHideLowLikeReel(int likeCount, int minLikesThreshold) {
        if (!isWaveOActive("fb_hide_low_like_reels")) return false;
        int min = Math.max(1, Math.min(999_999, minLikesThreshold <= 0 ? 100 : minLikesThreshold));
        boolean hide = likeCount >= 0 && likeCount < min;
        if (hide) FacebookLogger.recordHit("fb_hide_low_like_reels");
        return hide;
    }

    /** Returns true when a Stars / tipping pill label should be hidden on Reels/Watch. */
    public static boolean isStarsSupportPillLabel(String label) {
        if (label == null || !isWaveOActive("fb_hide_stars_support_pill")) return false;
        String lower = label.trim().toLowerCase(Locale.ROOT);
        return lower.equals("show your support")
                || lower.equals("send stars")
                || lower.contains("thể hiện sự ủng hộ")
                || lower.contains("gửi sao");
    }

    /**
     * Strictly validates instagram.com URLs using java.net.URI (scheme http/https, zero userinfo, exact host)
     * before clearing hardcoded com.instagram.android pinning so clones (com.instagram.x0r) can handle links.
     */
    public static boolean shouldClearHardcodedInstagramTarget(String url, String targetPackage) {
        if (url == null || !isWaveOActive("fb_route_ig_links_to_clone")) return false;
        if (!"com.instagram.android".equals(targetPackage)) return false;
        try {
            java.net.URI parsed = java.net.URI.create(url.trim());
            String scheme = parsed.getScheme();
            if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) return false;
            if (parsed.getRawUserInfo() != null) return false;
            int port = parsed.getPort();
            if (port != -1 && port != 80 && port != 443) return false;
            String host = parsed.getHost();
            if (host == null) return false;
            String lowHost = host.toLowerCase(Locale.ROOT);
            return "instagram.com".equals(lowHost)
                    || "www.instagram.com".equals(lowHost)
                    || "m.instagram.com".equals(lowHost);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Routes instagram.com URLs cleanly to installed Instagram clone (com.instagram.x0r) or user handler. */
    public static boolean maybeRouteInstagramLinkToClone(Activity activity, String cleanedUrl) {
        if (activity == null || cleanedUrl == null || !shouldClearHardcodedInstagramTarget(cleanedUrl, "com.instagram.android")) {
            return false;
        }
        try {
            Intent ig = new Intent(Intent.ACTION_VIEW, Uri.parse(cleanedUrl));
            ig.addCategory(Intent.CATEGORY_BROWSABLE);
            ig.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            android.content.pm.PackageManager pm = activity.getPackageManager();
            if (pm == null) return false;
            ig.setPackage("com.instagram.x0r");
            android.content.pm.ResolveInfo resolved = pm.resolveActivity(ig, 0);
            if (resolved == null) {
                ig.setPackage(null);
                resolved = pm.resolveActivity(ig, 0);
            }
            if (resolved == null || resolved.activityInfo == null) return false;
            if (activity.getPackageName().equals(resolved.activityInfo.packageName)) return false;
            activity.startActivity(ig);
            activity.finish();
            FacebookLogger.recordHit("fb_route_ig_links_to_clone");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Returns true for features that can influence server-visible requests vs strictly local UI patches. */
    public static boolean isServerVisibleMetaFeature(String featureId) {
        if (featureId == null) return false;
        return featureId.equals("hide_chat_read_receipts")
                || featureId.equals("hide_typing_indicator")
                || featureId.equals("view_stories_anonymously")
                || featureId.equals("dont_send_reel_watch_history")
                || featureId.equals("dont_save_search_history")
                || featureId.equals("block_ad_telemetry")
                || featureId.equals("hold_analytics_sensor_uploads")
                || featureId.equals("block_ad_prefetch");
    }

    /** Builds a human-readable transparency audit summary separating Meta-visible vs Local-only toggles. */
    public static String buildMetaVisibilityAuditSummary() {
        StringBuilder serverSb = new StringBuilder();
        int serverCount = 0;
        int localCount = 0;
        for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
            if (!FacebookSettings.isFeatureActive(f)) continue;
            if (isServerVisibleMetaFeature(f.id)) {
                serverCount++;
                serverSb.append("• ").append(FacebookI18n.t(f.title(true), f.title(false))).append('\n');
            } else {
                localCount++;
            }
        }
        StringBuilder out = new StringBuilder();
        out.append(FacebookI18n.t(
                "Đang bật: " + serverCount + " công tắc ảnh hưởng mạng (Meta thấy được) · " + localCount + " công tắc cục bộ 100%.\n\n",
                "Active: " + serverCount + " server-visible network switches · " + localCount + " 100% local UI switches.\n\n"));
        if (serverCount > 0) {
            out.append(FacebookI18n.t("Công tắc ảnh hưởng yêu cầu mạng:\n", "Switches affecting server-visible requests:\n"));
            out.append(serverSb);
        } else {
            out.append(FacebookI18n.t("Không có công tắc mạng nào đang bật — mọi thay đổi đều hoàn toàn cục bộ.", "Zero server-visible switches active — all active features are strictly local."));
        }
        FacebookLogger.recordHit("fb_meta_visibility_audit_list");
        return out.toString();
    }
}
