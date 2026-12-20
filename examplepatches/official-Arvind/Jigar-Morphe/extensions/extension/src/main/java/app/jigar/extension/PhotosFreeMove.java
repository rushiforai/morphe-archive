/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Move to free storage: re-uploads charged photos and videos so they stop counting against Google storage.
 *
 * Per item, in order, never skipping a check:
 * 1. Copy the original: the file on this phone, or, when it is only in Google Photos, Google's exact original
 *    through Photos' own media provider (the same download Photos does when you share a backed-up photo).
 * 2. Tag the copy (PhotosDedupBreaker) so Google takes it as a new item, not the old charged one.
 * 3. Save it to Pictures/Jigar free copies, with the original's date taken.
 * 4. Wait for Photos to index it, then start Photos' own "Back up now" for it.
 * 5. Wait until Google lists the copy with quota_charged_bytes = 0, and still 0 two minutes later.
 * 6. Only then move the old charged copy to Trash (Google's copy only; the phone's file stays).
 * The first item runs alone; if its copy comes back charged, everything stops. Progress is kept in a file, so a
 * restart of Photos continues where it was.
 */
public final class PhotosFreeMove {
    private PhotosFreeMove() {
    }

    public static final String FOLDER = "Pictures/Jigar free copies";
    /** On (default): a photo that was on the phone stays on it, as the free copy, in its old folder under its old name. */
    public static final String KEEP = "photos_free_keep";
    private static final long INDEX_WAIT = 3 * 60_000L, SETTLE = 60_000L, UPLOAD_WAIT = 6 * 3600_000L, POLL = 5_000L;

    public static final int QUEUED = 0, COPIED = 1, INDEXED = 2, UPLOADING = 3, FREE = 4, DONE = 5, FAILED = 6;
    /** Items in flight at once: bounds the copies on the phone; one Back up now and one Trash call per batch. */
    static final int BATCH = 50;
    /** Always keep at least 1.5 GB free on internal storage so downloads never choke the phone. */
    static final long MIN_FREE_RESERVE = 1536L * 1024L * 1024L;

    /** Available bytes on internal storage (/data), or -1 if unreadable. */
    public static long availableStorageBytes() {
        try {
            android.os.StatFs stat = new android.os.StatFs(android.os.Environment.getDataDirectory().getPath());
            return stat.getAvailableBytes();
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    /** Bytes of scratch + MediaStore headroom needed to safely stage and publish one item. */
    static long requiredBytes(Job j) {
        long size = Math.max(j.bytes, j.chargedBytes);
        if (size <= 0L) size = 25L * 1024L * 1024L;
        // Stage copy + MediaStore copy + 64 MB buffer
        return (size * 2L) + (64L * 1024L * 1024L);
    }

    private static final String[] STEP = {"Waiting", "Copied", "Indexed by Photos", "Uploading", "Free copy confirmed",
            "Done", "Stopped"};

    public static String step(int state) {
        return STEP[Math.max(0, Math.min(STEP.length - 1, state))];
    }

    /** The label for a job: a done move whose old phone file still waits says so. */
    public static String step(Job j) {
        return j.state == DONE && j.local == 1 ? "Old phone file next" : step(j.state);
    }

    /** Any item still has work. */
    public static boolean hasWork(Context context) {
        synchronized (LOCK) {
            for (Job j : load(context)) if (open(j)) return true;
        }
        return false;
    }

    /** Still has work: moving, or its old phone file still has to go. */
    public static boolean open(Job j) {
        return j.state < DONE || (j.state == DONE && j.local == 1);
    }

    public static final class Job {
        public int account;
        public String dedupKey;
        public String name;
        public String sourceUri;
        /** True when the original was only in Google Photos: the copy is removed from the phone once moved. */
        public boolean fromCloud;
        /** The original file on this phone, its folder (relative path) and name. */
        public String origUri, origPath, origName;
        /** 0 nothing to do, 1 old phone file waits to go to Trash, 2 finished. */
        public int local;
        public long bytes;
        public long chargedBytes;
        public long takenAt;
        public boolean video;
        public String mime;
        public String copyUri;
        public String copyKey;
        public long since;
        public int state;
        public String note = "";
        /** This pass: free copy re-checked, old Google copy goes to Trash in the batch call. */
        transient boolean readyToTrash;
        /** Live bytes downloaded/copied so far for notification progress. */
        public transient volatile long copiedBytes;

        JSONObject json() throws Exception {
            return new JSONObject().put("account", account).put("dedupKey", dedupKey).put("name", name)
                    .put("sourceUri", sourceUri).put("fromCloud", fromCloud)
                    .put("origUri", origUri).put("origPath", origPath).put("origName", origName).put("local", local).put("bytes", bytes).put("chargedBytes", chargedBytes)
                    .put("takenAt", takenAt).put("video", video).put("mime", mime).put("copyUri", copyUri)
                    .put("copyKey", copyKey).put("since", since).put("state", state).put("note", note);
        }

        static Job of(JSONObject o) {
            Job j = new Job();
            j.account = o.optInt("account");
            j.dedupKey = o.optString("dedupKey");
            j.name = o.optString("name");
            j.sourceUri = o.optString("sourceUri", null);
            j.fromCloud = o.optBoolean("fromCloud");
            j.origUri = o.optString("origUri", null);
            j.origPath = o.optString("origPath", null);
            j.origName = o.optString("origName", null);
            j.local = o.optInt("local");
            j.bytes = o.optLong("bytes");
            j.chargedBytes = o.optLong("chargedBytes");
            j.takenAt = o.optLong("takenAt");
            j.video = o.optBoolean("video");
            j.mime = o.optString("mime", null);
            j.copyUri = o.optString("copyUri", null);
            j.copyKey = o.optString("copyKey", null);
            j.since = o.optLong("since");
            j.state = o.optInt("state");
            j.note = o.optString("note");
            return j;
        }
    }

    private static final Object LOCK = new Object();
    private static List<Job> jobs;
    private static Thread worker;
    private static volatile boolean stop;
    /** Set when a re-uploaded copy came back charged: nothing more runs until the user starts again. */
    private static volatile String halted = "";

    private static File store(Context context) {
        File dir = new File(context.getFilesDir(), "jigar");
        dir.mkdirs();
        return new File(dir, "photos_free_moves.json");
    }

    private static List<Job> load(Context context) {
        if (jobs != null) return jobs;
        List<Job> out = new ArrayList<>();
        try {
            File f = store(context);
            if (f.exists()) {
                byte[] data = new byte[(int) f.length()];
                try (InputStream in = new FileInputStream(f)) {
                    int read = 0;
                    while (read < data.length) {
                        int n = in.read(data, read, data.length - read);
                        if (n < 0) break;
                        read += n;
                    }
                }
                JSONObject root = new JSONObject(new String(data, "UTF-8"));
                halted = root.optString("halted");
                JSONArray list = root.optJSONArray("jobs");
                for (int i = 0; list != null && i < list.length(); i++) out.add(Job.of(list.getJSONObject(i)));
            }
        } catch (Throwable error) {
            JigarLog.note("photos free move: could not read progress: " + error);
        }
        jobs = out;
        return jobs;
    }

    private static void save(Context context) {
        try {
            JSONArray list = new JSONArray();
            for (Job j : jobs) list.put(j.json());
            File f = store(context), tmp = new File(f.getPath() + ".tmp");
            try (OutputStream out = new FileOutputStream(tmp)) {
                out.write(new JSONObject().put("halted", halted).put("jobs", list).toString().getBytes("UTF-8"));
            }
            if (!tmp.renameTo(f)) {
                f.delete();
                tmp.renameTo(f);
            }
        } catch (Throwable error) {
            JigarLog.note("photos free move: could not save progress: " + error);
        }
    }

    /** A copy of the current list, for the page. */
    public static List<Job> snapshot(Context context) {
        synchronized (LOCK) {
            return new ArrayList<>(load(context));
        }
    }

    public static String halted(Context context) {
        synchronized (LOCK) {
            load(context);
            return halted;
        }
    }

    public static boolean running() {
        Thread t = worker;
        return t != null && t.isAlive();
    }

    /** Why Move to free cannot run here, or null when it can. */
    public static String unavailable(Context context) {
        if (!MenuInfo.on(context, "app.jigar.menu.pixelspoof")) return "Needs the Unlimited backup (Pixel XL) patch";
        if (!JigarSwitches.get(context, PhotosDevice.KEY)) return "Turn on Unlimited backup (Pixel XL) first";
        if (!PhotosDevice.uploadsFree()) return "Restart Photos once: Unlimited backup was switched on after it started";
        if (!PhotosInternals.canUpload() || !PhotosInternals.canTrash()) {
            return "Not available in this Photos version (Photos' backup or trash task was not found while patching)";
        }
        return null;
    }

    /** Adds charged items whose original is on this phone, then starts. Returns how many were added. */
    public static int add(Context context, List<PhotosLibrary.Item> items) {
        int added = 0;
        synchronized (LOCK) {
            load(context);
            halted = "";
            for (PhotosLibrary.Item item : items) {
                Uri source = item.uri != null ? item.uri : item.cloudUri(context, "REQUIRE_ORIGINAL_BYTES");
                if (item.dedupKey == null || source == null) continue;
                boolean known = false;
                for (Job j : jobs) if (j.dedupKey.equals(item.dedupKey) && j.state != FAILED) known = true;
                if (known) continue;
                Job j = new Job();
                j.account = item.account;
                j.dedupKey = item.dedupKey;
                j.name = item.name;
                j.sourceUri = source.toString();
                j.fromCloud = item.uri == null;
                j.origUri = item.uri == null ? null : item.uri.toString();
                j.mime = item.mime == null || item.mime.isEmpty() ? null : item.mime;
                j.bytes = item.localBytes;
                j.chargedBytes = item.bytes;
                j.takenAt = item.time;
                j.video = item.video;
                j.state = QUEUED;
                jobs.add(j);
                added++;
            }
            save(context);
        }
        start(context);
        PhotosFreeMoveService.start(context);
        return added;
    }

    /** Clears finished and stopped rows. */
    public static void clearFinished(Context context) {
        synchronized (LOCK) {
            load(context);
            List<Job> keep = new ArrayList<>();
            for (Job j : jobs) if (j.state != DONE && j.state != FAILED) keep.add(j);
            jobs = keep;
            save(context);
        }
    }

    /**
     * Stopped items go again: one whose free copy is already up only retries the old copy's Trash step; any other
     * starts over. Returns how many.
     */
    public static int retryStopped(Context context) {
        int n = 0;
        synchronized (LOCK) {
            load(context);
            halted = "";
            for (Job j : jobs) {
                if (j.state != FAILED) continue;
                long[] copy = j.copyKey == null ? null : cloudCopy(context, j.account, j.copyKey);
                if (copy != null && copy[0] == 0) {
                    j.state = FREE;
                    j.since = System.currentTimeMillis() - SETTLE;
                } else {
                    j.state = QUEUED;
                    j.copyUri = null;
                    j.copyKey = null;
                }
                j.note = "";
                n++;
            }
            save(context);
        }
        start(context);
        PhotosFreeMoveService.start(context);
        return n;
    }

    public static void stop() {
        stop = true;
        Context app = JigarLog.application();
        if (app != null) PhotosFreeMoveService.clearNotification(app);
    }

    /** Stops the worker and clears all unfinished queued/in-flight jobs, removing any unuploaded temp copies. */
    public static void cancelAll(Context context) {
        stop = true;
        Context app = context.getApplicationContext();
        synchronized (LOCK) {
            load(app);
            halted = "";
            List<Job> keep = new ArrayList<>();
            for (Job j : jobs) {
                if (j.state == DONE) {
                    keep.add(j);
                } else {
                    if (j.copyUri != null && j.state < FREE) {
                        deleteCopy(app, j);
                    }
                }
            }
            jobs = keep;
            save(app);
        }
        PhotosFreeMoveService.cancel(app);
        PhotosFreeMoveService.clearNotification(app);
    }

    public static void start(Context context) {
        if (!relocated && !running()) {
            relocated = true;
            try {
                relocateEarlier(context.getApplicationContext());
            } catch (Throwable ignored) {
            }
        }
        Context app = context.getApplicationContext();
        synchronized (LOCK) {
            if (running()) return;
            load(app);
            if (!halted.isEmpty()) return;
            boolean work = false;
            for (Job j : jobs) if (open(j)) work = true;
            if (!work) return;
            stop = false;
            PhotosFreeMoveService.ensureStopReceiver(app);
            worker = new Thread(() -> loop(app), "jigar-photos-free-move");
            worker.start();
        }
    }

    // ---- worker -----------------------------------------------------------------------------------------------

    private static void loop(Context context) {
        try {
            while (!stop) {
                String why = unavailable(context);
                if (why != null) {
                    halt(context, why);
                    return;
                }
                List<Job> open = new ArrayList<>();
                boolean provenFree;
                synchronized (LOCK) {
                    provenFree = false;
                    for (Job j : jobs) {
                        if (j.state >= FREE && j.state != FAILED) provenFree = true;
                        if (j.state < DONE) open.add(j);
                    }
                }
                boolean phoneFiles = finishPhoneFiles(context);
                if (open.isEmpty()) {
                    PhotosFreeMoveService.updateNotification(context, phoneFiles);
                    if (!phoneFiles) return;
                    sleep(30_000L);
                    continue;
                }
                // Storage-aware dynamic queue: always keep MIN_FREE_RESERVE free on the phone.
                // Until one copy is confirmed free, only 1 item that fits in available storage moves;
                // then pull as many queued items as safely fit in the remaining storage budget (up to BATCH).
                List<Job> active = new ArrayList<>();
                for (Job j : open) if (j.state > QUEUED) active.add(j);

                long avail = availableStorageBytes();
                long budget = avail < 0 ? Long.MAX_VALUE : Math.max(0L, avail - MIN_FREE_RESERVE);
                int maxActive = provenFree ? BATCH : 1;

                if (active.size() < maxActive) {
                    for (Job j : open) {
                        if (active.size() >= maxActive) break;
                        if (j.state != QUEUED) continue;
                        long need = requiredBytes(j);
                        if (avail < 0 || need <= budget) {
                            active.add(j);
                            if (avail >= 0) budget -= need;
                        }
                    }
                }

                // If nothing is in flight and no remaining queued item fits in available storage, fail oversized ones cleanly.
                if (active.isEmpty() && avail >= 0) {
                    for (Job j : open) {
                        if (j.state == QUEUED) {
                            fail(j, "Needs " + PhotosLibrary.size(requiredBytes(j)) + " free (only "
                                    + PhotosLibrary.size(Math.max(0L, avail - MIN_FREE_RESERVE)) + " usable above 1.5 GB reserve)");
                        }
                    }
                    synchronized (LOCK) {
                        save(context);
                    }
                    PhotosFreeMoveService.updateNotification(context, false);
                    return;
                }

                PhotosFreeMoveService.updateNotification(context, true);

                boolean waiting = false;
                for (Job j : active) {
                    if (stop) {
                        PhotosFreeMoveService.clearNotification(context);
                        return;
                    }
                    j.readyToTrash = false;
                    if (!advance(context, j)) waiting = true;
                    PhotosFreeMoveService.updateNotification(context, true);
                    if (!halted.isEmpty()) {
                        synchronized (LOCK) {
                            save(context);
                        }
                        PhotosFreeMoveService.updateNotification(context, false);
                        return;
                    }
                }
                if (uploadBatch(context, active)) waiting = true;
                trashBatch(context, active);
                synchronized (LOCK) {
                    save(context);
                }
                PhotosFreeMoveService.updateNotification(context, true);
                if (waiting) sleep(POLL);
            }
        } catch (Throwable error) {
            JigarLog.error(context, "photos free move", error);
        }
    }

    private static void halt(Context context, String why) {
        synchronized (LOCK) {
            halted = why;
            save(context);
        }
        JigarLog.note("photos free move: halted: " + why);
    }

    private static void fail(Job j, String why) {
        j.state = FAILED;
        j.note = why;
        JigarLog.note("photos free move: " + j.name + ": " + why);
    }

    /** One step for one item. Returns false while it is waiting on Photos or Google. */
    private static boolean advance(Context context, Job j) {
        long now = System.currentTimeMillis();
        try {
            switch (j.state) {
                case QUEUED:
                    copy(context, j);
                    j.state = COPIED;
                    j.since = now;
                    j.note = "";
                    return true;
                case COPIED: {
                    String key = indexedKey(context, j);
                    if (key == null) {
                        if (now - j.since > INDEX_WAIT) fail(j, "Photos did not pick up the copy in " + FOLDER);
                        return false;
                    }
                    if (key.equals(j.dedupKey)) {
                        fail(j, "The copy matched the original; this file type cannot be re-uploaded as new");
                        return true;
                    }
                    j.copyKey = key;
                    j.state = INDEXED;
                    j.since = now;
                    return true;
                }
                case INDEXED:
                    return false; // uploadBatch starts Photos' Back up now for the whole batch
                case UPLOADING: {
                    if (j.copyKey == null || j.copyKey.startsWith("fake:")) {
                        String realKey = indexedKey(context, j);
                        if (realKey != null) {
                            j.copyKey = realKey;
                            PhotosInternals.backUpNow(context, j.account, Collections.singletonList(realKey));
                        } else {
                            if (now - j.since > UPLOAD_WAIT) fail(j, "Not uploaded after 6 hours; check Photos' backup");
                            return false;
                        }
                    }
                    long[] cloud = cloudCopy(context, j.account, j.copyKey);
                    if (cloud == null) {
                        String freshKey = indexedKey(context, j);
                        if (freshKey != null && !freshKey.equals(j.copyKey)) {
                            j.copyKey = freshKey;
                            cloud = cloudCopy(context, j.account, j.copyKey);
                            if (cloud == null) {
                                PhotosInternals.backUpNow(context, j.account, Collections.singletonList(freshKey));
                            }
                        }
                    }
                    if (cloud == null) {
                        if (now - j.since > UPLOAD_WAIT) fail(j, "Not uploaded after 6 hours; check Photos' backup");
                        return false;
                    }
                    if (cloud[0] > 0) {
                        fail(j, "Google charged the new copy too (" + PhotosLibrary.size(cloud[0]) + ")");
                        halt(context, "Stopped: the re-uploaded copy of " + j.name + " still counts against your storage, "
                                + "so nothing more was moved and the old copy was kept. Check Unlimited backup (Pixel XL).");
                        return true;
                    }
                    j.state = FREE;
                    j.since = now;
                    return true;
                }
                case FREE: {
                    // Give Photos' sync time to fill in Google's verdict, then check the copy once more.
                    if (now - j.since < SETTLE) return false;
                    long[] copy = cloudCopy(context, j.account, j.copyKey);
                    if (copy == null || copy[0] > 0) {
                        fail(j, copy == null ? "The new copy is no longer in your library" : "Google charged the new copy too ("
                                + PhotosLibrary.size(copy[0]) + ")");
                        if (copy != null) halt(context, "Stopped: the re-uploaded copy of " + j.name + " counts against your "
                                + "storage, so nothing more was moved and the old copy was kept.");
                        return true;
                    }
                    long[] old = cloudCopy(context, j.account, j.dedupKey);
                    if (old == null) {
                        finishTrashed(context, j, "The old copy was already gone");
                        return true;
                    }
                    j.readyToTrash = true;
                    return false; // trashBatch moves the old Google copies to Trash together
                }
                default:
                    return true;
            }
        } catch (Throwable error) {
            fail(j, PhotosInternals.root(error));
            return true;
        }
    }

    /** One Back up now per account for every item of the batch that Photos has indexed. Returns true if waiting. */
    private static boolean uploadBatch(Context context, List<Job> active) {
        java.util.Map<Integer, List<Job>> byAccount = new java.util.HashMap<>();
        for (Job j : active) {
            if (j.state != INDEXED) continue;
            List<Job> list = byAccount.get(j.account);
            if (list == null) byAccount.put(j.account, list = new ArrayList<>());
            list.add(j);
        }
        long now = System.currentTimeMillis();
        boolean waiting = false;
        for (java.util.Map.Entry<Integer, List<Job>> e : byAccount.entrySet()) {
            List<String> keys = new ArrayList<>();
            for (Job j : e.getValue()) keys.add(j.copyKey);
            int n = PhotosInternals.backUpNow(context, e.getKey(), keys);
            for (Job j : e.getValue()) {
                if (n >= 1) {
                    j.state = UPLOADING;
                    j.since = now;
                } else {
                    waiting = true;
                    if (now - j.since > INDEX_WAIT) fail(j, PhotosInternals.lastError);
                }
            }
            JigarLog.debug("photos free move: back up now for " + keys.size() + " -> " + n);
        }
        return waiting;
    }

    /** One Move to trash per account for every item whose free copy passed both checks. */
    private static void trashBatch(Context context, List<Job> active) {
        java.util.Map<Integer, List<Job>> byAccount = new java.util.HashMap<>();
        for (Job j : active) {
            if (!j.readyToTrash) continue;
            List<Job> list = byAccount.get(j.account);
            if (list == null) byAccount.put(j.account, list = new ArrayList<>());
            list.add(j);
        }
        long now = System.currentTimeMillis();
        for (java.util.Map.Entry<Integer, List<Job>> e : byAccount.entrySet()) {
            List<String> keys = new ArrayList<>();
            for (Job j : e.getValue()) keys.add(j.dedupKey);
            boolean ok = PhotosInternals.trashCloudCopy(context, e.getKey(), keys);
            JigarLog.debug("photos free move: trash " + keys.size() + " old copies -> " + ok);
            for (Job j : e.getValue()) {
                j.readyToTrash = false;
                if (ok) {
                    finishTrashed(context, j, "Old copy in Trash: empty Trash to get " + PhotosLibrary.size(j.chargedBytes) + " back");
                } else if (now - j.since > SETTLE + INDEX_WAIT) {
                    fail(j, "Free copy is up, but the old copy could not be trashed: " + PhotosInternals.lastError
                            + ". Delete the old one in Photos yourself.");
                }
            }
        }
    }

    private static void finishTrashed(Context context, Job j, String note) {
        j.state = DONE;
        j.note = note;
        if (j.fromCloud) {
            // Not on the phone before: its free copy is backed up, so the download leaves the phone again.
            deleteCopy(context, j);
            j.local = 2;
        } else {
            // The old phone file goes to Android's Trash next (a Jigar page asks Android once for all).
            j.local = 1;
        }
    }

    // ---- the old phone file ----------------------------------------------------------------------------------

    /**
     * The worker's part for old phone files: one that is now in Android's Trash (or gone) finishes its job. Asking
     * Android to trash them is a screen's job - Android's documented way is Activity.startIntentSenderForResult with
     * MediaStore.createTrashRequest - so the Jigar pages do that while they are open.
     * Returns true while some old file still waits.
     */
    private static boolean finishPhoneFiles(Context context) {
        int finished = oldPhoneFilesTrashed(context);
        if (finished > 0) JigarLog.debug("photos free move: " + finished + " old phone files trashed, copies placed");
        synchronized (LOCK) {
            for (Job j : load(context)) if (j.local == 1) return true;
        }
        return false;
    }

    /** Old phone files of finished moves that still wait for Android's Trash. */
    public static List<Uri> oldPhoneFiles(Context context) {
        List<Uri> out = new ArrayList<>();
        synchronized (LOCK) {
            for (Job j : load(context)) {
                if (j.local == 1 && j.origUri != null && present(context, Uri.parse(j.origUri))) out.add(Uri.parse(j.origUri));
            }
        }
        return out;
    }

    /**
     * After Android's Trash request: every old file that is gone (or trashed) is finished - the free copy then takes
     * its folder and name, or leaves the phone when "Keep a copy on the phone" is off.
     */
    public static int oldPhoneFilesTrashed(Context context) {
        int done = 0;
        boolean keep = JigarSwitches.get(context, KEEP);
        synchronized (LOCK) {
            for (Job j : load(context)) {
                if (j.local != 1 || j.origUri == null || present(context, Uri.parse(j.origUri))) continue;
                if (keep) placeCopy(context, j);
                else deleteCopy(context, j);
                j.local = 2;
                done++;
            }
            save(context);
        }
        return done;
    }

    /** Still a visible file (not deleted, not in Android's Trash). */
    private static boolean present(Context context, Uri uri) {
        // Android still returns a trashed file when asked by its own URI, so the trash flag decides.
        try (Cursor c = context.getContentResolver().query(uri, new String[]{MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.IS_TRASHED}, null, null, null)) {
            return c != null && c.moveToFirst() && c.getInt(1) == 0;
        } catch (Throwable error) {
            // Unknown is treated as still there: the free copy never takes the old file's place on a guess.
            JigarLog.note("photos free move: could not check the old file: " + error);
            return true;
        }
    }

    /** The free copy moves into the original's folder under the original's name. */
    /**
     * Where the free copy goes: the original's folder when Android allows media there, otherwise the same folder
     * names under Pictures/ (photos) or Movies/ (videos). Android's MediaProvider keeps images under DCIM/ or
     * Pictures/ and videos under DCIM/, Movies/ or Pictures/ ("Primary directory Download not allowed"), so
     * Download/Quick Share/ becomes Pictures/Quick Share/ and a file straight in Download/ goes to Pictures/Download/.
     */
    static String target(String origPath, boolean video) {
        String path = origPath.endsWith("/") ? origPath : origPath + "/";
        String[] parts = path.split("/", 2);
        String top = parts[0];
        if (top.equals("DCIM") || top.equals("Pictures") || (video && top.equals("Movies"))) return path;
        String rest = parts.length > 1 ? parts[1] : "";
        return (video ? "Movies/" : "Pictures/") + (rest.isEmpty() ? top + "/" : rest);
    }

    private static void placeCopy(Context context, Job j) {
        if (j.copyUri == null || j.origPath == null) return;
        String where = target(j.origPath, j.video);
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, where);
            if (j.origName != null) values.put(MediaStore.MediaColumns.DISPLAY_NAME, j.origName);
            context.getContentResolver().update(Uri.parse(j.copyUri), values, null, null);
            j.note = j.note + " \u00b7 now in " + where.replaceAll("/$", "");
        } catch (Throwable error) {
            j.note = j.note + " \u00b7 copy stays in " + FOLDER;
            JigarLog.note("photos free move: could not move the copy back: " + error);
        }
    }

    /** Copies earlier builds left in Jigar's folder (originals in Download/ and the like) move to their mirror folder. */
    private static boolean relocated;

    private static void relocateEarlier(Context context) {
        boolean changed = false;
        synchronized (LOCK) {
            for (Job j : load(context)) {
                if (j.state != DONE || j.local != 2 || j.fromCloud || j.origPath == null || j.copyUri == null) continue;
                int at = j.note.indexOf(" \u00b7 copy is in " + FOLDER);
                if (at < 0) continue;
                j.note = j.note.substring(0, at);
                placeCopy(context, j);
                changed = true;
            }
            if (changed) save(context);
        }
    }

    private static void deleteCopy(Context context, Job j) {
        if (j.copyUri == null) return;
        try {
            context.getContentResolver().delete(Uri.parse(j.copyUri), null, null);
        } catch (Throwable error) {
            JigarLog.note("photos free move: could not remove the phone copy: " + error);
        }
    }

    // ---- steps ------------------------------------------------------------------------------------------------

    private static void copy(Context context, Job j) throws Exception {
        ContentResolver resolver = context.getContentResolver();
        Uri source = Uri.parse(j.sourceUri);
        if (!j.fromCloud && j.origPath == null) {
            try (Cursor c = resolver.query(source, new String[]{MediaStore.MediaColumns.RELATIVE_PATH,
                    MediaStore.MediaColumns.DISPLAY_NAME}, null, null, null)) {
                if (c != null && c.moveToFirst()) {
                    j.origPath = c.getString(0);
                    j.origName = c.getString(1);
                }
            } catch (Throwable ignored) {
            }
        }
        if (j.mime == null && !j.fromCloud) j.mime = resolver.getType(source);
        if (j.mime == null) j.mime = j.video ? "video/mp4" : "image/jpeg";
        File stage = new File(context.getCacheDir(), "jigar-free-" + Math.abs(j.dedupKey.hashCode()));
        try {
            long copied = 0;
            j.copiedBytes = 0;
            long lastNotif = 0L;
            try (InputStream in = resolver.openInputStream(source); OutputStream out = new FileOutputStream(stage)) {
                if (in == null) throw new IOException(j.fromCloud ? "Photos could not download the original from Google"
                        : "The original could not be opened");
                byte[] buffer = new byte[1 << 18];
                int n;
                while ((n = in.read(buffer)) > 0) {
                    out.write(buffer, 0, n);
                    copied += n;
                    j.copiedBytes = copied;
                    long t = System.currentTimeMillis();
                    if (t - lastNotif >= 1_000L) {
                        lastNotif = t;
                        PhotosFreeMoveService.updateNotification(context, true);
                    }
                    if (stop) throw new IOException("Stopped");
                }
            }
            if (copied == 0) throw new IOException("The original is empty");
            if (j.bytes <= 0) j.bytes = copied;
            if (!PhotosDedupBreaker.tag(stage, "jigar-free:" + j.dedupKey)) {
                throw new IOException("This file type cannot be tagged, so Google would match the old copy");
            }
            j.copyUri = publish(context, stage, j);
        } finally {
            stage.delete();
        }
    }

    private static String publish(Context context, File stage, Job j) throws Exception {
        ContentValues values = new ContentValues();
        String name = j.name == null || j.name.isEmpty() ? (j.video ? "video.mp4" : "photo.jpg") : j.name;
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, j.mime);
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, FOLDER);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        if (j.takenAt > 0) values.put(MediaStore.MediaColumns.DATE_TAKEN, j.takenAt);
        Uri collection = j.mime.startsWith("video/") ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        ContentResolver resolver = context.getContentResolver();
        Uri uri = resolver.insert(collection, values);
        if (uri == null) throw new IOException("Android refused to create the copy in " + FOLDER);
        try {
            try (OutputStream out = resolver.openOutputStream(uri); InputStream in = new FileInputStream(stage)) {
                if (out == null) throw new IOException("Could not write the copy");
                byte[] buffer = new byte[1 << 18];
                int n;
                while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            }
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
            return uri.toString();
        } catch (Exception e) {
            resolver.delete(uri, null, null);
            throw e;
        }
    }

    private static SQLiteDatabase open(Context context, int account) {
        File file = context.getDatabasePath("gphotos" + account + ".db");
        return SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING);
    }

    /** The copy's dedup key once Photos has indexed it (local_media and media rows both present). */
    private static String indexedKey(Context context, Job j) {
        if (j.copyUri == null) return null;
        Uri uri = Uri.parse(j.copyUri);
        String id = uri.getLastPathSegment();
        String kind = j.mime != null && j.mime.startsWith("video/") ? "video" : "images";
        try (SQLiteDatabase db = open(context, j.account);
             Cursor c = db.rawQuery("SELECT l.dedup_key FROM local_media l JOIN media m ON m.dedup_key = l.dedup_key "
                             + "WHERE l.content_uri = ? OR l.content_uri LIKE ? LIMIT 1",
                     new String[]{j.copyUri, "content://media/%/" + kind + "/media/" + id})) {
            String k = c.moveToFirst() ? c.getString(0) : null;
            return (k == null || k.isEmpty() || k.startsWith("fake:")) ? null : k;
        } catch (Throwable error) {
            return null;
        }
    }

    /** {quota_charged_bytes} of Google's copy of this item, or null when Google has none (or it is in Trash). */
    static long[] cloudCopy(Context context, int account, String dedupKey) {
        try (SQLiteDatabase db = open(context, account)) {
            boolean trash = PhotosLibraryColumns.has(db, "remote_media", "trash_timestamp");
            try (Cursor c = db.rawQuery("SELECT COUNT(*), MAX(COALESCE(quota_charged_bytes, 0)) FROM remote_media WHERE dedup_key = ?"
                    + (trash ? " AND (trash_timestamp IS NULL OR trash_timestamp = 0)" : ""), new String[]{dedupKey})) {
                return c.moveToFirst() && c.getInt(0) > 0 ? new long[]{c.getLong(1)} : null;
            }
        } catch (Throwable error) {
            return null;
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
        }
    }

    /** One line per item, for Copy/Save report. */
    public static String report(Context context) {
        StringBuilder out = new StringBuilder("Move to free storage\n");
        String h = halted(context);
        if (!h.isEmpty()) out.append(h).append('\n');
        for (Job j : snapshot(context)) {
            out.append(String.format(Locale.ROOT, "%s \u00b7 %s \u00b7 %s%s%n", j.name, PhotosLibrary.size(j.chargedBytes),
                    step(j), j.note.isEmpty() ? "" : " \u00b7 " + j.note));
        }
        return out.toString().trim();
    }

    /** Small helper shared with the reader: does a table have a column. */
    static final class PhotosLibraryColumns {
        static boolean has(SQLiteDatabase db, String table, String column) {
            try (Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
                int name = c.getColumnIndex("name");
                while (c.moveToNext()) if (column.equals(c.getString(name))) return true;
            } catch (Throwable ignored) {
            }
            return false;
        }
    }
}
