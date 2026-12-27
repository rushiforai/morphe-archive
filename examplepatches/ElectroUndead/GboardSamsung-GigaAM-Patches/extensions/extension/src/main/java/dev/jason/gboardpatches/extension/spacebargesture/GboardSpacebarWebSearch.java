package dev.jason.gboardpatches.extension.spacebargesture;

import android.app.SearchManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsRuntime;

final class GboardSpacebarWebSearch {
    private static final String GOOGLE_APP = "com.google.android.googlequicksearchbox";

    private GboardSpacebarWebSearch() {
    }

    // Use a neutral host to keep site-specific deep links out of browser discovery.
    private static Intent browserIntent() {
        return new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.invalid/"))
                .addCategory(Intent.CATEGORY_BROWSABLE);
    }

    private static Map<String, ActivityInfo> handlers(PackageManager pm, Intent intent) {
        Map<String, ActivityInfo> result = new LinkedHashMap<>();
        for (ResolveInfo match : pm.queryIntentActivities(intent,
                PackageManager.MATCH_DEFAULT_ONLY | PackageManager.MATCH_ALL)) {
            ActivityInfo info = match.activityInfo;
            if (info != null && info.exported && info.enabled && info.applicationInfo != null
                    && info.applicationInfo.enabled
                    && (info.applicationInfo.flags & ApplicationInfo.FLAG_SUSPENDED) == 0) {
                result.putIfAbsent(info.packageName, info);
            }
        }
        return result;
    }

    private static Map<String, ActivityInfo> browsers(PackageManager pm) {
        // Download managers and link dispatchers can also claim every HTTPS link.
        Set<String> packages = new HashSet<>();
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER);
        for (ResolveInfo match : pm.queryIntentActivities(launcher, PackageManager.MATCH_ALL)) {
            if (match.activityInfo != null) packages.add(match.activityInfo.packageName);
        }
        Intent tabs = new Intent("android.support.customtabs.action.CustomTabsService");
        for (ResolveInfo match : pm.queryIntentServices(tabs, PackageManager.MATCH_ALL)) {
            if (match.serviceInfo != null) packages.add(match.serviceInfo.packageName);
        }
        Map<String, ActivityInfo> result = handlers(pm, browserIntent());
        result.keySet().retainAll(packages);
        result.remove(GOOGLE_APP);
        result.keySet().retainAll(handlers(pm, browserIntent()
                .setData(Uri.parse("http://example.invalid/"))).keySet());
        return result;
    }

    // Other apps (including link dispatchers) can also declare WEB_SEARCH.
    private static Intent googleSearchIntent() {
        return new Intent(Intent.ACTION_WEB_SEARCH).setPackage(GOOGLE_APP);
    }

    private static Map<String, ActivityInfo> availableApps(PackageManager pm) {
        Map<String, ActivityInfo> apps = browsers(pm);
        ActivityInfo google = handlers(pm, googleSearchIntent()).get(GOOGLE_APP);
        if (google != null) apps.put(GOOGLE_APP, google);
        return apps;
    }

    // An empty preference stays automatic. Only a deliberate tap pins a package.
    static String preferredBrowser(Context context, Set<String> available) {
        Set<String> hidden = GboardSpacebarGestureSettings.hiddenBrowsers(context);
        String explicit = GboardSpacebarGestureSettings.readSearchBrowser(context);
        if (!explicit.isEmpty()) {
            return available.contains(explicit) && !hidden.contains(explicit) ? explicit : "";
        }
        if (available.contains(GOOGLE_APP) && !hidden.contains(GOOGLE_APP)) return GOOGLE_APP;
        try {
            ResolveInfo resolved = context.getPackageManager().resolveActivity(
                    browserIntent(), PackageManager.MATCH_DEFAULT_ONLY);
            if (resolved != null && resolved.activityInfo != null) {
                String pkg = resolved.activityInfo.packageName;
                if (available.contains(pkg) && !hidden.contains(pkg)) return pkg;
            }
        } catch (RuntimeException ignored) {
            // Some devices restrict default-handler lookups. Use the eligible list below.
        }
        // Stable tie-breaker independent of package manager query order.
        String fallback = "";
        for (String pkg : available) {
            if (!hidden.contains(pkg) && (fallback.isEmpty() || pkg.compareTo(fallback) < 0)) {
                fallback = pkg;
            }
        }
        return fallback;
    }

    static Map<String, String> browserLabels(Context context) {
        Map<String, String> labels = new LinkedHashMap<>();
        try {
            PackageManager pm = context.getPackageManager();
            for (ActivityInfo info : availableApps(pm).values()) {
                try {
                    labels.put(info.packageName, info.applicationInfo.loadLabel(pm).toString());
                } catch (RuntimeException ignored) {
                    // Keep the remaining choices if a package disappears mid-query.
                }
            }
        } catch (RuntimeException ignored) {
            // A package can disappear while the settings screen is open.
        }
        return labels;
    }

    static String selectedText(EditorInfo editor, InputConnection connection, EditText internalEditor) {
        try {
            CharSequence selected;
            if (internalEditor != null) {
                EditorInfo internalInfo = new EditorInfo();
                internalInfo.inputType = internalEditor.getInputType();
                if (GboardTextShortcutsRuntime.isPasswordEditor(internalInfo)) return null;
                int start = internalEditor.getSelectionStart();
                int end = internalEditor.getSelectionEnd();
                if (start < 0 || end < 0 || start == end) return null;
                selected = internalEditor.getText().subSequence(
                        Math.min(start, end), Math.max(start, end));
            } else {
                if (connection == null || editor == null
                        || GboardTextShortcutsRuntime.isPasswordEditor(editor)) return null;
                selected = connection.getSelectedText(0);
            }
            if (selected == null) return null;
            String text = selected.toString();
            return text.codePoints().allMatch(c -> Character.isWhitespace(c)
                    || Character.isSpaceChar(c)) ? null : text;
        } catch (RuntimeException disconnected) {
            return null;
        }
    }

    static void search(Context context, String selection) {
        if (selection == null) return;
        try {
            Map<String, ActivityInfo> apps = availableApps(context.getPackageManager());
            String preferred = preferredBrowser(context, apps.keySet());
            ActivityInfo target = apps.get(preferred);
            if (target == null) return;
            Intent launch;
            if (GOOGLE_APP.equals(preferred)) {
                launch = googleSearchIntent().putExtra(SearchManager.QUERY, selection);
            } else {
                Uri url = Uri.parse("https://www.google.com/search").buildUpon()
                        .appendQueryParameter("q", selection).build();
                launch = browserIntent().setData(url);
            }
            // Pin the component so neither a chooser nor another app can receive the selection.
            context.startActivity(launch
                    .setComponent(new ComponentName(target.packageName, target.name))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException ignored) {
            // Editor disconnected or browser unavailable. Never retry with a different app.
        }
    }
}
