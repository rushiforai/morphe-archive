package dev.jason.gboardpatches.extension.customstickers;

import static dev.jason.gboardpatches.extension.customstickers.GboardCustomStickersUi.runSafely;

import android.content.Context;
import android.util.Log;

import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/** Every sticker of a pack with its tags, so a whole pack can be tagged in one place. */
final class GboardCustomStickersTagListFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private final GboardCustomStickersUi ui;
    private final String packId;

    GboardCustomStickersTagListFeature(GboardCustomStickersUi ui, String packId) {
        this.ui = ui;
        this.packId = packId;
    }

    @Override
    public String getEntryTitle() {
        return ui.entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return "";
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context hostContext = host == null ? null : host.getContext();
            if (hostContext == null) return ui.errorScreen();
            GboardCustomStickersStore.Pack pack =
                    GboardCustomStickersStore.findPack(hostContext, packId);
            if (pack == null) {
                return ui.statusScreen(ui.entryTitle, ui.text(
                        R.string.gboard_patches_custom_stickers_pack_missing,
                        "This sticker pack no longer exists."));
            }
            String title = ui.text(R.string.gboard_patches_custom_stickers_tag_stickers,
                    "Tag stickers");
            String noTags = ui.text(R.string.gboard_patches_custom_stickers_tags_add_row,
                    "No tags, tap to add");
            GboardPatchesSettingsContract.Row list =
                    new GboardPatchesSettingsContract.CustomViewRow(viewHost ->
                            GboardCustomStickersViews.createTagList(viewHost.getContext(), pack,
                                    noTags, (fileName, position) -> runSafely(
                                            "edit sticker tags",
                                            () -> edit(host, hostContext, pack, fileName))));
            return new GboardPatchesSettingsContract.Screen(
                    title, ui.headerBadge, title, pack.name, Collections.emptyList(),
                    List.of(new GboardPatchesSettingsContract.Section(null,
                            ui.text(R.string.gboard_patches_custom_stickers_tag_list_hint, ""),
                            GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                            Collections.singletonList(list))),
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render sticker tags", throwable);
            return ui.errorScreen();
        }
    }

    private void edit(GboardPatchesSettingsContract.FeatureHost host, Context hostContext,
            GboardCustomStickersStore.Pack pack, String fileName) {
        GboardCustomStickersTagsDialog.show(host, ui, pack.tagsOf(fileName),
                GboardCustomStickersTagsDialog.history(GboardCustomStickersStore.load(hostContext)),
                tags -> runSafely("save sticker tags", () -> {
                    try {
                        GboardCustomStickersStore.setTags(hostContext, packId,
                                Collections.singletonList(fileName), tags);
                    } catch (Throwable failure) {
                        Log.w(TAG, "Failed to save sticker tags", failure);
                        ui.showSaveFailed(host);
                    }
                    GboardPatchesSettingsContract.refresh(host);
                }));
    }
}
