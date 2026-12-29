package dev.jason.gboardpatches.extension.customstickers;

import android.content.Context;
import android.util.Log;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Text and screen helpers shared by the Custom Stickers settings screens. */
final class GboardCustomStickersUi {
    private static final String TAG = "GboardPatches";
    static final String[] IMAGE_TYPES = {
            "image/png", "image/webp", "image/jpeg", "image/gif"
    };
    // White, black, yellow, pink.
    static final int[] OUTLINE_COLORS = {0xFFFFFFFF, 0xFF000000, 0xFFFFD600, 0xFFFF4081};

    private static final String[] ARCHIVE_TYPES = {
            "application/zip", "application/x-zip-compressed", "application/octet-stream"
    };
    private static final String NEW_PACK = "new";

    private final Context context;
    final String entryTitle;
    final String headerBadge;

    GboardCustomStickersUi(Context context) {
        this.context = context;
        entryTitle = text(R.string.gboard_patches_custom_stickers_title, "Custom Stickers");
        headerBadge = text(R.string.gboard_patches_header_badge, "GBOARD");
    }

    String text(int resourceId, String fallback) {
        try {
            return GboardSettingsText.get(context, resourceId);
        } catch (Throwable throwable) {
            return fallback;
        }
    }

    String stickerCount(int count) {
        return String.format(Locale.ROOT,
                text(R.string.gboard_patches_custom_stickers_sticker_count, "%1$d stickers"), count);
    }

    /** {@code skipped} counts images the pack already had. */
    String addedMessage(int added, int failed, int skipped) {
        String message = failed == 0
                ? String.format(Locale.ROOT, text(R.string.gboard_patches_custom_stickers_added,
                        "%1$d stickers added."), added)
                : String.format(Locale.ROOT, text(
                        R.string.gboard_patches_custom_stickers_add_failed,
                        "%1$d added, %2$d could not be added."), added, failed);
        return skipped == 0 ? message : message + " " + String.format(Locale.ROOT, text(
                R.string.gboard_patches_custom_stickers_skipped,
                "%1$d already in this pack."), skipped);
    }

    void showSaveFailed(GboardPatchesSettingsContract.FeatureHost host) {
        GboardPatchesSettingsContract.showMessage(host, text(
                R.string.gboard_patches_custom_stickers_save_failed, "Could not save the change."));
    }

    /** Asks for one of {@code packs}, with a "new pack" choice on top. */
    void choosePack(GboardPatchesSettingsContract.FeatureHost host, String title,
            List<GboardCustomStickersStore.Pack> packs, Runnable createAction,
            GboardPatchesSettingsContract.StringValueConsumer chosen) {
        String[] labels = new String[packs.size() + 1];
        String[] values = new String[labels.length];
        labels[0] = text(R.string.gboard_patches_custom_stickers_create, "Create sticker pack");
        values[0] = NEW_PACK;
        for (int i = 0; i < packs.size(); i++) {
            GboardCustomStickersStore.Pack pack = packs.get(i);
            labels[i + 1] = pack.name + " · " + stickerCount(pack.stickers.size());
            values[i + 1] = pack.id;
        }
        GboardPatchesSettingsContract.showChoiceDialog(host, title, labels, values, "",
                NEW_PACK, createAction, chosen);
    }

    /** Adds the file's stickers to {@code targetId}, or its packs as new ones when it is null. */
    void importArchive(GboardPatchesSettingsContract.FeatureHost host, Context hostContext,
            String targetId) {
        // The bounded picker reads the file on a worker thread.
        GboardPatchesSettingsContract.openBinaryDocument(host, ARCHIVE_TYPES,
                GboardCustomStickersStore.MAX_ARCHIVE_BYTES, document -> {
                    String message;
                    try {
                        if (targetId != null) {
                            int[] counts = GboardCustomStickersStore.importInto(
                                    hostContext, targetId, document.getData());
                            message = addedMessage(counts[0], 0, counts[1]);
                        } else {
                            List<GboardCustomStickersStore.Pack> added =
                                    GboardCustomStickersStore.importArchive(hostContext,
                                            document.getData(), text(
                                                    R.string.gboard_patches_custom_stickers_imported_name,
                                                    "Imported stickers"));
                            for (GboardCustomStickersStore.Pack pack : added) {
                                GboardCustomStickersRuntime.setShownInKeyboard(
                                        hostContext, pack.id, true);
                            }
                            message = added.size() == 1
                                    ? String.format(Locale.ROOT, text(
                                            R.string.gboard_patches_custom_stickers_imported,
                                            "Imported pack %1$s."), added.get(0).name)
                                    : String.format(Locale.ROOT, text(
                                            R.string.gboard_patches_custom_stickers_imported_many,
                                            "Imported %1$d packs."), added.size());
                        }
                    } catch (Throwable failure) {
                        Log.w(TAG, "Failed to import sticker pack", failure);
                        message = text(R.string.gboard_patches_custom_stickers_import_failed,
                                "This file is not a sticker pack.");
                    }
                    GboardPatchesSettingsContract.showMessage(host, message);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    static void background(Runnable work) {
        Thread thread = new Thread(work, "GboardCustomStickers");
        thread.setDaemon(true);
        thread.start();
    }

    List<GboardPatchesSettingsContract.StatusBlock> progressBlocks(String progress) {
        return progress == null ? Collections.emptyList() : Collections.singletonList(
                new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_custom_stickers_working, "Working…"),
                        progress, GboardPatchesSettingsContract.StatusTone.INFO));
    }

    GboardPatchesSettingsContract.Screen errorScreen() {
        return statusScreen(
                text(R.string.gboard_patches_custom_stickers_error_title, "Custom Stickers unavailable"),
                text(R.string.gboard_patches_custom_stickers_error_summary, ""));
    }

    GboardPatchesSettingsContract.Screen statusScreen(String title, String summary) {
        return new GboardPatchesSettingsContract.Screen(
                entryTitle, headerBadge, entryTitle, "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        title, summary, GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    static void runSafely(String operation, Runnable action) {
        try {
            action.run();
        } catch (Throwable throwable) {
            try {
                Log.w(TAG, "Failed to " + operation, throwable);
            } catch (Throwable ignored) {
                // Feature callbacks must not propagate into the settings host.
            }
        }
    }
}
