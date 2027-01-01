package dev.abotmaker.ramblerenhancements;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.Settings;

/**
 * Rich tactile keypress haptics engine for Live Themes & Effects.
 * Supports Plip (Koi), Thock (mechanical), Crisp, Bouncy, Soft, Stock, and Off profiles,
 * strictly guarded for minSdk 26 with API 29/30/31/33 upgrades.
 */
final class RamblerLiveThemeHapticsEngine {
    private static final String SETTING_HAPTIC_FEEDBACK_INTENSITY = "haptic_feedback_intensity";
    private static final int KEYCODE_SPACE = 62;
    private static final int KEYCODE_DEL = 67;
    private static final int KEYCODE_ENTER = 66;
    private static final int KEYCODE_ACTION = -10018;

    private static volatile Vibrator cachedVibrator;
    private static volatile Context cachedContextKey;
    private static volatile boolean cachedSupportsClick;
    private static volatile boolean cachedSupportsTick;
    private static volatile boolean cachedSupportsLowTick;
    private static volatile boolean cachedSupportsThud;
    private static volatile boolean cachedSupportsQuickRise;

    private RamblerLiveThemeHapticsEngine() {}

    static void clearForTesting() {
        cachedVibrator = null;
        cachedContextKey = null;
        cachedSupportsClick = cachedSupportsTick = cachedSupportsLowTick = cachedSupportsThud = cachedSupportsQuickRise = false;
    }

    static boolean playKeyHaptic(Context context, RamblerLiveThemesSettings.Config cfg, int keyCode) {
        if (context == null || cfg == null || !cfg.enabled) return false;
        String profile = cfg.hapticProfile;
        if ("stock".equals(profile)) return false;
        if ("off".equals(profile)) return true;
        try {
            if (context.checkSelfPermission(Manifest.permission.VIBRATE) != PackageManager.PERMISSION_GRANTED) return true;
            if (!isSystemTouchFeedbackEnabled(context)) return true;
            Vibrator v = resolveVibrator(context);
            if (v == null || !v.hasVibrator()) return true;
            VibrationEffect effect = buildEffect(profile, cfg.hapticStrength, keyCode, Build.VERSION.SDK_INT,
                    cachedSupportsClick, cachedSupportsTick, cachedSupportsLowTick, cachedSupportsThud, cachedSupportsQuickRise);
            if (effect == null) return true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                v.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH));
            } else {
                vibrateLegacy(v, effect);
            }
        } catch (Throwable ignored) {}
        return true;
    }

    static boolean playPreviewHaptic(Context context, String profile, int strength, int keyCode) {
        if (context == null || profile == null || "off".equals(profile) || "stock".equals(profile)) return false;
        RamblerLiveThemesSettings.Config dummy = new RamblerLiveThemesSettings.Config(
                true, RamblerLiveThemesSettings.PRESET_CUSTOM, "none", "stock", 50, "none", false,
                "none", "teal", "silent", 50, profile, strength, "auto_60");
        return playKeyHaptic(context, dummy, keyCode);
    }

    static VibrationEffect buildEffectForTesting(String profile, int strength, int keyCode, int sdkInt, boolean hasPrimitives) {
        return buildEffect(profile, strength, keyCode, sdkInt,
                hasPrimitives && sdkInt >= Build.VERSION_CODES.R,
                hasPrimitives && sdkInt >= Build.VERSION_CODES.R,
                hasPrimitives && sdkInt >= Build.VERSION_CODES.S,
                hasPrimitives && sdkInt >= Build.VERSION_CODES.S,
                hasPrimitives && sdkInt >= Build.VERSION_CODES.S);
    }

    private static VibrationEffect buildEffect(String profile, int strengthPct, int keyCode, int sdkInt,
            boolean click, boolean tick, boolean lowTick, boolean thud, boolean quickRise) {
        if ("stock".equals(profile) || "off".equals(profile)) return null;
        float s = Math.max(0.15f, Math.min(1.0f, strengthPct * 0.01f));
        boolean isEnter = keyCode == KEYCODE_ENTER || keyCode == KEYCODE_ACTION;
        boolean isSpace = keyCode == KEYCODE_SPACE;
        boolean isDel = keyCode == KEYCODE_DEL;

        if (sdkInt >= Build.VERSION_CODES.R && (click || tick || lowTick || thud || quickRise)) {
            VibrationEffect composed = buildComposed(profile, s, isEnter, isSpace, isDel, sdkInt,
                    click, tick, lowTick, thud, quickRise);
            if (composed != null) return composed;
        }
        if (sdkInt >= Build.VERSION_CODES.Q) {
            return buildPredefined(profile, isEnter, isSpace, isDel);
        }
        return buildLegacyWaveform(profile, s, isEnter, isSpace, isDel);
    }

    private static VibrationEffect buildComposed(String profile, float s, boolean isEnter, boolean isSpace, boolean isDel,
            int sdkInt, boolean click, boolean tick, boolean lowTick, boolean thud, boolean quickRise) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null;
        VibrationEffect.Composition comp = VibrationEffect.startComposition();
        boolean added = false;
        switch (profile) {
            case "plip":
                if (isEnter && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && sdkInt >= Build.VERSION_CODES.S && quickRise && lowTick) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, clampF(s * 0.72f));
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, clampF(s * 0.58f), 26);
                    added = true;
                } else if (isSpace && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && sdkInt >= Build.VERSION_CODES.S && thud) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, clampF(s * 0.68f));
                    added = true;
                } else if (isDel && tick) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, clampF(s * 0.52f));
                    added = true;
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && sdkInt >= Build.VERSION_CODES.S && lowTick) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, clampF(s * 0.62f));
                    added = true;
                } else if (tick) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, clampF(s * 0.56f));
                    added = true;
                }
                break;
            case "thock":
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && sdkInt >= Build.VERSION_CODES.S && thud) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, clampF(s * (isSpace || isEnter ? 0.96f : 0.80f)));
                    if (isEnter && click) comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, clampF(s * 0.48f), 18);
                    added = true;
                } else if (click) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, clampF(s * 0.85f));
                    added = true;
                }
                break;
            case "crisp":
                if (click) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, clampF(s * (isEnter ? 0.92f : isDel ? 0.65f : 0.78f)));
                    added = true;
                } else if (tick) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, clampF(s * 0.75f));
                    added = true;
                }
                break;
            case "bouncy":
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && sdkInt >= Build.VERSION_CODES.S && quickRise && tick) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, clampF(s * 0.65f));
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, clampF(s * (isEnter ? 0.72f : 0.42f)), 16);
                    added = true;
                } else if (tick) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, clampF(s * 0.62f));
                    if (isEnter) comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, clampF(s * 0.80f), 28);
                    added = true;
                }
                break;
            case "soft":
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && sdkInt >= Build.VERSION_CODES.S && lowTick) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, clampF(s * (isEnter ? 0.56f : 0.36f)));
                    added = true;
                } else if (tick) {
                    comp.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, clampF(s * (isEnter ? 0.50f : 0.34f)));
                    added = true;
                }
                break;
            default:
                break;
        }
        return added ? comp.compose() : null;
    }

    private static VibrationEffect buildPredefined(String profile, boolean isEnter, boolean isSpace, boolean isDel) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null;
        return switch (profile) {
            case "thock", "crisp" -> VibrationEffect.createPredefined(
                    isEnter || isSpace ? VibrationEffect.EFFECT_HEAVY_CLICK : VibrationEffect.EFFECT_CLICK);
            case "bouncy" -> VibrationEffect.createPredefined(
                    isEnter ? VibrationEffect.EFFECT_DOUBLE_CLICK : VibrationEffect.EFFECT_TICK);
            case "soft" -> VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK);
            default -> VibrationEffect.createPredefined(
                    isDel ? VibrationEffect.EFFECT_TICK : (isEnter ? VibrationEffect.EFFECT_CLICK : VibrationEffect.EFFECT_TICK));
        };
    }

    private static VibrationEffect buildLegacyWaveform(String profile, float s, boolean isEnter, boolean isSpace, boolean isDel) {
        int amp = Math.max(24, Math.min(255, Math.round(s * (isEnter ? 220f : isSpace ? 190f : isDel ? 140f : 165f))));
        return switch (profile) {
            case "thock" -> VibrationEffect.createOneShot(isEnter ? 24L : 18L, amp);
            case "crisp" -> VibrationEffect.createOneShot(isEnter ? 16L : 10L, amp);
            case "bouncy" -> isEnter
                    ? VibrationEffect.createWaveform(new long[]{0L, 10L, 28L, 12L}, new int[]{0, amp, 0, Math.min(255, amp + 20)}, -1)
                    : VibrationEffect.createOneShot(11L, amp);
            case "soft" -> VibrationEffect.createOneShot(8L, Math.max(20, amp / 2));
            default -> VibrationEffect.createOneShot(isEnter ? 16L : 12L, amp); // plip
        };
    }

    private static float clampF(float v) {
        return Math.max(0.05f, Math.min(1.0f, v));
    }

    @SuppressWarnings("deprecation")
    private static void vibrateLegacy(Vibrator v, VibrationEffect effect) {
        v.vibrate(effect);
    }

    @SuppressWarnings("deprecation")
    private static boolean isSystemTouchFeedbackEnabled(Context context) {
        try {
            var resolver = context.getContentResolver();
            if (Settings.System.getInt(resolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) return false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && Settings.System.getInt(resolver, SETTING_HAPTIC_FEEDBACK_INTENSITY, 1) == 0) return false;
        } catch (Throwable ignored) {}
        return true;
    }

    @SuppressWarnings("deprecation")
    private static Vibrator resolveVibrator(Context context) {
        Context app = context.getApplicationContext();
        Context key = app != null ? app : context;
        if (cachedVibrator != null && cachedContextKey == key) return cachedVibrator;
        Vibrator v;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vm = key.getSystemService(VibratorManager.class);
            v = vm != null ? vm.getDefaultVibrator() : null;
        } else {
            v = key.getSystemService(Vibrator.class);
        }
        if (v != null && v.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                cachedSupportsClick = safeSupports(v, VibrationEffect.Composition.PRIMITIVE_CLICK);
                cachedSupportsTick = safeSupports(v, VibrationEffect.Composition.PRIMITIVE_TICK);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                cachedSupportsLowTick = safeSupports(v, VibrationEffect.Composition.PRIMITIVE_LOW_TICK);
                cachedSupportsThud = safeSupports(v, VibrationEffect.Composition.PRIMITIVE_THUD);
                cachedSupportsQuickRise = safeSupports(v, VibrationEffect.Composition.PRIMITIVE_QUICK_RISE);
            }
        }
        cachedContextKey = key;
        cachedVibrator = v;
        return v;
    }

    private static boolean safeSupports(Vibrator v, int primitive) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false;
        try { return v.areAllPrimitivesSupported(primitive); } catch (Throwable ignored) { return false; }
    }
}
