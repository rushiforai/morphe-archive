package dev.jason.gboardpatches.extension.manualincognito;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardManualIncognitoSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private static final String PREVIEW_IMAGE_ENABLED =
            "settings-previews/manualincognito/access_point.png";

    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;
    private final String sectionBehavior;
    private final String enabledTitle;
    private final String enabledSummary;
    private final String clipboardTitle;
    private final String clipboardSummary;
    private final String voiceTitle;
    private final String voiceSummary;
    private final String errorTitle;
    private final String errorSummary;

    public GboardManualIncognitoSettingsFeature(Context context) {
        this(
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_summary),
                GboardSettingsText.get(context, R.string.gboard_patches_header_badge),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_section_behavior),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_enabled_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_enabled_summary),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_clipboard_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_clipboard_summary),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_voice_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_voice_summary),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_error_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_manual_incognito_error_summary));
    }

    GboardManualIncognitoSettingsFeature(String entryTitle, String entrySummary,
            String headerBadge, String sectionBehavior, String enabledTitle,
            String enabledSummary, String clipboardTitle, String clipboardSummary,
            String voiceTitle, String voiceSummary, String errorTitle, String errorSummary) {
        this.entryTitle = entryTitle;
        this.entrySummary = entrySummary;
        this.headerBadge = headerBadge;
        this.sectionBehavior = sectionBehavior;
        this.enabledTitle = enabledTitle;
        this.enabledSummary = enabledSummary;
        this.clipboardTitle = clipboardTitle;
        this.clipboardSummary = clipboardSummary;
        this.voiceTitle = voiceTitle;
        this.voiceSummary = voiceSummary;
        this.errorTitle = errorTitle;
        this.errorSummary = errorSummary;
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context,
                GboardPatchesFeatureAvailability.FEATURE_MANUAL_INCOGNITO);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) {
                return buildErrorScreen();
            }
            Context context = host.getContext();
            GboardManualIncognitoSettings.RequestedPolicy requested =
                    GboardManualIncognitoSettings.read(context);
            return buildScreenForState(
                    requested,
                    value -> {
                        if (GboardManualIncognitoSettings.writeFeatureEnabled(context, value)) {
                            GboardPatchesSettingsContract.refresh(host);
                        }
                    },
                    value -> GboardManualIncognitoSettings.writeAllowClipboard(context, value),
                    value -> GboardManualIncognitoSettings.writeAllowVoiceTyping(context, value),
                    autoAppsSection(host, context, requested.featureEnabled));
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to render manual incognito settings", failure);
            return buildErrorScreen();
        }
    }

    GboardPatchesSettingsContract.Screen buildScreenForState(
            GboardManualIncognitoSettings.RequestedPolicy requested,
            GboardPatchesSettingsContract.ToggleAction featureToggle,
            GboardPatchesSettingsContract.ToggleAction clipboardToggle,
            GboardPatchesSettingsContract.ToggleAction voiceToggle) {
        return buildScreenForState(requested, featureToggle, clipboardToggle, voiceToggle, null);
    }

    /** {@code autoApps} is null when there is no context to read the app lists from. */
    GboardPatchesSettingsContract.Screen buildScreenForState(
            GboardManualIncognitoSettings.RequestedPolicy requested,
            GboardPatchesSettingsContract.ToggleAction featureToggle,
            GboardPatchesSettingsContract.ToggleAction clipboardToggle,
            GboardPatchesSettingsContract.ToggleAction voiceToggle,
            GboardPatchesSettingsContract.Section autoApps) {
        GboardManualIncognitoSettings.RequestedPolicy safeRequested = requested == null
                ? GboardManualIncognitoSettings.RequestedPolicy.defaults()
                : requested;
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                enabledTitle,
                enabledSummary,
                true,
                safeRequested.featureEnabled,
                featureToggle,
                buildEnabledPreview())
                .setRestartRequired(GboardManualIncognitoSettings.PREF_FEATURE_ENABLED)
                .setMasterToggle(true));
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                clipboardTitle,
                clipboardSummary,
                safeRequested.featureEnabled,
                safeRequested.allowClipboardRequested,
                clipboardToggle));
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                voiceTitle,
                voiceSummary,
                safeRequested.featureEnabled,
                safeRequested.allowVoiceRequested,
                voiceToggle));

        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
        sections.add(new GboardPatchesSettingsContract.Section(sectionBehavior, rows));
        if (autoApps != null) sections.add(autoApps);
        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                "",
                Collections.emptyList(),
                sections,
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private GboardPatchesSettingsContract.Section autoAppsSection(
            GboardPatchesSettingsContract.FeatureHost host, Context context, boolean enabled) {
        Map<String, String> chosen = GboardManualIncognitoSettings.autoApps(context);
        String summary = chosen.isEmpty()
                ? text(context, R.string.gboard_patches_manual_incognito_auto_apps_off)
                : String.join(", ", chosen.values());
        String title = text(context, R.string.gboard_patches_manual_incognito_auto_apps_title);
        return new GboardPatchesSettingsContract.Section(
                text(context, R.string.gboard_patches_manual_incognito_section_apps),
                Collections.singletonList(new GboardPatchesSettingsContract.ActionRow(
                        title, summary, enabled, () -> chooseAutoApps(host, context, title))));
    }

    /** Lists chosen apps first, then apps the keyboard was recently used in. */
    private void chooseAutoApps(GboardPatchesSettingsContract.FeatureHost host,
            Context context, String title) {
        Map<String, String> chosen = GboardManualIncognitoSettings.autoApps(context);
        Map<String, String> options = new LinkedHashMap<>(chosen);
        GboardManualIncognitoSettings.recentApps(context).forEach(options::putIfAbsent);
        if (options.isEmpty()) {
            GboardPatchesSettingsContract.showMessage(host,
                    text(context, R.string.gboard_patches_manual_incognito_auto_apps_empty));
            return;
        }
        String[] packages = options.keySet().toArray(new String[0]);
        String[] labels = new String[packages.length];
        boolean[] selected = new boolean[packages.length];
        for (int i = 0; i < packages.length; i++) {
            String label = options.get(packages[i]);
            labels[i] = label.equals(packages[i]) ? label : label + "\n" + packages[i];
            selected[i] = chosen.containsKey(packages[i]);
        }
        GboardPatchesSettingsContract.showMultiChoiceDialog(host, title, labels, packages,
                selected, text(context, R.string.gboard_patches_manual_incognito_auto_apps_save),
                values -> {
                    Map<String, String> updated = new LinkedHashMap<>();
                    for (String packageName : values) {
                        String label = options.get(packageName);
                        if (label != null) updated.put(packageName, label);
                    }
                    if (!GboardManualIncognitoSettings.writeAutoApps(context, updated)) {
                        Log.w(TAG, "Failed to save incognito apps");
                    }
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private static String text(Context context, int id) {
        return GboardSettingsText.get(context, id);
    }

    private GboardPatchesSettingsContract.PreviewSpec buildEnabledPreview() {
        return new GboardPatchesSettingsContract.PreviewSpec(
                enabledTitle,
                "",
                new GboardPatchesSettingsContract.PreviewImage(
                        PREVIEW_IMAGE_ENABLED,
                        ""));
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        errorTitle,
                        errorSummary,
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }
}
