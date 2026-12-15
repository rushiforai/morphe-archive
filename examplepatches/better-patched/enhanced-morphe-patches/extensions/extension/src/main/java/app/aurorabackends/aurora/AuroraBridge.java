package app.aurorabackends.aurora;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AuthenticatorDescription;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import app.aurorabackends.dhizuku.DhizukuHelper;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Runtime bridge invoked by Aurora Store Morphe hooks for Dhizuku installer and Dark (AMOLED) theme.
 */
public final class AuroraBridge {
    public static final String DHIZUKU_SENTINEL_PROVIDER = "__DHIZUKU__";
    public static final int DHIZUKU_ITEM_ID = 777;
    public static final int THEME_STYLE_AMOLED = 3;
    private static final String PREF_DHIZUKU_ENABLED = "aurora_enhanced_dhizuku_enabled";
    private static final String PREF_NATIVE_MODE = "aurora_enhanced_native_mode";
    private static final String PREF_NATIVE_PKG = "aurora_enhanced_native_pkg";
    private static final String PREF_NATIVE_CLS = "aurora_enhanced_native_cls";
    private static final String PREF_NATIVE_LABEL = "aurora_enhanced_native_label";
    private static final String NATIVE_MODE_SYSTEM = "system";
    private static final String NATIVE_MODE_CHOOSE = "choose";
    private static final String NATIVE_MODE_COMPONENT = "component";
    private static final String APK_MIME = "application/vnd.android.package-archive";
    private static final String PREF_MICROG_CHOSEN_TYPE_PREFIX = "aurora_enhanced_microg_acct_type_";
    private static final String GMS_PKG_VANILLA = "com.google.android.gms";
    private static final String GMS_PKG_REVANCED = "app.revanced.android.gms";
    private static final String GMS_PKG_MORPHE = "app.morphe.android.gms";
    private static final String GMS_PKG_MGOOGLE = "com.mgoogle.android.gms";
    private static final String GMS_PKG_ORG_MICROG = "org.microg.gms";
    private static final String ACCOUNT_TYPE_GOOGLE = "com.google";
    private static final String PERMISSION_FAKE_PACKAGE_SIGNATURE = "android.permission.FAKE_PACKAGE_SIGNATURE";
    private static final long VERSION_CODE_MICROG_MIN = 240913402L;
    private static final long VERSION_CODE_MICROG_HUAWEI_MIN = 240913007L;

    private static volatile Context appContext;
    private static volatile Runnable tickBumper;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile boolean lifecycleRegistered;

    private AuroraBridge() {}

    public static void init(Context context) {
        if (context != null) {
            Context appCtx = context.getApplicationContext();
            appContext = appCtx;
            if (!lifecycleRegistered && appCtx instanceof Application) {
                lifecycleRegistered = true;
                ((Application) appCtx).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override public void onActivityCreated(Activity a, Bundle b) { currentActivity = new WeakReference<>(a); }
                    @Override public void onActivityStarted(Activity a) { currentActivity = new WeakReference<>(a); }
                    @Override public void onActivityResumed(Activity a) { currentActivity = new WeakReference<>(a); }
                    @Override public void onActivityPaused(Activity a) {}
                    @Override public void onActivityStopped(Activity a) {}
                    @Override public void onActivitySaveInstanceState(Activity a, Bundle outState) {}
                    @Override public void onActivityDestroyed(Activity a) {
                        if (currentActivity.get() == a) {
                            currentActivity.clear();
                        }
                    }
                });
            }
        }
    }

    public static void setTickBumper(Runnable bumper) {
        tickBumper = bumper;
    }

    private static SharedPreferences getPrefs(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : appContext;
        if (ctx == null) return null;
        return ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    private static boolean isRussian(Context context) {
        Context ctx = context != null ? context : appContext;
        if (ctx == null) {
            return "ru".equalsIgnoreCase(Locale.getDefault().getLanguage());
        }
        try {
            return "ru".equalsIgnoreCase(ctx.getResources().getConfiguration().getLocales().get(0).getLanguage());
        } catch (Throwable ignored) {
            return "ru".equalsIgnoreCase(Locale.getDefault().getLanguage());
        }
    }

    // -------------------------------------------------------------------------
    // AMOLED Theme Support
    // -------------------------------------------------------------------------

    /**
     * Maps Aurora Store themeStyle preference (0=System, 1=Light, 2=Dark, 3=Dark AMOLED)
     * to AppCompatDelegate night mode.
     */
    public static int toNightMode(int themeStyle) {
        if (themeStyle == 1) return 1; // MODE_NIGHT_NO
        if (themeStyle == 2 || themeStyle == THEME_STYLE_AMOLED) return 2; // MODE_NIGHT_YES
        return -1; // MODE_NIGHT_FOLLOW_SYSTEM
    }

    /**
     * Normalizes themeStyle for dark-scheme / dark-bars branching inside AuroraTheme:
     * treats 3 (Dark AMOLED) identically to 2 (Dark) for color generation & system bar contrast.
     */
    public static int normalizeDarkThemeStyle(int themeStyle) {
        return themeStyle == THEME_STYLE_AMOLED ? 2 : themeStyle;
    }

    public static boolean isAmoledStyle(int themeStyle) {
        return themeStyle == THEME_STYLE_AMOLED;
    }

    public static boolean isCurrentThemeAmoled() {
        SharedPreferences prefs = getPrefs(appContext);
        return prefs != null && prefs.getInt("PREFERENCE_THEME_STYLE", 0) == THEME_STYLE_AMOLED;
    }

    /**
     * Appends the Dark (AMOLED) option to Aurora's theme style string array (idempotent).
     */
    public static String[] appendAmoledOption(Context context, String[] original) {
        if (original != null && original.length >= 4) {
            return original;
        }
        String label = isRussian(context) ? "Тёмная (AMOLED)" : "Dark (AMOLED)";
        if (original == null) {
            return new String[]{"Follow system", "Light", "Dark", label};
        }
        String[] expanded = new String[original.length + 1];
        System.arraycopy(original, 0, expanded, 0, original.length);
        expanded[original.length] = label;
        return expanded;
    }

    // -------------------------------------------------------------------------
    // Dhizuku Installer Preferences & UI Helpers
    // -------------------------------------------------------------------------

    public static boolean isDhizukuEnabled(Context context) {
        SharedPreferences prefs = getPrefs(context);
        return prefs != null && prefs.getBoolean(PREF_DHIZUKU_ENABLED, false);
    }

    public static boolean isDhizukuEnabledGlobal() {
        return isDhizukuEnabled(appContext);
    }

    public static void setDhizukuEnabled(Context context, boolean enabled) {
        SharedPreferences prefs = getPrefs(context);
        if (prefs != null) {
            prefs.edit().putBoolean(PREF_DHIZUKU_ENABLED, enabled).apply();
        }
        bumpTick();
    }

    public static void bumpTick() {
        Runnable r = tickBumper;
        if (r != null) {
            try {
                r.run();
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean isDhizukuReady(Context context) {
        Context ctx = context != null ? context : appContext;
        return ctx != null
            && isDhizukuEnabled(ctx)
            && DhizukuHelper.isDhizukuInstalled(ctx)
            && DhizukuHelper.isPermissionGranted(ctx);
    }

    public static boolean isDhizukuSentinel(String provider) {
        return DHIZUKU_SENTINEL_PROVIDER.equals(provider);
    }

    public static boolean resolveItemSelected(String provider, boolean defaultSelected) {
        if (DHIZUKU_SENTINEL_PROVIDER.equals(provider)) {
            return isDhizukuEnabledGlobal();
        }
        return defaultSelected && !isDhizukuEnabledGlobal();
    }

    public static String getDhizukuTitle() {
        return "Dhizuku";
    }

    public static String getDhizukuSubtitle() {
        Context ctx = appContext;
        boolean ru = isRussian(ctx);
        if (ctx == null || !DhizukuHelper.isDhizukuInstalled(ctx)) {
            return ru ? "Владелец устройства • Не установлен" : "Device Owner • Not installed";
        }
        if (DhizukuHelper.isPermissionGranted(ctx)) {
            return ru ? "Владелец устройства • Активен" : "Device Owner • Active";
        }
        return ru ? "Владелец устройства • Тихая установка" : "Device Owner • Silent installs";
    }

    public static String getDhizukuDescription() {
        boolean ru = isRussian(appContext);
        if (ru) {
            return "Тихая установка и обновление приложений (включая split APK и библиотеки) через Device Owner без подтверждений системы и MIUI/HyperOS";
        }
        return "Silently installs and updates apps (including split APKs & shared libraries) via Device Owner, bypassing system & MIUI/HyperOS prompts";
    }

    public static String overrideInstallerSummary(String original) {
        if (isDhizukuEnabledGlobal()) {
            return "Dhizuku";
        }
        SharedPreferences prefs = getPrefs(appContext);
        if (prefs != null && prefs.getInt("PREFERENCE_INSTALLER_ID", 0) == 1) {
            String mode = prefs.getString(PREF_NATIVE_MODE, NATIVE_MODE_SYSTEM);
            if (NATIVE_MODE_CHOOSE.equals(mode)) {
                return original + (isRussian(appContext) ? " • Всегда спрашивать" : " • Always ask");
            }
            if (NATIVE_MODE_COMPONENT.equals(mode)) {
                String label = prefs.getString(PREF_NATIVE_LABEL, "");
                if (label != null && !label.isEmpty()) {
                    return original + " • " + label;
                }
            }
        }
        return original;
    }

    // -------------------------------------------------------------------------
    // Native Installer Manual Picker
    // -------------------------------------------------------------------------

    private static final class DetectedInstaller {
        final String label;
        final String packageName;
        final String activityName;
        final boolean isSystem;

        DetectedInstaller(String label, String packageName, String activityName, boolean isSystem) {
            this.label = label;
            this.packageName = packageName;
            this.activityName = activityName;
            this.isSystem = isSystem;
        }
    }

    @SuppressWarnings("deprecation")
    private static List<DetectedInstaller> detectInstalledInstallers(Context context) {
        if (context == null) return Collections.emptyList();
        PackageManager pm = context.getPackageManager();
        Intent[] probes = new Intent[] {
            new Intent(Intent.ACTION_INSTALL_PACKAGE).setDataAndType(Uri.parse("content://probe/app.apk"), APK_MIME),
            new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse("content://probe/app.apk"), APK_MIME)
        };
        Map<String, DetectedInstaller> seen = new LinkedHashMap<>();
        String selfPkg = context.getPackageName();
        for (Intent probe : probes) {
            List<ResolveInfo> resolved;
            try {
                resolved = pm.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY);
            } catch (Throwable t) {
                resolved = Collections.emptyList();
            }
            if (resolved == null) continue;
            for (ResolveInfo ri : resolved) {
                if (ri.activityInfo == null) continue;
                String pkg = ri.activityInfo.packageName;
                String cls = ri.activityInfo.name;
                if (pkg == null || cls == null || pkg.equals(selfPkg)) continue;
                String key = pkg + "/" + cls;
                if (seen.containsKey(key)) continue;
                String label = "";
                try {
                    CharSequence cs = ri.loadLabel(pm);
                    if (cs != null) label = cs.toString().trim();
                } catch (Throwable ignored) {
                }
                if (label.isEmpty()) label = pkg;
                boolean isSystem = ri.activityInfo.applicationInfo != null &&
                    (ri.activityInfo.applicationInfo.flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0;
                seen.put(key, new DetectedInstaller(label, pkg, cls, isSystem));
            }
        }
        ArrayList<DetectedInstaller> list = new ArrayList<>(seen.values());
        Collections.sort(list, (a, b) -> {
            if (a.isSystem != b.isSystem) return a.isSystem ? -1 : 1;
            return a.label.compareToIgnoreCase(b.label);
        });
        return list;
    }

    public static String overrideNativeSubtitle(String original) {
        SharedPreferences prefs = getPrefs(appContext);
        boolean ru = isRussian(appContext);
        if (prefs == null) return original;
        String mode = prefs.getString(PREF_NATIVE_MODE, NATIVE_MODE_SYSTEM);
        if (NATIVE_MODE_CHOOSE.equals(mode)) {
            return ru ? "Всегда спрашивать (нажмите для смены)" : "Always ask (tap to change)";
        }
        if (NATIVE_MODE_COMPONENT.equals(mode)) {
            String label = prefs.getString(PREF_NATIVE_LABEL, "");
            String pkg = prefs.getString(PREF_NATIVE_PKG, "");
            if (label != null && !label.isEmpty()) {
                return (ru ? "Выбран: " : "Selected: ") + label + (pkg != null && !pkg.isEmpty() ? " (" + pkg + ")" : "");
            }
            if (pkg != null && !pkg.isEmpty()) {
                return (ru ? "Выбран: " : "Selected: ") + pkg;
            }
        }
        return ru ? "По умолчанию (система) • Нажмите для выбора" : "System default • Tap to choose";
    }

    public static void showNativeInstallerPickerDialog() {
        final Activity activity = currentActivity.get();
        final Context ctx = activity != null ? activity : appContext;
        if (activity == null || activity.isFinishing() || ctx == null) {
            return;
        }
        final boolean ru = isRussian(ctx);
        final SharedPreferences prefs = getPrefs(ctx);
        final String curMode = prefs != null ? prefs.getString(PREF_NATIVE_MODE, NATIVE_MODE_SYSTEM) : NATIVE_MODE_SYSTEM;
        final String curPkg = prefs != null ? prefs.getString(PREF_NATIVE_PKG, "") : "";
        final String curCls = prefs != null ? prefs.getString(PREF_NATIVE_CLS, "") : "";

        final List<DetectedInstaller> detected = detectInstalledInstallers(ctx);
        final List<String> labels = new ArrayList<>();
        labels.add(ru ? "По умолчанию (система)" : "System default");
        labels.add(ru ? "Всегда спрашивать (при каждой установке)" : "Always ask (on every install)");
        int checked = NATIVE_MODE_CHOOSE.equals(curMode) ? 1 : 0;
        for (int i = 0; i < detected.size(); i++) {
            DetectedInstaller di = detected.get(i);
            String sysTag = di.isSystem ? (ru ? " [система]" : " [system]") : "";
            labels.add(di.label + sysTag + "\n" + di.packageName);
            if (NATIVE_MODE_COMPONENT.equals(curMode) && di.packageName.equals(curPkg) && di.activityName.equals(curCls)) {
                checked = i + 2;
            }
        }

        final int selectedIdx = checked;
        new Handler(Looper.getMainLooper()).post(() -> {
            if (activity.isFinishing()) return;
            new AlertDialog.Builder(activity)
                .setTitle(ru ? "Выбор системного установщика" : "Select system installer")
                .setSingleChoiceItems(labels.toArray(new String[0]), selectedIdx, (dialog, which) -> {
                    if (prefs != null) {
                        SharedPreferences.Editor ed = prefs.edit();
                        if (which == 0) {
                            ed.putString(PREF_NATIVE_MODE, NATIVE_MODE_SYSTEM)
                              .remove(PREF_NATIVE_PKG)
                              .remove(PREF_NATIVE_CLS)
                              .remove(PREF_NATIVE_LABEL);
                        } else if (which == 1) {
                            ed.putString(PREF_NATIVE_MODE, NATIVE_MODE_CHOOSE)
                              .remove(PREF_NATIVE_PKG)
                              .remove(PREF_NATIVE_CLS)
                              .remove(PREF_NATIVE_LABEL);
                        } else {
                            DetectedInstaller picked = detected.get(which - 2);
                            ed.putString(PREF_NATIVE_MODE, NATIVE_MODE_COMPONENT)
                              .putString(PREF_NATIVE_PKG, picked.packageName)
                              .putString(PREF_NATIVE_CLS, picked.activityName)
                              .putString(PREF_NATIVE_LABEL, picked.label);
                        }
                        ed.apply();
                    }
                    bumpTick();
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        });
    }

    public static void launchNativeIntentWithFallback(Context context, Intent baseIntent) {
        if (context == null || baseIntent == null) return;
        SharedPreferences prefs = getPrefs(context);
        String mode = prefs != null ? prefs.getString(PREF_NATIVE_MODE, NATIVE_MODE_SYSTEM) : NATIVE_MODE_SYSTEM;
        String pkg = prefs != null ? prefs.getString(PREF_NATIVE_PKG, "") : "";
        String cls = prefs != null ? prefs.getString(PREF_NATIVE_CLS, "") : "";

        if (NATIVE_MODE_CHOOSE.equals(mode)) {
            String title = isRussian(context) ? "Выберите установщик" : "Select installer";
            Intent chooser = Intent.createChooser(baseIntent, title);
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(chooser);
            return;
        }
        if (NATIVE_MODE_COMPONENT.equals(mode) && pkg != null && !pkg.isEmpty() && cls != null && !cls.isEmpty()) {
            baseIntent.setComponent(new ComponentName(pkg, cls));
            try {
                context.startActivity(baseIntent);
            } catch (ActivityNotFoundException e) {
                Intent viewIntent = new Intent(Intent.ACTION_VIEW);
                viewIntent.setDataAndType(baseIntent.getData(), APK_MIME);
                viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                viewIntent.setComponent(new ComponentName(pkg, cls));
                context.startActivity(viewIntent);
            }
            return;
        }
        context.startActivity(baseIntent);
    }

    /**
     * Appends the Dhizuku InstallerInfo placeholder to Aurora's available installers list (idempotent).
     */
    @SuppressWarnings("unchecked")
    public static <T> List<T> appendDhizukuItem(List<T> original, T dhizukuItem) {
        ArrayList<T> copy = new ArrayList<>();
        boolean alreadyPresent = false;
        if (original != null) {
            for (T item : original) {
                copy.add(item);
                if (item != null && String.valueOf(item).contains(DHIZUKU_SENTINEL_PROVIDER)) {
                    alreadyPresent = true;
                }
            }
        }
        if (dhizukuItem != null && !alreadyPresent) {
            copy.add(dhizukuItem);
        }
        return copy;
    }

    /**
     * Handles clicking the Dhizuku item on Aurora's Installer selection screen.
     */
    public static void onDhizukuItemClicked() {
        final Context ctx = appContext;
        if (ctx == null) return;
        final boolean ru = isRussian(ctx);
        final Handler main = new Handler(Looper.getMainLooper());

        if (!DhizukuHelper.isDhizukuInstalled(ctx)) {
            main.post(() -> Toast.makeText(
                ctx,
                ru ? "Приложение Dhizuku не установлено" : "Dhizuku app is not installed",
                Toast.LENGTH_LONG
            ).show());
            return;
        }
        if (DhizukuHelper.isPermissionGranted(ctx)) {
            setDhizukuEnabled(ctx, true);
            return;
        }
        if (!DhizukuHelper.isDhizukuAvailable(ctx)) {
            main.post(() -> Toast.makeText(
                ctx,
                ru ? "Служба Dhizuku не запущена" : "Dhizuku service is not active",
                Toast.LENGTH_LONG
            ).show());
            return;
        }
        DhizukuHelper.requestPermission(ctx, granted -> main.post(() -> {
            if (granted) {
                setDhizukuEnabled(ctx, true);
            } else {
                Toast.makeText(
                    ctx,
                    ru ? "Разрешение Dhizuku не выдано" : "Dhizuku permission denied",
                    Toast.LENGTH_LONG
                ).show();
            }
        }));
    }

    // -------------------------------------------------------------------------
    // Installer Execution
    // -------------------------------------------------------------------------

    /**
     * Installs split APKs via Dhizuku. Returns empty string on success or an error message on failure.
     */
    public static String installViaDhizuku(
        Context context,
        String packageName,
        String sharedLibPackageName,
        List<File> apkFiles
    ) {
        Context ctx = context != null ? context : appContext;
        // Let PackageInstaller verify package name from the APK manifest itself when installing shared libs
        String targetPkg = (sharedLibPackageName != null && !sharedLibPackageName.isEmpty())
            ? null
            : packageName;
        return DhizukuHelper.installApksSync(ctx, targetPkg, apkFiles);
    }

    // -------------------------------------------------------------------------
    // MicroG-RE & GmsCore Support
    // -------------------------------------------------------------------------

    private static Context resolveContext(Context context) {
        if (context != null) {
            Context app = context.getApplicationContext();
            return app != null ? app : context;
        }
        return appContext;
    }

    private static boolean isInstalledPackage(PackageManager pm, String packageName) {
        if (pm == null || packageName == null || packageName.isEmpty()) return false;
        try {
            pm.getPackageInfo(packageName, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasMicroGActivity(PackageManager pm, String packageName, String className) {
        if (pm == null || packageName == null || className == null) return false;
        try {
            Intent intent = new Intent().setClassName(packageName, className);
            return pm.resolveActivity(intent, 0) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    private static long getLongVersionCodeCompat(PackageInfo info) {
        if (info == null) return -1L;
        if (Build.VERSION.SDK_INT >= 28) {
            return info.getLongVersionCode();
        }
        return info.versionCode;
    }

    private static boolean isVanillaMicroGInstalled(Context context) {
        Context ctx = resolveContext(context);
        if (ctx == null) return false;
        try {
            PackageInfo info = ctx.getPackageManager().getPackageInfo(
                GMS_PKG_VANILLA,
                PackageManager.GET_PERMISSIONS
            );
            if (info == null || info.requestedPermissions == null) return false;
            boolean hasFakeSig = false;
            for (String perm : info.requestedPermissions) {
                if (PERMISSION_FAKE_PACKAGE_SIGNATURE.equals(perm)) {
                    hasFakeSig = true;
                    break;
                }
            }
            if (!hasFakeSig) return false;
            boolean isHuawei = "huawei".equalsIgnoreCase(Build.BRAND)
                || "huawei".equalsIgnoreCase(Build.MANUFACTURER);
            long minVersion = isHuawei ? VERSION_CODE_MICROG_HUAWEI_MIN : VERSION_CODE_MICROG_MIN;
            return getLongVersionCodeCompat(info) >= minVersion;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isKnownOrDetectedGmsCorePackage(PackageManager pm, String pkg) {
        if (pkg == null || pkg.isEmpty() || GMS_PKG_VANILLA.equals(pkg)) {
            return false;
        }
        if (GMS_PKG_REVANCED.equals(pkg)
            || GMS_PKG_MORPHE.equals(pkg)
            || GMS_PKG_MGOOGLE.equals(pkg)
            || GMS_PKG_ORG_MICROG.equals(pkg)) {
            return true;
        }
        return hasMicroGActivity(pm, pkg, "org.microg.gms.auth.AskPackageOverrideActivity")
            || hasMicroGActivity(pm, pkg, "org.microg.gms.ui.MainSettingsActivity")
            || hasMicroGActivity(pm, pkg, "org.microg.gms.ui.SettingsActivity");
    }

    /**
     * Checks whether a package name corresponds to vanilla microG or any supported MicroG-RE / GmsCore variant.
     */
    public static boolean isMicroGPackage(String packageName) {
        if (packageName == null || packageName.isEmpty()) return false;
        if (GMS_PKG_VANILLA.equals(packageName)
            || GMS_PKG_REVANCED.equals(packageName)
            || GMS_PKG_MORPHE.equals(packageName)
            || GMS_PKG_MGOOGLE.equals(packageName)
            || GMS_PKG_ORG_MICROG.equals(packageName)) {
            return true;
        }
        Context ctx = resolveContext(null);
        return ctx != null && isKnownOrDetectedGmsCorePackage(ctx.getPackageManager(), packageName);
    }

    private static List<String> getSupportedMicroGAccountTypes(Context context) {
        Context ctx = resolveContext(context);
        if (ctx == null) return Collections.emptyList();

        LinkedHashSet<String> types = new LinkedHashSet<>();
        boolean vanillaMicroG = isVanillaMicroGInstalled(ctx);
        PackageManager pm = ctx.getPackageManager();

        try {
            AccountManager am = AccountManager.get(ctx);
            AuthenticatorDescription[] authenticators = am.getAuthenticatorTypes();
            if (authenticators != null) {
                for (AuthenticatorDescription desc : authenticators) {
                    if (desc == null || desc.type == null || desc.type.isEmpty()) continue;
                    if (GMS_PKG_VANILLA.equals(desc.packageName)) {
                        if (vanillaMicroG) {
                            types.add(desc.type);
                        }
                    } else if (isKnownOrDetectedGmsCorePackage(pm, desc.packageName)) {
                        types.add(desc.type);
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall back to known authenticator types below.
        }

        if (vanillaMicroG) {
            types.add(ACCOUNT_TYPE_GOOGLE);
        }
        if (types.isEmpty()) {
            if (isInstalledPackage(pm, GMS_PKG_MORPHE)) {
                types.add("app.morphe");
            }
            if (isInstalledPackage(pm, GMS_PKG_REVANCED)) {
                types.add("app.revanced");
            }
        }
        return new ArrayList<>(types);
    }

    /**
     * Returns true if either vanilla microG or any ReVanced/Morphe MicroG-RE GmsCore is installed.
     */
    public static boolean hasSupportedMicroGVariant(Context context) {
        Context ctx = resolveContext(context);
        if (ctx == null) return false;
        if (isVanillaMicroGInstalled(ctx)) return true;
        PackageManager pm = ctx.getPackageManager();
        if (isInstalledPackage(pm, GMS_PKG_MORPHE)
            || isInstalledPackage(pm, GMS_PKG_REVANCED)
            || isInstalledPackage(pm, GMS_PKG_MGOOGLE)
            || isInstalledPackage(pm, GMS_PKG_ORG_MICROG)) {
            return true;
        }
        return !getSupportedMicroGAccountTypes(ctx).isEmpty();
    }

    /**
     * Replaces Aurora's ["com.google"] chooser filter with all active microG / MicroG-RE account types.
     */
    public static String[] getAllowableMicroGAccountTypes(String[] originalTypes) {
        List<String> types = getSupportedMicroGAccountTypes(appContext);
        if (!types.isEmpty()) {
            return types.toArray(new String[0]);
        }
        return originalTypes;
    }

    /**
     * Enumerates visible accounts across vanilla microG and all MicroG-RE / GmsCore authenticators.
     */
    public static Account[] getMicroGAccounts(AccountManager am, String originalType) {
        Context ctx = resolveContext(null);
        List<String> types = getSupportedMicroGAccountTypes(ctx);
        if (types.isEmpty()) {
            if (isVanillaMicroGInstalled(ctx)) {
                try {
                    return am.getAccountsByType(originalType);
                } catch (Throwable ignored) {
                    return new Account[0];
                }
            }
            return new Account[0];
        }

        LinkedHashMap<String, Account> uniqueByEmail = new LinkedHashMap<>();
        for (String type : types) {
            try {
                Account[] found = am.getAccountsByType(type);
                if (found == null) continue;
                for (Account account : found) {
                    if (account != null && account.name != null && !account.name.isEmpty()) {
                        String key = account.name.toLowerCase(Locale.ROOT);
                        if (!uniqueByEmail.containsKey(key)) {
                            uniqueByEmail.put(key, account);
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Continue probing remaining authenticators.
            }
        }
        return uniqueByEmail.values().toArray(new Account[0]);
    }

    /**
     * Remembers the selected AccountManager accountType for an email returned from the account chooser.
     */
    public static void recordChosenAccount(Intent data) {
        if (data == null) return;
        String email = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
        String accountType = data.getStringExtra(AccountManager.KEY_ACCOUNT_TYPE);
        if (email == null || email.isEmpty() || accountType == null || accountType.isEmpty()) return;

        SharedPreferences prefs = getPrefs(appContext);
        if (prefs != null) {
            prefs.edit()
                .putString(PREF_MICROG_CHOSEN_TYPE_PREFIX + email.toLowerCase(Locale.ROOT), accountType)
                .apply();
        }
    }

    /**
     * Resolves the AccountManager accountType that owns the given Google account email.
     */
    public static String resolveAccountType(AccountManager am, String email) {
        Context ctx = resolveContext(null);
        List<String> supportedTypes = getSupportedMicroGAccountTypes(ctx);
        if (supportedTypes.isEmpty()) {
            return ACCOUNT_TYPE_GOOGLE;
        }

        String rememberedType = null;
        if (email != null && !email.isEmpty()) {
            SharedPreferences prefs = getPrefs(ctx);
            if (prefs != null) {
                String saved = prefs.getString(
                    PREF_MICROG_CHOSEN_TYPE_PREFIX + email.toLowerCase(Locale.ROOT),
                    null
                );
                if (saved != null && supportedTypes.contains(saved)) {
                    rememberedType = saved;
                }
            }
        }

        boolean sawAnyVisibleAccount = false;
        if (am != null && email != null && !email.isEmpty()) {
            // Check remembered accountType first so duplicate emails across providers honor the user's pick.
            if (rememberedType != null) {
                try {
                    Account[] found = am.getAccountsByType(rememberedType);
                    if (found != null && found.length > 0) {
                        sawAnyVisibleAccount = true;
                        for (Account account : found) {
                            if (account != null && email.equalsIgnoreCase(account.name)) {
                                return rememberedType;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    // Fall through to full scan.
                }
            }

            for (String type : supportedTypes) {
                try {
                    Account[] found = am.getAccountsByType(type);
                    if (found != null && found.length > 0) {
                        sawAnyVisibleAccount = true;
                        for (Account account : found) {
                            if (account != null && email.equalsIgnoreCase(account.name)) {
                                return type;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    // Continue scanning.
                }
            }
        }

        if (!sawAnyVisibleAccount && rememberedType != null) {
            return rememberedType;
        }
        return supportedTypes.get(0);
    }
}
