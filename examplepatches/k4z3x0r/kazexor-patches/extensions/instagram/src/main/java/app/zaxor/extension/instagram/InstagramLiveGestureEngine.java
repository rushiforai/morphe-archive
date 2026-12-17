/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramLiveGestureEngine.java
// Java / Android API 26+ / Real Window.Callback Pinch-Zoom, Gesture Guards, Reels Quota, External Browser & Shake-to-Hub

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Clean-room live runtime engine operating purely on public Android API 26+ primitives
 * (Window.Callback, ScaleGestureDetector, SensorManager, PackageManager, Resource Entry Names):
 * - Real Pinch-to-Zoom on media views
 * - Real Double-Tap Like & Swipe-to-Camera gesture blockers
 * - Real Reels Vertical Scroll Lock / Session Quota enforcement
 * - Real External Browser redirect from Instagram's BrowserLiteInMainProcessIGActivity
 * - Real Shake-to-Open Aurora Control Hub
 * - Real Pro Media HUD & Real Resource-Name View-Tree Declutter + Built-in Icon Switcher
 */
public final class InstagramLiveGestureEngine {

    private static final String TAG_PRO_HUD = "kazexor_ig_pro_hud";
    private static final String DEFAULT_HUD_VERSION = "459.0";
    private static final float SHAKE_THRESHOLD_G = 2.65f;
    private static final long SHAKE_WINDOW_MS = 850L;

    private static volatile String cachedHudVersion;

    private static volatile SensorEventListener activeShakeListener;
    private static volatile WeakReference<Activity> activeShakeActivity;
    private static volatile long lastShakeMs = 0L;
    private static volatile int shakeHits = 0;

    private InstagramLiveGestureEngine() {}

    /**
     * Redirects Instagram's in-app browser activities to the device's default external browser
     * when {@code EXTERNAL_BROWSER_SHARE_DOMAIN} is active. Returns true if redirected.
     */
    public static boolean interceptInAppBrowserIfEnabled(Activity activity) {
        if (activity == null || !InstagramSettings.isFeatureActive(InstagramPatchFeature.EXTERNAL_BROWSER_SHARE_DOMAIN)) {
            return false;
        }
        String cls = activity.getClass().getName();
        if (!cls.contains("BrowserLiteInMainProcessIGActivity")
                && !cls.contains("InstantExperiencesBrowserActivity")) {
            return false;
        }
        try {
            Intent src = activity.getIntent();
            if (src == null) return false;
            Uri uri = src.getData();
            if (uri == null) {
                String extra = src.getStringExtra("BrowserLiteIntent.EXTRA_URI");
                if (extra == null) extra = src.getStringExtra("url");
                if (extra != null && extra.startsWith("http")) uri = Uri.parse(extra);
            }
            if (uri == null || uri.getScheme() == null) return false;
            String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
            if (!"http".equals(scheme) && !"https".equals(scheme)) return false;

            String cleaned = InstagramHooks.stripTrackingParams(uri.toString());
            Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleaned));
            ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(ext);
            activity.finish();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Wraps the activity Window.Callback once for real touch/pinch/gesture interception. */
    public static void installWindowTouchProxy(final Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        Window.Callback current = w.getCallback();
        if (current == null || current instanceof GestureCallbackProxy) return;
        w.setCallback(new GestureCallbackProxy(activity, current));
    }

    /** Registers lightweight accelerometer shake listener while activity is foregrounded. */
    public static void resumeShakeDetector(final Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.AUTO_ECO_CACHE_PRO_HUD)) {
            pauseShakeDetector(activity);
            return;
        }
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            pauseShakeDetector(activity);
            activeShakeActivity = new WeakReference<>(activity);
            activeShakeListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    if (event == null || event.values == null || event.values.length < 3) return;
                    float gx = event.values[0] / SensorManager.GRAVITY_EARTH;
                    float gy = event.values[1] / SensorManager.GRAVITY_EARTH;
                    float gz = event.values[2] / SensorManager.GRAVITY_EARTH;
                    double gForce = Math.sqrt(gx * gx + gy * gy + gz * gz);
                    if (gForce < SHAKE_THRESHOLD_G) return;
                    long now = SystemClock.uptimeMillis();
                    if (now - lastShakeMs > SHAKE_WINDOW_MS) {
                        shakeHits = 1;
                    } else {
                        shakeHits++;
                    }
                    lastShakeMs = now;
                    if (shakeHits >= 2) {
                        shakeHits = 0;
                        Activity act = activeShakeActivity != null ? activeShakeActivity.get() : null;
                        if (act != null && !act.isFinishing()) {
                            act.runOnUiThread(() -> InstagramSettingsDialog.show(act));
                        }
                    }
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(activeShakeListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {
        }
    }

    public static void pauseShakeDetector(Activity activity) {
        if (activeShakeListener == null || activity == null) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm != null) {
                sm.unregisterListener(activeShakeListener);
            }
        } catch (Throwable ignored) {
        } finally {
            activeShakeListener = null;
        }
    }

    /** Resolves short major.minor host version dynamically from PackageInfo with "459.0" fallback. */
    public static String resolveHudVersionLabel(Context ctx) {
        String cached = cachedHudVersion;
        if (cached != null && !cached.isEmpty()) return cached;
        if (ctx == null) return DEFAULT_HUD_VERSION;
        try {
            PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            String raw = pi != null && pi.versionName != null ? pi.versionName.trim() : "";
            if (!raw.isEmpty()) {
                String[] parts = raw.split("\\.");
                String shortVer = parts.length >= 2 ? (parts[0] + "." + parts[1]) : raw;
                cachedHudVersion = shortVer;
                return shortVer;
            }
        } catch (Throwable ignored) {
        }
        return DEFAULT_HUD_VERSION;
    }

    /** Attaches or removes the corner Pro Media HUD (Hz / Eco / SDR / Active count). */
    public static void syncProMediaHud(Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        View existing = decor.findViewWithTag(TAG_PRO_HUD);
        boolean active = InstagramSettings.isFeatureActive(InstagramPatchFeature.AUTO_ECO_CACHE_PRO_HUD);
        if (!active) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        String mode = InstagramSettings.isFeatureActive(InstagramPatchFeature.FORCE_SDR_ANTI_HDR) ? "SDR" : "HDR";
        String eco = InstagramFeedAndUiApexEngine.isLowBatteryEcoTriggered(activity) ? "ECO" : "120Hz";
        String ver = resolveHudVersionLabel(activity);
        String text = String.format(Locale.US, "%s • %s • %s • %d/%d",
                ver, eco, mode, InstagramSettings.activeCount(), InstagramSettings.appliedCount());
        if (existing instanceof TextView) {
            ((TextView) existing).setText(text);
            return;
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        TextView hud = new TextView(activity);
        hud.setTag(TAG_PRO_HUD);
        hud.setText(text);
        hud.setTextColor(0xFFE2E8F0);
        hud.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.2f);
        hud.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hud.setClickable(false);
        hud.setFocusable(false);
        hud.setPadding(Math.round(8 * dp), Math.round(4 * dp), Math.round(8 * dp), Math.round(4 * dp));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xAA0B0F17);
        bg.setCornerRadius(10 * dp);
        bg.setStroke(Math.max(1, Math.round(dp * 0.7f)), 0x44E1306C);
        hud.setBackground(bg);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.topMargin = Math.round(36 * dp);
        lp.leftMargin = Math.round(12 * dp);
        decor.addView(hud, lp);
    }

    /**
     * Real resource-entry-name View-Tree declutter pass (ZERO hardcoded hex IDs).
     * Inspects actual Instagram 458.0.0.58.163 view resource entry names and applies
     * live visibility & custom Home header text.
     */
    public static void applyResourceNameDeclutterPass(Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        walkAndApplyDeclutter(activity, (ViewGroup) w.getDecorView(), 0);
    }

    private static void walkAndApplyDeclutter(Activity activity, ViewGroup group, int depth) {
        if (group == null || depth > 14) return;
        int count = Math.min(group.getChildCount(), 48);
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null) continue;
            int id = child.getId();
            if (id != View.NO_ID) {
                String entry = resolveEntryName(activity, id);
                if (entry != null) {
                    if (shouldHideResourceEntry(entry)) {
                        child.setVisibility(View.GONE);
                        continue;
                    }
                    if (child instanceof TextView
                            && InstagramSettings.isFeatureActive(InstagramPatchFeature.CUSTOM_BRANDING_LIKE_FX_IOS)
                            && ("action_bar_title".equals(entry) || "action_bar_title_textview".equals(entry))) {
                        String custom = InstagramDeclutterAndLayoutEngine.getCustomHomeHeaderText();
                        CharSequence cur = ((TextView) child).getText();
                        if (cur != null && "Instagram".equalsIgnoreCase(cur.toString().trim())
                                && !"Instagram".equals(custom)) {
                            ((TextView) child).setText(custom);
                        }
                    }
                }
            }
            if (child instanceof ViewGroup) {
                walkAndApplyDeclutter(activity, (ViewGroup) child, depth + 1);
            }
        }
    }

    /** Pure deterministic mapping from Instagram 458.0.0.58.163 resource entry names to live declutter switches. */
    public static boolean shouldHideResourceEntry(String entryName) {
        if (entryName == null || entryName.isEmpty()) return false;
        String e = entryName.toLowerCase(Locale.ROOT);

        // Chat-Only Minimalist Mode: hide Feed, Explore, Reels & Creation tabs
        if (InstagramSystemAndChatEngine.isChatOnlyModeActive()
                && ("feed_tab".equals(e) || "clips_tab".equals(e) || "search_tab".equals(e) || "creation_tab".equals(e))) {
            return true;
        }
        // Reels Tab Declutter
        if (InstagramHooks.shouldHideReelsTab() && "clips_tab".equals(e)) {
            return true;
        }
        // Meta AI Surface Purge (verified 458.0.0.58.163 IDs)
        if (InstagramHooks.shouldHideMetaAi()
                && (e.contains("direct_ai_agents_entry_point")
                || e.contains("direct_biz_ai_upsell")
                || e.contains("ai_rewrite_button"))) {
            return true;
        }
        // Nav Bar & Notes Tray Customizer + Atomic Notes/Instants Hiders
        if ((InstagramSettings.isFeatureActive(InstagramPatchFeature.NAVBAR_NOTES_CUSTOMIZER)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_NOTES_TRAY_INBOX)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_INSTANTS_SHELF))
                && (e.contains("notes_tray") || e.contains("inbox_notes") || e.contains("instants_tray"))) {
            return true;
        }
        // Granular Surface Hider + Atomic Surface Hiders (verified 458.0.0.58.163 IDs)
        if ((InstagramDeclutterAndLayoutEngine.isSurfaceHidden("highlights")
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_PROFILE_HIGHLIGHTS))
                && e.contains("highlights_reel_tray")) {
            return true;
        }
        if ((InstagramDeclutterAndLayoutEngine.isSurfaceHidden("profile_counts")
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_PROFILE_FOLLOWER_COUNTS))
                && (e.contains("profile_header_followers") || e.contains("profile_header_following"))) {
            return true;
        }
        if ((InstagramDeclutterAndLayoutEngine.isSurfaceHidden("stories_tray")
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_STORIES_TRAY_HOME))
                && e.contains("reel_tray")) {
            return true;
        }
        // Granular Button Hider + Atomic Button Hiders (verified 458.0.0.58.163 IDs)
        if ((InstagramDeclutterAndLayoutEngine.isButtonHidden("story_reply_box")
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_STORY_REPLY_COMPOSER))
                && ("reel_viewer_message_composer".equals(e) || "reel_viewer_message_composer_container".equals(e))) {
            return true;
        }
        if ((InstagramDeclutterAndLayoutEngine.isButtonHidden("like_btn")
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_FEED_LIKE_BUTTONS))
                && e.contains("row_feed_button_like")) {
            return true;
        }
        if ((InstagramDeclutterAndLayoutEngine.isButtonHidden("save_btn")
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_FEED_SAVE_BUTTONS))
                && e.contains("row_feed_button_save")) {
            return true;
        }
        if ((InstagramDeclutterAndLayoutEngine.isButtonHidden("share_btn")
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_POST_SHARE_BUTTON))
                && e.contains("row_feed_button_share")) {
            return true;
        }
        if ((InstagramDeclutterAndLayoutEngine.isButtonHidden("repost_btn")
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_POST_REPOST_BUTTON))
                && e.contains("row_feed_button_repost")) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_NOTES_ON_AVATARS)
                && (e.contains("pog_note_bubble") || e.contains("friend_map_banner"))) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_REELS_SAVE_BUTTON)
                && e.contains("clips_save_button")) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_REELS_COMMENT_BAR)
                && e.contains("clips_comment_bar")) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.HIDE_DM_INBOX_SEARCH_BAR)
                && e.contains("direct_inbox_search")) {
            return true;
        }
        return false;
    }

    private static final String MAIN_LAUNCHER_ACTIVITY = "com.instagram.android.activity.MainTabActivity";
    private static final String[] BUILTIN_ICON_ALIASES = {
            "kpop", "floral", "flame", "slime", "neon", "metal", "haruko", "felipe"
    };

    /** Switches Instagram's real built-in launcher icon alias without duplicating the default launcher icon. */
    public static boolean switchBuiltInLauncherIcon(Context ctx, String aliasSuffix) {
        if (ctx == null || aliasSuffix == null) return false;
        String target = aliasSuffix.trim().toLowerCase(Locale.ROOT);
        boolean restoreDefault = target.isEmpty() || "default".equals(target);
        String matchedAlias = null;
        if (!restoreDefault) {
            for (String a : BUILTIN_ICON_ALIASES) {
                if (a.equals(target)) {
                    matchedAlias = a;
                    break;
                }
            }
            if (matchedAlias == null) return false;
        }
        try {
            PackageManager pm = ctx.getPackageManager();
            String pkg = ctx.getPackageName();
            ComponentName mainCn = new ComponentName(pkg, MAIN_LAUNCHER_ACTIVITY);
            if (restoreDefault) {
                // Enable default launcher first so the app icon never disappears if a subsequent call throws.
                pm.setComponentEnabledSetting(mainCn, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
                for (String a : BUILTIN_ICON_ALIASES) {
                    pm.setComponentEnabledSetting(
                            new ComponentName(pkg, MAIN_LAUNCHER_ACTIVITY + "." + a),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP);
                }
            } else {
                // Enable chosen alias first, then disable MainTabActivity and other aliases to prevent duplicate icons.
                pm.setComponentEnabledSetting(
                        new ComponentName(pkg, MAIN_LAUNCHER_ACTIVITY + "." + matchedAlias),
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                        PackageManager.DONT_KILL_APP);
                pm.setComponentEnabledSetting(mainCn, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                for (String a : BUILTIN_ICON_ALIASES) {
                    if (!a.equals(matchedAlias)) {
                        pm.setComponentEnabledSetting(
                                new ComponentName(pkg, MAIN_LAUNCHER_ACTIVITY + "." + a),
                                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                                PackageManager.DONT_KILL_APP);
                    }
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void openLauncherIconSwitcherDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        final String[] aliases = {"default", "neon", "flame", "floral", "kpop", "metal", "slime", "haruko", "felipe"};
        final String[] labels = {
            vi ? "Mặc Định (Gốc)" : "Default (Classic)",
            "Neon Glow", "Flame Gradient", "Floral Bloom", "Kpop Prism",
            "Chrome Metal", "Slime Acid", "Haruko Artist", "Felipe Artist"
        };
        new android.app.AlertDialog.Builder(activity)
                .setTitle(vi ? "Đổi Logo Ứng Dụng Instagram" : "Switch Instagram App Logo")
                .setItems(labels, (d, which) -> {
                    boolean ok = switchBuiltInLauncherIcon(activity, aliases[which]);
                    Toast.makeText(activity,
                            ok ? (vi ? "Đã đổi logo: " + labels[which] : "Switched logo: " + labels[which])
                                    : (vi ? "Không thể đổi logo trên launcher này" : "Could not switch logo on this launcher"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static String resolveEntryName(Context ctx, int resId) {
        try {
            return ctx.getResources().getResourceEntryName(resId);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class GestureCallbackProxy implements Window.Callback {
        private final WeakReference<Activity> actRef;
        private final Window.Callback delegate;
        private final ScaleGestureDetector scaleDetector;
        private float currentScale = 1.0f;
        private long lastTapMs = 0L;
        private float lastTapX = 0f;
        private float lastTapY = 0f;
        private float downX = 0f;
        private float downY = 0f;
        private boolean suppressCurrentGesture = false;

        private void cancelDelegateGesture(MotionEvent source) {
            MotionEvent cancel = MotionEvent.obtain(source);
            try {
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                delegate.dispatchTouchEvent(cancel);
            } finally {
                cancel.recycle();
            }
        }

        GestureCallbackProxy(Activity activity, Window.Callback delegate) {
            this.actRef = new WeakReference<>(activity);
            this.delegate = delegate;
            this.scaleDetector = new ScaleGestureDetector(activity, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector detector) {
                    if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.PINCH_ZOOM_FULLRES_VIEWER)) {
                        return false;
                    }
                    Activity a = actRef.get();
                    if (a == null) return false;
                    View content = a.findViewById(android.R.id.content);
                    if (content == null) return false;
                    currentScale = Math.max(1.0f, Math.min(3.0f, currentScale * detector.getScaleFactor()));
                    content.setScaleX(currentScale);
                    content.setScaleY(currentScale);
                    return true;
                }
            });
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            Activity a = actRef.get();
            if (a != null && event != null) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    suppressCurrentGesture = false;
                } else if (suppressCurrentGesture) {
                    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        suppressCurrentGesture = false;
                    }
                    return true;
                }

                // 1) Real Pinch-to-Zoom
                if (InstagramSettings.isFeatureActive(InstagramPatchFeature.PINCH_ZOOM_FULLRES_VIEWER)) {
                    scaleDetector.onTouchEvent(event);
                    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        if (currentScale > 1.01f) {
                            currentScale = 1.0f;
                            View content = a.findViewById(android.R.id.content);
                            if (content != null) {
                                content.animate().scaleX(1.0f).scaleY(1.0f).setDuration(160L).start();
                            }
                        }
                    }
                }

                // 2) Real Double-Tap Like Blocker & Swipe-to-Camera Guard
                boolean blockDoubleTap = (InstagramSettings.isFeatureActive(InstagramPatchFeature.GESTURE_GUARDS_NO_DOUBLETAP)
                        || InstagramSettings.isFeatureActive(InstagramPatchFeature.DISABLE_DOUBLETAP_LIKE))
                        && !(a.getCurrentFocus() instanceof EditText);
                boolean blockSwipeCam = InstagramSettings.isFeatureActive(InstagramPatchFeature.GESTURE_GUARDS_NO_DOUBLETAP)
                        || InstagramSettings.isFeatureActive(InstagramPatchFeature.DISABLE_SWIPE_TO_CAMERA);
                if (blockDoubleTap || blockSwipeCam) {
                    float dp = a.getResources().getDisplayMetrics().density;
                    if (action == MotionEvent.ACTION_DOWN) {
                        downX = event.getX();
                        downY = event.getY();
                        if (blockDoubleTap) {
                            long now = SystemClock.uptimeMillis();
                            float dx = Math.abs(downX - lastTapX);
                            float dy = Math.abs(downY - lastTapY);
                            if (now - lastTapMs < 280L && dx < 48f * dp && dy < 48f * dp) {
                                lastTapMs = 0L;
                                suppressCurrentGesture = true;
                                return true; // Consume entire 2nd tap gesture cleanly (blocks double-tap like)
                            }
                            lastTapMs = now;
                            lastTapX = downX;
                            lastTapY = downY;
                        }
                    } else if (blockSwipeCam && action == MotionEvent.ACTION_MOVE) {
                        if (downX < 36f * dp && (event.getX() - downX) > 48f * dp) {
                            suppressCurrentGesture = true;
                            cancelDelegateGesture(event);
                            return true; // Cancel & block left-edge swipe-to-camera cleanly
                        }
                    }
                }

                // 3) Real Reels Scroll Lock / Session Quota
                if (InstagramSettings.isFeatureActive(InstagramPatchFeature.REELS_SCROLL_LOCK_QUOTA)
                        || InstagramSettings.isFeatureActive(InstagramPatchFeature.SINGLE_REEL_SCROLL_LOCK)
                        || InstagramSettings.isFeatureActive(InstagramPatchFeature.SESSION_REELS_QUOTA_LIMITER)) {
                    if (action == MotionEvent.ACTION_DOWN) {
                        downY = event.getY();
                    } else if (action == MotionEvent.ACTION_UP) {
                        float dy = downY - event.getY();
                        float dp = a.getResources().getDisplayMetrics().density;
                        String actName = a.getClass().getName().toLowerCase(Locale.ROOT);
                        if (dy > 140f * dp && (actName.contains("clips") || actName.contains("main"))) {
                            if (InstagramMediaAndPlaybackEngine.recordReelAndCheckLock()) {
                                Toast.makeText(a,
                                        InstagramSettings.isVietnamese()
                                                ? "Đã đạt hạn mức Reels phiên này (Conscious Gate)"
                                                : "Reels session quota reached (Conscious Gate)",
                                        Toast.LENGTH_SHORT).show();
                                cancelDelegateGesture(event);
                                return true;
                            }
                        }
                    }
                }
            }
            return delegate.dispatchTouchEvent(event);
        }

        @Override public boolean dispatchKeyEvent(KeyEvent event) { return delegate.dispatchKeyEvent(event); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return delegate.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return delegate.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return delegate.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return delegate.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return delegate.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return delegate.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return delegate.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return delegate.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return delegate.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { delegate.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return delegate.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return delegate.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return delegate.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { delegate.onActionModeFinished(mode); }
    }
}
