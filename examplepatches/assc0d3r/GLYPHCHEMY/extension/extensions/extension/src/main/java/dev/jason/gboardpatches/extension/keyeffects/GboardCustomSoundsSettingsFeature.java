package dev.jason.gboardpatches.extension.keyeffects;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Top-level Keyboard Tools screen for Custom Key Sounds:
 * - Master toggle (automatically mutes stock Gboard keypress sound when enabled)
 * - Dedicated volume slider (10..100%)
 * - Import sound pack (.zip) and choose active imported pack (with instant preview)
 */
public final class GboardCustomSoundsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private static final int MAX_SOUND_ZIP_BYTES = GboardKeySoundsArchive.MAX_ARCHIVE_BYTES;
    private final Context context;

    public GboardCustomSoundsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_custom_sounds_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_custom_sounds_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.PLAY;
    }

    @Override
    public String getEntryTone() {
        return "purple";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_CUSTOM_KEY_SOUNDS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();

        boolean enabled = GboardKeyEffectsSettings.isCustomSoundEnabled(ctx);
        int volume = GboardKeyEffectsSettings.getCustomSoundVolume(ctx);
        List<String> packs = GboardKeySoundsEngine.listInstalledPacks(ctx);
        String activePack = GboardKeyEffectsSettings.getActiveSoundPack(ctx);
        String activeLabel = (activePack.isEmpty() || !packs.contains(activePack))
                ? text(ctx, R.string.gboard_patches_custom_sounds_none)
                : activePack;

        GboardPatchesSettingsContract.ToggleRow enableRow = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_custom_sounds_enable_title),
                text(ctx, R.string.gboard_patches_custom_sounds_enable_summary),
                true,
                enabled,
                value -> {
                    GboardKeyEffectsSettings.writeCustomSoundEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                });

        GboardPatchesSettingsContract.ActionRow packRow = new GboardPatchesSettingsContract.ActionRow(
                text(ctx, R.string.gboard_patches_custom_sounds_pack_title),
                activeLabel,
                !packs.isEmpty(),
                () -> {
                    String[] labels = packs.toArray(new String[0]);
                    host.submit(h -> h.showChoiceDialog(
                            text(ctx, R.string.gboard_patches_custom_sounds_pack_title),
                            labels,
                            labels,
                            activePack,
                            null,
                            null,
                            chosen -> {
                                GboardKeyEffectsSettings.writeActiveSoundPack(ctx, chosen);
                                if (!GboardKeySoundsEngine.previewPackSequence(ctx, chosen)) {
                                    GboardPatchesSettingsContract.showMessage(h,
                                            text(ctx, R.string.gboard_patches_custom_sounds_preview_muted));
                                }
                                h.refresh();
                            }));
                });

        GboardPatchesSettingsContract.SliderRow volumeRow =
                new GboardPatchesSettingsContract.SliderRow(
                text(ctx, R.string.gboard_patches_custom_sounds_volume_title),
                volume + "%",
                10,
                100,
                1,
                volume,
                true,
                value -> value + "%",
                value -> {
                    GboardKeyEffectsSettings.writeCustomSoundVolume(ctx, value);
                    GboardKeySoundsEngine.previewPack(ctx, activePack);
                    GboardPatchesSettingsContract.refresh(host);
                });

        boolean canPreview = !packs.isEmpty() && packs.contains(activePack);
        GboardPatchesSettingsContract.ActionRow previewRow = new GboardPatchesSettingsContract.ActionRow(
                text(ctx, R.string.gboard_patches_custom_sounds_preview_title),
                text(ctx, R.string.gboard_patches_custom_sounds_preview_summary),
                canPreview,
                () -> {
                    if (!GboardKeySoundsEngine.previewPackSequence(ctx, activePack)) {
                        GboardPatchesSettingsContract.showMessage(host,
                                text(ctx, R.string.gboard_patches_custom_sounds_preview_muted));
                    }
                });

        GboardPatchesSettingsContract.ActionRow importRow = new GboardPatchesSettingsContract.ActionRow(
                text(ctx, R.string.gboard_patches_custom_sounds_import_title),
                text(ctx, R.string.gboard_patches_custom_sounds_import_summary),
                true,
                () -> GboardPatchesSettingsContract.openBinaryDocument(
                        host,
                        new String[] {"application/zip", "application/octet-stream", "*/*"},
                        MAX_SOUND_ZIP_BYTES,
                        doc -> {
                            try {
                                List<String> imported = GboardKeySoundsEngine.importSoundPackZip(
                                        ctx, doc.getDisplayName(), doc.getData());
                                if (imported.isEmpty()) {
                                    GboardPatchesSettingsContract.showMessage(host,
                                            text(ctx, R.string.gboard_patches_custom_sounds_import_failed));
                                } else {
                                    GboardPatchesSettingsContract.showMessage(host,
                                            text(ctx, R.string.gboard_patches_custom_sounds_import_done)
                                                    + " (" + imported.size() + ")");
                                }
                            } catch (java.io.IOException failure) {
                                GboardPatchesSettingsContract.showMessage(host,
                                        text(ctx, R.string.gboard_patches_custom_sounds_import_failed));
                            }
                            GboardPatchesSettingsContract.refresh(host);
                        }));

        List<GboardPatchesSettingsContract.Row> importRows = new ArrayList<>();
        importRows.add(importRow);
        if (!packs.isEmpty()) {
            importRows.add(new GboardPatchesSettingsContract.ActionRow(
                    text(ctx, R.string.gboard_patches_custom_sounds_clear_title),
                    text(ctx, R.string.gboard_patches_custom_sounds_clear_summary),
                    true,
                    () -> {
                        GboardKeySoundsEngine.clearAllImportedPacks(ctx);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
        }

        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_custom_sounds_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_custom_sounds_title),
                text(ctx, R.string.gboard_patches_custom_sounds_summary),
                Collections.emptyList(),
                Arrays.asList(
                        new GboardPatchesSettingsContract.Section(
                                text(ctx, R.string.gboard_patches_custom_sounds_title),
                                Arrays.asList(enableRow, packRow, volumeRow, previewRow)),
                        new GboardPatchesSettingsContract.Section(
                                text(ctx, R.string.gboard_patches_custom_sounds_import_title),
                                importRows)));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
