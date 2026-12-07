package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.Notification;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.SystemClock;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Appearance, AMOLED Pure Black, Liquid Glass Tab Bar, High Refresh Rate, Night Dimmer,
 * Navigation Tab Filtering, Reels Pager Controls, Conscious Scroll Gate, Offline Usage Insights,
 * and Clean Notification Grouping for Instagram X0R.
 *
 * Hardened guarantees:
 * - Zero RenderEffect blur over Conscious Gate warning text (crisp readability).
 * - Persisted daily usage (yyyyMMdd) + 15-minute Conscious Gate snooze.
 * - Reversible SCREEN_REFRESH_RATE (resets preferredDisplayModeId = 0) and LIQUID_GLASS_TAB_BAR.
 * - Static void notification helpers (zero register type widening or check-cast VerifyErrors).
 * - Static void setKeepScreenOn(View, boolean) bridge (zero ConstZero register clobbering).
 */
public final class InstagramAppearanceAndSystemHelpers {
    private static final int NIGHT_DIMMER_TAG = 0x5A584E44;   // "ZXND"
    private static final int CONSCIOUS_GATE_TAG = 0x5A584347; // "ZXCG"
    private static final int TAB_BAR_ORIG_BG_TAG = 0x5A585442; // "ZXTB"
    private static final int TAB_BAR_ORIG_EL_TAG = 0x5A585445; // "ZXTE"
    private static final int HEADER_ORIG_TXT_TAG = 0x5A584844; // "ZXHD"
    private static final int AMOLED_ORIG_BARS_TAG = 0x5A58414D; // "ZXAM"
    private static final long CONSCIOUS_SNOOZE_MS = 15L * 60_000L;
    private static final long TAP_TO_PLAY_WINDOW_MS = 1500L;
    private static final long DOUBLE_BACK_EXIT_WINDOW_MS = 2000L;

    private static volatile long foregroundSessionStartElapsedMs = 0L;
    private static volatile long consciousSnoozedUntilElapsedMs = 0L;
    private static volatile long lastUserTapElapsedMs = 0L;
    private static volatile long lastBackPressElapsedMs = 0L;

    // Tracks viewers that were automatically unmuted so onPause restores mute cleanly
    private static final Set<Object> AUTO_UNMUTED_VIEWERS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<Object, Boolean>()));

    // Exact Instagram accent blues (RGB without alpha) replaced when Accent Color Studio is active
    private static final int[] IG_ACCENT_BLUE_RGBS = new int[]{
            0x0095F6, 0x4A5DF9, 0x3897F0, 0x85A1FF, 0x00376B, 0x5851DB, 0x1877F2, 0x0064E0, 0x3797EF
    };

    private InstagramAppearanceAndSystemHelpers() {
    }

    private static long nowElapsed() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    // ── 1. True AMOLED Pure Black (Compose + Reversible Activity Window) ───────

    public static long composeBlack(long original) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.AMOLED_PURE_BLACK)) {
            return original;
        }
        return 0xFF00000000000000L;
    }

    public static void applyAmoledThemeStyle(Activity activity) {
        if (activity == null || !InstagramSettings.isActive(InstagramPatchFeature.AMOLED_PURE_BLACK)) {
            return;
        }
        try {
            int styleId = activity.getResources().getIdentifier("X0rAmoledOverlay", "style", activity.getPackageName());
            if (styleId != 0) {
                activity.getTheme().applyStyle(styleId, true);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applyAmoledOverlay(Context ctx) {
        if (!(ctx instanceof Activity)) {
            return;
        }
        Window win = ((Activity) ctx).getWindow();
        if (win == null) {
            return;
        }
        View decor = win.getDecorView();
        boolean active = InstagramSettings.isActive(InstagramPatchFeature.AMOLED_PURE_BLACK);
        if (active) {
            if (decor != null && decor.getTag(AMOLED_ORIG_BARS_TAG) == null) {
                decor.setTag(AMOLED_ORIG_BARS_TAG, new Object[]{
                        decor.getBackground(),
                        Integer.valueOf(win.getStatusBarColor()),
                        Integer.valueOf(win.getNavigationBarColor())
                });
            }
            win.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            win.setNavigationBarColor(Color.BLACK);
            win.setStatusBarColor(Color.BLACK);
        } else if (decor != null) {
            Object saved = decor.getTag(AMOLED_ORIG_BARS_TAG);
            if (saved instanceof Object[]) {
                Object[] arr = (Object[]) saved;
                if (arr.length == 3) {
                    win.setBackgroundDrawable(arr[0] instanceof Drawable ? (Drawable) arr[0] : null);
                    if (arr[1] instanceof Integer) {
                        win.setStatusBarColor((Integer) arr[1]);
                    }
                    if (arr[2] instanceof Integer) {
                        win.setNavigationBarColor((Integer) arr[2]);
                    }
                }
                decor.setTag(AMOLED_ORIG_BARS_TAG, null);
            }
        }
    }

    public static int filterAmoledColor(int color) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.AMOLED_PURE_BLACK)) {
            return color;
        }
        int rgb = color & 0x00FFFFFF;
        int alpha = color & 0xFF000000;
        if (rgb == 0x0C1014 || rgb == 0x121212 || rgb == 0x1C1E21 || rgb == 0x262626 || rgb == 0x212328) {
            return alpha; // pure black with original alpha
        }
        return color;
    }

    public static int tintAccentColor(int argb) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.ACCENT_COLOR_STUDIO)) {
            return argb;
        }
        int rgb = argb & 0x00FFFFFF;
        for (int target : IG_ACCENT_BLUE_RGBS) {
            if (rgb == target) {
                int customRgb = InstagramSettings.getAccentColorInt() & 0x00FFFFFF;
                return (argb & 0xFF000000) | customRgb;
            }
        }
        return argb;
    }

    // ── 2. Force SDR Display Mode ──────────────────────────────────────────────

    public static void setColorMode(Window window, int mode) {
        if (window == null) {
            return;
        }
        int safeMode = mode;
        if (InstagramSettings.isActive(InstagramPatchFeature.FORCE_SDR_DISPLAY)) {
            safeMode = 0; // ActivityInfo.COLOR_MODE_DEFAULT (SDR)
        }
        if (Build.VERSION.SDK_INT >= 26) {
            window.setColorMode(safeMode);
        }
    }

    // ── 3. Reversible High Refresh Rate Lock ───────────────────────────────────

    @SuppressWarnings("deprecation")
    public static void applyRefreshRate(Activity activity) {
        if (activity == null) {
            return;
        }
        Window win = activity.getWindow();
        if (win == null) {
            return;
        }
        try {
            WindowManager.LayoutParams lp = win.getAttributes();
            if (!InstagramSettings.isActive(InstagramPatchFeature.SCREEN_REFRESH_RATE)) {
                if (lp.preferredDisplayModeId != 0) {
                    lp.preferredDisplayModeId = 0;
                    win.setAttributes(lp);
                }
                return;
            }
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) {
                return;
            }
            Display.Mode best = null;
            Display.Mode current = display.getMode();
            int curW = current != null ? current.getPhysicalWidth() : 0;
            int curH = current != null ? current.getPhysicalHeight() : 0;
            for (Display.Mode m : display.getSupportedModes()) {
                if (curW > 0 && (m.getPhysicalWidth() != curW || m.getPhysicalHeight() != curH)) {
                    continue;
                }
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            if (best != null && lp.preferredDisplayModeId != best.getModeId()) {
                lp.preferredDisplayModeId = best.getModeId();
                win.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    // ── 4. Reversible AMOLED Night Dimmer & Blue-Light Filter ──────────────────

    public static void applyNightDimmer(Activity activity) {
        if (activity == null) {
            return;
        }
        Window win = activity.getWindow();
        if (win == null) {
            return;
        }
        View decor = win.getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(NIGHT_DIMMER_TAG);
        boolean active = InstagramSettings.isActive(InstagramPatchFeature.AMOLED_NIGHT_DIMMER);
        int alpha = InstagramSettings.getNightDimmerAlpha();
        if (!active || alpha <= 0) {
            if (existing != null) {
                root.removeView(existing);
            }
            return;
        }
        int tint = Color.argb(alpha, 28, 12, 0);
        if (existing != null) {
            existing.setBackgroundColor(tint);
            return;
        }
        View overlay = new View(activity);
        overlay.setTag(NIGHT_DIMMER_TAG);
        overlay.setBackgroundColor(tint);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        root.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    // ── 5. Reversible Liquid Glass Bottom Tab Bar ──────────────────────────────

    public static boolean shouldForceTextureView(boolean original) {
        if (InstagramSettings.isActive(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR)) {
            return true;
        }
        return original;
    }

    public static void applyLiquidGlassToTabBar(Activity activity) {
        if (activity == null) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) {
            return;
        }
        int tabBarId = activity.getResources().getIdentifier("tab_bar", "id", activity.getPackageName());
        if (tabBarId == 0) {
            return;
        }
        View tabBar = decor.findViewById(tabBarId);
        if (tabBar == null) {
            return;
        }
        if (!InstagramSettings.isActive(InstagramPatchFeature.LIQUID_GLASS_TAB_BAR)) {
            if (tabBar.getTag(TAB_BAR_ORIG_EL_TAG) instanceof Float) {
                Object origBg = tabBar.getTag(TAB_BAR_ORIG_BG_TAG);
                tabBar.setBackground(origBg instanceof Drawable ? (Drawable) origBg : null);
                tabBar.setElevation((Float) tabBar.getTag(TAB_BAR_ORIG_EL_TAG));
                tabBar.setTag(TAB_BAR_ORIG_BG_TAG, null);
                tabBar.setTag(TAB_BAR_ORIG_EL_TAG, null);
            }
            return;
        }
        if (!(tabBar.getTag(TAB_BAR_ORIG_EL_TAG) instanceof Float)) {
            tabBar.setTag(TAB_BAR_ORIG_BG_TAG, tabBar.getBackground());
            tabBar.setTag(TAB_BAR_ORIG_EL_TAG, tabBar.getElevation());
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        GradientDrawable glass = new GradientDrawable();
        glass.setShape(GradientDrawable.RECTANGLE);
        glass.setCornerRadius(24f * dp);
        glass.setColor(0xCC0D1322);
        glass.setStroke((int) Math.max(1f, dp), 0x33FFFFFF);
        tabBar.setBackground(glass);
        tabBar.setElevation(8f * dp);
    }

    // ── 6. Reversible Custom Home Header Title ─────────────────────────────────

    public static void maybeReplaceHomeHeader(Activity activity) {
        if (activity == null) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) {
            return;
        }
        int titleId = activity.getResources().getIdentifier("action_bar_title", "id", activity.getPackageName());
        if (titleId == 0) {
            return;
        }
        View v = decor.findViewById(titleId);
        if (!(v instanceof TextView)) {
            return;
        }
        TextView tv = (TextView) v;
        if (!InstagramSettings.isActive(InstagramPatchFeature.CUSTOM_HOME_HEADER)) {
            Object orig = tv.getTag(HEADER_ORIG_TXT_TAG);
            if (orig instanceof CharSequence) {
                tv.setText((CharSequence) orig);
                tv.setTag(HEADER_ORIG_TXT_TAG, null);
            }
            return;
        }
        String custom = InstagramSettings.getCustomHomeHeader();
        if (custom != null && !custom.isEmpty()) {
            if (tv.getTag(HEADER_ORIG_TXT_TAG) == null) {
                tv.setTag(HEADER_ORIG_TXT_TAG, tv.getText());
            }
            tv.setText(custom);
        }
    }

    // ── 7. Bottom Navigation Tabs & Startup Tab ────────────────────────────────

    private static volatile List<?> lastFilteredTabs = null;

    @SuppressWarnings("unchecked")
    public static List filterTabs(List original) {
        if (original == null || InstagramSettings.isMasterPaused()) {
            return original;
        }
        boolean chatOnly = InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE);
        boolean hideReels = InstagramSettings.isActive(InstagramPatchFeature.DISABLE_REELS_COMPLETELY);
        boolean customTabs = InstagramSettings.isActive(InstagramPatchFeature.CUSTOMIZE_NAV_TABS);
        if (!chatOnly && !hideReels && !customTabs) {
            return original;
        }
        Set<String> hidden = new HashSet<>();
        if (customTabs) {
            for (String token : InstagramSettings.getHiddenTabsCsv().split(",")) {
                String clean = token.trim().toLowerCase(Locale.US);
                if (!clean.isEmpty()) {
                    hidden.add(clean);
                }
            }
        }
        ArrayList<Object> out = new ArrayList<>();
        for (Object tab : original) {
            if (tab == null) {
                continue;
            }
            String name = tab.toString().toLowerCase(Locale.US);
            if (chatOnly && !name.contains("direct") && !name.contains("profile")) {
                continue;
            }
            if (hideReels && (name.contains("clips") || name.contains("reel"))) {
                continue;
            }
            if (customTabs && matchesAnyTabToken(name, hidden)) {
                continue;
            }
            out.add(tab);
        }
        List<?> result = out.isEmpty() ? original : out;
        lastFilteredTabs = result;
        return result;
    }

    private static boolean matchesAnyTabToken(String tabName, Set<String> hidden) {
        for (String h : hidden) {
            if (tabName.contains(h)) {
                return true;
            }
        }
        return false;
    }

    public static Object startTab(Object chosen) {
        if (InstagramSettings.isMasterPaused()) {
            return chosen;
        }
        String desired = null;
        if (InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE)) {
            desired = "direct";
        } else if (InstagramSettings.isActive(InstagramPatchFeature.CUSTOMIZE_NAV_TABS)) {
            String pref = InstagramSettings.getDefaultTab();
            if (pref != null && !pref.isEmpty() && !"feed".equals(pref)) {
                desired = pref;
            }
        }
        if (desired == null) {
            return chosen;
        }
        List<?> tabs = lastFilteredTabs;
        if (tabs != null) {
            for (Object tab : tabs) {
                if (tab != null && tab.toString().toLowerCase(Locale.US).contains(desired)) {
                    return tab;
                }
            }
        }
        return chosen;
    }

    // ── 8. Reels Pager, Story Swipe-Up & Safe Keep-Screen-On Bridge ────────────

    public static void onReelPager(Object viewPager2) {
        if (viewPager2 == null) {
            return;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.DISABLE_ENDLESS_REELS_SCROLL)
                || InstagramSettings.isActive(InstagramPatchFeature.DISABLE_REELS_COMPLETELY)) {
            try {
                Method m = viewPager2.getClass().getMethod("setUserInputEnabled", boolean.class);
                m.invoke(viewPager2, false);
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean isEndlessScrollBlocked() {
        return InstagramSettings.isActive(InstagramPatchFeature.DISABLE_ENDLESS_REELS_SCROLL)
                || InstagramSettings.isActive(InstagramPatchFeature.DISABLE_REELS_COMPLETELY);
    }

    public static boolean isStorySwipeUpBlocked() {
        return InstagramSettings.isActive(InstagramPatchFeature.DISABLE_STORY_SWIPE_UP);
    }

    /**
     * Static void replacement for View.setKeepScreenOn(boolean).
     * When KEEP_SCREEN_ON_VIDEO is enabled, keeps playback surfaces awake; when disabled, allows screen sleep.
     */
    public static void setKeepScreenOnBridge(View view, boolean keepOn) {
        if (view == null) {
            return;
        }
        boolean finalKeep = InstagramSettings.isActive(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO) && keepOn;
        view.setKeepScreenOn(finalKeep);
    }

    public static void onKeepScreenOnHelper(Window window, boolean keepAwake) {
        if (window == null) {
            return;
        }
        if (!InstagramSettings.isActive(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO)) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else if (keepAwake) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
    }

    // ── 8b. Wave 2 Playback, Gesture, Sound, Profile & System Controls ────────

    public static boolean shouldHoldStoryAdvance() {
        return InstagramSettings.isActive(InstagramPatchFeature.STOP_STORY_AUTO_ADVANCE);
    }

    public static boolean filterVideoLooping(boolean requestedLoop) {
        if (requestedLoop && InstagramSettings.isActive(InstagramPatchFeature.STOP_VIDEO_LOOPING)) {
            return false;
        }
        return requestedLoop;
    }

    public static boolean filterVideoAutoplay(boolean allowed) {
        if (allowed && InstagramSettings.isActive(InstagramPatchFeature.DISABLE_VIDEO_AUTOPLAY)) {
            return false;
        }
        return allowed;
    }

    public static void onTouchDispatch(MotionEvent event) {
        if (event == null) {
            return;
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP) {
            lastUserTapElapsedMs = nowElapsed();
        }
    }

    public static boolean shouldHoldAutoplayStart(String reason) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.DISABLE_VIDEO_AUTOPLAY)) {
            return false;
        }
        if (reason != null) {
            String low = reason.toLowerCase(Locale.US);
            if (low.contains("resume") || low.contains("seek") || low.contains("retry")
                    || low.contains("tapped") || low.contains("click") || low.contains("user")) {
                return false;
            }
        }
        return (nowElapsed() - lastUserTapElapsedMs) > TAP_TO_PLAY_WINDOW_MS;
    }

    public static boolean shouldBlockDoubleTapLike() {
        return InstagramSettings.isActive(InstagramPatchFeature.DISABLE_DOUBLE_TAP_LIKE);
    }

    public static Object filterDoubleTapAction(Object action) {
        if (action != null && InstagramSettings.isActive(InstagramPatchFeature.DISABLE_DOUBLE_TAP_LIKE)) {
            return null;
        }
        return action;
    }

    public static boolean shouldStartWithSound() {
        if (!InstagramSettings.isActive(InstagramPatchFeature.START_MEDIA_WITH_SOUND)) {
            return false;
        }
        try {
            Context ctx = InstagramRuntime.getAppContext();
            if (ctx == null) {
                return true;
            }
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) {
                return true;
            }
            return am.getRingerMode() == AudioManager.RINGER_MODE_NORMAL
                    && am.getStreamVolume(AudioManager.STREAM_MUSIC) > 0;
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean onMediaSoundOpened(Object viewer, boolean wasSoundOn) {
        if (!shouldStartWithSound()) {
            return wasSoundOn;
        }
        if (!wasSoundOn && viewer != null) {
            AUTO_UNMUTED_VIEWERS.add(viewer);
        }
        return true;
    }

    public static boolean onMediaSoundPaused(Object viewer, boolean isSoundOn) {
        if (viewer == null) {
            return false;
        }
        if (!isSoundOn) {
            // Respect user's manual mute so resuming does not forcibly unmute again
            AUTO_UNMUTED_VIEWERS.remove(viewer);
            return false;
        }
        return AUTO_UNMUTED_VIEWERS.contains(viewer);
    }

    public static boolean shouldRestoreSoundOnResume(Object viewer) {
        return viewer != null && AUTO_UNMUTED_VIEWERS.contains(viewer) && shouldStartWithSound();
    }

    // Patch-filled stub for ProfileActionBar button icon drawable resource ID
    public static int profileButtonIconId(Object button) {
        return 0;
    }

    @SuppressWarnings("unchecked")
    public static List filterProfileActionButtons(List buttons) {
        if (buttons == null || buttons.isEmpty()
                || !InstagramSettings.isActive(InstagramPatchFeature.HIDE_PROFILE_THREADS_BUTTON)) {
            return buttons;
        }
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) {
            return buttons;
        }
        try {
            ArrayList<Object> kept = new ArrayList<>(buttons.size());
            boolean removed = false;
            for (Object btn : buttons) {
                if (btn == null) {
                    continue;
                }
                int iconId = profileButtonIconId(btn);
                if (iconId != 0) {
                    try {
                        String entry = ctx.getResources().getResourceEntryName(iconId);
                        if (entry != null && entry.startsWith("instagram_app_threads")) {
                            removed = true;
                            continue;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                kept.add(btn);
            }
            return removed ? kept : buttons;
        } catch (Throwable ignored) {
            return buttons;
        }
    }

    public static boolean shouldHideThreadsButton() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_PROFILE_THREADS_BUTTON);
    }

    public static void setRequestedOrientationBridge(Activity activity, int orientation) {
        if (activity == null) {
            return;
        }
        int target = orientation;
        if (InstagramSettings.isActive(InstagramPatchFeature.ALLOW_LANDSCAPE_SPLIT_SCREEN)) {
            if (orientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    || orientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    || orientation == ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
                    || orientation == ActivityInfo.SCREEN_ORIENTATION_LOCKED) {
                target = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
            }
        }
        activity.setRequestedOrientation(target);
    }

    public static boolean performHapticBridge(View view, int feedbackConstant) {
        if (view == null) {
            return false;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.DISABLE_HAPTICS)) {
            return false;
        }
        return view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticBridgeFlags(View view, int feedbackConstant, int flags) {
        if (view == null) {
            return false;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.DISABLE_HAPTICS)) {
            return false;
        }
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    private static boolean hasActiveFragmentBackStack(Activity activity) {
        if (activity == null) {
            return false;
        }
        try {
            Method getFm = activity.getClass().getMethod("getSupportFragmentManager");
            Object fm = getFm.invoke(activity);
            if (fm != null) {
                Method getCount = fm.getClass().getMethod("getBackStackEntryCount");
                Object count = getCount.invoke(fm);
                if (count instanceof Integer && (Integer) count > 0) {
                    return true;
                }
                Method getFragments = fm.getClass().getMethod("getFragments");
                Object frags = getFragments.invoke(fm);
                if (frags instanceof List) {
                    for (Object f : (List<?>) frags) {
                        if (f == null) {
                            continue;
                        }
                        try {
                            Method isVis = f.getClass().getMethod("isVisible");
                            if (!Boolean.TRUE.equals(isVis.invoke(f))) {
                                continue;
                            }
                            Method getChildFm = f.getClass().getMethod("getChildFragmentManager");
                            Object cfm = getChildFm.invoke(f);
                            if (cfm != null) {
                                Object cCount = cfm.getClass().getMethod("getBackStackEntryCount").invoke(cfm);
                                if (cCount instanceof Integer && (Integer) cCount > 0) {
                                    return true;
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean shouldConsumeBackExit(Activity activity) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.DOUBLE_BACK_EXIT)) {
            return false;
        }
        // Let normal Fragment back-stack navigation pass straight through on single-Activity Instagram screens
        if (hasActiveFragmentBackStack(activity)) {
            return false;
        }
        long now = nowElapsed();
        long prev = lastBackPressElapsedMs;
        if (prev > 0L && (now - prev) <= DOUBLE_BACK_EXIT_WINDOW_MS) {
            lastBackPressElapsedMs = 0L;
            return false;
        }
        lastBackPressElapsedMs = now;
        if (activity != null) {
            try {
                Toast.makeText(
                        activity,
                        InstagramI18n.t("Nhấn Quay lại lần nữa để thoát", "Press Back again to exit"),
                        Toast.LENGTH_SHORT
                ).show();
            } catch (Throwable ignored) {
            }
        }
        return true;
    }

    // ── 9. Clean Notification Grouping (Void Helpers — Zero Type Widening!) ────

    public static void applyNotificationBuilder(Notification.Builder builder) {
        if (builder == null || !InstagramSettings.isActive(InstagramPatchFeature.FORCE_NOTIFICATION_GROUPING)) {
            return;
        }
        try {
            String mode = InstagramSettings.getNotificationGroupMode();
            builder.setGroup("unified".equals(mode) ? "zaxor_instagram_unified" : "zaxor_instagram_account");
        } catch (Throwable ignored) {
        }
    }

    public static void applyCompatNotificationBuilder(Object compatBuilder) {
        if (compatBuilder == null || !InstagramSettings.isActive(InstagramPatchFeature.FORCE_NOTIFICATION_GROUPING)) {
            return;
        }
        try {
            Method setGroup = compatBuilder.getClass().getMethod("setGroup", String.class);
            String mode = InstagramSettings.getNotificationGroupMode();
            setGroup.invoke(compatBuilder, "unified".equals(mode) ? "zaxor_instagram_unified" : "zaxor_instagram_account");
        } catch (Throwable ignored) {
        }
    }

    public static void beforeNotify(Notification notification) {
        // Notification grouping is applied at builder stage; keep hook side-effect free and type-safe.
    }

    // ── 10. Offline Usage Insights & Crisp Non-Blurred Conscious Scroll Gate ───

    public static void onActivityForegroundResumed(Activity activity) {
        boolean trackUsage = InstagramSettings.isActive(InstagramPatchFeature.OFFLINE_USAGE_INSIGHTS)
                || InstagramSettings.isActive(InstagramPatchFeature.CONSCIOUS_SCROLL_GATE);
        if (trackUsage && foregroundSessionStartElapsedMs == 0L) {
            foregroundSessionStartElapsedMs = nowElapsed();
            InstagramSettings.addPersistedForegroundMs(0L, true);
        }
        checkConsciousGateOverlay(activity);
    }

    public static void onActivityForegroundPaused() {
        long start = foregroundSessionStartElapsedMs;
        if (start > 0L) {
            long delta = Math.max(0L, nowElapsed() - start);
            if (InstagramSettings.isActive(InstagramPatchFeature.OFFLINE_USAGE_INSIGHTS)
                    || InstagramSettings.isActive(InstagramPatchFeature.CONSCIOUS_SCROLL_GATE)) {
                InstagramSettings.addPersistedForegroundMs(delta, false);
            }
            foregroundSessionStartElapsedMs = 0L;
        }
    }

    public static long getTodayForegroundMinutes() {
        long total = InstagramSettings.getPersistedTodayMs();
        if (foregroundSessionStartElapsedMs > 0L) {
            total += Math.max(0L, nowElapsed() - foregroundSessionStartElapsedMs);
        }
        return total / 60_000L;
    }

    public static String getOfflineUsageSummary() {
        long mins = getTodayForegroundMinutes();
        int sessions = InstagramSettings.getPersistedTodaySessions();
        long lockMin = InstagramSettings.getFocusLockRemainingMinutes();
        String base = InstagramI18n.t(
                "Hôm nay: " + mins + " phút (" + sessions + " phiên) • Hạn mức tỉnh táo: "
                        + InstagramSettings.getConsciousLimitMinutes() + " phút\n"
                        + "Đã chặn phiên này: " + InstagramSettings.getAdsBlockedCount() + " quảng cáo • "
                        + InstagramSettings.getTrackersBlockedCount() + " theo dõi • "
                        + InstagramSettings.getGhostBlockedCount() + " ẩn danh • "
                        + InstagramSettings.getLinksCleanedCount() + " liên kết sạch • "
                        + InstagramSettings.getMediaSavedCount() + " tệp đã lưu",
                "Today: " + mins + " min (" + sessions + " sessions) • Conscious limit: "
                        + InstagramSettings.getConsciousLimitMinutes() + " min\n"
                        + "Blocked this session: " + InstagramSettings.getAdsBlockedCount() + " ads • "
                        + InstagramSettings.getTrackersBlockedCount() + " trackers • "
                        + InstagramSettings.getGhostBlockedCount() + " ghost • "
                        + InstagramSettings.getLinksCleanedCount() + " links cleaned • "
                        + InstagramSettings.getMediaSavedCount() + " media saved"
        );
        if (lockMin > 0L) {
            base += "\n" + InstagramI18n.t(
                    "Khóa tập trung đang bật (còn " + lockMin + " phút)",
                    "Focus Lock active (" + lockMin + " min remaining)"
            );
        }
        return base;
    }

    public static void checkConsciousGateOverlay(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        final ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(CONSCIOUS_GATE_TAG);
        boolean active = InstagramSettings.isActive(InstagramPatchFeature.CONSCIOUS_SCROLL_GATE);
        boolean snoozed = nowElapsed() < consciousSnoozedUntilElapsedMs;
        if (!active || snoozed || getTodayForegroundMinutes() < InstagramSettings.getConsciousLimitMinutes()) {
            if (existing != null) {
                root.removeView(existing);
            }
            return;
        }
        if (existing != null) {
            return;
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        final LinearLayout gate = new LinearLayout(activity);
        gate.setTag(CONSCIOUS_GATE_TAG);
        gate.setOrientation(LinearLayout.VERTICAL);
        gate.setGravity(Gravity.CENTER);
        gate.setBackgroundColor(0xEB070B16);
        gate.setPadding((int) (28 * dp), (int) (32 * dp), (int) (28 * dp), (int) (32 * dp));
        gate.setClickable(true);
        gate.setFocusable(true);

        TextView tv = new TextView(activity);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(17f);
        tv.setGravity(Gravity.CENTER);
        tv.setText(InstagramI18n.t(
                "Đã đến hạn mức tỉnh táo hôm nay (" + getTodayForegroundMinutes()
                        + " phút).\nHít thở sâu một nhịp nhé!\n\nChạm vào đây để tạm nghỉ 15 phút.",
                "Daily Conscious Limit reached (" + getTodayForegroundMinutes()
                        + " min).\nTake a mindful breath!\n\nTap here to snooze for 15 minutes."
        ));
        gate.addView(tv);
        gate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                consciousSnoozedUntilElapsedMs = nowElapsed() + CONSCIOUS_SNOOZE_MS;
                root.removeView(gate);
            }
        });
        root.addView(gate, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }
}
