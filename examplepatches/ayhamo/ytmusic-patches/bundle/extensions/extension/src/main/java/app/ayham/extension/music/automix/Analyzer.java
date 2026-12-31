package app.ayham.extension.music.automix;

import android.content.Context;
import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.SystemClock;
import android.util.Log;

import app.ayham.extension.music.natives.MelSpectrogram;
import app.ayham.extension.music.natives.TrackFeatures;


import org.json.JSONObject;

import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Song analysis, the extension's host page on the phone: each song is downloaded (Morphe's stream
 * resolver), decoded once, and analysed as upstream web does (Beat This! on its first and last
 * 59 s, the vocal mask on its opening and end, energy, intro/outro, content end, key from upstream's
 * native analyser). The analysis is saved (files/automix/analysis); the decoded opening and end are
 * kept as 16-bit PCM (cache/automix/pcm, the last few songs) for the mix decks. A song on Apple Music
 * whose beats sit on our copy takes its beats, bars, key and vocals from Apple instead of the two models
 * and the key (AppleAnalysis, apple-analysis.md).
 */
final class Analyzer {
    private static final String TAG = Automix.TAG;

    static final double BEAT_WINDOW_SEC = 59;
    static final double VOCAL_WINDOW_SEC = (958 * 1024) / 44100.0;
    /** The decoded opening and end kept for the decks. */
    static final double HEAD_SEC = 150, TAIL_SEC = 120;
    /** Longer songs (DJ sets, albums in one) are not analysed: a plain crossfade (versions.md, 15 minutes; 8 until 2026-12-01). */
    static final double MAX_SONG_SEC = 900;

    /** A song over MAX_SONG_SEC: not analysed, never retried, and not a failure (status "tooLong"). */
    static final class TooLong extends IOException {
        TooLong(String message) {
            super(message);
        }
    }
    static final double RETRY_FAILED_MS = 60000;
    static final int KEEP_PCM = 4;

    private static final Map<String, Analysis> results = new LinkedHashMap<String, Analysis>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Analysis> e) {
            return size() > 12;
        }
    };
    private static final Map<String, String> status = new HashMap<>();
    private static final Map<String, Long> failedAt = new HashMap<>();
    /** Why a song's analysis failed, for the overview's progress row (editor.md §11 rule 3). */
    private static final Map<String, String> failedWhy = new HashMap<>();
    private static final Deque<String> queue = new ArrayDeque<>();
    private static Thread worker;
    private static Context ctx;

    private Analyzer() {
    }

    static File analysisDir(Context c) {
        return new File(c.getFilesDir(), "automix/analysis");
    }

    static File pcmDir(Context c) {
        return new File(c.getCacheDir(), "automix/pcm");
    }

    /** Asks for a song's analysis (urgent: ahead of the others). */
    static synchronized void request(Context c, String id, boolean urgent) {
        if (id == null || id.isEmpty()) return;
        ctx = c.getApplicationContext();
        String s = status.get(id);
        if ("ready".equals(s) && pcmSeenLately(id, SystemClock.elapsedRealtime())) {
            // the playing or next song: its overview waveform made ahead (a no-op once it is cached)
            Waves.prewarm(id);
            return;
        }
        if ("tooLong".equals(s)) return;
        if (retryHeld(id, SystemClock.elapsedRealtime())) return;
        if ("analyzing".equals(s)) return;
        if (queue.contains(id)) {
            if (!urgent) return;
            queue.remove(id);
        }
        if (urgent) queue.addFirst(id);
        else queue.addLast(id);
        status.put(id, "pending");
        if (worker == null) {
            worker = new Thread(Analyzer::work, "Automix-analysis");
            worker.setPriority(Thread.MIN_PRIORITY + 1);
            worker.start();
        }
        Analyzer.class.notifyAll();
    }

    /** Songs whose decoded opening and end were on disk when last looked, and when. */
    private static final Map<String, Long> pcmSeen = new HashMap<>();
    static final long PCM_SEEN_MS = 5000;

    /**
     * pcmReady() for request(), which Automix's tick calls on the main thread four times a second: the
     * files are opened again only 5 s after they were last there. A missing file is never remembered.
     * The caller holds the class lock.
     */
    static boolean pcmSeenLately(String id, long now) {
        Long at = pcmSeen.get(id);
        if (at != null && now - at < PCM_SEEN_MS) return true;
        boolean ok = pcmReady(id);
        if (ok) {
            if (pcmSeen.size() > 16) pcmSeen.clear();
            pcmSeen.put(id, now);
        } else {
            pcmSeen.remove(id);
        }
        return ok;
    }

    /** A failed song isn't asked for again yet: its own (the mix's) analysis failed less than RETRY_FAILED_MS before [now]. */
    static synchronized boolean retryHeld(String id, long now) {
        if (!"failed".equals(status.get(id))) return false;
        Long at = failedAt.get(id);
        return at != null && now - at < RETRY_FAILED_MS;
    }

    /**
     * A song's analysis failed for [why]. [mix]: the mix's own, not asked for again for RETRY_FAILED_MS;
     * else Analyse the queue's (it counts its own failures): the mix may ask for the song at once.
     */
    static synchronized void failed(String id, String why, boolean mix) {
        status.put(id, "failed");
        failedWhy.put(id, why);
        if (mix) failedAt.put(id, SystemClock.elapsedRealtime());
        else failedAt.remove(id);
    }

    /** Songs over MAX_SONG_SEC, marked so across restarts: an empty file each beside the analyses, named with the limit (a new limit: none marked). */
    static File tooLongMark(File analysisDir, String id) {
        return new File(analysisDir, id + ".toolong" + (int) MAX_SONG_SEC);
    }

    static void markTooLong(File analysisDir, String id) {
        try {
            //noinspection ResultOfMethodCallIgnored
            analysisDir.mkdirs();
            //noinspection ResultOfMethodCallIgnored
            tooLongMark(analysisDir, id).createNewFile();
        } catch (Throwable t) {
            Log.w(TAG, "too long mark of " + id + " not saved: " + t.getClass().getSimpleName());
        }
    }

    static boolean markedTooLong(File analysisDir, String id) {
        return id != null && !id.isEmpty() && tooLongMark(analysisDir, id).isFile();
    }

    /** The song is over MAX_SONG_SEC: found so since the app started, or marked so before (then kept in memory too). */
    static synchronized boolean tooLong(Context c, String id) {
        if ("tooLong".equals(status.get(id))) return true;
        if (!markedTooLong(analysisDir(c), id)) return false;
        if (!"analyzing".equals(status.get(id)) && !"pending".equals(status.get(id))) status.put(id, "tooLong");
        return true;
    }

    /**
     * The analysis, if done, without keeping it in memory: Best Mix reads up to 51 songs, and they
     * would push the playing and next song's analyses out of the 12 kept.
     */
    static Analysis saved(Context c, String id) {
        if (id == null) return null;
        synchronized (Analyzer.class) {
            Analysis a = results.get(id);
            if (a != null) return a;
        }
        return load(c, id);
    }

    /** The analysis, if done (from memory, or the saved one). */
    static synchronized Analysis get(Context c, String id) {
        if (id == null) return null;
        Analysis a = results.get(id);
        if (a != null) return a;
        // no file, or an old one: not read again for a while (the overview asks 20 times a second)
        Long miss = missed.get(id);
        long now = SystemClock.elapsedRealtime();
        if (miss != null && now - miss < MISS_RETRY_MS) return null;
        a = load(c, id);
        if (a != null) {
            missed.remove(id);
            results.put(id, a);
            if (!status.containsKey(id)) status.put(id, "ready");
        } else {
            missed.put(id, now);
        }
        return a;
    }

    /** Songs whose saved analysis was missing or old when last read, and when. */
    private static final Map<String, Long> missed = new HashMap<>();
    private static final long MISS_RETRY_MS = 5000;

    /** Analyses with the old model's vocals, as load found them; all else in them is still right. */
    private static final Map<String, Analysis> olds = new LinkedHashMap<String, Analysis>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Analysis> e) {
            return size() > 12;
        }
    };

    /** get(), else the saved analysis whose vocals are still to be redone: for the tempo, key and length only. */
    static synchronized Analysis getAny(Context c, String id) {
        Analysis a = get(c, id);
        return a != null || id == null ? a : olds.get(id);
    }

    /** saved(), else as getAny: for Best Mix. */
    static Analysis savedAny(Context c, String id) {
        Analysis a = saved(c, id);
        return a != null || id == null ? a : vocalsOld(c, id);
    }

    /** Where a song's analysis is: {stage, done 0..1} (the overview's progress), or null when it isn't running. */
    static synchronized Object[] progress(String id) {
        String s = status.get(id);
        if ("pending".equals(s)) return new Object[]{"waiting its turn", 0f};
        if (!"analyzing".equals(s)) return null;
        Object[] st = stages.get(id);
        return st != null ? st : new Object[]{"starting", 0f};
    }

    private static final Map<String, Object[]> stages = new HashMap<>();

    /** A song's analysis that won't come: {"failed", reason} or {"tooLong"}, else null. */
    static synchronized String[] outcome(String id) {
        String s = status.get(id);
        if ("tooLong".equals(s)) return new String[]{"tooLong"};
        if ("failed".equals(s)) {
            String why = failedWhy.get(id);
            return new String[]{"failed", why != null ? why : "no reason given"};
        }
        return null;
    }

    private static String reasonOf(Throwable t) {
        String m = t.getMessage();
        return m != null && !m.trim().isEmpty() ? m.trim() : t.getClass().getSimpleName();
    }

    /** An analysis given up between stages: its song is neither playing nor next, and another waits. */
    static final class Superseded extends RuntimeException {
        Superseded() {
            super(null, null, false, false);
        }
    }

    private static void stage(String id, String name, float done) {
        synchronized (Analyzer.class) {
            stages.put(id, new Object[]{name, done});
            // (a song of "Analyse the queue" is never given up: analyse-queue.md rule 5)
            if (queue.isEmpty() || id.equals(batchId)) return;
        }
        if (!id.equals(Automix.currentId()) && !id.equals(Automix.nextIdNow())) throw new Superseded();
    }

    static synchronized boolean busy(String id) {
        String s = status.get(id);
        return "pending".equals(s) || "analyzing".equals(s);
    }

    /** The saved analysis, or null: none, or one of a version that is redone. */
    private static Analysis load(Context c, String id) {
        Analysis a = read(c, id);
        synchronized (Analyzer.class) {
            if (a != null && Analysis.vocalsOld(a)) olds.put(id, a);
            else olds.remove(id);
        }
        // ours, or ours with Apple's analysis in it (apple-analysis.md rule 6)
        return a != null && !Analysis.vocalsOld(a) && (Analysis.VERSION.equals(a.analysisVersion) || AppleAnalysis.VERSION.equals(a.analysisVersion) || AppleAnalysis.keptApple2(a)) ? a : null;
    }

    /** The saved analysis when only its vocals are to be redone (Analysis.vocalsOld), else null. */
    private static Analysis vocalsOld(Context c, String id) {
        Analysis a = read(c, id);
        return a != null && Analysis.vocalsOld(a) ? a : null;
    }

    private static Analysis read(Context c, String id) {
        File f = new File(analysisDir(c), id + ".json");
        if (!f.exists()) return null;
        try {
            byte[] b = new byte[(int) f.length()];
            try (DataInputStream in = new DataInputStream(new FileInputStream(f))) {
                in.readFully(b);
            }
            @SuppressWarnings("unchecked") Map<String, Object> m = (Map<String, Object>) Json.parse(new String(b, StandardCharsets.UTF_8));
            return Analysis.fromJson(m);
        } catch (Throwable t) {
            Log.w(TAG, "saved analysis of " + id + " unreadable", t);
            return null;
        }
    }

    private static void save(Context c, Analysis a) {
        if (a.vocalsMissing) {
            Log.w(TAG, a.fileKey + ": not saved, what our models missed is tried again");
            return;
        }
        File dir = analysisDir(c);
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        File f = new File(dir, a.fileKey + ".json"), tmp = new File(dir, a.fileKey + ".json.part");
        try (OutputStream out = new FileOutputStream(tmp)) {
            out.write(Json.write(a.toJson()).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            Log.w(TAG, "analysis not saved", e);
            return;
        }
        //noinspection ResultOfMethodCallIgnored
        tmp.renameTo(f);
    }

    /** Saved analyses: count and bytes. */
    static long[] saved(Context c) {
        File[] files = analysisDir(c).listFiles();
        long n = 0, bytes = 0;
        if (files != null) for (File f : files) if (f.getName().endsWith(".json")) { n++; bytes += f.length(); }
        return new long[]{n, bytes};
    }

    /** The settings' "Clear": every saved analysis, decoded song and kept download. */
    static synchronized void clear(Context c) {
        for (File dir : new File[]{analysisDir(c), pcmDir(c)}) {
            File[] files = dir.listFiles();
            if (files != null) for (File f : files) //noinspection ResultOfMethodCallIgnored
                f.delete();
        }
        StreamDeck.clearKept(c);
        results.clear();
        // the queued and running analyses go on (their songs are playing or next): only their status stays
        for (java.util.Iterator<String> it = status.values().iterator(); it.hasNext(); ) {
            String s = it.next();
            if (!"pending".equals(s) && !"analyzing".equals(s)) it.remove();
        }
        failedAt.clear();
        failedWhy.clear();
        missed.clear();
        pcmSeen.clear();
        SungLyrics.clear(c);
    }

    /** How long the analyser is idle before its two models are closed: they hold their memory while open. */
    private static final long MODELS_IDLE_MS = 20_000;

    /** What an app killed mid-write left in the cache: nothing else deletes or overwrites these. */
    static void sweepLeftovers(Context c) {
        // only this thread writes here, and it has not started a song yet
        File[] parts = new File(c.getCacheDir(), "automix/queue-pcm").listFiles();
        if (parts != null) for (File f : parts) //noinspection ResultOfMethodCallIgnored
            f.delete();
        // a download or an import may be running now: only what is older than an hour
        long before = System.currentTimeMillis() - 3_600_000;
        File[] dl = new File(c.getCacheDir(), "automix/dl").listFiles();
        if (dl != null) for (File f : dl) if (f.lastModified() < before) //noinspection ResultOfMethodCallIgnored
            f.delete();
        File[] zips = c.getCacheDir().listFiles((d, n) -> n.startsWith("mix-parts") && n.endsWith(".zip"));
        if (zips != null) for (File f : zips) if (f.lastModified() < before) //noinspection ResultOfMethodCallIgnored
            f.delete();
    }

    private static void work() {
        try {
            sweepLeftovers(ctx);
        } catch (Throwable t) {
            Log.w(TAG, "the cache's leftovers not deleted", t);
        }
        boolean modelsMayBeOpen = false;
        while (true) {
            String id = null;
            Batch batch = null;
            boolean idle = false;
            synchronized (Analyzer.class) {
                long until = SystemClock.elapsedRealtime() + MODELS_IDLE_MS;
                while (queue.isEmpty() && batches.isEmpty()) {
                    try {
                        if (modelsMayBeOpen) {
                            long left = until - SystemClock.elapsedRealtime();
                            if (left <= 0) {
                                idle = true;
                                break;
                            }
                            Analyzer.class.wait(left);
                        } else {
                            Analyzer.class.wait();
                        }
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                if (!idle) {
                    // analyse-queue.md rule 5: the mix's own analyses first, the queue's songs behind them
                    batch = queue.isEmpty() ? batches.pollFirst() : null;
                    id = batch != null ? batch.id : queue.pollFirst();
                }
            }
            if (idle) {
                // (outside the lock: the tick asks for songs under it)
                Models.release();
                modelsMayBeOpen = false;
                continue;
            }
            modelsMayBeOpen = true;
            if (batch != null) {
                runBatch(batch);
                continue;
            }
            synchronized (Analyzer.class) {
                // switched off since it was asked for: dropped (asked again when it plays with Automix on)
                if (!Automix.enabled()) {
                    status.remove(id);
                    continue;
                }
                status.put(id, "analyzing");
                stages.remove(id);
            }
            long t0 = SystemClock.elapsedRealtime();
            try {
                // marked too long before (a run before the app restarted): not downloaded again
                if (markedTooLong(analysisDir(ctx), id)) {
                    synchronized (Analyzer.class) {
                        status.put(id, "tooLong");
                        failedWhy.remove(id);
                    }
                    Log.i(TAG, "analysis of " + id + " skipped: marked too long before");
                    continue;
                }
                Analysis a = get(ctx, id);
                if (a != null && pcmReady(id)) {
                    synchronized (Analyzer.class) {
                        status.put(id, "ready");
                    }
                    Waves.prewarm(id);
                    continue;
                }
                Analysis fresh = analyze(ctx, id, a);
                synchronized (Analyzer.class) {
                    if (fresh == null) {
                        failed(id, "no analysis came back", true);
                    } else {
                        failedWhy.remove(id);
                        results.put(id, fresh);
                        status.put(id, "ready");
                    }
                }
                Log.i(TAG, "analysis of " + id + (fresh == null ? " failed" : " ready") + " in " + (SystemClock.elapsedRealtime() - t0) + " ms");
                // its decoded opening and end were just written: the overview's waveform made from them now
                if (fresh != null) Waves.prewarm(id);
            } catch (Superseded s) {
                // asked for again when it plays or comes next
                synchronized (Analyzer.class) {
                    status.remove(id);
                }
                Log.i(TAG, "analysis of " + id + " dropped after " + (SystemClock.elapsedRealtime() - t0) + " ms: no longer playing or next");
            } catch (TooLong t) {
                Log.i(TAG, "analysis of " + id + " skipped: " + t.getMessage());
                markTooLong(analysisDir(ctx), id);
                synchronized (Analyzer.class) {
                    status.put(id, "tooLong");
                    failedWhy.remove(id);
                }
            } catch (Throwable t) {
                Log.e(TAG, "analysis of " + id + " failed", t);
                failed(id, reasonOf(t), true);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // "Analyse the queue" (analyse-queue.md rules 3 and 5, AnalyseQueue)

    /** A song of "Analyse the queue": its download (in the action's own slot, or the mix's own copy), analysed behind the mix's own songs. */
    static final class Batch {
        final String id;
        final File file;
        final boolean slot;
        final String[] names;
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        /** "done", "tooLong", "stopped" or "failed", once [done] is down. */
        volatile String outcome = "failed";

        Batch(String id, File file, boolean slot, String[] names) {
            this.id = id;
            this.file = file;
            this.slot = slot;
            this.names = names;
        }
    }

    private static final Deque<Batch> batches = new ArrayDeque<>();
    /** The song of "Analyse the queue" being analysed now, or null. */
    private static volatile String batchId;
    /** Its download, kept in the slot until its decode has the bytes. */
    private static volatile File batchFile;

    /** Rule 3: the action's own download slot (one song), apart from the mix's copies (StreamDeck) and decoded songs. */
    static File slotDir(Context c) {
        return new File(c.getCacheDir(), "automix/queue");
    }

    static boolean inSlot(Context c, File f) {
        return f != null && slotDir(c).equals(f.getParentFile());
    }

    /** Rule 3: the slot emptied, but for the downloads still in the analyser's line. */
    static synchronized void emptySlot(Context c) {
        File[] files = slotDir(c).listFiles();
        if (files == null) return;
        java.util.Set<File> busy = new java.util.HashSet<>();
        for (Batch b : batches) busy.add(b.file);
        if (batchFile != null) busy.add(batchFile);
        for (File f : files) if (!busy.contains(f)) //noinspection ResultOfMethodCallIgnored
            f.delete();
    }

    /** Rule 5: [id] (downloaded to [file]) joins the end of the analyser's line; [slot]: the file is the action's to delete. */
    static synchronized Batch requestBatch(Context c, String id, File file, boolean slot, String[] names) {
        ctx = c.getApplicationContext();
        Batch b = new Batch(id, file, slot, names);
        batches.addLast(b);
        if (worker == null) {
            worker = new Thread(Analyzer::work, "Automix-analysis");
            worker.setPriority(Thread.MIN_PRIORITY + 1);
            worker.start();
        }
        Analyzer.class.notifyAll();
        return b;
    }

    /**
     * One song of "Analyse the queue": decoded from its download (moved from the slot to the kept
     * copies once the decode has the bytes), analysed and saved. Its decoded opening and end are kept
     * only when it is the song playing or next; they would push out the mix's own.
     */
    private static void runBatch(Batch b) {
        String id = b.id;
        long t0 = SystemClock.elapsedRealtime();
        // (its decoded parts beside the slot, not in it: the next download empties the slot)
        File dir = new File(ctx.getCacheDir(), "automix/queue-pcm");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        File headTmp = new File(dir, id + ".head.part"), tailTmp = new File(dir, id + ".tail.part");
        try {
            if (!Automix.enabled()) {
                b.outcome = "stopped";
                return;
            }
            synchronized (Analyzer.class) {
                String s = status.get(id);
                // analysed meanwhile (it played), or being analysed for the mix
                Analysis had = "analyzing".equals(s) ? null : saved(ctx, id);
                if (had != null && !had.stub) {
                    b.outcome = "done";
                    return;
                }
                if ("tooLong".equals(s)) {
                    b.outcome = "tooLong";
                    return;
                }
                status.put(id, "analyzing");
                stages.remove(id);
                batchId = id;
                batchFile = b.file;
            }
            Models.loadNative();
            Analysis old = vocalsOld(ctx, id);
            java.util.concurrent.FutureTask<AppleAnalysis.Answer> apple = old == null && Automix.appleAnalysis() ? appleLookup(id, b.names) : null;
            stage(id, "decoding", 0.02f);
            Decoded d;
            boolean ok = false;
            try {
                d = decode(b.file, headTmp, tailTmp);
                ok = true;
            } finally {
                // kept: the song isn't downloaded again when it plays
                if (b.slot && ok) StreamDeck.keep(ctx, id, b.file);
                else if (b.slot) //noinspection ResultOfMethodCallIgnored
                    b.file.delete();
                batchFile = null;
            }
            long tDec = SystemClock.elapsedRealtime() - t0;
            Pcm head = Pcm.open(headTmp), tail = Pcm.open(tailTmp);
            Analysis a = old == null ? null : withVocals(ctx, id, old, head, tail);
            if (a == null) {
                long from = t0;
                if (old != null && Automix.appleAnalysis()) {
                    apple = appleLookup(id, b.names);
                    from = SystemClock.elapsedRealtime();
                }
                a = analyzeDecoded(ctx, id, d, head, tail, 0, tDec, appleSong(id, apple, from));
            }
            save(ctx, a);
            // the song playing or next: its decoded opening and end put where the decks look
            boolean decks = id.equals(Automix.currentId()) || id.equals(Automix.nextIdNow());
            if (decks && headTmp.renameTo(headFile(ctx, id)) && tailTmp.renameTo(tailFile(ctx, id))) trimPcm(ctx, id);
            synchronized (Analyzer.class) {
                // the song playing or next has it even when it could not be saved, and get() looks again at once
                missed.remove(id);
                if (decks) results.put(id, a);
                failedWhy.remove(id);
                status.put(id, "ready");
            }
            b.outcome = "done";
            Log.i(TAG, "Analyse the queue: " + id + " analysed in " + (SystemClock.elapsedRealtime() - t0) + " ms");
        } catch (TooLong t) {
            Log.i(TAG, "Analyse the queue: " + id + " skipped: " + t.getMessage());
            // kept across restarts: the next run (or the mix) doesn't download it again
            markTooLong(analysisDir(ctx), id);
            synchronized (Analyzer.class) {
                status.put(id, "tooLong");
                failedWhy.remove(id);
            }
            b.outcome = "tooLong";
        } catch (Throwable t) {
            Log.w(TAG, "Analyse the queue: analysis of " + id + " failed", t);
            // (not held back from the mix: if the song comes up, the mix asks for it at once)
            failed(id, reasonOf(t), false);
            b.outcome = "failed";
        } finally {
            batchId = null;
            batchFile = null;
            if (b.slot) //noinspection ResultOfMethodCallIgnored
                b.file.delete();
            //noinspection ResultOfMethodCallIgnored
            headTmp.delete();
            //noinspection ResultOfMethodCallIgnored
            tailTmp.delete();
            b.done.countDown();
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Download and decode

    private static File download(Context c, String videoId) throws Exception {
        // shared with the addons' fit: one download per song
        return StreamDeck.youtubeCopy(c, videoId);
    }

    /** One decode of a song: its mono (for the analysis) and its stereo opening and end (for the decks). */
    static final class Decoded {
        int rate, monoRate;
        long frames;
        short[] mono;
        int monoLength;

        double duration() {
            return frames / (double) rate;
        }
    }

    private static Decoded decode(File file, File headFile, File tailFile) throws Exception {
        MediaExtractor extractor = new MediaExtractor();
        MediaCodec codec = null;
        MediaFormat format = null;
        double knownDur = -1;
        try {
            extractor.setDataSource(file.getPath());
            int track = -1;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat f = extractor.getTrackFormat(i);
                if (f.getString(MediaFormat.KEY_MIME).startsWith("audio/")) {
                    track = i;
                    format = f;
                    break;
                }
            }
            if (track < 0) throw new IOException("no audio track");
            extractor.selectTrack(track);
            if (format.containsKey(MediaFormat.KEY_DURATION)) knownDur = format.getLong(MediaFormat.KEY_DURATION) / 1e6;
            if (knownDur > MAX_SONG_SEC) throw new TooLong(String.format(Locale.US, "%.0f s long, not analysed", knownDur));
            codec = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME));
            codec.configure(format, null, null, 0);
            codec.start();
        } catch (Throwable t) {
            // a song that can't be decoded (or is too long) gives its extractor and decoder back:
            // decoders are few, and a leaked one fails the next songs' analyses
            if (codec != null) codec.release();
            extractor.release();
            throw t;
        }
        int channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
        int rate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE);
        boolean floatPcm = false;
        Decoded d = new Decoded();
        Fold fold = null;
        long frame = 0;
        long headFrames = 0;
        DataOutputStream headOut = null;
        byte[] headBytes = new byte[0];
        short[] ring = null;
        int ringFrames = 0;
        boolean configured = false;
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        boolean inputDone = false, whole = false;
        long lastOut = SystemClock.elapsedRealtime();
        try {
            while (true) {
                if (!inputDone) {
                    int in = codec.dequeueInputBuffer(10_000);
                    if (in >= 0) {
                        ByteBuffer buf = codec.getInputBuffer(in);
                        int n = extractor.readSampleData(buf, 0);
                        if (n < 0) {
                            codec.queueInputBuffer(in, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            codec.queueInputBuffer(in, 0, n, extractor.getSampleTime(), 0);
                            extractor.advance();
                        }
                    }
                }
                int outIndex = codec.dequeueOutputBuffer(info, 10_000);
                if (outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    MediaFormat of = codec.getOutputFormat();
                    channels = of.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                    int newRate = of.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                    // the opening's header, the end's ring and the mono fold are all at the first rate
                    // (not an IOException: another download would decode the same way)
                    if (configured && newRate != rate) throw new IllegalStateException("the sample rate changed mid-song (" + rate + " to " + newRate + " Hz)");
                    rate = newRate;
                    floatPcm = of.containsKey(MediaFormat.KEY_PCM_ENCODING)
                            && of.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT;
                } else if (outIndex < 0) {
                    // a decoder that never answers would hold the analysis thread for good
                    if (SystemClock.elapsedRealtime() - lastOut > 30_000) throw new IOException("the decoder stalled");
                } else {
                    lastOut = SystemClock.elapsedRealtime();
                    if (!configured) {
                        if (channels <= 0 || rate <= 0) throw new IllegalStateException("the decoder gave no channels or sample rate");
                        configured = true;
                        fold = new Fold(rate, knownDur);
                        headFrames = Math.round(HEAD_SEC * rate);
                        ringFrames = (int) Math.round(TAIL_SEC * rate);
                        ring = new short[ringFrames * 2];
                        headOut = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(headFile), 1 << 16));
                        Pcm.writeHeader(headOut, rate, 0);
                    }
                    ByteBuffer buf = codec.getOutputBuffer(outIndex).order(ByteOrder.nativeOrder());
                    buf.position(info.offset).limit(info.offset + info.size);
                    int frames = info.size / (channels * (floatPcm ? 4 : 2));
                    // the opening's samples of this buffer, written in one go: a stream call per sample is a lock per byte
                    int headLeft = (int) Math.max(0, Math.min(frames, headFrames - frame)), hp = 0;
                    if (headBytes.length < headLeft * 4) headBytes = new byte[headLeft * 4];
                    for (int f = 0; f < frames; f++, frame++) {
                        float a = floatPcm ? buf.getFloat() : buf.getShort() / 32768f;
                        float b = channels > 1 ? (floatPcm ? buf.getFloat() : buf.getShort() / 32768f) : a;
                        for (int ch = 2; ch < channels; ch++) {
                            if (floatPcm) buf.getFloat();
                            else buf.getShort();
                        }
                        short sa = clip(a), sb = clip(b);
                        if (frame < headFrames) {
                            hp = Pcm.put(headBytes, hp, sa);
                            hp = Pcm.put(headBytes, hp, sb);
                        }
                        int r = (int) (frame % ringFrames) * 2;
                        ring[r] = sa;
                        ring[r + 1] = sb;
                        fold.push(a, b);
                    }
                    if (hp > 0) headOut.write(headBytes, 0, hp);
                    codec.releaseOutputBuffer(outIndex, false);
                    if (frame > MAX_SONG_SEC * rate) throw new TooLong("over " + MAX_SONG_SEC + " s, not analysed");
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        whole = true;
                        break;
                    }
                }
            }
        } finally {
            try {
                codec.stop();
            } catch (Throwable ignored) {
            }
            codec.release();
            extractor.release();
            if (headOut != null) headOut.close();
            // a decode cut off leaves no short opening that an older end file would pass as ready
            if (!whole && headFile.exists() && !headFile.delete()) Log.w(TAG, "could not delete " + headFile.getName());
        }
        if (!configured || frame == 0) throw new IOException("nothing decoded");
        d.rate = rate;
        d.monoRate = fold.monoRate;
        d.frames = frame;
        d.mono = fold.mono;
        d.monoLength = fold.length;
        // the end: the ring's last TAIL_SEC (or the whole song when shorter), in order
        int n = (int) Math.min(frame, ringFrames);
        long first = frame - n;
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tailFile), 1 << 16))) {
            Pcm.writeHeader(out, rate, first);
            byte[] tailBytes = new byte[1 << 16];
            int tp = 0;
            for (long k = first; k < frame; k++) {
                int r = (int) (k % ringFrames) * 2;
                tp = Pcm.put(tailBytes, tp, ring[r]);
                tp = Pcm.put(tailBytes, tp, ring[r + 1]);
                if (tp == tailBytes.length) {
                    out.write(tailBytes, 0, tp);
                    tp = 0;
                }
            }
            out.write(tailBytes, 0, tp);
        }
        return d;
    }

    /**
     * The decode's mono for the analysis: L and R averaged, then at 44.1 kHz and up every two frames
     * averaged into one (22.05 / 24 kHz), as 16-bit.
     */
    static final class Fold {
        final int step, monoRate;
        short[] mono;
        int length;
        private float acc;
        private int accN;

        Fold(int rate) {
            this(rate, -1);
        }

        /** [knownDur]: the length the container states (-1: none), so the buffer is made once at its size; a longer song still grows it. */
        Fold(int rate, double knownDur) {
            step = rate >= 44100 ? 2 : 1;
            monoRate = rate / step;
            double size = Math.ceil((knownDur + 1) * monoRate);
            mono = new short[size > 1 << 20 && size < Integer.MAX_VALUE - 8 ? (int) size : 1 << 20];
        }

        void push(float a, float b) {
            acc += (a + b) * 0.5f;
            if (++accN == step) {
                if (length == mono.length) mono = Arrays.copyOf(mono, length * 2);
                mono[length++] = clip(acc / step);
                acc = 0;
                accN = 0;
            }
        }
    }

    static short clip(float x) {
        int v = Math.round(x * 32767f);
        return (short) Math.max(-32768, Math.min(32767, v));
    }

    // ---------------------------------------------------------------------------------------------
    // The decoded opening / end on disk

    /** A stretch of a song as 16-bit stereo on disk: header (magic, rate, first frame), then samples. */
    static final class Pcm {
        static final int MAGIC = 0x414d5850; // "AMXP"
        final File file;
        int rate;
        long firstFrame, frames;

        Pcm(File file) {
            this.file = file;
        }

        static void writeHeader(DataOutputStream out, int rate, long firstFrame) throws IOException {
            out.writeInt(MAGIC);
            out.writeInt(rate);
            out.writeLong(firstFrame);
        }

        /** One sample into [b] at [at], low byte first as the files hold it; the place after it. */
        static int put(byte[] b, int at, short s) {
            b[at] = (byte) s;
            b[at + 1] = (byte) (s >> 8);
            return at + 2;
        }

        static Pcm open(File f) {
            if (!f.exists() || f.length() < 16) return null;
            try (DataInputStream in = new DataInputStream(new FileInputStream(f))) {
                if (in.readInt() != MAGIC) return null;
                Pcm p = new Pcm(f);
                p.rate = in.readInt();
                p.firstFrame = in.readLong();
                p.frames = (f.length() - 16) / 4;
                return p;
            } catch (IOException e) {
                return null;
            }
        }

        double start() {
            return firstFrame / (double) rate;
        }

        double end() {
            return (firstFrame + frames) / (double) rate;
        }

        /** The opening's part, then the end's, when this reads both (joined); else null. */
        private Pcm first, then;

        /**
         * A song's opening and its end read as one, when the end starts inside or right at the
         * opening's end (a song up to HEAD_SEC + TAIL_SEC long); null otherwise. A placed window
         * may sit anywhere in a song (editor.md §6), not only where Automix puts it.
         */
        static Pcm joined(Pcm head, Pcm tail) {
            if (head == null || tail == null || head.rate != tail.rate || tail.firstFrame < head.firstFrame
                    || tail.firstFrame > head.firstFrame + head.frames) return null;
            Pcm j = new Pcm(head.file);
            j.rate = head.rate;
            j.firstFrame = head.firstFrame;
            j.frames = Math.max(head.firstFrame + head.frames, tail.firstFrame + tail.frames) - head.firstFrame;
            j.first = head;
            j.then = tail;
            return j;
        }

        /**
         * The part that covers song seconds [from, to): the two joined, else the first of [prefer, other]
         * that holds it, else prefer (whose start or end then says why the mix can't be built).
         */
        static Pcm covering(Pcm prefer, Pcm other, Pcm head, Pcm tail, double from, double to) {
            Pcm j = joined(head, tail);
            if (j != null) return j;
            for (Pcm p : new Pcm[]{prefer, other}) {
                if (p != null && p.start() <= from + 0.01 && p.end() >= to - 0.01) return p;
            }
            return prefer;
        }

        /** Song seconds [from, to) as planar float stereo at the PCM's rate (clipped to what is stored). */
        float[][] read(double from, double to) throws IOException {
            long a = Math.max(firstFrame, (long) Math.floor(from * rate));
            long b = Math.min(firstFrame + frames, (long) Math.ceil(to * rate));
            return frames(a, b);
        }

        /** Frames [a, b) (inside what is stored), split at the end's first frame when joined. */
        private float[][] frames(long a, long b) throws IOException {
            if (first != null) {
                long cut = then.firstFrame;
                float[][] x = first.frames(Math.min(a, cut), Math.min(b, cut));
                float[][] y = then.frames(Math.max(a, cut), Math.max(b, cut));
                int nx = x[0].length, ny = y[0].length;
                float[] l = java.util.Arrays.copyOf(x[0], nx + ny), r = java.util.Arrays.copyOf(x[1], nx + ny);
                System.arraycopy(y[0], 0, l, nx, ny);
                System.arraycopy(y[1], 0, r, nx, ny);
                return new float[][]{l, r};
            }
            short[] s = shorts(a, b);
            int n = s.length / 2;
            float[] l = new float[n], r = new float[n];
            for (int i = 0; i < n; i++) {
                l[i] = s[2 * i] / 32768f;
                r[i] = s[2 * i + 1] / 32768f;
            }
            return new float[][]{l, r};
        }

        /** Song seconds [from, to) as interleaved 16-bit stereo (L, R, L, R...), clipped to what is stored. */
        short[] readShorts(double from, double to) throws IOException {
            long a = Math.max(firstFrame, (long) Math.floor(from * rate));
            long b = Math.min(firstFrame + frames, (long) Math.ceil(to * rate));
            return shorts(a, b);
        }

        /**
         * The left channel alone of what read() gives, as 16-bit (a sample / 32768f is read()'s): the
         * loop search keeps only this, and both channels as floats are four times its size.
         */
        short[] left(double from, double to) throws IOException {
            if (first != null) {
                short[] s = readShorts(from, to), l = new short[s.length / 2];
                for (int i = 0; i < l.length; i++) l[i] = s[2 * i];
                return l;
            }
            long a = Math.max(firstFrame, (long) Math.floor(from * rate));
            long b = Math.min(firstFrame + frames, (long) Math.ceil(to * rate));
            short[] l = new short[(int) Math.max(0, b - a)];
            if (l.length == 0) return l;
            byte[] raw = new byte[1 << 16];
            try (RandomAccessFile f = new RandomAccessFile(file, "r")) {
                f.seek(16 + (a - firstFrame) * 4);
                for (int i = 0; i < l.length; ) {
                    int n = Math.min(raw.length / 4, l.length - i);
                    f.readFully(raw, 0, n * 4);
                    for (int k = 0; k < n; k++) l[i++] = (short) ((raw[4 * k] & 0xFF) | raw[4 * k + 1] << 8);
                }
            }
            return l;
        }

        /**
         * Frames [a, b) as interleaved 16-bit stereo, copied in bulk: one read of the bytes, one copy
         * into the shorts (not a ByteBuffer.getShort call per sample, which ART does not fold away).
         */
        private short[] shorts(long a, long b) throws IOException {
            if (first != null) {
                long cut = then.firstFrame;
                short[] x = first.shorts(Math.min(a, cut), Math.min(b, cut)), y = then.shorts(Math.max(a, cut), Math.max(b, cut));
                short[] xy = java.util.Arrays.copyOf(x, x.length + y.length);
                System.arraycopy(y, 0, xy, x.length, y.length);
                return xy;
            }
            a = Math.max(firstFrame, a);
            b = Math.min(firstFrame + frames, b);
            int n = (int) Math.max(0, b - a);
            short[] s = new short[n * 2];
            if (n == 0) return s;
            byte[] raw = new byte[n * 4];
            try (RandomAccessFile f = new RandomAccessFile(file, "r")) {
                f.seek(16 + (a - firstFrame) * 4);
                f.readFully(raw);
            }
            ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(s);
            return s;
        }

        double fromSec(long a) {
            return Math.max(firstFrame, a) / (double) rate;
        }
    }

    static File headFile(Context c, String id) {
        return new File(pcmDir(c), id + ".head");
    }

    static File tailFile(Context c, String id) {
        return new File(pcmDir(c), id + ".tail");
    }

    static boolean pcmReady(String id) {
        Context c = ctx;
        return c != null && Pcm.open(headFile(c, id)) != null && Pcm.open(tailFile(c, id)) != null;
    }

    static Pcm head(Context c, String id) {
        return Pcm.open(headFile(c, id));
    }

    static Pcm tail(Context c, String id) {
        return Pcm.open(tailFile(c, id));
    }

    /** Keeps the decoded songs of the last few analyses, [keep], and the playing song and the next one (playback.md, memory). */
    private static void trimPcm(Context c, String keep) {
        File[] files = pcmDir(c).listFiles();
        if (files == null) return;
        Map<String, Long> newest = new HashMap<>();
        for (File f : files) {
            String n = f.getName();
            // a decode cut off (the app killed) left its parts: no analysis runs now, so they are stale
            if (n.endsWith(".head.part") || n.endsWith(".tail.part")) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
                continue;
            }
            if (n.endsWith(".part")) continue; // an addon's opening or end being written
            int dot = n.lastIndexOf('.');
            if (dot <= 0) continue;
            String id = n.substring(0, dot);
            newest.put(id, Math.max(newest.getOrDefault(id, 0L), f.lastModified()));
        }
        java.util.List<Map.Entry<String, Long>> l = new java.util.ArrayList<>(newest.entrySet());
        l.sort((x, y) -> Long.compare(y.getValue(), x.getValue()));
        for (int i = KEEP_PCM; i < l.size(); i++) {
            String id = l.get(i).getKey();
            if (id.equals(keep) || id.equals(Automix.currentId()) || id.equals(Automix.nextId())) continue;
            //noinspection ResultOfMethodCallIgnored
            headFile(c, id).delete();
            //noinspection ResultOfMethodCallIgnored
            tailFile(c, id).delete();
            synchronized (Analyzer.class) {
                pcmSeen.remove(id);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // The analysis (upstream analyzer.ts analyzeOne + analysis.worker.ts, the extension's host.js)

    /** [known]: a saved analysis whose decoded audio is gone: only the decode is redone. */
    private static Analysis analyze(Context c, String id, Analysis known) throws Exception {
        Models.loadNative();
        long t0 = SystemClock.elapsedRealtime();
        // the player's length when it has this song: a long one isn't even downloaded
        if (id.equals(Automix.currentId())) {
            long ms = Automix.durationMs();
            if (ms > MAX_SONG_SEC * 1000) throw new TooLong(String.format(Locale.US, "%.0f s long, not analysed", ms / 1000.0));
        }
        // a saved analysis with the old model's vocals: only those are redone, from the decoded audio if it is still here
        Analysis old = known == null ? vocalsOld(c, id) : null;
        if (old != null && pcmReady(id)) {
            Analysis a = withVocals(c, id, old, head(c, id), tail(c, id));
            if (a != null) {
                save(c, a);
                return a;
            }
        }
        // Apple's analysis looked for alongside the download (not for a saved analysis: it stays as it is)
        java.util.concurrent.FutureTask<AppleAnalysis.Answer> apple = known == null && old == null && Automix.appleAnalysis() ? appleLookup(id) : null;
        stage(id, "downloading", 0f);
        File file = download(c, id);
        long tDl = SystemClock.elapsedRealtime() - t0;
        //noinspection ResultOfMethodCallIgnored
        pcmDir(c).mkdirs();
        File headTmp = new File(pcmDir(c), id + ".head.part"), tailTmp = new File(pcmDir(c), id + ".tail.part");
        Decoded d;
        boolean decoded = false;
        try {
            // (inside the try: a dropped analysis leaves no download behind)
            stage(id, "decoding", 0.02f);
            d = decode(file, headTmp, tailTmp);
            decoded = true;
        } catch (TooLong e) {
            throw e; // the length won't change with another download
        } catch (IOException e) {
            // "Failed to instantiate extractor" now and then: once more from a fresh download
            Log.w(TAG, "decode of " + id + " failed (" + e.getMessage() + "), downloading again");
            //noinspection ResultOfMethodCallIgnored
            file.delete();
            file = download(c, id);
            d = decode(file, headTmp, tailTmp);
            decoded = true;
        } finally {
            // a decoded copy is kept, so a replayed song isn't downloaded again. One not decoded (given up,
            // or broken) is kept only for the stream deck ("Smooth hand-over") and the addons' fit, which
            // reads it on its own, and fails on its own
            if (decoded || StreamDeck.keeps()) StreamDeck.keep(c, id, file);
            else //noinspection ResultOfMethodCallIgnored
                file.delete();
        }
        // a part not put in place would leave no opening or end (or an older song's) for the decks
        if (!headTmp.renameTo(headFile(c, id)) || !tailTmp.renameTo(tailFile(c, id)))
            throw new IOException("the decoded audio could not be kept");
        trimPcm(c, id);
        long tDec = SystemClock.elapsedRealtime() - t0 - tDl;
        if (known != null) {
            d.mono = null;
            Log.i(TAG, String.format(Locale.US, "%s: decoded audio restored (download %d ms, decode %d ms)", id, tDl, tDec));
            return known;
        }

        Analysis a = old == null ? null : withVocals(c, id, old, head(c, id), tail(c, id));
        if (a == null) {
            long from = t0;
            if (old != null && Automix.appleAnalysis()) {
                apple = appleLookup(id);
                from = SystemClock.elapsedRealtime();
            }
            a = analyzeDecoded(c, id, d, head(c, id), tail(c, id), tDl, tDec, appleSong(id, apple, from));
        }
        save(c, a);
        return a;
    }

    /** The Apple lookup's longest wait, from the analysis' start (the download runs alongside). */
    static final long APPLE_WAIT_MS = 15_000;

    /**
     * apple-analysis.md rule 2 on its own thread: the song's queue title and artist, the player's length
     * when it plays. A song not playing has no length yet: a wrong cut picked then is chosen again
     * with the decoded length (AppleAnalysis.apply).
     */
    private static java.util.concurrent.FutureTask<AppleAnalysis.Answer> appleLookup(String id) {
        return appleLookup(id, null);
    }

    /** [listed]: the title and artist the queue or playlist page gave (a song of "Analyse the queue" may be in neither of Automix's). */
    private static java.util.concurrent.FutureTask<AppleAnalysis.Answer> appleLookup(String id, String[] listed) {
        String[] names = Automix.names(id);
        if ((names == null || names[0] == null) && listed != null) names = listed;
        String title = names == null ? null : names[0], artist = names == null ? null : names[1];
        long ms = id.equals(Automix.currentId()) ? Automix.durationMs() : 0;
        Double dur = ms > 0 ? ms / 1000.0 : null;
        java.util.concurrent.FutureTask<AppleAnalysis.Answer> task =
                new java.util.concurrent.FutureTask<>(() -> AppleAnalysis.lookup(id, title, artist, dur, null));
        Thread t = new Thread(task, "automix-apple");
        t.setDaemon(true);
        t.start();
        return task;
    }

    /** The lookup's song, or null (logged: rule 7, our models then run). */
    private static AppleAnalysis.Song appleSong(String id, java.util.concurrent.FutureTask<AppleAnalysis.Answer> task, long t0) {
        if (task == null) return null;
        String why;
        try {
            long left = Math.max(0, APPLE_WAIT_MS - (SystemClock.elapsedRealtime() - t0));
            AppleAnalysis.Answer ans = task.get(left, java.util.concurrent.TimeUnit.MILLISECONDS);
            if (ans.song != null) return ans.song;
            why = ans.why;
        } catch (java.util.concurrent.TimeoutException e) {
            task.cancel(true);
            why = "Apple took too long";
        } catch (Throwable e) {
            why = AppleAnalysis.reason(e);
        }
        Log.i(TAG, "analysis of " + id + ": Apple Music's analysis not used (" + why + "): our models");
        return null;
    }

    /** The vocal windows' starts: two over the opening, up to three over the end. */
    static java.util.List<Double> vocalStarts(double dur) {
        double W = VOCAL_WINDOW_SEC;
        java.util.List<Double> starts = new java.util.ArrayList<>();
        for (double s : new double[]{0, W}) if (s + W <= dur) starts.add(s);
        for (int k = 1; k <= 3; k++) if (dur - k * W >= 2 * W) starts.add(dur - k * W);
        return starts;
    }

    /** The vocal curves of the windows at [starts], from the song's stereo opening and end; null: the model failed. */
    private static java.util.List<Analysis.VocalWindow> vocalWindows(Context c, String id, java.util.List<Double> starts, Pcm headPcm, Pcm tailPcm) throws Exception {
        double W = VOCAL_WINDOW_SEC;
        stage(id, "finding the vocals", 0.85f);
        // gone when the settings' Clear ran meanwhile: failed, and asked again (not saved without its vocals)
        if (headPcm == null || tailPcm == null) throw new IOException("the decoded audio is gone");
        java.util.List<Analysis.VocalWindow> out = new java.util.ArrayList<>();
        for (double s : starts) {
            Pcm p = s + W <= headPcm.end() ? headPcm : tailPcm;
            if (s < p.start() - 1e-6 || s + W > p.end() + 1e-6) continue;
            float[][] lr = p.read(s, s + W);
            int n = (int) Math.floor(W * p.rate);
            if (lr[0].length > n) lr = new float[][]{Arrays.copyOf(lr[0], n), Arrays.copyOf(lr[1], n)};
            Analysis.VocalWindow w = Models.vocals(c, lr[0], lr[1], p.rate, s);
            if (w == null) return null;
            out.add(w);
        }
        return out;
    }

    /** [old] with its vocals redone and all else as it was; null when the decoded audio is another cut's. */
    private static Analysis withVocals(Context c, String id, Analysis old, Pcm headPcm, Pcm tailPcm) throws Exception {
        if (tailPcm != null && !(Math.abs(tailPcm.end() - old.durationSec) <= SAME_CUT_SEC)) return null;
        long t0 = SystemClock.elapsedRealtime();
        Analysis a = old.copy();
        java.util.List<Analysis.VocalWindow> vocals = vocalWindows(c, id, vocalStarts(tailPcm == null ? old.durationSec : tailPcm.end()), headPcm, tailPcm);
        if (vocals == null) {
            a.vocalsMissing = true;   // (its old vocals until then)
            return a;
        }
        a.vocals = vocals;
        a.vocalModel = Analysis.VOCAL_MODEL;
        // (Apple's analysis stays Apple's)
        if (!AppleAnalysis.VERSION.equals(a.analysisVersion) && !AppleAnalysis.keptApple2(a)) a.analysisVersion = Analysis.VERSION;
        Log.i(TAG, id + ": saved analysis kept, " + a.vocals.size() + " vocal windows redone in " + (SystemClock.elapsedRealtime() - t0) + " ms");
        return a;
    }

    /** Two streams of one song differ in length by their encoders' padding, not by more. */
    private static final double SAME_CUT_SEC = 0.25;

    /** Our models only (no Apple analysis). */
    static Analysis analyzeDecoded(Context c, String id, Decoded d, Pcm headPcm, Pcm tailPcm, long tDl, long tDec) throws Exception {
        return analyzeDecoded(c, id, d, headPcm, tailPcm, tDl, tDec, null);
    }

    /**
     * The analysis of a decoded song (everything after the download and decode): the beats, the key,
     * energy and structure, the evidence, the vocal windows from its stereo opening and end. [apple]:
     * Apple's analysis of the song (null: none), used in place of both models when its beats sit on our
     * copy (apple-analysis.md rules 3-5).
     */
    static Analysis analyzeDecoded(Context c, String id, Decoded d, Pcm headPcm, Pcm tailPcm, long tDl, long tDec,
                                   AppleAnalysis.Song apple) throws Exception {
        double dur = d.duration();
        Analysis a = new Analysis();
        a.fileKey = id;
        a.durationSec = dur;
        BeatGrid.Samples mono = BeatGrid.of(d.mono, d.monoLength);
        a.contentEndSec = BeatGrid.contentEnd(mono, d.monoRate);

        double W = VOCAL_WINDOW_SEC;
        java.util.List<Double> starts = vocalStarts(dur);

        // Apple's analysis in place of both models when its times sit on our copy (rules 3-5); the
        // models otherwise, and on any failure here (rule 7)
        boolean fromApple = false;
        long tb = SystemClock.elapsedRealtime();
        if (apple != null) {
            stage(id, "checking Apple's beats", 0.22f);
            String[] why = new String[2];
            try {
                float[] mono22 = d.monoRate == AppleAnalysis.ENV_RATE ? monoSpan(d, 0, dur) : resampleMono(d, AppleAnalysis.ENV_RATE);
                java.util.List<double[]> windows = new java.util.ArrayList<>();
                for (double s : starts) windows.add(new double[]{s, W});
                fromApple = AppleAnalysis.apply(a, apple, mono22, mono22.length, dur, windows, why);
            } catch (Throwable t) {
                why[0] = AppleAnalysis.reason(t);
            }
            // one line either way, the check's peak and scores in it when it got that far
            String scores = why[1] != null ? "; " + why[1] : "";
            if (fromApple)
                Log.i(TAG, String.format(Locale.US, "analysis of %s: from Apple Music's analysis (%s, %s, offset %d ms%s)", id,
                        a.appleAnalysis.id, a.appleAnalysis.why, Math.round(a.appleAnalysis.offsetSec * 1000), scores));
            else Log.i(TAG, "analysis of " + id + ": Apple Music's analysis not used (" + why[0] + scores + "): our models");
        }

        long tn = 0;
        // a refused check leaves nothing of Apple's behind
        if (!fromApple && apple != null) a = blank(id, dur, a.contentEndSec);
        // apple-analysis.md rule 5.8: with Apple's analysis, our models still run for the fields it
        // gives none of (no usable key, too few beats for a beat track or the end grid, no vocals), into
        // a scratch analysis whose fields then fill only those gaps
        boolean[] need = need(a, fromApple, dur, !starts.isEmpty());
        boolean needKey = need[2];
        if (fromApple && (need[0] || need[1] || needKey))
            Log.i(TAG, id + ": Apple's analysis gives no " + (needKey ? "key " : "") + (need[0] ? "beats " : "") + (need[1] ? "vocals " : "")
                    + "(rule 5.8): our models for those");
        Analysis m = fromApple ? blank(id, dur, a.contentEndSec) : a;
        // rule 5.8's fill failing on Apple's analysis keeps Apple's fields (rule 7: never fails the song)
        String fillFailed = null;
        if (need[0] || needKey) {
            try {
                long[] t = models(c, id, d, dur, m, need[0], needKey);
                tb = t[0] - tb;
                tn = t[1];
            } catch (Throwable t) {
                fillFailed = failedQuietly(t, fromApple, fillFailed);
                m = blank(id, dur, a.contentEndSec);
                tb = SystemClock.elapsedRealtime() - tb;
            }
        } else {
            tb = SystemClock.elapsedRealtime() - tb;
        }

        // energy and structure (energy.ts)
        double beat = a.beatIntervalSec > 0 ? a.beatIntervalSec : a.tailGrid != null ? a.tailGrid.beatIntervalSec : 0;
        double windowSec = beat > 0 ? beat * 16 : 4;
        a.energyCurve = BeatGrid.energyCurve(mono, d.monoRate, windowSec);
        double[] io = BeatGrid.introOutro(a.energyCurve, windowSec, dur);
        a.introEndSec = io[0];
        a.outroStartSec = io[1];
        double sum = 0;
        for (double e : a.energyCurve) sum += e;
        a.energy = sum / Math.max(1, a.energyCurve.length);
        // Automix v2's evidence (host.js lowEnd): sub-bass, bass curve, pitch profiles, loudness
        stage(id, "measuring the low end and keys", 0.84f);
        long te = SystemClock.elapsedRealtime();
        float[] x = monoSpan(d, 0, dur);
        // the 16-bit copy goes before the measuring makes its own arrays ([mono] reads from it, so it holds it too)
        d.mono = null;
        mono = null;
        Evidence.measure(x, d.monoRate, a);
        Log.i(TAG, String.format(Locale.US, "%s: sub-bass %.2f, chroma %s, %d loudness steps in %d ms", id, a.subBassRatio,
                a.chroma != null ? "yes" : "no", a.loudnessCurve != null ? a.loudnessCurve.values.length : 0, SystemClock.elapsedRealtime() - te));

        // the vocal mask over the opening (two windows) and the end (up to three), into the scratch
        // analysis when Apple's made it (rule 5.8: merged below where Apple gives no vocal activity)
        long tv = SystemClock.elapsedRealtime();
        if (need[1]) {
            // (outside the try, as Clear's: never saved without its vocals)
            if (headPcm == null || tailPcm == null) throw new IOException("the decoded audio is gone");
            try {
                java.util.List<Analysis.VocalWindow> vocals = vocalWindows(c, id, starts, headPcm, tailPcm);
                if (vocals != null) {
                    m.vocals = vocals;
                    m.vocalModel = Analysis.VOCAL_MODEL;
                } else a.vocalsMissing = true;
            } catch (Throwable t) {
                fillFailed = failedQuietly(t, fromApple, fillFailed);
                m.vocals.clear();
            }
        }
        tv = SystemClock.elapsedRealtime() - tv;
        if (fromApple) {
            // Apple's fields stay; ours fill only what it gives none of (the key's three together)
            AppleAnalysis.merge(m, a, dur);
            if (fillFailed != null) {
                a.vocalsMissing = true;   // (used now, the gaps tried again next time)
                Log.w(TAG, id + ": our models failed for Apple's gaps (rule 5.8), Apple's fields kept: " + fillFailed);
            }
        }
        Analysis.barPhase(a);
        Log.i(TAG, String.format(Locale.US, "%s: %.1f s, %d Hz | grid %.2f BPM (conf %.2f) from %.2f s, end grid %s | key %s (%.2f) | "
                        + "intro ends %.1f, music ends %.2f | %d vocal windows | download %d ms, decode %d ms, %s %d ms, native %d ms, vocals %d ms",
                id, dur, d.rate, a.bpm, a.gridConfidence, a.firstDownbeatSec,
                a.tailGrid == null ? "none" : String.format(Locale.US, "%.2f BPM (conf %.2f)", a.tailGrid.bpm, a.tailGrid.gridConfidence),
                a.keyName, a.keyConfidence, a.introEndSec, a.contentEndSec, a.vocals.size(), tDl, tDec,
                fromApple ? "Apple check" : "beats", tb, tn, tv));
        return a;
    }

    /**
     * Our models into [m]: Beat This! over the opening and the end when [beats], the key when [key]
     * (Essentia's on the whole song, the native analyser's if that fails). The native analyser runs
     * only for a key Essentia did not give or a grid where Beat This! found none. Answers {when the
     * beats were done, the native analyser's ms (0: not run)}.
     */
    private static long[] models(Context c, String id, Decoded d, double dur, Analysis m, boolean beats, boolean key) throws Exception {
        if (beats) {
            // Beat This! over the opening and the end (59 s each)
            stage(id, "finding the beats", 0.22f);
            m.headBeats = Models.beats(c, monoSpan(d, 0, BEAT_WINDOW_SEC), d.monoRate, 0);
            stage(id, "finding the beats", 0.52f);
            if (dur > BEAT_WINDOW_SEC) {
                double from = dur - BEAT_WINDOW_SEC;
                m.tailBeats = Models.beats(c, monoSpan(d, from, dur), d.monoRate, from);
                // no beats in the last 59 s (a beatless outro): the 59 s before them, so the end grid
                // comes from the last music with a beat (analysis-cases.md "A beat window kept" rule 2)
                if (m.tailBeats == null && from >= BEAT_WINDOW_SEC) {
                    double before = from - BEAT_WINDOW_SEC;
                    m.tailBeats = Models.beats(c, monoSpan(d, before, from), d.monoRate, before);
                }
            } else {
                m.tailBeats = m.headBeats;
            }
        }
        long beatsDone = SystemClock.elapsedRealtime();

        if (nativeRuns(key, beats, m)) stage(id, "finding the key", 0.82f);
        // the key the PC's way (analysis-cases.md "The key": Essentia's KeyExtractor on the whole song
        // at 44.1 kHz), resampled as it is read: whole, it would be the analysis' largest array
        EssentiaKey.Key found = null;
        if (key) {
            try {
                int total = resampledLength(d, EssentiaKey.SR);
                found = EssentiaKey.of(new Pieces((int) PIECE_SEC * EssentiaKey.SR, i -> resamplePiece(d, EssentiaKey.SR, i, total)), total);
            } catch (Throwable t) {
                Log.w(TAG, id + ": key failed", t);
            }
        }
        boolean got = found != null && BeatGrid.camelot(found.name, m);

        // Upstream's native analyser: the key's fallback, and the grid when Beat This! finds none
        long tn = 0;
        JSONObject nat = null;
        if (nativeRuns(key && !got, beats, m)) {
            tn = SystemClock.elapsedRealtime();
            double ar = TrackFeatures.nativeSampleRate();
            nat = new JSONObject(TrackFeatures.nativeAnalyze(resampleMono(d, ar), ar, dur));
            tn = SystemClock.elapsedRealtime() - tn;
        }
        if (key) {
            String nativeKey = nat == null ? null : nat.optString("key", null);
            if (got) {
                m.keyName = found.name;
                m.keyConfidence = Math.max(0, found.strength);
            } else if (BeatGrid.camelot(nativeKey, m)) {
                // with no confidence, so the clash rule ignores it
                m.keyName = nativeKey;
                m.keyConfidence = 0;
            }
            Log.i(TAG, String.format(Locale.US, "%s: key %s (strength %.2f); %s", id, m.keyName, m.keyConfidence,
                    nat == null ? "native analyser not run"
                            : String.format(Locale.US, "native analyser said %s (gap %.3f)", nativeKey, nat.optDouble("keyConfidence", 0))));
        }
        // the grids, only when the beat model ran (a key-only run leaves Apple's alone)
        Analysis.LocalGrid nativeGrid = null;
        if (nat != null) {
            double nb = nat.optDouble("bpm", 0), ni = nat.optDouble("beatInterval", 0), nf = nat.optDouble("firstBeat", Double.NaN);
            if (nb > 0 && ni > 0 && !Double.isNaN(nf)) {
                nativeGrid = new Analysis.LocalGrid();
                nativeGrid.beatIntervalSec = BeatGrid.normalizeInterval(ni);
                nativeGrid.bpm = 60 / nativeGrid.beatIntervalSec;
                nativeGrid.firstDownbeatSec = nf;
                nativeGrid.gridConfidence = Math.max(0, Math.min(1, (nat.optDouble("beatConfidence", 0) - 0.35) / 0.6));
            }
        }
        grids(m, beats, nativeGrid);
        return new long[]{beatsDone, tn};
    }

    /**
     * apple-analysis.md rule 5.8: which of our models run, {beats, vocals, key}. All of them on our own
     * analysis; on Apple's ([fromApple]) only those for the fields it gives none of. A song shorter than
     * one vocal window ([vocalWindows] false) has no vocals for either to give: no vocal model then.
     */
    static boolean[] need(Analysis a, boolean fromApple, double dur, boolean vocalWindows) {
        if (!fromApple) return new boolean[]{true, true, true};
        boolean[] miss = AppleAnalysis.missing(a, dur);
        return new boolean[]{miss[0], miss[1] && vocalWindows, a.keyName == null};
    }

    /**
     * Rule 7 for rule 5.8's fill: our models failing on Apple's analysis ([fromApple]) are only noted,
     * the first why kept ([failed] the one so far), and Apple's fields stay. On our own analysis, or
     * an analysis given up (Superseded), the failure is thrown as it is.
     */
    static String failedQuietly(Throwable t, boolean fromApple, String failed) throws Exception {
        if (!fromApple || t instanceof Superseded) {
            if (t instanceof Exception) throw (Exception) t;
            if (t instanceof Error) throw (Error) t;
            throw new Exception(t);
        }
        return failed != null ? failed : reasonOf(t);
    }

    /**
     * The native analyser runs for the key ([key]: one is wanted and Essentia gave none), or for a
     * grid where Beat This! ran ([beats]) and found no beat track; not otherwise.
     */
    static boolean nativeRuns(boolean key, boolean beats, Analysis m) {
        return key || (beats && (m.headBeats == null || m.tailBeats == null));
    }

    /**
     * The grids into [m] when the beat model ran ([beats]): Beat This!'s, the native analyser's
     * ([nativeGrid], may be null) where it found no beat track. A key-only run leaves them alone, so
     * the native grid never fills a gap in Apple's.
     */
    static void grids(Analysis m, boolean beats, Analysis.LocalGrid nativeGrid) {
        if (!beats) return;
        Analysis.LocalGrid head = m.headBeats != null ? BeatGrid.localGrid(m.headBeats) : nativeGrid;
        if (head != null) {
            m.bpm = head.bpm;
            m.beatIntervalSec = head.beatIntervalSec;
            m.firstDownbeatSec = head.firstDownbeatSec;
            m.gridConfidence = head.gridConfidence;
        }
        m.tailGrid = m.tailBeats != null ? BeatGrid.localGrid(m.tailBeats) : nativeGrid;
    }

    /** A fresh analysis with only what is known before the models. */
    private static Analysis blank(String id, double dur, double contentEndSec) {
        Analysis a = new Analysis();
        a.fileKey = id;
        a.durationSec = dur;
        a.contentEndSec = contentEndSec;
        return a;
    }

    private static float[] monoSpan(Decoded d, double from, double to) {
        int a = (int) Math.max(0, Math.round(from * d.monoRate));
        int b = (int) Math.min(d.monoLength, Math.round(to * d.monoRate));
        float[] out = new float[Math.max(0, b - a)];
        for (int i = 0; i < out.length; i++) out[i] = d.mono[a + i] / 32768f;
        return out;
    }

    /** The mono is resampled this many seconds at a time, with a second of context either side. */
    private static final double PIECE_SEC = 30;

    /** The whole mono's length at [rate]. */
    private static int resampledLength(Decoded d, double rate) {
        return (int) Math.floor(d.monoLength / (double) d.monoRate * rate);
    }

    /** The whole mono at [rate]. */
    private static float[] resampleMono(Decoded d, double rate) {
        double dur = d.monoLength / (double) d.monoRate;
        int total = resampledLength(d, rate);
        float[] out = new float[total];
        for (int i = 0; i * PIECE_SEC < dur; i++) {
            float[] p = resamplePiece(d, rate, i, total);
            if (p.length > 0) System.arraycopy(p, 0, out, (int) Math.round(i * PIECE_SEC * rate), p.length);
        }
        return out;
    }

    /** The mono's piece [i] at [rate], from i * PIECE_SEC on; short where the resampler gave less (silence there). */
    private static float[] resamplePiece(Decoded d, double rate, int i, int total) {
        double s = i * PIECE_SEC, ctxSec = 1, dur = d.monoLength / (double) d.monoRate;
        double a = Math.max(0, s - ctxSec), b = Math.min(dur, s + PIECE_SEC + ctxSec);
        float[] r = MelSpectrogram.nativeResample(monoSpan(d, a, b), d.monoRate, rate);
        int skip = (int) Math.round((s - a) * rate);
        int dst = (int) Math.round(s * rate);
        int n = Math.min(total - dst, (int) Math.round(Math.min(PIECE_SEC, dur - s) * rate));
        n = Math.min(n, r.length - skip);
        return n > 0 ? Arrays.copyOfRange(r, skip, skip + n) : new float[0];
    }

    /**
     * A song made piece by piece as it is read, in order: the piece read last and the one before it
     * are held (a key window reads its second half first, so it steps back over a piece's start).
     */
    static final class Pieces implements EssentiaKey.Samples {
        private final int length;
        private final java.util.function.IntFunction<float[]> load;
        private int next;
        private long start;
        private float[] before, now;

        /** [length]: samples from one piece's start to the next's; a shorter piece is silent after its end. */
        Pieces(int length, java.util.function.IntFunction<float[]> load) {
            this.length = length;
            this.load = load;
            start = -length;
        }

        @Override
        public float at(long s) {
            while (s >= start + length) {
                before = now;
                now = load.apply(next++);
                start += length;
            }
            float[] p = now;
            long k = s - start;
            if (k < 0) {
                p = before;
                k += length;
                if (k < 0 || p == null) throw new IllegalStateException("a sample before the pieces held");
            }
            return k < p.length ? p[(int) k] : 0;
        }
    }
}
