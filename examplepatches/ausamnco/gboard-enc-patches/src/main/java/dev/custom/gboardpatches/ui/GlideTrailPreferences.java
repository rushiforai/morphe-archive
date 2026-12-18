package dev.custom.gboardpatches.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Central preference & runtime bridge for Encarnian Gboard Patches.
 * Obfuscated AndroidX Preference field/method names are populated dynamically at patch time
 * via {@link #initPatchBindings()}, ensuring resilience across Gboard releases.
 */
public class GlideTrailPreferences {

    // --- Glide Trail Preference Keys ---
    public static final String PREF_MASTER_ENABLED = "pref_key_glide_trail_custom_enabled";
    public static final String PREF_RAINBOW = "pref_key_glide_trail_rainbow";
    public static final String PREF_RAINBOW_SPEED = "pref_key_glide_trail_rainbow_speed";
    public static final String PREF_COLOR_WHEEL = "pref_key_glide_trail_color_wheel";
    public static final String PREF_CUSTOM_COLOR = "pref_key_glide_trail_custom_color";
    public static final String PREF_OPACITY = "pref_key_glide_trail_opacity";
    public static final String PREF_SPEED_MS = "pref_key_glide_trail_speed_ms";
    public static final String PREF_WIDTH_DP = "pref_key_glide_trail_width_dp";
    public static final String PREF_LENGTH_PTS = "pref_key_glide_trail_length_pts";

    // --- Backspace Repeat Haptics & Modern Keypress Haptics Preference Keys ---
    public static final String PREF_MODERN_HAPTICS = "pref_key_enc_modern_keypress_haptics";
    public static final String PREF_BACKSPACE_ENABLED = "pref_key_backspace_repeat_haptic";
    public static final String PREF_BACKSPACE_STYLE = "pref_key_backspace_repeat_haptic_style";
    public static final String PREF_BACKSPACE_STRENGTH_MS = "pref_key_backspace_repeat_haptic_strength_ms";
    public static final String PREF_BACKSPACE_INTERVAL = "pref_key_backspace_repeat_haptic_interval";

    // --- Rounded Keyboard Panel + Top Toolbar Clearance Preference Keys ---
    public static final String PREF_ROUNDED_ENABLED = "pref_key_enc_rounded_panel_enabled";
    public static final String PREF_ROUNDED_TOP_DP = "pref_key_enc_rounded_top_dp";
    public static final String PREF_ROUNDED_BOTTOM_DP = "pref_key_enc_rounded_bottom_dp";
    public static final String PREF_ROUNDED_AUTO_CLEARANCE = "pref_key_enc_rounded_auto_clearance";
    public static final String PREF_ROUNDED_EXTRA_TOP_DP = "pref_key_enc_rounded_extra_top_dp";

    // --- Frosted Glass Preference Keys ---
    public static final String PREF_GLASS_ENABLED = "pref_key_enc_glass_enabled";
    public static final String PREF_GLASS_BLUR_STRENGTH = "pref_key_enc_glass_blur_strength";
    public static final String PREF_GLASS_CUSTOM_BG_TRANSPARENCY = "pref_key_enc_glass_custom_bg_transparency";
    public static final String PREF_GLASS_BG_TRANSPARENCY = "pref_key_enc_glass_bg_transparency";
    public static final String PREF_GLASS_CUSTOM_KEY_TRANSPARENCY = "pref_key_enc_glass_custom_key_transparency";
    public static final String PREF_GLASS_KEY_TRANSPARENCY = "pref_key_enc_glass_key_transparency";
    public static final String PREF_GLASS_SEAMLESS_NAV_BAR = "pref_key_enc_glass_seamless_nav_bar";

    // --- Custom Keyboard Colors Preference Keys ---
    public static final String PREF_COLORS_ENABLED = "pref_key_enc_colors_enabled";
    public static final String PREF_COLOR_BG = "pref_key_enc_color_bg";
    public static final String PREF_COLOR_HEADER = "pref_key_enc_color_header";
    public static final String PREF_COLOR_KEY = "pref_key_enc_color_key";
    public static final String PREF_COLOR_MODIFIER = "pref_key_enc_color_modifier";
    public static final String PREF_COLOR_SPACEBAR = "pref_key_enc_color_spacebar";
    public static final String PREF_COLOR_ACTION = "pref_key_enc_color_action";
    public static final String PREF_COLOR_TEXT = "pref_key_enc_color_text";
    public static final String PREF_COLOR_ACTION_TEXT = "pref_key_enc_color_action_text";

    // --- Enter Key Preference Keys ---
    public static final String PREF_DISABLE_ONE_HANDED_ENTER = "pref_key_enc_disable_one_handed_enter";
    public static final String PREF_SEND_ENTER_TASKER = "pref_key_send_enter_tasker_event";

    // --- Utility Preference Keys ---
    public static final String PREF_TRY_KEYBOARD = "pref_key_enc_try_keyboard";

    // --- Cached process context & throttled runtime flags ---
    private static volatile Context sAppContext;
    private static volatile long sLastModernHapticsCheckMs = 0L;
    private static volatile boolean sModernHapticsEnabled = true;
    private static volatile long sLastOneHandedCheckMs = 0L;
    private static volatile boolean sDisableOneHandedEnter = true;

    // --- Dynamically injected obfuscated AndroidX Preference symbols ---
    public static String FIELD_PREF_KEY = "r";
    public static String FIELD_PREF_CONTEXT = "j";
    public static String METHOD_SET_SUMMARY = "n";
    public static String METHOD_FIND_PREF = "t";
    public static String METHOD_GROUP_COUNT = "k";
    public static String METHOD_GROUP_GET = "o";
    public static String METHOD_SET_CHECKED = "k";

    static {
        initPatchBindings();
    }

    /**
     * Populated at patch time by GboardSettingsUiBridgePatch with exact target APK symbols.
     */
    private static void initPatchBindings() {
        // Default values above are replaced at patch time if obfuscated names change.
    }

    /**
     * Caches the process Application context from safe Android entry points so runtime hooks
     * (Modern Keypress Haptics, Rounded Panel, Disable One-Handed Enter) can read preferences
     * reliably without relying on hidden API reflection.
     */
    public static void rememberContext(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            sAppContext = (app != null) ? app : context;
        } catch (Throwable ignored) {}
    }

    /**
     * Resolves a usable process Context, preferring the cached Application context and
     * falling back to ActivityThread / AppGlobals only if needed on cold start.
     */
    public static Context resolveProcessContext() {
        Context cached = sAppContext;
        if (cached != null) return cached;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method m = at.getMethod("currentApplication");
            Object app = m.invoke(null);
            if (app instanceof Context) {
                sAppContext = (Context) app;
                return sAppContext;
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> ag = Class.forName("android.app.AppGlobals");
            Method m = ag.getMethod("getInitialApplication");
            Object app = m.invoke(null);
            if (app instanceof Context) {
                sAppContext = (Context) app;
                return sAppContext;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void invalidateRuntimeCaches() {
        sLastModernHapticsCheckMs = 0L;
        sLastOneHandedCheckMs = 0L;
        try {
            RoundedPanelRuntime.invalidateCache();
        } catch (Throwable ignored) {}
        try {
            dev.custom.gboardpatches.ui.frostedglass.GboardFrostedGlassRuntime.invalidateSettings();
        } catch (Throwable ignored) {}
        try {
            CustomColorsRuntime.invalidateCache();
        } catch (Throwable ignored) {}
    }

    /**
     * Hooked inside PressEffectPlayerImpl.k(Vibrator)Z right after reading vibration_effect_min_sdk.
     * When Modern Keypress Haptics is enabled, lowers the SDK gate to 30L so Gboard activates
     * Android VibrationEffect.Composition (PRIMITIVE_CLICK) on supported hardware while leaving
     * SDK_INT >= 30 and areAllPrimitivesSupported() checks intact.
     */
    public static long overrideVibrationMinSdk(long stockMinSdk) {
        try {
            long now = SystemClock.uptimeMillis();
            if (sLastModernHapticsCheckMs == 0L || (now - sLastModernHapticsCheckMs) >= 500L) {
                Context ctx = resolveProcessContext();
                if (ctx != null) {
                    sLastModernHapticsCheckMs = now;
                    sModernHapticsEnabled = getPrefBoolean(ctx, PREF_MODERN_HAPTICS, true);
                }
            }
            if (sModernHapticsEnabled) {
                return stockMinSdk < 30L ? stockMinSdk : 30L;
            }
        } catch (Throwable ignored) {}
        return stockMinSdk;
    }

    /**
     * Hooked at the return of Gboard's keyboard-state helper (..., EditorInfo)J that emits
     * SHOW_ONE_HANDED_MODE_SWITCH (0x800000000L) for long-press Enter.
     * Clears only that bit when enabled, leaving toolbar/settings one-handed mode intact.
     */
    public static long filterOneHandedEnterFlag(long stateFlags) {
        final long SHOW_ONE_HANDED_MODE_SWITCH = 0x800000000L;
        if ((stateFlags & SHOW_ONE_HANDED_MODE_SWITCH) == 0L) {
            return stateFlags;
        }
        try {
            long now = SystemClock.uptimeMillis();
            if (sLastOneHandedCheckMs == 0L || (now - sLastOneHandedCheckMs) >= 500L) {
                Context ctx = resolveProcessContext();
                if (ctx != null) {
                    sLastOneHandedCheckMs = now;
                    sDisableOneHandedEnter = getPrefBoolean(ctx, PREF_DISABLE_ONE_HANDED_ENTER, true);
                }
            }
            if (sDisableOneHandedEnter) {
                return stateFlags & ~SHOW_ONE_HANDED_MODE_SWITCH;
            }
        } catch (Throwable ignored) {}
        return stateFlags;
    }

    /**
     * Opens a quick test dialog with a focused EditText so users can test haptics,
     * glide trail, rounded corners, toolbar clearance, and long-press Enter right from settings.
     */
    public static void showTryKeyboardDialog(final Context context) {
        if (context == null) return;
        try {
            LinearLayout container = new LinearLayout(context);
            container.setOrientation(LinearLayout.VERTICAL);
            int padH = UiThemeHelper.dpToPx(context, 20);
            int padV = UiThemeHelper.dpToPx(context, 12);
            container.setPadding(padH, padV, padH, padV);

            final EditText input = new EditText(context);
            input.setHint("Type, glide, hold backspace, or long-press Enter...");
            input.setMinLines(3);
            input.setMaxLines(5);
            input.setSingleLine(false);
            container.addView(input);

            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Try keyboard");
            builder.setView(container);
            builder.setNeutralButton("Clear", null);
            builder.setPositiveButton("Close", null);

            final AlertDialog dialog = builder.create();
            Window w = dialog.getWindow();
            if (w != null) {
                w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            }
            dialog.show();

            try {
                if (dialog.getButton(AlertDialog.BUTTON_NEUTRAL) != null) {
                    dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new android.view.View.OnClickListener() {
                        @Override
                        public void onClick(android.view.View v) {
                            input.setText("");
                        }
                    });
                }
            } catch (Throwable ignored) {}

            input.requestFocus();
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                        }
                    } catch (Throwable ignored) {}
                }
            }, 150L);
        } catch (Throwable ignored) {}
    }

    /**
     * Called from PreferenceFragmentCompat.onPreferenceTreeClick(Preference)Z when a preference is tapped.
     * @return true if the click was handled by one of our custom dialogs, false to fall through to Gboard.
     */
    public static boolean onPreferenceClick(Object preference) {
        if (preference == null) return false;
        try {
            String key = getKey(preference);
            if (key == null) return false;

            if (PREF_MODERN_HAPTICS.equals(key)
                || PREF_DISABLE_ONE_HANDED_ENTER.equals(key)
                || PREF_ROUNDED_ENABLED.equals(key)
                || PREF_ROUNDED_AUTO_CLEARANCE.equals(key)
                || PREF_GLASS_ENABLED.equals(key)
                || PREF_GLASS_CUSTOM_BG_TRANSPARENCY.equals(key)
                || PREF_GLASS_CUSTOM_KEY_TRANSPARENCY.equals(key)
                || PREF_GLASS_SEAMLESS_NAV_BAR.equals(key)
                || PREF_COLORS_ENABLED.equals(key)) {
                invalidateRuntimeCaches();
                return false;
            }

            if (PREF_TRY_KEYBOARD.equals(key)) {
                Context context = getContext(preference);
                if (context != null) {
                    showTryKeyboardDialog(context);
                }
                return true;
            }

            if (PREF_COLOR_WHEEL.equals(key)) {
                Context context = getContext(preference);
                if (context != null) {
                    ColorWheelDialog.show(context, preference);
                }
                return true;
            }

            if (isCustomColorKey(key)) {
                Context context = getContext(preference);
                if (context != null) {
                    ColorWheelDialog.showForKey(context, preference, key);
                }
                return true;
            }

            if (PREF_SPEED_MS.equals(key)
                || PREF_WIDTH_DP.equals(key)
                || PREF_LENGTH_PTS.equals(key)
                || PREF_OPACITY.equals(key)
                || PREF_RAINBOW_SPEED.equals(key)
                || PREF_BACKSPACE_INTERVAL.equals(key)
                || PREF_ROUNDED_TOP_DP.equals(key)
                || PREF_ROUNDED_BOTTOM_DP.equals(key)
                || PREF_ROUNDED_EXTRA_TOP_DP.equals(key)
                || PREF_GLASS_BLUR_STRENGTH.equals(key)
                || PREF_GLASS_BG_TRANSPARENCY.equals(key)
                || PREF_GLASS_KEY_TRANSPARENCY.equals(key)) {
                Context context = getContext(preference);
                if (context != null) {
                    GlideTrailSliderDialog.show(context, preference, key);
                }
                return true;
            }

            if (PREF_BACKSPACE_STYLE.equals(key)) {
                Context context = getContext(preference);
                if (context != null) {
                    BackspaceHapticsDialog.show(context, preference);
                }
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * Called during PreferenceGroup traversal in CommonPreferenceFragment's base class
     * to initialize dynamic summaries for all custom preferences.
     */
    public static void initSummaries(Object preferenceGroup) {
        if (preferenceGroup == null) return;
        try {
            traverseAndInit(preferenceGroup);
        } catch (Throwable ignored) {}
    }

    private static void traverseAndInit(Object preference) {
        if (preference == null) return;
        try {
            String key = getKey(preference);
            if (key != null) {
                Context context = getContext(preference);
                if (context != null) {
                    updateSummaryForKey(context, preference, key);
                }
            }

            Method getCountMethod = findMethod(preference.getClass(), METHOD_GROUP_COUNT);
            if (getCountMethod == null) {
                getCountMethod = findMethod(preference.getClass(), "getPreferenceCount");
            }
            Method getPrefMethod = findMethod(preference.getClass(), METHOD_GROUP_GET, int.class);
            if (getPrefMethod == null) {
                getPrefMethod = findMethod(preference.getClass(), "getPreference", int.class);
            }

            if (getCountMethod != null && getPrefMethod != null) {
                int count = (Integer) getCountMethod.invoke(preference);
                for (int i = 0; i < count; i++) {
                    Object child = getPrefMethod.invoke(preference, i);
                    traverseAndInit(child);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void updateSummaryForKey(Context context, Object preference, String key) {
        if (context == null || preference == null || key == null) return;
        if (PREF_COLOR_WHEEL.equals(key)) {
            int color = getPrefInt(context, PREF_CUSTOM_COLOR, 0);
            if (color != 0) {
                setSummary(preference, "Active color: " + String.format("#%06X", (0xFFFFFF & color)) + " (Tap to change)");
            } else {
                setSummary(preference, "Using Gboard stock theme color (Tap to pick custom)");
            }
        } else if (PREF_RAINBOW_SPEED.equals(key)) {
            int ms = getPrefInt(context, PREF_RAINBOW_SPEED, 2200);
            setSummary(preference, formatSliderSummary(key, ms));
        } else if (PREF_OPACITY.equals(key)) {
            int pct = getPrefInt(context, PREF_OPACITY, 98);
            setSummary(preference, formatSliderSummary(key, pct));
        } else if (PREF_SPEED_MS.equals(key)) {
            int ms = getPrefInt(context, PREF_SPEED_MS, 1000);
            setSummary(preference, formatSliderSummary(key, ms));
        } else if (PREF_WIDTH_DP.equals(key)) {
            int dp = getPrefInt(context, PREF_WIDTH_DP, 13);
            setSummary(preference, formatSliderSummary(key, dp));
        } else if (PREF_LENGTH_PTS.equals(key)) {
            int pts = getPrefInt(context, PREF_LENGTH_PTS, 20);
            setSummary(preference, formatSliderSummary(key, pts));
        } else if (PREF_BACKSPACE_STYLE.equals(key)) {
            int style = getPrefInt(context, PREF_BACKSPACE_STYLE, 0);
            int strengthMs = getPrefInt(context, PREF_BACKSPACE_STRENGTH_MS, 35);
            setSummary(preference, formatBackspaceStyleSummary(style, strengthMs));
        } else if (PREF_BACKSPACE_INTERVAL.equals(key)) {
            int ms = getPrefInt(context, PREF_BACKSPACE_INTERVAL, 0);
            setSummary(preference, formatSliderSummary(key, ms));
        } else if (PREF_ROUNDED_TOP_DP.equals(key)) {
            int dp = getPrefInt(context, PREF_ROUNDED_TOP_DP, 24);
            setSummary(preference, formatSliderSummary(key, dp));
        } else if (PREF_ROUNDED_BOTTOM_DP.equals(key)) {
            int dp = getPrefInt(context, PREF_ROUNDED_BOTTOM_DP, 0);
            setSummary(preference, formatSliderSummary(key, dp));
        } else if (PREF_ROUNDED_EXTRA_TOP_DP.equals(key)) {
            int dp = getPrefInt(context, PREF_ROUNDED_EXTRA_TOP_DP, 0);
            setSummary(preference, formatSliderSummary(key, dp));
        } else if (PREF_GLASS_BLUR_STRENGTH.equals(key)) {
            int strength = getPrefInt(context, PREF_GLASS_BLUR_STRENGTH, 20);
            setSummary(preference, formatSliderSummary(key, strength));
        } else if (PREF_GLASS_BG_TRANSPARENCY.equals(key)) {
            int pct = getPrefInt(context, PREF_GLASS_BG_TRANSPARENCY, 55);
            setSummary(preference, formatSliderSummary(key, pct));
        } else if (PREF_GLASS_KEY_TRANSPARENCY.equals(key)) {
            int pct = getPrefInt(context, PREF_GLASS_KEY_TRANSPARENCY, 40);
            setSummary(preference, formatSliderSummary(key, pct));
        } else if (isCustomColorKey(key)) {
            int color = getPrefInt(context, key, 0);
            setSummary(preference, formatColorSlotSummary(key, color));
        }
    }

    public static boolean isCustomColorKey(String key) {
        return PREF_COLOR_BG.equals(key)
            || PREF_COLOR_HEADER.equals(key)
            || PREF_COLOR_KEY.equals(key)
            || PREF_COLOR_MODIFIER.equals(key)
            || PREF_COLOR_SPACEBAR.equals(key)
            || PREF_COLOR_ACTION.equals(key)
            || PREF_COLOR_TEXT.equals(key)
            || PREF_COLOR_ACTION_TEXT.equals(key);
    }

    public static String formatColorSlotSummary(String key, int color) {
        if (color != 0) {
            return "Active: " + String.format("#%06X", (0xFFFFFF & color)) + " (Tap to change)";
        }
        if (PREF_COLOR_HEADER.equals(key)) {
            return "Auto — Matches keyboard background color";
        }
        if (PREF_COLOR_MODIFIER.equals(key)) {
            return "Theme default (or matches Letter key color)";
        }
        if (PREF_COLOR_SPACEBAR.equals(key)) {
            return "Theme default (or matches Letter key color)";
        }
        if (PREF_COLOR_ACTION_TEXT.equals(key)) {
            return "Theme default (or matches Key text color)";
        }
        return "Using Gboard theme color (Tap to pick)";
    }

    public static void saveColorSlot(Context context, Object preference, String key, int color) {
        if (context == null || key == null) return;
        savePrefInt(context, key, color);
        if (color != 0 && isCustomColorKey(key)) {
            savePrefBoolean(context, PREF_COLORS_ENABLED, true);
            setSiblingSwitchChecked(preference, PREF_COLORS_ENABLED, true);
        }
        setSummary(preference, formatColorSlotSummary(key, color));
    }

    public static String formatSliderSummary(String key, int value) {
        if (PREF_BACKSPACE_INTERVAL.equals(key)) {
            if (value <= 0) {
                return "Every delete tick (0 ms throttle)";
            }
            return "Minimum " + value + " ms between pulses";
        }
        if (PREF_ROUNDED_TOP_DP.equals(key)) {
            if (value <= 0) {
                return "0 dp — Sharp top corners (Tap to adjust)";
            }
            int autoDp = Math.round(value * RoundedPanelRuntime.AUTO_CLEARANCE_RATIO);
            return value + " dp (Auto toolbar clearance: +" + autoDp + " dp)";
        }
        if (PREF_ROUNDED_BOTTOM_DP.equals(key)) {
            if (value <= 0) {
                return "0 dp — Sharp bottom corners (Tap to adjust)";
            }
            return value + " dp bottom corners (Tap to adjust)";
        }
        if (PREF_ROUNDED_EXTRA_TOP_DP.equals(key)) {
            if (value <= 0) {
                return "+0 dp extra (Auto clearance only — Tap to adjust)";
            }
            return "+" + value + " dp extra top toolbar height (Tap to adjust)";
        }
        if (PREF_GLASS_BLUR_STRENGTH.equals(key)) {
            int radiusPx = dev.custom.gboardpatches.ui.frostedglass.GboardFrostedGlassSettingsRuntime.blurStrengthToRadiusPx(value);
            return "Blur strength: " + value + " (~" + radiusPx + " px radius — Tap to adjust)";
        }
        if (PREF_GLASS_BG_TRANSPARENCY.equals(key)) {
            if (value <= 0) {
                return "0% — Solid background (Tap to adjust)";
            }
            if (value >= 100) {
                return "100% — Fully clear glass (Tap to adjust)";
            }
            return "Background transparency: " + value + "% (Tap to adjust)";
        }
        if (PREF_GLASS_KEY_TRANSPARENCY.equals(key)) {
            if (value <= 0) {
                return "0% — Solid keycaps (Tap to adjust)";
            }
            if (value >= 100) {
                return "100% — Borderless transparent keycaps (Tap to adjust)";
            }
            return "Keycap transparency: " + value + "% (Tap to adjust)";
        }
        if (PREF_OPACITY.equals(key)) {
            return "Opacity: " + value + "% (Tap to adjust)";
        }
        if (PREF_RAINBOW_SPEED.equals(key)) {
            return "Cycle speed: " + value + " ms per loop (Tap to adjust)";
        }
        if (PREF_SPEED_MS.equals(key)) {
            return "Current: " + value + " ms (Tap to adjust)";
        }
        if (PREF_WIDTH_DP.equals(key)) {
            return "Current: " + value + " dp (Tap to adjust)";
        }
        if (PREF_LENGTH_PTS.equals(key)) {
            return "Current: " + value + " points (Tap to adjust)";
        }
        return "Current: " + value;
    }

    public static String formatBackspaceStyleSummary(int style, int strengthMs) {
        switch (style) {
            case 1:
                return "Light crisp tick (Text handle click)";
            case 2:
                return "Subtle release (Soft key-up click)";
            case 3:
                return "Custom strength (" + strengthMs + "% / ms)";
            default:
                return "Match Gboard keypress (Default)";
        }
    }

    public static String getKey(Object preference) {
        if (preference == null) return null;
        try {
            Field f = getField(preference.getClass(), FIELD_PREF_KEY);
            if (f != null) {
                f.setAccessible(true);
                Object val = f.get(preference);
                if (val instanceof String) return (String) val;
            }
        } catch (Throwable ignored) {}

        try {
            Method m = preference.getClass().getMethod("getKey");
            Object val = m.invoke(preference);
            if (val instanceof String) return (String) val;
        } catch (Throwable ignored) {}

        return null;
    }

    public static Context getContext(Object preference) {
        if (preference == null) return null;
        try {
            Field f = getField(preference.getClass(), FIELD_PREF_CONTEXT);
            if (f != null) {
                f.setAccessible(true);
                Object val = f.get(preference);
                if (val instanceof Context) {
                    Context ctx = (Context) val;
                    rememberContext(ctx);
                    return ctx;
                }
            }
        } catch (Throwable ignored) {}

        try {
            Method m = preference.getClass().getMethod("getContext");
            Object val = m.invoke(preference);
            if (val instanceof Context) {
                Context ctx = (Context) val;
                rememberContext(ctx);
                return ctx;
            }
        } catch (Throwable ignored) {}

        return null;
    }

    public static void setSummary(Object preference, CharSequence summary) {
        if (preference == null) return;
        try {
            Method m = findMethod(preference.getClass(), METHOD_SET_SUMMARY, CharSequence.class);
            if (m != null) {
                m.setAccessible(true);
                m.invoke(preference, summary);
                return;
            }
        } catch (Throwable ignored) {}

        try {
            Method m = findMethod(preference.getClass(), "setSummary", CharSequence.class);
            if (m != null) {
                m.setAccessible(true);
                m.invoke(preference, summary);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Visually updates a sibling TwoStatePreference (e.g., SwitchPreferenceCompat) in the same hierarchy.
     */
    public static void setSiblingSwitchChecked(Object anchorPreference, String targetKey, boolean checked) {
        if (anchorPreference == null || targetKey == null) return;
        try {
            Object target = null;
            Method findPref = findMethod(anchorPreference.getClass(), METHOD_FIND_PREF, String.class);
            if (findPref != null) {
                findPref.setAccessible(true);
                target = findPref.invoke(anchorPreference, targetKey);
            }
            if (target == null) {
                Method stdFind = findMethod(anchorPreference.getClass(), "findPreferenceInHierarchy", String.class);
                if (stdFind != null) {
                    stdFind.setAccessible(true);
                    target = stdFind.invoke(anchorPreference, targetKey);
                }
            }
            if (target != null) {
                Method setChecked = findMethod(target.getClass(), METHOD_SET_CHECKED, boolean.class);
                if (setChecked != null) {
                    setChecked.setAccessible(true);
                    setChecked.invoke(target, checked);
                    return;
                }
                Method stdSetChecked = findMethod(target.getClass(), "setChecked", boolean.class);
                if (stdSetChecked != null) {
                    stdSetChecked.setAccessible(true);
                    stdSetChecked.invoke(target, checked);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static SharedPreferences getPrefs(Context context) {
        if (context == null) return null;
        try {
            Context deContext = getDeviceProtectedContext(context);
            if (deContext != null) {
                SharedPreferences p = PreferenceManager.getDefaultSharedPreferences(deContext);
                if (p != null) return p;
            }
        } catch (Throwable ignored) {}
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static int getPrefInt(Context context, String key, int defValue) {
        if (context == null || key == null) return defValue;
        try {
            Context deContext = getDeviceProtectedContext(context);
            if (deContext != null) {
                SharedPreferences dePrefs = PreferenceManager.getDefaultSharedPreferences(deContext);
                if (dePrefs != null && dePrefs.contains(key)) {
                    return dePrefs.getInt(key, defValue);
                }
            }
        } catch (Throwable ignored) {}

        try {
            SharedPreferences cePrefs = PreferenceManager.getDefaultSharedPreferences(context);
            if (cePrefs != null && cePrefs.contains(key)) {
                return cePrefs.getInt(key, defValue);
            }
        } catch (Throwable ignored) {}

        return defValue;
    }

    public static boolean getPrefBoolean(Context context, String key, boolean defValue) {
        if (context == null || key == null) return defValue;
        try {
            Context deContext = getDeviceProtectedContext(context);
            if (deContext != null) {
                SharedPreferences dePrefs = PreferenceManager.getDefaultSharedPreferences(deContext);
                if (dePrefs != null && dePrefs.contains(key)) {
                    return dePrefs.getBoolean(key, defValue);
                }
            }
        } catch (Throwable ignored) {}

        try {
            SharedPreferences cePrefs = PreferenceManager.getDefaultSharedPreferences(context);
            if (cePrefs != null && cePrefs.contains(key)) {
                return cePrefs.getBoolean(key, defValue);
            }
        } catch (Throwable ignored) {}

        return defValue;
    }

    public static void saveCustomColor(Context context, Object preference, int color) {
        if (context == null) return;
        savePrefInt(context, PREF_CUSTOM_COLOR, color);
        if (color != 0) {
            // Selecting a solid color disables Rainbow RGB both in storage and visually in the UI
            savePrefBoolean(context, PREF_RAINBOW, false);
            setSiblingSwitchChecked(preference, PREF_RAINBOW, false);
        }
    }

    public static void saveCustomColor(Context context, int color) {
        saveCustomColor(context, null, color);
    }

    public static void savePrefInt(Context context, String key, int value) {
        if (context == null || key == null) return;
        rememberContext(context);
        boolean enableGlideMaster = key.startsWith("pref_key_glide_trail_");
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
            if (prefs != null) {
                SharedPreferences.Editor ed = prefs.edit().putInt(key, value);
                if (enableGlideMaster) {
                    ed.putBoolean(PREF_MASTER_ENABLED, true);
                }
                ed.commit();
            }
        } catch (Throwable ignored) {}

        try {
            Context deContext = getDeviceProtectedContext(context);
            if (deContext != null && deContext != context) {
                SharedPreferences dePrefs = PreferenceManager.getDefaultSharedPreferences(deContext);
                if (dePrefs != null) {
                    SharedPreferences.Editor ed = dePrefs.edit().putInt(key, value);
                    if (enableGlideMaster) {
                        ed.putBoolean(PREF_MASTER_ENABLED, true);
                    }
                    ed.commit();
                }
            }
        } catch (Throwable ignored) {}

        invalidateRuntimeCaches();
    }

    public static void savePrefBoolean(Context context, String key, boolean value) {
        if (context == null || key == null) return;
        rememberContext(context);
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
            if (prefs != null) {
                prefs.edit().putBoolean(key, value).commit();
            }
        } catch (Throwable ignored) {}

        try {
            Context deContext = getDeviceProtectedContext(context);
            if (deContext != null && deContext != context) {
                SharedPreferences dePrefs = PreferenceManager.getDefaultSharedPreferences(deContext);
                if (dePrefs != null) {
                    dePrefs.edit().putBoolean(key, value).commit();
                }
            }
        } catch (Throwable ignored) {}

        invalidateRuntimeCaches();
    }

    private static Context getDeviceProtectedContext(Context context) {
        try {
            Method isDeMethod = context.getClass().getMethod("isDeviceProtectedStorage");
            Boolean isDe = (Boolean) isDeMethod.invoke(context);
            if (Boolean.TRUE.equals(isDe)) {
                return context;
            }
            Method createDeMethod = context.getClass().getMethod("createDeviceProtectedStorageContext");
            return (Context) createDeMethod.invoke(context);
        } catch (Throwable ignored) {}
        return null;
    }

    private static Field getField(Class<?> clazz, String name) {
        if (name == null) return null;
        Class<?> cur = clazz;
        while (cur != null && cur != Object.class) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> clazz, String name, Class<?>... paramTypes) {
        if (name == null) return null;
        Class<?> cur = clazz;
        while (cur != null && cur != Object.class) {
            try {
                return cur.getDeclaredMethod(name, paramTypes);
            } catch (NoSuchMethodException e) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }
}
