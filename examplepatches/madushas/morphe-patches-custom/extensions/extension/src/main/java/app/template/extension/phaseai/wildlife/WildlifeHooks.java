package app.template.extension.phaseai.wildlife;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import app.template.extension.phaseai.PhaseAiSettings;

/** Entry points VPN by Google's patches call. All hooks fail open to stock behavior. */
public final class WildlifeHooks {
    private static final String KEY_VPN_LOCKDOWN = "key_pref_vpn_lockdown";
    private static final String KEY_APP_BYPASS = "key_pref_vpn_app_bypass";

    private WildlifeHooks() {}

    /** True suppresses Cobalt, Primes/Westworld and engagement telemetry clients. */
    public static boolean telemetryDisabled() {
        try {
            return WildlifeSettingsStatus.telemetry()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.TELEMETRY, true);
        } catch (Throwable failure) {
            return false;
        }
    }

    private static boolean telemetryFamily(String key) {
        try {
            return telemetryDisabled() && PhaseAiSettings.effectiveBoolean(key, true);
        } catch (Throwable failure) {
            return false;
        }
    }

    public static boolean telemetryCobaltDisabled() {
        return telemetryFamily(PhaseAiSettings.WILDLIFE_TELEMETRY_COBALT);
    }

    public static boolean telemetryWestworldDisabled() {
        return telemetryFamily(PhaseAiSettings.WILDLIFE_TELEMETRY_WESTWORLD);
    }

    public static boolean telemetryPrimesDisabled() {
        return telemetryFamily(PhaseAiSettings.WILDLIFE_TELEMETRY_PRIMES);
    }

    public static boolean telemetryOneGoogleDisabled() {
        return telemetryFamily(PhaseAiSettings.WILDLIFE_TELEMETRY_ONEGOOGLE);
    }

    public static boolean telemetryClearcutDisabled() {
        return telemetryFamily(PhaseAiSettings.WILDLIFE_TELEMETRY_CLEARCUT);
    }

    /**
     * Returns a resolved-true app task (`Ljpo;`) for the Pixel VPN device flag query, or
     * null to fall back to the original Phenotype flag. Built reflectively because the app's
     * task utility (`ilg`) is R8-local to the host APK.
     */
    public static Object pixelVpnDeviceTask() {
        try {
            if (!compatibilityEnabled()
                    || !PhaseAiSettings.effectiveBoolean(PhaseAiSettings.WILDLIFE_PIXEL_FLAG, true)) {
                return null;
            }
            return Class.forName("ilg").getMethod("V", Object.class).invoke(null, Boolean.TRUE);
        } catch (Throwable failure) {
            return null;
        }
    }

    public static boolean mobileNetworkAllowed() {
        try {
            return compatibilityEnabled()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.WILDLIFE_MOBILE_NETWORK, true);
        } catch (Throwable failure) {
            return false;
        }
    }

    public static boolean widerIpEnabled() {
        try {
            return compatibilityEnabled()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.WILDLIFE_WIDER_IP, false);
        } catch (Throwable failure) {
            return false;
        }
    }

    public static boolean eligibilityUiOverride() {
        try {
            return WildlifeSettingsStatus.eligibilityUi()
                    && PhaseAiSettings.effectiveBoolean(PhaseAiSettings.WILDLIFE_ELIGIBILITY_UI, false);
        } catch (Throwable failure) {
            return false;
        }
    }

    private static boolean compatibilityEnabled() {
        return WildlifeSettingsStatus.compatibility();
    }

    /**
     * Replaces the stock Google-only Settings intents for VPN lockdown / app bypass with the
     * standard AOSP VPN settings screen on devices that lack Pixel Settings. Returns true when
     * the fallback activity was started, false to let the original preference handler run.
     */
    public static boolean openSystemVpnSettingsFallback(Object fragment, Object preference) {
        try {
            if (!compatibilityEnabled()
                    || !PhaseAiSettings.effectiveBoolean(PhaseAiSettings.WILDLIFE_FALLBACK_SETTINGS, true)) {
                return false;
            }
            String key = preferenceKey(preference);
            if (!KEY_VPN_LOCKDOWN.equals(key) && !KEY_APP_BYPASS.equals(key)) return false;
            Context context = fragmentContext(fragment);
            if (context == null) return false;
            Intent intent = new Intent("android.settings.VPN_SETTINGS");
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }

    private static String preferenceKey(Object preference) {
        if (preference == null) return null;
        try {
            Object key = preference.getClass().getMethod("getKey").invoke(preference);
            if (key instanceof String) return (String) key;
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Field field = preference.getClass().getDeclaredField("s");
            field.setAccessible(true);
            Object key = field.get(preference);
            if (key instanceof String) return (String) key;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Context fragmentContext(Object fragment) {
        if (fragment == null) return null;
        for (String name : new String[]{"getActivity", "getContext"}) {
            try {
                Object value = fragment.getClass().getMethod(name).invoke(fragment);
                if (value instanceof Context) return (Context) value;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /** Safe Bundle replacement for the missing Google-only AdvancedVpnContentProvider call. */
    public static Object advancedVpnAlwaysOnFallback() {
        try {
            if (!compatibilityEnabled()
                    || !PhaseAiSettings.effectiveBoolean(PhaseAiSettings.WILDLIFE_FALLBACK_SETTINGS, true)) {
                return null;
            }
            return new Bundle();
        } catch (Throwable failure) {
            return null;
        }
    }

    /** Safe resolved Bundle task replacement for the missing always-on VPN provider query. */
    public static Object advancedVpnQueryFallbackTask() {
        try {
            if (!compatibilityEnabled()
                    || !PhaseAiSettings.effectiveBoolean(PhaseAiSettings.WILDLIFE_FALLBACK_SETTINGS, true)) {
                return null;
            }
            return Class.forName("ilg").getMethod("V", Object.class).invoke(null, new Bundle());
        } catch (Throwable failure) {
            return null;
        }
    }

    /**
     * Returns a no-op proxy for the app's default-package `jpo` task interface (extends Future
     * with c(Runnable, Executor)). Used by telemetry gates whose entry point returns the app's
     * own task type (Primes Clearcut transmitter/client). Never throws.
     */
    public static Object noopFuture() {
        try {
            Class<?> jpo = Class.forName("jpo", false, WildlifeHooks.class.getClassLoader());
            return java.lang.reflect.Proxy.newProxyInstance(
                    jpo.getClassLoader(),
                    new Class<?>[]{jpo},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "get":
                                return null;
                            case "isDone":
                                return true;
                            case "isCancelled":
                                return false;
                            case "cancel":
                                return true;
                            case "toString":
                                return "MorpheNoopFuture";
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "equals":
                                return args != null && args.length == 1 && proxy == args[0];
                            default:
                                return null;
                        }
                    });
        } catch (Throwable failure) {
            return null;
        }
    }
}
