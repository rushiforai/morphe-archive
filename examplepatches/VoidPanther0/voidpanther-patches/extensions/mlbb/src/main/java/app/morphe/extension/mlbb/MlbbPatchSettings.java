package app.morphe.extension.mlbb;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import java.lang.ref.WeakReference;

/**
 * Runtime switches for MLBB Morphe patches. All risky/native cheats default OFF.
 */
public final class MlbbPatchSettings {
    private static final String PREFS_NAME = "mlbb_patch_settings";

    // Stable / safe
    private static final String KEY_REFRESH_RATE = "refresh_rate";
    private static final String KEY_FIREBASE_LOGGING = "firebase_logging";
    private static final String KEY_FIREBASE_COLLECTION = "firebase_collection";
    private static final String KEY_UPDATE_PROMPT = "update_prompt";
    private static final String KEY_REPORT_BLOCK = "report_block";
    private static final String KEY_ANALYTICS_SDK_BLOCK = "analytics_sdk_block";
    private static final String KEY_INAPP_UPDATE_BLOCK = "inapp_update_block";
    private static final String KEY_KEEP_SCREEN_ON = "keep_screen_on";
    private static final String KEY_DISABLE_VIBRATION = "disable_vibration";
    private static final String KEY_BLOCK_NOTIF_REPORT = "block_notif_report";
    // Anti-detection
    private static final String KEY_DETECTION_BYPASS = "detection_bypass";
    private static final String KEY_VERIFICATION_BYPASS = "verification_bypass";
    private static final String KEY_CRASH_HANDLER_BLOCK = "crash_handler_block";
    // Native profiles (known static offsets)
    private static final String KEY_NATIVE_PROFILE_A = "native_profile_a";
    private static final String KEY_NATIVE_PROFILE_B = "native_profile_b";
    // Gameplay offsets-based (need mlbb_offsets.json / dump-matched RVAs)
    private static final String KEY_ESP_MINIMAP = "esp_minimap";
    private static final String KEY_AIMBOT = "aimbot";
    private static final String KEY_DAMAGE_BOOST = "damage_boost";
    private static final String KEY_KILL_AURA = "kill_aura";
    private static final String KEY_RADAR = "radar";
    private static final String KEY_MAPHACK = "maphack";
    private static final String KEY_DRONE_VIEW = "drone_view";
    private static final String KEY_NO_FOG = "no_fog";
    private static final String KEY_NO_COOLDOWN = "no_cooldown";
    private static final String KEY_FAST_SKILL = "fast_skill";
    private static final String KEY_ATTACK_SPEED = "attack_speed";
    private static final String KEY_MOVE_SPEED = "move_speed";
    private static final String KEY_GOD_MODE = "god_mode";
    private static final String KEY_NO_MANA = "no_mana";
    private static final String KEY_AUTO_AIM = "auto_aim";
    private static final String KEY_AUTO_SKILL = "auto_skill";
    private static final String KEY_AUTO_BASIC = "auto_basic";
    private static final String KEY_UNLOCK_SKIN_HERO = "unlock_skin_hero";
    private static final String KEY_UNLOCK_FPS = "unlock_fps";
    private static final String KEY_ANTI_AFK = "anti_afk";
    private static final String KEY_CAMERA_ZOOM = "camera_zoom";
    private static final String KEY_SHOW_ENEMY = "show_enemy";
    private static final String KEY_HIDE_NAME = "hide_name";
    private static final String KEY_BLOCK_ANTI_CHEAT_REPORT = "block_anti_cheat_report";
    private static final String KEY_BYPASS_SSL_PIN = "bypass_ssl_pin";
    private static final String KEY_DISABLE_ADS = "disable_ads";
    private static final String KEY_ENEMY_HP = "enemy_hp";
    private static final String KEY_ENEMY_OUTLINE = "enemy_outline";
    private static final String KEY_MONSTER_ESP = "monster_esp";
    private static final String KEY_HERO_ICON = "hero_icon";
    private static final String KEY_SHOW_FPS = "show_fps";
    private static final String KEY_FORCE_120FPS = "force_120fps";
    private static final String KEY_FAST_RECALL = "fast_recall";
    private static final String KEY_SUPER_REGEN = "super_regen";
    private static final String KEY_WALLHACK = "wallhack";
    private static final String KEY_TOWER_RANGE = "tower_range";
    private static final String KEY_HITBOX = "hitbox";
    private static final String KEY_MAGIC_DAMAGE = "magic_damage";
    private static final String KEY_PHYS_DAMAGE = "phys_damage";
    private static final String KEY_DEFENSE_ZERO = "defense_zero";
    private static final String KEY_RESPAWN_FAST = "respawn_fast";
    private static final String KEY_HIDE_GRASS = "hide_grass";
    private static final String KEY_SHOW_COOLDOWN_ENEMY = "show_cd_enemy";
    private static final String KEY_AUTO_RECALL_LOWHP = "auto_recall_lowhp";

    private static final String[] KEYS = {
        KEY_REFRESH_RATE, KEY_FIREBASE_LOGGING, KEY_FIREBASE_COLLECTION, KEY_UPDATE_PROMPT,
        KEY_REPORT_BLOCK, KEY_ANALYTICS_SDK_BLOCK, KEY_INAPP_UPDATE_BLOCK, KEY_KEEP_SCREEN_ON,
        KEY_DISABLE_VIBRATION, KEY_BLOCK_NOTIF_REPORT,
        KEY_DETECTION_BYPASS, KEY_VERIFICATION_BYPASS, KEY_CRASH_HANDLER_BLOCK,
        KEY_NATIVE_PROFILE_A, KEY_NATIVE_PROFILE_B, KEY_FORCE_120FPS,
        KEY_ESP_MINIMAP, KEY_RADAR, KEY_MAPHACK, KEY_SHOW_ENEMY, KEY_SHOW_COOLDOWN_ENEMY,
        KEY_AIMBOT, KEY_AUTO_AIM, KEY_AUTO_SKILL, KEY_AUTO_BASIC, KEY_KILL_AURA,
        KEY_DAMAGE_BOOST, KEY_PHYS_DAMAGE, KEY_MAGIC_DAMAGE, KEY_ATTACK_SPEED, KEY_HITBOX,
        KEY_NO_COOLDOWN, KEY_FAST_SKILL, KEY_NO_MANA,
        KEY_MOVE_SPEED, KEY_FAST_RECALL, KEY_RESPAWN_FAST, KEY_SUPER_REGEN,
        KEY_GOD_MODE, KEY_DEFENSE_ZERO,
        KEY_DRONE_VIEW, KEY_CAMERA_ZOOM, KEY_NO_FOG, KEY_HIDE_GRASS, KEY_WALLHACK, KEY_TOWER_RANGE,
        KEY_UNLOCK_SKIN_HERO, KEY_UNLOCK_FPS,
        KEY_ANTI_AFK, KEY_AUTO_RECALL_LOWHP, KEY_HIDE_NAME,
        KEY_BLOCK_ANTI_CHEAT_REPORT, KEY_DISABLE_ADS, KEY_BYPASS_SSL_PIN,
        KEY_ENEMY_HP, KEY_ENEMY_OUTLINE, KEY_MONSTER_ESP, KEY_HERO_ICON, KEY_SHOW_FPS
    };
    private static final String[] LABELS = {
        "Unlock highest refresh rate",
        "Disable Firebase Analytics logging",
        "Disable Firebase Analytics collection",
        "Disable in-app update prompt",
        "Block SDK report/crash uploads",
        "Block AnalyticsSDK hooks",
        "Block InAppUpdateManager",
        "Keep screen on (anti-idle/AFK)",
        "Disable vibration",
        "Block notification report callbacks",
        "Bypass emulator and root detection",
        "Bypass native library verification",
        "Block Java exception/crash handlers",
        "Gameplay profile A: no fog + no cull flags (static offset)",
        "Gameplay profile B: force 120 FPS cap (static offset)",
        "Force 120 FPS (profile B alias)",
        "ESP / show entities (needs offsets)",
        "Radar / map reveal (needs offsets)",
        "Map hack wide vision (needs offsets)",
        "Show enemy heroes (needs offsets)",
        "Show enemy cooldowns (needs offsets)",
        "Aimbot assist (needs offsets)",
        "Auto aim (needs offsets)",
        "Auto skill (needs offsets)",
        "Auto basic attack (needs offsets)",
        "Kill aura (needs offsets)",
        "Damage boost (needs offsets)",
        "Physical damage boost (needs offsets)",
        "Magic damage boost (needs offsets)",
        "Attack speed boost (needs offsets)",
        "Hitbox/range extend (needs offsets)",
        "No skill cooldown (needs offsets)",
        "Fast skill cast (needs offsets)",
        "No mana/energy cost (needs offsets)",
        "Move speed boost (needs offsets)",
        "Fast recall (needs offsets)",
        "Fast respawn (needs offsets)",
        "Super regen HP/mana (needs offsets)",
        "God mode / no death (needs offsets)",
        "Enemy defense zero (needs offsets)",
        "Drone/wide camera view (needs offsets)",
        "Camera zoom out (needs offsets)",
        "No fog (needs offsets)",
        "Hide grass (needs offsets)",
        "Wallhack/see through (needs offsets)",
        "Tower range vision (needs offsets)",
        "Unlock skins/heroes client-side (needs offsets)",
        "Unlock FPS levels client-side (needs offsets)",
        "Anti-AFK keep alive (client-side)",
        "Auto recall low HP (needs offsets)",
        "Hide nickname locally (needs offsets)",
        "Block anti-cheat report calls (needs offsets)",
        "Disable ads/SDK promos (best-effort)",
        "Bypass SSL pinning (best-effort/needs support)",
        "Enemy HP/health ESP (needs offsets)",
        "Enemy outline ESP (needs offsets)",
        "Monster/jungle ESP (needs offsets)",
        "Hero icon/minimap icon ESP (needs offsets)",
        "Show FPS overlay (client-side)"
    };
    private static final boolean[] DEFAULTS = new boolean[LABELS.length];
    static {
        // safe defaults ON
        setDefault(KEY_REFRESH_RATE, true);
        setDefault(KEY_FIREBASE_LOGGING, true);
        setDefault(KEY_FIREBASE_COLLECTION, true);
        setDefault(KEY_UPDATE_PROMPT, true);
        setDefault(KEY_REPORT_BLOCK, true);
        setDefault(KEY_ANALYTICS_SDK_BLOCK, true);
        setDefault(KEY_INAPP_UPDATE_BLOCK, true);
        setDefault(KEY_KEEP_SCREEN_ON, true);
        setDefault(KEY_DISABLE_VIBRATION, false);
        setDefault(KEY_BLOCK_NOTIF_REPORT, false);
        // everything else false
    }
    private static void setDefault(String key, boolean v) {
        for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(key)) { DEFAULTS[i] = v; return; }
    }

    private static WeakReference<Activity> attachedActivity;
    private static WeakReference<View> attachedButton;
    private static WeakReference<android.app.Dialog> activeDialog;
    private static long lastMenuClickMs = 0L;
    private static WeakReference<android.widget.TextView> fpsViewRef;
    private static final android.os.Handler fpsHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private static int fpsFrames = 0;
    private static long fpsLast = 0;
    private static boolean fpsRunning = false;

    private MlbbPatchSettings() {}

    private static SharedPreferences prefs(Context context) {
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        return app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static boolean isEnabled(Context context, String key, boolean def) {
        if (context == null) return def;
        try { return prefs(context).getBoolean(key, def); } catch (Throwable ignored) { return def; }
    }
    private static boolean isEnabled(Context context, String key) { return isEnabled(context, key, defFor(key)); }

    public static void setEnabled(Context context, String key, boolean value) {
        if (context == null || key == null) return;
        try { prefs(context).edit().putBoolean(key, value).apply(); } catch (Throwable ignored) {}
    }
    public static void enableDefault(Context context, String key) {
        if (context == null || key == null) return;
        try {
            SharedPreferences p = prefs(context);
            if (!p.contains(key)) p.edit().putBoolean(key, true).apply();
        } catch (Throwable ignored) {}
    }
    private static boolean defFor(String key) { for (int i=0;i<KEYS.length;i++) if (KEYS[i].equals(key)) return DEFAULTS[i]; return false; }

    // Existing getters (keep names used by patches)
    public static boolean isRefreshRateEnabled(Context context) { return isEnabled(context, KEY_REFRESH_RATE, true); }
    public static boolean isFirebaseLoggingBlocked(Context context) { return isEnabled(context, KEY_FIREBASE_LOGGING, true); }
    public static boolean isFirebaseCollectionDisabled(Context context) { return isEnabled(context, KEY_FIREBASE_COLLECTION, true); }
    public static boolean isUpdatePromptBlocked(Context context) { return isEnabled(context, KEY_UPDATE_PROMPT, true); }
    public static boolean isDetectionBypassEnabled(Context context) { return isEnabled(context, KEY_DETECTION_BYPASS, false); }
    public static boolean isVerificationBypassEnabled(Context context) { return isEnabled(context, KEY_VERIFICATION_BYPASS, false); }
    public static boolean isNativeProfileAEnabled(Context context) { return isEnabled(context, KEY_NATIVE_PROFILE_A, false); }
    public static boolean isNativeProfileBEnabled(Context context) { return isEnabled(context, KEY_NATIVE_PROFILE_B, false) || isEnabled(context, KEY_FORCE_120FPS, false); }
    public static boolean isEspMinimapEnabled(Context context) { return isEnabled(context, KEY_ESP_MINIMAP, false); }
    public static boolean isAimbotEnabled(Context context) { return isEnabled(context, KEY_AIMBOT, false); }
    public static boolean isDamageBoostEnabled(Context context) { return isEnabled(context, KEY_DAMAGE_BOOST, false); }
    public static boolean isKillAuraEnabled(Context context) { return isEnabled(context, KEY_KILL_AURA, false); }
    public static boolean isRadarEnabled(Context context) { return isEnabled(context, KEY_RADAR, false); }
    // New getters
    public static boolean isReportBlockEnabled(Context context) { return isEnabled(context, KEY_REPORT_BLOCK, true); }
    public static boolean isAnalyticsSdkBlocked(Context context) { return isEnabled(context, KEY_ANALYTICS_SDK_BLOCK, true); }
    public static boolean isInAppUpdateBlocked(Context context) { return isEnabled(context, KEY_INAPP_UPDATE_BLOCK, true); }
    public static boolean isKeepScreenOnEnabled(Context context) { return isEnabled(context, KEY_KEEP_SCREEN_ON, true); }
    public static boolean isVibrationDisabled(Context context) { return isEnabled(context, KEY_DISABLE_VIBRATION, false); }
    public static boolean isBlockNotifReportEnabled(Context context) { return isEnabled(context, KEY_BLOCK_NOTIF_REPORT, false); }
    public static boolean isCrashHandlerBlocked(Context context) { return isEnabled(context, KEY_CRASH_HANDLER_BLOCK, false) || isReportBlockEnabled(context); }
    public static boolean isAntiAfkEnabled(Context context) { return isEnabled(context, KEY_ANTI_AFK, true); }
    public static boolean isDisableAdsEnabled(Context context) { return isEnabled(context, KEY_DISABLE_ADS, false); }

    private static boolean anyNativeEnabled(Context context) {
        String[] nativeKeys = {KEY_NATIVE_PROFILE_A,KEY_NATIVE_PROFILE_B,KEY_FORCE_120FPS,KEY_ESP_MINIMAP,KEY_AIMBOT,KEY_DAMAGE_BOOST,KEY_KILL_AURA,KEY_RADAR,KEY_MAPHACK,KEY_DRONE_VIEW,KEY_NO_FOG,KEY_NO_COOLDOWN,KEY_FAST_SKILL,KEY_ATTACK_SPEED,KEY_MOVE_SPEED,KEY_GOD_MODE,KEY_NO_MANA,KEY_AUTO_AIM,KEY_AUTO_SKILL,KEY_AUTO_BASIC,KEY_UNLOCK_SKIN_HERO,KEY_UNLOCK_FPS,KEY_CAMERA_ZOOM,KEY_SHOW_ENEMY,KEY_HIDE_NAME,KEY_BLOCK_ANTI_CHEAT_REPORT,KEY_FAST_RECALL,KEY_SUPER_REGEN,KEY_WALLHACK,KEY_TOWER_RANGE,KEY_HITBOX,KEY_MAGIC_DAMAGE,KEY_PHYS_DAMAGE,KEY_DEFENSE_ZERO,KEY_RESPAWN_FAST,KEY_HIDE_GRASS,KEY_SHOW_COOLDOWN_ENEMY,KEY_AUTO_RECALL_LOWHP,KEY_ENEMY_HP,KEY_ENEMY_OUTLINE,KEY_MONSTER_ESP,KEY_HERO_ICON};
        for (int i=0;i<nativeKeys.length;i++) if (isEnabled(context, nativeKeys[i], false)) return true;
        return false;
    }

    private static final String KEY_MENU_ALPHA = "menu_alpha";
    private static final String KEY_MENU_HIDDEN = "menu_hidden";
    private static final String KEY_MENU_X = "menu_x";
    private static final String KEY_MENU_Y = "menu_y";

    public static void attach(final Activity activity) {
        if (activity == null) return;
        try {
            // Ensure on UI thread and after Unity view is ready.
            if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
                activity.runOnUiThread(new Runnable() { @Override public void run() { attach(activity); } });
                return;
            }
        } catch (Throwable ignored) {}
        try {
            final int keepOn = isKeepScreenOnEnabled(activity) ? 0x00000080 : 0;
            if (keepOn != 0) {
                try {
                    Object win = activity.getClass().getMethod("getWindow").invoke(activity);
                    if (win != null) win.getClass().getMethod("addFlags", int.class).invoke(win, keepOn);
                } catch (Throwable ignored) {}
            }
            View oldButton = attachedButton == null ? null : attachedButton.get();
            if (attachedActivity != null && attachedActivity.get() == activity
                    && oldButton != null && oldButton.getParent() != null) {
                try { oldButton.bringToFront(); } catch (Throwable ignored) {}
                return;
            }

            final int size = dp(activity, 46);
            final Button button = new Button(activity);
            button.setText("VP");
            button.setContentDescription("VoidPanter MLBB");
            try { button.getClass().getMethod("setAllCaps", boolean.class).invoke(button, false); } catch (Throwable ignored) {}
            button.setTextColor(Color.WHITE);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            button.setPadding(0, 0, 0, 0);
            float savedAlpha = 0.90f;
            try { savedAlpha = prefs(activity).getFloat(KEY_MENU_ALPHA, 0.90f); } catch (Throwable ignored) {}
            button.setAlpha(savedAlpha);
            GradientDrawable background = new GradientDrawable();
            background.setShape(GradientDrawable.OVAL);
            background.setColor(0xCC101018);
            background.setStroke(dp(activity, 2), 0xFF00E5FF);
            button.setBackground(background);
            final FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
            params.gravity = Gravity.TOP | 0x00000003; // TOP|LEFT
            int mx = dp(activity, 10); int my = dp(activity, 120);
            try { mx = prefs(activity).getInt(KEY_MENU_X, mx); my = prefs(activity).getInt(KEY_MENU_Y, my); } catch (Throwable ignored) {}
            params.leftMargin = mx; params.topMargin = my;
            button.setLayoutParams(params);
            try { if (prefs(activity).getBoolean(KEY_MENU_HIDDEN, false)) button.setVisibility(View.GONE); } catch (Throwable ignored) {}

            // Add a small companion hide/show handle so menu can be hidden to see map.
            final Button handle = new Button(activity);
            handle.setText("V");
            handle.setContentDescription("VoidPanter MLBB toggle");
            handle.setTextColor(0xCCFFFFFF);
            handle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
            handle.setPadding(0,0,0,0);
            GradientDrawable hbg = new GradientDrawable(); hbg.setShape(GradientDrawable.OVAL); hbg.setColor(0x66101018); hbg.setStroke(dp(activity,1), 0x8800E5FF); handle.setBackground(hbg);
            final FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(dp(activity,26), dp(activity,26));
            hp.gravity = Gravity.TOP | 0x00000003;
            hp.leftMargin = mx + size - dp(activity, 6); hp.topMargin = my - dp(activity, 8);
            handle.setLayoutParams(hp);
            handle.setAlpha(0.55f);
            handle.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    try {
                        if (button.getVisibility() == View.VISIBLE) {
                            button.setVisibility(View.GONE);
                            prefs(activity).edit().putBoolean(KEY_MENU_HIDDEN, true).apply();
                        } else {
                            button.setVisibility(View.VISIBLE);
                            prefs(activity).edit().putBoolean(KEY_MENU_HIDDEN, false).apply();
                        }
                    } catch (Throwable ignored) {}
                }
            });

            // Draggable + click: drag moves, small tap opens menu.
            button.setOnTouchListener(new View.OnTouchListener() {
                float dX, dY, startX, startY; long downTime;
                @Override public boolean onTouch(View v, android.view.MotionEvent event) {
                    try {
                        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) v.getLayoutParams();
                        FrameLayout.LayoutParams hlp = (FrameLayout.LayoutParams) handle.getLayoutParams();
                        int action = event.getActionMasked();
                        if (action == android.view.MotionEvent.ACTION_DOWN) {
                            dX = event.getRawX() - lp.leftMargin;
                            dY = event.getRawY() - lp.topMargin;
                            startX = event.getRawX(); startY = event.getRawY(); downTime = android.os.SystemClock.uptimeMillis();
                            return true;
                        } else if (action == android.view.MotionEvent.ACTION_MOVE) {
                            lp.leftMargin = (int) (event.getRawX() - dX);
                            lp.topMargin = (int) (event.getRawY() - dY);
                            if (lp.leftMargin < 0) lp.leftMargin = 0;
                            if (lp.topMargin < 0) lp.topMargin = 0;
                            v.setLayoutParams(lp);
                            hlp.leftMargin = lp.leftMargin + size - dp(activity, 6);
                            hlp.topMargin = lp.topMargin - dp(activity, 8);
                            handle.setLayoutParams(hlp);
                            return true;
                        } else if (action == android.view.MotionEvent.ACTION_UP) {
                            float dx = Math.abs(event.getRawX() - startX);
                            float dy = Math.abs(event.getRawY() - startY);
                            long dt = android.os.SystemClock.uptimeMillis() - downTime;
                            hlp.leftMargin = lp.leftMargin + size - dp(activity, 6);
                            hlp.topMargin = lp.topMargin - dp(activity, 8);
                            handle.setLayoutParams(hlp);
                            try { prefs(activity).edit().putInt(KEY_MENU_X, lp.leftMargin).putInt(KEY_MENU_Y, lp.topMargin).apply(); } catch (Throwable ignored) {}
                            if (dx < dp(activity, 8) && dy < dp(activity, 8) && dt < 400) {
                                long now = android.os.SystemClock.uptimeMillis();
                                if (now - lastMenuClickMs < 450) return true;
                                lastMenuClickMs = now;
                                android.util.Log.d("VPMlbb", "tap opens menu, dt=" + dt);
                                showDialog(activity);
                            } else {
                                android.util.Log.d("VPMlbb", "tap ignored dx=" + dx + " dy=" + dy + " dt=" + dt);
                            }
                            return true;
                        }
                    } catch (Throwable ignored) {}
                    return false;
                }
            });
            try { ((FrameLayout) activity.getWindow().getDecorView().findViewById(android.R.id.content)).addView(button, params); } catch (Throwable ignored) { activity.addContentView(button, params); }
            try { ((FrameLayout) activity.getWindow().getDecorView().findViewById(android.R.id.content)).addView(handle, hp); } catch (Throwable ignored) { activity.addContentView(handle, hp); }
            try { button.bringToFront(); handle.bringToFront(); button.invalidate(); handle.invalidate(); } catch (Throwable ignored) {}
            try {
                button.getClass().getMethod("setElevation", float.class).invoke(button, 1000f);
                handle.getClass().getMethod("setElevation", float.class).invoke(handle, 1000f);
            } catch (Throwable ignored) {}
            attachedActivity = new WeakReference<Activity>(activity);
            attachedButton = new WeakReference<View>(button);
            startFpsOverlay(activity);
            // Retry once after layout settles (Unity surface may reorder).
            try {
                final View bRef = button; final View hRef = handle;
                bRef.postDelayed(new Runnable() { @Override public void run() {
                    try {
                        if (bRef.getParent() != null) {
                            bRef.bringToFront();
                            hRef.bringToFront();
                        } else {
                            attach(activity);
                        }
                    } catch (Throwable ignored) {}
                } }, 1500);
            } catch (Throwable ignored) {}
        } catch (Throwable t) {
            android.util.Log.w("VPMlbb", "attach failed", t);
        }
    }

    public static void startFpsOverlay(final Activity activity) {
        if (activity == null) return;
        try {
            if (!isEnabled(activity, "show_fps", false)) {
                android.widget.TextView old = fpsViewRef == null ? null : fpsViewRef.get();
                if (old != null) old.setVisibility(View.GONE);
                return;
            }
            android.widget.TextView existing = fpsViewRef == null ? null : fpsViewRef.get();
            if (existing != null && existing.getParent() != null) {
                existing.setVisibility(View.VISIBLE);
                return;
            }
            final android.widget.TextView tv = new android.widget.TextView(activity);
            tv.setText("FPS: --");
            tv.setTextColor(0xFF00FF7A);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            tv.setPadding(dp(activity,8), dp(activity,4), dp(activity,8), dp(activity,4));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0x88000000);
            bg.setCornerRadius(dp(activity,8));
            bg.setStroke(dp(activity,1), 0xFF00FF7A);
            tv.setBackground(bg);
            FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            fp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            fp.topMargin = dp(activity, 8);
            tv.setLayoutParams(fp);
            try { ((FrameLayout) activity.getWindow().getDecorView().findViewById(android.R.id.content)).addView(tv, fp); } catch (Throwable ignored) { activity.addContentView(tv, fp); }
            fpsViewRef = new WeakReference<android.widget.TextView>(tv);

            if (!fpsRunning) {
                fpsRunning = true;
                fpsLast = android.os.SystemClock.uptimeMillis();
                fpsFrames = 0;
                FpsFrameCounter counter = new FpsFrameCounter();
                try { android.view.Choreographer.getInstance().postFrameCallback(counter); }
                catch (Throwable ignored) { fpsHandler.postDelayed(counter, 16); }
                fpsHandler.postDelayed(new FpsTicker(activity), 1000);
            }
        } catch (Throwable ignored) {}
    }

    private static final class FpsFrameCounter implements android.view.Choreographer.FrameCallback, Runnable {
        @Override public void run() { doFrame(0L); }
        @Override public void doFrame(long frameTimeNanos) {
            fpsFrames++;
            if (fpsRunning) {
                try { android.view.Choreographer.getInstance().postFrameCallback(this); }
                catch (Throwable ignored) { fpsHandler.postDelayed(this, 16); }
            }
        }
    }

    private static final class FpsTicker implements Runnable {
        private final Activity activity;
        FpsTicker(Activity activity) { this.activity = activity; }
        @Override public void run() {
            try {
                long now = android.os.SystemClock.uptimeMillis();
                long dt = now - fpsLast;
                if (dt <= 0) dt = 1000;
                int fps = (int) (fpsFrames * 1000L / dt);
                fpsFrames = 0;
                fpsLast = now;
                android.widget.TextView t = fpsViewRef == null ? null : fpsViewRef.get();
                if (t != null) {
                    boolean show = isEnabled(activity, "show_fps", false);
                    t.setVisibility(show ? View.VISIBLE : View.GONE);
                    if (show) t.setText("FPS: " + fps);
                }
            } catch (Throwable ignored) {}
            if (fpsRunning) fpsHandler.postDelayed(this, 1000);
        }
    }

    private static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static void onNativeLibraryReady(String libraryName) {
        if (libraryName == null) return;
        try {
            Context context = getApplicationContextSafe();
            if (context == null) return;
            if (!anyNativeEnabled(context)) return;

            String path = null;
            try {
                Class<?> loader = Class.forName("com.moba.unityplugin.DynamicSOLoader");
                Object inst = loader.getMethod("getInstance").invoke(null);
                if (inst != null) {
                    Object pth = loader.getMethod("getApplibFilePath", String.class).invoke(inst, libraryName);
                    if (pth instanceof String) path = (String) pth;
                }
            } catch (Throwable ignored) {}
            if (path == null || path.length() == 0) return;
            java.io.File f = new java.io.File(path);
            if (!f.exists() || !f.isFile() || !f.canRead() || !f.canWrite()) return;
            byte[] data = readAll(f);
            if (data == null || data.length < 32) return;
            boolean changed = false;
            String name = f.getName().toLowerCase();

            // Known static offsets (from this build's liblogic/libfirst analysis)
            if (name.contains("libfirst")) {
                if (isNativeProfileAEnabled(context)) changed |= patchMovW19Imm(data, 0x003B4A50L, 4, 0);
            } else if (name.contains("liblogic")) {
                if (isNativeProfileAEnabled(context)) changed |= patchMovW19Imm(data, 0x00F9268CL, 4, 0);
                if (isNativeProfileBEnabled(context)) changed |= patchMovW19Imm(data, 0x01067CF4L, 4, 120);
            }

            // Generic offsets JSON (user/dump-supplied RVAs for this exact build)
            if (name.contains("libil2cpp") || name.contains("liblogic") || name.contains("libfirst") || name.contains("libunity")) {
                changed |= applyOffsetsFile(context, data, name);
            }

            if (changed) {
                java.io.FileOutputStream out = new java.io.FileOutputStream(f, false);
                try { out.write(data); out.flush(); out.getFD().sync(); } finally { out.close(); }
            }
        } catch (Throwable ignored) {}
    }

    private static Context getApplicationContextSafe() {
        try {
            Class<?> util = Class.forName("com.moba.unityplugin.Utile");
            java.lang.reflect.Method m = util.getMethod("getApplicationContext");
            Object o = m.invoke(null);
            if (o instanceof Context) return (Context) o;
        } catch (Throwable ignored) {}
        return null;
    }

    private static java.io.File findOffsetsFile(Context context) {
        try {
            java.io.File dir = null;
            try { dir = (java.io.File) context.getClass().getMethod("getExternalFilesDir", String.class).invoke(context, (String) null); } catch (Throwable ignored) {}
            java.io.File downloadDir = null;
            try {
                Class<?> env = Class.forName("android.os.Environment");
                String dc = (String) env.getField("DIRECTORY_DOWNLOADS").get(null);
                downloadDir = (java.io.File) env.getMethod("getExternalStoragePublicDirectory", String.class).invoke(null, dc);
            } catch (Throwable ignored) {}
            java.io.File[] candidates = new java.io.File[] {
                dir == null ? null : new java.io.File(dir, "mlbb_offsets.json"),
                dir == null ? null : new java.io.File(dir, "offsets.json"),
                downloadDir == null ? null : new java.io.File(downloadDir, "mlbb_offsets.json"),
                new java.io.File("/sdcard/Download/mlbb_offsets.json"),
                new java.io.File("/sdcard/mlbb_offsets.json")
            };
            for (int i=0;i<candidates.length;i++) {
                java.io.File c=candidates[i];
                if (c!=null && c.exists() && c.isFile()) return c;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean hasUsableOffsets(Context context) {
        try {
            java.io.File f = findOffsetsFile(context);
            if (f == null) return false;
            byte[] raw = readAll(f);
            if (raw == null) return false;
            String json = new String(raw, "UTF-8");
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"offset\"\\s*:\\s*\"0x([0-9a-fA-F]+)\"").matcher(json);
            while (m.find()) {
                if (Long.parseLong(m.group(1), 16) != 0L) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean applyOffsetsFile(Context context, byte[] data, String libName) {
        boolean changed = false;
        try {
            java.io.File f = findOffsetsFile(context);
            if (f == null) return false;
            byte[] raw = readAll(f);
            if (raw == null) return false;
            String json = new String(raw, "UTF-8");
            // group-based toggles
            changed |= applyOffsetGroup(context, json, data, "esp", new String[]{KEY_ESP_MINIMAP,KEY_SHOW_ENEMY,KEY_ENEMY_HP,KEY_ENEMY_OUTLINE,KEY_MONSTER_ESP,KEY_HERO_ICON});
            changed |= applyOffsetGroup(context, json, data, "aimbot", new String[]{KEY_AIMBOT,KEY_AUTO_AIM});
            changed |= applyOffsetGroup(context, json, data, "damage", new String[]{KEY_DAMAGE_BOOST,KEY_PHYS_DAMAGE,KEY_MAGIC_DAMAGE,KEY_KILL_AURA,KEY_ATTACK_SPEED});
            changed |= applyOffsetGroup(context, json, data, "kill_aura", new String[]{KEY_KILL_AURA});
            changed |= applyOffsetGroup(context, json, data, "radar", new String[]{KEY_RADAR,KEY_MAPHACK});
            changed |= applyOffsetGroup(context, json, data, "maphack", new String[]{KEY_MAPHACK});
            changed |= applyOffsetGroup(context, json, data, "drone", new String[]{KEY_DRONE_VIEW,KEY_CAMERA_ZOOM});
            changed |= applyOffsetGroup(context, json, data, "cooldown", new String[]{KEY_NO_COOLDOWN,KEY_FAST_SKILL});
            changed |= applyOffsetGroup(context, json, data, "speed", new String[]{KEY_MOVE_SPEED});
            changed |= applyOffsetGroup(context, json, data, "godmode", new String[]{KEY_GOD_MODE,KEY_SUPER_REGEN});
            changed |= applyOffsetGroup(context, json, data, "wallhack", new String[]{KEY_WALLHACK,KEY_HIDE_GRASS,KEY_NO_FOG});
            changed |= applyOffsetGroup(context, json, data, "skin", new String[]{KEY_UNLOCK_SKIN_HERO,KEY_UNLOCK_FPS});
            changed |= applyOffsetGroup(context, json, data, "anti_cheat", new String[]{KEY_BLOCK_ANTI_CHEAT_REPORT});
            // generic patch list: each entry may carry "enabled_key" or "group"
            changed |= applyPatchArray(context, json, data, libName);
        } catch (Throwable ignored) {}
        return changed;
    }

    private static boolean anyKeyEnabled(Context context, String[] keys) {
        for (int i=0;i<keys.length;i++) if (isEnabled(context, keys[i], false)) return true;
        return false;
    }

    private static boolean applyOffsetGroup(Context context, String json, byte[] data, String group, String[] keys) {
        if (!anyKeyEnabled(context, keys)) return false;
        boolean changed = false;
        try {
            String key = "\"" + group + "\"";
            int gi = json.indexOf(key);
            if (gi < 0) return false;
            int arr = json.indexOf('[', gi);
            int end = json.indexOf(']', arr);
            if (arr < 0 || end < 0) return false;
            String block = json.substring(arr, end + 1);
            int pos = 0;
            while (true) {
                int o = block.indexOf("\"offset\"", pos);
                if (o < 0) break;
                String off = extractJsonString(block, "offset", o);
                String patch = extractJsonString(block, "patch", o);
                if (patch == null) patch = extractJsonString(block, "bytes", o);
                String orig = extractJsonString(block, "original", o);
                if (off != null && patch != null) changed |= patchHexAt(data, off, orig, patch);
                pos = o + 8;
            }
        } catch (Throwable ignored) {}
        return changed;
    }

    private static boolean applyPatchArray(Context context, String json, byte[] data, String libName) {
        boolean changed = false;
        try {
            int gi = json.indexOf("\"patches\"");
            if (gi < 0) return false;
            int arr = json.indexOf('[', gi);
            int end = findMatchingBracket(json, arr, '[', ']');
            if (arr < 0 || end < 0) return false;
            String block = json.substring(arr, end + 1);
            int pos = 0;
            while (true) {
                int o = block.indexOf("\"offset\"", pos);
                if (o < 0) break;
                String lib = extractJsonString(block, "lib", o);
                String off = extractJsonString(block, "offset", o);
                String patch = extractJsonString(block, "bytes", o);
                if (patch == null) patch = extractJsonString(block, "patch", o);
                String orig = extractJsonString(block, "original", o);
                String enabledKey = extractJsonString(block, "enabled_key", o);
                String group = extractJsonString(block, "group", o);
                boolean libMatch = (lib == null) || libName.toLowerCase().contains(lib.toLowerCase().replace("lib", "").replace(".so", ""));
                boolean keyOk = (enabledKey == null) || isEnabled(context, enabledKey, false);
                boolean groupOk = (group == null) || isGroupEnabled(context, group);
                if (off != null && patch != null && libMatch && keyOk && groupOk) changed |= patchHexAt(data, off, orig, patch);
                pos = o + 8;
            }
        } catch (Throwable ignored) {}
        return changed;
    }

    private static boolean isGroupEnabled(Context context, String group) {
        if (group == null) return true;
        String g = group.toLowerCase();
        if (g.equals("esp")) return anyKeyEnabled(context, new String[]{KEY_ESP_MINIMAP,KEY_SHOW_ENEMY,KEY_ENEMY_HP,KEY_ENEMY_OUTLINE,KEY_MONSTER_ESP,KEY_HERO_ICON});
        if (g.equals("aimbot") || g.equals("aim")) return anyKeyEnabled(context, new String[]{KEY_AIMBOT,KEY_AUTO_AIM,KEY_AUTO_BASIC,KEY_AUTO_SKILL});
        if (g.equals("damage")) return anyKeyEnabled(context, new String[]{KEY_DAMAGE_BOOST,KEY_PHYS_DAMAGE,KEY_MAGIC_DAMAGE,KEY_ATTACK_SPEED,KEY_KILL_AURA});
        if (g.equals("radar") || g.equals("maphack")) return anyKeyEnabled(context, new String[]{KEY_RADAR,KEY_MAPHACK});
        if (g.equals("cooldown")) return anyKeyEnabled(context, new String[]{KEY_NO_COOLDOWN,KEY_FAST_SKILL});
        if (g.equals("speed")) return isEnabled(context, KEY_MOVE_SPEED, false);
        if (g.equals("godmode")) return anyKeyEnabled(context, new String[]{KEY_GOD_MODE,KEY_SUPER_REGEN,KEY_DEFENSE_ZERO});
        if (g.equals("drone") || g.equals("camera")) return anyKeyEnabled(context, new String[]{KEY_DRONE_VIEW,KEY_CAMERA_ZOOM});
        return true;
    }

    private static int findMatchingBracket(String s, int start, char open, char close) {
        if (start < 0 || start >= s.length() || s.charAt(start) != open) return -1;
        int depth = 0;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == open) depth++;
            else if (c == close) { depth--; if (depth == 0) return i; }
        }
        return -1;
    }

    private static String extractJsonString(String block, String key, int from) {
        String needle = "\"" + key + "\"";
        int i = block.indexOf(needle, from);
        if (i < 0) return null;
        int colon = block.indexOf(':', i + needle.length());
        if (colon < 0) return null;
        int q1 = block.indexOf('"', colon + 1);
        if (q1 < 0) return null;
        int q2 = block.indexOf('"', q1 + 1);
        if (q2 < 0) return null;
        return block.substring(q1 + 1, q2);
    }

    private static boolean patchHexAt(byte[] data, String offsetStr, String originalHex, String patchHex) {
        try {
            long off = parseHexLong(offsetStr);
            byte[] patch = parseHexBytes(patchHex);
            if (patch == null || patch.length == 0) return false;
            if (off < 0 || off + patch.length > data.length) return false;
            if (originalHex != null && originalHex.trim().length() > 0) {
                byte[] orig = parseHexBytes(originalHex);
                if (orig != null && orig.length == patch.length) {
                    for (int i = 0; i < orig.length; i++) {
                        if (data[(int) off + i] != orig[i]) return false;
                    }
                }
            }
            System.arraycopy(patch, 0, data, (int) off, patch.length);
            return true;
        } catch (Throwable ignored) { return false; }
    }

    private static long parseHexLong(String s) {
        if (s == null) return -1;
        s = s.trim().toLowerCase();
        if (s.startsWith("0x")) s = s.substring(2);
        return Long.parseLong(s, 16);
    }

    private static byte[] parseHexBytes(String s) {
        if (s == null) return null;
        s = s.trim().replace(" ", "").replace("\n", "").replace("\r", "").replace("\t", "");
        if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
        if (s.length() % 2 != 0 || s.length() == 0) return null;
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(s.charAt(i * 2), 16);
            int lo = Character.digit(s.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) return null;
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }

    private static byte[] readAll(java.io.File f) {
        java.io.FileInputStream in = null;
        try {
            in = new java.io.FileInputStream(f);
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream((int) Math.max(1024, Math.min(f.length(), 8 * 1024 * 1024)));
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) >= 0) { if (n > 0) bos.write(buf, 0, n); }
            return bos.toByteArray();
        } catch (Throwable ignored) { return null; }
        finally { if (in != null) try { in.close(); } catch (Throwable ignored) {} }
    }

    private static boolean patchMovW19Imm(byte[] data, long fileOff, int insnIndex, int imm16) {
        try {
            long off = fileOff + (long) insnIndex * 4L;
            if (off < 0 || off + 4 > data.length) return false;
            int b0 = data[(int) off] & 0xff;
            int b1 = data[(int) off + 1] & 0xff;
            int b2 = data[(int) off + 2] & 0xff;
            int b3 = data[(int) off + 3] & 0xff;
            if (!(b0 == 0xf3 && b1 == 0x03 && b2 == 0x00 && b3 == 0x2a)) return false;
            int insn = 0x52800000 | ((imm16 & 0xFFFF) << 5) | 19;
            data[(int) off] = (byte) (insn & 0xff);
            data[(int) off + 1] = (byte) ((insn >>> 8) & 0xff);
            data[(int) off + 2] = (byte) ((insn >>> 16) & 0xff);
            data[(int) off + 3] = (byte) ((insn >>> 24) & 0xff);
            return true;
        } catch (Throwable ignored) { return false; }
    }


    private static String categoryForIndex(int i) {
        if (i <= 9) return "Safe / Performance / Anti-detect";
        if (i <= 12) return "Anti-detect / Protection";
        if (i <= 15) return "Native Profiles (static offsets)";
        if (i <= 20) return "ESP / Radar / Map (needs offsets)";
        if (i <= 25) return "Aim / Auto (needs offsets)";
        if (i <= 30) return "Damage / Combat (needs offsets)";
        if (i <= 33) return "Skills / Cooldown (needs offsets)";
        if (i <= 37) return "Movement / Regen (needs offsets)";
        if (i <= 39) return "Survival (needs offsets)";
        if (i <= 45) return "Camera / Vision (needs offsets)";
        if (i <= 47) return "Unlocks (needs offsets)";
        if (i <= 52) return "Utility / Safety";
        return "Extra ESP (needs offsets)";
    }
    private static void showDialog(final Activity activity) {
        try {
            android.app.Dialog prev = activeDialog == null ? null : activeDialog.get();
            if (prev != null && prev.isShowing()) {
                android.util.Log.d("VPMlbb", "menu already showing");
                return;
            }
            final SharedPreferences preferences = prefs(activity);
            final boolean offsetsReady = hasUsableOffsets(activity);
            final java.util.List<Integer> visible = new java.util.ArrayList<Integer>();
            for (int i = 0; i < KEYS.length; i++) {
                if (!offsetsReady && LABELS[i].contains("(needs offsets)")) continue;
                visible.add(Integer.valueOf(i));
            }
            // Build custom UI via reflection to avoid compile-time stub gaps.
            Class<?> llCls = Class.forName("android.widget.LinearLayout");
            Class<?> svCls = Class.forName("android.widget.ScrollView");
            Class<?> tvCls = Class.forName("android.widget.TextView");
            Class<?> swCls = null;
            try { swCls = Class.forName("android.widget.Switch"); } catch (Throwable t) { try { swCls = Class.forName("android.widget.CheckBox"); } catch (Throwable ignored) {} }
            final Object root = llCls.getConstructor(Context.class).newInstance(activity);
            llCls.getMethod("setOrientation", int.class).invoke(root, 1); // VERTICAL
            llCls.getMethod("setPadding", int.class, int.class, int.class, int.class).invoke(root, dp(activity,14), dp(activity,10), dp(activity,14), dp(activity,10));
            try { llCls.getMethod("setBackgroundColor", int.class).invoke(root, 0xF2141822); } catch (Throwable ignored) {}

            Object header = tvCls.getConstructor(Context.class).newInstance(activity);
            tvCls.getMethod("setText", CharSequence.class).invoke(header, "VoidPanter MLBB  |  " + visible.size() + " patches");
            tvCls.getMethod("setTextColor", int.class).invoke(header, 0xFF00E5FF);
            tvCls.getMethod("setTextSize", int.class, float.class).invoke(header, TypedValue.COMPLEX_UNIT_SP, 18f);
            try {
                Class<?> tf = Class.forName("android.graphics.Typeface");
                Object bold = tf.getField("DEFAULT_BOLD").get(null);
                tvCls.getMethod("setTypeface", tf, int.class).invoke(header, bold, 1);
            } catch (Throwable ignored) {}
            llCls.getMethod("addView", View.class).invoke(root, header);

            Object sub = tvCls.getConstructor(Context.class).newInstance(activity);
            tvCls.getMethod("setText", CharSequence.class).invoke(sub, offsetsReady
                ? "Offsets loaded. Drag VP button. Tap V to hide/show."
                : "Safe defaults ON. Offset cheats hidden until /sdcard/Download/mlbb_offsets.json has real RVAs. Drag VP. Tap V to hide/show.");
            tvCls.getMethod("setTextColor", int.class).invoke(sub, 0xFFB0BEC5);
            tvCls.getMethod("setTextSize", int.class, float.class).invoke(sub, TypedValue.COMPLEX_UNIT_SP, 11f);
            llCls.getMethod("addView", View.class).invoke(root, sub);

            // Transparency controls (so map is visible while menu open)
            try {
                final Object row = llCls.getConstructor(Context.class).newInstance(activity);
                llCls.getMethod("setOrientation", int.class).invoke(row, 0);
                Object t = tvCls.getConstructor(Context.class).newInstance(activity);
                tvCls.getMethod("setText", CharSequence.class).invoke(t, "Menu transparency: ");
                tvCls.getMethod("setTextColor", int.class).invoke(t, 0xFFECEFF1);
                tvCls.getMethod("setTextSize", int.class, float.class).invoke(t, TypedValue.COMPLEX_UNIT_SP, 12f);
                llCls.getMethod("addView", View.class).invoke(row, t);
                final String[] opts = new String[]{"25%","50%","75%","100%"};
                final float[] vals = new float[]{0.25f,0.50f,0.75f,1.0f};
                for (int oi=0; oi<opts.length; oi++) {
                    final float v = vals[oi];
                    Object b = Class.forName("android.widget.Button").getConstructor(Context.class).newInstance(activity);
                    Class.forName("android.widget.Button").getMethod("setText", CharSequence.class).invoke(b, opts[oi]);
                    Class.forName("android.widget.Button").getMethod("setTextSize", int.class, float.class).invoke(b, TypedValue.COMPLEX_UNIT_SP, 10f);
                    Class.forName("android.widget.Button").getMethod("setOnClickListener", View.OnClickListener.class).invoke(b, new View.OnClickListener() {
                        @Override public void onClick(View vv) {
                            try {
                                prefs(activity).edit().putFloat(KEY_MENU_ALPHA, v).apply();
                                View btn = attachedButton == null ? null : attachedButton.get();
                                if (btn != null) btn.setAlpha(v);
                            } catch (Throwable ignored) {}
                        }
                    });
                    llCls.getMethod("addView", View.class).invoke(row, b);
                }
                llCls.getMethod("addView", View.class).invoke(root, row);
            } catch (Throwable ignored) {}

            final Class<?> swFinal = swCls;
            String lastCat = "";
            for (int vi = 0; vi < visible.size(); vi++) {
                final int idx = visible.get(vi).intValue();
                final String key = KEYS[idx];
                final String label = LABELS[idx];
                final boolean def = DEFAULTS[idx];
                String cat = categoryForIndex(idx);
                if (!cat.equals(lastCat)) {
                    lastCat = cat;
                    try {
                        Object catTv = tvCls.getConstructor(Context.class).newInstance(activity);
                        tvCls.getMethod("setText", CharSequence.class).invoke(catTv, "? " + cat + " ?");
                        tvCls.getMethod("setTextColor", int.class).invoke(catTv, 0xFFFFC107);
                        tvCls.getMethod("setTextSize", int.class, float.class).invoke(catTv, TypedValue.COMPLEX_UNIT_SP, 13f);
                        tvCls.getMethod("setPadding", int.class,int.class,int.class,int.class).invoke(catTv, dp(activity,2), dp(activity,14), dp(activity,2), dp(activity,4));
                        try { Class<?> tf = Class.forName("android.graphics.Typeface"); Object bold = tf.getField("DEFAULT_BOLD").get(null); tvCls.getMethod("setTypeface", tf, int.class).invoke(catTv, bold, 1);} catch (Throwable ignored) {}
                        llCls.getMethod("addView", View.class).invoke(root, catTv);
                    } catch (Throwable ignored) {}
                }
                if (swFinal == null) {
                    // fallback: text row toggles on click
                    Object row = tvCls.getConstructor(Context.class).newInstance(activity);
                    boolean on = preferences.getBoolean(key, def);
                    tvCls.getMethod("setText", CharSequence.class).invoke(row, (on?"[ON]  ":"[OFF] ") + label);
                    tvCls.getMethod("setTextColor", int.class).invoke(row, on ? 0xFF7CFF7C : 0xFFE0E0E0);
                    tvCls.getMethod("setTextSize", int.class, float.class).invoke(row, TypedValue.COMPLEX_UNIT_SP, 13f);
                    tvCls.getMethod("setPadding", int.class,int.class,int.class,int.class).invoke(row, dp(activity,4), dp(activity,10), dp(activity,4), dp(activity,10));
                    final Object rowObj = row;
                    tvCls.getMethod("setOnClickListener", View.OnClickListener.class).invoke(row, new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            try {
                                boolean cur = preferences.getBoolean(key, def);
                                boolean nv = !cur;
                                preferences.edit().putBoolean(key, nv).apply();
                                rowObj.getClass().getMethod("setText", CharSequence.class).invoke(rowObj, (nv?"[ON]  ":"[OFF] ") + label);
                                rowObj.getClass().getMethod("setTextColor", int.class).invoke(rowObj, nv ? 0xFF7CFF7C : 0xFFE0E0E0);
                                if (KEY_SHOW_FPS.equals(key)) startFpsOverlay(activity);
                            } catch (Throwable ignored) {}
                        }
                    });
                    llCls.getMethod("addView", View.class).invoke(root, row);
                } else {
                    Object sw = swFinal.getConstructor(Context.class).newInstance(activity);
                    boolean on = preferences.getBoolean(key, def);
                    swFinal.getMethod("setText", CharSequence.class).invoke(sw, label);
                    swFinal.getMethod("setChecked", boolean.class).invoke(sw, on);
                    swFinal.getMethod("setTextColor", int.class).invoke(sw, 0xFFECEFF1);
                    swFinal.getMethod("setTextSize", int.class, float.class).invoke(sw, TypedValue.COMPLEX_UNIT_SP, 13f);
                    swFinal.getMethod("setPadding", int.class,int.class,int.class,int.class).invoke(sw, dp(activity,4), dp(activity,8), dp(activity,4), dp(activity,8));
                    try { swFinal.getMethod("setAllCaps", boolean.class).invoke(sw, false); } catch (Throwable ignored) {}
                    swFinal.getMethod("setOnCheckedChangeListener", Class.forName("android.widget.CompoundButton$OnCheckedChangeListener")).invoke(sw, java.lang.reflect.Proxy.newProxyInstance(
                        Class.forName("android.widget.CompoundButton$OnCheckedChangeListener").getClassLoader(),
                        new Class[]{Class.forName("android.widget.CompoundButton$OnCheckedChangeListener")},
                        new java.lang.reflect.InvocationHandler() {
                            public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
                                if (method != null && "onCheckedChanged".equals(method.getName()) && args != null && args.length >= 2) {
                                    try {
                                        preferences.edit().putBoolean(key, ((Boolean) args[1]).booleanValue()).apply();
                                        if (KEY_SHOW_FPS.equals(key)) startFpsOverlay(activity);
                                    } catch (Throwable ignored) {}
                                }
                                return null;
                            }
                        }
                    ));
                    llCls.getMethod("addView", View.class).invoke(root, sw);
                }
            }

            Object scroll = svCls.getConstructor(Context.class).newInstance(activity);
            svCls.getMethod("addView", View.class).invoke(scroll, root);

            AlertDialog.Builder b = new AlertDialog.Builder(activity);
            b.setTitle("VoidPanter | MLBB");
            try { AlertDialog.Builder.class.getMethod("setView", View.class).invoke(b, scroll); } catch (Throwable ignored) {
                // fallback to old list
                final boolean[] checked = new boolean[KEYS.length];
                for (int i = 0; i < KEYS.length; i++) checked[i] = preferences.getBoolean(KEYS[i], DEFAULTS[i]);
                b.setMultiChoiceItems(LABELS, checked, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which, boolean isChecked) { preferences.edit().putBoolean(KEYS[which], isChecked).apply(); }
                });
            }
            b.setPositiveButton("Close", null);
            b.setNegativeButton("Reset defaults", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface dialog, int which) {
                    SharedPreferences.Editor editor = preferences.edit();
                    for (int i = 0; i < KEYS.length; i++) editor.putBoolean(KEYS[i], DEFAULTS[i]);
                    editor.apply();
                    startFpsOverlay(activity);
                }
            });
            b.setNeutralButton("Hide menu", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface dialog, int which) {
                    try {
                        View btn = attachedButton == null ? null : attachedButton.get();
                        if (btn != null) btn.setVisibility(View.GONE);
                        prefs(activity).edit().putBoolean(KEY_MENU_HIDDEN, true).apply();
                    } catch (Throwable ignored) {}
                }
            });
            AlertDialog dlg = b.show();
            activeDialog = new WeakReference<android.app.Dialog>(dlg);
            try {
                dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override public void onDismiss(DialogInterface dialog) { activeDialog = null; }
                });
            } catch (Throwable ignored) {}
            try {
                android.view.Window w = dlg.getWindow();
                if (w != null) {
                    android.view.WindowManager.LayoutParams lp = w.getAttributes();
                    lp.alpha = 0.82f; // transparent so map visible
                    lp.dimAmount = 0.15f;
                    w.setAttributes(lp);
                    w.addFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
                    w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                }
            } catch (Throwable ignored) {}
        } catch (Throwable t) {
            android.util.Log.w("VPMlbb", "showDialog failed", t);
            // ultimate fallback
            try {
                final SharedPreferences preferences = prefs(activity);
                final boolean[] checked = new boolean[KEYS.length];
                for (int i = 0; i < KEYS.length; i++) checked[i] = preferences.getBoolean(KEYS[i], DEFAULTS[i]);
                AlertDialog fallback = new AlertDialog.Builder(activity).setTitle("VoidPanter | MLBB")
                    .setMultiChoiceItems(LABELS, checked, new DialogInterface.OnMultiChoiceClickListener() {
                        @Override public void onClick(DialogInterface dialog, int which, boolean isChecked) { preferences.edit().putBoolean(KEYS[which], isChecked).apply(); }
                    }).setPositiveButton("Close", null).show();
                activeDialog = new WeakReference<android.app.Dialog>(fallback);
            } catch (Throwable ignored2) {}
        }
    }
}
