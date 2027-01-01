package app.morphe.extension.shared.patches;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/** Device build & feature spoofing coordinator for Pixel XL / Pixel 5 / Hybrid 4K+AI backup tiers. */
public final class DeviceSpoofHelper {

    private static volatile Boolean testPatchIncludedOverride;
    public static boolean isPatchIncluded() {
        Boolean o = testPatchIncludedOverride;
        return o != null && o;
    }
    public static void setTestPatchIncludedOverride(Boolean override) { testPatchIncludedOverride = override; }

    public static final String PREF_KEY_PROFILE = "morphe_backup_profile";
    public static final String PROFILE_AUTO = "auto";
    public static final String PROFILE_HYBRID_4K_AI = "hybrid-4k-ai";
    public static final String PROFILE_PIXEL_XL = "pixel-xl";
    public static final String PROFILE_PIXEL_5 = "pixel-5";
    public static final String PROFILE_ORIGINAL = "original";
    public static final String DEFAULT_SETTING_PROFILE = PROFILE_HYBRID_4K_AI;
    public static final String BLOCKED_FEATURE = "morphe.blocked.feature";

    private static final String FINGERPRINT_PIXEL_XL = "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys";
    private static final String FINGERPRINT_PIXEL_5 = "google/redfin/redfin:14/UP1A.231105.001.B2/11264870:user/release-keys";
    private static final String FINGERPRINT_PIXEL_10_PRO_XL = "google/mustang/mustang:16/BD3A.250721.001/13804556:user/release-keys";

    private static final String ORIGINAL_MODEL = Build.MODEL;
    private static final String ORIGINAL_DEVICE = Build.DEVICE;
    private static final String ORIGINAL_PRODUCT = Build.PRODUCT;
    private static final String ORIGINAL_FINGERPRINT = Build.FINGERPRINT;
    private static final String ORIGINAL_MANUFACTURER = Build.MANUFACTURER;
    private static final String ORIGINAL_BRAND = Build.BRAND;

    private static volatile String cachedSettingProfile;
    private static SharedPreferences.OnSharedPreferenceChangeListener backupPrefsListener;
    private static int lastStoragePolicy = -1;
    private static volatile boolean sBuildSpoofApplied;

    static { try { applyBuildSpoof(); } catch (Throwable ignored) {} }
    private DeviceSpoofHelper() {}

    public static String getDefaultProfile() { return DEFAULT_SETTING_PROFILE; }

    public static void init(Context context) {
        if (!isPatchIncluded() || context == null) return;
        try {
            cachedSettingProfile = context.getSharedPreferences("morphe_settings", Context.MODE_PRIVATE)
                    .getString(PREF_KEY_PROFILE, getDefaultProfile());
        } catch (Throwable ignored) {}
        syncPolicyForProfile(context, getSelectedProfile());
        registerBackupPrefsListener(context);
        applyBuildSpoof();
    }

    private static synchronized void registerBackupPrefsListener(Context context) {
        if (backupPrefsListener != null || context == null) return;
        try {
            Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            SharedPreferences bp = appCtx.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE);
            lastStoragePolicy = bp.getInt("backup_prefs_storage_policy", -1);
            backupPrefsListener = (sp, key) -> {
                if (!"backup_prefs_storage_policy".equals(key)) return;
                int np = sp.getInt("backup_prefs_storage_policy", -1);
                if (np == -1 || np == lastStoragePolicy) return;
                Logger.printInfo(() -> "Detected Photos backup storage policy change: " + lastStoragePolicy + " -> " + np);
                lastStoragePolicy = np;
                sBuildSpoofApplied = false;
                applyBuildSpoof();
                String sel = getSelectedProfile();
                if (PROFILE_AUTO.equalsIgnoreCase(sel) || PROFILE_HYBRID_4K_AI.equalsIgnoreCase(sel)) {
                    Handler h = new Handler(Looper.getMainLooper());
                    h.post(() -> {
                        try {
                            String name = np == 1 ? "Pixel 5 (Storage Saver)" : "Pixel XL (Original Quality)";
                            Toast.makeText(appCtx, "Backup quality changed! Applying " + name + " unmetered backup...", Toast.LENGTH_SHORT).show();
                        } catch (Throwable ignored) {}
                    });
                    h.postDelayed(() -> restartApp(appCtx), 800);
                }
            };
            bp.registerOnSharedPreferenceChangeListener(backupPrefsListener);
        } catch (Throwable t) {
            Logger.printException(() -> "Error registering backup prefs listener", t);
        }
    }

    public static String getSelectedProfile() {
        if (cachedSettingProfile != null) return cachedSettingProfile;
        try {
            Context ctx = Utils.getContextOrNull();
            if (ctx != null) {
                cachedSettingProfile = ctx.getSharedPreferences("morphe_settings", Context.MODE_PRIVATE)
                        .getString(PREF_KEY_PROFILE, getDefaultProfile());
                registerBackupPrefsListener(ctx);
                return cachedSettingProfile;
            }
        } catch (Throwable ignored) {}
        return getDefaultProfile();
    }

    public static boolean isOriginalDevice() {
        return !isPatchIncluded() || PROFILE_ORIGINAL.equalsIgnoreCase(getSelectedProfile());
    }

    public static String getEffectiveProfile() {
        String sel = getSelectedProfile();
        if (PROFILE_ORIGINAL.equalsIgnoreCase(sel)) return PROFILE_ORIGINAL;
        if (PROFILE_PIXEL_5.equalsIgnoreCase(sel)) return PROFILE_PIXEL_5;
        if (PROFILE_PIXEL_XL.equalsIgnoreCase(sel)) return PROFILE_PIXEL_XL;
        try {
            Context ctx = Utils.getContextOrNull();
            if (ctx != null) {
                registerBackupPrefsListener(ctx);
                int policy = ctx.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE)
                        .getInt("backup_prefs_storage_policy", 0);
                return policy == 1 ? PROFILE_PIXEL_5 : PROFILE_PIXEL_XL;
            }
        } catch (Throwable ignored) {}
        return PROFILE_PIXEL_XL;
    }

    public static boolean isStorageSaver() { return !isOriginalDevice() && PROFILE_PIXEL_5.equalsIgnoreCase(getEffectiveProfile()); }
    public static boolean isPixelXl() { return !isOriginalDevice() && PROFILE_PIXEL_XL.equalsIgnoreCase(getEffectiveProfile()); }
    public static boolean isHybridAiEnabled() { return !isOriginalDevice() && PROFILE_HYBRID_4K_AI.equalsIgnoreCase(getSelectedProfile()); }

    public static void setProfile(Context context, String profile) {
        cachedSettingProfile = profile;
        if (context != null) {
            try {
                context.getSharedPreferences("morphe_settings", Context.MODE_PRIVATE)
                        .edit().putString(PREF_KEY_PROFILE, profile).commit();
            } catch (Throwable t) { Logger.printException(() -> "Error saving backup profile", t); }
            syncPolicyForProfile(context, profile);
        }
        applyBuildSpoof();
    }

    public static void syncPolicyForProfile(Context context, String profile) {
        if (context == null || PROFILE_ORIGINAL.equalsIgnoreCase(profile)) return;
        if (PROFILE_AUTO.equalsIgnoreCase(profile) || PROFILE_HYBRID_4K_AI.equalsIgnoreCase(profile)) {
            try {
                SharedPreferences bp = context.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE);
                if (!bp.contains("backup_prefs_storage_policy")) {
                    bp.edit().putInt("backup_prefs_storage_policy", 0).commit();
                }
            } catch (Throwable ignored) {}
        } else if (PROFILE_PIXEL_5.equalsIgnoreCase(profile)) {
            ensureStoragePolicy(context, 1);
        } else if (PROFILE_PIXEL_XL.equalsIgnoreCase(profile)) {
            ensureStoragePolicy(context, 0);
        }
    }

    public static void ensureStoragePolicy(Context context, int expectedPolicy) {
        if (context == null) return;
        try {
            SharedPreferences bp = context.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE);
            int cur = bp.getInt("backup_prefs_storage_policy", -1);
            if (cur != expectedPolicy) {
                bp.edit().putInt("backup_prefs_storage_policy", expectedPolicy).commit();
                Logger.printInfo(() -> "ensureStoragePolicy: updated policy from " + cur + " to " + expectedPolicy);
            }
        } catch (Throwable t) { Logger.printException(() -> "Error updating backup_prefs_storage_policy", t); }
    }

    public static String getProfileDisplayName() {
        String sel = getSelectedProfile();
        if (PROFILE_ORIGINAL.equalsIgnoreCase(sel)) return "Original Device (Disabled)";
        String eff = PROFILE_PIXEL_5.equalsIgnoreCase(getEffectiveProfile())
                ? "Storage Saver • Pixel 5" : "Original Quality • Pixel XL";
        if (PROFILE_HYBRID_4K_AI.equalsIgnoreCase(sel)) return "Hybrid (" + eff + " + Pixel 10 Pro XL AI)";
        return PROFILE_AUTO.equalsIgnoreCase(sel) ? "Auto (" + eff + ")" : eff;
    }

    public static String getProfileChipName() {
        String sel = getSelectedProfile();
        if (PROFILE_ORIGINAL.equalsIgnoreCase(sel)) return "Original Device";
        String mode = isStorageSaver() ? "Storage Saver" : "Original Quality";
        if (PROFILE_HYBRID_4K_AI.equalsIgnoreCase(sel)) return "Hybrid (" + mode + " + AI)";
        return PROFILE_AUTO.equalsIgnoreCase(sel) ? "Auto (" + mode + ")" : mode;
    }

    public static String getModel() { return isOriginalDevice() ? ORIGINAL_MODEL : (isStorageSaver() ? "Pixel 5" : "Pixel XL"); }
    public static String getDevice() { return isOriginalDevice() ? ORIGINAL_DEVICE : (isStorageSaver() ? "redfin" : "marlin"); }
    public static String getProduct() { return isOriginalDevice() ? ORIGINAL_PRODUCT : getDevice(); }
    public static String getFingerprint() { return isOriginalDevice() ? ORIGINAL_FINGERPRINT : (isStorageSaver() ? FINGERPRINT_PIXEL_5 : FINGERPRINT_PIXEL_XL); }
    public static String getManufacturer() { return isOriginalDevice() ? ORIGINAL_MANUFACTURER : "Google"; }
    public static String getBrand() { return isOriginalDevice() ? ORIGINAL_BRAND : "google"; }

    public static String getAiModel() { return isHybridAiEnabled() ? "Pixel 10 Pro XL" : getModel(); }
    public static String getAiDevice() { return isHybridAiEnabled() ? "mustang" : getDevice(); }
    public static String getAiProduct() { return isHybridAiEnabled() ? "mustang" : getProduct(); }
    public static String getAiFingerprint() { return isHybridAiEnabled() ? FINGERPRINT_PIXEL_10_PRO_XL : getFingerprint(); }
    public static String getAiManufacturer() { return isHybridAiEnabled() ? "Google" : getManufacturer(); }
    public static String getAiBrand() { return isHybridAiEnabled() ? "google" : getBrand(); }

    public static void applyBuildSpoof() {
        if (!isPatchIncluded() || Build.VERSION.SDK_INT >= 31 || sBuildSpoofApplied) return;
        try {
            setBuildField("MODEL", getModel());
            setBuildField("DEVICE", getDevice());
            setBuildField("PRODUCT", getProduct());
            setBuildField("FINGERPRINT", getFingerprint());
            setBuildField("MANUFACTURER", getManufacturer());
            setBuildField("BRAND", getBrand());
            sBuildSpoofApplied = true;
        } catch (Throwable t) { Logger.printDebug(() -> "Error in applyBuildSpoof: " + t.getMessage()); }
    }

    private static void setBuildField(String name, String value) {
        if (value == null) return;
        try {
            Field f = Build.class.getDeclaredField(name);
            f.setAccessible(true);
            f.set(null, value);
        } catch (Throwable t) { Logger.printDebug(() -> "Build." + name + " spoof skipped: " + t.getMessage()); }
    }

    private static boolean isModernPixelFeature(String f) {
        return f != null && (f.startsWith("com.google.android.feature.PIXEL_") || f.startsWith("com.google.android.apps.photos.PIXEL_"));
    }

    private static boolean isPostPixel5Feature(String f) {
        return isModernPixelFeature(f) && !(f.contains("2020") || f.contains("2019") || f.contains("2018") || f.contains("2017")
                || "com.google.android.feature.PIXEL_EXPERIENCE".equals(f)
                || "com.google.android.apps.photos.PIXEL_PRELOAD".equals(f));
    }

    public static String resolveAiSystemFeature(String feature) {
        if (isHybridAiEnabled() && feature != null && isModernPixelFeature(feature)) {
            return "android.hardware.wifi";
        }
        return resolveSystemFeature(feature);
    }

    public static String resolveSystemFeature(String feature) {
        if (isOriginalDevice()) return feature;
        if ("com.google.android.apps.photos.NEXUS_PRELOAD".equals(feature)
                || "com.google.android.apps.photos.nexus_preload".equals(feature)) {
            return isPixelXl() ? "android.hardware.wifi" : feature;
        }
        if ("com.google.android.feature.PIXEL_2020_EXPERIENCE".equals(feature)) {
            return isStorageSaver() ? "android.hardware.wifi" : feature;
        }
        if ((isPixelXl() && isModernPixelFeature(feature)) || (isStorageSaver() && isPostPixel5Feature(feature))) {
            return BLOCKED_FEATURE;
        }
        return feature;
    }

    public static boolean shouldShowQualitySelector(boolean originalVisibility) {
        String sel = getSelectedProfile();
        if (PROFILE_ORIGINAL.equalsIgnoreCase(sel) || PROFILE_AUTO.equalsIgnoreCase(sel)
                || PROFILE_HYBRID_4K_AI.equalsIgnoreCase(sel) || PROFILE_PIXEL_5.equalsIgnoreCase(sel)) return true;
        if (PROFILE_PIXEL_XL.equalsIgnoreCase(sel)) return false;
        return originalVisibility;
    }

    public static List<String> getEnhancedQualityDescriptions(int qualityType, List<String> orig) {
        String sel = getSelectedProfile();
        if (isOriginalDevice() || (!PROFILE_AUTO.equalsIgnoreCase(sel) && !PROFILE_HYBRID_4K_AI.equalsIgnoreCase(sel)) || orig == null) return orig;
        List<String> list = new ArrayList<>(orig);
        if (qualityType == 0) list.add("• Morphe: Google Pixel XL configuration (Unlimited storage)");
        else if (qualityType == 1) list.add("• Morphe: Google Pixel 5 configuration (Unlimited storage)");
        return list;
    }

    public static boolean isQualityOptionEnabled(int qualityType) {
        String sel = getSelectedProfile();
        if (PROFILE_PIXEL_XL.equalsIgnoreCase(sel)) return qualityType == 0;
        if (PROFILE_PIXEL_5.equalsIgnoreCase(sel)) return qualityType == 1;
        if (PROFILE_AUTO.equalsIgnoreCase(sel) || PROFILE_HYBRID_4K_AI.equalsIgnoreCase(sel)) return qualityType != 2;
        return true;
    }

    public static String getSystemProperty(String key) { return getSystemProperty(key, ""); }

    public static String getSystemProperty(String key, String originalValue) {
        if (isOriginalDevice()) return originalValue;
        boolean ss = isStorageSaver();
        switch (key) {
            case "ro.product.model":
            case "ro.product.model_for_attestation": return ss ? "Pixel 5" : "Pixel XL";
            case "ro.product.device":
            case "ro.product.device_for_attestation":
            case "ro.product.name":
            case "ro.product.name_for_attestation": return ss ? "redfin" : "marlin";
            case "ro.product.brand": return "google";
            case "ro.product.manufacturer": return "Google";
            case "ro.build.fingerprint": return ss ? FINGERPRINT_PIXEL_5 : FINGERPRINT_PIXEL_XL;
            default: return originalValue;
        }
    }

    public static String getAiSystemProperty(String key) { return getAiSystemProperty(key, ""); }

    public static String getAiSystemProperty(String key, String originalValue) {
        if (!isHybridAiEnabled()) return getSystemProperty(key, originalValue);
        switch (key) {
            case "ro.product.model":
            case "ro.product.model_for_attestation": return "Pixel 10 Pro XL";
            case "ro.product.device":
            case "ro.product.device_for_attestation":
            case "ro.product.name":
            case "ro.product.name_for_attestation": return "mustang";
            case "ro.product.brand": return "google";
            case "ro.product.manufacturer": return "Google";
            case "ro.build.fingerprint": return FINGERPRINT_PIXEL_10_PRO_XL;
            default: return originalValue;
        }
    }

    public static void restartApp(Activity activity) { restartApp((Context) activity); }

    public static void restartApp(Context context) {
        try {
            Context ctx = context != null ? context : Utils.getContextOrNull();
            if (ctx != null) Utils.restartApp(ctx);
        } catch (Throwable t) { Logger.printException(() -> "Error restarting Photos app", t); }
    }
}
