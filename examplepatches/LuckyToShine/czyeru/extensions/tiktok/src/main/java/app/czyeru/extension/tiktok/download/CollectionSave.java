package app.czyeru.extension.tiktok.download;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;

/** Saves the videos of an opened collection, one by one with pauses, into a folder with its name. */
public final class CollectionSave {
    private static final int[] COUNTS = {25, 50, 100, 200};
    private static final long PAUSE_MS = 1_500L;
    private static final AtomicBoolean BUSY = new AtomicBoolean();

    /** The videos the collection shows now. */
    public interface Posts {
        List<Object> loaded();
    }

    private CollectionSave() {
    }

    public static void choose(View list, String name, Posts posts) {
        Activity activity = Utils.getVisibleActivity();
        if (activity == null) {
            return;
        }
        String[] labels = new String[COUNTS.length];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = "Up to " + COUNTS[index] + " videos";
        }
        new AlertDialog.Builder(activity)
                .setTitle("Download from " + name)
                .setItems(labels, (dialog, which) -> start(activity, list, name, COUNTS[which], posts))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void start(Activity activity, View list, String name, int wanted, Posts posts) {
        if (Build.VERSION.SDK_INT < 29
                && activity.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Utils.showToastLong("Allow storage for TikTok to save videos");
            return;
        }
        if (!BUSY.compareAndSet(false, true)) {
            Utils.showToastShort("A collection is already being saved");
            return;
        }
        ScrollLoader.whenFocused(activity, WholeProfileSave.SHEET_WAIT_MS, () -> {
            Utils.showToastShort("Loading the videos. Stay on this page.");
            ScrollLoader.start(activity, list, wanted, () -> unique(posts).size(), (end, count) -> {
                List<Object> found = unique(posts);
                if (end == ScrollLoader.End.COVERED || end == ScrollLoader.End.LEFT
                        || end == ScrollLoader.End.STOPPED || found.isEmpty()) {
                    BUSY.set(false);
                    Utils.showToastLong(found.isEmpty() ? "No videos to save"
                            : "Stopped. The collection was covered or closed.");
                    return;
                }
                queue(activity, name, new ArrayList<>(found.subList(0, Math.min(wanted, found.size()))));
            });
        }, () -> {
            BUSY.set(false);
            Utils.showToastLong("Try again with the collection open");
        });
    }

    private static List<Object> unique(Posts posts) {
        Map<String, Object> found = new LinkedHashMap<>();
        for (Object post : posts.loaded()) {
            String id = GridPicker.pickableId(post);
            if (id != null && !found.containsKey(id)) {
                found.put(id, post);
            }
        }
        return new ArrayList<>(found.values());
    }

    private static void queue(Context context, String name, List<Object> posts) {
        Context app = context.getApplicationContext();
        List<Object> items = Collections.unmodifiableList(posts);
        String folder = WholeProfileSave.folder(DownloadsPatch.getVideoDownloadPath(), name);
        SaveProgress progress = SaveProgress.queuedFiles(items.size());
        MediaJobScheduler.Job job = progress.submit("collection", null, items.size(),
                () -> run(app, items, folder, progress), () -> BUSY.set(false));
        if (job == null) {
            BUSY.set(false);
            Utils.showToastLong("The collection could not be saved. Try again.");
        }
    }

    private static void run(Context app, List<Object> items, String folder, SaveProgress progress) {
        MediaFileWriter.Saved[] last = {null};
        try {
            SaveProgress.Outcome outcome = progress.run(index -> {
                if (index > 0) {
                    SystemClock.sleep(PAUSE_MS);
                }
                BatchSave.saveInto(app, items.get(index), last, WholeProfileSave.quality(), folder);
            });
            SaveNotice.saved(outcome.complete() ? "Saved " + outcome.saved + " videos to " + folder
                    : SaveProgress.message(outcome, ""), last[0]);
        } catch (RuntimeException failure) {
            Logger.printException(() -> "The collection save failed", failure);
            Utils.showToastLong("The collection could not be saved. Try again.");
        }
    }
}
