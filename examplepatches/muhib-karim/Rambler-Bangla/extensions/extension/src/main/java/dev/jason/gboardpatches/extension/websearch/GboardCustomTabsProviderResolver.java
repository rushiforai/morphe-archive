package dev.jason.gboardpatches.extension.websearch;

import android.annotation.SuppressLint;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import java.util.*;

@SuppressLint("QueryPermissionsNeeded")
public final class GboardCustomTabsProviderResolver {
    static final String CUSTOM_TABS_SERVICE_ACTION = "android.support.customtabs.action.CustomTabsService";
    private GboardCustomTabsProviderResolver() {}

    public static boolean hasBrowsableActivity(Context context, String url) {
        if (context == null || url == null) return false;
        try {
            List<ResolveInfo> list = context.getPackageManager().queryIntentActivities(
                    new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE), PackageManager.MATCH_DEFAULT_ONLY);
            return list != null && !list.isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static List<ProviderOption> installedProviders(Context context) {
        Map<String, String> providers = new LinkedHashMap<>();
        if (context == null) return new ArrayList<>();
        try {
            PackageManager pm = context.getPackageManager();
            for (ResolveInfo s : pm.queryIntentServices(new Intent(CUSTOM_TABS_SERVICE_ACTION), PackageManager.MATCH_ALL)) {
                if (s.serviceInfo == null || s.serviceInfo.packageName == null) continue;
                String pkg = s.serviceInfo.packageName;
                if (!providers.containsKey(pkg)) providers.put(pkg, applicationLabel(pm, pkg));
            }
        } catch (Throwable ignored) {}
        List<ProviderOption> result = new ArrayList<>();
        for (Map.Entry<String, String> e : providers.entrySet()) result.add(new ProviderOption(e.getKey(), e.getValue()));
        Collections.sort(result, (a, b) -> a.label.compareToIgnoreCase(b.label));
        return result;
    }

    static List<String> launchCandidates(Context context, String selectedProvider, String url) {
        List<String> result = new ArrayList<>();
        if (selectedProvider != null && !GboardFloatingWebSearchSettings.BROWSER_SYSTEM_DEFAULT.equals(selectedProvider)) result.add(selectedProvider);
        String defPkg = resolveDefaultBrowserPackage(context, url);
        if (defPkg != null && !result.contains(defPkg)) result.add(defPkg);
        return result;
    }

    private static String resolveDefaultBrowserPackage(Context ctx, String url) {
        if (ctx == null || url == null) return null;
        try {
            ResolveInfo r = ctx.getPackageManager().resolveActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)), PackageManager.MATCH_DEFAULT_ONLY);
            String pkg = r == null || r.activityInfo == null ? null : r.activityInfo.packageName;
            return "android".equals(pkg) ? null : pkg;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String applicationLabel(PackageManager pm, String pkg) {
        try {
            CharSequence l = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0));
            if (l != null && !l.toString().trim().isEmpty()) return l.toString();
        } catch (Throwable ignored) {}
        return pkg;
    }

    public static final class ProviderOption {
        public final String packageName, label;
        ProviderOption(String packageName, String label) { this.packageName = packageName; this.label = label; }
    }
}
