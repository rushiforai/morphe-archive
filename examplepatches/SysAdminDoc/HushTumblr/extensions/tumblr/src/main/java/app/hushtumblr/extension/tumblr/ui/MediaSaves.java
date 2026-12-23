/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.ParcelFileDescriptor;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.TextSettings;

/**
 * Saves the videos and photos of a post. Android's DownloadManager fetches each file into Download
 * itself, so Android 10 and newer ask for no storage permission. Android 8 and 9 need Tumblr's own
 * storage permission, which Tumblr asks for when it saves a photo, so a save there without it asks
 * first and goes ahead once it's allowed. With a folder of your own picked ({@link SaveFolder}),
 * a finished file is copied there at once and its Download copy removed a little later. If Tumblr is
 * closed before that, or the folder can't be written, the file stays in Download. A file that was saved before and is
 * still there isn't fetched again. A toast says when everything is in, or that it failed.
 */
final class MediaSaves {
    /** Only Android's download service can send this, so no other app can fake a finished save. */
    static final String SENDER_PERMISSION = "android.permission.SEND_DOWNLOAD_COMPLETED_INTENTS";
    static final int PERMISSION_REQUEST = 0x4855;
    /**
     * How long a file that's in the folder stays in Download. After Android's download service says a
     * file is in, it still has one update of the file's gallery entry to make. A file removed before
     * that crashes the service, and Android closes Tumblr with it.
     */
    static final long LEAVES_DOWNLOADS_AFTER_MS = 15_000;

    /** What's being saved, which patch asked and what the toasts say about it. [folder] is null for Downloads. */
    enum Kind {
        VIDEO(FamilyNames.SHARE_VIDEO_LINKS, "video save") {
            @Override String saving(@Nullable String folder) {
                return folder == null ? L10n.t("Saving to Downloads") : L10n.f("Saving to %1$s", folder);
            }

            @Override String saved(@Nullable String folder) {
                return folder == null ? L10n.t("Video saved to Downloads") : L10n.f("Video saved to %1$s", folder);
            }

            @Override String failed() {
                return L10n.t("Couldn't save the video");
            }
        },
        PHOTOS(FamilyNames.SAVE_ALL_PHOTOS, "photo save") {
            @Override String saving(@Nullable String folder) {
                return folder == null ? L10n.t("Saving photos to Downloads") : L10n.f("Saving photos to %1$s", folder);
            }

            @Override String saved(@Nullable String folder) {
                return folder == null ? L10n.t("Photos saved to Downloads") : L10n.f("Photos saved to %1$s", folder);
            }

            @Override String failed() {
                return L10n.t("Couldn't save the photos");
            }
        };

        final String family, what;

        Kind(String family, String what) {
            this.family = family;
            this.what = what;
        }

        abstract String saving(@Nullable String folder);

        abstract String saved(@Nullable String folder);

        abstract String failed();
    }

    /** One file to save: where it is, what to call it and what it is. */
    static final class Item {
        final String address, name, mime;

        Item(String address, String name, String mime) {
            this.address = address;
            this.name = name;
            this.mime = mime;
        }
    }

    /** The files one tap asked for. Guarded by {@link #SAVES}. */
    private static final class Batch {
        final Kind kind;
        /** Null for Downloads. */
        @Nullable final Uri folder;
        @Nullable final String folderName;
        /** Files handed to DownloadManager or refused by it, those not done yet, and those that are in. */
        int asked, waiting, saved;
        /** Whether a finished file couldn't go to the folder and stayed in Downloads. */
        boolean strayed;
        /** Set while files are still being handed over, so the first one in can't end the batch. */
        boolean open = true;

        Batch(Kind kind, @Nullable Uri folder, @Nullable String folderName) {
            this.kind = kind;
            this.folder = folder;
            this.folderName = folderName;
        }
    }

    private static final class Save {
        final Batch batch;
        final Item item;

        Save(Batch batch, Item item) {
            this.batch = batch;
            this.item = item;
        }
    }

    /** Saves still downloading, by DownloadManager id. Also the lock for everything below. */
    private static final Map<Long, Save> SAVES = new HashMap<>();
    /** Files in the folder whose Download copy is about to go, by DownloadManager id, so it doesn't count as saved there. */
    private static final Set<Long> LEAVING = new HashSet<>();
    /** Batches still being handed over, which keep the listener though nothing is downloading yet. */
    private static int opening;
    private static WeakReference<Context> listening;
    /** The save waiting on Android 8 and 9's storage prompt, if one is. Main thread only. */
    private static AfterPrompt asking;

    private MediaSaves() {}

    /** Whether [address] is a web address DownloadManager can fetch. */
    static boolean savable(@Nullable String address) {
        if (address == null) return false;
        String scheme = Uri.parse(address).getScheme();
        return "https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme);
    }

    /** Called on the main thread. One file for Downloads is handed over at once, anything more in the background. */
    static void save(Context context, Kind kind, List<Item> items) {
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && !canWrite(context)) {
                askThenSave(context, kind, items);
                return;
            }
            Context app = context.getApplicationContext();
            Uri folder = SaveFolder.now(app);
            if (folder == null && items.size() == 1) start(app, kind, items, null);
            else if (!Utils.runOnBackgroundThread(() -> start(app, kind, items, folder))) throw new IllegalStateException("too busy to save");
        } catch (Throwable failure) {
            HookStatus.threw(kind.family, kind.what, failure);
            Utils.showToastLong(kind.failed());
        }
    }

    private static void start(Context app, Kind kind, List<Item> items, @Nullable Uri folder) {
        Batch batch = new Batch(kind, folder, folder == null ? null : SaveFolder.name(TextSettings.SAVE_FOLDER.savedValue()));
        synchronized (SAVES) {
            opening++;
        }
        boolean underWay = false;
        try {
            listen(app, kind);
            DownloadManager manager = manager(app);
            Set<String> inFolder = folder == null ? Collections.emptySet() : filesIn(app, kind, folder);
            Map<String, Boolean> earlier = earlier(manager, kind);
            for (Item item : items) {
                Boolean done = earlier.get(item.address);
                if (Boolean.FALSE.equals(done)) underWay = true;
                if (Boolean.FALSE.equals(done) || Boolean.TRUE.equals(done) && folder == null || inFolder.contains(item.name)) continue;
                hand(manager, batch, item);
            }
        } catch (Throwable failure) {
            HookStatus.threw(kind.family, kind.what, failure);
            synchronized (SAVES) {
                if (batch.asked == 0) batch.asked = 1;
            }
        }
        boolean nothingNew, noneTaken;
        synchronized (SAVES) {
            opening--;
            nothingNew = batch.asked == 0;
            noneTaken = !nothingNew && batch.waiting == 0 && batch.saved == 0;
        }
        if (nothingNew) {
            Utils.showToastShort(underWay ? L10n.t("Already saving") : L10n.t("Already saved"));
        } else if (noneTaken) {
            Utils.showToastLong(kind.failed());
        } else {
            HookStatus.counted(kind.family, kind.what + " started");
            Utils.showToastShort(kind.saving(batch.folderName));
            boolean over;
            synchronized (SAVES) {
                batch.open = false;
                over = batch.waiting == 0;
            }
            if (over) sayDone(batch);
        }
        stopWhenIdle(app);
    }

    /** Hands [item] to DownloadManager. One it refuses counts as failed and doesn't stop the rest. */
    private static void hand(DownloadManager manager, Batch batch, Item item) {
        synchronized (SAVES) {
            batch.asked++;
        }
        try {
            boolean alone = batch.kind == Kind.VIDEO && batch.folder == null;
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(item.address))
                    .setMimeType(item.mime)
                    .setTitle(item.name)
                    // A set of photos would leave a notification each, and a moved file's would open nothing.
                    .setNotificationVisibility(alone ? DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                            : DownloadManager.Request.VISIBILITY_VISIBLE)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, item.name);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && batch.folder == null) letTheGallerySee(request);
            synchronized (SAVES) {
                // Held across the hand-over, so a file that's in at once is known when Android says so.
                SAVES.put(manager.enqueue(request), new Save(batch, item));
                batch.waiting++;
            }
        } catch (Throwable failure) {
            HookStatus.threw(batch.kind.family, batch.kind.what, failure);
        }
    }

    /**
     * Android 8 and 9 leave a download out of the media scan unless asked, so the gallery wouldn't
     * show the file. Android 10 and newer scan Download on their own and ignore this.
     */
    @SuppressWarnings("deprecation")
    private static void letTheGallerySee(DownloadManager.Request request) {
        request.allowScanningByMediaScanner();
    }

    private static DownloadManager manager(Context app) {
        return (DownloadManager) app.getSystemService(Context.DOWNLOAD_SERVICE);
    }

    /** The files in the folder, none when it can't be listed: then a file is saved again rather than not at all. */
    private static Set<String> filesIn(Context app, Kind kind, Uri folder) {
        try {
            return SaveFolder.files(app, folder);
        } catch (Throwable failure) {
            HookStatus.threw(kind.family, kind.what + " folder", failure);
            return Collections.emptySet();
        }
    }

    /**
     * What Tumblr saved before, by address: true for a file that's still in Downloads, false for one
     * on its way. DownloadManager answers an app about its own downloads only.
     */
    private static Map<String, Boolean> earlier(DownloadManager manager, Kind kind) {
        Map<String, Boolean> earlier = new HashMap<>();
        try (Cursor rows = manager.query(new DownloadManager.Query().setFilterByStatus(DownloadManager.STATUS_SUCCESSFUL
                | DownloadManager.STATUS_RUNNING | DownloadManager.STATUS_PENDING | DownloadManager.STATUS_PAUSED))) {
            while (rows != null && rows.moveToNext()) {
                String address = rows.getString(rows.getColumnIndexOrThrow(DownloadManager.COLUMN_URI));
                long id = rows.getLong(rows.getColumnIndexOrThrow(DownloadManager.COLUMN_ID));
                synchronized (SAVES) {
                    if (LEAVING.contains(id)) continue;
                }
                if (rows.getInt(rows.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)) != DownloadManager.STATUS_SUCCESSFUL) {
                    earlier.put(address, false);
                } else if (!earlier.containsKey(address) && stillThere(manager, id)) {
                    earlier.put(address, true);
                }
            }
        } catch (Throwable failure) {
            HookStatus.threw(kind.family, kind.what + " history", failure);
        }
        return earlier;
    }

    private static boolean stillThere(DownloadManager manager, long id) {
        try (ParcelFileDescriptor file = manager.openDownloadedFile(id)) {
            return file != null;
        } catch (Exception gone) {
            return false;
        }
    }

    private static boolean canWrite(Context context) {
        return context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Android 8 and 9 without storage access: asks for it, and once Tumblr's screen is back from
     * Android's prompt, saves if it was allowed. No second tap, so no toast has to ask for one.
     */
    private static void askThenSave(Context context, Kind kind, List<Item> items) {
        Activity activity = activityOf(context);
        if (activity == null) throw new IllegalStateException("no screen to ask for storage from");
        Application app = activity.getApplication();
        // A second save before the prompt is answered replaces the first.
        if (asking != null) app.unregisterActivityLifecycleCallbacks(asking);
        asking = null;
        activity.requestPermissions(new String[] {Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST);
        // Armed only once the prompt is on its way, so a request that throws leaves nothing waiting
        // for some later, unrelated return to the screen. The prompt shows after this returns.
        asking = new AfterPrompt(activity, kind, items);
        app.registerActivityLifecycleCallbacks(asking);
    }

    /** Waits for the screen that asked to pause for Android's prompt and come back to it. */
    private static final class AfterPrompt implements Application.ActivityLifecycleCallbacks {
        private final WeakReference<Activity> asked;
        private final Kind kind;
        private final List<Item> items;
        private boolean left;

        AfterPrompt(Activity asked, Kind kind, List<Item> items) {
            this.asked = new WeakReference<>(asked);
            this.kind = kind;
            this.items = items;
        }

        @Override public void onActivityPaused(Activity activity) {
            if (activity == asked.get()) left = true;
        }

        @Override public void onActivityResumed(Activity activity) {
            if (activity != asked.get() || !left) return;
            try {
                done(activity.getApplication());
                if (canWrite(activity)) save(activity, kind, items);
                else Utils.showToastLong(kind.failed());
            } catch (Throwable failure) {
                HookStatus.threw(kind.family, kind.what + " after storage prompt", failure);
            }
        }

        @Override public void onActivityDestroyed(Activity activity) {
            if (activity == asked.get()) done(activity.getApplication());
        }

        private void done(Application app) {
            app.unregisterActivityLifecycleCallbacks(this);
            if (asking == this) asking = null;
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) {}
        @Override public void onActivityStarted(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
    }

    /**
     * [address]'s own file name, such as tumblr_abc123_720.mp4, with anything a file name can't hold
     * swapped for an underscore, or [fallback]. DownloadManager adds a number when a name is taken.
     */
    static String ownName(String address, String fallback) {
        String last = Uri.parse(address).getLastPathSegment();
        String name = last == null ? "" : last.replaceAll("[^A-Za-z0-9._-]", "_");
        if (name.length() > 100) name = name.substring(name.length() - 100);
        // After the trim, so a cut landing on a dot can't make a hidden file.
        name = name.replaceAll("^[._]+", "");
        return name.isEmpty() ? fallback : name;
    }

    /** Hears DownloadManager say a file is done. Without it the saves still run, and Android's own notification says so. */
    private static void listen(Context app, Kind kind) {
        try {
            synchronized (SAVES) {
                if (listening != null && listening.get() != null) return;
                IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    app.registerReceiver(FINISHED, filter, SENDER_PERMISSION, null, Context.RECEIVER_EXPORTED);
                } else {
                    app.registerReceiver(FINISHED, filter, SENDER_PERMISSION, null);
                }
                listening = new WeakReference<>(app);
            }
        } catch (Throwable failure) {
            HookStatus.threw(kind.family, kind.what + " listener", failure);
        }
    }

    private static final BroadcastReceiver FINISHED = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (intent == null || !DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(intent.getAction())) return;
            long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            Save save;
            synchronized (SAVES) {
                save = SAVES.remove(id);
            }
            if (save == null) return;
            Context app = context.getApplicationContext();
            // Copying a video into the folder takes a while. With no worker free the file stays in Downloads.
            if (save.batch.folder == null || !Utils.runOnBackgroundThread(() -> finish(app, id, save, true))) finish(app, id, save, false);
        }
    };

    private static void finish(Context app, long id, Save save, boolean move) {
        Batch batch = save.batch;
        boolean in = false, moved = false;
        try {
            in = succeeded(app, id);
            moved = in && move && moveToFolder(app, id, save);
        } catch (Throwable failure) {
            HookStatus.threw(batch.kind.family, batch.kind.what + " finished", failure);
        }
        boolean over;
        synchronized (SAVES) {
            batch.waiting--;
            if (in) batch.saved++;
            if (in && batch.folder != null && !moved) batch.strayed = true;
            over = !batch.open && batch.waiting == 0;
        }
        if (over) sayDone(batch);
        stopWhenIdle(app);
    }

    private static void sayDone(Batch batch) {
        int asked, saved;
        boolean strayed;
        synchronized (SAVES) {
            asked = batch.asked;
            saved = batch.saved;
            strayed = batch.strayed;
        }
        if (saved > 0) HookStatus.counted(batch.kind.family, batch.kind.what + " done");
        Utils.showToastLong(saved == 0 ? batch.kind.failed()
                : saved < asked ? L10n.f("Saved %1$d of %2$d photos", saved, asked)
                : batch.kind.saved(strayed ? null : batch.folderName));
    }

    /** Copies a finished file into the folder and lets it leave Downloads soon after. False leaves it there. */
    private static boolean moveToFolder(Context app, long id, Save save) {
        try {
            DownloadManager manager = manager(app);
            try (ParcelFileDescriptor.AutoCloseInputStream file =
                         new ParcelFileDescriptor.AutoCloseInputStream(manager.openDownloadedFile(id))) {
                SaveFolder.copyIn(app, save.batch.folder, save.item.name, save.item.mime, file);
            }
            synchronized (SAVES) {
                LEAVING.add(id);
            }
            leaveDownloadsSoon(manager, save.batch.kind, id);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(save.batch.kind.family, save.batch.kind.what + " to folder", failure);
            return false;
        }
    }

    /** See {@link #LEAVES_DOWNLOADS_AFTER_MS}. With no worker free by then it waits as long again. */
    private static void leaveDownloadsSoon(DownloadManager manager, Kind kind, long id) {
        Utils.runOnMainThreadDelayed(() -> {
            if (!Utils.runOnBackgroundThread(() -> leaveDownloads(manager, kind, id))) leaveDownloadsSoon(manager, kind, id);
        }, LEAVES_DOWNLOADS_AFTER_MS);
    }

    private static void leaveDownloads(DownloadManager manager, Kind kind, long id) {
        try {
            manager.remove(id);
        } catch (Throwable failure) {
            HookStatus.threw(kind.family, kind.what + " leaving Downloads", failure);
        } finally {
            synchronized (SAVES) {
                LEAVING.remove(id);
            }
        }
    }

    private static void stopWhenIdle(Context app) {
        synchronized (SAVES) {
            if (!SAVES.isEmpty() || opening > 0 || listening == null) return;
            listening = null;
        }
        try {
            app.unregisterReceiver(FINISHED);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SAVE_ALL_PHOTOS, "save listener", failure);
        }
    }

    private static boolean succeeded(Context app, long id) {
        try (Cursor row = manager(app).query(new DownloadManager.Query().setFilterById(id))) {
            return row != null && row.moveToFirst()
                    && row.getInt(row.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)) == DownloadManager.STATUS_SUCCESSFUL;
        }
    }

    /** Each Robolectric test runs in a fresh app, so the last one's listener and saves go with it. */
    static void forgetForTests() {
        synchronized (SAVES) {
            SAVES.clear();
            LEAVING.clear();
            opening = 0;
            listening = null;
        }
        asking = null;
    }

    private static Activity activityOf(Context context) {
        for (Context at = context; at != null; at = at instanceof ContextWrapper ? ((ContextWrapper) at).getBaseContext() : null) {
            if (at instanceof Activity) return (Activity) at;
        }
        return null;
    }
}
