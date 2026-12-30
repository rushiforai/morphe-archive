package app.flip.emergency;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Collections;
import java.util.Locale;

/**
 * Shared runtime configuration, patch presence detection, launcher shortcut registration,
 * and Voice Settings screen entry button for all Morphe Google Voice patches.
 */
public final class PatchSettings {
    private static final String TAG = "MorphePatchSettings";

    public static final String PREFS_NAME = "morphe_patch_settings";

    // Emergency override settings
    public static final String KEY_EMERGENCY_ENABLED = "emergency_enabled";
    public static final String KEY_EMERGENCY_TIER1 = "emergency_tier1_telecom";
    public static final String KEY_EMERGENCY_TIER2 = "emergency_tier2_shizuku";
    public static final String KEY_EMERGENCY_TIER3 = "emergency_tier3_power_sos";
    public static final String KEY_EMERGENCY_TEST_SET = "emergency_test_number_set";
    public static final String KEY_EMERGENCY_TEST_NUMBER = "emergency_test_number";
    public static final String KEY_EMERGENCY_LAST_STATUS = "emergency_last_status";
    public static final String KEY_EMERGENCY_LAST_TIME = "emergency_last_time";

    // Stock Voice relay settings
    public static final String KEY_RELAY_USER_OVERRIDE = "relay_user_override";
    public static final String KEY_RELAY_ENABLED = "relay_enabled";
    public static final String KEY_RELAY_FALLBACK_DELAY_MS = "relay_fallback_delay_ms";
    public static final String KEY_RELAY_STRICT_MUTE = "relay_strict_audio_mute";
    public static final String KEY_RELAY_LAST_STATUS = "relay_last_status";
    public static final String KEY_RELAY_LAST_TIME = "relay_last_time";

    // Other extension live toggles (read directly by CallRecorder, VoiceLog)
    public static final String KEY_CALLRECORD_ENABLED = "callrecord_enabled";
    public static final String KEY_DEBUGLOG_ENABLED = "debuglog_enabled";

    // Manifest metadata keys
    static final String META_PATCH_SETTINGS_ENABLED = "app.flip.patchsettings.ENABLED";
    static final String META_EMERGENCY_ENABLED = "app.flip.emergency.ENABLED";
    static final String META_EMERGENCY_DEV_CONTROLS = "app.flip.emergency.DEV_TIER_CONTROLS";
    static final String META_EMERGENCY_TEST_NUMBER = "app.flip.emergency.TEST_NUMBER";
    static final String META_RELAY_ENABLED = "app.flip.relay.ENABLED";
    static final String META_RELAY_GMS_PACKAGE = "app.flip.relay.GMS_PACKAGE";

    static final String DEFAULT_GMS_PACKAGE = "app.morphe.android.gms";
    public static final long DEFAULT_RELAY_FALLBACK_DELAY_MS = 2_000L;

    private static final String SHORTCUT_ID = "morphe_patch_settings";
    private static final String FAB_TAG = "morphe_patch_settings_fab";

    private PatchSettings() {
    }

    public static SharedPreferences prefs(Context context) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        return app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // region Installed patch detection.

    public static boolean isPatchSettingsInstalled(Context context) {
        return getMetaBoolean(context, META_PATCH_SETTINGS_ENABLED, false);
    }

    public static boolean isEmergencyPatchInstalled(Context context) {
        return getMetaBoolean(context, META_EMERGENCY_ENABLED, false);
    }

    public static boolean isEmergencyDevControlsInstalled(Context context) {
        return getMetaBoolean(context, META_EMERGENCY_DEV_CONTROLS, false);
    }

    public static boolean isRelayPatchInstalled(Context context) {
        return getMetaBoolean(context, META_RELAY_ENABLED, false);
    }

    public static boolean isCallRecordPatchInstalled(Context context) {
        return hasProvider(context, context.getPackageName() + ".callrecord");
    }

    public static boolean isDebugLogPatchInstalled(Context context) {
        return hasProvider(context, context.getPackageName() + ".voicelog");
    }

    private static boolean hasProvider(Context context, String authority) {
        if (context == null) return false;
        try {
            return context.getPackageManager().resolveContentProvider(authority, 0) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // endregion

    // region Emergency settings.

    public static boolean isEmergencyEnabled(Context context) {
        if (context == null || !isEmergencyDevControlsInstalled(context)) return true;
        return prefs(context).getBoolean(KEY_EMERGENCY_ENABLED, true);
    }

    public static void setEmergencyEnabled(Context context, boolean enabled) {
        if (!isEmergencyDevControlsInstalled(context)) return;
        prefs(context).edit().putBoolean(KEY_EMERGENCY_ENABLED, enabled).apply();
    }

    public static boolean isEmergencyTier1Enabled(Context context) {
        if (context == null || !isEmergencyDevControlsInstalled(context)) return true;
        return prefs(context).getBoolean(KEY_EMERGENCY_TIER1, true);
    }

    public static void setEmergencyTier1Enabled(Context context, boolean enabled) {
        if (!isEmergencyDevControlsInstalled(context)) return;
        prefs(context).edit().putBoolean(KEY_EMERGENCY_TIER1, enabled).apply();
    }

    public static boolean isEmergencyTier2Enabled(Context context) {
        if (context == null || !isEmergencyDevControlsInstalled(context)) return true;
        return prefs(context).getBoolean(KEY_EMERGENCY_TIER2, true);
    }

    public static void setEmergencyTier2Enabled(Context context, boolean enabled) {
        if (!isEmergencyDevControlsInstalled(context)) return;
        prefs(context).edit().putBoolean(KEY_EMERGENCY_TIER2, enabled).apply();
    }

    public static boolean isEmergencyTier3Enabled(Context context) {
        if (context == null || !isEmergencyDevControlsInstalled(context)) return true;
        return prefs(context).getBoolean(KEY_EMERGENCY_TIER3, true);
    }

    public static void setEmergencyTier3Enabled(Context context, boolean enabled) {
        if (!isEmergencyDevControlsInstalled(context)) return;
        prefs(context).edit().putBoolean(KEY_EMERGENCY_TIER3, enabled).apply();
    }

    /**
     * Returns the effective custom test emergency number.
     * Runtime value set in Patch Settings overrides any build-time manifest metadata
     * (including clearing it to empty string).
     */
    public static String getEffectiveTestNumber(Context context) {
        if (context == null) return "";
        SharedPreferences p = prefs(context);
        if (p.getBoolean(KEY_EMERGENCY_TEST_SET, false)) {
            return cleanDialString(p.getString(KEY_EMERGENCY_TEST_NUMBER, ""));
        }
        return getBuildTimeTestNumber(context);
    }

    public static String getBuildTimeTestNumber(Context context) {
        String raw = getMetaString(context, META_EMERGENCY_TEST_NUMBER, "");
        return cleanDialString(raw);
    }

    public static void setTestNumber(Context context, String rawNumber) {
        String cleaned = cleanDialString(rawNumber);
        prefs(context).edit()
                .putBoolean(KEY_EMERGENCY_TEST_SET, true)
                .putString(KEY_EMERGENCY_TEST_NUMBER, cleaned)
                .apply();
    }

    public static void recordEmergencyStatus(Context context, String status) {
        if (context == null) return;
        prefs(context).edit()
                .putString(KEY_EMERGENCY_LAST_STATUS, status == null ? "" : status)
                .putLong(KEY_EMERGENCY_LAST_TIME, System.currentTimeMillis())
                .apply();
    }

    public static String getLastEmergencyStatus(Context context) {
        return prefs(context).getString(KEY_EMERGENCY_LAST_STATUS, "");
    }

    public static long getLastEmergencyTime(Context context) {
        return prefs(context).getLong(KEY_EMERGENCY_LAST_TIME, 0L);
    }

    // endregion

    // region Stock Voice relay settings.

    /**
     * Auto-activates whenever Stock Voice relay patch is installed, stock Google Voice is installed,
     * and Notification Access is granted — unless the user explicitly toggled Relay off.
     */
    public static boolean isRelayEffectivelyEnabled(Context context) {
        if (context == null || !isRelayPatchInstalled(context)) return false;
        SharedPreferences p = prefs(context);
        if (p.getBoolean(KEY_RELAY_USER_OVERRIDE, false) && !p.getBoolean(KEY_RELAY_ENABLED, true)) {
            return false;
        }
        return StockVoiceRelay.isStockVoiceInstalled(context)
                && StockVoiceRelay.isNotificationListenerGranted(context);
    }

    public static boolean isRelaySwitchChecked(Context context) {
        if (context == null) return false;
        SharedPreferences p = prefs(context);
        if (p.getBoolean(KEY_RELAY_USER_OVERRIDE, false)) {
            return p.getBoolean(KEY_RELAY_ENABLED, true);
        }
        return StockVoiceRelay.isStockVoiceInstalled(context)
                && StockVoiceRelay.isNotificationListenerGranted(context);
    }

    public static void setRelayEnabled(Context context, boolean enabled) {
        prefs(context).edit()
                .putBoolean(KEY_RELAY_USER_OVERRIDE, true)
                .putBoolean(KEY_RELAY_ENABLED, enabled)
                .apply();
    }

    public static long getRelayFallbackDelayMs(Context context) {
        if (context == null) return DEFAULT_RELAY_FALLBACK_DELAY_MS;
        long val = prefs(context).getLong(KEY_RELAY_FALLBACK_DELAY_MS, DEFAULT_RELAY_FALLBACK_DELAY_MS);
        if (val == 0L || val == 1_000L || val == 2_000L || val == 3_000L) {
            return val;
        }
        return DEFAULT_RELAY_FALLBACK_DELAY_MS;
    }

    public static void setRelayFallbackDelayMs(Context context, long delayMs) {
        long safe = (delayMs == 0L || delayMs == 1_000L || delayMs == 2_000L || delayMs == 3_000L)
                ? delayMs
                : DEFAULT_RELAY_FALLBACK_DELAY_MS;
        prefs(context).edit().putLong(KEY_RELAY_FALLBACK_DELAY_MS, safe).apply();
    }

    public static boolean isRelayStrictAudioMuteEnabled(Context context) {
        if (context == null) return false;
        return prefs(context).getBoolean(KEY_RELAY_STRICT_MUTE, false);
    }

    public static void setRelayStrictAudioMuteEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_RELAY_STRICT_MUTE, enabled).apply();
    }

    public static String getGmsPackage(Context context) {
        String pkg = getMetaString(context, META_RELAY_GMS_PACKAGE, DEFAULT_GMS_PACKAGE);
        return pkg.isEmpty() ? DEFAULT_GMS_PACKAGE : pkg;
    }

    public static void recordRelayStatus(Context context, String status) {
        if (context == null) return;
        prefs(context).edit()
                .putString(KEY_RELAY_LAST_STATUS, status == null ? "" : status)
                .putLong(KEY_RELAY_LAST_TIME, System.currentTimeMillis())
                .apply();
    }

    public static String getLastRelayStatus(Context context) {
        return prefs(context).getString(KEY_RELAY_LAST_STATUS, "");
    }

    public static long getLastRelayTime(Context context) {
        return prefs(context).getLong(KEY_RELAY_LAST_TIME, 0L);
    }

    // endregion

    // region CallRecorder & reset.

    public static boolean isCallRecordEnabled(Context context) {
        if (context == null) return true;
        return prefs(context).getBoolean(KEY_CALLRECORD_ENABLED, true);
    }

    public static void setCallRecordEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_CALLRECORD_ENABLED, enabled).apply();
    }

    public static void resetAll(Context context) {
        prefs(context).edit().clear().apply();
    }

    // endregion

    // region Shared utilities.

    public static String cleanDialString(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.toLowerCase(Locale.US).startsWith("tel:")) {
            s = s.substring(4).trim();
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= '0' && c <= '9') || c == '*' || c == '#' || (c == '+' && sb.length() == 0)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static boolean isXiaomiDevice() {
        String mfr = Build.MANUFACTURER == null ? "" : Build.MANUFACTURER.toLowerCase(Locale.US);
        String brand = Build.BRAND == null ? "" : Build.BRAND.toLowerCase(Locale.US);
        return mfr.contains("xiaomi") || mfr.contains("redmi") || mfr.contains("poco")
                || brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco");
    }

    static boolean getMetaBoolean(Context context, String key, boolean defaultValue) {
        if (context == null) return defaultValue;
        try {
            ApplicationInfo ai = context.getPackageManager().getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA);
            if (ai != null && ai.metaData != null && ai.metaData.containsKey(key)) {
                return ai.metaData.getBoolean(key, defaultValue);
            }
        } catch (Throwable ignored) {
        }
        return defaultValue;
    }

    static int getMetaInt(Context context, String key, int defaultValue) {
        if (context == null) return defaultValue;
        try {
            ApplicationInfo ai = context.getPackageManager().getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA);
            if (ai != null && ai.metaData != null && ai.metaData.containsKey(key)) {
                return ai.metaData.getInt(key, defaultValue);
            }
        } catch (Throwable ignored) {
        }
        return defaultValue;
    }

    static String getMetaString(Context context, String key, String defaultValue) {
        if (context == null) return defaultValue;
        try {
            ApplicationInfo ai = context.getPackageManager().getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA);
            if (ai != null && ai.metaData != null && ai.metaData.containsKey(key)) {
                String val = ai.metaData.getString(key);
                if (val != null) return val.trim();
            }
        } catch (Throwable ignored) {
        }
        return defaultValue;
    }

    // endregion

    // region Entry points (launcher dynamic shortcut + Voice Settings button).

    /**
     * Registers a long-press home-screen shortcut ("Patch settings") while preserving
     * any existing dynamic shortcuts created by Google Voice.
     */
    public static void registerLauncherShortcut(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 25) return;
        if (!isPatchSettingsInstalled(context)) return;
        try {
            ShortcutManager sm = context.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent intent = new Intent(context, PatchSettingsActivity.class);
            intent.setAction(Intent.ACTION_VIEW);

            Bitmap bmp = createShortcutBitmap();
            Icon icon = Build.VERSION.SDK_INT >= 26
                    ? Icon.createWithAdaptiveBitmap(bmp)
                    : Icon.createWithBitmap(bmp);

            ShortcutInfo shortcut = new ShortcutInfo.Builder(context, SHORTCUT_ID)
                    .setShortLabel("Patch settings")
                    .setLongLabel("Voice patch settings")
                    .setIcon(icon)
                    .setIntent(intent)
                    .build();

            sm.addDynamicShortcuts(Collections.singletonList(shortcut));
        } catch (Throwable t) {
            Log.w(TAG, "Could not register Patch settings shortcut: " + t.getMessage());
        }
    }

    private static Bitmap createShortcutBitmap() {
        final int size = 108;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        canvas.drawColor(0xFF1A73E8);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xFFFFFFFF);
        paint.setStrokeWidth(5f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStyle(Paint.Style.STROKE);

        // Draw 3 crisp horizontal slider tracks + knobs centered inside the adaptive safe zone.
        float left = 31f;
        float right = 77f;
        float[] ys = {40f, 54f, 68f};
        float[] knobs = {47f, 63f, 43f};

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(0xFFFFFFFF);
        fill.setStyle(Paint.Style.FILL);

        for (int i = 0; i < 3; i++) {
            canvas.drawLine(left, ys[i], right, ys[i], paint);
            canvas.drawCircle(knobs[i], ys[i], 6f, fill);
        }
        return bmp;
    }

    /**
     * Injects a subtle, edge-to-edge-safe "Patch settings" pill into Google Voice's
     * PreferencesActivity so the user can jump directly to Patch settings from Voice > Settings.
     */
    public static void attachSettingsEntryIfNeeded(final Activity activity) {
        if (activity == null || !isPatchSettingsInstalled(activity)) return;
        String name = activity.getClass().getName();
        if (!name.equals("com.google.android.apps.voice.preferences.PreferencesActivity")
                && !name.endsWith(".PreferencesActivity")) {
            return;
        }
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            ViewGroup container = (ViewGroup) content;
            if (container.findViewWithTag(FAB_TAG) != null) return;

            boolean dark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

            final int baseBottomMargin = dp(activity, 18);
            final int rightMargin = dp(activity, 16);

            TextView pill = new TextView(activity);
            pill.setTag(FAB_TAG);
            pill.setText("Patch settings");
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            pill.setTextColor(dark ? 0xFF062E6F : 0xFFFFFFFF);
            pill.setPadding(dp(activity, 18), dp(activity, 12), dp(activity, 18), dp(activity, 12));

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp(activity, 24));
            bg.setColor(dark ? 0xFFA8C7FA : 0xFF1A73E8);
            pill.setBackground(bg);

            if (Build.VERSION.SDK_INT >= 21) {
                pill.setElevation(dp(activity, 6));
            }

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.END);
            lp.rightMargin = rightMargin;
            lp.bottomMargin = baseBottomMargin;
            pill.setLayoutParams(lp);

            if (Build.VERSION.SDK_INT >= 20) {
                pill.setOnApplyWindowInsetsListener((v, insets) -> {
                    int bottomInset = getSystemBottomInset(insets);
                    ViewGroup.LayoutParams raw = v.getLayoutParams();
                    if (raw instanceof ViewGroup.MarginLayoutParams) {
                        ((ViewGroup.MarginLayoutParams) raw).bottomMargin = baseBottomMargin + bottomInset;
                        v.setLayoutParams(raw);
                    }
                    return insets;
                });
            }

            pill.setOnClickListener(v -> {
                try {
                    activity.startActivity(new Intent(activity, PatchSettingsActivity.class));
                } catch (Throwable t) {
                    Log.e(TAG, "Could not launch PatchSettingsActivity", t);
                }
            });

            container.addView(pill);
            if (Build.VERSION.SDK_INT >= 20) {
                pill.requestApplyInsets();
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not attach Patch settings button to PreferencesActivity: " + t.getMessage());
        }
    }

    @SuppressWarnings("deprecation")
    static int getSystemBottomInset(WindowInsets insets) {
        if (insets == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) {
            return insets.getInsets(WindowInsets.Type.systemBars()).bottom;
        }
        return insets.getSystemWindowInsetBottom();
    }

    static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    // endregion
}
