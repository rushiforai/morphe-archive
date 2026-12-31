/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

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
 * 3. Save it to Pictures/Loki free copies, with the original's date taken.
 * 4. Wait for Photos to index it, then start Photos' own "Back up now" for it.
 *    Photos' own upload record says what happens next (PhotosUpload): lost requests are made again, failed ones once
 *    more, and an item that waits never holds up the others.
 * 5. Wait until Google lists the copy with quota_charged_bytes = 0, and still 0 two minutes later.
 * 6. Only then move the old charged copy to Trash (Google's copy only; the phone's file stays).
 * The first item runs alone; if its copy comes back charged, everything stops. Progress is kept in a file, so a
 * restart of Photos continues where it was.
 */
public final class PhotosFreeMove {
    private PhotosFreeMove() {
    }

    public static final String FOLDER = "Pictures/Loki free copies";
    /** On (default): a photo that was on the phone stays on it, as the free copy, in its old folder under its old name. */
    public static final String KEEP = "photos_free_keep";
    private static final long INDEX_WAIT = 3 * 60_000L, SETTLE = 2 * 60_000L, POLL = 5_000L;
    /** Photos names a large file "fake:..." until it has read all of it; that name never reaches Google. */
    private static final long READ_WAIT = 30 * 60_000L;
    /** An upload this old no longer takes a place in the batch; it is still followed. */
    private static final long SLOW = 10 * 60_000L;
    private static final long REFRESH = 60_000L, LIST_WAIT = 2 * 3600_000L;
    private static final int MAX_FAILURES = 2;

    public static final int QUEUED = 0, COPIED = 1, INDEXED = 2, UPLOADING = 3, FREE = 4, DONE = 5, FAILED = 6;
    /** Items in flight at once: bounds the copies on the phone; one Back up now and one Trash call per batch. */
    static final int BATCH = 50;
    /** Copies on the phone at most, slow ones included. */
    static final int MAX_COPIES = 3 * BATCH;

    private static final String[] STEP = {"Waiting", "Copied", "Indexed by Photos", "Uploading", "Free copy confirmed",
            "Done", "Stopped"};

    public static String step(int state) {
        return STEP[Math.max(0, Math.min(STEP.length - 1, state))];
    }

    /** The label for a job: a done move whose old phone file still waits says so. */
    public static String step(Job j) {
        if (j.state == DONE && j.local == 1) return "Old phone file next";
        return j.state == UPLOADING && j.uploaded > 0 ? "Uploaded, confirming" : step(j.state);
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
        /** The old copy was archived: the new one is, once its file has left the phone. */
        public boolean archive;
        /** When Photos' record first said the copy is uploaded, 0 before. */
        public long uploaded;
        /** Times Photos gave up on the copy. */
        public int failures;
        /** When Loki last asked Photos to upload it, and how often; not kept, so a restart asks again at once. */
        transient long askedAt;
        transient int asks;
        /** This pass: free copy re-checked, old Google copy goes to Trash in the batch call. */
        transient boolean readyToTrash;

        JSONObject json() throws Exception {
            return new JSONObject().put("account", account).put("dedupKey", dedupKey).put("name", name)
                    .put("sourceUri", sourceUri).put("fromCloud", fromCloud)
                    .put("origUri", origUri).put("origPath", origPath).put("origName", origName).put("local", local).put("bytes", bytes).put("chargedBytes", chargedBytes)
                    .put("takenAt", takenAt).put("video", video).put("mime", mime).put("copyUri", copyUri)
                    .put("copyKey", copyKey).put("since", since).put("state", state).put("note", note)
                    .put("uploaded", uploaded).put("failures", failures)
                    .put("archive", archive);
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
            j.uploaded = o.optLong("uploaded");
            j.archive = o.optBoolean("archive");
            j.failures = o.optInt("failures");
            return j;
        }
    }

    private static final Object LOCK = new Object();
    private static List<Job> jobs;
    private static Thread worker;
    private static volatile boolean stop;
    /** Set when a re-uploaded copy came back charged: nothing more runs until the user starts again. */
    private static volatile String halted = "";
    /** One copy was confirmed free. Kept in the file: clearing finished rows must not bring back one at a time. */
    private static boolean proven;
    private static long refreshedAt;

    private static File store(Context context) {
        File dir = new File(context.getFilesDir(), "loki");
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
                proven = root.optBoolean("proven");
                JSONArray list = root.optJSONArray("jobs");
                for (int i = 0; list != null && i < list.length(); i++) out.add(Job.of(list.getJSONObject(i)));
                // Files from before v3.12.1 lack the flag; more than one item under way means it had been proven.
                int moving = 0;
                for (Job j : out) if (j.state >= COPIED && j.state <= DONE) moving++;
                if (moving > 1) proven = true;
            }
        } catch (Throwable error) {
            LokiLog.note("photos free move: could not read progress: " + error);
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
                out.write(new JSONObject().put("halted", halted).put("proven", proven).put("jobs", list).toString().getBytes("UTF-8"));
            }
            if (!tmp.renameTo(f)) {
                f.delete();
                tmp.renameTo(f);
            }
        } catch (Throwable error) {
            LokiLog.note("photos free move: could not save progress: " + error);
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
        if (!MenuInfo.on(context, "app.loki.menu.pixelspoof")) return "Needs the Unlimited backup (Pixel XL) patch";
        if (!LokiSwitches.get(context, PhotosDevice.KEY)) return "Turn on Unlimited backup (Pixel XL) first";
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
            // A move still waiting to be archived stays until it is.
            for (Job j : jobs) if ((j.state != DONE && j.state != FAILED) || (j.state == DONE && j.archive)) keep.add(j);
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
                    deleteCopy(context, j); // Loki's own copy; a new one is made
                    j.state = QUEUED;
                    j.copyUri = null;
                    j.copyKey = null;
                }
                j.note = "";
                j.uploaded = 0;
                j.failures = 0;
                j.asks = 0;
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
    }

    public static void start(Context context) {
        archivePending(context);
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
            worker = new Thread(() -> loop(app), "loki-photos-free-move");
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
                    for (Job j : jobs) {
                        if (j.state == FREE || j.state == DONE) proven = true;
                        if (j.state < DONE) open.add(j);
                    }
                    provenFree = proven;
                }
                boolean phoneFiles = finishPhoneFiles(context);
                if (open.isEmpty()) {
                    if (!phoneFiles) return;
                    sleep(30_000L);
                    continue;
                }
                // Everything under way is always followed. New items join: one until a copy is confirmed free, then up to
                // BATCH at a time, not counting those that only wait on Photos or Google.
                List<Job> active = new ArrayList<>();
                int busy = 0;
                long now = System.currentTimeMillis();
                for (Job j : open) {
                    if (j.state == QUEUED) continue;
                    active.add(j);
                    if (j.state != UPLOADING || (j.uploaded == 0 && now - j.since < SLOW)) busy++;
                }
                if (!provenFree && active.isEmpty()) {
                    // The smallest goes first: everything waits for this one, and a large video can take an hour.
                    Job first = open.get(0);
                    for (Job j : open) if (j.chargedBytes < first.chargedBytes) first = j;
                    active.add(first);
                }
                for (Job j : open) {
                    if (!provenFree || busy >= BATCH || active.size() >= MAX_COPIES) break;
                    if (j.state != QUEUED) continue;
                    active.add(j);
                    busy++;
                }
                boolean waiting = false;
                for (Job j : active) {
                    if (stop) return;
                    j.readyToTrash = false;
                    if (!advance(context, j)) waiting = true;
                    if (!halted.isEmpty()) {
                        synchronized (LOCK) {
                            save(context);
                        }
                        return;
                    }
                }
                if (uploadBatch(context, active)) waiting = true;
                trashBatch(context, active);
                synchronized (LOCK) {
                    save(context);
                }
                if (waiting) sleep(POLL);
            }
        } catch (Throwable error) {
            LokiLog.error(context, "photos free move", error);
        }
    }

    private static void halt(Context context, String why) {
        synchronized (LOCK) {
            halted = why;
            proven = false; // the next start tries one item alone first
            save(context);
        }
        LokiLog.note("photos free move: halted: " + why);
    }

    private static void fail(Job j, String why) {
        j.state = FAILED;
        j.note = why;
        LokiLog.note("photos free move: " + j.name + ": " + why);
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
                    if (key.startsWith("fake:")) {
                        j.note = "Photos is still reading this file";
                        if (now - j.since > READ_WAIT) fail(j, "Photos could not read the copy in " + FOLDER);
                        return false;
                    }
                    j.note = "";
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
                    // Photos may rename the copy after it was handed over (large files, edits): follow the file.
                    String current = indexedKey(context, j);
                    if (current != null && !current.startsWith("fake:") && !current.equals(j.copyKey)) {
                        if (current.equals(j.dedupKey)) {
                            fail(j, "The copy matched the original; this file type cannot be re-uploaded as new");
                            return true;
                        }
                        j.copyKey = current;
                        j.askedAt = 0;
                    }
                    long[] cloud = cloudCopy(context, j.account, j.copyKey);
                    if (cloud == null) {
                        followUpload(context, j, now);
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
                    j.note = "";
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

    /** The copy is not in Google's library yet: goes by Photos' own record of the upload, never by a time limit. */
    private static void followUpload(Context context, Job j, long now) {
        PhotosUpload up = PhotosUpload.read(context, j.account, j.copyKey);
        if (up == null) return; // Photos' database was busy; next pass
        if (up.state == PhotosUpload.FINISHED) {
            if (j.uploaded == 0) j.uploaded = now;
            j.note = "Waiting for Google to list the new copy";
            if (now - refreshedAt > REFRESH) {
                refreshedAt = now;
                PhotosInternals.refreshLibrary(context, j.account);
            }
            if (now - j.uploaded > LIST_WAIT) fail(j, "Uploaded, but Google has not listed the new copy. The old one was kept");
            return;
        }
        j.uploaded = 0;
        if (up.state == PhotosUpload.FAILED) {
            String why = PhotosLibrary.failure(up.reason);
            if (++j.failures >= MAX_FAILURES) {
                fail(j, why + ". The old copy was kept");
                return;
            }
            j.note = why + "; trying once more";
            PhotosLibrary.requeue(context, j.account, j.copyKey);
            askAgain(context, j, now);
            return;
        }
        if (!PhotosUpload.online(context)) {
            j.note = "Waiting for an internet connection";
            return;
        }
        // Not asked since Photos started, or no longer in Photos' queue: the request was lost.
        if (j.askedAt == 0 || (!up.requested && now - j.askedAt > REFRESH)
                || now - j.askedAt > SLOW * Math.min(6, 1 << Math.min(j.asks, 3))) {
            askAgain(context, j, now);
        }
        if (up.next > now) {
            j.note = "Photos tries again at " + java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT)
                    .format(new java.util.Date(up.next));
        } else {
            j.note = PhotosUpload.metered(context) ? "In Photos' upload queue; it may be waiting for Wi-Fi"
                    : "In Photos' upload queue";
        }
    }

    private static void askAgain(Context context, Job j, long now) {
        j.askedAt = now;
        j.asks++;
        int n = PhotosInternals.backUpNow(context, j.account, Collections.singletonList(j.copyKey));
        LokiLog.debug("photos free move: asked again (" + j.asks + ") -> " + n);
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
                    j.askedAt = now;
                } else {
                    waiting = true;
                    if (now - j.since > INDEX_WAIT) fail(j, PhotosInternals.lastError);
                }
            }
            LokiLog.debug("photos free move: back up now for " + keys.size() + " -> " + n);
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
            // Favourite, archive and albums first: once the old copy is in Trash there is nothing to read them from.
            java.util.Map<Job, String> lost = new java.util.HashMap<>();
            boolean kept = LokiSwitches.get(context, KEEP);
            for (Job j : e.getValue()) lost.put(j, PhotosCarry.carry(context, j, kept && !j.fromCloud));
            boolean ok = PhotosInternals.trashCloudCopy(context, e.getKey(), keys);
            LokiLog.debug("photos free move: trash " + keys.size() + " old copies -> " + ok);
            for (Job j : e.getValue()) {
                j.readyToTrash = false;
                if (ok) {
                    finishTrashed(context, j, "Old copy in Trash: empty Trash to get " + PhotosLibrary.size(j.chargedBytes)
                            + " back" + lost.get(j));
                } else if (now - j.since > SETTLE + INDEX_WAIT) {
                    fail(j, "Free copy is up, but the old copy could not be trashed: " + PhotosInternals.lastError
                            + ". Delete the old one in Photos yourself.");
                }
            }
        }
    }

    private static void finishTrashed(Context context, Job j, String note) {
        j.state = DONE;
        Long shown = shownAt(context, j.account, "remote_media", j.copyKey);
        if (j.takenAt != 0 && shown != null && !PhotosDates.matches(j.takenAt, shown)) {
            // Moving comes first; the item says when its date could not be carried over.
            note += ". Its date changed: it was " + java.text.DateFormat.getDateInstance().format(new java.util.Date(PhotosDates.utc(j.takenAt)));
        }
        j.note = note;
        if (j.fromCloud) {
            // Not on the phone before: its free copy is backed up, so the download leaves the phone again.
            deleteCopy(context, j);
            j.local = 2;
        } else {
            // The old phone file goes to Android's Trash next (a Loki page asks Android once for all).
            j.local = 1;
        }
    }

    // ---- the old phone file ----------------------------------------------------------------------------------

    /**
     * The worker's part for old phone files: one that is now in Android's Trash (or gone) finishes its job. Asking
     * Android to trash them is a screen's job - Android's documented way is Activity.startIntentSenderForResult with
     * MediaStore.createTrashRequest - so the Loki pages do that while they are open.
     * Returns true while some old file still waits.
     */
    private static boolean finishPhoneFiles(Context context) {
        int finished = oldPhoneFilesTrashed(context);
        if (finished > 0) LokiLog.debug("photos free move: " + finished + " old phone files trashed, copies placed");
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
        boolean keep = LokiSwitches.get(context, KEEP);
        synchronized (LOCK) {
            for (Job j : load(context)) {
                if (j.local != 1 || j.origUri == null || present(context, Uri.parse(j.origUri))) continue;
                if (keep) placeCopy(context, j);
                else deleteCopy(context, j);
                j.local = 2;
                done++;
            }
            if (done > 0) save(context);
        }
        archivePending(context);
        return done;
    }

    private static final java.util.concurrent.atomic.AtomicBoolean ARCHIVING = new java.util.concurrent.atomic.AtomicBoolean();

    /**
     * Archives the finished moves whose old copy was archived, as soon as Photos has noticed that the file is off the
     * phone (a few seconds after it goes). What is still on the phone stays noted and is tried again on the next call.
     */
    private static void archivePending(Context context) {
        if (!ARCHIVING.compareAndSet(false, true)) return;
        Context app = context.getApplicationContext();
        new Thread(() -> {
            try {
                for (int attempt = 0; attempt < 24; attempt++) {
                    List<Job> waiting = new ArrayList<>();
                    synchronized (LOCK) {
                        for (Job j : load(app)) if (j.archive && j.state == DONE && j.local != 1) waiting.add(j);
                    }
                    if (waiting.isEmpty()) return;
                    for (Job j : waiting) {
                        if (!PhotosCarry.onlyInCloud(app, j.account, j.copyKey)) continue;
                        if (!PhotosCarry.archive(app, j.account, j.copyKey)) continue;
                        synchronized (LOCK) {
                            j.archive = false;
                            save(app);
                        }
                    }
                    sleep(5000);
                }
            } finally {
                ARCHIVING.set(false);
            }
        }, "loki-archive").start();
    }

    /** Still a visible file (not deleted, not in Android's Trash). */
    private static boolean present(Context context, Uri uri) {
        // Android still returns a trashed file when asked by its own URI, so the trash flag decides.
        try (Cursor c = context.getContentResolver().query(uri, new String[]{MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.IS_TRASHED}, null, null, null)) {
            return c != null && c.moveToFirst() && c.getInt(1) == 0;
        } catch (Throwable error) {
            // Unknown is treated as still there: the free copy never takes the old file's place on a guess.
            LokiLog.note("photos free move: could not check the old file: " + error);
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
            LokiLog.note("photos free move: could not move the copy back: " + error);
        }
    }

    /** Copies earlier builds left in Loki's folder (originals in Download/ and the like) move to their mirror folder. */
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
            LokiLog.note("photos free move: could not remove the phone copy: " + error);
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
        File stage = new File(context.getCacheDir(), "loki-free-" + Math.abs(j.dedupKey.hashCode()));
        try {
            long copied = 0;
            try (InputStream in = resolver.openInputStream(source); OutputStream out = new FileOutputStream(stage)) {
                if (in == null) throw new IOException(j.fromCloud ? "Photos could not download the original from Google"
                        : "The original could not be opened");
                byte[] buffer = new byte[1 << 18];
                int n;
                while ((n = in.read(buffer)) > 0) {
                    out.write(buffer, 0, n);
                    copied += n;
                    if (stop) throw new IOException("Stopped");
                }
            }
            if (copied == 0) throw new IOException("The original is empty");
            // Never go on with anything but the whole file: for a cloud-only video Photos can hand over Google's
            // 360p streaming copy, and the real one would then go to Trash.
            long expected = originalSize(context, j.account, j.dedupKey);
            if (expected <= 0) expected = j.fromCloud ? j.chargedBytes : j.bytes;
            if (expected <= 0 || copied != expected) {
                throw new IOException("Not moved: got " + PhotosLibrary.size(copied) + " of a "
                        + PhotosLibrary.size(expected) + " original, so the original stays as it is");
            }
            PhotosDates.embed(stage, j.takenAt, j.video);
            if (!PhotosDedupBreaker.tag(stage, "loki-free:" + j.dedupKey)) {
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
        if (j.takenAt > 0) values.put(MediaStore.MediaColumns.DATE_TAKEN, PhotosDates.utc(j.takenAt));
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
            PhotosDates.stamp(context, uri, j.takenAt);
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
            return c.moveToFirst() ? c.getString(0) : null;
        } catch (Throwable error) {
            return null;
        }
    }

    /** The size of the original in Google Photos, or 0 when it cannot be read. */
    private static long originalSize(Context context, int account, String dedupKey) {
        try (SQLiteDatabase db = open(context, account);
             Cursor c = db.rawQuery("SELECT MAX(size_bytes) FROM remote_media WHERE dedup_key = ?",
                     new String[]{dedupKey})) {
            return c.moveToFirst() ? c.getLong(0) : 0;
        } catch (Throwable error) {
            LokiLog.note("photos free move: could not read the original's size: " + error);
            return 0;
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

    /** The date and time Photos shows this item at, or null when it is not there. */
    private static Long shownAt(Context context, int account, String table, String dedupKey) {
        try (SQLiteDatabase db = open(context, account);
             Cursor c = db.rawQuery("SELECT MAX(capture_timestamp) FROM " + table + " WHERE dedup_key = ?",
                     new String[]{dedupKey})) {
            return c.moveToFirst() && !c.isNull(0) ? c.getLong(0) : null;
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
