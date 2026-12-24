package app.ayham.extension.music.automix;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * "Analyse the queue" (analyse-queue.md): every song in the queue and the rest of the playlist it
 * plays from analysed and saved, one at a time, so Best Mix (best-mix.md rule 3) and the mixes have
 * our own analysis for all of them. Started and stopped only from the Automix overview's button.
 */
public final class AnalyseQueue {
    private static final String TAG = "AyhamAnalyseQueue";
    /** Rule 3: one song's download and analysis, at most. */
    static final long DOWNLOAD_MS = 120_000, ANALYSIS_MS = 300_000;
    /** Rule 4: the rest between two songs that were downloaded. */
    static final long GAP_MS = 2000;
    /** Rule 5: how often a mix is checked for its end. */
    static final long QUIET_POLL_MS = 1000;

    private AnalyseQueue() {
    }

    /** What a run needs from the app (the phone's in [Phone], fakes in the tests). */
    interface Host {
        boolean enabled();

        /** Rule 5: a mix is being built, armed or playing. */
        boolean mixPlaying();

        /** Rule 2: "saved" (analysed before), "tooLong" (marked too long), or null. */
        String known(String id);

        /** Rule 3: the song's audio in the action's own slot (or the mix's own copy); throws when it can't be had. */
        File download(String id) throws Exception;

        /** Rule 3, 5: the song analysed at the end of the analyser's line: "done", "tooLong", "stopped" or "failed" (waits at most [waitMs]). */
        String analyse(String id, File file, long waitMs) throws Exception;

        /** Rule 3: the slot emptied: of [file] (a song not analysed after all), or of all but the songs still in the analyser's line (null: the run's end). */
        void release(File file);

        void sleep(long ms) throws InterruptedException;
    }

    /** A run's counts (rule 7). */
    static final class State {
        volatile boolean running, stop, stopped;
        int total, checked, analysed, before, failed, tooLong;
        /** While it runs: why it waits ("waiting for the mix to end"), else "". */
        String note = "";
        /** Why it stopped on its own ("Automix v2 is off"), or null. */
        String why;
    }

    private static volatile State state;
    private static volatile String line;
    /** The overview's queue row hears each new line (on the main thread). */
    public static volatile Consumer<String> noted;

    /** Rule 6: a run is going on. */
    public static boolean running() {
        State s = state;
        return s != null && s.running;
    }

    /** Rule 6: a stop was asked and the song being analysed is still finishing. */
    public static boolean stopping() {
        State s = state;
        return s != null && s.running && s.stop;
    }

    /** Rule 7: the last line (shown again when the overview opens during a run), or null. */
    public static String note() {
        return line;
    }

    /**
     * Rule 1: the playing song, the songs after it in the queue, then the rest of the playlist it
     * plays from, each once, in that order. [notPlayable]: songs YouTube Music can't play here (greyed
     * out in the playlist), left out, the playing one aside. [playlist] null: the queue alone.
     */
    static List<String> songs(String current, List<String> after, List<String> playlist, Set<String> notPlayable) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        if (current != null && !current.isEmpty()) out.add(current);
        List<String> rest = new ArrayList<>();
        if (after != null) rest.addAll(after);
        if (playlist != null) rest.addAll(playlist);
        for (String id : rest) {
            if (id == null || id.isEmpty()) continue;
            if (notPlayable != null && notPlayable.contains(id)) continue;
            out.add(id);
        }
        return new ArrayList<>(out);
    }

    /** Rule 7: the queue row's note. */
    static String text(State s) {
        List<String> parts = new ArrayList<>();
        parts.add(s.checked + " / " + s.total);
        if (s.analysed > 0) parts.add(s.analysed + " analysed now");
        if (s.before > 0) parts.add(s.before + " analysed before");
        if (s.failed > 0) parts.add(s.failed + " failed");
        if (s.tooLong > 0) parts.add(s.tooLong + " too long");
        String head = s.running ? (s.stop ? "Stopping" : "Analysing the queue") : s.stopped ? "Analysis stopped" : "Queue analysed";
        String tail = s.running && !s.note.isEmpty() ? " (" + s.note + ")" : !s.running && s.why != null ? " (" + s.why + ")" : "";
        return head + ": " + String.join(", ", parts) + tail + ".";
    }

    /**
     * Rules 2-5 over [ids], one at a time; [tell] hears the counts after each change. Returns when
     * the run ends (every song checked, stopped, or Automix turned off).
     */
    static void run(State s, List<String> ids, Host h, Consumer<State> tell, long downloadMs, long analysisMs, long gapMs) {
        // (a thread per download: one that timed out may still hang on, and must not hold up the next)
        ExecutorService dl = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "AyhamAnalyseQueue-dl");
            t.setDaemon(true);
            return t;
        });
        try {
            for (String id : ids) {
                if (s.stop) break;
                if (!h.enabled()) {
                    s.why = "Automix v2 is off";
                    break;
                }
                // rule 2: a song analysed before, or marked too long, is only counted
                String known = h.known(id);
                if ("tooLong".equals(known) || "saved".equals(known)) {
                    if ("tooLong".equals(known)) s.tooLong++;
                    else s.before++;
                    s.checked++;
                    tell.accept(s);
                    continue;
                }
                if (!quiet(s, h, tell)) break;
                // rule 3: the download, 2 minutes at most
                File file = null;
                Future<File> f = dl.submit(() -> h.download(id));
                try {
                    file = f.get(downloadMs, TimeUnit.MILLISECONDS);
                } catch (java.util.concurrent.TimeoutException e) {
                    f.cancel(true);
                    Log.i(TAG, "Analyse the queue: download of " + id + " failed: timed out");
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable c = e.getCause() != null ? e.getCause() : e;
                    // (the class only: a network error's message can carry hosts or parts of the answer)
                    Log.i(TAG, "Analyse the queue: download of " + id + " failed: " + c.getClass().getSimpleName());
                }
                String outcome = "failed";
                if (file != null) {
                    // rule 5: an analysis waits for a mix to end too
                    if (!quiet(s, h, tell)) {
                        h.release(file);
                        break;
                    }
                    outcome = h.analyse(id, file, analysisMs);
                }
                if ("stopped".equals(outcome)) {
                    if (!h.enabled()) s.why = "Automix v2 is off";
                    break;
                }
                if ("done".equals(outcome)) s.analysed++;
                else if ("tooLong".equals(outcome)) s.tooLong++;
                else s.failed++;
                s.checked++;
                tell.accept(s);
                // rule 4: a short rest between two songs that were downloaded
                h.sleep(gapMs);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Throwable t) {
            Log.w(TAG, "Analyse the queue failed", t);
            s.why = "something went wrong";
        } finally {
            dl.shutdownNow();
            h.release(null);
            // Automix turned off while the last song was analysed: stopped, not "Queue analysed" (rule 7)
            if (s.why == null && !s.stop && !h.enabled()) s.why = "Automix v2 is off";
            s.stopped = s.stop || s.why != null;
            s.running = false;
            s.note = "";
            Log.i(TAG, "Analyse the queue " + (s.stopped ? "stopped" : "finished") + (s.why != null ? " (" + s.why + ")" : "") + ": " + s.checked + " of "
                    + s.total + " checked, " + s.analysed + " analysed now, " + s.before + " analysed before, " + s.failed + " failed, " + s.tooLong + " too long");
            tell.accept(s);
        }
    }

    /** Rule 5: waits while a mix is playing; false when the run stops meanwhile (or Automix goes off). */
    private static boolean quiet(State s, Host h, Consumer<State> tell) throws InterruptedException {
        boolean said = false;
        while (h.mixPlaying() && !s.stop && h.enabled()) {
            if (!said) {
                s.note = "waiting for the mix to end";
                tell.accept(s);
                said = true;
            }
            h.sleep(QUIET_POLL_MS);
        }
        if (said) {
            s.note = "";
            tell.accept(s);
        }
        if (!h.enabled()) s.why = "Automix v2 is off";
        return !s.stop && h.enabled();
    }

    // ---------------------------------------------------------------------------------------------
    // The button (rule 6)

    /** Rule 6: the overview's button: starts a run, or asks the running one to stop. [done] gets a refusal, on the main thread. */
    public static void press(Consumer<String> done) {
        State s = state;
        if (s != null && s.running) {
            s.stop = true;
            say(text(s));
            return;
        }
        if (!Automix.enabled()) {
            done.accept("Not analysed: Automix v2 is off.");
            return;
        }
        Context c = Automix.context();
        if (c == null) {
            done.accept("Not analysed: start a song in YouTube Music first.");
            return;
        }
        State fresh = new State();
        fresh.running = true;
        state = fresh;
        say("Reading the queue…");
        String list = QueueOrder.playlist();
        QueueOrder.queueSongs((queue, names) -> {
            try {
                if (queue == null || queue.isEmpty()) {
                    fresh.running = false;
                    say("Not analysed: YouTube Music's queue isn't ready.");
                    return;
                }
                // rule 1: the playlist's own pages give the rest; greyed out there: not playable here
                Map<String, String[]> listed = new HashMap<>(names);
                Set<String> notPlayable = new HashSet<>();
                List<String> pages = PlaylistSongs.fetch(list, listed, notPlayable, -1);
                List<String> ids = songs(queue.get(0), queue.subList(1, queue.size()), pages, notPlayable);
                fresh.total = ids.size();
                Log.i(TAG, "Analyse the queue: " + ids.size() + " songs (" + (queue.size() - 1) + " after the playing one in the queue, "
                        + (pages == null ? (PlaylistSongs.listed(list) ? "the playlist's pages not read" : "no playlist with an end") : pages.size() + " in the playlist")
                        + ", " + notPlayable.size() + " not playable here left out)");
                say(text(fresh));
                run(fresh, ids, new Phone(c, listed), st -> say(text(st)), DOWNLOAD_MS, ANALYSIS_MS, GAP_MS);
            } catch (Throwable t) {
                Log.w(TAG, "Analyse the queue failed", t);
                fresh.running = false;
                say("Not analysed: something went wrong.");
            }
        });
    }

    private static void say(String l) {
        line = l;
        android.os.Handler h = main();
        Runnable r = () -> {
            Consumer<String> n = noted;
            if (n != null) n.accept(l);
        };
        if (h != null) h.post(r);
    }

    private static android.os.Handler main;

    private static synchronized android.os.Handler main() {
        if (main == null) {
            android.os.Looper l = android.os.Looper.getMainLooper();
            if (l != null) main = new android.os.Handler(l);
        }
        return main;
    }

    /** The phone's side: Automix's switch and mixes, the saved analyses, the slot, and the analyser's line. */
    private static final class Phone implements Host {
        final Context c;
        final Map<String, String[]> names;

        Phone(Context c, Map<String, String[]> names) {
            this.c = c;
            this.names = names;
        }

        @Override
        public boolean enabled() {
            return Automix.enabled();
        }

        @Override
        public boolean mixPlaying() {
            return Automix.mixAhead();
        }

        @Override
        public String known(String id) {
            // marked too long in this run of the app, or before it restarted (Analyzer's marks): not downloaded again
            if (Analyzer.tooLong(c, id)) return "tooLong";
            Analysis a = Analyzer.saved(c, id);
            return a != null && !a.stub && a.durationSec > 0 ? "saved" : null;
        }

        @Override
        public File download(String id) throws Exception {
            // the mix's own copy when it is there; else a slot of its own (one song), emptied first
            File own = StreamDeck.fileOf(c, id);
            if (own != null) return own;
            Analyzer.emptySlot(c);
            return app.ayham.extension.music.features.AudioStream.download(Analyzer.slotDir(c), id);
        }

        @Override
        public String analyse(String id, File file, long waitMs) throws Exception {
            Analyzer.Batch b = Analyzer.requestBatch(c, id, file, Analyzer.inSlot(c, file), names.get(id));
            if (!b.done.await(waitMs, TimeUnit.MILLISECONDS)) {
                Log.i(TAG, "Analyse the queue: analysis of " + id + " failed: timed out");
                return "failed";
            }
            return b.outcome;
        }

        @Override
        public void release(File file) {
            if (file == null) Analyzer.emptySlot(c);
            else if (Analyzer.inSlot(c, file)) //noinspection ResultOfMethodCallIgnored
                file.delete();
        }

        @Override
        public void sleep(long ms) throws InterruptedException {
            Thread.sleep(ms);
        }
    }
}
