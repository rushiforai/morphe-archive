package app.tikkamasalla.stremio.introskip;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 * Tie-break for the automatic stream pick (first play and port path): among cached files that the
 * ranker puts in the same resolution and HDR class, prefer one whose file carries usable chapter
 * marks (a named intro or credits chapter). Never changes the ranking otherwise. Knowledge comes from
 * a small persistent cache of earlier reads, then a bounded parallel read of at most three files.
 * The pure parts take their clock, prober and store as arguments so they run in plain Java tests.
 */
final class ChapterPick {
    /** At most this many files are read per pick (the winner plus the next eligible ones). */
    static final int MAX_PROBES = 3;
    /** Hard wall-clock budget for the reads of one pick; whatever has not answered counts as no chapters. */
    static final long BUDGET_MS = 800L;
    static final long POLL_MS = 15L;
    /** A chaptered file may replace the winner only when it is at least this share of the winner's size. */
    static final int MIN_SIZE_PERCENT = 90;
    static final int UNKNOWN = -2, FAILED = -1, NONE = 0, USABLE = 1;
    private static final long TTL_MS = 30L * 24L * 60L * 60L * 1000L;
    private static final int MAX_ENTRIES = 300;
    private static final String FILE = "introskip_chapprobe";

    /** One daemon worker for the waiting side of a pick (the reads themselves run on their own short threads). */
    static final java.util.concurrent.ExecutorService EXEC =
            java.util.concurrent.Executors.newSingleThreadExecutor(new java.util.concurrent.ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "AutoPickChapters");
                    t.setDaemon(true);
                    return t;
                }
            });

    interface Store {
        /** USABLE, NONE, or UNKNOWN when this file was never read (or the entry is old). */
        int get(String key);

        void put(String key, int state);
    }

    interface Prober {
        /** USABLE, NONE, or FAILED (I/O error: retryable, never stored). */
        int probe(String url);
    }

    interface Clock {
        long now();

        void sleep(long ms);
    }

    private ChapterPick() {
    }

    /** Stable identity of a file across addons and sessions: hash of file (or release) name and size. No URL, no token. */
    static String keyOf(StreamRanker.Ranked r) {
        if (r == null || r.stream == null) return "";
        String name = r.stream.fileName.length() > 0 ? r.stream.fileName : r.stream.title.split("\\r?\\n", 2)[0];
        name = name.trim().toLowerCase(Locale.ROOT);
        if (name.length() == 0) return "";
        long h = 0xcbf29ce484222325L;
        String text = name + "|" + r.meta.sizeBytes;
        for (int i = 0; i < text.length(); i++) {
            h ^= text.charAt(i);
            h *= 0x100000001b3L;
        }
        return Long.toHexString(h);
    }

    /**
     * True when alt may replace winner for its chapters. Beyond the swap rule (cached, playable link,
     * same resolution, same HDR class, requested episode): the same single/pack kind, no remux traded
     * for a non-remux, no native file traded for an AI upscale, and a size of at least MIN_SIZE_PERCENT of the
     * winner's (bitrate is quality; an unknown size on either side means no swap).
     */
    static boolean tieEligible(StreamRanker.Ranked winner, StreamRanker.Ranked alt, int reqSeason, int reqEpisode,
                               int absEpisode) {
        if (!StreamRanker.chapterSwapEligible(winner, alt, reqSeason, reqEpisode)) return false;
        if (winner.meta.remux && !alt.meta.remux) return false;
        if (alt.meta.aiUpscale && !winner.meta.aiUpscale) return false;
        if (!winner.meta.cached) return false;
        if (winner.meta.sizeBytes <= 0L || alt.meta.sizeBytes <= 0L
                || alt.meta.sizeBytes * 100L < winner.meta.sizeBytes * MIN_SIZE_PERCENT) return false;
        if (reqEpisode > 0 && multi(winner.stream, reqSeason, reqEpisode, absEpisode)
                != multi(alt.stream, reqSeason, reqEpisode, absEpisode)) return false;
        return true;
    }

    private static boolean multi(StreamRanker.Stream s, int reqSeason, int reqEpisode, int absEpisode) {
        int kind = StreamRanker.episodeKind(s, reqSeason, reqEpisode, absEpisode);
        return kind == StreamRanker.EP_MULTI || kind == StreamRanker.EP_PACK;
    }

    /** ranked[0] plus up to MAX_PROBES-1 eligible alternates, in ranked order; size 1 means nothing to decide. */
    static List<StreamRanker.Ranked> tieGroup(List<StreamRanker.Ranked> ranked, int reqSeason, int reqEpisode,
                                              int absEpisode) {
        List<StreamRanker.Ranked> out = new ArrayList<StreamRanker.Ranked>();
        if (ranked == null || ranked.isEmpty()) return out;
        StreamRanker.Ranked winner = ranked.get(0);
        out.add(winner);
        if (winner == null || winner.meta == null || !winner.meta.cached) return out;
        for (int i = 1; i < ranked.size() && out.size() < MAX_PROBES; i++) {
            if (tieEligible(winner, ranked.get(i), reqSeason, reqEpisode, absEpisode)) out.add(ranked.get(i));
        }
        return out;
    }

    /**
     * Index to pick from the known states, scanning in ranked order: the first USABLE file wins; an UNKNOWN
     * file stops the scan (-1, undecided) unless unknownAsNone; with no usable file the winner (0) stays.
     */
    static int choose(int[] states, boolean unknownAsNone) {
        for (int i = 0; i < states.length; i++) {
            if (states[i] == USABLE) return i;
            if (states[i] == UNKNOWN && !unknownAsNone) return -1;
        }
        return 0;
    }

    static int[] statesFrom(List<StreamRanker.Ranked> tie, Store store) {
        int[] s = new int[tie.size()];
        for (int i = 0; i < s.length; i++) {
            String key = keyOf(tie.get(i));
            s[i] = key.length() == 0 || store == null ? UNKNOWN : store.get(key);
        }
        return s;
    }

    /** Decision from the cache alone (no read, no wait): index, or -1 when a read is needed. */
    static int cachedChoice(List<StreamRanker.Ranked> tie, Store store) {
        if (tie == null || tie.size() < 2) return 0;
        return choose(statesFrom(tie, store), false);
    }

    /**
     * Reads the unknown files of tie in parallel within budgetMs of the clock and returns the index to pick.
     * Stops waiting as soon as the answers so far decide. Reads that answer cleanly are stored for next time,
     * even when they arrive after the budget; unanswered ones count as no chapters.
     */
    static int resolve(List<StreamRanker.Ranked> tie, Store store, Prober prober, Clock clock, long budgetMs) {
        return resolveEx(tie, store, prober, clock, budgetMs).index;
    }

    /** Result of a pick: the index chosen and whether the budget ended the wait before the answers decided. */
    static final class Outcome {
        final int index;
        final boolean cut;

        Outcome(int index, boolean cut) {
            this.index = index;
            this.cut = cut;
        }
    }

    static Outcome resolveEx(final List<StreamRanker.Ranked> tie, final Store store, final Prober prober, Clock clock,
                             long budgetMs) {
        int[] known = statesFrom(tie, store);
        int c = choose(known, false);
        if (c >= 0) return new Outcome(c, false);
        final AtomicIntegerArray res = new AtomicIntegerArray(known.length);
        final java.util.concurrent.atomic.AtomicInteger pending = new java.util.concurrent.atomic.AtomicInteger();
        for (int i = 0; i < known.length; i++) {
            res.set(i, known[i]);
            if (known[i] != UNKNOWN) continue;
            final int index = i;
            final String url = tie.get(i).stream.url;
            final String key = keyOf(tie.get(i));
            pending.incrementAndGet();
            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    int v = FAILED;
                    try {
                        v = prober.probe(url);
                    } catch (Throwable ignored) {
                        v = FAILED;
                    }
                    if ((v == USABLE || v == NONE) && key.length() > 0 && store != null) store.put(key, v);
                    res.set(index, v);
                    pending.decrementAndGet();
                }
            }, "ChapterProbe");
            t.setDaemon(true);
            t.start();
        }
        long deadline = clock.now() + budgetMs;
        while (pending.get() > 0 && clock.now() < deadline) {
            if (choose(snapshot(res), false) >= 0) break;
            clock.sleep(POLL_MS);
        }
        boolean cut = choose(snapshot(res), false) < 0;
        return new Outcome(choose(snapshot(res), true), cut);
    }

    private static int[] snapshot(AtomicIntegerArray a) {
        int[] s = new int[a.length()];
        for (int i = 0; i < s.length; i++) s[i] = a.get(i);
        return s;
    }

    /** ranked with chosen moved to the front (reason "chapters"); the same list when chosen already leads. */
    static List<StreamRanker.Ranked> promote(List<StreamRanker.Ranked> ranked, StreamRanker.Ranked chosen) {
        if (ranked == null || chosen == null || ranked.isEmpty() || ranked.get(0) == chosen) return ranked;
        List<StreamRanker.Ranked> out = new ArrayList<StreamRanker.Ranked>(ranked.size());
        out.add(new StreamRanker.Ranked(chosen.stream, chosen.score, "chapters", chosen.meta));
        for (StreamRanker.Ranked r : ranked) if (r != chosen) out.add(r);
        return out;
    }

    static final Clock REAL_CLOCK = new Clock() {
        @Override
        public long now() {
            return System.nanoTime() / 1000000L;
        }

        @Override
        public void sleep(long ms) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    };

    static final Prober BRIDGE_PROBER = new Prober() {
        @Override
        public int probe(String url) {
            return IntroSkipBridge.chapterUsable(url);
        }
    };

    /** Persistent store: one small preferences file, hashed keys, 30 days, at most 300 entries. */
    static final class PrefsStore implements Store {
        private final Context context;

        PrefsStore(Context context) {
            this.context = context;
        }

        @Override
        public synchronized int get(String key) {
            try {
                String raw = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(key, "");
                int bar = raw == null ? -1 : raw.indexOf('|');
                if (bar <= 0) return UNKNOWN;
                if (System.currentTimeMillis() - Long.parseLong(raw.substring(bar + 1)) > TTL_MS) return UNKNOWN;
                return raw.charAt(0) == '1' ? USABLE : NONE;
            } catch (Throwable ignored) {
                return UNKNOWN;
            }
        }

        @Override
        public synchronized void put(String key, int state) {
            try {
                SharedPreferences p = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
                SharedPreferences.Editor e = p.edit();
                if (p.getAll().size() >= MAX_ENTRIES) e.clear();
                e.putString(key, (state == USABLE ? "1" : "0") + "|" + System.currentTimeMillis()).apply();
            } catch (Throwable ignored) {
                // The cache is an optimisation only.
            }
        }
    }
}
