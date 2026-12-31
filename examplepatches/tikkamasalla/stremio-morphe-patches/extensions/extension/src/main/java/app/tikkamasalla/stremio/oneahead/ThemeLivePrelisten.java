package app.tikkamasalla.stremio.oneahead;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * SP-145: the head start. Between the stream pick and the first picture the player loads no sound for several
 * seconds (round ZTq on the TV: pick 12:12:49, the file's chapters read by 12:12:50, first picture 12:12:56), and the
 * listener can only hear what the player has loaded, so a stored theme song was located 4-7 s after the first
 * picture. This reader takes the episode's first sound from the stream itself during that wait. The theme stage
 * matches the stored song against it with matchers of their own (the two sources are never joined), so a remembered
 * opening can be known at about the first picture.
 *
 * <p>One file at a time. The stage steers the reader ({@link Window#limitTo}, {@link Window#stop}); by itself it
 * ends at {@link #MAX_S} of sound, at {@link #CAP_BYTES}, at a hole in the sound, when nobody adopted it within
 * {@link #UNADOPTED_MS}, or when another file starts. Fail soft everywhere: without it the listener path is as before.
 */
public final class ThemeLivePrelisten {
    /** Sound kept at most. A song that starts later than this minus its lock length is the listener's, as before. */
    public static final double MAX_S = 130.0;
    /** SP-347: sound kept at most from ANOTHER copy (light, so it costs little): a song running past {@link #MAX_S} is
     *  heard whole (Band of Brothers, 6-137 s). The stage's limit (the song's end) stops it sooner. At RAW_SR 4 kHz and
     *  4 bytes a sample 240 s hold 3.84 MB (130 s: 2.08 MB). */
    public static final double STANDIN_MAX_S = 240.0;
    /** Header-only refusals (duration/language/price) cost ~64-150 KB each; allow trying up
     *  to 6 lighter copies (bounded by 4 MB total refused bytes and 2 open-fails) so mismatched-cut
     *  HDTV/untagged rips do not abort before reaching a duration+language matching Blu-ray copy. */
    static final int STANDIN_MAX_TRIES = 6;
    static final double STANDIN_REFUSED_MB_CAP = 4.0;
    /** SP-347: a direct read of the playing file is judged once, this long after its first sound ... */
    static final long SLOW_AFTER_MS = 3000L;
    /** ... and counts as slow under this many seconds of sound per second. Recorder 11-29..12-18: direct reads gained
     *  1.2-14.8 s/s whatever the file's bytes per second (Band of Brothers, 1.8 MB/s MP4: 2.9-3.4; a 0.65 MB/s MKV: 2.3-2.9),
     *  stand-in reads 13-52 s/s; a direct read under 4 s/s nearly always ended 'listener-faster' or 'overtaken'. */
    static final double SLOW_RATE = 4.0;
    /** Bytes read at most for one file (a 4K file carries about 1.6 MB per second of sound). */
    public static final long CAP_BYTES = 220_000_000L;
    /** SP-149c: the cap on bytes really fetched for a file whose span is PRICED over {@link #CAP_BYTES} (the
     *  estimate counts the video too; such a file was refused outright before). Audio alone costs 0.2 to 5 MB per
     *  30 s on the TV, FLAC about 8 MB; a reader that cannot step over the video stops here instead of pulling
     *  220 MB beside the player's own download. */
    public static final long OVER_CAP_BYTES = 64_000_000L;
    /** SP-149c step 2: a file priced over the cap whose video the reader cannot step over shows it within seconds:
     *  the bytes fetched per second of SOUND are the file's whole bitrate (Odd Taxi S1E2 on the TV, 12-11: 63.6 MB
     *  for 12.3 s of sound, and the first picture came about 3 s later than on the runs without the read), where
     *  audio alone costs 0.1 to 0.3 MB per second of sound (1.2 MB for 7.1 24-bit PCM). Judged from
     *  {@link #DENSE_MIN_SOUND_S} of sound and {@link #DENSE_MIN_BYTES} on; the read then ends with why=dense. */
    public static final long DENSE_MIN_BYTES = 8_000_000L;
    public static final long DENSE_BYTES_PER_S = 1_500_000L;
    public static final double DENSE_MIN_SOUND_S = 2.0;

    /** SP-149c step 2: true when a read of {@code soundS} seconds of sound cost so many bytes that the video was
     *  fetched with it. Package-private for its self test. */
    static boolean sp149cDense(long fetchedBytes, double soundS) {
        return soundS >= DENSE_MIN_SOUND_S && fetchedBytes >= DENSE_MIN_BYTES
                && fetchedBytes > (long) (DENSE_BYTES_PER_S * soundS);
    }
    /** SP-347: a direct read judged {@code sinceFirstSoundMs} after its first sound with {@code soundS} in hand: 1 slow (go to a
     *  light copy), -1 fast enough (stays), 0 not judged yet. Pure. */
    static int sp347Verdict(long sinceFirstSoundMs, double soundS) {
        if (sinceFirstSoundMs < SLOW_AFTER_MS) return 0;
        return soundS < SLOW_RATE * sinceFirstSoundMs / 1000.0 ? 1 : -1;
    }

    /** SP-359: a direct read costs next to nothing up to this many bytes per second of sound (sound alone: 0.1 to 0.3 MB, see above). */
    static final double CHEAP_BYTES_PER_S = 300_000;

    /**
     * SP-359: the playing file itself is read on past {@link #MAX_S} when the read planner's own estimate for {@code sec} seconds
     * ({@code planned} = {bytes, seconds}, null = no plan) is sound alone and as fast as a direct read has to be ({@link #SLOW_RATE}). Pure.
     */
    static boolean cheapFar(double[] planned, double sec) {
        return planned != null && planned[0] > 0 && planned[0] <= CHEAP_BYTES_PER_S * sec && sec >= SLOW_RATE * planned[1];
    }

    /**
     * SP-359: a direct read planned as cheap is not ({@code bytes} fetched for {@code soundS} s of sound): the server refused many ranges, the
     * index was wrong. One batch of sound (4 MB) or two may be ahead of what was heard. Pure.
     */
    static boolean farCost(long bytes, double soundS) { return bytes > DENSE_MIN_BYTES + (long) (CHEAP_BYTES_PER_S * soundS); }

    /** A reader no stage job took over within this time stops (the show has no theme, or the stage is off). */
    public static final long UNADOPTED_MS = 20_000L;
    /** The file's first sound may carry a time stamp up to this far from zero (a late first block, a track delay). */
    public static final double FIRST_MAX_S = 3.0;
    /** The pre-matcher starts once this much sound is in hand. */
    static final double MATCH_MIN_S = 1.0;
    /** How long a job waits for the pre-matcher to leave its current step before it makes matchers of its own. */
    static volatile long handOverMs = 4000L;
    /** No pacing before the player loads: nothing else is on the link yet. */
    static final long PACE_BPS = 60_000_000L;

    private ThemeLivePrelisten() { }

    /** The sound read so far: one unbroken stretch from the file's first sound. Written by the reader thread, read by the stage. */
    public static final class Window implements app.tikkamasalla.stremio.oneahead.demux.PcmSink, ThemeLiveFeed.Source {
        private float[] pcm = new float[ThemeLiveFeed.RAW_SR * 40];
        private int len, first = -1;
        private long nextPtsUs = Long.MIN_VALUE;
        /** Time stamp of the first block the reader delivered, taken or refused (for the log). */
        volatile long firstPtsUs = Long.MIN_VALUE;
        private volatile double limitS = MAX_S;
        private volatile boolean limited, stopped, adopted, paused, discarded, dropped;
        /** The connection the reader is on, so that a stop ends an open request at once. */
        volatile app.tikkamasalla.stremio.oneahead.demux.RangeSource activeSrc;
        /** The reader ended by itself with everything it was asked for (not cut short by a stop). */
        volatile boolean complete;
        private volatile String stopWhy = "";
        final long startedMs = System.currentTimeMillis();
        volatile long firstSoundMs = -1, endedMs = -1;
        /** Matchers that work on this window before a stage job exists (song id to feed): the pre-matcher thread's until hand-over. */
        private final Map<String, ThemeLiveFeed> feeds = new LinkedHashMap<String, ThemeLiveFeed>();
        private volatile boolean handed;
        volatile Thread matcher;
        /**
         * SP-145c: the audio track the reader decodes in THIS file: its language (normalized; "" = the track has no
         * language tag), its channels, how many audio tracks of the file share that language, and whether the reader
         * has chosen at all (an untagged track is a choice; before the choice nothing is known).
         */
        private volatile String readLang = "";
        private volatile int readCh, readSameLang = 1;
        /** SP-197: the audio tracks of the file (0 = not known): ONE means whatever plays is the track that was read. */
        private volatile int readTotal;
        private volatile boolean trackChosen;

        String readLang() { return readLang; }

        int readChannels() { return readCh; }

        int readSameLang() { return readSameLang; }

        boolean trackChosen() { return trackChosen; }

        void readTrack(String lang, int channels) { readTrack(lang, channels, 1); }

        void readTrack(String lang, int channels, int sameLangTracks) { readTrack(lang, channels, sameLangTracks, 0); }

        int readTotal() { return readTotal; }

        /** SP-220: the sound is another copy of the episode (the playing one is too heavy); its stated length, s. */
        private volatile boolean standIn;
        private volatile double standInDurS, standInCapS = STANDIN_MAX_S;

        void standIn(double copyDurS) { standIn(copyDurS, STANDIN_MAX_S); }

        /** SP-347 (review 7): ... read to {@code capS} at most (a copy priced for 130 s only: 130 s). */
        synchronized void standIn(double copyDurS, double capS) {
            if (!relangTo.isEmpty()) return; // SP-347 (review): a pass being left marks nothing
            standInCapS = Math.max(0.0, Math.min(STANDIN_MAX_S, capS));
            standInDurS = copyDurS;
            standIn = true;
            if (!limited) limitS = standInCapS; // SP-347: on to the song's end (the stage's limit narrows it)
        }

        boolean standIn() { return standIn; }

        /** SP-364: whose window this is, and which copy's sound it holds (its size). */
        volatile File dir;
        volatile String vid = "", copy = "";

        private File copyMark(String mark, String size) { return dir == null || size.isEmpty() ? null : new File(dir, "themes/" + mark + "-" + vid.replaceAll("[^A-Za-z0-9]", "_") + "-" + size); }

        /** "badcopy": this copy's opening was seen to end later than the playing file's: not used for this episode again. "okcopy" (SP-366): its end was checked. */
        void markCopy(String mark) {
            try {
                File f = copyMark(mark, copy);
                if (f != null && (f.getParentFile().isDirectory() || f.getParentFile().mkdirs())) f.createNewFile();
            } catch (Exception ignored) { /* measured again the next time */ }
        }

        boolean badCopy(String size) { return marked("badcopy", size); }

        boolean marked(String mark, String size) {
            File f = copyMark(mark, size);
            return f != null && f.isFile();
        }

        /** SP-347: the most sound this window keeps: {@link #STANDIN_MAX_S} for another copy, else {@link #MAX_S}. */
        public double maxS() { return standIn ? standInCapS : far ? STANDIN_MAX_S : MAX_S; }

        /** SP-359: the playing file's sound alone is read, past {@link #MAX_S} ({@link #cheapFar}): as light as a copy, and handled like one. */
        private volatile boolean far;
        private volatile double songEndS;

        boolean far() { return far; }

        synchronized void readFar() {
            if (standIn || !relangTo.isEmpty()) return;
            far = true;
            heavy = true; // no song-end probe beside it: this read brings the end
            if (!limited) limitS = STANDIN_MAX_S;
        }

        /** SP-359: the sound turned out to cost more than planned ({@link #farCost}): the limit of a direct read is {@link #MAX_S} again. */
        synchronized boolean readNear() {
            if (standIn || !far) return false;
            far = false;
            limitS = Math.min(limitS, MAX_S);
            if (songEndS > MAX_S) songPast = true; // the copy is the fallback, as without a cheap plan
            return true;
        }

        /** SP-347 (review 7): the language the reader last asked a file for (a note of the same language restarts nothing). */
        private volatile String askedLang = "";

        void asked(String lang) { askedLang = normLang(lang); }

        /** SP-347: the language of the track the player has chosen for this file ("" = not known yet; set by the stage). */
        volatile String playerLang = "";
        /** SP-347: the reader's language is a guess (no track was ever heard on this show). */
        volatile boolean langGuess;
        /** SP-347b: the playing file is heavy by the SP-347 rule (priced over the cap, or its direct read judged slow). */
        volatile boolean heavy;

        public boolean heavy() { return heavy; }

        /** SP-355: the sound comes from another copy that costs the link next to nothing: not one whose video is fetched with it (the dense rule). */
        boolean light() {
            app.tikkamasalla.stremio.oneahead.demux.RangeSource s = activeSrc;
            return far || standIn && (s == null || !sp149cDense(s.bytesFetched(), edgeS())); // SP-359: nor the playing file's sound alone
        }

        /** SP-355: the song the pre-matcher located on the playing file runs past {@link #MAX_S}: a direct window can never hear it whole. */
        volatile boolean songPast;

        void located(ThemeLive.Out o) {
            // no confirmed lock asked: it only chooses which file is read, and a job takes the window about 2 s after the first lock
            if (standIn) return;
            songEndS = o.coreEndS + OneAheadThemeMatcher.HOP_S;
            if (!far && songEndS > MAX_S) songPast = true; // SP-359: a cheap read goes on to it in the same file
        }

        /** SP-347f: rows of a late offer this window has not answered for yet (0 = none). */
        volatile int late;

        /** SP-347f: the one line for a late offer; {@code why} "" = used. */
        void lateLine(ThemeLiveStage.Logger log, String why) {
            int n;
            synchronized (this) { n = late; late = 0; }
            if (n > 0) line(log, "sp347f late copies offered=" + n + " used=" + (why.isEmpty() ? "yes" : "no why=" + why));
        }
        /** SP-347: the sound's generation: a switch to another copy throws away what was read before (pre-matchers too). */
        volatile int gen;
        private int feedsGen; // under the feeds lock: the generation the pre-matcher's matchers were made for

        /**
         * SP-347: no job has the window yet: forget the sound and the track read so far, the reader goes on with another
         * copy from its second 0. False, and nothing changed, once a job has adopted it or it was stopped.
         */
        synchronized boolean restart() {
            if (adopted || stopped || !relangTo.isEmpty()) return false; // (review 6) a relang pending: its pass ends
            len = 0;
            first = -1;
            pcm = new float[ThemeLiveFeed.RAW_SR * 40]; // (review 3) a hole in the next read stays silence, never old sound
            nextPtsUs = Long.MIN_VALUE;
            firstPtsUs = Long.MIN_VALUE;
            firstSoundMs = -1;
            trackChosen = false;
            readLang = "";
            readCh = 0;
            readSameLang = 1;
            readTotal = 0;
            standIn = false;
            standInDurS = 0;
            standInCapS = STANDIN_MAX_S;
            far = false;
            songEndS = 0;
            askedLang = "";
            if (!limited) limitS = MAX_S;
            switchingSinceMs = System.currentTimeMillis(); // (review 2) stamped before the mark
            switching = true;
            gen++;
            tail.cancel(); // SP-360: that was the other sound's clock
            tail = new ThemeTail();
            return true;
        }

        /** SP-347: a block of the read made for generation {@code g}; dropped once the window has moved on to another copy. */
        /** SP-347: a sink for the read starting now: its blocks are dropped once the window has started over. */
        app.tikkamasalla.stremio.oneahead.demux.PcmSink sink() {
            final int g = gen;
            return new app.tikkamasalla.stremio.oneahead.demux.PcmSink() {
                @Override public void onPcm(short[] m, int n, int sr, long pts) { pcm(g, m, n, sr, pts); }
            };
        }

        /** SP-347: started over and no sound yet (another copy or track is being opened): the stage leaves it be meanwhile. */
        private volatile boolean switching;

        public boolean switching() { return switching && !stopped; }

        /** SP-347c: copies are being opened and nothing is read yet (TV 12-19 American Horror Story S3E2: the stage took the
         *  empty window while a copy waited 1.7 s at the link gate and ended it as 'overtaken'). Same rule as a restart. */
        synchronized void opening() { if (len == 0 && !stopped) { switchingSinceMs = System.currentTimeMillis(); switching = true; } }

        /** SP-347c (review 1): when the window last started waiting for a copy or a restart (the stage ends a wait past SWITCH_MAX_MS). */
        volatile long switchingSinceMs;
        public static final long SWITCH_MAX_MS = 15_000L;

        public synchronized boolean switchingTooLong(long nowMs) { return switching() && nowMs - switchingSinceMs > SWITCH_MAX_MS; }

        /** SP-347: the language the reader is to start over on ("" = none). */
        volatile String relangTo = "";

        /**
         * SP-347: the player plays another language than the one this reader GUESSED (no track was ever heard on the
         * show): before any job took the window, it starts over on the player's language. A file with ONE audio track
         * plays the track that was read (SP-197): nothing to do. True when it starts over.
         */
        boolean relang(String lang) {
            String n = normLang(lang);
            synchronized (this) {
                if (!langGuess || n.isEmpty() || !trackChosen || n.equals(readLang) || (!standIn && readTotal == 1)
                        || n.equals(askedLang)) return false; // (review 7) asked for already: the file lacks it
                if (!restart()) return false;
                relangTo = n;
                return true;
            }
        }

        double standInDurS() { return standInDurS; }

        synchronized void readTrack(String lang, int channels, int sameLangTracks, int audioTracks) {
            if (!relangTo.isEmpty()) return; // SP-347 (review): a pass being left marks nothing
            readLang = normLang(lang);
            readCh = channels;
            readSameLang = Math.max(1, sameLangTracks);
            readTotal = Math.max(0, audioTracks);
            trackChosen = true;
        }

        /**
         * Called once by the job that adopts this window, on the job's own thread, before its first round: the
         * pre-matcher stops and its matchers go to the job. Empty when it had none yet, or when it was still
         * inside a step after {@link #handOverMs} (a first step with a freshly loaded song takes over a second on the
         * TV): its matchers then stay its own (they are dropped) and the job
         * makes new ones, so no matcher is ever used by two threads.
         */
        Map<String, ThemeLiveFeed> handOver() {
            synchronized (feeds) {
                if (claimed) return new LinkedHashMap<String, ThemeLiveFeed>(); // one taker only, once
                claimed = true;
            }
            handed = true;
            Thread t = matcher;
            if (t != null && t != Thread.currentThread()) {
                try {
                    t.join(handOverMs);
                } catch (InterruptedException stop) {
                    Thread.currentThread().interrupt();
                }
                if (t.isAlive()) {
                    synchronized (feeds) {
                        if (!matcherDone) { // still inside a step: it lets its matchers go itself when the step ends
                            dropped = true;
                            return new LinkedHashMap<String, ThemeLiveFeed>();
                        }
                    } // (review) it has just done its last act: its matchers are free, taken below
                }
            }
            synchronized (feeds) {
                Map<String, ThemeLiveFeed> out = new LinkedHashMap<String, ThemeLiveFeed>(feeds);
                feeds.clear();
                if (feedsGen != gen) out.clear(); // SP-347: made for sound the window has thrown away: the job makes its own
                return out;
            }
        }

        private boolean claimed, matcherDone; // both under the feeds lock

        /** The pre-matcher's last act: matchers nobody will take are let go (they hold a song and its buffers). */
        void matcherEnded() {
            synchronized (feeds) {
                matcherDone = true;
                if (dropped || discarded) feeds.clear();
            }
        }

        boolean handed() { return handed; }

        @Override
        public void onPcm(short[] mono, int count, int sampleRate, long ptsUs) { pcm(-1, mono, count, sampleRate, ptsUs); }

        private void pcm(int g, short[] mono, int count, int sampleRate, long ptsUs) {
            try {
                if (stopped || sampleRate != ThemeLiveFeed.RAW_SR || count <= 0) return;
                String haltWhy = null;
                synchronized (this) {
                    if ((g >= 0 && g != gen) || !relangTo.isEmpty()) return; // SP-347: a read the window has left
                    if (nextPtsUs == Long.MIN_VALUE) {
                        firstPtsUs = ptsUs;
                        if (ptsUs > (long) (FIRST_MAX_S * 1e6) || ptsUs < -500_000L) haltWhy = "not-from-start";
                    } else {
                        long dUs = ptsUs - nextPtsUs;
                        if (dUs > 500_000L || dUs < -500_000L) haltWhy = "gap";
                    }
                    if (haltWhy == null) place(mono, count, ptsUs);
                }
                // (review) outside the lock: ending the open request can take a moment, and the main thread asks edgeS()
                if (haltWhy != null) halt(haltWhy);
            } catch (Throwable ignored) {
                // a bad block ends nothing; the next one is judged again
            }
        }

        /** One accepted block into the array (the caller holds the lock). */
        private void place(short[] mono, int count, long ptsUs) {
            // The same placement as the stage's ahead window: by time stamp, small drift taken up.
            int at = (int) Math.round(ptsUs / 1_000_000.0 * ThemeLiveFeed.RAW_SR);
            if (nextPtsUs != Long.MIN_VALUE) {
                long driftUs = (long) (at - len) * 1_000_000L / ThemeLiveFeed.RAW_SR;
                if (driftUs > -25_000L && driftUs < 25_000L) at = len;
            }
            int off = 0;
            if (at < 0) { off = Math.min(count, -at); at = 0; }
            if (first < 0) { first = at; len = at; } // nothing before the first sound is offered
            int max = (int) (maxS() * ThemeLiveFeed.RAW_SR);
            int end = Math.min(max, at + count - off);
            if (end > pcm.length) pcm = java.util.Arrays.copyOf(pcm, Math.min(max, Math.max(end, pcm.length * 2))); // SP-347: never past the cap
            for (int i = off; i < count; i++) { // a hole under half a second stays silence (the array is never reused)
                int j = at + i - off;
                if (j >= end) break;
                pcm[j] = mono[i] / 32768f;
            }
            if (end > len) len = end;
            long endUs = ptsUs + count * 1_000_000L / ThemeLiveFeed.RAW_SR;
            if (endUs > nextPtsUs) nextPtsUs = endUs;
            if (firstSoundMs < 0 && len > 0) firstSoundMs = System.currentTimeMillis();
            // SP-347 (review 5): only real sound ends it (a block before 0 s adds none); (review 10) after firstSoundMs is set
            if (len > 0) switching = false;
        }

        private void halt(String why) {
            if (!stopped) { stopWhy = why; stopped = true; }
            try {
                app.tikkamasalla.stremio.oneahead.demux.RangeSource s = activeSrc;
                if (s != null) s.abort();
            } catch (Throwable ignored) {
                // the reader sees the stop at its next block
            }
        }

        /** Nobody wants this file's head start any more (another file, a reset, the opening known otherwise): reader and pre-matcher end. */
        void discard(String why) {
            discarded = true;
            halt(why == null ? "" : why);
        }

        boolean discarded() { return discarded; }

        /** The reader waits (its connection closed) while this is on; it takes nothing from the link then. */
        public void pause(boolean on) { paused = on; }

        public boolean paused() { return paused; }

        /** The reader goes on exactly to this second (never past {@link #maxS}). */
        public void setLimit(double sec) {
            limited = true;
            limitS = Math.max(0.0, Math.min(maxS(), sec));
        }

        /** The second the sound in hand reaches (0 = none yet). */
        public synchronized double edgeS() { return first < 0 ? 0.0 : len / (double) ThemeLiveFeed.RAW_SR; }

        @Override
        public synchronized List<double[]> spans() {
            List<double[]> l = new ArrayList<double[]>();
            if (first >= 0 && len > first) l.add(new double[]{first / (double) ThemeLiveFeed.RAW_SR, len / (double) ThemeLiveFeed.RAW_SR});
            return l;
        }

        @Override
        public synchronized int read(double fromSec, float[] dst, int n) {
            int at = (int) Math.round(fromSec * ThemeLiveFeed.RAW_SR);
            int got = Math.min(n, len - at);
            if (at < 0 || got <= 0) return 0;
            System.arraycopy(pcm, at, dst, 0, got);
            return got;
        }

        /** The reader goes on only up to this second (never past {@link #maxS}); set once. */
        public void limitTo(double sec) {
            if (limited) return;
            limited = true;
            limitS = Math.max(0.0, Math.min(maxS(), sec));
        }

        public boolean limited() { return limited; }

        /** The reader goes on at least to this second (never past {@link #maxS}), whatever limit was set before. */
        public void ensureTo(double sec) {
            limited = true;
            limitS = Math.min(maxS(), Math.max(limitS, sec));
        }

        /** True when the reader has nothing more to do. */
        public boolean full() {
            double e = edgeS();
            return e >= limitS - 0.25 && (e >= maxS() - 0.25 || !tail.wants(this, e)); // SP-360: read on while the music goes on after the song
        }

        /** SP-360: whether this opening's titles go on after the song this window's matchers found. */
        volatile ThemeTail tail = new ThemeTail();

        /** Ends the reader; what it has read stays readable. */
        public void stop(String why) { halt(why == null ? "" : why); }

        public boolean stopped() { return stopped; }

        public String stopWhy() { return stopWhy; }

        synchronized void adopt() { adopted = true; } // SP-347: never in the middle of a restart()

        boolean adopted() { return adopted; }
    }

    /** Reads the stream's sound from second 0 into the window until it is stopped or full. Test seam. */
    interface Reader {
        /** {megabytes fetched, requests made}; may throw. */
        double[] read(String url, File storeDir, String lang, int channels, Window win, ThemeLiveStage.Logger log) throws Exception;
    }

    static volatile Reader readerForTest;

    /** This episode's opening songs for the pre-matcher. Test seam; the default is the stage's own loader. */
    interface Clips {
        List<ThemeLive.Clip> load(String vid, File storeDir) throws Exception;
    }

    static volatile Clips clipsForTest;

    /**
     * SP-145c: a language tag as both sides compare it: normalized, and a tag that names no language ('undetermined',
     * 'unknown', 'no linguistic content', 'uncoded', 'multiple') is none: two tracks tagged so are not known to be
     * the same track.
     */
    /**
     * SP-340: a stand-in's chosen track is refused for language only against a KNOWN language (the show's own, an
     * anime's last, or the viewer's profile); with none known it is taken, and the stage confirms it only when the
     * playing track turns out to be the same language (checkPreTrack). An untagged track can never be confirmed.
     */
    static boolean wrongLang(String chosen, String lang) {
        String want = normLang(lang);
        return chosen == null || chosen.isEmpty() || (!want.isEmpty() && !chosen.equals(want));
    }

    static String normLang(String lang) {
        String n = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(lang);
        if (n == null || n.isEmpty() || "und".equals(n) || "unk".equals(n) || "unknown".equals(n) || "zxx".equals(n)
                || "mis".equals(n) || "mul".equals(n) || "none".equals(n)) return "";
        return n;
    }

    /**
     * SP-145c (review 3): what the stage is told about the track chosen in THIS file: {its channels, how many
     * tracks of the file carry its language}. Two tracks of that language that the channels cannot tell apart (the
     * same count, or one of them unknown) give channels 0. A file whose track list could not be read counts as
     * having several tracks of the language. SP-197: the third value is the number of audio tracks in the file
     * (0 = the list could not be read): the stage confirms the ONE track of a file at once.
     */
    static int[] trackRecord(List<app.tikkamasalla.stremio.oneahead.demux.TrackInfo> all,
                             app.tikkamasalla.stremio.oneahead.demux.TrackInfo ti) {
        String chosen = ti == null ? "" : normLang(ti.language);
        int ch = ti == null ? 0 : ti.channels, same = 0, sameCh = 0, total = 0;
        if (all != null) {
            for (app.tikkamasalla.stremio.oneahead.demux.TrackInfo x : all) {
                if (x != null) total++;
                if (x == null || !normLang(x.language).equals(chosen)) continue;
                same++;
                if (ch > 0 && (x.channels <= 0 || x.channels == ch)) sameCh++;
            }
        }
        return new int[]{sameCh > 1 ? 0 : ch, all == null ? 2 : Math.max(1, same), total};
    }

    /** SP-197: writes the language last played on any anime (ThemeLiveStage.sp197Remember calls it off its thread).
     *  fillOnly = true when the file has only ONE audio track (TV ZVt1: no language choice): fills an empty entry only. */
    static String sp197Write(File storeDir, String key, String lang, int channels) {
        return sp197Write(storeDir, key, lang, channels, false);
    }

    static String sp197Write(File storeDir, String key, String lang, int channels, boolean fillOnly) {
        try {
            OneAheadStores.PlayedLangStore s = new OneAheadStores.PlayedLangStore(storeDir);
            if (fillOnly) {
                String cur = normLang(s.loadEntry(key).lang);
                if (!cur.isEmpty()) return cur;
            }
            s.save(key, lang, channels);
            return lang;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static final Object LOCK = new Object();
    private static String curVid = "", curUrl = "";
    private static Window cur;
    /** SP-220: the other copies of the episode being started, rows {url, name, size} as the stream list gave them at the pick. */
    private static String copiesUrl = "";
    private static List<String[]> copies = new ArrayList<String[]>();

    /** SP-220: the stream list at the pick (the app process, before the reader starts). Never throws. */
    public static void offerCopies(String playUrl, List<String[]> rows) {
        try {
            List<String[]> c = new ArrayList<String[]>();
            if (rows != null) for (String[] r : rows) if (r != null) c.add(r.clone());
            synchronized (LOCK) {
                copiesUrl = playUrl == null ? "" : playUrl;
                copies = c;
                lateUrl = ""; // SP-347f: a pick has offered: a lookup still running has nothing to add
            }
        } catch (Throwable ignored) { /* optional */ }
    }

    /** SP-347e: true when a pick already offered (rows or none) for this stream; a start with no pick then offers once. */
    public static boolean offeredFor(String playUrl) {
        synchronized (LOCK) {
            return playUrl != null && !playUrl.isEmpty() && playUrl.equals(copiesUrl);
        }
    }

    /** SP-347f: the stream whose copies are being asked for right now ("" = none). */
    private static String lateUrl = "";

    /** SP-347f: a start with no pick asks for its copies: {@link #offerLate} follows in any case. */
    static void expectCopies(String playUrl) { synchronized (LOCK) { lateUrl = playUrl == null ? "" : playUrl; } }

    static boolean copiesPending(String playUrl) { synchronized (LOCK) { return playUrl != null && !playUrl.isEmpty() && playUrl.equals(lateUrl); } }

    /**
     * SP-347f: the answer of that lookup ({@code rows} null: nothing was asked). The head start still uses it while no job has
     * adopted its window: a file priced over the cap waits for it ({@link #awaitLate}), a slow direct read moves to a copy
     * ({@link Window#restart}). One log line either way: here when it is too late, else by the reader ({@link Window#lateLine}).
     */
    static void offerLate(String playUrl, List<String[]> rows, ThemeLiveStage.Logger log) {
        String why;
        int n = rows == null ? 0 : rows.size();
        synchronized (LOCK) {
            boolean mine = playUrl != null && playUrl.equals(lateUrl);
            Window w = cur != null && curUrl.equals(playUrl) ? cur : null;
            why = !mine ? "other-start" : n == 0 ? "no-copies" : w == null ? "no-head-start" : "";
            if (why.isEmpty()) synchronized (w) { // (review 1) one step with the reader's lateLine and adopt()
                why = w.stopped() ? "ended" : w.adopted() ? "adopted" : "";
                if (why.isEmpty()) w.late = n;
            }
            if (mine && n > 0 && (why.isEmpty() || w == null)) { // no window yet: the reader that begins later plans with them
                copiesUrl = playUrl;
                copies = new ArrayList<String[]>(rows);
            }
            if (mine) lateUrl = "";
        }
        if (rows != null && !why.isEmpty()) line(log, "sp347f late copies offered=" + n + " used=no why=" + why);
    }

    /** SP-347f: a file priced over the cap waits for the copies being asked for, until a job takes the window or the reader is to end. */
    static void awaitLate(String url, Window win, app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard) throws InterruptedException {
        if (!copiesPending(url)) return;
        win.opening(); // SP-347c: no sound until then: the stage lets it catch up
        while (copiesPending(url) && !win.adopted() && !guard.isCancelled()) Thread.sleep(50);
    }

    static List<String[]> copiesOf(String playUrl) {
        synchronized (LOCK) {
            return playUrl != null && playUrl.equals(copiesUrl) ? copies : new ArrayList<String[]>();
        }
    }

    /**
     * SP-220: the copies to read instead of a playing file priced over {@link #CAP_BYTES}, lightest first: the
     * stand-in picker's own rules ({@link OneAheadProxy#pickOrdered}: cached, at most half the size, the size floor,
     * the first-240 s price) after the name's language guard ({@link OneAheadGate#languageClash}). Empty when the
     * playing file is priced under the cap: it is read as before. Pure.
     */
    static List<String[]> sp220Plan(long estBytes, List<String[]> rows, String playUrl, long playBytes, double playDurS, String lang) {
        List<String[]> out = new ArrayList<String[]>();
        if (estBytes <= CAP_BYTES || rows == null || playBytes <= 0 || !(playDurS > 0)) return out;
        OneAheadPlanner.FileRef target = new OneAheadPlanner.FileRef("", "", 0, playBytes, 0, playDurS,
                OneAheadPlanner.Container.UNKNOWN, false, true, lang, -1);
        Map<OneAheadPlanner.FileRef, String[]> byRef = new java.util.IdentityHashMap<OneAheadPlanner.FileRef, String[]>();
        List<OneAheadPlanner.FileRef> refs = new ArrayList<OneAheadPlanner.FileRef>();
        for (String[] r : rows) {
            if (r == null || r.length < 3 || r[0] == null || r[0].isEmpty() || r[0].equals(playUrl)) continue;
            long size;
            try { size = Long.parseLong(r[2]); } catch (RuntimeException unknown) { continue; }
            if (OneAheadGate.languageClash(r[1] == null ? "" : r[1], lang)) continue;
            OneAheadPlanner.FileRef f = new OneAheadPlanner.FileRef("", "", OneAheadStores.urlHash(r[0]), size, 0, 0,
                    OneAheadPlanner.Container.UNKNOWN, false, true, "", -1);
            refs.add(f);
            byRef.put(f, r);
        }
        for (OneAheadPlanner.FileRef f : OneAheadProxy.pickOrdered(target, refs)) out.add(byRef.get(f));
        return out;
    }

    /** Answers of {@link #start}: a reader runs for this file; not yet (ask again: the show's theme ids are not known yet); never for this file. */
    public static final int STARTED = 1, LATER = 0, NEVER = -1;

    /**
     * Called at the stream pick, before the first picture. Starts a reader when this episode is one the theme stage
     * works on (an episode of a show whose theme ids are in the cache) and its link is a plain web file. No network
     * on the caller's thread. Never throws.
     */
    public static int start(String vid, String url, File storeDir) {
        try {
            if (url == null || url.isEmpty() || storeDir == null) return NEVER;
            if (vid == null || vid.isEmpty()) return LATER; // the video id is not resolved yet
            if (OneAheadThemes.episodeOf(vid) <= 0) return NEVER;
            if (!OneAheadGate.isDirectHttp(url)) return NEVER;
            OneAheadThemes.setThemeIdDir(new File(storeDir, "themes"));
            String meta = PlayingChecks.metaIdOf(vid);
            int[] ids = OneAheadThemes.themeIdsOf(meta, vid);
            boolean known = (ids != null && ids.length >= 1 && ids[0] > 0)
                    || !OneAheadThemes.kitsuOf(meta, vid).isEmpty()
                    || OneAheadSp75.sp309LiveReady(storeDir, vid);
            if (!known) return LATER; // a show seen for the first time: its ids land about a second after the pick
            begin(vid, url, storeDir, ThemeLiveStage.appLog());
            return STARTED;
        } catch (Throwable ignored) {
            return NEVER; // optional
        }
    }

    /** Starts the reader thread for one file (an older run for another file ends). The window, or null. */
    static Window begin(final String vid, final String url, final File storeDir, final ThemeLiveStage.Logger log) {
        final Window w;
        synchronized (LOCK) {
            // One reader per file. A file opened again gets a new one when the old one was given up (a finished one
            // is forgotten by release()).
            if (cur != null && curVid.equals(vid) && curUrl.equals(url) && !cur.discarded()) return cur;
            if (cur != null) cur.discard("other-file");
            w = new Window();
            w.dir = storeDir;
            w.vid = vid;
            cur = w;
            curVid = vid;
            curUrl = url;
            if (vid.equals(noteVid) && url.equals(noteUrl)) w.playerLang = noteLang; // SP-347: chosen before the reader began
        }
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                String why = "done";
                double[] cost = null;
                try {
                    try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                    // The track the listener heard on this show (chooser rule 1b); none known: the file's default.
                    String lang = "";
                    int channels = 0;
                    boolean live = false; // SP-340: a live-action TV series (TelevisionTunes clips), not an anime
                    try {
                        if (storeDir != null) {
                            String show = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(PlayingChecks.metaIdOf(vid));
                            if (show.length() == 0) show = app.tikkamasalla.stremio.introskip.TrackMemory.showKey(vid);
                            OneAheadStores.PlayedLangStore.Entry e = new OneAheadStores.PlayedLangStore(storeDir).loadEntry(show);
                            lang = normLang(e.lang); // SP-145c (review): 'und' or an odd tag is no known track
                            channels = e.channels;
                            w.langGuess = lang.isEmpty(); // SP-347: what follows is a guess; the player's choice may replace it
                            // SP-340: a live-action show never borrows an anime's language (TV ZYa 12-18: The Last of Us
                            // read 'jpn' from anime.any, its English stand-in was refused for language twice and the head
                            // start got 2 s of sound). It takes the viewer's profile audio language, else no language at
                            // all: the stage keeps the head start only when the playing track turns out to match it.
                            live = lang.isEmpty() && OneAheadSp75.sp309LiveReady(storeDir, vid);
                            if (live) {
                                lang = normLang(app.tikkamasalla.stremio.progress.ExternalProgress.profileAudioLang());
                                channels = 0;
                            } else if (lang.isEmpty()) { // SP-197: a show never played: the track last played on any anime
                                OneAheadStores.PlayedLangStore.Entry any =
                                        new OneAheadStores.PlayedLangStore(storeDir).loadEntry(ThemeLiveStage.SP197_ANY);
                                lang = normLang(any.lang);
                                channels = 0; // the language only: the channel layout differs from file to file
                            }
                        }
                    } catch (Throwable ignored) {
                        // the default track
                    }
                    if (storeDir != null && lang.isEmpty() && !live) {
                        // SP-145c: no track was ever heard on this show, so which track the player will play is not
                        // known, and another track of the file can carry the song differently (round ZUd: the default
                        // track against the Japanese one that played). No head start then.
                        w.discard("no-played-track");
                        return;
                    }
                    if (w.langGuess && !w.playerLang.isEmpty() && !w.playerLang.equals(lang)) { // SP-347: the player's, not a guess
                        line(log, "theme-live vid=" + vid + " prelisten sp347 player-lang lang=" + w.playerLang + " guess=" + (lang.isEmpty() ? "-" : lang));
                        lang = w.playerLang;
                        channels = 0;
                        // (review 3) left a guess: this note may be from an earlier play of the file; a live one can still correct it
                    }
                    line(log, "theme-live vid=" + vid + " prelisten start track=" + (lang.isEmpty() ? "default" : lang + "/" + channels) + (live ? " sp340 live-action" : ""));
                    Reader r = readerForTest;
                    if (r != null) w.readTrack(lang, channels); // test seam: a stub reader 'reads' the track it was asked for
                    Reader rd = r != null ? r : new StreamReader();
                    Throwable failed = null;
                    try {
                        cost = rd.read(url, storeDir, lang, channels, w, log);
                    } catch (Throwable bad) {
                        failed = bad;
                    }
                    String again;
                    synchronized (w) { // (review 2) one step with relang(): it either came before (second pass) or never comes
                        w.langGuess = false;
                        again = w.relangTo;
                        w.relangTo = "";
                    }
                    if (failed != null && again.isEmpty()) throw failed;
                    // SP-347: once, on the player's language (the window started over before any job); (review) not on a
                    // stopped window, and never onto sound of the left pass
                    if (!again.isEmpty() && !w.stopped() && (w.edgeS() <= 0 || w.restart())) {
                        double[] first = cost;
                        cost = rd.read(url, storeDir, again, 0, w, log);
                        if (first != null && cost != null) cost = new double[]{cost[0] + first[0], cost[1] + first[1]};
                    }
                } catch (Throwable bad) {
                    why = readFailWhy(bad);
                } finally {
                    if (w.stopped() && !w.stopWhy().isEmpty()) why = w.stopWhy();
                    else if (w.full()) why = "full";
                    w.complete = "done".equals(why) || "full".equals(why);
                    w.stop(why);
                    w.lateLine(log, w.adopted() ? "adopted" : "not-needed"); // SP-347f
                    long end = System.currentTimeMillis();
                    line(log, "theme-live vid=" + vid + " prelisten end why=" + why + " sound=" + r1(w.edgeS())
                            + " first_ms=" + (w.firstSoundMs < 0 ? -1 : w.firstSoundMs - w.startedMs)
                            + " first_pts_ms=" + (w.firstPtsUs == Long.MIN_VALUE ? "-" : String.valueOf(w.firstPtsUs / 1000L))
                            + " ms=" + (end - w.startedMs)
                            + (cost == null ? "" : " read_mb=" + r1(cost[0]) + " reqs=" + (int) cost[1]));
                    if (!w.adopted() && w.discarded()) release(w); // (review) given up and nobody's: not kept until the next show
                    w.endedMs = end; // last: whoever waits for the end also finds the line
                }
            }
        }, "theme-prelisten");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
        Thread m = new Thread(new Runnable() {
            @Override public void run() { match(vid, storeDir, w, log); }
        }, "theme-prematch");
        m.setDaemon(true);
        m.setPriority(Thread.MIN_PRIORITY);
        w.matcher = m;
        m.start();
        return w;
    }

    /**
     * The pre-matcher: loads the episode's opening songs and lets one matcher per song work on the window as it
     * grows, so the song preparation and the first searches are paid before the first picture and the lock is in
     * hand when a stage job starts. It decides nothing: the job that takes the matchers over does. Ends at the
     * hand-over, or when the reader has ended and everything read is matched. Never throws.
     */
    static void match(String vid, File storeDir, Window w, ThemeLiveStage.Logger log) {
        String end = "none";
        try {
            try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
            boolean loaded = false;
            Set<String> said = new HashSet<String>();
            int myGen = w.gen;
            while (!w.handed() && !w.discarded()) {
                if (w.gen != myGen) { // SP-347: the window moved on to another copy: its matchers start over on it
                    myGen = w.gen;
                    synchronized (w.feeds) { w.feeds.clear(); }
                    loaded = false;
                    said.clear();
                    continue;
                }
                if (w.edgeS() < MATCH_MIN_S) {
                    if (w.stopped()) break;
                    Thread.sleep(40);
                    continue;
                }
                if (!loaded) {
                    loaded = true;
                    Clips c = clipsForTest;
                    if (c == null && storeDir == null) break;
                    List<ThemeLive.Clip> clips = c != null ? c.load(vid, storeDir) : ThemeLiveStage.headClips(storeDir, vid, w);
                    if (clips == null || clips.isEmpty()) break;
                    if (w.handed() || w.discarded()) break; // the job came meanwhile and has made matchers of its own, or nobody will
                    for (ThemeLive.Clip cl : clips) {
                        if (w.feeds.size() >= ThemeLiveStage.MAX_LIVE_CANDS) break;
                        ThemeLiveFeed f = new ThemeLiveFeed(cl, ThemeLiveStage.LOCATE_EVERY_S);
                        f.capHeadTo(OneAheadThemeMatcher.HEAD_S);
                        w.feeds.put(cl.id, f);
                    }
                    synchronized (w.feeds) { w.feedsGen = myGen; } // SP-347: a hand-over gives them only for this sound
                    continue; // the hand-over may have come while the songs loaded
                }
                double until = Double.MAX_VALUE;
                for (Map.Entry<String, ThemeLiveFeed> e : w.feeds.entrySet()) {
                    if (w.handed() || w.discarded()) break;
                    ThemeLive.Out o = e.getValue().poll(w);
                    if (o != null && o.phase == ThemeLive.Phase.LOCATED && w.gen == myGen) w.located(o); // SP-355
                    if (o != null && o.lockConfirmed && w.gen == myGen) w.tail.round(w, ThemeTail.songEnd(o), vid, storeDir, log); // SP-360
                    if (o != null && o.phase == ThemeLive.Phase.LOCATED && said.add(e.getKey())) {
                        end = "located";
                        line(log, "theme-live vid=" + vid + " prelisten located song=" + e.getKey() + " at=" + r1(o.startS)
                                + " heard=" + r1(o.heardS) + " ms=" + (System.currentTimeMillis() - w.startedMs));
                    }
                    double[] a = e.getValue().ahead(w.spans());
                    if (a != null) until = Math.min(until, a[0]);
                }
                if (w.handed()) break;
                if (until == Double.MAX_VALUE && w.stopped()) break; // the reader ended and all of it is matched
                Thread.sleep(until <= 0 ? 15 : 80);
            }
        } catch (InterruptedException stop) {
            Thread.currentThread().interrupt();
        } catch (Throwable bad) {
            end = "fail:" + bad.getClass().getSimpleName();
        }
        w.matcherEnded();
        line(log, "theme-live vid=" + vid + " prelisten matcher end state=" + end + " handed=" + w.handed()
                + " ms=" + (System.currentTimeMillis() - w.startedMs));
    }

    /** SP-347: the last language the player was seen to play, with its file. */
    private static String noteVid = "", noteUrl = "", noteLang = "";

    /** SP-347: the stage's tick: the language of the track the player has chosen for this file ("" = none yet). Cheap. */
    public static void notePlayerLang(String vid, String url, String lang) {
        String n = normLang(lang);
        if (n.isEmpty() || vid == null || url == null) return;
        Window w;
        synchronized (LOCK) {
            noteVid = vid;
            noteUrl = url;
            noteLang = n;
            w = cur != null && curVid.equals(vid) && curUrl.equals(url) ? cur : null;
        }
        if (w == null) return;
        w.playerLang = n;
        String was = w.readLang();
        if (w.relang(n)) line(ThemeLiveStage.appLog(), "theme-live vid=" + vid + " prelisten sp347 relang read=" + (was.isEmpty() ? "-" : was) + " playing=" + n);
    }

    /** The window of this file's reader (running or ended), or null. */
    public static Window windowFor(String vid, String url) {
        synchronized (LOCK) {
            return cur != null && vid != null && url != null && curVid.equals(vid) && curUrl.equals(url) ? cur : null;
        }
    }

    /** Ends whatever reader runs (the player left the file); what it read stays readable for a job that has it. */
    public static void stopAll(String why) {
        Window w;
        boolean mine;
        synchronized (LOCK) {
            w = cur;
            mine = w != null && !w.adopted(); // a job that has it decides for itself (Job.stop, finish)
            if (mine) { // (review) nobody will ask for it again: the registry lets its sound go
                cur = null;
                curVid = "";
                curUrl = "";
            }
        }
        if (mine) w.discard(why);
    }

    /**
     * The session that started this file's head start is closing: its reader and pre-matcher end when no job has taken
     * them. Another file's head start, or one a job works with, is left alone (review 4: a closing session must not
     * end the head start of the stream that replaces it).
     */
    public static void stopUnadopted(String vid, String url, String why) {
        Window w;
        synchronized (LOCK) {
            w = cur != null && vid != null && url != null && curVid.equals(vid) && curUrl.equals(url) && !cur.adopted() ? cur : null;
            if (w != null) {
                cur = null;
                curVid = "";
                curUrl = "";
            }
        }
        if (w != null) w.discard(why);
    }

    /** Ends this video's reader and pre-matcher, whatever its link (the stage will not use it). */
    public static void stop(String vid, String why) {
        Window w;
        synchronized (LOCK) {
            w = cur != null && curVid.equals(vid) ? cur : null;
            if (w != null && !w.adopted()) { // (review) given up and nobody's: the registry lets its sound go
                cur = null;
                curVid = "";
                curUrl = "";
            }
        }
        if (w != null) w.discard(why);
    }

    /** The job that had this window is done with it: the registry forgets it, so its sound (up to 2.5 MB) can go. */
    static void release(Window w) {
        synchronized (LOCK) {
            if (cur == w) {
                cur = null;
                curVid = "";
                curUrl = "";
            }
        }
    }

    static void resetForTest() {
        synchronized (LOCK) {
            if (cur != null) cur.discard("test-reset");
            cur = null;
            curVid = "";
            curUrl = "";
            copiesUrl = "";
            copies = new ArrayList<String[]>();
            lateUrl = "";
            noteVid = "";
            noteUrl = "";
            noteLang = "";
        }
        readerForTest = null;
        clipsForTest = null;
        handOverMs = 4000L;
    }

    private static void line(ThemeLiveStage.Logger log, String msg) {
        try { if (log != null) log.line(msg); } catch (Throwable ignored) { /* a log line only */ }
    }

    private static String r1(double v) { return String.valueOf(Math.round(v * 10.0) / 10.0); }

    static String readFailWhy(Throwable bad) {
        if (bad instanceof app.tikkamasalla.stremio.oneahead.demux.DemuxException) {
            app.tikkamasalla.stremio.oneahead.demux.DemuxException de =
                    (app.tikkamasalla.stremio.oneahead.demux.DemuxException) bad;
            String kind = de.kind == null ? "UNKNOWN" : de.kind.name();
            String msg = de.getMessage();
            if (msg != null && msg.startsWith(kind + ":")) msg = msg.substring(kind.length() + 1).trim();
            String detail = safeWhyToken(msg);
            return detail.isEmpty()
                    ? "read-fail:DemuxException:" + kind
                    : "read-fail:DemuxException:" + kind + ":" + detail;
        }
        return "read-fail:" + (bad == null ? "Throwable" : bad.getClass().getSimpleName());
    }

    private static String safeWhyToken(String msg) {
        if (msg == null || msg.isEmpty()) return "";
        String scrubbed = msg.replaceAll("(?i)[a-z][a-z0-9+.-]*://\\S+", "")
                .replaceAll("(?i)(?:api[_-]?key|key|token|auth|sig|signature|pass|password|secret|pwd|bearer|ticket)\\s*[=:]\\s*\\S+", "")
                .replaceAll("\\b\\d{1,3}(?:\\.\\d{1,3}){3}(?::\\d+)?\\b", "")
                .replaceAll("\\[[0-9a-fA-F:]+\\](?::\\d+)?", "")
                .replaceAll("(?<![0-9a-fA-F:])(?:[0-9a-fA-F]{0,4}:){2,7}[0-9a-fA-F]{0,4}(?![0-9a-fA-F:])", "")
                .replaceAll("(?i)\\b(?:[a-z0-9-]+\\.)+[a-z]{2,}(?::\\d+)?(?:/\\S*)?", "")
                .replaceAll("(?:^|[\\s\"'(\\[])/(?:[^\\s\"')\\]]*)", " ")
                .replaceAll("(?=[A-Za-z0-9_-]*[A-Za-z])(?=[A-Za-z0-9_-]*\\d)[A-Za-z0-9_-]{10,}", "")
                .replaceAll("\\b[0-9a-fA-F]{12,}\\b", "")
                .replaceAll("[^A-Za-z0-9._-]+", "_")
                .replaceAll("^_+|_+$", "");
        return scrubbed.length() > 48 ? scrubbed.substring(0, 48).replaceAll("_+$", "") : scrubbed;
    }

    /** The real reader: the demuxer and decoders the stage's ahead read uses, from second 0, unpaced. */
    private static final class StreamReader implements Reader {
        @Override
        public double[] read(String url, File storeDir, String lang, int channels, final Window win, final ThemeLiveStage.Logger log)
                throws Exception {
            if (!HeapGate.fits(HeapGate.FETCH_BYTES)) { win.stop("heap"); return null; }
            try {
                app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders.setGuardDir(OneAheadAndroid.guardDir(storeDir));
            } catch (Throwable ignored) { }
            final boolean[] overCap = {false}; // SP-149c: set once the 130 s span is priced over CAP_BYTES
            // SP-347: a direct read under the cap that turns out slow moves to a light copy (plan below); once, before
            // any job took the window. 0 not judged, 1 the direct read is ending, 2 on the copies, -1 stays direct.
            final List<String[]> slowPlan = new ArrayList<String[]>();
            final java.util.concurrent.atomic.AtomicInteger sp347 = new java.util.concurrent.atomic.AtomicInteger();
            final long[] farFrom = {-1}; // SP-359: bytes fetched when a read planned as cheap began (-1 = none)
            final double[] sp347At = {0, 0}; // {sound, ms since the first sound} at the switch (log)
            final java.util.function.Supplier<List<String[]>>[] latePlan = new java.util.function.Supplier[1]; // SP-347f: set once the direct read's facts are known
            app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard =
                    new app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard() {
                @Override public boolean shouldPause() { return win.paused() && !win.stopped(); } // only the stage pauses it (after the first picture)
                @Override public boolean isCancelled() {
                    try {
                        if (win.stopped() || win.full()) return true;
                        if (!win.relangTo.isEmpty()) return true; // SP-347: the player plays another language: this pass ends
                        long fs = win.firstSoundMs; // (review 5) read once: a restart sets it back to -1
                        // SP-347b: judged slow by the SP-347 rule (before any job: a stage pause is no measure), copy or not
                        if (!win.heavy && fs >= 0 && !win.adopted() && sp347Verdict(System.currentTimeMillis() - fs, win.edgeS()) > 0) win.heavy = true;
                        if (win.late > 0 && latePlan[0] != null && sp347.get() == 0) synchronized (slowPlan) { // SP-347f: copies that came during a direct read
                            if (slowPlan.isEmpty()) slowPlan.addAll(latePlan[0].get());
                            if (slowPlan.isEmpty()) win.lateLine(log, "no-lighter-copy");
                        }
                        if (farFrom[0] >= 0) { // SP-359: still as cheap as planned? Before the switch: a song past 130 s leaves for the copy in this same call
                            app.tikkamasalla.stremio.oneahead.demux.RangeSource s = win.activeSrc;
                            long b = s == null ? 0 : s.bytesFetched() - farFrom[0];
                            if (farCost(b, win.edgeS()) && win.readNear()) line(log, "theme-live prelisten direct limit=130 why=cost mb=" + r1(b / 1e6) + " sound=" + r1(win.edgeS()));
                        }
                        if (win.songPast && !win.adopted()) sp347.compareAndSet(-1, 0); // SP-355: judged fast before the song was located
                        if (sp347.get() == 0 && !slowPlan.isEmpty() && fs >= 0) {
                            long since = System.currentTimeMillis() - fs;
                            double edge = win.edgeS();
                            // SP-355: fast or not, a song past this window's end needs the copy (TV 12-21 Band of Brothers S1E3,
                            // 6-137 s: 7.7 s of sound per s, 'fast', and stuck at 39 s once the player loaded): before any job, once
                            int v = win.songPast && !win.adopted() ? 1 : sp347Verdict(since, edge);
                            if (win.songPast) win.heavy = true;
                            if (v < 0) sp347.compareAndSet(0, -1);
                            // (review 5) 3 = trying: the first reader is ended (state 1) only once the window really restarted
                            else if (v > 0 && win.relangTo.isEmpty() && sp347.compareAndSet(0, 3)) {
                                if (win.restart()) { sp347At[0] = edge; sp347At[1] = since; sp347.set(1); return true; }
                                sp347.set(-1);
                            }
                        }
                        // SP-149c step 2: priced over the cap AND not stepping over the video: end it within about 10 MB
                        if (overCap[0]) {
                            app.tikkamasalla.stremio.oneahead.demux.RangeSource s = win.activeSrc;
                            if (s != null && sp149cDense(s.bytesFetched(), win.edgeS())) { win.stop("dense"); return true; }
                        }
                        if (!win.adopted() && System.currentTimeMillis() - win.startedMs > UNADOPTED_MS) {
                            win.discard("not-adopted");
                            return true;
                        }
                        if (HeapGate.belowFloor()) { win.stop("heap"); return true; }
                    } catch (Throwable ignored) { }
                    return false;
                }
            };
            app.tikkamasalla.stremio.oneahead.demux.DemuxLog dlog = new app.tikkamasalla.stremio.oneahead.demux.DemuxLog() {
                @Override public void log(String m) { /* the reader's own lines are not needed here */ }
            };
            app.tikkamasalla.stremio.oneahead.demux.ByteBudget bb = new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(CAP_BYTES);
            // SP-347 (review 5): the first reader alone is ended for good once the window was left for a copy (1 or 2); the
            // shared guard never cancels the copies' readers for that
            final app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard g0 = guard;
            app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard firstGuard = new app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard() {
                @Override public boolean shouldPause() { return g0.shouldPause(); }
                @Override public boolean isCancelled() { int st = sp347.get(); return st == 1 || st == 2 || g0.isCancelled(); }
            };
            app.tikkamasalla.stremio.oneahead.demux.RangeSource src = first(url, firstGuard, bb);
            win.activeSrc = src;
            double[] other = null; // SP-220: what another copy cost when it was read instead
            double[] refused = {0, 0}; // SP-220 (review): {MB, requests} of the copies opened and refused
            // src enforces CAP_BYTES on bytes really fetched; a 4K or sparse-Cue MKV can
            // price the 130 s container span over CAP_BYTES before a single byte is read.
            app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader reader =
                    new app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader(
                            src, OneAheadAndroid.decoders(dlog), firstGuard,
                            new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(Long.MAX_VALUE), ThemeLiveFeed.RAW_SR, dlog);
            try {
                reader.setOverlap(true);
                reader.setFastDecimation(true);
                List<app.tikkamasalla.stremio.oneahead.demux.TrackInfo> all = reader.tracks();
                app.tikkamasalla.stremio.oneahead.demux.TrackInfo ti =
                        reader.prepare(new app.tikkamasalla.stremio.oneahead.demux.TrackChooser.Request(lang, channels));
                win.asked(lang); // SP-347 (review 7)
                // SP-145c: what was really chosen in THIS file (the asked language can be missing in it), and whether
                // other tracks carry the same language (then the channels tell them apart)
                String chosen = ti == null ? "" : normLang(ti.language);
                int[] rec = trackRecord(all, ti);
                double to = MAX_S;
                try {
                    double stated = reader.statedDurationSec();
                    if (stated > 0 && to > stated) to = stated;
                } catch (Throwable ignored) { }
                // SP-149c: priced over the cap (the estimate spans the video too): read it, with the smaller allowance
                // for real bytes; a file priced under the cap reads exactly as before.
                long est = 0;
                try { est = reader.estimateBytes(new double[][]{{0.0, to}}); } catch (Throwable ignored) { }
                if (est > CAP_BYTES) win.heavy = true; // SP-347b
                double stated = 0;
                long playBytes = 0;
                try { stated = reader.statedDurationSec(); playBytes = src.length(); } catch (Throwable ignored) { }
                String planLang = win.langGuess && !win.playerLang.isEmpty() ? win.playerLang : lang; // SP-347 (review)
                if (est <= CAP_BYTES) slowPlan.addAll(sp220Plan(CAP_BYTES + 1, copiesOf(url), url, playBytes, stated, planLang)); // SP-347
                final long lateBytes = playBytes;
                final double lateStated = stated;
                if (est <= CAP_BYTES) latePlan[0] = () -> sp220Plan(CAP_BYTES + 1, copiesOf(url), url, lateBytes, lateStated, planLang); // SP-347f
                if (est > CAP_BYTES) {
                    awaitLate(url, win, guard); // SP-347f
                    // SP-220: priced over the cap: the lightest other copy of the episode that opens with the wanted
                    // language and the playing file's length is read instead. The stage uses its sound only after the
                    // playing file's own sound has lined the two up. None: the playing file is read as before.
                    List<String[]> offered = copiesOf(url), plan = sp220Plan(est, offered, url, playBytes, stated, planLang);
                    line(log, "theme-live prelisten stand-in plan offered=" + offered.size() + " planned=" + plan.size()
                            + " est_mb=" + (est / 1_000_000L) + " play_mb=" + (playBytes / 1_000_000L));
                    win.lateLine(log, plan.isEmpty() ? "no-lighter-copy" : "");
                    if (!plan.isEmpty()) win.opening(); // SP-347c: no sound until a copy opens: the stage lets it catch up
                    other = standIn(plan, stated, lang, channels, win, src, guard, dlog, log, refused);
                }
                if (other == null) {
                    // SP-220 (review): the playing copy's dense rule and smaller allowance, and its track, only when IT
                    // is read: a stand-in under the cap is not judged by the playing copy's price, and the stage never
                    // sees the playing file's track while a stand-in may still take the window
                    String pl = win.playerLang;
                    // (review 5) only a language that came after the first reader asked for its track (it asked for lang)
                    if (win.relangTo.isEmpty() && win.langGuess && !pl.isEmpty() && !pl.equals(chosen) && !pl.equals(normLang(lang)) && ti != null && rec[2] != 1
                            && !win.stopped()) {
                        // SP-347: the player has chosen another language than the guess meanwhile (Dexter S2E3, TV 12-18:
                        // French read, English played, all of it dropped): its track, on a fresh reader
                        line(log, "theme-live prelisten sp347 player-lang lang=" + pl + " guess=" + (chosen.isEmpty() ? "-" : chosen));
                        sp347.compareAndSet(0, 4); // this read is not left for a copy (SP-355: nor for a song past the window)
                        // (review 5) still a guess: a live note may correct it once (begin's second pass ends the guess)
                        try { reader.release(); } catch (Throwable ignored) { } // (review 6) one reader at a time
                        reader = null;
                        double[] c = readPlaying(url, pl, 0, win, guard, dlog, to, est > CAP_BYTES, overCap);
                        refused[0] += c[0];
                        refused[1] += c[1];
                    } else {
                    if (est > CAP_BYTES) { bb.add(CAP_BYTES - OVER_CAP_BYTES); overCap[0] = true; }
                    // SP-359: sound alone (MP4, or a Matroska file read by ranges): a song past 130 s is heard to its end on the playing
                    // file, no other file is opened (TV 12-22 Band of Brothers S1E3: 20 of the 26 s before the jump went on changing files)
                    double farTo = stated > 0 ? Math.min(STANDIN_MAX_S, stated) : to;
                    double[] planned = est <= CAP_BYTES && farTo > to ? reader.plannedRead(0.0, farTo) : null;
                    boolean cheap = cheapFar(planned, farTo);
                    line(log, "theme-live prelisten direct limit=" + (cheap ? "240 why=cheap" : "130 why=" + (planned != null ? "not-cheap" : est > CAP_BYTES ? "heavy" : "no-plan"))
                            + (planned == null ? "" : " est_mb_per_s=" + Math.round(planned[0] / farTo / 1e4) / 100.0 + " est_s=" + r1(planned[1])));
                    if (cheap) {
                        farFrom[0] = src.bytesFetched();
                        win.readFar();
                        to = farTo; // the stage's limit (the song's end) stops it sooner
                    }
                    win.readTrack(chosen, rec[0], rec[1], ti == null ? 0 : rec[2]);
                    win.relang(win.playerLang); // asked() keeps it from re-asking the language this read already asked for // (review 6) the player's language came while the track was being chosen: start over
                    try {
                        if (win.relangTo.isEmpty()) reader.read(0.0, to, win.sink()); // (review 7) a relang just now: this pass ends
                    } catch (Throwable bad) {
                        if (sp347.get() != 1) throw bad;
                    }
                    if (sp347.compareAndSet(1, 2) && win.relangTo.isEmpty() && !win.stopped()) { // a relang meanwhile: the next pass decides
                        // SP-347: slow: the light copy from its second 0 (the sound read so far is gone); every copy refused:
                        // the playing file again from 0, as before
                        win.lateLine(log, ""); // SP-347f
                        line(log, "theme-live prelisten sp347 slow-direct sound=" + r1(sp347At[0]) + " after_ms=" + (long) sp347At[1]
                                + " planned=" + slowPlan.size());
                        try { reader.release(); } catch (Throwable ignored) { } // (review 6) one reader at a time
                        reader = null;
                        // (review 7) the plan's name guard on the player's language when it came meanwhile
                        String pl3 = win.langGuess && !win.playerLang.isEmpty() ? win.playerLang : planLang;
                        List<String[]> plan3 = pl3.equals(planLang) ? slowPlan : sp220Plan(CAP_BYTES + 1, copiesOf(url), url, playBytes, stated, pl3);
                        other = standIn(plan3, stated, lang, channels, win, src, guard, dlog, log, refused);
                        if (other == null && !win.stopped() && win.relangTo.isEmpty()) {
                            String back = win.langGuess && !win.playerLang.isEmpty() ? win.playerLang : chosen;
                            double[] again = readPlaying(url, back, back.equals(normLang(lang)) ? channels : 0, win, guard, dlog, to, false, overCap);
                            refused[0] += again[0];
                            refused[1] += again[1];
                        }
                    }
                    }
                }
            } finally {
                win.activeSrc = null;
                if (reader != null) try { reader.release(); } catch (Throwable ignored) { }
            }
            double mb = 0;
            int reqs = 0;
            try { mb = src.bytesFetched() / 1048576.0; reqs = src.requests(); } catch (Throwable ignored) { }
            if (other != null) { mb += other[0]; reqs += (int) other[1]; }
            mb += refused[0];
            reqs += (int) refused[1];
            return new double[]{mb, reqs};
        }

        /**
         * SP-359: the head start's reads, of the playing file and of its light copy, take the next free place at the link gate ahead of the
         * worker's probes, as the playing file's other reads do (SP-67b). Same slots, spacing and backoff. TV 12-22: the copy
         * waited 3.7 s (The Last of Us) and 5.6 s (The Glory) behind four probes.
         */
        private static app.tikkamasalla.stremio.oneahead.demux.RangeSource first(String url, app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard,
                                                                              app.tikkamasalla.stremio.oneahead.demux.ByteBudget budget) {
            app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource s = OneAheadAndroid.source(url, guard, budget, PACE_BPS);
            s.sp67bTarget = true;
            return s;
        }

        /** SP-347: the playing file read from its second 0 on a fresh reader: after its slow read was left for copies that all
         *  refused, or on the language the player chose after the first reader had taken a guessed track. */
        private static double[] readPlaying(String url, String lang, int channels, Window win, app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard,
                                            app.tikkamasalla.stremio.oneahead.demux.DemuxLog dlog, double to, boolean dense, boolean[] overCap) throws Exception {
            // priced over the cap: the playing copy's smaller allowance and its dense rule, as on the first reader
            app.tikkamasalla.stremio.oneahead.demux.RangeSource src = first(url, guard, new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(dense ? OVER_CAP_BYTES : CAP_BYTES));
            if (dense) overCap[0] = true;
            win.activeSrc = src;
            app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader reader = new app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader(src, OneAheadAndroid.decoders(dlog),
                    guard, new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(Long.MAX_VALUE), ThemeLiveFeed.RAW_SR, dlog);
            try {
                reader.setOverlap(true);
                reader.setFastDecimation(true);
                List<app.tikkamasalla.stremio.oneahead.demux.TrackInfo> all = reader.tracks();
                win.asked(lang);
                app.tikkamasalla.stremio.oneahead.demux.TrackInfo ti = reader.prepare(new app.tikkamasalla.stremio.oneahead.demux.TrackChooser.Request(lang, channels));
                int[] rec = trackRecord(all, ti);
                win.readTrack(ti == null ? "" : normLang(ti.language), rec[0], rec[1], ti == null ? 0 : rec[2]);
                win.relang(win.playerLang); // (review 8) as on the first reader
                if (win.relangTo.isEmpty()) reader.read(0.0, to, win.sink());
                return new double[]{src.bytesFetched() / 1048576.0, src.requests()};
            } finally {
                win.activeSrc = null;
                try { reader.release(); } catch (Throwable ignored) { }
            }
        }

        /**
         * SP-220: reads the first copy of the plan whose chosen track has the wanted language and
         * whose stated length is within {@link OneAheadProxy#DURATION_GATE_S} of the playing file's.
         * {megabytes, requests} of that copy, or null when none opened so: nothing was put into the window then.
         */
        private static double[] standIn(List<String[]> plan, double playDurS, String lang, int channels, Window win,
                                        app.tikkamasalla.stremio.oneahead.demux.RangeSource playSrc,
                                        app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard,
                                        app.tikkamasalla.stremio.oneahead.demux.DemuxLog dlog, ThemeLiveStage.Logger log,
                                        double[] refused)
                throws Exception {
            int tried = 0;
            int openFails = 0;
            for (String[] row : plan) {
                if (win.badCopy(row[2])) continue; // SP-364
                if (tried >= STANDIN_MAX_TRIES || openFails >= OneAheadSmallRef.MAX_SMALL_TRIES
                        || refused[0] >= STANDIN_REFUSED_MB_CAP || win.stopped() || !win.relangTo.isEmpty()) break;
                tried++;
                final String want = win.langGuess && !win.playerLang.isEmpty() ? win.playerLang : lang; // SP-347
                app.tikkamasalla.stremio.oneahead.demux.RangeSource src = null;
                app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader reader = null;
                try {
                    String why;
                    double dur = 0, to = 0;
                    try {
                        src = first(row[0], guard, new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(CAP_BYTES));
                        win.activeSrc = src;
                        reader = new app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader(src, OneAheadAndroid.decoders(dlog),
                                guard, new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(Long.MAX_VALUE), ThemeLiveFeed.RAW_SR, dlog);
                        reader.setOverlap(true);
                        reader.setFastDecimation(true);
                        List<app.tikkamasalla.stremio.oneahead.demux.TrackInfo> all = reader.tracks();
                        win.asked(want);
                        app.tikkamasalla.stremio.oneahead.demux.TrackInfo ti =
                                reader.prepare(new app.tikkamasalla.stremio.oneahead.demux.TrackChooser.Request(want, want.equals(lang) ? channels : 0));
                        String chosen = ti == null ? "" : normLang(ti.language);
                        dur = reader.statedDurationSec();
                        to = Math.min(MAX_S, dur);
                        long est = to > 0 ? reader.estimateBytes(new double[][]{{0.0, to}}) : -1;
                        // SP-347: on to 240 s when that is priced under the cap too (review 3: a copy that fits 130 s is not
                        // refused for 240 s); the stage's limit (the song's end) stops it sooner
                        double to2 = Math.min(STANDIN_MAX_S, dur);
                        if (to2 > to && est > 0 && est <= CAP_BYTES) {
                            long est2 = reader.estimateBytes(new double[][]{{0.0, to2}});
                            if (est2 > 0 && est2 <= CAP_BYTES) to = to2;
                        }
                        if (wrongLang(chosen, want)) why = "language";
                        else if (!(dur > 0) || !(playDurS > 0) || Math.abs(dur - playDurS) > OneAheadProxy.DURATION_GATE_S) why = "duration";
                        else if (est <= 0 || est > CAP_BYTES) why = "price";
                        else {
                            why = null;
                            int[] rec = trackRecord(all, ti);
                            win.copy = row[2];
                            win.standIn(dur, to); // (review) first: the stage must never see this track as the playing file's
                            win.readTrack(chosen, rec[0], rec[1], 0); // never 'the file's only track': the player plays another file
                        }
                    } catch (Throwable bad) {
                        why = "open-fail";
                    }
                    line(log, "theme-live prelisten stand-in try=" + tried + " mb=" + (Long.parseLong(row[2]) / 1_000_000L)
                            + " dur_diff=" + r1(dur - playDurS) + " " + (why == null ? "read" : "refused why=" + why));
                    if (why != null) {
                        if ("open-fail".equals(why)) openFails++;
                        win.activeSrc = playSrc;
                        if (src != null) try { refused[0] += src.bytesFetched() / 1048576.0; refused[1] += src.requests(); } catch (Throwable ignored) { }
                        continue;
                    }
                    win.relang(win.playerLang); // (review 8) the player's language came while this copy's track was being chosen
                    if (!win.relangTo.isEmpty()) return null; // the window started over: the next pass decides
                    reader.read(0.0, to, win.sink()); // a failure from here on ends the head start: the window holds this copy's sound
                    return new double[]{src.bytesFetched() / 1048576.0, src.requests()};
                } finally {
                    if (reader != null) try { reader.release(); } catch (Throwable ignored) { }
                }
            }
            return null;
        }
    }
}
