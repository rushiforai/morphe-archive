package dev.jason.gboardpatches.extension.spacebargesture;

import android.annotation.SuppressLint;
import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.text.InputType;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.diagnostics.GboardLogManager;

/**
 * Dynamic browser discovery and safe web-search launcher for spacebar long-press selected-text
 * search. Uses Android package queries without hardcoded browser lists and always blocks password
 * fields.
 */
@SuppressLint("QueryPermissionsNeeded")
public final class GboardSpacebarWebSearch {
    private static final String TAG = "GboardPatches";
    public static final String GOOGLE_APP_PACKAGE = "com.google.android.googlequicksearchbox";
    private static final String PROBE_URL = "https://www.google.com/";
    private static final String SEARCH_URL_PREFIX = "https://www.google.com/search?q=";
    static final int MAX_QUERY_LENGTH = 500;

    public static final class SearchAppOption {
        public final String packageName;
        public final String label;
        public final boolean isGoogleApp;
        public final boolean isSystemDefault;

        public SearchAppOption(String packageName, String label,
                boolean isGoogleApp, boolean isSystemDefault) {
            this.packageName = packageName;
            this.label = label;
            this.isGoogleApp = isGoogleApp;
            this.isSystemDefault = isSystemDefault;
        }
    }

    private GboardSpacebarWebSearch() {
    }

    public static String normalizeQuery(CharSequence raw) {
        if (raw == null) {
            return null;
        }
        String collapsed = raw.toString().replaceAll("\\s+", " ").trim();
        if (collapsed.isEmpty()) {
            return null;
        }
        if (collapsed.length() > MAX_QUERY_LENGTH) {
            return collapsed.substring(0, MAX_QUERY_LENGTH).trim();
        }
        return collapsed;
    }

    public static boolean isPasswordEditor(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return false;
        }
        int inputType = editorInfo.inputType;
        int clazz = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (clazz == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
        }
        if (clazz == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }

    public static String buildSearchUrl(String normalizedQuery) {
        return SEARCH_URL_PREFIX + Uri.encode(normalizedQuery);
    }

    public static List<SearchAppOption> installedSearchApps(Context context) {
        if (context == null) {
            return Collections.emptyList();
        }
        try {
            PackageManager pm = context.getPackageManager();
            if (pm == null) {
                return Collections.emptyList();
            }
            String selfPackage = context.getPackageName();
            String defaultBrowser = resolveDefaultBrowserPackage(pm, selfPackage);
            Map<String, String> discovered = new LinkedHashMap<>();

            // 1. Check Google App (supports ACTION_WEB_SEARCH).
            if (isPackageAvailableForIntent(pm,
                    new Intent(Intent.ACTION_WEB_SEARCH).setPackage(GOOGLE_APP_PACKAGE),
                    GOOGLE_APP_PACKAGE)) {
                discovered.put(GOOGLE_APP_PACKAGE, applicationLabel(pm, GOOGLE_APP_PACKAGE));
            }

            // 2. Dynamically discover all enabled browsers supporting https:// VIEW + BROWSABLE.
            Intent browseIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(PROBE_URL));
            browseIntent.addCategory(Intent.CATEGORY_BROWSABLE);
            List<ResolveInfo> resolved = queryActivitiesSafely(pm, browseIntent);
            for (ResolveInfo info : resolved) {
                ActivityInfo ai = info == null ? null : info.activityInfo;
                if (ai == null || ai.packageName == null || ai.packageName.isBlank()) {
                    continue;
                }
                String pkg = ai.packageName;
                if ("android".equals(pkg) || pkg.equals(selfPackage)) {
                    continue;
                }
                if (!ai.enabled || (ai.applicationInfo != null && !ai.applicationInfo.enabled)) {
                    continue;
                }
                if (!discovered.containsKey(pkg)) {
                    discovered.put(pkg, applicationLabel(pm, pkg));
                }
            }

            List<SearchAppOption> options = new ArrayList<>(discovered.size());
            for (Map.Entry<String, String> entry : discovered.entrySet()) {
                String pkg = entry.getKey();
                options.add(new SearchAppOption(
                        pkg,
                        entry.getValue(),
                        GOOGLE_APP_PACKAGE.equals(pkg),
                        pkg.equals(defaultBrowser)));
            }
            Collections.sort(options, (left, right) -> {
                if (left.isGoogleApp != right.isGoogleApp) {
                    return left.isGoogleApp ? -1 : 1;
                }
                if (left.isSystemDefault != right.isSystemDefault) {
                    return left.isSystemDefault ? -1 : 1;
                }
                return left.label.compareToIgnoreCase(right.label);
            });
            return options;
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to discover search apps", failure);
            return Collections.emptyList();
        }
    }

    public static List<SearchAppOption> visibleSearchApps(Context context,
            Set<String> hiddenPackages) {
        List<SearchAppOption> all = installedSearchApps(context);
        if (hiddenPackages == null || hiddenPackages.isEmpty()) {
            return all;
        }
        List<SearchAppOption> visible = new ArrayList<>(all.size());
        for (SearchAppOption option : all) {
            if (!hiddenPackages.contains(option.packageName)) {
                visible.add(option);
            }
        }
        return visible;
    }

    public static boolean launchSearch(Context context, CharSequence rawQuery,
            String preferredPackage) {
        if (context == null) {
            return false;
        }
        String query = normalizeQuery(rawQuery);
        if (query == null) {
            return false;
        }
        try {
            Context appContext = context.getApplicationContext();
            Context launchContext = appContext != null ? appContext : context;
            List<String> candidates = resolveLaunchCandidates(launchContext, preferredPackage);
            String searchUrl = buildSearchUrl(query);

            for (String pkg : candidates) {
                if (tryLaunchInPackage(launchContext, pkg, query, searchUrl)) {
                    return true;
                }
            }
            // Final unscoped fallback so Android's resolver can handle the query.
            Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl));
            fallback.addCategory(Intent.CATEGORY_BROWSABLE);
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            launchContext.startActivity(fallback);
            return true;
        } catch (Throwable failure) {
            GboardLogManager.logError("SpacebarSearch", "launchSearch failed", failure);
            return false;
        }
    }

    static List<String> resolveLaunchCandidates(Context context, String preferredPackage) {
        LinkedHashSet<String> ordered = new LinkedHashSet<>();
        if (preferredPackage != null
                && !preferredPackage.isBlank()
                && !GboardSpacebarGestureSettings.SEARCH_APP_AUTO.equals(preferredPackage)) {
            ordered.add(preferredPackage);
        }
        List<SearchAppOption> installed = installedSearchApps(context);
        for (SearchAppOption option : installed) {
            ordered.add(option.packageName);
        }
        return new ArrayList<>(ordered);
    }

    private static boolean tryLaunchInPackage(Context context, String packageName,
            String query, String searchUrl) {
        if (packageName == null || packageName.isBlank()) {
            return false;
        }
        if (GOOGLE_APP_PACKAGE.equals(packageName)) {
            try {
                Intent webSearch = new Intent(Intent.ACTION_WEB_SEARCH);
                webSearch.putExtra(SearchManager.QUERY, query);
                webSearch.setPackage(GOOGLE_APP_PACKAGE);
                webSearch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(webSearch);
                return true;
            } catch (Throwable ignored) {
                // Fall through to ACTION_VIEW with Google URL below.
            }
        }
        try {
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl));
            view.addCategory(Intent.CATEGORY_BROWSABLE);
            view.setPackage(packageName);
            view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(view);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static List<ResolveInfo> queryActivitiesSafely(PackageManager pm, Intent intent) {
        try {
            List<ResolveInfo> list = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL);
            if (list != null && !list.isEmpty()) {
                return list;
            }
        } catch (Throwable ignored) {
        }
        try {
            List<ResolveInfo> list = pm.queryIntentActivities(
                    intent, PackageManager.MATCH_DEFAULT_ONLY);
            return list != null ? list : Collections.emptyList();
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static boolean isPackageAvailableForIntent(PackageManager pm, Intent intent,
            String expectedPackage) {
        try {
            ResolveInfo info = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (info == null || info.activityInfo == null) {
                return false;
            }
            if (!expectedPackage.equals(info.activityInfo.packageName)) {
                return false;
            }
            return info.activityInfo.enabled
                    && (info.activityInfo.applicationInfo == null
                    || info.activityInfo.applicationInfo.enabled);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String resolveDefaultBrowserPackage(PackageManager pm, String selfPackage) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(PROBE_URL));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            ResolveInfo resolved = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
            if (resolved == null || resolved.activityInfo == null) {
                return null;
            }
            String pkg = resolved.activityInfo.packageName;
            if (pkg == null || "android".equals(pkg) || pkg.equals(selfPackage)) {
                return null;
            }
            return pkg;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String applicationLabel(PackageManager pm, String packageName) {
        try {
            ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
            CharSequence label = pm.getApplicationLabel(appInfo);
            if (label != null && !label.toString().isBlank()) {
                return label.toString();
            }
        } catch (Throwable ignored) {
        }
        return packageName;
    }
}
