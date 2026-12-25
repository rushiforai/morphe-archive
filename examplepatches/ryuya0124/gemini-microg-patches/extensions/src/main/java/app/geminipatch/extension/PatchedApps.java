package app.geminipatch.extension;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ChangedPackages;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.media.session.MediaController;
import android.os.Bundle;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import android.util.Log;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Gemini knows other apps by their original package names. Where the user prefers a patched copy,
 * requests for the original go to that copy. Without a copy every call returns Android's own result.
 */
public final class PatchedApps {
    static final String KEY = "geminipatch_app_";
    private static final String MORPHE = ".morphe";
    /** GmsCore support of Morphe and ReVanced names the original app here, whatever the copy is called. */
    private static final String ORIGINAL_NAME = ".android.gms.SPOOFED_PACKAGE_NAME";
    private static final String APP_LIST = "InstalledAppsCache.pb";
    private static final long CHECK_MS = 2_000;

    private static volatile List<Copy> copies;
    private static volatile long checkedAt;
    private static int sequence;
    private static final AtomicBoolean refreshing = new AtomicBoolean();

    static final class Copy {
        final String original, name;

        Copy(String original, String name) {
            this.original = original;
            this.name = name;
        }
    }

    private PatchedApps() {}

    /** Set by the patch. The settings are also merged when only the haptics patch is selected. */
    static boolean included() {
        return false;
    }

    // Finding the copies

    static String originalOf(String name, String marker) {
        String original = marker != null ? marker
                : name.endsWith(MORPHE) ? name.substring(0, name.length() - MORPHE.length()) : "";
        // Google, Gemini and microG are connected by the other patches. The clone patch rewrites the
        // Google app's exact name in this class too, so only compare the start of it.
        if (original.isEmpty() || original.equals(name) || original.endsWith(".android.gms")
                || original.startsWith("com.google.android.googlequicksearch")
                || original.startsWith("com.google.android.apps.bard")) return null;
        return original;
    }

    private static String marker(Bundle metadata) {
        if (metadata == null) return null;
        for (String key : metadata.keySet()) {
            if (key.endsWith(ORIGINAL_NAME)) return metadata.getString(key);
        }
        return null;
    }

    private static List<Copy> find(PackageManager packages) {
        List<Copy> found = new ArrayList<>();
        for (ApplicationInfo app : packages.getInstalledApplications(PackageManager.GET_META_DATA)) {
            String original = originalOf(app.packageName, marker(app.metaData));
            if (original == null || !app.enabled) continue;
            Copy copy = new Copy(original, app.packageName);
            // Morphe first when several patched copies of one app are turned on.
            found.add(app.packageName.contains("morphe") ? 0 : found.size(), copy);
        }
        return Collections.unmodifiableList(found);
    }

    /** Never scans on the main thread: until the first scan is done, Android's own results are used. */
    private static List<Copy> copies(PackageManager packages) {
        List<Copy> known = copies;
        if (known == null || SystemClock.uptimeMillis() - checkedAt >= CHECK_MS) {
            if (Looper.getMainLooper().isCurrentThread()) {
                refreshInBackground(packages, null);
            } else {
                refresh(packages);
                known = copies;
            }
        }
        return known == null ? Collections.<Copy>emptyList() : known;
    }

    private static synchronized void refresh(PackageManager packages) {
        if (copies != null && SystemClock.uptimeMillis() - checkedAt < CHECK_MS) return;
        try {
            ChangedPackages changed = packages.getChangedPackages(sequence);
            if (copies == null || changed != null) copies = find(packages);
            if (changed != null) sequence = changed.getSequenceNumber();
        } catch (RuntimeException unavailable) {
            Log.w("GeminiPatch", "Cannot look for patched apps", unavailable);
        }
        checkedAt = SystemClock.uptimeMillis();
    }

    private static void refreshInBackground(PackageManager packages, Context context) {
        // The main thread must not wait for a running scan.
        if (!refreshing.compareAndSet(false, true) && context == null) return;
        new Thread("geminipatch-apps") {
            @Override public void run() {
                try {
                    refresh(packages);
                    if (context != null) dropOldAppList(context);
                } catch (RuntimeException e) {
                    Log.w("GeminiPatch", "Cannot refresh patched apps", e);
                } finally {
                    refreshing.set(false);
                }
            }
        }.start();
    }

    /** The copy the user wants for [original]; null keeps the original. */
    private static String chosen(PackageManager packages, String original) {
        if (original == null) return null;
        for (Copy copy : copies(packages)) {
            if (copy.original.equals(original) && isOn(copy)) return copy.name;
        }
        return null;
    }

    private static boolean isOn(Copy copy) {
        Context context = GeminiHaptics.application();
        try {
            return context != null && GeminiHaptics.isEnabled(context, KEY + copy.name);
        } catch (RuntimeException notReady) {
            return false;
        }
    }

    // Settings: the choice for each original

    static void start(Context context) {
        if (included()) refreshInBackground(context.getPackageManager(), context);
    }

    /** The originals with their installed copies, in the order of the copies. */
    static Map<String, List<String>> choices(Context context) {
        Map<String, List<String>> choices = new LinkedHashMap<>();
        if (!included()) return choices;
        for (Copy copy : copies(context.getPackageManager())) {
            List<String> names = choices.get(copy.original);
            if (names == null) choices.put(copy.original, names = new ArrayList<>());
            names.add(copy.name);
        }
        return choices;
    }

    static String chosenFor(Context context, String original) {
        return chosen(context.getPackageManager(), original);
    }

    /** [chosen] is one of [names], or null for the original. */
    static void choose(Context context, List<String> names, String chosen) {
        for (String name : names) GeminiHaptics.saveEnabled(context, KEY + name, name.equals(chosen));
        start(GeminiHaptics.application());
    }

    static String label(Context context, String name) {
        try {
            PackageManager packages = context.getPackageManager();
            return packages.getApplicationLabel(packages.getApplicationInfo(name, 0)).toString();
        } catch (PackageManager.NameNotFoundException missing) {
            return null;
        }
    }

    /** Copies often keep the original label. */
    static String withPatcher(String label, String name) {
        String patcher = name.contains("morphe") ? "Morphe" : name.contains("revanced") ? "ReVanced" : name;
        if (label == null) return name;
        return label.toLowerCase(java.util.Locale.ROOT).contains(patcher.toLowerCase(java.util.Locale.ROOT))
                ? label : label + " (" + patcher + ")";
    }

    static Drawable icon(Context context, String name) {
        try {
            return context.getPackageManager().getApplicationIcon(name);
        } catch (PackageManager.NameNotFoundException removed) {
            return null;
        }
    }

    // Gemini's own list of the apps

    /** Gemini rarely rebuilds this list, and its server goes by it. Drop one that no longer fits. */
    static void dropOldAppList(Context context) {
        File[] accounts = new File(context.getFilesDir(), "accounts").listFiles();
        if (accounts == null) return;
        PackageManager packages = context.getPackageManager();
        for (File account : accounts) {
            File list = new File(account, APP_LIST);
            if (!list.isFile()) continue;
            try {
                String text = new String(Files.readAllBytes(list.toPath()), StandardCharsets.ISO_8859_1);
                for (Copy copy : copies(packages)) {
                    if (isInstalled(packages, copy.original)) continue;
                    if (lists(text, copy.original) == (chosen(packages, copy.original) != null)) continue;
                    Log.i("GeminiPatch", "Rebuilding Gemini's app list: " + list.delete());
                    break;
                }
            } catch (IOException e) {
                Log.w("GeminiPatch", "Cannot read Gemini's app list", e);
            }
        }
    }

    /** The length in front of a protobuf string keeps `app` apart from `app.morphe`. */
    static boolean lists(String text, String name) {
        return text.contains((char) name.length() + name);
    }

    private static boolean isInstalled(PackageManager packages, String name) {
        try {
            packages.getApplicationInfo(name, 0);
            return true;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        }
    }

    // Lookups by name: a missing original is answered by its copy

    public static PackageInfo getPackageInfo(PackageManager packages, String name, int flags)
            throws PackageManager.NameNotFoundException {
        try {
            return packages.getPackageInfo(name, flags);
        } catch (PackageManager.NameNotFoundException missing) {
            // A user preference must never stand in for Android package identity checks.
            if ((flags & (PackageManager.GET_SIGNATURES | PackageManager.GET_SIGNING_CERTIFICATES)) != 0) throw missing;
            String copy = chosen(packages, name);
            if (copy == null) throw missing;
            return renamed(packages.getPackageInfo(copy, flags), name);
        }
    }

    public static ApplicationInfo getApplicationInfo(PackageManager packages, String name, int flags)
            throws PackageManager.NameNotFoundException {
        try {
            return packages.getApplicationInfo(name, flags);
        } catch (PackageManager.NameNotFoundException missing) {
            String copy = chosen(packages, name);
            if (copy == null) throw missing;
            return renamed(packages.getApplicationInfo(copy, flags), name);
        }
    }

    public static Drawable getApplicationIcon(PackageManager packages, String name)
            throws PackageManager.NameNotFoundException {
        try {
            return packages.getApplicationIcon(name);
        } catch (PackageManager.NameNotFoundException missing) {
            String copy = chosen(packages, name);
            if (copy == null) throw missing;
            return packages.getApplicationIcon(copy);
        }
    }

    public static Intent getLaunchIntentForPackage(PackageManager packages, String name) {
        String copy = chosen(packages, name);
        Intent launch = copy == null ? null : packages.getLaunchIntentForPackage(copy);
        return launch != null ? launch : packages.getLaunchIntentForPackage(name);
    }

    public static List<PackageInfo> getInstalledPackages(PackageManager packages, int flags) {
        List<PackageInfo> installed = packages.getInstalledPackages(flags);
        List<PackageInfo> result = null;
        for (Copy copy : copies(packages)) {
            PackageInfo info = null;
            boolean missing = true;
            for (PackageInfo app : result != null ? result : installed) {
                if (copy.original.equals(app.packageName)) missing = false;
                if (copy.name.equals(app.packageName)) info = app;
            }
            if (!missing || info == null || !isOn(copy)) continue;
            if ((flags & (PackageManager.GET_SIGNATURES | PackageManager.GET_SIGNING_CERTIFICATES)) != 0) continue;
            if (result == null) result = new ArrayList<>(installed);
            result.add(renamed(info, copy.original));
        }
        return result != null ? result : installed;
    }

    public static List<ApplicationInfo> getInstalledApplications(PackageManager packages, int flags) {
        List<ApplicationInfo> installed = packages.getInstalledApplications(flags);
        List<ApplicationInfo> result = null;
        for (Copy copy : copies(packages)) {
            ApplicationInfo info = null;
            boolean missing = true;
            for (ApplicationInfo app : result != null ? result : installed) {
                if (copy.original.equals(app.packageName)) missing = false;
                if (copy.name.equals(app.packageName)) info = app;
            }
            if (!missing || info == null || !isOn(copy)) continue;
            if (result == null) result = new ArrayList<>(installed);
            result.add(renamed(info, copy.original));
        }
        return result != null ? result : installed;
    }

    // Requests addressed to an app: the chosen copy answers if it can

    private static Intent route(PackageManager packages, Intent intent) {
        if (intent == null || intent.getSelector() != null) return intent;
        ComponentName component = intent.getComponent();
        String name = component != null ? component.getPackageName() : intent.getPackage();
        String copy = chosen(packages, name);
        if (copy == null) return intent;
        Intent routed = new Intent(intent);
        if (intent.getPackage() != null) routed.setPackage(copy);
        if (component != null) routed.setComponent(new ComponentName(copy, component.getClassName()));
        return routed;
    }

    public static List<ResolveInfo> queryIntentActivities(PackageManager packages, Intent intent, int flags) {
        Intent routed = route(packages, intent);
        if (routed != intent) {
            List<ResolveInfo> found = packages.queryIntentActivities(routed, flags);
            if (!found.isEmpty()) return found;
        }
        List<ResolveInfo> found = packages.queryIntentActivities(intent, flags);
        // Gemini lists the installed apps by their launcher icons.
        return intent.getPackage() == null && intent.getComponent() == null
                && Intent.ACTION_MAIN.equals(intent.getAction()) && intent.hasCategory(Intent.CATEGORY_LAUNCHER)
                ? withOriginals(packages, found) : found;
    }

    private static List<ResolveInfo> withOriginals(PackageManager packages, List<ResolveInfo> icons) {
        List<ResolveInfo> result = null;
        for (Copy copy : copies(packages)) {
            ResolveInfo icon = null;
            boolean missing = true;
            for (ResolveInfo app : result != null ? result : icons) {
                if (app.activityInfo == null) continue;
                if (copy.original.equals(app.activityInfo.packageName)) missing = false;
                if (icon == null && copy.name.equals(app.activityInfo.packageName)) icon = app;
            }
            if (!missing || icon == null || !isOn(copy)) continue;
            ResolveInfo original = new ResolveInfo(icon);
            original.activityInfo = new ActivityInfo(icon.activityInfo);
            original.activityInfo.packageName = copy.original;
            original.activityInfo.applicationInfo = renamed(icon.activityInfo.applicationInfo, copy.original);
            if (result == null) result = new ArrayList<>(icons);
            result.add(original);
        }
        return result != null ? result : icons;
    }

    public static List<ResolveInfo> queryIntentServices(PackageManager packages, Intent intent, int flags) {
        Intent routed = route(packages, intent);
        List<ResolveInfo> found = packages.queryIntentServices(routed, flags);
        return routed != intent && found.isEmpty() ? packages.queryIntentServices(intent, flags) : found;
    }

    public static ResolveInfo resolveActivity(PackageManager packages, Intent intent, int flags) {
        Intent routed = route(packages, intent);
        ResolveInfo found = packages.resolveActivity(routed, flags);
        return routed != intent && found == null ? packages.resolveActivity(intent, flags) : found;
    }

    public static ResolveInfo resolveService(PackageManager packages, Intent intent, int flags) {
        Intent routed = route(packages, intent);
        ResolveInfo found = packages.resolveService(routed, flags);
        return routed != intent && found == null ? packages.resolveService(intent, flags) : found;
    }

    /** Android returns an explicit component unchecked, so only a request by package can change. */
    public static ComponentName resolveActivity(Intent intent, PackageManager packages) {
        if (intent.getComponent() != null) return intent.resolveActivity(packages);
        Intent routed = route(packages, intent);
        ComponentName found = routed.resolveActivity(packages);
        return routed != intent && found == null ? intent.resolveActivity(packages) : found;
    }

    public static void startActivity(Context context, Intent intent) {
        context.startActivity(routeStart(context, intent));
    }

    public static void startActivity(Context context, Intent intent, Bundle options) {
        context.startActivity(routeStart(context, intent), options);
    }

    private static Intent routeStart(Context context, Intent intent) {
        PackageManager packages = context.getPackageManager();
        Intent routed = route(packages, intent);
        if (routed == intent) return intent;
        // A launcher usually omits CATEGORY_DEFAULT. Resolve its explicit front door instead
        // of starting an implicit intent that Android can list but cannot launch.
        if (routed.getComponent() == null && Intent.ACTION_MAIN.equals(routed.getAction())
                && routed.hasCategory(Intent.CATEGORY_LAUNCHER) && routed.getCategories().size() == 1
                && routed.getData() == null && routed.getType() == null) {
            Intent launch = packages.getLaunchIntentForPackage(routed.getPackage());
            if (launch == null || launch.getComponent() == null) return intent;
            routed.setComponent(launch.getComponent());
        }
        ResolveInfo target = packages.resolveActivity(routed, PackageManager.MATCH_DEFAULT_ONLY);
        if (target == null || target.activityInfo == null || !target.activityInfo.exported) return intent;
        String permission = target.activityInfo.permission;
        return permission == null || context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
                ? routed : intent;
    }

    /** "Next song": the player is recognized by the original name. */
    public static String getPackageName(MediaController controller) {
        String name = controller.getPackageName();
        Context context = GeminiHaptics.application();
        if (context == null || name == null) return name;
        for (Copy copy : copies(context.getPackageManager())) {
            if (copy.name.equals(name)) return isOn(copy) ? copy.original : name;
        }
        return name;
    }

    // Android may hand out the same object again: rename a copy of it

    private static ApplicationInfo renamed(ApplicationInfo info, String original) {
        ApplicationInfo result = new ApplicationInfo(info);
        result.packageName = original;
        return result;
    }

    private static PackageInfo renamed(PackageInfo info, String original) {
        Parcel parcel = Parcel.obtain();
        try {
            info.writeToParcel(parcel, 0);
            parcel.setDataPosition(0);
            PackageInfo result = PackageInfo.CREATOR.createFromParcel(parcel);
            result.packageName = original;
            if (result.applicationInfo != null) result.applicationInfo.packageName = original;
            return result;
        } finally {
            parcel.recycle();
        }
    }
}
