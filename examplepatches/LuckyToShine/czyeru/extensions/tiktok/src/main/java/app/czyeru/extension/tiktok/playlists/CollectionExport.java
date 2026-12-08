package app.czyeru.extension.tiktok.playlists;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.privacy.FavoritesLibrary;
import app.czyeru.extension.tiktok.settings.SettingsStatus;

/** Exports one collection to Downloads: read live, or from the last scan when TikTok does not answer. */
final class CollectionExport {
    private CollectionExport() {
    }

    static boolean enabled() {
        return SettingsStatus.exportCollectionEnabled;
    }

    static void open(Activity activity, String id, String name) {
        Context app = activity.getApplicationContext();
        new AlertDialog.Builder(activity)
                .setTitle("Export " + (name.isEmpty() ? "collection" : name))
                .setItems(new String[]{"CSV", "JSON"}, (ignored, which) -> {
                    Utils.showToastShort("Reading the collection…");
                    Utils.runOnBackgroundThread(() -> export(app, id, name, which == 1));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void export(Context context, String id, String name, boolean json) {
        try {
            FavoritesLibrary.Index index;
            String source = "";
            try {
                index = new FavoritesLibrary().scanCollection(id, name);
            } catch (Throwable live) {
                Logger.printException(() -> "Live collection read failed, using the last scan", live);
                index = only(FavoritesLibrary.load(context), id);
                if (index == null) {
                    Utils.showToastLong("Could not read this collection, and no favorites scan has it");
                    return;
                }
                source = " from the last scan";
            }
            String text = json ? FavoritesData.toJson(index) : FavoritesData.toCsv(index);
            String file = "tiktok-collection-" + fileName(name, id) + "-"
                    + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date())
                    + (json ? ".json" : ".csv");
            String where = ExportFavoritesPreference.write(context, file,
                    json ? "application/json" : "text/csv", text.getBytes(StandardCharsets.UTF_8));
            Utils.showToastLong("Exported " + index.videos.size() + " videos" + source + " to " + where);
        } catch (Throwable failure) {
            Logger.printException(() -> "Collection export failed", failure);
            Utils.showToastLong("The export failed. Nothing was saved.");
        }
    }

    /** The scan's videos in this collection, or null when the scan does not know it. */
    static FavoritesLibrary.Index only(FavoritesLibrary.Index all, String id) {
        if (all == null || !all.collections.containsKey(id)) return null;
        FavoritesLibrary.Index index = new FavoritesLibrary.Index();
        index.time = all.time;
        index.collections.putAll(all.collections);
        for (FavoritesLibrary.Video video : all.videos.values()) {
            if (video.collections.contains(id)) index.videos.put(video.id, video);
        }
        return index;
    }

    static String fileName(String name, String id) {
        String safe = name.replaceAll("[^\\p{L}\\p{N}_-]+", "-").replaceAll("^-+|-+$", "");
        if (safe.length() > 40) safe = safe.substring(0, 40);
        return safe.isEmpty() ? id : safe;
    }
}
