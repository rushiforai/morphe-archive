package dev.jason.gboardpatches.extension.customstickers;

import static dev.jason.gboardpatches.extension.customstickers.GboardCustomStickersUi.background;
import static dev.jason.gboardpatches.extension.customstickers.GboardCustomStickersUi.runSafely;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/** Shows the images of a linked web page; the picked ones go to a new or existing sticker pack. */
final class GboardCustomStickersWebImportFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private final GboardCustomStickersUi ui;
    // The pack this page was opened from; null when opened from the pack list.
    private final String targetPackId;
    private final Set<File> selected = new LinkedHashSet<>();
    private volatile List<File> images = Collections.emptyList();
    private volatile String title = "";
    // Progress text while loading or saving; null when idle.
    private volatile String busy;
    private volatile boolean saving;

    GboardCustomStickersWebImportFeature(GboardCustomStickersUi ui, String targetPackId) {
        this.ui = ui;
        this.targetPackId = targetPackId;
    }

    /** Asks for a link, then opens the page's images; {@code targetPackId} may be null. */
    static void askLink(GboardCustomStickersUi ui, GboardPatchesSettingsContract.FeatureHost host,
            Context context, String targetPackId) {
        GboardPatchesSettingsContract.showTextInputDialog(host,
                ui.text(R.string.gboard_patches_custom_stickers_web_import,
                        "Import from web page"),
                ui.text(R.string.gboard_patches_custom_stickers_web_link_hint, "Page link"), "",
                input -> runSafely("open sticker web page", () -> {
                    String link = GboardCustomStickersWebPage.linkIn(input);
                    if (link == null) {
                        GboardPatchesSettingsContract.showMessage(host, ui.text(
                                R.string.gboard_patches_custom_stickers_web_bad_link,
                                "This is not a web link."));
                        return;
                    }
                    GboardCustomStickersWebImportFeature feature =
                            new GboardCustomStickersWebImportFeature(ui, targetPackId);
                    GboardPatchesSettingsContract.openFeature(host, feature);
                    feature.load(host, context, link);
                }));
    }

    @Override
    public String getEntryTitle() {
        return ui.entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return "";
    }

    /** Saving ends by closing this page, so it must still be the open one. */
    @Override
    public boolean onBackRequested(GboardPatchesSettingsContract.FeatureHost host) {
        return saving;
    }

    /** Call on the main thread. */
    void load(GboardPatchesSettingsContract.FeatureHost host, Context context, String link) {
        busy = ui.text(R.string.gboard_patches_custom_stickers_web_opening, "Opening the page…");
        try {
            GboardCustomStickersWebPage.open(context, link, page -> {
                title = page.title;
                background(() -> download(host, context, page.images));
            });
        } catch (RuntimeException noBrowser) {
            // Android System WebView can be disabled or missing.
            Log.w(TAG, "Failed to open the web page", noBrowser);
            busy = null;
        }
        GboardPatchesSettingsContract.refresh(host);
    }

    private void download(GboardPatchesSettingsContract.FeatureHost host, Context context,
            List<String> links) {
        int[] done = new int[1];
        try {
            images = GboardCustomStickersWebPage.download(context, links, () -> {
                busy = String.format(Locale.ROOT, ui.text(
                        R.string.gboard_patches_custom_stickers_web_downloading,
                        "Downloading images: %1$d of %2$d"), ++done[0], links.size());
                GboardPatchesSettingsContract.refresh(host);
            });
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to download web page images", failure);
        }
        busy = null;
        GboardPatchesSettingsContract.refresh(host);
    }

    /** Test seam: shows already downloaded images. */
    void show(String pageTitle, List<File> files) {
        title = pageTitle;
        images = files;
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context context = host == null ? null : host.getContext();
            if (context == null) return ui.errorScreen();
            List<File> shown = images;
            boolean idle = busy == null;
            if (idle && shown.isEmpty()) {
                return ui.statusScreen(
                        ui.text(R.string.gboard_patches_custom_stickers_web_empty,
                                "No images found"),
                        ui.text(R.string.gboard_patches_custom_stickers_web_empty_summary, ""));
            }
            List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
            if (!shown.isEmpty()) {
                boolean all = selected.size() == shown.size();
                List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
                rows.add(new GboardPatchesSettingsContract.ActionRow(
                        all ? ui.text(R.string.gboard_patches_custom_stickers_clear_selection,
                                        "Clear selection")
                                : ui.text(R.string.gboard_patches_custom_stickers_select_all,
                                        "Select all"),
                        "", idle, () -> runSafely("change selection", () -> {
                            if (all) selected.clear(); else selected.addAll(shown);
                            GboardPatchesSettingsContract.refresh(host);
                        })));
                Set<File> picked = new LinkedHashSet<>(selected);
                rows.add(new GboardPatchesSettingsContract.CustomViewRow(viewHost ->
                        GboardCustomStickersViews.createImagePicker(viewHost.getContext(), shown,
                                picked,
                                ui.text(R.string.gboard_patches_custom_stickers_sticker_item,
                                        "Sticker %1$d"),
                                ui.text(R.string.gboard_patches_custom_stickers_selected,
                                        "Selected"),
                                file -> runSafely("pick web image", () -> {
                                    if (saving) return;
                                    if (!selected.remove(file)) selected.add(file);
                                    GboardPatchesSettingsContract.refresh(host);
                                }))));
                sections.add(new GboardPatchesSettingsContract.Section(
                        String.format(Locale.ROOT, ui.text(
                                R.string.gboard_patches_custom_stickers_selected_count,
                                "%1$d selected"), selected.size()),
                        ui.text(R.string.gboard_patches_custom_stickers_web_rights,
                                "Only import images you have the right to use."),
                        GboardPatchesSettingsContract.SectionStyle.DEFAULT, rows));
            }
            return new GboardPatchesSettingsContract.Screen(
                    ui.entryTitle, ui.headerBadge,
                    ui.text(R.string.gboard_patches_custom_stickers_web_import,
                            "Import from web page"),
                    title, ui.progressBlocks(busy), sections,
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT,
                    new GboardPatchesSettingsContract.CommandRow(
                            ui.text(R.string.gboard_patches_custom_stickers_add, "Add stickers"),
                            "", idle && !selected.isEmpty(),
                            () -> runSafely("add web stickers",
                                    () -> chooseTarget(host, context))));
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render web page images", throwable);
            return ui.errorScreen();
        }
    }

    private void chooseTarget(GboardPatchesSettingsContract.FeatureHost host, Context context) {
        if (targetPackId != null) {
            startSaving(host, context, targetPackId, null);
            return;
        }
        List<GboardCustomStickersStore.Pack> packs = GboardCustomStickersStore.load(context);
        if (packs.isEmpty()) {
            askName(host, context);
            return;
        }
        ui.choosePack(host, ui.text(R.string.gboard_patches_custom_stickers_add, "Add stickers"),
                packs, () -> askName(host, context),
                packId -> startSaving(host, context, packId, null));
    }

    private void askName(GboardPatchesSettingsContract.FeatureHost host, Context context) {
        GboardPatchesSettingsContract.showTextInputDialog(host,
                ui.text(R.string.gboard_patches_custom_stickers_create, "Create sticker pack"),
                ui.text(R.string.gboard_patches_custom_stickers_name_hint, "Pack name"),
                GboardCustomStickersStore.cleanName(title),
                name -> startSaving(host, context, null, name));
    }

    private void startSaving(GboardPatchesSettingsContract.FeatureHost host, Context context,
            String packId, String newName) {
        runSafely("save web stickers", () -> {
            if (saving) return;
            // Page order, not the order they were tapped in.
            List<File> picked = new ArrayList<>(images);
            picked.retainAll(selected);
            saving = true;
            background(() -> save(host, context, packId, newName, picked));
        });
    }

    /** Adds to {@code packId}, or to a new pack called {@code newName} when it is null. */
    void save(GboardPatchesSettingsContract.FeatureHost host, Context context, String packId,
            String newName, List<File> picked) {
        boolean isNew = packId == null;
        int added = 0;
        int skipped = 0;
        try {
            if (isNew) packId = GboardCustomStickersStore.createPack(context, newName).id;
            for (int i = 0; i < picked.size(); i++) {
                busy = String.format(Locale.ROOT, ui.text(
                        R.string.gboard_patches_custom_stickers_adding_progress,
                        "Adding stickers: %1$d done"), i);
                GboardPatchesSettingsContract.refresh(host);
                try {
                    if (GboardCustomStickersStore.addIfNew(context, packId,
                            Files.readAllBytes(picked.get(i).toPath()))) {
                        added++;
                    } else {
                        skipped++;
                    }
                } catch (Throwable failure) {
                    Log.w(TAG, "Failed to add web sticker", failure);
                }
            }
            if (isNew && added == 0) GboardCustomStickersStore.deletePack(context, packId);
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to save web stickers", failure);
        }
        busy = null;
        saving = false;
        if (added + skipped == 0) {
            ui.showSaveFailed(host);
            GboardPatchesSettingsContract.refresh(host);
            return;
        }
        // An existing pack keeps its own choice.
        if (isNew) GboardCustomStickersRuntime.setShownInKeyboard(context, packId, true);
        GboardCustomStickersWebPage.clear(context);
        GboardPatchesSettingsContract.showMessage(host,
                ui.addedMessage(added, picked.size() - added - skipped, skipped));
        // Back to the pack list or the pack this was opened from.
        GboardPatchesSettingsContract.closeFeature(host);
    }
}
