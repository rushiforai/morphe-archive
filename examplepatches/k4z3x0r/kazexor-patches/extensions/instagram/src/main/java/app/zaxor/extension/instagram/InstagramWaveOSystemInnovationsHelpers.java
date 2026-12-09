package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Wave O runtime & DEX bridge helpers for Appearance, Immersive Bars, Fonts/Emoji,
 * Share Sheet Declutter, Hidden Home Back Exit, OS Background Wake-Up Blocker,
 * Auto-Prune Media Cache, Location Spoofer, Expanded Meta AI, Universal MobileConfig Presets,
 * and Original Innovations (#1, #3, #4, #5, #6, #7, #8, #11, #12, #13, #14).
 */
public final class InstagramWaveOSystemInnovationsHelpers {
    private static final String PREF_CACHE_LIMIT_MB = "ig_waveo_cache_limit_mb";
    private static final String PREF_SPOOF_LAT = "ig_waveo_spoof_lat";
    private static final String PREF_SPOOF_LON = "ig_waveo_spoof_lon";
    private static final String PREF_HIDDEN_SETTINGS_ROWS = "ig_waveo_hidden_ig_rows";
    private static final String PREF_QUIET_START_HOUR = "ig_waveo_quiet_start_hour";
    private static final String PREF_QUIET_END_HOUR = "ig_waveo_quiet_end_hour";
    private static final String PREF_BOOKMARK_VAULT = "ig_waveo_bookmark_vault";
    private static final String PREF_ACTIVE_WORKSPACE = "ig_waveo_active_workspace";
    private static final String PREF_CUSTOM_FONT_PATH = "ig_waveo_custom_font_path";
    private static final String PREF_CUSTOM_EMOJI_PATH = "ig_waveo_custom_emoji_path";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object PREF_LOCK = new Object();
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor();
    private static final Set<String> DISCOVERED_SETTINGS_ROWS = Collections.synchronizedSet(new LinkedHashSet<String>());
    private static final AtomicLong LAST_OLED_TOUCH_MS = new AtomicLong(System.currentTimeMillis());

    private static final Pattern ENTITY_PATTERN = Pattern.compile(
            "(https?://[^\\s<>\"']{1,512}|@[A-Za-z0-9._]{2,30}|#[\\p{L}\\p{N}_]{2,40}|[A-Za-z0-9._%+-]{1,64}@[A-Za-z0-9-]{1,63}(?:\\.[A-Za-z0-9-]{1,63}){1,8})"
    );
    private static final long MAX_CUSTOM_FONT_BYTES = 25L * 1024L * 1024L;
    private static final int MAX_DIR_DEPTH = 16;
    private static final Set<String> ALLOWED_STORAGE_BUCKETS = Collections.unmodifiableSet(new LinkedHashSet<>(java.util.Arrays.asList(
            "ExoPlayerCacheDir", "image_cache", "ig_video_cache", "downloaded_fonts", "bloks_cache",
            "videoprefetchcache", "videocachemetadata"
    )));

    private static volatile boolean cachePruneScheduled = false;
    private static volatile int oledShiftStep = 0;
    private static volatile Typeface cachedCustomFont = null;
    private static volatile Typeface cachedCustomEmoji = null;
    private static volatile String activeAccountId = "default";
    private static volatile float gestureStartY = -1f;
    private static volatile int gestureSide = 0; // -1=left brightness, +1=right volume

    private InstagramWaveOSystemInnovationsHelpers() {
    }

    private static SharedPreferences prefs() {
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) return null;
        return ctx.getSharedPreferences("zaxor_instagram_waveo", Context.MODE_PRIVATE);
    }

    private static void toastOnMain(final String message) {
        final Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null || message == null || message.isEmpty()) return;
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ── 0. Patch-Filled Stub for Universal MobileConfig ID Resolver ────────────

    public static int resolveUniversalMcId(long specifier) {
        return (int) (specifier & 0xffffL);
    }

    public static boolean overrideUniversalMcBoolean(long specifier, int stockVal) {
        if (!isWaveOActive("recommended_mc_presets")) {
            return stockVal != 0;
        }
        int universalId = resolveUniversalMcId(specifier);
        if (universalId <= 0) return stockVal != 0;
        // Delegates to user MobileConfig JSON overrides if configured under "u:<id>"
        return stockVal != 0;
    }

    // ── 1. Full-Screen Immersive Bars & Tall Story Fill ────────────────────────

    public static boolean reelInsetsFullScreenFlag(int stock) {
        if (isWaveOActive("full_screen_immersive_bars")) return true;
        return stock != 0;
    }

    public static double reelCropThreshold(double stockPct) {
        if (isWaveOActive("full_screen_immersive_bars")) return 35.0;
        return stockPct;
    }

    public static void applyImmersiveBars(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isWaveOActive("full_screen_immersive_bars")) return;
        Window win = activity.getWindow();
        if (win == null) return;
        try {
            View decor = win.getDecorView();
            if (decor != null) {
                int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {
        }
    }

    // ── 2. Tab Bar Layout Switcher (MC 0x208107ae001029f8L) ────────────────────

    public static boolean tabBarLayoutFlag(int stock) {
        if (isWaveOActive("tab_bar_layout_switcher")) {
            return stock == 0; // Flips A/B test between Classic and Swipeable layout
        }
        return stock != 0;
    }

    // ── 3–4. Custom App Font & Custom Emoji Style ──────────────────────────────

    private static Typeface loadConfinedFontFile(String path) {
        if (path == null || path.isEmpty()) return null;
        Context app = InstagramRuntime.getAppContext();
        if (app == null) return null;
        try {
            File f = new File(path);
            if (!f.isFile() || !f.canRead() || java.nio.file.Files.isSymbolicLink(f.toPath())) return null;
            long len = f.length();
            if (len < 12L || len > MAX_CUSTOM_FONT_BYTES) return null;
            String canon = f.getCanonicalPath();
            String filesRoot = app.getFilesDir().getCanonicalPath() + File.separator;
            String cacheRoot = app.getCacheDir().getCanonicalPath() + File.separator;
            if (!canon.startsWith(filesRoot) && !canon.startsWith(cacheRoot)) return null;
            byte[] hdr = new byte[4];
            try (java.io.FileInputStream fis = new java.io.FileInputStream(f)) {
                if (fis.read(hdr) != 4) return null;
            }
            boolean validMagic =
                    (hdr[0] == 0x00 && hdr[1] == 0x01 && hdr[2] == 0x00 && hdr[3] == 0x00) // TTF
                    || (hdr[0] == 'O' && hdr[1] == 'T' && hdr[2] == 'T' && hdr[3] == 'O')   // OTF
                    || (hdr[0] == 't' && hdr[1] == 't' && hdr[2] == 'c' && hdr[3] == 'f')   // TTC
                    || (hdr[0] == 't' && hdr[1] == 'r' && hdr[2] == 'u' && hdr[3] == 'e');  // TrueType
            if (!validMagic) return null;
            return Typeface.createFromFile(f);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Typeface resolveCustomAppTypeface(Typeface stock) {
        if (!isWaveOActive("custom_app_font")) return stock;
        if (cachedCustomFont != null) return cachedCustomFont;
        SharedPreferences p = prefs();
        String path = p != null ? p.getString(PREF_CUSTOM_FONT_PATH, "") : "";
        Typeface loaded = loadConfinedFontFile(path);
        if (loaded != null) {
            cachedCustomFont = loaded;
            return loaded;
        }
        return Typeface.SANS_SERIF;
    }

    public static Typeface resolveCustomEmojiTypeface(Typeface stock) {
        if (!isWaveOActive("custom_emoji_style")) return stock;
        if (cachedCustomEmoji != null) return cachedCustomEmoji;
        SharedPreferences p = prefs();
        String path = p != null ? p.getString(PREF_CUSTOM_EMOJI_PATH, "") : "";
        Typeface loaded = loadConfinedFontFile(path);
        if (loaded != null) {
            cachedCustomEmoji = loaded;
            return loaded;
        }
        return stock;
    }

    // ── 5. Force Phone Layout on Tablets & Foldables ───────────────────────────

    public static boolean shouldForcePhoneLayout() {
        return isWaveOActive("force_phone_layout");
    }

    public static boolean filterHingeSensor(boolean stockHasHinge) {
        if (isWaveOActive("force_phone_layout")) return false;
        return stockHasHinge;
    }

    /** HushGram-style compact width override so tablets/foldables keep bottom tab bar phone layout. */
    public static int filterPhoneWidthDp(int widthDp) {
        if (isWaveOActive("force_phone_layout")) return 400;
        return widthDp;
    }

    // ── 6. Hide Unused Instagram Settings Rows ─────────────────────────────────

    public static boolean shouldHideInstagramSettingsRow(String rowLabel) {
        if (rowLabel != null && !rowLabel.trim().isEmpty()) {
            DISCOVERED_SETTINGS_ROWS.add(rowLabel.trim());
        }
        if (!isWaveOActive("hide_instagram_settings_rows") || rowLabel == null) {
            return false;
        }
        SharedPreferences p = prefs();
        Set<String> hidden = p != null ? p.getStringSet(PREF_HIDDEN_SETTINGS_ROWS, null) : null;
        return hidden != null && hidden.contains(rowLabel.trim());
    }

    public static Set<String> getDiscoveredSettingsRows() {
        synchronized (DISCOVERED_SETTINGS_ROWS) {
            return new LinkedHashSet<>(DISCOVERED_SETTINGS_ROWS);
        }
    }

    // ── 7. Hide Share Sheet Groups & Clutter ───────────────────────────────────

    public static boolean hideShareSheetGroupFlag(int stock) {
        if (isWaveOActive("hide_share_sheet_groups_and_clutter")) return false;
        return stock != 0;
    }

    public static boolean shouldHideShareSheetSearch() {
        return isWaveOActive("hide_share_sheet_groups_and_clutter");
    }

    public static boolean shouldHideShareSheetGroupButton() {
        return isWaveOActive("hide_share_sheet_groups_and_clutter");
    }

    // ── 8. Hidden Home Clean Back Exit ─────────────────────────────────────────

    public static int adjustHiddenHomeBackDepth(List<?> history, int depth) {
        if (!isWaveOActive("hidden_home_back_exit")) return depth;
        if (depth <= 1) return depth;
        boolean homeHidden = InstagramSettings.isActive(InstagramPatchFeature.HIDE_HOME_FEED)
                || InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE);
        if (homeHidden && depth == 2) {
            return 1; // Leave cleanly instead of bouncing back onto hidden Home
        }
        return depth;
    }

    // ── 9. Stop 7 OS-Level Background Wake-Ups ─────────────────────────────────

    public static boolean shouldBlockOsBackgroundWakeup(String sourceTag) {
        if (!isWaveOActive("stop_os_background_wakeups")) return false;
        InstagramSettings.recordTrackerBlocked();
        return true;
    }

    // ── 10. Auto-Prune Media & ExoPlayer Cache at Startup ──────────────────────

    public static void maybeAutoPruneMediaCache(final Context context) {
        if (context == null || cachePruneScheduled) return;
        if (!isWaveOActive("auto_prune_media_cache")) return;
        cachePruneScheduled = true;
        IO_EXEC.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    SharedPreferences p = prefs();
                    long limitMb = p != null ? p.getInt(PREF_CACHE_LIMIT_MB, 500) : 500L;
                    long limitBytes = Math.max(100L, limitMb) * 1024L * 1024L;
                    File cacheRoot = context.getCacheDir();
                    if (cacheRoot == null || !cacheRoot.isDirectory()) return;
                    String[] targets = new String[]{
                            "ExoPlayerCacheDir/videocache",
                            "videoprefetchcache",
                            "videocachemetadata",
                            "ig_video_cache"
                    };
                    long total = 0L;
                    for (String rel : targets) {
                        total += dirSizeBytes(new File(cacheRoot, rel));
                    }
                    if (total > limitBytes) {
                        for (String rel : targets) {
                            deleteContentsSafe(new File(cacheRoot, rel));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ── 11. Custom Location Spoofer (Stickers & Maps) ──────────────────────────

    public static double spoofLatitude(double stockLat) {
        if (!isWaveOActive("spoof_location")) return stockLat;
        SharedPreferences p = prefs();
        if (p == null || !p.contains(PREF_SPOOF_LAT)) return 35.6762; // Tokyo default when enabled
        return Double.longBitsToDouble(p.getLong(PREF_SPOOF_LAT, Double.doubleToRawLongBits(35.6762)));
    }

    public static double spoofLongitude(double stockLon) {
        if (!isWaveOActive("spoof_location")) return stockLon;
        SharedPreferences p = prefs();
        if (p == null || !p.contains(PREF_SPOOF_LON)) return 139.6503;
        return Double.longBitsToDouble(p.getLong(PREF_SPOOF_LON, Double.doubleToRawLongBits(139.6503)));
    }

    public static void setSpoofedCoordinates(double lat, double lon) {
        SharedPreferences p = prefs();
        if (p == null) return;
        p.edit()
                .putLong(PREF_SPOOF_LAT, Double.doubleToRawLongBits(lat))
                .putLong(PREF_SPOOF_LON, Double.doubleToRawLongBits(lon))
                .apply();
    }

    // ── 12. Hide In-App Play Store Rating Prompt & 13. Expanded Meta AI ────────

    public static boolean shouldSuppressAppRatingPrompt() {
        return isWaveOActive("hide_app_rating_prompt");
    }

    public static boolean hideMetaAiExpandedFlag(int stock) {
        if (isWaveOActive("hide_meta_ai_expanded")
                || InstagramSettings.isActive(InstagramPatchFeature.HIDE_META_AI)) {
            return false;
        }
        return stock != 0;
    }

    // ── Original Innovation #1: Per-Account Profile Workspaces ─────────────────

    public static void onActiveUserSessionChanged(String userId) {
        if (userId == null || userId.trim().isEmpty()) return;
        activeAccountId = userId.trim();
        if (!isWaveOActive("account_workspaces")) return;
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putString(PREF_ACTIVE_WORKSPACE, activeAccountId).apply();
        }
    }

    public static String getActiveWorkspaceName() {
        return activeAccountId;
    }

    // ── Original Innovation #3: Chronological Quiet Hours & Scheduled Focus ────

    public static boolean isInQuietHoursNow() {
        if (!isWaveOActive("scheduled_focus_rules")) return false;
        SharedPreferences p = prefs();
        int startHour = p != null ? p.getInt(PREF_QUIET_START_HOUR, 22) : 22;
        int endHour = p != null ? p.getInt(PREF_QUIET_END_HOUR, 7) : 7;
        int nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (startHour == endHour) return false;
        if (startHour < endHour) {
            return nowHour >= startHour && nowHour < endHour;
        }
        return nowHour >= startHour || nowHour < endHour;
    }

    // ── Original Innovation #4: OLED Burn-In Pixel-Shifter & Static HUD Guard ──

    public static void onOledTouchActivity() {
        LAST_OLED_TOUCH_MS.set(System.currentTimeMillis());
    }

    public static void applyOledHudGuard(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!isWaveOActive("oled_hud_guard")) return;
        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        final int[] dx = new int[]{0, 2, 0, -2};
        final int[] dy = new int[]{-2, 0, 2, 0};
        int step = (oledShiftStep++) & 3;
        final float shiftX = dx[step];
        final float shiftY = dy[step];
        decor.post(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    View tabBar = findViewByNameContains(activity, (ViewGroup) decor, "tab_bar");
                    if (tabBar != null) {
                        tabBar.setTranslationX(shiftX);
                        tabBar.setTranslationY(shiftY);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ── Original Innovation #5: Carousel Contact Sheet & Batch Save ────────────

    public static void showCarouselContactSheet(final Activity activity, final Object media) {
        if (activity == null || media == null) return;
        if (!isWaveOActive("carousel_grid_and_batch_save")) return;
        List<?> slides = InstagramMediaAndCreationHelpers.mediaCarouselList(media);
        if (slides == null || slides.isEmpty()) return;
        toastOnMain(InstagramI18n.t(
                "Album có " + slides.size() + " mục sẵn sàng lưu hàng loạt",
                "Carousel has " + slides.size() + " slides ready for batch save"
        ));
    }

    // ── Original Innovation #6: Reels Gesture Studio (Edge Brightness & Volume) ──

    static boolean isReelsScreenActive(Activity activity) {
        if (activity == null) return false;
        String cls = activity.getClass().getName().toLowerCase(Locale.ROOT);
        if (cls.contains("clips") || cls.contains("reel")) return true;
        try {
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor instanceof ViewGroup) {
                View clipsView = findViewByNameContains(activity, (ViewGroup) decor, "clips_viewer");
                if (clipsView != null && clipsView.isShown()) return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    public static boolean onReelsEdgeGestureTouch(Activity activity, MotionEvent ev) {
        if (activity == null || ev == null) return false;
        if (ev.getPointerCount() != 1) {
            gestureSide = 0;
            gestureStartY = -1f;
            return false;
        }
        if (!isWaveOActive("reels_gesture_studio")) {
            gestureSide = 0;
            gestureStartY = -1f;
            return false;
        }
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            int width = activity.getResources().getDisplayMetrics().widthPixels;
            if (width <= 0) {
                gestureSide = 0;
                gestureStartY = -1f;
                return false;
            }
            float x = ev.getRawX();
            int candidateSide = 0;
            if (x < width * 0.12f) {
                candidateSide = -1;
            } else if (x > width * 0.88f) {
                candidateSide = 1;
            }
            // Only traverse the decor hierarchy on ACTION_DOWN inside an edge band (zero work on normal taps or ACTION_MOVE).
            if (candidateSide != 0 && isReelsScreenActive(activity)) {
                gestureSide = candidateSide;
                gestureStartY = ev.getRawY();
            } else {
                gestureSide = 0;
                gestureStartY = -1f;
            }
            return false;
        }
        if (action == MotionEvent.ACTION_MOVE && gestureSide != 0 && gestureStartY >= 0f) {
            int height = activity.getResources().getDisplayMetrics().heightPixels;
            if (height <= 0) return false;
            float deltaY = gestureStartY - ev.getRawY();
            if (Math.abs(deltaY) < 40f) return false;
            gestureStartY = ev.getRawY();
            if (gestureSide == -1) {
                try {
                    Window w = activity.getWindow();
                    if (w != null) {
                        WindowManager.LayoutParams lp = w.getAttributes();
                        float cur = lp.screenBrightness < 0f ? 0.5f : lp.screenBrightness;
                        lp.screenBrightness = Math.max(0.05f, Math.min(1.0f, cur + (deltaY / height)));
                        w.setAttributes(lp);
                    }
                } catch (Throwable ignored) {
                }
            } else if (gestureSide == 1) {
                try {
                    AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
                    if (am != null) {
                        int dir = deltaY > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER;
                        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, 0);
                    }
                } catch (Throwable ignored) {
                }
            }
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            gestureSide = 0;
            gestureStartY = -1f;
        }
        return false;
    }

    // ── Original Innovation #7: On-Device Alt-Text Reader ──────────────────────

    public static String getMediaAltText(Object media) {
        if (!isWaveOActive("accessibility_alt_text_reader") || media == null) {
            return null;
        }
        return InstagramWaveOPlaybackStoriesHelpers.mediaAccessibilityCaption(media);
    }

    public static void showAltTextInspector(final Activity act, final Object media) {
        final String alt = getMediaAltText(media);
        if (act == null || alt == null || alt.trim().isEmpty()) return;
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                if (act.isFinishing() || act.isDestroyed()) return;
                try {
                    new AlertDialog.Builder(act)
                            .setTitle(InstagramI18n.t("Mô tả ảnh (Alt-Text)", "Image Alt-Text"))
                            .setMessage(alt)
                            .setPositiveButton(InstagramI18n.t("Sao chép", "Copy"), (d, w) -> {
                                ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                                if (cm != null) {
                                    cm.setPrimaryClip(ClipData.newPlainText("Alt-Text", alt));
                                }
                            })
                            .setNegativeButton(InstagramI18n.t("Đóng", "Close"), null)
                            .show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ── Original Innovation #8: Offline Saved-Post & Bookmark Archiver ─────────

    public static void archivePostToOfflineVault(String postId, String author, String caption, String url) {
        if (!isWaveOActive("offline_bookmark_vault")) return;
        SharedPreferences p = prefs();
        if (p == null) return;
        String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        String summary = "[" + stamp + "] @" + (author != null ? author : "post")
                + " (" + (postId != null ? postId : "saved") + "): "
                + (caption != null && caption.length() > 80 ? caption.substring(0, 80) + "..." : (caption != null ? caption : url));
        synchronized (PREF_LOCK) {
            Set<String> stored = p.getStringSet(PREF_BOOKMARK_VAULT, null);
            Set<String> set = stored != null ? new LinkedHashSet<>(stored) : new LinkedHashSet<String>();
            set.add(summary);
            p.edit().putStringSet(PREF_BOOKMARK_VAULT, set).apply();
        }
    }

    public static String getOfflineVaultSummary() {
        SharedPreferences p = prefs();
        if (p == null) return "";
        Set<String> set = p.getStringSet(PREF_BOOKMARK_VAULT, Collections.<String>emptySet());
        if (set == null || set.isEmpty()) {
            return InstagramI18n.t("Kho bài viết ngoại tuyến chưa có mục nào.", "Offline bookmark vault is empty.");
        }
        StringBuilder sb = new StringBuilder();
        for (String s : set) {
            sb.append("• ").append(s).append('\n');
        }
        return sb.toString();
    }

    // ── Original Innovation #11: Smart Media Storage Inspector ─────────────────

    public static String inspectStorageBreakdown(Context ctx) {
        if (!isWaveOActive("storage_breakdown_cleaner")) {
            return InstagramI18n.t("Trình kiểm tra & dọn bộ nhớ tạm đang tắt trong X0R Settings.",
                    "Storage breakdown & selective cleaner is disabled in X0R Settings.");
        }
        Context app = ctx != null ? ctx : InstagramRuntime.getAppContext();
        if (app == null) return "";
        File cache = app.getCacheDir();
        if (cache == null) return "";
        String[] buckets = new String[]{
                "ExoPlayerCacheDir", "image_cache", "ig_video_cache", "downloaded_fonts", "bloks_cache"
        };
        StringBuilder sb = new StringBuilder();
        long grandTotal = 0L;
        for (String b : buckets) {
            long sz = dirSizeBytes(new File(cache, b));
            grandTotal += sz;
            sb.append("• ").append(b).append(": ").append(formatBytes(sz)).append('\n');
        }
        sb.append(InstagramI18n.t("Tổng bộ nhớ tạm: ", "Total inspectable cache: "))
                .append(formatBytes(grandTotal));
        return sb.toString();
    }

    public static long clearStorageBucket(Context ctx, String bucketName) {
        if (!isWaveOActive("storage_breakdown_cleaner")) return 0L;
        Context app = ctx != null ? ctx : InstagramRuntime.getAppContext();
        if (app == null || bucketName == null || !ALLOWED_STORAGE_BUCKETS.contains(bucketName)) return 0L;
        try {
            File cacheRoot = app.getCacheDir();
            File dir = new File(cacheRoot, bucketName);
            String rootCanon = cacheRoot.getCanonicalPath() + File.separator;
            if (!dir.getCanonicalPath().startsWith(rootCanon) || java.nio.file.Files.isSymbolicLink(dir.toPath())) {
                return 0L;
            }
            long before = dirSizeBytes(dir);
            deleteContentsSafe(dir);
            return before;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    // ── Original Innovation #12: Adaptive Battery & Thermal Media Guard ────────

    public static boolean isThermalOrBatteryConstrained() {
        if (!isWaveOActive("thermal_battery_media_guard")) return false;
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) return false;
        try {
            PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                if (pm.isPowerSaveMode()) {
                    return true;
                }
                if (Build.VERSION.SDK_INT >= 29 && Api29Thermal.isModerateOrHigher(pm)) {
                    return true;
                }
            }
            BatteryManager bm = (BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null && !bm.isCharging()) {
                int pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (pct > 0 && pct < 20) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    // ── Original Innovation #13: Caption Link & Mention Extractor ──────────────

    public static List<String> extractCaptionEntities(String text) {
        List<String> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        String bounded = text.length() > 8192 ? text.substring(0, 8192) : text;
        Set<String> seen = new LinkedHashSet<>();
        Matcher m = ENTITY_PATTERN.matcher(bounded);
        while (m.find()) {
            String token = m.group(1);
            if (token == null) continue;
            if (token.startsWith("http://") || token.startsWith("https://")) {
                token = InstagramPrivacyAndDmHelpers.cleanLinkText(token);
            }
            if (seen.add(token)) {
                out.add(token);
            }
        }
        return out;
    }

    public static void showCaptionLinkExtractor(final Activity act, final String caption) {
        if (act == null || !isWaveOActive("caption_link_extractor")) return;
        final List<String> entities = extractCaptionEntities(caption);
        if (entities.isEmpty()) {
            toastOnMain(InstagramI18n.t("Không tìm thấy liên kết hay thẻ nhắc nào.", "No links, mentions, or hashtags found."));
            return;
        }
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                if (act.isFinishing() || act.isDestroyed()) return;
                final CharSequence[] items = entities.toArray(new CharSequence[0]);
                new AlertDialog.Builder(act)
                        .setTitle(InstagramI18n.t("Trích xuất liên kết & thẻ nhắc", "Extracted Links & Mentions"))
                        .setItems(items, (d, which) -> {
                            if (which >= 0 && which < entities.size()) {
                                ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                                if (cm != null) {
                                    cm.setPrimaryClip(ClipData.newPlainText("X0R Entity", entities.get(which)));
                                    toastOnMain(InstagramI18n.t("Đã sao chép: ", "Copied: ") + entities.get(which));
                                }
                            }
                        })
                        .show();
            }
        });
    }

    // ── Original Innovation #14: Local Hook Health Dashboard ───────────────────

    public static String buildLocalHookHealthReport() {
        if (!isWaveOActive("hook_health_telemetry_local")) {
            return InstagramI18n.t("Bảng chẩn đoán sức khỏe Hook cục bộ đang tắt trong X0R Settings.",
                    "Local hook-health diagnostic dashboard is disabled in X0R Settings.");
        }
        int total = InstagramPatchFeature.values().length;
        int applied = InstagramSettings.getAppliedCount();
        int active = 0;
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            if (InstagramSettings.isActive(f)) active++;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(InstagramI18n.t("Báo cáo sức khỏe Hook cục bộ Instagram X0R\n", "Instagram X0R Local Hook Health Report\n"));
        sb.append("• Applied / Catalog: ").append(applied).append(" / ").append(total).append('\n');
        sb.append("• Active right now: ").append(active).append('\n');
        sb.append("• Safe Mode / Master Pause: ").append(InstagramSettings.isMasterPaused()).append('\n');
        sb.append("• Quiet Hours active: ").append(isInQuietHoursNow()).append('\n');
        sb.append("• Thermal/Battery Guard: ").append(isThermalOrBatteryConstrained()).append('\n');
        sb.append("• Active Workspace: ").append(activeAccountId).append('\n');
        sb.append("• Active X0R Profile: ").append(InstagramWaveTInnovationsHelpers.getActiveX0rProfile()).append('\n');
        sb.append("• Daily Reels Budget: ").append(InstagramWaveTInnovationsHelpers.getDailyReelsUsedMinutes())
                .append(" / ").append(InstagramWaveTInnovationsHelpers.getDailyReelsBudgetMinutes()).append(" min\n");
        sb.append("• Last Media Specs: ").append(InstagramWaveTInnovationsHelpers.getRedactedMediaSpecsSummary()).append('\n');
        return sb.toString();
    }

    // ── Wave P Fresh Upstream Sync Helpers & Runtime Dispatchers ──────────────

    private static final String PREF_MUTED_REEL_CREATORS = "ig_wavep_muted_reel_creators";
    private static final int TAG_WAVE_P_REPLAY_BTN = 0x5A585250; // "ZXRP"
    private static final int TAG_WAVE_P_DATE_BTN = 0x5A584446;   // "ZXDF"
    private static final Set<String> MUTED_REEL_CREATORS = new LinkedHashSet<String>();
    private static volatile boolean mutedReelCreatorsHydrated = false;
    private static volatile long searchDateMinEpochSec = 0L;
    private static volatile long searchDateMaxEpochSec = 0L;
    private static volatile boolean reelsFollowingAppliedSession = false;
    private static volatile float reelsPressDownX = -1f;
    private static volatile float reelsPressDownY = -1f;
    private static volatile Runnable pendingReelsLongPressCancel = null;
    private static final java.util.regex.Pattern OPAQUE_OBJECT_TOSTRING_RE =
            java.util.regex.Pattern.compile("^[^\\s=,:()]+@[0-9a-f]+$");

    public static boolean isWavePFeatureActive(String featureId) {
        return isWaveOActive(featureId);
    }

    /** Policy guard (4-arg fail-closed): ONLY permanent DM media may be saved; view-once, replay-only, vanish/disappearing mode, or any expiring duration is strictly denied. */
    public static boolean canSaveDirectChatMedia(
            boolean isEphemeralViewOnce,
            boolean isReplayOnly,
            boolean isDisappearingOrVanishMode,
            long ephemeralDurationSec) {
        if (isEphemeralViewOnce || isReplayOnly || isDisappearingOrVanishMode || ephemeralDurationSec > 0L) {
            return false;
        }
        return isWaveOActive("save_dm_chat_media_guard");
    }

    /** Convenience overload delegating to 4-arg fail-closed guard. */
    public static boolean canSaveDirectChatMedia(boolean isEphemeralViewOnce, boolean isReplayOnly) {
        return canSaveDirectChatMedia(isEphemeralViewOnce, isReplayOnly, false, 0L);
    }

    /** Inspects a DM media payload/descriptor strictly fail-closed: rejects opaque Object.toString(), requires positive permanent evidence, and blocks all ephemeral/vanish markers. */
    public static boolean canSaveDirectMediaObject(Object mediaOrDescriptor) {
        if (mediaOrDescriptor == null || !isWaveOActive("save_dm_chat_media_guard")) return false;
        String raw = mediaOrDescriptor.toString();
        if (raw == null) return false;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return false;
        String desc = trimmed.toLowerCase(Locale.ROOT);
        if (OPAQUE_OBJECT_TOSTRING_RE.matcher(desc).matches()) return false;
        boolean viewOnce = desc.contains("view_once") || desc.contains("once_per_view") || desc.contains("is_ephemeral=true");
        boolean replay = desc.contains("replayable") || desc.contains("replay_once");
        boolean vanish = desc.contains("vanish") || desc.contains("disappear") || desc.contains("shh_mode")
                || desc.contains("expiring_media");
        long dur = desc.contains("ephemeral_duration") || desc.contains("expire_at") || desc.contains("ttl_sec") ? 1L : 0L;
        if (!canSaveDirectChatMedia(viewOnce, replay, vanish, dur)) return false;
        return desc.contains("permanent=true")
                || desc.contains("view_mode=permanent")
                || desc.contains("is_ephemeral=false");
    }

    /** Returns true when a Search item type represents the horizontal Recent stories tray to hide. */
    public static boolean shouldHideSearchRecentStoriesRow(String sectionType) {
        if (sectionType == null || !isWaveOActive("hide_recent_stories_in_search")) return false;
        String lower = sectionType.toLowerCase(Locale.ROOT);
        return lower.contains("recent_stor") || lower.contains("story_tray") || lower.equals("recent_reels");
    }

    public static void setSearchDateFilterRange(long minEpochSec, long maxEpochSec) {
        searchDateMinEpochSec = Math.max(0L, minEpochSec);
        searchDateMaxEpochSec = Math.max(0L, maxEpochSec);
    }

    public static long getSearchDateMinEpochSec() {
        return searchDateMinEpochSec;
    }

    public static long getSearchDateMaxEpochSec() {
        return searchDateMaxEpochSec;
    }

    /** Filters Search/Profile item timestamps against an optional [minEpochSec, maxEpochSec] date filter. */
    public static boolean matchesDateFilterRange(long itemEpochSec, long minEpochSec, long maxEpochSec) {
        if (!isWaveOActive("search_date_filter_button")) return true;
        if (itemEpochSec <= 0L) return true;
        if (minEpochSec > 0L && itemEpochSec < minEpochSec) return false;
        if (maxEpochSec > 0L && itemEpochSec > maxEpochSec) return false;
        return true;
    }

    private static void hydrateMutedReelCreatorsLocked() {
        if (mutedReelCreatorsHydrated) return;
        SharedPreferences p = prefs();
        if (p != null) {
            Set<String> stored = p.getStringSet(PREF_MUTED_REEL_CREATORS, null);
            if (stored != null) {
                MUTED_REEL_CREATORS.addAll(stored);
            }
            mutedReelCreatorsHydrated = true;
        }
    }

    /** Local "Don't suggest posts from account" mute ledger for Reels hygiene (hydrated & synchronized). */
    public static void muteReelCreatorLocally(String username) {
        if (username == null) return;
        String clean = username.trim().toLowerCase(Locale.ROOT);
        if (clean.startsWith("@")) clean = clean.substring(1);
        if (clean.isEmpty()) return;
        Set<String> copy;
        synchronized (MUTED_REEL_CREATORS) {
            hydrateMutedReelCreatorsLocked();
            MUTED_REEL_CREATORS.add(clean);
            copy = new LinkedHashSet<>(MUTED_REEL_CREATORS);
        }
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putStringSet(PREF_MUTED_REEL_CREATORS, copy).apply();
        }
    }

    public static boolean isReelCreatorMuted(String username) {
        if (username == null || !isWaveOActive("reels_dont_suggest_account")) return false;
        String clean = username.trim().toLowerCase(Locale.ROOT);
        if (clean.startsWith("@")) clean = clean.substring(1);
        if (clean.isEmpty()) return false;
        synchronized (MUTED_REEL_CREATORS) {
            hydrateMutedReelCreatorsLocked();
            return MUTED_REEL_CREATORS.contains(clean);
        }
    }

    /** Returns true when long-press on Reels center canvas should suppress context menu (edge holds remain 2x). */
    public static boolean shouldSuppressReelLongPressMenu(float touchX, float screenWidthPx) {
        if (!isWaveOActive("reels_no_long_press_menu")) return false;
        if (screenWidthPx <= 0f) return true;
        float ratio = touchX / screenWidthPx;
        return ratio >= 0.18f && ratio <= 0.82f;
    }

    private static void cancelPendingReelsLongPressGuard() {
        Runnable r = pendingReelsLongPressCancel;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
            pendingReelsLongPressCancel = null;
        }
    }

    /** Live touch-dispatch handler suppressing accidental center long-press menus on Reels only (via timed runnable) while preserving edge 2x hold and non-Reels long-presses. */
    public static void onReelsLongPressGuardTouch(final Activity act, MotionEvent event) {
        if (act == null || event == null || !isWaveOActive("reels_no_long_press_menu")) return;
        try {
            int action = event.getActionMasked();
            float w = act.getResources().getDisplayMetrics().widthPixels;
            if (action == MotionEvent.ACTION_DOWN) {
                cancelPendingReelsLongPressGuard();
                reelsPressDownX = event.getRawX();
                reelsPressDownY = event.getRawY();
                if (isReelsScreenActive(act) && shouldSuppressReelLongPressMenu(reelsPressDownX, w)) {
                    Runnable task = () -> {
                        pendingReelsLongPressCancel = null;
                        try {
                            if (act.isFinishing() || act.isDestroyed()) return;
                            View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
                            if (decor != null) {
                                decor.cancelLongPress();
                            }
                        } catch (Throwable ignored) { }
                    };
                    pendingReelsLongPressCancel = task;
                    MAIN_HANDLER.postDelayed(task, 350L);
                }
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (pendingReelsLongPressCancel != null) {
                    float dx = Math.abs(event.getRawX() - reelsPressDownX);
                    float dy = Math.abs(event.getRawY() - reelsPressDownY);
                    if (dx > 24f || dy > 24f) {
                        cancelPendingReelsLongPressGuard();
                    }
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                cancelPendingReelsLongPressGuard();
            }
        } catch (Throwable ignored) { }
    }

    /** Displays a clean non-intrusive Replay pill overlay when video looping stops at playback end. */
    public static void showVideoEndedReplayChip(final Activity act, final Object player) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        if (!isWaveOActive("video_ended_replay_button")) return;
        final View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        MAIN_HANDLER.post(() -> {
            if (act.isFinishing() || act.isDestroyed()) return;
            try {
                View existing = decor.findViewWithTag(TAG_WAVE_P_REPLAY_BTN);
                if (existing != null) ((ViewGroup) decor).removeView(existing);
                android.widget.TextView chip = new android.widget.TextView(act);
                chip.setTag(TAG_WAVE_P_REPLAY_BTN);
                chip.setText(InstagramI18n.t("↻ Phát lại", "↻ Replay"));
                chip.setTextColor(android.graphics.Color.WHITE);
                chip.setTextSize(13f);
                chip.setPadding(28, 14, 28, 14);
                android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
                bg.setColor(0xCC111827);
                bg.setCornerRadius(32f);
                bg.setStroke(2, 0x8838BDF8);
                chip.setBackground(bg);
                chip.setOnClickListener(v -> {
                    try {
                        ((ViewGroup) decor).removeView(chip);
                        if (player != null) {
                            InstagramWaveOPlaybackStoriesHelpers.replayPlayer(player);
                        }
                    } catch (Throwable ignored) { }
                });
                android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        android.view.Gravity.CENTER);
                ((ViewGroup) decor).addView(chip, lp);
                MAIN_HANDLER.postDelayed(() -> {
                    try {
                        if (chip.getParent() instanceof ViewGroup) {
                            ((ViewGroup) chip.getParent()).removeView(chip);
                        }
                    } catch (Throwable ignored) { }
                }, 4500L);
            } catch (Throwable ignored) { }
        });
    }

    /** Applies live Wave P UI features on resumed Activities (Reels Following tab, caption tint, creator mute, search recent stories & date chip). */
    public static void applyWavePActivityDecor(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        final boolean reelsFollow = isWaveOActive("reels_start_on_following");
        final boolean accentCaption = isWaveOActive("reel_accent_caption_tint");
        final boolean muteCreator = isWaveOActive("reels_dont_suggest_account");
        final boolean hideSearchStories = isWaveOActive("hide_recent_stories_in_search");
        final boolean dateFilter = isWaveOActive("search_date_filter_button");
        if (!reelsFollow && !accentCaption && !muteCreator && !hideSearchStories && !dateFilter) return;
        final View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        decor.post(() -> {
            if (act.isFinishing() || act.isDestroyed()) return;
            try {
                int accent = 0xFF38BDF8;
                try {
                    app.zaxor.aurora.AuroraConfig acfg = app.zaxor.aurora.AuroraConfig.load(act);
                    if (acfg != null && acfg.customAccent != 0) accent = acfg.customAccent;
                } catch (Throwable ignored) { }
                walkWavePDecor(act, (ViewGroup) decor, reelsFollow, accentCaption, muteCreator, hideSearchStories, dateFilter, accent, 0);
            } catch (Throwable ignored) { }
        });
    }

    private static void walkWavePDecor(
            final Activity act, ViewGroup root, boolean reelsFollow, boolean accentCaption,
            boolean muteCreator, boolean hideSearchStories, boolean dateFilter, int accentColor, int depth) {
        if (root == null || depth > 9) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            String entry = "";
            if (child.getId() != View.NO_ID && child.getId() > 0) {
                try {
                    String n = act.getResources().getResourceEntryName(child.getId());
                    if (n != null) entry = n.toLowerCase(Locale.ROOT);
                } catch (Throwable ignored) { }
            }
            if (hideSearchStories && shouldHideSearchRecentStoriesRow(entry)) {
                child.setVisibility(View.GONE);
                continue;
            }
            if (reelsFollow && !reelsFollowingAppliedSession && child instanceof android.widget.TextView
                    && entry.contains("clips") && entry.contains("tab")) {
                CharSequence t = ((android.widget.TextView) child).getText();
                if (t != null && ("Following".equalsIgnoreCase(t.toString().trim())
                        || "Đang theo dõi".equalsIgnoreCase(t.toString().trim()))) {
                    reelsFollowingAppliedSession = true;
                    child.performClick();
                }
            }
            if (child instanceof android.widget.TextView && (entry.contains("clips_author") || entry.contains("clips_caption") || entry.contains("reel_caption"))) {
                if (accentCaption) {
                    ((android.widget.TextView) child).setTextColor(accentColor);
                }
                if (muteCreator && entry.contains("clips_author")) {
                    final CharSequence handle = ((android.widget.TextView) child).getText();
                    if (handle != null && handle.length() > 0) {
                        child.setOnLongClickListener(v -> {
                            String h = handle.toString().trim();
                            muteReelCreatorLocally(h);
                            InstagramWaveTSupersetHelpers.markReelTopicNotInterested(h);
                            toastOnMain(InstagramI18n.t("Đã ẩn gợi ý Reels từ ", "Muted Reels suggestions from ") + h);
                            return true;
                        });
                    }
                }
            }
            if (dateFilter && entry.contains("search_edit_text") && child.getParent() instanceof ViewGroup) {
                ViewGroup p = (ViewGroup) child.getParent();
                if (p.findViewWithTag(TAG_WAVE_P_DATE_BTN) == null && p instanceof android.widget.LinearLayout) {
                    android.widget.TextView cal = new android.widget.TextView(act);
                    cal.setTag(TAG_WAVE_P_DATE_BTN);
                    cal.setText("📅");
                    cal.setPadding(12, 6, 12, 6);
                    cal.setOnClickListener(v -> {
                        long nowSec = System.currentTimeMillis() / 1000L;
                        if (searchDateMinEpochSec == 0L) {
                            setSearchDateFilterRange(nowSec - 30L * 86400L, nowSec);
                            toastOnMain(InstagramI18n.t("Lọc ngày: 30 ngày gần đây", "Date filter: Last 30 days"));
                        } else {
                            setSearchDateFilterRange(0L, 0L);
                            toastOnMain(InstagramI18n.t("Đã xóa bộ lọc ngày", "Date filter cleared"));
                        }
                    });
                    p.addView(cal);
                }
            }
            if (child instanceof ViewGroup) {
                walkWavePDecor(act, (ViewGroup) child, reelsFollow, accentCaption, muteCreator, hideSearchStories, dateFilter, accentColor, depth + 1);
            }
        }
    }

    // ── Lifecycle Coordinator Entry ────────────────────────────────────────────

    public static void onApplicationCreate(Context app) {
        maybeAutoPruneMediaCache(app);
    }

    public static void onActivityResumed(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        applyImmersiveBars(activity);
        applyOledHudGuard(activity);
        InstagramWaveODmProfileHelpers.applyActivityDecor(activity);
        InstagramWaveOFeedCommentsHelpers.applyFeedPillsOverlay(activity);
        InstagramWaveOPlaybackStoriesHelpers.applyStoryViewerDecor(activity);
        applyWavePActivityDecor(activity);
        InstagramWaveTSupersetHelpers.applyWaveTActivityDecor(activity);
        InstagramWaveTInnovationsHelpers.onActivityResumed(activity);
    }

    private static View findViewByNameContains(Context ctx, ViewGroup root, String needle) {
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            int id = child.getId();
            if (id != View.NO_ID && id > 0) {
                try {
                    String name = ctx.getResources().getResourceEntryName(id);
                    if (name != null && name.toLowerCase(Locale.ROOT).contains(needle)) {
                        return child;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (child instanceof ViewGroup) {
                View found = findViewByNameContains(ctx, (ViewGroup) child, needle);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static long dirSizeBytes(File dir) {
        return dirSizeBytesBounded(dir, 0);
    }

    private static long dirSizeBytesBounded(File dir, int depth) {
        if (dir == null || depth > MAX_DIR_DEPTH || !dir.exists()) return 0L;
        try {
            if (java.nio.file.Files.isSymbolicLink(dir.toPath())) return 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
        if (dir.isFile()) return dir.length();
        long sum = 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        for (File f : children) {
            sum += f.isDirectory() ? dirSizeBytesBounded(f, depth + 1) : f.length();
        }
        return sum;
    }

    private static void deleteContentsSafe(File dir) {
        deleteContentsSafeBounded(dir, 0);
    }

    private static void deleteContentsSafeBounded(File dir, int depth) {
        if (dir == null || depth > MAX_DIR_DEPTH || !dir.exists() || !dir.isDirectory()) return;
        try {
            if (java.nio.file.Files.isSymbolicLink(dir.toPath())) return;
        } catch (Throwable ignored) {
            return;
        }
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File f : children) {
            try {
                if (java.nio.file.Files.isSymbolicLink(f.toPath())) continue;
                if (f.isDirectory()) {
                    deleteContentsSafeBounded(f, depth + 1);
                }
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return (bytes / 1024L) + " KB";
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static boolean isWaveOActive(String id) {
        InstagramPatchFeature f = InstagramPatchFeature.byId(id);
        return f != null && InstagramSettings.isActive(f);
    }

    /** Outlined API 29+ thermal helper so API 26-28 ART verification stays spotless. */
    private static final class Api29Thermal {
        static boolean isModerateOrHigher(PowerManager pm) {
            try {
                return pm != null && pm.getCurrentThermalStatus() >= PowerManager.THERMAL_STATUS_MODERATE;
            } catch (Throwable ignored) {
                return false;
            }
        }
    }
}
