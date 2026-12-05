package dev.jason.gboardpatches.extension.toolbar;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Settings section for the ported Flexboard toolbar hotkeys.
 *
 * <p>The emitted toolbar buttons read {@link Hotkeys#shown(Context, int)} on every bar build, so a
 * slot only appears once its text is written here. One row per slot opens the composite editor
 * (text field plus the bundled icon grid); Export and Import move the whole set through the
 * clipboard as one blob.
 */
public final class GboardToolbarHotkeysSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private static final int SUMMARY_CODE_POINTS = 24;

    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;

    public GboardToolbarHotkeysSettingsFeature(Context context) {
        this.entryTitle = GboardSettingsText.get(
                context, R.string.gboard_patches_toolbar_hotkeys_title);
        this.entrySummary = GboardSettingsText.get(
                context, R.string.gboard_patches_toolbar_hotkeys_summary);
        this.headerBadge = GboardSettingsText.get(context, R.string.gboard_patches_header_badge);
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
                GboardPatchesFeatureAvailability.FEATURE_TOOLBAR_HOTKEYS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null || host.getContext() == null) {
            return new GboardPatchesSettingsContract.Screen(
                    entryTitle, headerBadge, entryTitle, entrySummary, Collections.emptyList());
        }
        Context context = host.getContext();
        try {
            return buildScreenForContext(host, context);
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render toolbar hotkeys settings", throwable);
            return new GboardPatchesSettingsContract.Screen(
                    entryTitle, headerBadge, entryTitle, entrySummary, Collections.emptyList());
        }
    }

    private GboardPatchesSettingsContract.Screen buildScreenForContext(
            GboardPatchesSettingsContract.FeatureHost host, Context context) {
        String slotEmptySummary = GboardSettingsText.get(
                context, R.string.gboard_patches_toolbar_hotkeys_slot_empty);
        String editorHint = GboardSettingsText.get(
                context, R.string.gboard_patches_toolbar_hotkeys_editor_hint);
        String iconLabel = GboardSettingsText.get(
                context, R.string.gboard_patches_toolbar_hotkeys_editor_icon);
        String saveLabel = GboardSettingsText.get(context, R.string.gboard_patches_dialog_save);
        String cancelLabel = GboardSettingsText.get(context, R.string.gboard_patches_dialog_cancel);

        List<GboardPatchesSettingsContract.Row> slotRows = new ArrayList<>();
        for (int slot = 1; slot <= Hotkeys.slotCount(); slot++) {
            final int target = slot;
            String text = Hotkeys.textOf(context, slot).trim();
            String summary;
            if (text.isEmpty()) {
                summary = slotEmptySummary;
            } else {
                summary = GboardSettingsText.format(
                        context,
                        R.string.gboard_patches_toolbar_hotkeys_slot_summary,
                        summarize(text));
            }
            slotRows.add(new GboardPatchesSettingsContract.SelectorRow(
                    GboardSettingsText.format(
                            context,
                            R.string.gboard_patches_toolbar_hotkeys_slot_title,
                            target),
                    summary,
                    "",
                    true,
                    () -> GboardHotkeyEditorDialog.show(
                            host,
                            target,
                            GboardSettingsText.format(
                                    context,
                                    R.string.gboard_patches_toolbar_hotkeys_editor_title,
                                    target),
                            editorHint,
                            iconLabel,
                            saveLabel,
                            cancelLabel,
                            () -> GboardPatchesSettingsContract.refresh(host))));
        }

        String importDialogTitle = GboardSettingsText.get(
                context, R.string.gboard_patches_toolbar_hotkeys_import_dialog_title);
        String importHint = GboardSettingsText.get(
                context, R.string.gboard_patches_toolbar_hotkeys_import_hint);
        String applyLabel = GboardSettingsText.get(
                context, R.string.gboard_patches_toolbar_hotkeys_import_apply);

        List<GboardPatchesSettingsContract.Row> shareRows = new ArrayList<>();
        shareRows.add(new GboardPatchesSettingsContract.CommandRow(
                GboardSettingsText.get(
                        context, R.string.gboard_patches_toolbar_hotkeys_export_title),
                GboardSettingsText.get(
                        context, R.string.gboard_patches_toolbar_hotkeys_export_summary),
                true,
                () -> {
                    String outcome = Hotkeys.exportToClipboard(context);
                    GboardPatchesSettingsContract.showMessage(host, outcome);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        shareRows.add(new GboardPatchesSettingsContract.CommandRow(
                GboardSettingsText.get(
                        context, R.string.gboard_patches_toolbar_hotkeys_import_title),
                GboardSettingsText.get(
                        context, R.string.gboard_patches_toolbar_hotkeys_import_summary),
                true,
                () -> GboardHotkeyImportDialog.show(
                        host,
                        context,
                        importDialogTitle,
                        importHint,
                        applyLabel,
                        cancelLabel,
                        () -> GboardPatchesSettingsContract.refresh(host))));

        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                entrySummary,
                Collections.emptyList(),
                java.util.Arrays.asList(
                        new GboardPatchesSettingsContract.Section(
                                GboardSettingsText.get(
                                        context,
                                        R.string.gboard_patches_toolbar_hotkeys_section_slots),
                                slotRows),
                        new GboardPatchesSettingsContract.Section(
                                GboardSettingsText.get(
                                        context,
                                        R.string.gboard_patches_toolbar_hotkeys_section_share),
                                shareRows)));
    }

    private static String summarize(String text) {
        String flattened = text.replace('\n', ' ').replace('\r', ' ').trim();
        if (flattened.codePointCount(0, flattened.length()) <= SUMMARY_CODE_POINTS) {
            return flattened;
        }
        int cut = flattened.offsetByCodePoints(0, SUMMARY_CODE_POINTS - 1);
        return flattened.substring(0, cut) + "…";
    }
}