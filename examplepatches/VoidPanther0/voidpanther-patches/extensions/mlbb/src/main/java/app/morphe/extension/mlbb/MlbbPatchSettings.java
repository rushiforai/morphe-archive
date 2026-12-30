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
import android.widget.LinearLayout;
import java.lang.ref.WeakReference;

/**
 * Runtime switches for MLBB Morphe patches. All implemented Java-layer hooks.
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
    // Anti-detection & protection
    private static final String KEY_DETECTION_BYPASS = "detection_bypass";
    private static final String KEY_VERIFICATION_BYPASS = "verification_bypass";
    private static final String KEY_CRASH_HANDLER_BLOCK = "crash_handler_block";
    private static final String KEY_BYPASS_VPN_DETECTION = "bypass_vpn_detection";
    private static final String KEY_BLOCK_FILE_OBSERVER = "block_file_observer";
    private static final String KEY_BLOCK_SCREENSHOT_LISTENER = "block_screenshot_listener";
    private static final String KEY_BLOCK_LOCATION = "block_location";
    private static final String KEY_BLOCK_LOGCAT = "block_logcat";
    private static final String KEY_BLOCK_TELEMETRY = "block_telemetry";
    private static final String KEY_FORCE_MAX_FPS = "force_max_fps";
    private static final String KEY_SPOOF_DEVICE_IDS = "spoof_device_ids";
    private static final String KEY_BLOCK_ADJUST = "block_adjust";
    private static final String KEY_BLOCK_FABRIC = "block_fabric";
    private static final String KEY_BYPASS_SSL_PIN = "bypass_ssl_pin";
    private static final String KEY_DISABLE_ADS = "disable_ads";
    private static final String KEY_SHOW_FPS = "show_fps";
    private static final String KEY_NATIVE_PROFILE_A = "native_profile_a";
    private static final String KEY_NATIVE_PROFILE_B = "native_profile_b";
    private static final String KEY_FORCE_120FPS = "force_120fps";

    private static final String[] KEYS = {
        KEY_REFRESH_RATE, KEY_FIREBASE_LOGGING, KEY_FIREBASE_COLLECTION, KEY_UPDATE_PROMPT,
        KEY_REPORT_BLOCK, KEY_ANALYTICS_SDK_BLOCK, KEY_INAPP_UPDATE_BLOCK, KEY_KEEP_SCREEN_ON,
        KEY_DISABLE_VIBRATION, KEY_BLOCK_NOTIF_REPORT,
        KEY_DETECTION_BYPASS, KEY_VERIFICATION_BYPASS, KEY_CRASH_HANDLER_BLOCK,
        KEY_BYPASS_VPN_DETECTION, KEY_BLOCK_FILE_OBSERVER, KEY_BLOCK_SCREENSHOT_LISTENER,
        KEY_BLOCK_LOCATION, KEY_BLOCK_LOGCAT, KEY_BLOCK_TELEMETRY, KEY_FORCE_MAX_FPS,
        KEY_SPOOF_DEVICE_IDS, KEY_BLOCK_ADJUST, KEY_BLOCK_FABRIC, KEY_BYPASS_SSL_PIN,
        KEY_DISABLE_ADS, KEY_SHOW_FPS, KEY_NATIVE_PROFILE_A, KEY_NATIVE_PROFILE_B, KEY_FORCE_120FPS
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
        "Bypass VPN detection",
        "Block file observer registration",
        "Block screenshot listener",
        "Block location collection",
        "Block logcat collection",
        "Block CPU/memory telemetry",
        "Force max frame rate (setFrameRate hook)",
        "Spoof device identifiers",
        "Block Adjust attribution",
        "Block Fabric/Crashlytics SDK",
        "Bypass SSL pinning",
        "Disable ads",
        "Show FPS overlay",
        "Gameplay profile A: no fog + cull flags (static offset)",
        "Gameplay profile B: force 120 FPS cap (static offset)",
        "Force 120 FPS (profile B alias)"
    };

    private static final boolean[] DEFAULTS = new boolean[LABELS.length];
    static {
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

    public static boolean isRefreshRateEnabled(Context context) { return isEnabled(context, KEY_REFRESH_RATE, true); }
    public static boolean isFirebaseLoggingBlocked(Context context) { return isEnabled(context, KEY_FIREBASE_LOGGING, true); }
    public static boolean isFirebaseCollectionDisabled(Context context) { return isEnabled(context, KEY_FIREBASE_COLLECTION, true); }
    public static boolean isUpdatePromptBlocked(Context context) { return isEnabled(context, KEY_UPDATE_PROMPT, true); }
    public static boolean isReportBlockEnabled(Context context) { return isEnabled(context, KEY_REPORT_BLOCK, true); }
    public static boolean isAnalyticsSdkBlocked(Context context) { return isEnabled(context, KEY_ANALYTICS_SDK_BLOCK, true); }
    public static boolean isInAppUpdateBlocked(Context context) { return isEnabled(context, KEY_INAPP_UPDATE_BLOCK, true); }
    public static boolean isKeepScreenOnEnabled(Context context) { return isEnabled(context, KEY_KEEP_SCREEN_ON, true); }
    public static boolean isVibrationDisabled(Context context) { return isEnabled(context, KEY_DISABLE_VIBRATION, false); }
    public static boolean isBlockNotifReportEnabled(Context context) { return isEnabled(context, KEY_BLOCK_NOTIF_REPORT, false); }
    public static boolean isDetectionBypassEnabled(Context context) { return isEnabled(context, KEY_DETECTION_BYPASS, false); }
    public static boolean isVerificationBypassEnabled(Context context) { return isEnabled(context, KEY_VERIFICATION_BYPASS, false); }
    public static boolean isCrashHandlerBlocked(Context context) { return isEnabled(context, KEY_CRASH_HANDLER_BLOCK, false) || isReportBlockEnabled(context); }
    public static boolean isVpnDetectionBypassed(Context context) { return isEnabled(context, KEY_BYPASS_VPN_DETECTION, false); }
    public static boolean isFileObserverBlocked(Context context) { return isEnabled(context, KEY_BLOCK_FILE_OBSERVER, false); }
    public static boolean isScreenshotListenerBlocked(Context context) { return isEnabled(context, KEY_BLOCK_SCREENSHOT_LISTENER, false); }
    public static boolean isLocationBlocked(Context context) { return isEnabled(context, KEY_BLOCK_LOCATION, false); }
    public static boolean isLogcatBlocked(Context context) { return isEnabled(context, KEY_BLOCK_LOGCAT, false); }
    public static boolean isTelemetryBlocked(Context context) { return isEnabled(context, KEY_BLOCK_TELEMETRY, false); }
    public static boolean isForceMaxFpsEnabled(Context context) { return isEnabled(context, KEY_FORCE_MAX_FPS, false); }
    public static boolean isDeviceIdSpoofEnabled(Context context) { return isEnabled(context, KEY_SPOOF_DEVICE_IDS, false); }
    public static boolean isAdjustBlocked(Context context) { return isEnabled(context, KEY_BLOCK_ADJUST, false); }
    public static boolean isFabricBlocked(Context context) { return isEnabled(context, KEY_BLOCK_FABRIC, false); }
    public static boolean isSslPinningBypassEnabled(Context context) { return isEnabled(context, KEY_BYPASS_SSL_PIN, false); }
    public static boolean isDisableAdsEnabled(Context context) { return isEnabled(context, KEY_DISABLE_ADS, false); }

    public static float overrideFrameRate(Context context, float original) {
        return isEnabled(context, KEY_FORCE_MAX_FPS, false) ? 120.0f : original;
    }

    public static String spoofDeviceId(Context context, String kind) {
        if (!isEnabled(context, KEY_SPOOF_DEVICE_IDS, false)) return null;
        if ("android_id".equals(kind)) return "9774d56d682e549c";
        if ("mac".equals(kind)) return "02:00:00:00:00:00";
        return "00000000-0000-0000-0000-000000000000";
    }

    private static boolean anyNativeEnabled(Context context) {
        return isEnabled(context, KEY_NATIVE_PROFILE_A, false) || isEnabled(context, KEY_NATIVE_PROFILE_B, false) || isEnabled(context, KEY_FORCE_120FPS, false);
    }

    private static final String KEY_MENU_ALPHA = "menu_alpha";
    private static final String KEY_MENU_HIDDEN = "menu_hidden";
    private static final String KEY_MENU_X = "menu_x";
    private static final String KEY_MENU_Y = "menu_y";

    public static void attach(final Activity activity) {
        if (activity == null) return;
        try {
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
            params.gravity = Gravity.TOP | 0x00000003;
            int mx = dp(activity, 10); int my = dp(activity, 120);
            try { mx = prefs(activity).getInt(KEY_MENU_X, mx); my = prefs(activity).getInt(KEY_MENU_Y, my); } catch (Throwable ignored) {}
            params.leftMargin = mx; params.topMargin = my;
            button.setLayoutParams(params);
            try { if (prefs(activity).getBoolean(KEY_MENU_HIDDEN, false)) button.setVisibility(View.GONE); } catch (Throwable ignored) {}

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
                                if (now - lastMenuClickMs < 300) {
                                    try {
                                        android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_SETTINGS);
                                        activity.startActivity(intent);
                                    } catch (Throwable ignored) {}
                                } else {
                                    showMenu(activity);
                                }
                                lastMenuClickMs = now;
                            }
                            return true;
                        }
                    } catch (Throwable ignored) {}
                    return false;
                }
            });

            android.view.ViewGroup root = null;
            try {
                root = (android.view.ViewGroup) activity.getWindow().getDecorView().getRootView();
            } catch (Throwable ignored) {}
            if (root == null) {
                try {
                    root = (android.view.ViewGroup) activity.findViewById(android.R.id.content).getRootView();
                } catch (Throwable ignored) {}
            }
            if (root != null) {
                try { root.addView(button); root.addView(handle); } catch (Throwable ignored) {}
            }
            attachedActivity = new WeakReference<Activity>(activity);
            attachedButton = new WeakReference<View>(button);
            enableDefault(activity, KEY_REFRESH_RATE);
            enableDefault(activity, KEY_FIREBASE_LOGGING);
            enableDefault(activity, KEY_FIREBASE_COLLECTION);
            enableDefault(activity, KEY_UPDATE_PROMPT);
            enableDefault(activity, KEY_REPORT_BLOCK);
            enableDefault(activity, KEY_ANALYTICS_SDK_BLOCK);
            enableDefault(activity, KEY_INAPP_UPDATE_BLOCK);
            enableDefault(activity, KEY_KEEP_SCREEN_ON);
        } catch (Throwable t) {
            android.util.Log.w("VPMlbb", "attach failed", t);
        }
    }

    public static void startFpsOverlay(final Activity activity) {
        if (activity == null) return;
        try {
            if (!isEnabled(activity, KEY_SHOW_FPS, false)) {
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
            tv.setTextColor(0xFF00FF66);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            tv.setBackgroundColor(0x88000000);
            tv.setPadding(dp(activity, 4), dp(activity, 2), dp(activity, 4), dp(activity, 2));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            );
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.topMargin = dp(activity, 4);
            tv.setLayoutParams(lp);
            android.view.ViewGroup root = (android.view.ViewGroup) activity.getWindow().getDecorView().getRootView();
            root.addView(tv);
            fpsViewRef = new WeakReference<android.widget.TextView>(tv);
            if (!fpsRunning) {
                fpsRunning = true;
                fpsLast = android.os.SystemClock.uptimeMillis();
                fpsFrames = 0;
                fpsHandler.postDelayed(new Runnable() {
                    @Override public void run() {
                        try {
                            android.widget.TextView t = fpsViewRef == null ? null : fpsViewRef.get();
                            if (t != null && t.getVisibility() == View.VISIBLE) {
                                long now = android.os.SystemClock.uptimeMillis();
                                long dt = now - fpsLast;
                                if (dt > 0) {
                                    int fps = (int) ((fpsFrames * 1000L) / dt);
                                    t.setText("FPS: " + fps);
                                }
                                fpsLast = now;
                                fpsFrames = 0;
                            }
                            fpsFrames++;
                        } catch (Throwable ignored) {}
                        if (fpsRunning) fpsHandler.postDelayed(this, 1000);
                    }
                }, 1000);
            }
        } catch (Throwable ignored) {}
    }

    public static void showMenu(final Activity activity) {
        if (activity == null) return;
        try {
            android.app.Dialog dlg = activeDialog == null ? null : activeDialog.get();
            if (dlg != null && dlg.isShowing()) return;

            final android.widget.ScrollView sv = new android.widget.ScrollView(activity);
            final android.widget.LinearLayout ll = new android.widget.LinearLayout(activity);
            ll.setOrientation(android.widget.LinearLayout.VERTICAL);
            int pad = dp(activity, 16);
            ll.setPadding(pad, pad, pad, pad);
            sv.addView(ll);

            android.widget.TextView title = new android.widget.TextView(activity);
            title.setText("VoidPanther MLBB Patches");
            title.setTextColor(0xFF00E5FF);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            title.setPadding(0, 0, 0, dp(activity, 12));
            ll.addView(title);

            for (int i = 0; i < KEYS.length; i++) {
                final String key = KEYS[i];
                final String label = LABELS[i];
                final android.widget.CheckBox cb = new android.widget.CheckBox(activity);
                cb.setText(label);
                cb.setTextColor(Color.WHITE);
                cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                cb.setChecked(isEnabled(activity, key));
                cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                        setEnabled(activity, key, isChecked);
                        if (key.equals(KEY_SHOW_FPS)) {
                            startFpsOverlay(activity);
                        }
                    }
                });
                ll.addView(cb);
            }

            android.widget.Button close = new android.widget.Button(activity);
            close.setText("Close");
            close.setTextColor(Color.WHITE);
            close.setBackgroundColor(0xFF303040);
            close.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    try {
                        android.app.Dialog d = activeDialog == null ? null : activeDialog.get();
                        if (d != null) d.dismiss();
                    } catch (Throwable ignored) {}
                }
            });
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cp.topMargin = dp(activity, 16);
            close.setLayoutParams(cp);
            ll.addView(close);

            AlertDialog.Builder b = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog);
            b.setView(sv);
            AlertDialog d = b.create();
            try {
                d.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xFF161622));
            } catch (Throwable ignored) {}
            d.show();
            activeDialog = new WeakReference<android.app.Dialog>(d);
        } catch (Throwable t) {
            android.util.Log.w("VPMlbb", "showMenu failed", t);
        }
    }

    private static int dp(Context context, int v) {
        try {
            return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v,
                context.getResources().getDisplayMetrics()
            );
        } catch (Throwable ignored) {
            return v;
        }
    }
}
