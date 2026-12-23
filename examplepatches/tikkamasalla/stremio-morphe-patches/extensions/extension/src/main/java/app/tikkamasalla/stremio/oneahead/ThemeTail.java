package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader;
import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.DemuxLog;
import app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;
import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * SP-360: a title sequence that goes on after its song. A TelevisionTunes clip can be shorter than the titles as aired (Band of Brothers
 * S1E3, TV 12-22: the clip ends at 136.9 s, the title music at 147.8: 12.9 s of the opening played after the jump). When the sound runs on
 * WITHOUT A PAUSE where the song ends, the same stretch of a neighbour episode is read and compared second by second: the skip then ends where
 * the titles' music pauses, or a second before the first one that differs, at most {@link #MAX_S} after the song.
 *
 * <p>The pause is what keeps story out. Measured 12-22 on the scoreboard's sound: of 147 shows with a true opening 7 go on without a pause; of
 * 107 with neighbour sound 4 repeat a card or a narration of 3 to 6 s after the pause that ends the song: past the opening's marked end.
 *
 * <p>SP-363: what a neighbour proved is kept for the season ({@link Note}: this episode's own sound around that end): a later play compares ITS sound with
 * it and reads no neighbour. TV 12-22 8:10 am, the end came 17.4 s after the need was known (2.4 s of it held back for the player's buffer, 4 s for two
 * links, 8.8 s of decoding and comparing on a background thread), 0.8 s after the jump that had waited for it. So the neighbour is opened at the song's lock.
 *
 * <p>One per head-start window ({@link ThemeLivePrelisten.Window#tail}); all times here are on that window's clock. Fail soft: no answer = the song's end.
 */
final class ThemeTail {
    static final double MIN_S = 3.0, MAX_S = 30.0;
    /** How far past the song the two episodes are compared; after a pause the window is read on this much, to see that they differ. */
    static final double LOOK_S = 45.0, AFTER_PAUSE_S = 6.0;
    /** Sound of both episodes past the first pause that is compared, at most; and what a note holds before the song's end. */
    static final double PAST_PAUSE_S = 10.0, NOTE_BACK_S = 24.0;
    static final double BACK_S = 14.0, NEAR_S = 6.0, PAUSE_DB = 20.0, LAG_PEAK = 0.45;
    static final int IDLE = 0, RUNNING = 1, NONE = 2, PROVEN = 3;
    static final long BUDGET = 40_000_000L, LIFE_MS = 40_000L;
    private static final int SR = ThemeLiveFeed.RAW_SR, FRAME = SR / 4, STEP = SR / 20;

    /** The neighbour episodes' cached rows {url, name, size} by episode id, as the look-ahead asked them ({url, name, "1" = cached, size}) at the stream screen. */
    private static String offeredVid = "";
    private static Map<String, List<String[]>> offered = Collections.emptyMap();

    static synchronized void offer(String vid, Map<String, List<String[]>> rows) {
        if (vid == null || rows == null) return;
        Map<String, List<String[]>> m = new java.util.HashMap<String, List<String[]>>();
        for (Map.Entry<String, List<String[]>> e : rows.entrySet()) {
            List<String[]> l = new ArrayList<String[]>();
            if (e.getValue() != null) for (String[] r : e.getValue()) if (r != null && r.length > 3 && "1".equals(r[2])) l.add(new String[]{r[0], r[1], r[3]});
            m.put(e.getKey(), l);
        }
        offeredVid = vid;
        offered = m;
    }

    static synchronized Map<String, List<String[]>> offeredFor(String vid) { return vid.equals(offeredVid) ? offered : Collections.<String, List<String[]>>emptyMap(); }

    /** One neighbour's sound [from, to) of that file, null = not to be had. The seam of the tests. */
    interface Neighbour {
        float[] read(double from, double to) throws Exception;

        /** Opens the link and reads the file's index, nothing else; false = this file is of no use. Never throws. */
        default boolean warm(double from, double to) { return true; }

        default void close() { }
    }

    interface Neighbours { List<Neighbour> open(String vid, PlaybackGuard guard); }

    static volatile Neighbours forTest;

    volatile int state = IDLE;
    volatile double songEndS = -1, endS;
    private volatile boolean cancelled;
    private double level = Double.NaN, scannedS;
    private boolean started;
    /** Both sounds are in hand: the answer is a second or so of computing away. */
    volatile boolean comparing;
    /** From here on the sound is known to run on to the end: a shorter file of the song that ends after it goes on as well. */
    private volatile double fromS;
    private volatile double pauseS = Double.POSITIVE_INFINITY;

    void cancel() { cancelled = true; }

    /** The reader's question: is sound past the song still wanted (up to {@code edge} is read)? */
    synchronized boolean wants(ThemeLivePrelisten.Window w, double edge) {
        if (songEndS <= 0 || state == NONE || cancelled || edge >= songEndS + LOOK_S) return false;
        return edge < pause(w, edge) + AFTER_PAUSE_S && !(pauseS < songEndS + MIN_S);
    }

    /** The first pause at or after a second before the song's end in the window's sound up to {@code edge}; infinite = none so far. */
    private synchronized double pause(ThemeLivePrelisten.Window w, double edge) {
        if (pauseS < Double.POSITIVE_INFINITY || songEndS <= 0 || edge < songEndS) return pauseS;
        if (Double.isNaN(level)) {
            float[] x = new float[10 * SR];
            if (w.read(songEndS - BACK_S, x, x.length) < x.length) return pauseS;
            level = db(x, 0, x.length);
            scannedS = songEndS - 1.0;
        }
        float[] x = new float[(int) Math.max(0, Math.floor((edge - scannedS) * SR))];
        int n = w.read(scannedS, x, x.length), at = 0;
        for (; at + FRAME <= n; at += STEP) if (db(x, at, FRAME) < level - PAUSE_DB) return pauseS = scannedS + at / (double) SR;
        scannedS += at / (double) SR;
        return pauseS;
    }

    static double db(float[] x, int at, int n) {
        double e = 0;
        for (int i = at; i < at + n; i++) e += x[i] * x[i];
        return 10 * Math.log10(e / n + 1e-12);
    }

    /**
     * Asked every round by whoever matches on the window: {@code end} is where a song of the opening, located for sure or verified
     * whole, ends on the window's clock. Sound that pauses at the song's end settles it at once (19 shows of 20). Never throws.
     */
    synchronized void round(final ThemeLivePrelisten.Window w, double end, final String vid, final File dir, final ThemeLiveStage.Logger log) {
        try {
            if (state != IDLE || cancelled || !(end > BACK_S) || !w.light()) return;
            if (songEndS <= 0) songEndS = end; // the first song located counts: another file of the song ends in the same stretch, or gets no answer
            judge(w);
            if (started) return;
            started = true;
            Thread t = new Thread(new Runnable() { @Override public void run() { work(w, vid, dir, log); } }, "sp360-tail");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable bad) {
            state = NONE;
        }
    }

    /** Does the sound run on without a pause at the song's end? As soon as the window reaches past it. */
    private synchronized void judge(ThemeLivePrelisten.Window w) {
        if (state != IDLE) return;
        double edge = w.edgeS();
        if (pause(w, edge) < songEndS + MIN_S) state = NONE;
        else if (edge >= songEndS + MIN_S + 0.5) state = RUNNING;
        else if (w.stopped() || !w.light()) state = NONE;
    }

    /** Where the song ends, as heard so far; NaN = not located from its first second. */
    static double songEnd(ThemeLive.Out o) {
        if (o.phase != ThemeLive.Phase.LOCATED && o.phase != ThemeLive.Phase.VERIFIED || o.midOff != 0 || !(o.coreEndS > o.coreStartS)) return Double.NaN;
        return o.matchEndS < o.coreEndS ? o.matchEndS : o.coreEndS;
    }

    /** Is the answer still to come? Before the reader has passed the song's end this is not known either. */
    boolean pending(ThemeLivePrelisten.Window w) {
        return state == RUNNING || state == IDLE && songEndS > 0 && !w.stopped() && w.light();
    }

    /** The opening's end for a skip that would end at {@code e}, the song's end less its 2 s trim, on the window's clock; NaN = the song's. */
    double endFor(double e) {
        return state == PROVEN && e < endS && e + OneAheadThemeMatcher.TRIM_S >= Math.min(fromS, songEndS - 1.0) ? endS : Double.NaN;
    }

    private void work(final ThemeLivePrelisten.Window w, String vid, File dir, ThemeLiveStage.Logger log) {
        final long t0 = System.currentTimeMillis();
        final long[] since = {t0, 0, 0}; // {the need's clock, ms opening, ms reading}
        String why = "no-neighbour", by = "neighbour";
        double best = 0, same = 0, low = 0;
        List<Neighbour> nbs = null;
        try {
            try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
            PlaybackGuard g = new PlaybackGuard() {
                @Override public boolean shouldPause() { return false; } // a megabyte or so, while the head start reads 240 s of the playing file
                @Override public boolean isCancelled() {
                    return cancelled || state == ThemeTail.NONE || w.discarded() || System.currentTimeMillis() - since[0] > LIFE_MS || HeapGate.belowFloor();
                }
            };
            double e = songEndS;
            Note note = note(dir, vid);
            if (note == null) { // nothing known of this season: a neighbour is opened while the head start still reads up to the song's end
                nbs = streams(vid, w.readLang(), g);
                for (Neighbour nb : nbs) if (g.isCancelled() || nb.warm(e - BACK_S, e + LOOK_S)) break;
                since[1] = System.currentTimeMillis() - t0;
            }
            while (state == IDLE && !g.isCancelled()) {
                judge(w);
                if (state == IDLE) Thread.sleep(15);
            }
            if (state != RUNNING) {
                if (note == null && pauseS < e + MIN_S) keep(dir, vid, new float[0], 0, 0);
                return;
            }
            since[0] = System.currentTimeMillis();
            try { OneAheadAndroid.jumpWaits(); } catch (Throwable ignored) { /* PC tests */ }
            if (note != null && note.pcm.length > 0) {
                float[] a = own(w, g);
                comparing = true;
                double p = pause(w, w.edgeS()) - (e - BACK_S);
                double[] r = goesOn(a, note.pcm, p, Double.MAX_VALUE);
                if (Double.isNaN(r[0])) why = "note-other-place";
                else { // no further than the note's own end, which two episodes proved, and only as far as this sound is the same
                    double end = Math.min(Math.min(note.endS + r[2], p), Math.min(r[1] - 1.0, BACK_S + MAX_S));
                    same = r[1] + e - BACK_S;
                    low = r[3];
                    if (end >= BACK_S + MIN_S) { best = end + e - BACK_S; by = "note-" + note.vid; } else why = "differs-from-note";
                }
            }
            if (same <= 0 && nbs == null) nbs = streams(vid, w.readLang(), g);
            // the titles mostly stand at the same place in the next episode; else (a cold open) its whole beginning is searched
            search:
            for (int whole = 0; whole < 2 && same <= 0; whole++) {
                for (Neighbour nb : nbs) {
                    comparing = false;
                    if (g.isCancelled()) { why = "late"; break search; }
                    long r0 = System.currentTimeMillis();
                    float[] b;
                    try {
                        double to = whole == 0 ? Math.min(e + LOOK_S, pause(w, w.edgeS()) + PAST_PAUSE_S + NEAR_S) : e + LOOK_S + 90;
                        b = nb.read(whole == 0 ? e - BACK_S : 0, to);
                    } catch (Exception gone) { why = "read-fail-" + gone.getClass().getSimpleName(); continue; }
                    if (b == null) { why = "read-fail"; continue; }
                    since[2] += System.currentTimeMillis() - r0;
                    comparing = whole == 0;
                    float[] a = own(w, g);
                    if (a.length < (int) ((BACK_S + MIN_S) * SR)) { why = "own-sound"; break search; }
                    double[] r = goesOn(a, b, pause(w, w.edgeS()) - (e - BACK_S), whole == 0 ? BACK_S + NEAR_S : Double.MAX_VALUE);
                    if (Double.isNaN(r[0])) { why = "other-place"; continue; }
                    same = Math.max(same, r[1] + e - BACK_S);
                    low = r[3];
                    if (r[0] >= BACK_S + MIN_S) { best = r[0] + e - BACK_S; break search; }
                    why = r[0] < 0 ? "no-difference" : "differs";
                }
            }
            if (best > 0) {
                fromS = Math.max(low, lastPause(w, e)) + e - BACK_S;
                endS = best;
                state = PROVEN;
            }
        } catch (Throwable bad) {
            why = "error-" + bad.getClass().getSimpleName();
        } finally {
            boolean said = state == RUNNING || state == PROVEN;
            if (state != PROVEN) state = NONE;
            comparing = false;
            if (nbs != null) for (Neighbour nb : nbs) nb.close();
            long now = System.currentTimeMillis();
            if (said) log.line("theme-live vid=" + vid + " sp360 after the song " + (state == PROVEN ? "goes on end=" + r2(endS) + " by=" + by : "nothing why=" + why) + " song_end=" + r2(songEndS)
                    + " same_to=" + (same > 0 ? r2(same) : "-") + " pause=" + (pauseS < Double.POSITIVE_INFINITY ? r2(pauseS) : "-") + " ms=" + (now - since[0])
                    + " open_ms=" + since[1] + " read_ms=" + since[2] + " lock_ms=" + (now - t0) + " files=" + nbs);
        }
        if (state == PROVEN && "neighbour".equals(by)) {
            double from = Math.max(0, songEndS - NOTE_BACK_S);
            float[] x = new float[(int) ((Math.min(w.edgeS(), endS + AFTER_PAUSE_S) - from) * SR)];
            boolean kept = w.read(from, x, x.length) == x.length && keep(dir, vid, x, endS - from, endS - songEndS);
            log.line("theme-live vid=" + vid + " sp363 season note " + (kept ? "kept" : "not kept") + " past_song=" + r2(endS - songEndS));
        }
    }

    /** This episode's sound from {@link #BACK_S} before the song's end on, once the window has read what the comparison wants. */
    private float[] own(ThemeLivePrelisten.Window w, PlaybackGuard g) throws InterruptedException {
        while (!g.isCancelled() && !w.stopped() && wants(w, w.edgeS())) Thread.sleep(15);
        double edge = w.edgeS(), to = Math.min(Math.min(edge, songEndS + LOOK_S), pause(w, edge) + PAST_PAUSE_S);
        float[] a = new float[(int) Math.max(0, Math.floor((to - (songEndS - BACK_S)) * SR))];
        return w.read(songEndS - BACK_S, a, a.length) < a.length ? new float[0] : a;
    }

    /** The end of the last pause in the song's last 12 s, seconds after {@link #BACK_S} before its end. */
    private double lastPause(ThemeLivePrelisten.Window w, double e) {
        float[] x = new float[(int) (BACK_S - 1) * SR];
        double at = 2.0;
        int n = w.read(e - BACK_S, x, x.length);
        for (int i = 2 * SR; i + FRAME <= n; i += STEP) if (db(x, i, FRAME) < level - PAUSE_DB) at = (i + FRAME) / (double) SR;
        return at;
    }

    /** SP-363: what the season knows: an episode's sound around the end of its titles, and that end in it; no sound = its titles end with the song. */
    static final class Note {
        final String vid;
        final float[] pcm;
        final double endS, pastS;
        Note(String vid, float[] pcm, double endS, double pastS) { this.vid = vid; this.pcm = pcm; this.endS = endS; this.pastS = pastS; }
    }

    private static final int NOTE_MAGIC = 0x54334e31;

    static File noteFile(File dir, String vid) {
        int c = vid == null ? -1 : vid.lastIndexOf(':');
        return dir == null || c <= 0 ? null : new File(dir, "themes/tail-" + vid.substring(0, c).replaceAll("[^A-Za-z0-9]", "_") + ".pcm");
    }

    /** The season's note, null = none (or not readable). */
    static synchronized Note note(File dir, String vid) {
        try {
            File f = noteFile(dir, vid);
            if (f == null || !f.isFile() || f.length() > 2_000_000L) return null;
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(Files.readAllBytes(f.toPath())));
            if (in.readInt() != NOTE_MAGIC) return null;
            Note n = new Note(in.readUTF(), new float[in.readInt()], in.readDouble(), in.readDouble());
            for (int i = 0; i < n.pcm.length; i++) n.pcm[i] = in.readShort() / 32768f;
            return n;
        } catch (Throwable bad) {
            return null;
        }
    }

    /** Never a shorter end, or none, over a longer one. */
    static synchronized boolean keep(File dir, String vid, float[] pcm, double endS, double pastS) {
        try {
            File f = noteFile(dir, vid);
            Note was = note(dir, vid);
            if (f == null || was != null && was.pastS >= pastS) return false;
            f.getParentFile().mkdirs();
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            DataOutputStream o = new DataOutputStream(b);
            o.writeInt(NOTE_MAGIC);
            o.writeUTF(vid);
            o.writeInt(pcm.length);
            o.writeDouble(endS);
            o.writeDouble(pastS);
            for (float v : pcm) o.writeShort((short) Math.max(-32768, Math.min(32767, Math.round(v * 32768f))));
            File tmp = new File(f.getPath() + ".tmp");
            Files.write(tmp.toPath(), b.toByteArray());
            return tmp.renameTo(f) || f.delete() && tmp.renameTo(f);
        } catch (Throwable bad) {
            return false;
        }
    }

    /**
     * {@code own}: this episode from {@link #BACK_S} before the song's end on; {@code nb}: a neighbour; {@code pause}: the first pause of {@code own}.
     * {end, first second that differs, own less neighbour, where the same sound begins}, seconds into {@code own}: ten of the song's last seconds give the
     * place, then every second is compared. The place is looked for in the neighbour's first {@code within} seconds. The end is NaN when the
     * place is not found, -1 when no second after the song differs: that may be the same episode. Pure.
     */
    static double[] goesOn(float[] own, float[] nb, double pause, double within) {
        double[] none = {Double.NaN, 0, 0, 0};
        final int lead = 2, song = (int) BACK_S - 4 - lead; // from 12 s before the song's end on; the last four of its seconds must be the same
        if (own.length < ((int) BACK_S + 1) * SR || nb.length < 11 * SR) return none;
        Correlator c = new Correlator();
        float[] t = Arrays.copyOfRange(own, lead * SR, 12 * SR);
        Correlator.Lag[] l = c.topLags(c.spec(Track.build(0, t, 32), null), c.spec(Track.build(0, within * SR < nb.length ? Arrays.copyOf(nb, (int) (within * SR)) : nb, 32), null), 1, 7 * SR);
        if (l.length == 0 || l[0].peak < LAG_PEAK) return none;
        double offset = lead + l[0].lag / (double) SR; // own = neighbour + offset
        int b0 = (int) Math.max(0, (lead - offset - 3) * SR), b1 = (int) Math.min(nb.length, own.length + (3 - offset) * SR);
        boolean[] same = ThemeLiveStage.Job.sameSound(Arrays.copyOfRange(own, lead * SR, own.length), lead, Arrays.copyOfRange(nb, b0, b1), b0 / (double) SR, offset, 0);
        int n = song, low = 0;
        for (int s = 0; s < song; s++) if (!same[s]) low = s + 1;
        while (n < same.length && same[n] && (lead + n + 1 - offset) * SR <= nb.length) n++;
        if (n < song + 4) return none; // not even the song's last seconds
        double to = lead + n;
        if (n == same.length || (to + 1 - offset) * SR > nb.length) return new double[]{-1, to, offset, lead + low};
        // the cut may lie inside the last second that still matched
        return new double[]{Math.min(Math.min(pause, to - 1), BACK_S + MAX_S), to, offset, lead + low};
    }

    /** Light, cached copies of the two nearest neighbour episodes: the stand-in picker's own rules; never one named as this episode. */
    static List<String[]> pick(String vid, String lang, Map<String, List<String[]>> rows) {
        List<String[]> out = new ArrayList<String[]>();
        final int[] me = OneAheadSmallRef.episodeOf(vid);
        if (me == null) return out;
        List<String> eps = new ArrayList<String>(rows.keySet());
        for (java.util.Iterator<String> i = eps.iterator(); i.hasNext(); ) {
            int[] x = OneAheadSmallRef.episodeOf(i.next());
            if (x == null || x[0] != me[0] || x[1] == me[1]) i.remove();
        }
        Collections.sort(eps, new java.util.Comparator<String>() {
            @Override public int compare(String a, String b) { return Integer.compare(far(a), far(b)); }
            private int far(String s) { int d = OneAheadSmallRef.episodeOf(s)[1] - me[1]; return d > 0 ? 2 * d : 1 - 2 * d; }
        });
        for (String ep : eps) {
            if (out.size() >= 2) break;
            int want = OneAheadSmallRef.episodeOf(ep)[1];
            for (String[] r : ThemeLivePrelisten.sp220Plan(Long.MAX_VALUE, rows.get(ep), "", 100_000_000_000L, 2400, lang)) {
                int[] named = OneAheadSmallRef.nameEpisode(r[1]);
                if (named == null || named[1] != want || OneAheadGate.unsupportedContainerName(r[1])) continue;
                out.add(r);
                break;
            }
        }
        return out;
    }

    private static List<Neighbour> streams(String vid, String lang, PlaybackGuard guard) {
        if (forTest != null) return forTest.open(vid, guard);
        List<Neighbour> out = new ArrayList<Neighbour>();
        for (String[] row : pick(vid, lang, offeredFor(vid))) out.add(new Link(row[0], lang, guard));
        return out;
    }

    /** One neighbour's file: opened once, its link let go between the index and the sound. */
    private static final class Link implements Neighbour {
        private final String url, lang;
        private final PlaybackGuard guard;
        private AudioWindowReader r;
        private HttpRangeSource s;
        private boolean bad;
        private String state = "-";
        Link(String url, String lang, PlaybackGuard guard) { this.url = url; this.lang = lang; this.guard = guard; }

        @Override public boolean warm(double from, double to) {
            if (r != null || bad) return !bad;
            bad = true;
            try {
                if (!HeapGate.fits(HeapGate.FETCH_BYTES)) return false;
                s = OneAheadAndroid.source(url, guard, new ByteBudget(BUDGET), OneAheadPlanner.PACE_INTERNAL_BPS);
                s.sp67bTarget = true; // the playing episode's jump waits for it
                DemuxLog quiet = new DemuxLog() { @Override public void log(String m) { } };
                r = new AudioWindowReader(s, OneAheadAndroid.decoders(quiet), guard, new ByteBudget(Long.MAX_VALUE), SR, quiet);
                r.setFastDecimation(true);
                r.tracks();
                r.prepare(new TrackChooser.Request(lang, 0));
                long price = r.estimateBytes(new double[][]{{from, end(to)}});
                bad = price <= 0 || price > BUDGET;
                state = "kb=" + price / 1000;
                s.idle();
            } catch (Throwable gone) { // the next file
                state = gone instanceof DemuxException ? String.valueOf(((DemuxException) gone).kind) : gone.getClass().getSimpleName();
            }
            if (bad) close();
            return !bad;
        }

        private double end(double to) { return Math.min(to, r.statedDurationSec() > 0 ? r.statedDurationSec() : to); }

        @Override public float[] read(double from, double to) throws Exception {
            if (!warm(from, to)) return null;
            ThemeLiveStage.AheadWin win = new ThemeLiveStage.AheadWin(from, end(to));
            r.read(from, end(to), win);
            s.idle();
            return win.gap ? null : Arrays.copyOf(win.pcm, win.len);
        }

        @Override public String toString() { return state; } // never the link

        @Override public void close() {
            try { if (r != null) r.release(); } catch (Throwable ignored) { }
            try { if (s != null) s.idle(); } catch (Throwable ignored) { }
        }
    }

    private static double r2(double v) { return Math.round(v * 100.0) / 100.0; }
}
