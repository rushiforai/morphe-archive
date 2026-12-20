package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardLatinGlobeKeyIgnoreIntervalSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private static final String PREVIEW_VIDEO_DEFAULT_ASSET = "settings-previews/keyboard/gboard_latin_globe_key_ignore_interval_default.mp4";
    private static final String PREVIEW_VIDEO_PATCHED_ASSET = "settings-previews/keyboard/gboard_latin_globe_key_ignore_interval_patched.mp4";
    private final String headerBadge, entryTitle, entrySummary, headerSummary, errorTitle, errorSummary;
    private final String enabledTitle, enabledSummary, intervalTitle, intervalSummary, intervalDialogTitle;
    private final String intervalDialogHint, intervalDialogError, sectionBehavior, previewMessage;
    private final String previewDefaultCaption, previewPatchedCaption, intervalValueTemplate, intervalValueDefaultTemplate;

    public GboardLatinGlobeKeyIgnoreIntervalSettingsFeature(Context c) {
        headerBadge = GboardSettingsText.get(c, R.string.gboard_patches_header_badge);
        entryTitle = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_title);
        entrySummary = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_summary);
        headerSummary = GboardSettingsText.format(c, R.string.gboard_patches_latin_globe_header_summary, GboardLatinGlobeKeyIgnoreIntervalSettings.DEFAULT_INTERVAL_MS);
        errorTitle = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_error_title);
        errorSummary = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_error_summary);
        enabledTitle = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_enabled_title);
        enabledSummary = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_enabled_summary);
        intervalTitle = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_interval_title);
        intervalSummary = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_interval_summary);
        intervalDialogTitle = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_dialog_title);
        intervalDialogHint = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_dialog_hint);
        intervalDialogError = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_dialog_error);
        sectionBehavior = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_section_behavior);
        previewMessage = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_preview_message);
        previewDefaultCaption = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_preview_default);
        previewPatchedCaption = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_preview_patched);
        intervalValueTemplate = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_interval_value);
        intervalValueDefaultTemplate = GboardSettingsText.get(c, R.string.gboard_patches_latin_globe_interval_value_default);
    }

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public boolean isAvailable(Context c) { return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_LATIN_GLOBE_KEY_IGNORE_INTERVAL); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            SharedPreferences prefs = GboardLatinGlobeKeyIgnoreIntervalSettings.preferences(host.getContext());
            GboardLatinGlobeKeyIgnoreIntervalSettings.ensureDefaults(prefs);
            boolean enabled = GboardLatinGlobeKeyIgnoreIntervalSettings.readEnabled(prefs);
            int intervalMs = GboardLatinGlobeKeyIgnoreIntervalSettings.readIntervalMs(prefs);
            var preview = new GboardPatchesSettingsContract.PreviewSpec(intervalTitle, previewMessage, GboardPatchesSettingsContract.PreviewLayout.STACKED,
                    GboardPatchesSettingsContract.PreviewVideo.fromAsset(PREVIEW_VIDEO_DEFAULT_ASSET, previewDefaultCaption),
                    GboardPatchesSettingsContract.PreviewVideo.fromAsset(PREVIEW_VIDEO_PATCHED_ASSET, previewPatchedCaption));
            return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, headerSummary, Collections.emptyList(),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section(sectionBehavior, Arrays.asList(
                            new GboardPatchesSettingsContract.ToggleRow(enabledTitle, enabledSummary, true, enabled,
                                    v -> GboardLatinGlobeKeyIgnoreIntervalSettings.writeEnabled(prefs, v)),
                            new GboardPatchesSettingsContract.SelectorRow(intervalTitle, intervalSummary,
                                    intervalLabel(intervalMs), enabled, () -> showIntervalDialog(host, prefs), preview)))),
                    GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) { Log.w(TAG, "Failed to render Latin globe key ignore interval settings screen", throwable); return buildErrorScreen(); }
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, headerSummary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(errorTitle, errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
    }

    private void showIntervalDialog(GboardPatchesSettingsContract.FeatureHost host, SharedPreferences prefs) {
        GboardPatchesSettingsContract.showTextInputDialog(host, intervalDialogTitle, intervalDialogHint,
                Integer.toString(GboardLatinGlobeKeyIgnoreIntervalSettings.readIntervalMs(prefs)), value -> {
                    if (!GboardLatinGlobeKeyIgnoreIntervalSettings.writeIntervalMs(prefs, parseIntervalValue(value)))
                        throw new IllegalStateException("Failed to persist interval value");
                });
    }

    private int parseIntervalValue(String value) {
        if (value == null) throw new IllegalArgumentException(intervalDialogError);
        int parsed; try { parsed = Integer.parseInt(value.trim()); } catch (NumberFormatException e) { throw new IllegalArgumentException(intervalDialogError); }
        if (parsed < GboardLatinGlobeKeyIgnoreIntervalSettings.MIN_INTERVAL_MS || parsed > GboardLatinGlobeKeyIgnoreIntervalSettings.MAX_INTERVAL_MS)
            throw new IllegalArgumentException(intervalDialogError);
        return parsed;
    }

    private String intervalLabel(int ms) {
        return String.format(Locale.US, ms == GboardLatinGlobeKeyIgnoreIntervalSettings.DEFAULT_INTERVAL_MS ? intervalValueDefaultTemplate : intervalValueTemplate, ms);
    }
}
