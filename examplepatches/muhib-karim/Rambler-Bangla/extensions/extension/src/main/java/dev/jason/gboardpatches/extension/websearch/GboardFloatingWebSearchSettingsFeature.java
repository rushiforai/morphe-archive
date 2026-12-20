package dev.jason.gboardpatches.extension.websearch;

import android.content.*;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardFloatingWebSearchSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches", PREVIEW_IMG_BROWSER = "settings-previews/websearch/01_floating_web_search_browser.png",
            PREVIEW_IMG_AP = "settings-previews/websearch/02_floating_web_search_access_point.png";
    private final Context textContext;

    public GboardFloatingWebSearchSettingsFeature(Context context) { textContext = context; }
    @Override public String getEntryTitle() { return text(R.string.gboard_patches_floating_web_search_title); }
    @Override public String getEntrySummary() { return text(R.string.gboard_patches_floating_web_search_summary); }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_FLOATING_WEB_SEARCH);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return errorScreen();
            SharedPreferences prefs = GboardFloatingWebSearchSettingsStore.preferences(host.getContext());
            GboardFloatingWebSearchSettings.ensureDefaults(prefs);
            GboardFloatingWebSearchSettingsSnapshot s = GboardFloatingWebSearchSettings.readSnapshotOrNull(prefs);
            return s == null ? errorScreen() : buildScreen(host, prefs, s);
        } catch (Throwable f) { logFailure("Failed to render Floating Web Search settings", f); return errorScreen(); }
    }

    private GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences prefs, GboardFloatingWebSearchSettingsSnapshot s) {
        Context ctx = host.getContext(); boolean on = s.isEnabled();
        List<GboardPatchesSettingsContract.Row> launchRows = new ArrayList<>();
        launchRows.add(selector(R.string.gboard_patches_floating_web_search_start_page_title, R.string.gboard_patches_floating_web_search_start_page_summary,
                startPageLabel(s.getStartPageMode()), on, () -> showStartPageDialog(host, s)));
        if (GboardFloatingWebSearchSettings.START_PAGE_CUSTOM.equals(s.getStartPageMode())) {
            launchRows.add(selector(R.string.gboard_patches_floating_web_search_custom_url_title, R.string.gboard_patches_floating_web_search_custom_url_summary,
                    s.getCustomStartPageUrl(), on, () -> showCustomUrlDialog(host, s.getCustomStartPageUrl())));
        }
        launchRows.add(selector(R.string.gboard_patches_floating_web_search_height_title, R.string.gboard_patches_floating_web_search_height_summary,
                s.getInitialHeightPercent() + "%", on, () -> showHeightDialog(host, s.getInitialHeightPercent())));
        launchRows.add(selector(R.string.gboard_patches_floating_web_search_browser_title, R.string.gboard_patches_floating_web_search_browser_summary,
                browserLabel(ctx, s.getBrowserProvider()), on, () -> showBrowserDialog(host, s.getBrowserProvider())));
        launchRows.add(new GboardPatchesSettingsContract.CommandRow(text(R.string.gboard_patches_floating_web_search_test_title),
                text(R.string.gboard_patches_floating_web_search_test_summary), on, () -> {
            try { GboardFloatingWebSearchSettingsSnapshot cur = GboardFloatingWebSearchSettings.readSnapshotOrNull(prefs); if (cur != null) GboardFloatingWebSearchRuntime.open(ctx, cur); }
            catch (Throwable f) { logFailure("Floating Web Search test launch failed", f); GboardFloatingWebSearchRuntime.showUnavailable(ctx); }
        }));
        GboardPatchesSettingsContract.Row toggle = new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_floating_web_search_enable_title), text(R.string.gboard_patches_floating_web_search_enable_summary),
                true, on, v -> safeWrite(() -> GboardFloatingWebSearchSettingsStore.writeEnabled(ctx, v)),
                new GboardPatchesSettingsContract.PreviewSpec(text(R.string.gboard_patches_floating_web_search_enable_title), "",
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage(PREVIEW_IMG_BROWSER, ""),
                        new GboardPatchesSettingsContract.PreviewImage(PREVIEW_IMG_AP, "")))
                .setRestartRequired(GboardFloatingWebSearchSettings.PREF_KEY_ENABLED);
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(), "",
                Collections.emptyList(), Arrays.asList(
                new GboardPatchesSettingsContract.Section(text(R.string.gboard_patches_floating_web_search_section_feature), Collections.singletonList(toggle)),
                new GboardPatchesSettingsContract.Section(text(R.string.gboard_patches_floating_web_search_section_launch), launchRows)),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private GboardPatchesSettingsContract.SelectorRow selector(int titleId, int sumId, String cur, boolean on, Runnable act) {
        return new GboardPatchesSettingsContract.SelectorRow(text(titleId), text(sumId), cur, on, act);
    }

    private void showStartPageDialog(GboardPatchesSettingsContract.FeatureHost host, GboardFloatingWebSearchSettingsSnapshot s) {
        showChoice(host, R.string.gboard_patches_floating_web_search_start_page_title,
                new String[]{"Google", "DuckDuckGo", "Bing", text(R.string.gboard_patches_floating_web_search_start_page_custom)},
                new String[]{GboardFloatingWebSearchSettings.START_PAGE_GOOGLE, GboardFloatingWebSearchSettings.START_PAGE_DUCKDUCKGO,
                        GboardFloatingWebSearchSettings.START_PAGE_BING, GboardFloatingWebSearchSettings.START_PAGE_CUSTOM},
                s.getStartPageMode(), GboardFloatingWebSearchSettings.START_PAGE_CUSTOM, () -> showCustomUrlDialog(host, s.getCustomStartPageUrl()),
                v -> GboardFloatingWebSearchSettingsStore.writeStartPageMode(host.getContext(), v), "Unable to show start page choices");
    }

    private void showCustomUrlDialog(GboardPatchesSettingsContract.FeatureHost host, String currentUrl) {
        try {
            GboardPatchesSettingsContract.showTextInputDialog(host, text(R.string.gboard_patches_floating_web_search_custom_url_title),
                    "https://example.com/", currentUrl, v -> {
                if (!GboardFloatingWebSearchSettings.isAllowedHttpsUrl(v)) throw new IllegalArgumentException(text(R.string.gboard_patches_floating_web_search_custom_url_error));
                if (!GboardFloatingWebSearchSettingsStore.writeCustomStartPage(host.getContext(), v)) throw new IllegalStateException("Unable to save custom start page");
            });
        } catch (Throwable f) { logFailure("Unable to show custom start page editor", f); }
    }

    private void showHeightDialog(GboardPatchesSettingsContract.FeatureHost host, int currentHeight) {
        int[] allowed = GboardFloatingWebSearchSettings.ALLOWED_HEIGHT_PERCENTAGES;
        String[] labels = new String[allowed.length], values = new String[allowed.length];
        for (int i = 0; i < allowed.length; i++) { labels[i] = allowed[i] + "%"; values[i] = Integer.toString(allowed[i]); }
        showChoice(host, R.string.gboard_patches_floating_web_search_height_title, labels, values, Integer.toString(currentHeight), "", () -> {},
                v -> GboardFloatingWebSearchSettingsStore.writeInitialHeightPercent(host.getContext(), Integer.parseInt(v)), "Unable to show initial height choices");
    }

    private void showBrowserDialog(GboardPatchesSettingsContract.FeatureHost host, String cur) {
        try {
            List<String> labels = new ArrayList<>(), values = new ArrayList<>();
            labels.add(text(R.string.gboard_patches_floating_web_search_browser_system_default)); values.add(GboardFloatingWebSearchSettings.BROWSER_SYSTEM_DEFAULT);
            for (GboardCustomTabsProviderResolver.ProviderOption p : GboardCustomTabsProviderResolver.installedProviders(host.getContext())) {
                labels.add(p.label); values.add(p.packageName);
            }
            if (!GboardFloatingWebSearchSettings.BROWSER_SYSTEM_DEFAULT.equals(cur) && !values.contains(cur)) { labels.add(cur); values.add(cur); }
            showChoice(host, R.string.gboard_patches_floating_web_search_browser_title, labels.toArray(new String[0]), values.toArray(new String[0]),
                    cur, "", () -> {}, v -> GboardFloatingWebSearchSettingsStore.writeBrowserProvider(host.getContext(), v), "Unable to show browser choices");
        } catch (Throwable f) { logFailure("Unable to show browser choices", f); }
    }

    private void showChoice(GboardPatchesSettingsContract.FeatureHost host, int titleId, String[] labels, String[] values,
            String cur, String customVal, Runnable customAct, BooleanStringWriter w, String err) {
        try { GboardPatchesSettingsContract.showChoiceDialog(host, text(titleId), labels, values, cur, customVal, customAct, v -> safeWrite(() -> w.write(v))); }
        catch (Throwable f) { logFailure(err, f); }
    }

    private String startPageLabel(String mode) {
        if (GboardFloatingWebSearchSettings.START_PAGE_DUCKDUCKGO.equals(mode)) return "DuckDuckGo";
        if (GboardFloatingWebSearchSettings.START_PAGE_BING.equals(mode)) return "Bing";
        return GboardFloatingWebSearchSettings.START_PAGE_CUSTOM.equals(mode) ? text(R.string.gboard_patches_floating_web_search_start_page_custom) : "Google";
    }

    private String browserLabel(Context ctx, String val) {
        if (GboardFloatingWebSearchSettings.BROWSER_SYSTEM_DEFAULT.equals(val)) return text(R.string.gboard_patches_floating_web_search_browser_system_default);
        for (GboardCustomTabsProviderResolver.ProviderOption p : GboardCustomTabsProviderResolver.installedProviders(ctx)) if (p.packageName.equals(val)) return p.label;
        return val;
    }

    private GboardPatchesSettingsContract.Screen errorScreen() {
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(), "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(text(R.string.gboard_patches_floating_web_search_error_title),
                        text(R.string.gboard_patches_floating_web_search_error_summary), GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
    }

    private String text(int id) { return GboardSettingsText.get(textContext, id); }
    private static void safeWrite(BooleanOperation op) { try { op.run(); } catch (Throwable f) { logFailure("Floating Web Search setting callback failed", f); } }
    private static void logFailure(String msg, Throwable f) { try { Log.w(TAG, msg, f); } catch (Throwable ignored) {} }
    private interface BooleanOperation { boolean run(); }
    private interface BooleanStringWriter { boolean write(String value); }
}
