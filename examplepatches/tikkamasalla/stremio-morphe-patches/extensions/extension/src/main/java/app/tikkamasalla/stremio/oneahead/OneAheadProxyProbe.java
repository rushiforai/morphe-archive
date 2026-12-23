package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/**
 * Which same-episode rows get a head probe before the proxy pick. The bundle already carries each row's
 * size (parsed from the addon text), so the rows are tried smallest first and the first one that can be
 * the proxy (its real size at most half of the target and saving at least OneAheadProxy.MIN_SAVED_BYTES
 * over the windows, not the target's own file) ends the search; at most MAX_PROBES rows are probed.
 * Rows too big by their text size are not probed at all; rows with no size are probed only when no sized
 * row was accepted. The accept rule is OneAheadProxy.pick's own size and same-file rule, applied to the
 * probed size, so the choice does not depend on the text sizes except through the order of the search.
 * Pure: the probe, the clock and the log are injected.
 */
final class OneAheadProxyProbe {
    /** Head probe of one url: {size, headHash}, or null when it cannot be read. */
    interface Prober { long[] probe(String url); }

    /** Text sizes are rounded and may count GB as 10^9 where the file is GiB (7.4 percent): rows only clearly over half are dropped. */
    static final double SIZE_SLACK = 1.15;

    /** At most this many head probes per job; the smallest rows are tried first. */
    static final int MAX_PROBES = 3;

    /** Wall-clock cap for the whole fast probe step (12 s); probes not answered by then are abandoned. */
    static final long PROBE_CAP_MS = 12_000L;

    /** Per-probe connect/read timeout (9 s): a hanging copy frees its slot for the next copy. */
    static final long PROBE_TIMEOUT_MS = 9_000L;

    /** Tight cap when a stored theme is already on the box so fast-intro starts < 1 s after open. */
    static final long FAST_THEME_PROBE_CAP_MS = 500L;

    /** Short grace after the first usable probe answers to let better-ranked or backup in-flight probes finish. */
    static final long GRACE_MS = 500L;

    /** SP-41p: at most 2 stand-in probes in flight at once so TorBox links are never bursted. */
    static final int MAX_PARALLEL = 2;
    /**
     * SP-349: the PLAYING episode's light-copy probes in flight at once (neighbour copies keep MAX_PARALLEL). Each probe
     * is a small head read; link resolves stay bounded by DebridLinkGate (2 at a time, 500 ms apart, per-job budget).
     */
    static final int STANDIN_PARALLEL = 4;
    /**
     * SP-349: a light-copy probe that has had no first byte after this long frees its place for the next copy (12-18:
     * answered probes had their first byte at a median 1.6 s, 90 % within 3.5 s); one that has its first byte keeps
     * PROBE_TIMEOUT_MS. TV ZYe American Horror Story S3E2: 4 of 32 copies tried in 12 s, each waiting 3-9 s for nothing.
     */
    static final long STANDIN_FIRST_BYTE_MS = 4_000L;
    /** SP-349: probe threads still waiting for their first byte (thread -> start), and the thread probing each url. */
    static final java.util.concurrent.ConcurrentHashMap<Thread, Long> WAITING_FIRST_BYTE = new java.util.concurrent.ConcurrentHashMap<>();
    static final java.util.concurrent.ConcurrentHashMap<String, Thread> PROBING = new java.util.concurrent.ConcurrentHashMap<>();

    /** SP-349: marks the calling probe thread as waiting for its first byte (true) or not any more (false). */
    static void sp349Waiting(boolean waiting) {
        if (waiting) WAITING_FIRST_BYTE.put(Thread.currentThread(), System.nanoTime());
        else WAITING_FIRST_BYTE.remove(Thread.currentThread());
    }

    /** SP-349: the prober call of one url, recorded so an expiry can tell a copy that never answered. */
    static Probe sp349Probe(RichProber prober, String u) {
        PROBING.put(u, Thread.currentThread());
        try { return prober.probe(u); } catch (Throwable ignored) { return null; } finally { PROBING.remove(u, Thread.currentThread()); }
    }
    /** SP-172: kill switch (tests run the same probes with it off: main's first-answer rule). */
    static volatile boolean SP172_ENABLED = true;
    /** SP-172: how long a wanted row that answered first is held back for a better-ranked probe still in flight. */
    static final long SP172_BETTER_GRACE_MS = 1500L;

    /** SP-172: true while a probe ranked better than rank has been started and has not answered. Pure. */
    static boolean sp172BetterRunning(int started, int rank, boolean[] done) {
        for (int r = 0; r < started && r < rank && r < done.length; r++) if (!done[r]) return true;
        return false;
    }

    /** SP-41d: at most 2 header/index reads at once (bandwidth costs). */
    static final int MAX_HEADER_READS = 2;

    /** Fair gate for the header/index section of {@link #probeSource} (first-byte wait stays outside). */
    static final java.util.concurrent.Semaphore HEADER_GATE =
            new java.util.concurrent.Semaphore(MAX_HEADER_READS, true);

    /** Upper bound on total head-probe requests started in one fast probe step. */
    static final int MAX_RICH_PROBES = 18;

    /** SP-102: link permits (of the per-job budget) the probe loop never takes: one spare that the
     * SP-52 head-extension gate needs even with need=0, one for a helper or a stale-link re-resolve. */
    static final int PROBE_PERMIT_RESERVE = 2;

    /** SP-102/102b: true (log once per Result) when starting one more probe would eat the permit reserve;
     * a probe in flight may not have taken its permit yet. Used by run(), fastLoop and lateLoop. */
    private static boolean permitReserveHit(int inFlight, Result res, Consumer<String> log) {
        int left = app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().budgetLeft();
        if (left - inFlight > PROBE_PERMIT_RESERVE) return false;
        boolean first;
        synchronized (res) { first = !res.reserveLogged; res.reserveLogged = true; }
        if (first) say(log, "proxy probe-reserve left=" + left);
        return true;
    }

    /** Rich head probe: size+hash plus container duration (0 unknown), audio languages (empty unknown), and unsupported flag. */
    static final class Probe {
        final long size, headHash;
        final double dur;
        final java.util.List<String> langs;
        final boolean unsupported;
        /** Wall ms from probe start to the first header byte (-1 when no byte arrived). */
        long firstByteMs = -1L;
        /** SP-351b: bytes this probe really fetched (head + header reads), -1 when not measured. */
        long bytes = -1L;
        Probe(long size, long headHash, double dur, java.util.List<String> langs) {
            this(size, headHash, dur, langs, false);
        }
        Probe(long size, long headHash, double dur, java.util.List<String> langs, boolean unsupported) {
            this.size = size; this.headHash = headHash; this.dur = dur;
            this.langs = langs == null ? new java.util.ArrayList<>() : langs;
            this.unsupported = unsupported;
        }
        static Probe unsupported(long size, long headHash) {
            return new Probe(size, headHash, 0, null, true);
        }
    }

    /**
     * Header probe over an open RangeSource (size+hash from the first headBytes, then container
     * duration and audio tracks via AudioWindowReader). Returns {@link Probe#unsupported} when
     * the demuxer definitively rejects the container (UNSUPPORTED, MALFORMED, NO_TRACK, zero
     * audio tracks, or unexpected parser error), null on cancel/unreadable/no-range, and keeps
     * size+hash with unknown duration/languages only on non-definitive header errors (e.g. BUDGET).
     */
    static Probe probeSource(app.tikkamasalla.stremio.oneahead.demux.RangeSource source, int headBytes,
                             app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard) {
        try {
            if (source == null || (guard != null && guard.isCancelled())) return null;
            long headT0Ns = System.nanoTime();
            long firstMs = -1L;
            byte[] buf = new byte[headBytes];
            int n = 0;
            sp349Waiting(true);
            try {
                while (n < buf.length) {
                    int got = source.read(n, buf, n, buf.length - n);
                    if (got <= 0) break;
                    if (firstMs < 0) { firstMs = (System.nanoTime() - headT0Ns) / 1_000_000L; sp349Waiting(false); }
                    n += got;
                }
            } finally {
                sp349Waiting(false);
            }
            if (n <= 0 || source.length() <= 0 || (guard != null && guard.isCancelled())) return null;
            if (n < Math.min((long) headBytes, source.length())) return null;
            long size = source.length();
            long hash = OneAheadGate.headHash(buf, 0, n);
            double dur = 0;
            java.util.List<String> langs = new java.util.ArrayList<>();
            // SP-41d: header/index reads hold one of MAX_HEADER_READS permits; the first-byte
            // head read above stays outside so up to MAX_PARALLEL copies can wait for it.
            boolean headerPermit = false;
            try {
                try { HEADER_GATE.acquire(); }
                catch (InterruptedException ie) { Thread.currentThread().interrupt(); return null; }
                headerPermit = true;
                if (guard != null && guard.isCancelled()) return null;
            try {
                app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader reader =
                        new app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader(source, null, guard,
                                new app.tikkamasalla.stremio.oneahead.demux.ByteBudget(4_000_000L), Track.SR,
                                new app.tikkamasalla.stremio.oneahead.demux.DemuxLog() {
                                    @Override public void log(String m) { }
                                });
                try {
                    java.util.List<app.tikkamasalla.stremio.oneahead.demux.TrackInfo> tracks = reader.tracks();
                    dur = reader.statedDurationSec();
                    if (tracks == null || tracks.isEmpty()) {
                        Probe p = Probe.unsupported(size, hash);
                        p.firstByteMs = firstMs;
                        p.bytes = source.bytesFetched();
                        return p;
                    }
                    if (!(dur > 0)) dur = 0;
                    for (app.tikkamasalla.stremio.oneahead.demux.TrackInfo t : tracks) {
                        if (t != null && t.language != null && !t.language.isEmpty()) langs.add(t.language);
                    }
                } finally {
                    try { reader.release(); } catch (Throwable ignored) { }
                }
            } catch (app.tikkamasalla.stremio.oneahead.demux.DemuxException de) {
                if (de.kind == app.tikkamasalla.stremio.oneahead.demux.DemuxException.Kind.CANCELLED
                        || de.kind == app.tikkamasalla.stremio.oneahead.demux.DemuxException.Kind.NO_RANGE_SUPPORT) {
                    return null;
                }
                if (de.kind == app.tikkamasalla.stremio.oneahead.demux.DemuxException.Kind.UNSUPPORTED
                        || de.kind == app.tikkamasalla.stremio.oneahead.demux.DemuxException.Kind.MALFORMED
                        || de.kind == app.tikkamasalla.stremio.oneahead.demux.DemuxException.Kind.NO_TRACK) {
                    Probe p = Probe.unsupported(size, hash);
                    p.firstByteMs = firstMs;
                    p.bytes = source.bytesFetched();
                    return p;
                }
                /* non-definitive header error (e.g. BUDGET or transient IO): size+hash still stand */
            } catch (Throwable t) {
                Probe p = Probe.unsupported(size, hash);
                p.firstByteMs = firstMs;
                p.bytes = source.bytesFetched();
                return p;
            }
            Probe ok = new Probe(size, hash, dur, langs);
            ok.firstByteMs = firstMs;
            ok.bytes = source.bytesFetched();
            return ok;
            } finally {
                if (headerPermit) HEADER_GATE.release();
            }
        } catch (Throwable t) { return null; }
    }

    /** SP-351b: " bytes=N" (what the probe really fetched) on a probe line, nothing when not measured. */
    static String bytesField(Probe p) {
        return p != null && p.bytes >= 0 ? " bytes=" + p.bytes : "";
    }

    /** Head probe with duration and languages, or null when it cannot be read. */
    interface RichProber { Probe probe(String url); }

    /** A text size above this is a season-pack size (StreamRanker.PACK_SIZE_HINT_BYTES), not the episode file: the row is treated as unsized. */
    static final long TRUSTED_TEXT_MAX = 25_000_000_000L;

    /** One bundle row that became a FileRef: probed (size, hash from the probe) or the target's own file. */
    static final class Row {
        final int index;
        final String url;
        final long size, headHash;
        final boolean self;
        /** SP-50: probed container duration (0 when the header yielded none). Carried into FileRef. */
        double dur;
        /** Accepted without the wanted language (the header lists languages, none of them wanted). */
        boolean otherLang;
        /** SP-50: probed duration lands in the capped band (over 3 s, within the cap): the row is
         * kept for the two-window path only — it never counts as wanted and never sets anyWant. */
        boolean capped;
        /** Normalized probed audio language (matching language when present, else first listed, "" unknown). */
        String probedLang = "";
        /** SP-114: every probed track language, normalized, comma-joined ("und" for an unreadable one); "" unknown. */
        String langs = "";
        Row(int index, String url, long size, long headHash, boolean self) {
            this.index = index; this.url = url; this.size = size; this.headHash = headHash; this.self = self;
        }
    }

    static final class Result {
        /** Rows in bundle order (the target's own file included when it is in the bundle). */
        final List<Row> rows = new ArrayList<>();
        int probes, candidates, prefiltered;
        /** Probes started (answered + timed-out); identity/unsupported refusals counted separately. */
        int started, timedOut, identityFiltered, unsupportedFiltered;
        /** SP-102b: the probe-reserve line is logged once per Result (fast + late share it). */
        boolean reserveLogged;
        long ms;
        /** Bundle index of the row OneAheadProxy.pick will choose, -1 when none can be. */
        int chosen = -1;
        /** SP-76s gate (a): PAL/NTSC speed ratio observed in any probed same-episode copy
         * (including other-cut drops), or 0 when none matched. Updated under {@code this}. */
        volatile double sp76SpeedRatio;
        /** Real reason when nothing chosen: probe-timeout / all-filtered / none-usable (ok when chosen). */
        String reason() {
            if (chosen >= 0) return "ok";
            if (started > 0 && probes <= 0) return "probe-timeout";
            if (started <= 0 && (identityFiltered + unsupportedFiltered + prefiltered) > 0) return "all-filtered";
            return "none-usable";
        }
    }

    private OneAheadProxyProbe() {}

    /**
     * urls[i] is null for a row that is not usable (not direct http); sizes[i] is the bundle size, 0 when unknown.
     * The target's own url is not probed: its measured identity is reused.
     */
    static Result run(String[] urls, long[] sizes, String targetUrl, long targetSize, long targetHash,
                      Prober prober, LongSupplier clockMs, BooleanSupplier cancelled, Consumer<String> log) {
        return run(urls, sizes, null, 0, 0, 0, targetUrl, targetSize, targetHash, prober, clockMs, cancelled, log);
    }

    /**
     * The same search with release names and the wanted episode known: a row whose name declares
     * another episode, year or title than the list's consensus is never probed and never chosen
     * (log word {@code wrong-episode}), and a probed size under the reference floor for the
     * target's runtime (150 MB per hour) is {@code too-small}, never {@code ok}.
     */
    // ---- SP-351: the right episode under another title (TV 12-18: 18 of 40 sampled title refusals) ----

    /** Share of the query's titled rows a title needs to be accepted beside the consensus. */
    static final double SP351_SHARE = 0.15;
    /** SP-351c (coordinator ruling 12-19): and at least this many distinct releases (after the one-release-one-vote dedupe). */
    static final int SP351_MIN_RELEASES = 3;
    private static final java.util.regex.Pattern SP351_SEASON_TAIL =
            java.util.regex.Pattern.compile("\\s(?:season|s|series)\\s(\\d{1,2})$");
    private static final java.util.regex.Pattern SP351_NON_ALNUM = java.util.regex.Pattern.compile("[^a-z0-9]+");

    /** The file name without a folder prefix ("Season 1/Show - S01E03.mkv" is "Show - S01E03.mkv"); for the title only. */
    static String sp351File(String name) {
        if (name == null) return "";
        int cut = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        return cut >= 0 && cut < name.length() - 1 ? name.substring(cut + 1) : name;
    }

    /** Title words with a trailing "season N" dropped when N is the wanted season ("show season 2" stays). */
    static String sp351Words(String title, int wantSeason) {
        if (title == null) return "";
        String t = title.trim();
        java.util.regex.Matcher m = SP351_SEASON_TAIL.matcher(t);
        if (wantSeason > 0 && m.find() && Integer.parseInt(m.group(1)) == wantSeason) t = t.substring(0, m.start()).trim();
        return t;
    }

    /** Spacing-free key ("dan da dan" and "dandadan" are one title). */
    static String sp351Key(String words) {
        return words == null ? "" : SP351_NON_ALNUM.matcher(words.toLowerCase(java.util.Locale.ROOT)).replaceAll("");
    }

    /**
     * Titles a row may carry besides the consensus: the playing file's own (it was picked and plays), and each title that
     * at least {@link #SP351_SHARE} of the titled rows carry ({@link #SP351_MIN_RELEASES} distinct releases or more), unless it contains the consensus title or
     * another title at least as common (a sequel or spin-off: "dragon ball z" in a "dragon ball" list). A show that
     * slipped into the list is the minority by construction.
     */
    static java.util.Set<String> sp351Titles(String[] urls, String[] names, String targetUrl, OneAheadSmallRef.Consensus cons,
                                             int wantSeason, int wantEpisode) {
        java.util.Set<String> out = new java.util.HashSet<>();
        if (names == null || urls == null || cons == null) return out;
        String base = sp351Key(sp351Words(cons.title, wantSeason));
        if (!base.isEmpty()) out.add(base);
        java.util.Map<String, Integer> votes = new java.util.HashMap<>();
        OneAheadSmallRef.Consensus noTitle = sp351NoTitle(cons);
        int rows = 0;
        boolean playing = false;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (int i = 0; i < Math.min(names.length, urls.length); i++) {
            if (urls[i] == null || urls[i].isEmpty() || names[i] == null || OneAheadSmallRef.nameTitle(names[i]).isEmpty()) continue;
            String file = sp351File(names[i]);
            String k = sp351Key(sp351Words(OneAheadSmallRef.nameTitle(file), wantSeason));
            boolean target = !playing && urls[i].equals(targetUrl);
            playing |= target; // the first row of the playing url only
            if (target && !k.isEmpty()) out.add(k);
            // SP-351b: one release counts once (mirrors of one file from several add-ons are one row, one vote)
            if (!seen.add(names[i].trim().toLowerCase(java.util.Locale.ROOT))) continue;
            rows++; // a row naming one episode under a title, folder included (packs and bare names do not vote)
            if (k.isEmpty()) continue;
            // only a row that is itself this episode (episode, season, year, pack, multi), folder and file, votes
            if (OneAheadSmallRef.identitySafe(names[i], noTitle, wantSeason, wantEpisode)
                    && OneAheadSmallRef.identitySafe(file, noTitle, wantSeason, wantEpisode)) votes.merge(k, 1, Integer::sum);
        }
        for (java.util.Map.Entry<String, Integer> v : votes.entrySet()) {
            if (v.getValue() < SP351_MIN_RELEASES || v.getValue() < SP351_SHARE * rows) continue;
            boolean spinOff = !base.isEmpty() && !v.getKey().equals(base) && v.getKey().contains(base);
            for (java.util.Map.Entry<String, Integer> o : votes.entrySet()) {
                if (!o.getKey().equals(v.getKey()) && o.getValue() >= v.getValue() && v.getKey().contains(o.getKey())) spinOff = true;
            }
            if (!spinOff) out.add(v.getKey());
        }
        return out;
    }

    /** The consensus without its title: the episode, season and year checks only. */
    private static OneAheadSmallRef.Consensus sp351NoTitle(OneAheadSmallRef.Consensus cons) {
        OneAheadSmallRef.Consensus c = new OneAheadSmallRef.Consensus();
        c.season = cons.season;
        c.episode = cons.episode;
        c.year = cons.year;
        return c;
    }

    /**
     * {@link OneAheadSmallRef#identitySafe}, or (SP-351) a title among {@code titles} read from the file name (folder
     * prefix dropped), with the whole name, folder included, still passing every episode, season, year, pack and
     * multi-episode check.
     */
    static boolean sp351Safe(String name, OneAheadSmallRef.Consensus cons, java.util.Set<String> titles, int wantSeason, int wantEpisode) {
        if (OneAheadSmallRef.identitySafe(name, cons, wantSeason, wantEpisode)) return true;
        return sp351TitleOk(name, cons, titles, wantSeason, wantEpisode);
    }

    /** The title path of {@link #sp351Safe} alone (SP-351b: also the neighbour-copy rule in OneAheadSmallRef.identitySafe). */
    static boolean sp351TitleOk(String name, OneAheadSmallRef.Consensus cons, java.util.Set<String> titles, int wantSeason, int wantEpisode) {
        if (titles == null || titles.isEmpty() || name == null || cons == null) return false;
        String file = sp351File(name);
        String key = sp351Key(sp351Words(OneAheadSmallRef.nameTitle(file), wantSeason));
        if (key.isEmpty() || OneAheadSmallRef.nameEpisode(file) == null || !titles.contains(key)) return false;
        OneAheadSmallRef.Consensus noTitle = sp351NoTitle(cons);
        return OneAheadSmallRef.identitySafe(name, noTitle, wantSeason, wantEpisode)
                && (file.equals(name) || OneAheadSmallRef.identitySafe(file, noTitle, wantSeason, wantEpisode));
    }

    static Result run(String[] urls, long[] sizes, String[] names, int wantSeason, int wantEpisode,
                      double targetDurSec, String targetUrl, long targetSize, long targetHash,
                      Prober prober, LongSupplier clockMs, BooleanSupplier cancelled, Consumer<String> log) {
        Result res = new Result();
        final long floorBytes = targetDurSec > 0 ? OneAheadGate.smallRefFloor(targetDurSec) : 0;
        OneAheadSmallRef.Consensus cons = null;
        if (names != null) {
            List<String[]> named = new ArrayList<>();
            for (int i = 0; i < urls.length; i++) {
                named.add(new String[]{urls[i] == null ? "" : urls[i], i < names.length && names[i] != null ? names[i] : ""});
            }
            cons = OneAheadSmallRef.consensusOf(named);
        }
        final OneAheadSmallRef.Consensus identity = cons;
        final java.util.Set<String> sp351Titles = sp351Titles(urls, names, targetUrl, cons, wantSeason, wantEpisode); // SP-351
        final int wSeason = wantSeason, wEpisode = wantEpisode;
        long t0 = clockMs.getAsLong();
        String targetName = "";
        if (names != null) {
            for (int i = 0; i < urls.length && i < names.length; i++) {
                if (urls[i] != null && urls[i].equals(targetUrl)) { targetName = names[i] == null ? "" : names[i]; break; }
            }
        }
        boolean isNew = names != null;
        List<Integer> known = new ArrayList<>(), unknown = new ArrayList<>();
        for (int i = 0; i < urls.length; i++) {
            String u = urls[i];
            if (u == null || u.length() == 0) continue;
            if (u.equals(targetUrl)) { res.rows.add(new Row(i, u, targetSize, targetHash, true)); continue; }
            if (identity != null && !sp351Safe(
                    i < names.length && names[i] != null ? names[i] : "", identity, sp351Titles, wSeason, wEpisode)) {
                say(log, "oneahead proxy probe row=" + i + " size="
                        + ((sizes != null && i < sizes.length ? sizes[i] : 0) + 500_000L) / 1_000_000L
                        + " ms=0 result=wrong-episode");
                res.identityFiltered++;
                continue;
            }
            if (unsupportedCandidate(names != null && i < names.length ? names[i] : null, u)) {
                say(log, "oneahead proxy probe row=" + i + " size="
                        + ((sizes != null && i < sizes.length ? sizes[i] : 0) + 500_000L) / 1_000_000L
                        + " ms=0 result=unsupported-container");
                res.unsupportedFiltered++;
                continue;
            }
            res.candidates++;
            long text = sizes != null && i < sizes.length ? sizes[i] : 0;
            if (text > TRUSTED_TEXT_MAX) text = 0;
            if (text > 0 && targetSize > 0 && (double) text * 2 > targetSize * SIZE_SLACK) {
                res.prefiltered++;
                dropLog(log, i, text, targetDurSec, "too-big");
                continue;
            }
            if (text > 0 && targetDurSec > 0
                    && OneAheadSmallRef.first240Bytes(text, targetDurSec)
                    > OneAheadSmallRef.STANDIN_FIRST240_MAX_BYTES * SIZE_SLACK) {
                res.prefiltered++;
                dropLog(log, i, text, targetDurSec, "ceiling");
                continue;
            }
            if (text > 0) known.add(i); else unknown.add(i);
        }
        final long[] sz = sizes == null ? new long[0] : sizes;
        int okCount = 0;
        if (!isNew) {
            Integer[] order = known.toArray(new Integer[0]);
            Arrays.sort(order, (a, b) -> sz[a] != sz[b] ? Long.compare(sz[a], sz[b]) : Integer.compare(a, b));
            for (int k = 0; k < order.length && okCount == 0 && res.probes < MAX_PROBES; k++) {
                if (probeOne(order[k], urls, sz, targetSize, targetHash,
                        floorBytes, targetDurSec, prober, clockMs, cancelled, log, res, false)) okCount++;
            }
            if (okCount == 0) for (int i : unknown) {
                if (res.probes >= MAX_PROBES) break;
                probeOne(i, urls, sz, targetSize, targetHash, floorBytes, targetDurSec, prober, clockMs, cancelled, log, res, false);
            }
        } else {
            for (int idx : OneAheadProxy.orderBySource(targetName, names, sz, known)) {
                if (res.probes >= MAX_PROBES || okCount >= OneAheadRunner.MAX_PROXY_TRIES) break;
                if (probeOne(idx, urls, sz, targetSize, targetHash,
                        floorBytes, targetDurSec, prober, clockMs, cancelled, log, res, true)) okCount++;
            }
            if (okCount == 0) for (int i : OneAheadProxy.orderBySource(targetName, names, sz, unknown)) {
                if (res.probes >= MAX_PROBES || okCount >= OneAheadRunner.MAX_PROXY_TRIES) break;
                if (probeOne(i, urls, sz, targetSize, targetHash, floorBytes, targetDurSec, prober, clockMs, cancelled, log, res, true)) okCount++;
            }
        }
        res.rows.sort((a, b) -> Integer.compare(a.index, b.index));
        long best = Long.MAX_VALUE;
        for (Row r : res.rows) {
            if (!acceptable(r.size, r.headHash, targetSize, targetHash, targetDurSec) || r.self) continue;
            if (floorBytes > 0 && r.size < floorBytes) continue;
            if (r.size < best) { best = r.size; res.chosen = r.index; }
        }
        res.ms = clockMs.getAsLong() - t0;
        say(log, "oneahead proxy probes=" + res.probes + " ms=" + res.ms + " chosen=" + (res.chosen < 0 ? "none" : String.valueOf(res.chosen))
                + " candidates=" + res.candidates + " prefiltered=" + res.prefiltered);
        return res;
    }

    /** OneAheadProxy.pick's size and same-file rule on a probed row (unknown runtime: full sizes). Legacy 4-arg overload keeps no ceiling (tests); production 5/6-arg paths fail closed on unknown durations via standInCostOk (unknown priceDur refuses; known-short under 60 s refuses). The probe path keeps the priceDur guard so ranking/parallelism tests with unknown durations (Sp15/Sp31, header gives no duration) still collect rows; in production the header virtually always prices (MALFORMED when dur <= 0), so both-unknown never passes there. PickOrdered/sizePass (metadata path, listed durations often 0) fail closed without the guard. */
    static boolean acceptable(long size, long hash, long targetSize, long targetHash) {
        if (size <= 0) return false;
        if (targetSize > 0 && !OneAheadProxy.sizeRule(size, targetSize, 0)) return false;
        if (size == targetSize && hash != 0 && hash == targetHash) return false;
        return true;
    }

    static boolean acceptable(long size, long hash, long targetSize, long targetHash, double targetDurSec) {
        return acceptable(size, hash, targetSize, targetHash, targetDurSec, 0);
    }

    /** SP-41o: stand-ins also obey the real-size ceiling (probed duration preferred over target runtime). SP-41z: stand-ins judge first-240 s cost, not whole-file rate. Unknown priceDur keeps the historic bypass so ranking/parallelism probe tests with unknown durations (Sp15/Sp31, header gives no duration) still collect rows; in production the header virtually always prices (MALFORMED when dur <= 0), so both-unknown never passes there. Known-short under 60 s (10 s clip) is refused via standInCostOk even when the target runtime is unknown. PickOrdered/sizePass (metadata path, listed durations often 0) fail closed without the guard. */
    static boolean acceptable(long size, long hash, long targetSize, long targetHash,
                              double targetDurSec, double probedDurSec) {
        if (size <= 0) return false;
        if (targetSize > 0 && !OneAheadProxy.sizeRule(size, targetSize, targetDurSec)) return false;
        if (size == targetSize && hash != 0 && hash == targetHash) return false;
        double priceDur = probedDurSec > 0 ? probedDurSec : targetDurSec;
        return !(priceDur > 0 && !OneAheadSmallRef.standInCostOk(size, priceDur));
    }

    /** SP-41z per-row drop line: gate word with numbers, no URL. */
    static void dropLog(java.util.function.Consumer<String> log, int idx, long size, double dur, String reason) {
        long mb = (size + 500_000L) / 1_000_000L;
        long first240 = Math.round(OneAheadSmallRef.first240Bytes(size, dur) / 1_000_000.0);
        say(log, "oneahead proxy drop row=" + idx + " size=" + mb + " dur=" + Math.round(dur)
                + " first240=" + first240 + " reason=" + reason);
    }

    private static boolean probeOne(int i, String[] urls, long[] sizes, long targetSize, long targetHash,
                                    long floorBytes, double targetDurSec, Prober prober, LongSupplier clockMs, BooleanSupplier cancelled,
                                    Consumer<String> log, Result res, boolean onlyOk) {
        if (cancelled != null && cancelled.getAsBoolean()) {
            say(log, "cancel seen in=probe after_ms=0");
            return false;
        }
        long s = clockMs.getAsLong();
        long[] id = prober.probe(urls[i]);
        if (cancelled != null && cancelled.getAsBoolean()) {
            say(log, "cancel seen in=probe after_ms=" + Math.max(0L, clockMs.getAsLong() - s));
            return false;
        }
        long ms = clockMs.getAsLong() - s;
        res.probes++;
        String why;
        long shown = i < sizes.length ? sizes[i] : 0;
        boolean ok = false;
        if (id == null) why = "probe-failed";
        else {
            shown = id[0];
            if (id[0] == targetSize && id[1] != 0 && id[1] == targetHash) why = "same-file";
            else if (!acceptable(id[0], id[1], targetSize, targetHash, targetDurSec)) why = "too-big";
            else if (floorBytes > 0 && id[0] < floorBytes) why = "too-small";
            else { why = "ok"; ok = true; }
            if (!onlyOk || ok) res.rows.add(new Row(i, urls[i], id[0], id[1], false));
        }
        say(log, "oneahead proxy probe row=" + i + " size=" + (shown + 500_000L) / 1_000_000L + " ms=" + ms + " result=" + why + " firstMs=-1");
        return ok;
    }

    /**
     * Fast probe step: same ordering as {@link #run} with names (same-source first, then smallest),
     * running a rolling window of up to {@link #MAX_PARALLEL} first-byte waits at once (at most
     * {@link #MAX_HEADER_READS} header/index reads) up to {@link #MAX_RICH_PROBES}
     * total under a {@link #PROBE_CAP_MS} wall-clock cap (no per-batch cut). As each probe answers,
     * checks needing no window read run: duration within DURATION_GATE_S when both known (refused as
     * other-cut), the wanted language noted when the header lists languages (accepted as ok-other-lang
     * when absent, handed over only when no wanted-language row was accepted). On the grace path
     * ({@code graceMs > 0}), once a wanted-language row is in hand no new probes start and at most
     * {@link #GRACE_MS} grace is given for better-ranked or backup in-flight probes to finish; on the
     * no-grace fast path ({@code graceMs <= 0}), up to {@link #MAX_PARALLEL} concurrent probes keep starting until
     * {@code stopAfterWanted} wanted rows are in hand or the cap expires; with only other-language rows in hand
     * probing keeps starting new rows until the cap, so a wanted-language row wins whenever it answers
     * in time; probes still running at exit are cancelled and logged as {@code probe-timeout} with
     * their real running time.
     * When no row survives logs {@code oneahead proxy none usable}. Pure except threads.
     */
    static Result run(String[] urls, long[] sizes, String[] names, int wantSeason, int wantEpisode,
                          double targetDurSec, String targetUrl, long targetSize, long targetHash,
                          String wantLang, RichProber prober, LongSupplier clockMs,
                          BooleanSupplier cancelled, Consumer<String> log) {
        return run(urls, sizes, names, wantSeason, wantEpisode, targetDurSec, targetUrl, targetSize,
                targetHash, wantLang, prober, clockMs, cancelled, log,
                PROBE_CAP_MS, GRACE_MS, OneAheadRunner.MAX_PROXY_TRIES);
    }

    /**
     * SP-299: at-pick stand-in header pre-probe using catalog planDurSec for rough clip/ceiling
     * filtering while deferring the exact 3 s / durationCapSec cut check until ExoPlayer reports
     * the true target duration (validated via {@link #filterPreProbed}).
     */
    static Result runPreProbe(String[] urls, long[] sizes, String[] names, int wantSeason, int wantEpisode,
                              double planDurSec, String targetUrl, long targetSize, long targetHash,
                              String wantLang, RichProber prober, LongSupplier clockMs,
                              BooleanSupplier cancelled, Consumer<String> log,
                              long capMs, int stopAfterWanted) {
        return runInternal(urls, sizes, names, wantSeason, wantEpisode, planDurSec, targetUrl,
                targetSize, targetHash, wantLang, prober, clockMs, cancelled, log,
                capMs, 0L, stopAfterWanted, true);
    }

    /**
     * SP-299: applies exact target-duration, size, floor, PAL speed-ratio, and audio-language
     * rules to rows already header-probed during startup. Returns a fresh Result with chosen >= 0
     * only when a valid stand-in survives exact verification.
     */
    static Result filterPreProbed(Result pre, double exactTargetDurSec, long targetSize, long targetHash,
                                  String wantLang, Consumer<String> log) {
        Result out = new Result();
        if (pre == null) return out;
        out.probes = pre.probes;
        out.candidates = pre.candidates;
        out.prefiltered = pre.prefiltered;
        out.started = pre.started;
        out.timedOut = pre.timedOut;
        out.identityFiltered = pre.identityFiltered;
        out.unsupportedFiltered = pre.unsupportedFiltered;
        out.ms = pre.ms;
        out.sp76SpeedRatio = 0.0; // SP-299 R2: always compute against exactTargetDurSec, never copy catalogue pre-probe ratio
        final long floorBytes = exactTargetDurSec > 0 ? OneAheadGate.smallRefFloor(exactTargetDurSec) : 0;
        final String wantNorm = normLang(wantLang);
        for (Row r : pre.rows) {
            if (r == null) continue;
            if (r.self) {
                out.rows.add(new Row(r.index, r.url, r.size, r.headHash, true));
                continue;
            }
            if (r.size == targetSize && r.headHash != 0 && r.headHash == targetHash) {
                dropLog(log, r.index, r.size, r.dur > 0 ? r.dur : exactTargetDurSec, "same-file");
                continue;
            }
            if (exactTargetDurSec > 0 && r.dur > 0 && !(floorBytes > 0 && r.size < floorBytes)
                    && out.sp76SpeedRatio == 0) {
                double sr = Sp76SpeedRetry.matchRatio(exactTargetDurSec, r.dur);
                if (sr != 0) out.sp76SpeedRatio = sr;
            }
            double priceDur = r.dur > 0 ? r.dur : exactTargetDurSec;
            if (!acceptable(r.size, r.headHash, targetSize, targetHash, exactTargetDurSec, r.dur)) {
                boolean halfFail = targetSize > 0 && !OneAheadProxy.sizeRule(r.size, targetSize, exactTargetDurSec);
                dropLog(log, r.index, r.size, priceDur > 0 ? priceDur : 0, halfFail ? "too-big" : "ceiling");
                continue;
            }
            if (floorBytes > 0 && r.size < floorBytes) {
                dropLog(log, r.index, r.size, priceDur > 0 ? priceDur : 0, "too-small");
                continue;
            }
            boolean capped = false;
            if (exactTargetDurSec > 0 && r.dur > 0
                    && Math.abs(r.dur - exactTargetDurSec) > OneAheadProxy.DURATION_GATE_S) {
                capped = Math.abs(r.dur - exactTargetDurSec) <= OneAheadProxy.durationCapSec(exactTargetDurSec);
                if (!capped) {
                    say(log, "oneahead proxy probe row=" + r.index + " size=" + (r.size + 500_000L) / 1_000_000L
                            + " ms=0 result=other-cut dur=" + r.dur + " firstMs=-1");
                    dropLog(log, r.index, r.size, r.dur, "other-cut");
                    continue;
                }
                dropLog(log, r.index, r.size, r.dur, "other-cut-capped");
            }
            boolean otherLang = false;
            String probedLang = "";
            if (r.langs != null && !r.langs.isEmpty()) {
                String first = "";
                boolean has = false;
                for (String tok : r.langs.split(",")) {
                    String n = normLang(tok);
                    if (n.isEmpty() || "und".equals(n)) continue;
                    if (first.isEmpty()) first = n;
                    if (!wantNorm.isEmpty() && wantNorm.equals(n)) has = true;
                }
                if (!wantNorm.isEmpty() && !first.isEmpty()) {
                    otherLang = !has;
                    probedLang = has ? wantNorm : first;
                } else if (!first.isEmpty()) {
                    probedLang = first;
                }
            }
            Row copy = new Row(r.index, r.url, r.size, r.headHash, false);
            copy.dur = r.dur;
            copy.capped = capped;
            copy.otherLang = otherLang;
            copy.probedLang = probedLang;
            copy.langs = r.langs == null ? "" : r.langs;
            out.rows.add(copy);
        }
        out.rows.sort((a, b) -> Integer.compare(a.index, b.index));
        boolean anyWant = false;
        for (Row r : out.rows) if (!r.self && !r.otherLang && !r.capped) { anyWant = true; break; }
        if (anyWant) {
            java.util.Iterator<Row> it = out.rows.iterator();
            while (it.hasNext()) {
                Row r = it.next();
                if (!r.self && (r.otherLang || r.capped)) {
                    if (r.otherLang) dropLog(log, r.index, r.size, exactTargetDurSec, "other-lang");
                    it.remove();
                }
            }
        }
        long best = Long.MAX_VALUE, bestCapped = Long.MAX_VALUE;
        int chosenPlain = -1, chosenCapped = -1;
        for (Row r : out.rows) {
            if (r.self) continue;
            if (!acceptable(r.size, r.headHash, targetSize, targetHash, exactTargetDurSec, r.dur)) continue;
            if (r.capped) {
                if (r.size < bestCapped) { bestCapped = r.size; chosenCapped = r.index; }
            } else if (r.size < best) {
                best = r.size; chosenPlain = r.index;
            }
        }
        out.chosen = chosenPlain >= 0 ? chosenPlain : chosenCapped;
        return out;
    }

    static Result run(String[] urls, long[] sizes, String[] names, int wantSeason, int wantEpisode,
                          double targetDurSec, String targetUrl, long targetSize, long targetHash,
                          String wantLang, RichProber prober, LongSupplier clockMs,
                          BooleanSupplier cancelled, Consumer<String> log,
                          long capMs, long graceMs, int stopAfterWanted) {
        return runInternal(urls, sizes, names, wantSeason, wantEpisode, targetDurSec, targetUrl,
                targetSize, targetHash, wantLang, prober, clockMs, cancelled, log,
                capMs, graceMs, stopAfterWanted, false);
    }

    private static Result runInternal(String[] urls, long[] sizes, String[] names, int wantSeason, int wantEpisode,
                          double targetDurSec, String targetUrl, long targetSize, long targetHash,
                          String wantLang, RichProber prober, LongSupplier clockMs,
                          BooleanSupplier cancelled, Consumer<String> log,
                          long capMs, long graceMs, int stopAfterWanted, boolean deferCutGate) {
        final long effCap = Math.max(1L, capMs);
        final long effGrace = Math.max(0L, graceMs);
        final int effStop = Math.max(1, stopAfterWanted);
        Result res = new Result();
        final long floorBytes = targetDurSec > 0 ? OneAheadGate.smallRefFloor(targetDurSec) : 0;
        OneAheadSmallRef.Consensus cons = null;
        if (names != null) {
            List<String[]> named = new ArrayList<>();
            for (int i = 0; i < urls.length; i++) {
                named.add(new String[]{urls[i] == null ? "" : urls[i], i < names.length && names[i] != null ? names[i] : ""});
            }
            cons = OneAheadSmallRef.consensusOf(named);
        }
        final OneAheadSmallRef.Consensus identity = cons;
        final java.util.Set<String> sp351Titles = sp351Titles(urls, names, targetUrl, cons, wantSeason, wantEpisode); // SP-351
        final int wSeason = wantSeason, wEpisode = wantEpisode;
        long t0 = clockMs.getAsLong();
        List<Integer> known = new ArrayList<>(), unknown = new ArrayList<>();
        for (int i = 0; i < urls.length; i++) {
            String u = urls[i];
            if (u == null || u.length() == 0) continue;
            if (u.equals(targetUrl)) { res.rows.add(new Row(i, u, targetSize, targetHash, true)); continue; }
            if (identity != null && !sp351Safe(
                    i < names.length && names[i] != null ? names[i] : "", identity, sp351Titles, wSeason, wEpisode)) {
                say(log, "oneahead proxy probe row=" + i + " size="
                        + ((sizes != null && i < sizes.length ? sizes[i] : 0) + 500_000L) / 1_000_000L
                        + " ms=0 result=wrong-episode");
                res.identityFiltered++;
                continue;
            }
            if (unsupportedCandidate(names != null && i < names.length ? names[i] : null, u)) {
                say(log, "oneahead proxy probe row=" + i + " size="
                        + ((sizes != null && i < sizes.length ? sizes[i] : 0) + 500_000L) / 1_000_000L
                        + " ms=0 result=unsupported-container");
                res.unsupportedFiltered++;
                continue;
            }
            res.candidates++;
            long text = sizes != null && i < sizes.length ? sizes[i] : 0;
            if (text > TRUSTED_TEXT_MAX) text = 0;
            if (text > 0 && targetSize > 0 && (double) text * 2 > targetSize * SIZE_SLACK) {
                res.prefiltered++;
                dropLog(log, i, text, targetDurSec, "too-big");
                continue;
            }
            if (text > 0 && targetDurSec > 0
                    && OneAheadSmallRef.first240Bytes(text, targetDurSec)
                    > OneAheadSmallRef.STANDIN_FIRST240_MAX_BYTES * SIZE_SLACK) {
                res.prefiltered++;
                dropLog(log, i, text, targetDurSec, "ceiling");
                continue;
            }
            if (text > 0) known.add(i); else unknown.add(i);
        }
        String targetName = "";
        if (names != null) {
            for (int i = 0; i < urls.length && i < names.length; i++) {
                if (urls[i] != null && urls[i].equals(targetUrl)) { targetName = names[i] == null ? "" : names[i]; break; }
            }
        }
        final long[] sz = sizes == null ? new long[0] : sizes;
        List<Integer> order = orderStandIns(targetName, names == null ? new String[0] : names, sz, wantLang, known, unknown);
        String wantNorm = normLang(wantLang);
        long wallT0 = System.nanoTime();
        int usable = 0;
        // Wanted-language rows in hand (subset of usable): only they stop the search for more.
        int wanted = 0;
        int limit = Math.min(order.size(), MAX_RICH_PROBES);
        ExecutorService pool = probePool();
        try {
            CompletionService<ProbeDone> cs = new ExecutorCompletionService<>(pool);
            List<Future<ProbeDone>> futs = new ArrayList<>(limit);
            boolean[] done = new boolean[limit];
            boolean[] stalled = new boolean[limit];
            long[] startClock = new long[limit];
            long[] startWallNs = new long[limit];
            int started = 0;
            int inFlight = 0;
            int bestUsableRank = Integer.MAX_VALUE;
            long graceStartClock = -1L;
            long graceStartWallNs = -1L;
            // SP-41d: up to 6 first-byte waits at a time (header reads gated to 2 inside probeSource).
            final int par = STANDIN_PARALLEL; // SP-349
            while (true) {
                if (cancelled != null && cancelled.getAsBoolean()) {
                    say(log, "cancel seen in=probe after_ms=" + Math.max(0L, clockMs.getAsLong() - t0));
                    break;
                }
                long nowClock = clockMs.getAsLong();
                long nowWallNs = System.nanoTime();
                long elapsed = Math.max(nowClock - t0, (nowWallNs - wallT0) / 1_000_000L);
                long totalLeft = effCap - elapsed;
                if (totalLeft <= 0) break;
                // SP-31d: a hanging copy frees its slot after the per-probe timeout, but only
                // when more copies remain to try (a slow last copy still hands over up to the cap).
                if ((wanted == 0 || (effGrace <= 0L && wanted < effStop)) && started < limit) {
                    inFlight -= expireStalled(futs, done, stalled, startWallNs, order, sz, log, urls);
                }
                if (wanted == 0 || (effGrace <= 0L && wanted < effStop)) {
                    while (inFlight < par && started < limit
                            && !app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff()) {
                        if (permitReserveHit(inFlight, res, log)) break; // SP-102: keep the head-extension spare
                        final int rank = started++;
                        final int idx = order.get(rank);
                        final String u = urls[idx];
                        startClock[rank] = clockMs.getAsLong();
                        startWallNs[rank] = System.nanoTime();
                        futs.add(cs.submit(new Callable<ProbeDone>() {
                            @Override public ProbeDone call() {
                                long s = clockMs.getAsLong();
                                Probe pr;
                                pr = sp349Probe(prober, u);
                                return new ProbeDone(rank, idx, pr, Math.max(0L, clockMs.getAsLong() - s));
                            }
                        }));
                        inFlight++;
                    }
                }
                if (inFlight == 0) break;
                long wait = totalLeft;
                if (wanted > 0) {
                    if (effGrace <= 0L && wanted >= effStop) {
                        boolean betterRunning = false;
                        for (int r = 0; r < started && r < bestUsableRank; r++) {
                            if (!done[r]) { betterRunning = true; break; }
                        }
                        if (!betterRunning) break;
                        long rankElapsed = Math.max(nowClock - graceStartClock, (nowWallNs - graceStartWallNs) / 1_000_000L);
                        if (wanted >= effStop && rankElapsed > 200L) break;
                        wait = Math.min(wait, 10L);
                    } else if (effGrace <= 0L) {
                        wait = Math.min(wait, 10L);
                    } else {
                        boolean betterRunning = false;
                        for (int r = 0; r < started && r < bestUsableRank; r++) {
                            if (!done[r]) { betterRunning = true; break; }
                        }
                        if (!betterRunning && wanted >= effStop) break;
                        long graceElapsed = Math.max(nowClock - graceStartClock, (nowWallNs - graceStartWallNs) / 1_000_000L);
                        long graceLeft = effGrace - graceElapsed;
                        if (graceLeft <= 0) break;
                        wait = Math.min(wait, graceLeft);
                    }
                }
                Future<ProbeDone> f = cs.poll();
                if (f == null) {
                    try {
                        f = cs.poll(Math.min(wait, 10L), TimeUnit.MILLISECONDS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    if (f == null) continue;
                }
                int idxF = futs.indexOf(f);
                if (idxF < 0 || !stalled[idxF]) {
                    inFlight--;
                }
                ProbeDone pd = null;
                try { pd = f.get(); } catch (Throwable ignored) { }
                if (pd == null || done[pd.rank]) continue;
                done[pd.rank] = true;
                Row rw = recordRichProbe(pd.idx, pd.probe, pd.ms, urls, sz, targetSize, targetHash,
                        floorBytes, targetDurSec, wantNorm, log, res, deferCutGate);
                if (rw != null) {
                    usable++;
                    if (!rw.otherLang && !rw.capped) {
                        wanted++;
                        if (pd.rank < bestUsableRank) bestUsableRank = pd.rank;
                        if (graceStartWallNs < 0) {
                            graceStartClock = clockMs.getAsLong();
                            graceStartWallNs = System.nanoTime();
                        }
                    }
                }
            }
            boolean wasCancelled = cancelled != null && cancelled.getAsBoolean();
            if (!wasCancelled) {
                Future<ProbeDone> ready;
                while ((ready = cs.poll()) != null) {
                    ProbeDone pd = null;
                    try { pd = ready.get(); } catch (Throwable ignored) { }
                    if (pd != null && !done[pd.rank]) {
                        done[pd.rank] = true;
                        if (recordRichProbe(pd.idx, pd.probe, pd.ms, urls, sz, targetSize, targetHash,
                                floorBytes, targetDurSec, wantNorm, log, res, deferCutGate) != null) {
                            usable++;
                        }
                    }
                }
            }
            long endClock = clockMs.getAsLong();
            for (int r = 0; r < started; r++) {
                if (done[r]) continue;
                try { futs.get(r).cancel(true); } catch (Throwable ignored) { }
                if (!wasCancelled) {
                    int idx = order.get(r);
                    long runMs = Math.max(0L, endClock - startClock[r]);
                    say(log, "oneahead proxy probe row=" + idx + " size="
                            + ((idx < sz.length ? sz[idx] : 0) + 500_000L) / 1_000_000L
                            + " ms=" + runMs + " result=probe-timeout firstMs=-1");
                }
            }
            int doneCount = 0;
            for (boolean d : done) if (d) doneCount++;
            res.started = started;
            res.timedOut = wasCancelled ? 0 : Math.max(0, started - doneCount);
        } finally {
            pool.shutdownNow();
        }
        // Cancel any probes still running past the cap so they never hold the worker.
        res.rows.sort((a, b) -> Integer.compare(a.index, b.index));
        // Wanted-language rows keep their place ahead of other-language ones (stable otherwise):
        // when any accepted row carries the wanted language, other-language rows are not handed over.
        boolean anyWant = false;
        for (Row r : res.rows) if (!r.self && !r.otherLang && !r.capped) { anyWant = true; break; }
        if (anyWant) {
            java.util.Iterator<Row> it = res.rows.iterator();
            while (it.hasNext()) {
                Row r = it.next();
                if (!r.self && r.otherLang) {
                    dropLog(log, r.index, r.size, targetDurSec, "other-lang");
                    it.remove();
                }
            }
        }
        long best = Long.MAX_VALUE, bestCapped = Long.MAX_VALUE;
        int chosenPlain = -1, chosenCapped = -1;
        for (Row r : res.rows) {
            if (!acceptable(r.size, r.headHash, targetSize, targetHash, targetDurSec) || r.self) {
                if (!r.self) dropLog(log, r.index, r.size, targetDurSec,
                        (targetSize > 0 && !OneAheadProxy.sizeRule(r.size, targetSize, targetDurSec)) ? "too-big" : "ceiling");
                continue;
            }
            if (floorBytes > 0 && r.size < floorBytes) {
                dropLog(log, r.index, r.size, targetDurSec, "too-small");
                continue;
            }
            // A capped row is kept for the two-window path only: an exact row wins chosen.
            if (r.capped) {
                if (r.size < bestCapped) { bestCapped = r.size; chosenCapped = r.index; }
            } else if (r.size < best) { best = r.size; chosenPlain = r.index; }
        }
        res.chosen = chosenPlain >= 0 ? chosenPlain : chosenCapped;
        res.ms = clockMs.getAsLong() - t0;
        if (usable == 0) {
            say(log, "oneahead proxy none usable probes=" + res.probes + " ms=" + res.ms + " started=" + res.started);
        }
        say(log, "oneahead proxy probes=" + res.probes + " ms=" + res.ms + " chosen=" + (res.chosen < 0 ? "none" : String.valueOf(res.chosen))
                + " candidates=" + res.candidates + " prefiltered=" + res.prefiltered + " started=" + res.started);
        return res;
    }

    private static final class ProbeDone {
        final int rank, idx;
        final Probe probe;
        final long ms;
        ProbeDone(int rank, int idx, Probe probe, long ms) {
            this.rank = rank; this.idx = idx; this.probe = probe; this.ms = ms;
        }
    }

    /** Fast subset + bounded background completion (SP-31). Null late when no background needed. */
    static final class Split {
        final Result fast;
        final Late late;
        Split(Result fast, Late late) { this.fast = fast; this.late = late; }
    }

    /** Background handle: cutoff set by the runner at tryProxy entry drops later arrivals. */
    static final class Late {
        volatile boolean cutoff;
        volatile boolean done;
        final java.util.concurrent.CountDownLatch finished = new java.util.concurrent.CountDownLatch(1);
        final String episodeId;
        final long targetSize, targetHash;
        final Result result;
        Late(String episodeId, long targetSize, long targetHash) {
            this(episodeId, targetSize, targetHash, null);
        }
        Late(String episodeId, long targetSize, long targetHash, Result result) {
            this.episodeId = episodeId == null ? "" : episodeId;
            this.targetSize = targetSize; this.targetHash = targetHash;
            this.result = result;
        }
        double sp76SpeedRatio() {
            return result == null ? 0 : result.sp76SpeedRatio;
        }
        void await(long timeoutMs) {
            try { finished.await(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (Throwable ignored) { }
        }
    }

    /**
     * Fast return at {@code capMs} with background completion to {@link #PROBE_CAP_MS}.
     * Futures are NOT cancelled at the split; completion resumes at the {@code started}
     * index with deadline {@code t0 + PROBE_CAP_MS}. No {@code probe-timeout} at the split,
     * only at the final deadline. Split only when {@code capMs < PROBE_CAP_MS}; otherwise
     * behaves like {@link #run} (no background). {@code lateHandler} runs in the background
     * thread for each late usable row (Trigger converts Row to FileRef, dedups by index,
     * re-filters other-lang when any wanted present). Daemon, guard-cancelled, 10 s bound.
     */
    static Split runSplit(String[] urls, long[] sizes, String[] names, int wantSeason, int wantEpisode,
                          double targetDurSec, String targetUrl, long targetSize, long targetHash,
                          String wantLang, RichProber fastProber, RichProber lateProber,
                          LongSupplier clockMs, BooleanSupplier cancelled, Consumer<String> log,
                          long capMs, long graceMs, int stopAfterWanted,
                          String episodeId, Consumer<Row> lateHandler) {
        return runSplit(urls, sizes, names, wantSeason, wantEpisode, targetDurSec, targetUrl, targetSize,
                targetHash, wantLang, fastProber, lateProber, clockMs, cancelled, cancelled, log,
                capMs, graceMs, stopAfterWanted, episodeId, lateHandler);
    }

    static Split runSplit(String[] urls, long[] sizes, String[] names, int wantSeason, int wantEpisode,
                          double targetDurSec, String targetUrl, long targetSize, long targetHash,
                          String wantLang, RichProber fastProber, RichProber lateProber,
                          LongSupplier clockMs, BooleanSupplier fastCancelled, BooleanSupplier lateCancelled,
                          Consumer<String> log,
                          long capMs, long graceMs, int stopAfterWanted,
                          String episodeId, Consumer<Row> lateHandler) {
        if (capMs >= PROBE_CAP_MS) {
            Result r = run(urls, sizes, names, wantSeason, wantEpisode, targetDurSec, targetUrl,
                    targetSize, targetHash, wantLang, fastProber, clockMs, fastCancelled, log,
                    capMs, graceMs, stopAfterWanted);
            return new Split(r, null);
        }
        final long effGrace = Math.max(0L, graceMs);
        final int effStop = Math.max(1, stopAfterWanted);
        final Result res = new Result();
        final long floorBytes = targetDurSec > 0 ? OneAheadGate.smallRefFloor(targetDurSec) : 0;
        OneAheadSmallRef.Consensus cons = null;
        if (names != null) {
            List<String[]> named = new ArrayList<>();
            for (int i = 0; i < urls.length; i++) {
                named.add(new String[]{urls[i] == null ? "" : urls[i], i < names.length && names[i] != null ? names[i] : ""});
            }
            cons = OneAheadSmallRef.consensusOf(named);
        }
        final OneAheadSmallRef.Consensus identity = cons;
        final java.util.Set<String> sp351Titles = sp351Titles(urls, names, targetUrl, cons, wantSeason, wantEpisode); // SP-351
        final long t0 = clockMs.getAsLong();
        final long wallT0 = System.nanoTime();
        final long deadlineMs = t0 + PROBE_CAP_MS;
        List<Integer> known = new ArrayList<>(), unknown = new ArrayList<>();
        for (int i = 0; i < urls.length; i++) {
            String u = urls[i];
            if (u == null || u.length() == 0) continue;
            if (u.equals(targetUrl)) { res.rows.add(new Row(i, u, targetSize, targetHash, true)); continue; }
            if (identity != null && !sp351Safe(
                    i < names.length && names[i] != null ? names[i] : "", identity, sp351Titles, wantSeason, wantEpisode)) {
                say(log, "oneahead proxy probe row=" + i + " size="
                        + ((sizes != null && i < sizes.length ? sizes[i] : 0) + 500_000L) / 1_000_000L
                        + " ms=0 result=wrong-episode");
                res.identityFiltered++;
                continue;
            }
            if (unsupportedCandidate(names != null && i < names.length ? names[i] : null, u)) {
                say(log, "oneahead proxy probe row=" + i + " size="
                        + ((sizes != null && i < sizes.length ? sizes[i] : 0) + 500_000L) / 1_000_000L
                        + " ms=0 result=unsupported-container");
                res.unsupportedFiltered++;
                continue;
            }
            res.candidates++;
            long text = sizes != null && i < sizes.length ? sizes[i] : 0;
            if (text > TRUSTED_TEXT_MAX) text = 0;
            if (text > 0 && targetSize > 0 && (double) text * 2 > targetSize * SIZE_SLACK) {
                res.prefiltered++;
                dropLog(log, i, text, targetDurSec, "too-big");
                continue;
            }
            if (text > 0 && targetDurSec > 0
                    && OneAheadSmallRef.first240Bytes(text, targetDurSec)
                    > OneAheadSmallRef.STANDIN_FIRST240_MAX_BYTES * SIZE_SLACK) {
                res.prefiltered++;
                dropLog(log, i, text, targetDurSec, "ceiling");
                continue;
            }
            if (text > 0) known.add(i); else unknown.add(i);
        }
        String targetName = "";
        if (names != null) {
            for (int i = 0; i < urls.length && i < names.length; i++) {
                if (urls[i] != null && urls[i].equals(targetUrl)) { targetName = names[i] == null ? "" : names[i]; break; }
            }
        }
        final String[] fUrls = urls;
        final long[] fSz = sizes == null ? new long[0] : sizes;
        final List<Integer> order = orderStandIns(targetName, names == null ? new String[0] : names, fSz, wantLang, known, unknown);
        final String wantNorm = normLang(wantLang);
        final double fDur = targetDurSec;
        final long fSize = targetSize, fHash = targetHash, fFloor = floorBytes;
        final int limit = Math.min(order.size(), MAX_RICH_PROBES);
        final ExecutorService pool = probePool();
        final CompletionService<ProbeDone> cs = new ExecutorCompletionService<>(pool);
        final List<Future<ProbeDone>> futs = new ArrayList<>(limit);
        final boolean[] done = new boolean[limit];
        final boolean[] stalled = new boolean[limit];
        final long[] startClock = new long[limit];
        final long[] startWallNs = new long[limit];
        final int[] startedBox = {0}, inFlightBox = {0}, usableBox = {0}, wantedBox = {0};
        final int[] bestRankBox = {Integer.MAX_VALUE};
        final long[] graceClockBox = {-1L};
        final long[] graceWallBox = {-1L};
        // SP-41d: up to 6 first-byte waits at a time (header reads gated to 2 inside probeSource).
        final int par = STANDIN_PARALLEL; // SP-349
        // Fast phase to capMs (same ordering/par as run, no cancel/log at split).
        fastLoop(fUrls, order, fSz, fSize, fHash, fFloor, fDur, wantNorm, fastProber, clockMs,
                fastCancelled, log, res, t0, wallT0, capMs, effGrace, effStop, par, pool, cs, futs,
                done, stalled, startClock, startWallNs, startedBox, inFlightBox, usableBox, wantedBox, bestRankBox,
                graceClockBox, graceWallBox);
        res.started = startedBox[0];
        finishFast(res, fSize, fHash, fDur, fFloor, log);
        res.ms = clockMs.getAsLong() - t0;
        if (usableBox[0] == 0) {
            say(log, "oneahead proxy none usable probes=" + res.probes + " ms=" + res.ms + " started=" + res.started);
        }
        say(log, "oneahead proxy probes=" + res.probes + " ms=" + res.ms + " chosen=" + (res.chosen < 0 ? "none" : String.valueOf(res.chosen))
                + " candidates=" + res.candidates + " prefiltered=" + res.prefiltered + " started=" + res.started);
        // Submitted is not finished: with par=6 and 6 candidates all are in flight
        // at the split with chosen=-1; only skip the background when all submitted
        // probes also finished (no in-flight work left to hand over).
        boolean allDone = startedBox[0] >= limit && inFlightBox[0] == 0;
        // A capped-only handover never ends probing: the background continues until an exact
        // wanted row wins (wantedBox > 0), every probe answers, or the job is cancelled.
        if ((wantedBox[0] > 0 && res.chosen >= 0) || allDone || (lateCancelled != null && lateCancelled.getAsBoolean())) {
            pool.shutdownNow();
            return new Split(res, null);
        }
        final Late late = new Late(episodeId, targetSize, targetHash, res);
        final RichProber lateP = lateProber == null ? fastProber : lateProber;
        final int splitStarted = startedBox[0];
        Thread bg = new Thread(() -> {
            try {
                lateLoop(fUrls, order, fSz, fSize, fHash, fFloor, fDur, wantNorm, lateP, clockMs,
                        lateCancelled, log, res, t0, wallT0, deadlineMs, effGrace, effStop, par, pool, cs, futs,
                        done, stalled, startClock, startWallNs, startedBox, inFlightBox, usableBox, wantedBox, bestRankBox,
                        graceClockBox, graceWallBox, late, lateHandler, splitStarted);
            } finally {
                late.done = true;
                late.finished.countDown();
                pool.shutdownNow();
            }
        }, "proxy-probe-late");
        bg.setDaemon(true);
        bg.start();
        return new Split(res, late);
    }

    private static void fastLoop(String[] urls, List<Integer> order, long[] sz, long targetSize, long targetHash,
                                 long floorBytes, double targetDurSec, String wantNorm, RichProber prober,
                                 LongSupplier clockMs, BooleanSupplier cancelled, Consumer<String> log, Result res,
                                 long t0, long wallT0, long capMs, long effGrace, int effStop, int par,
                                 ExecutorService pool, CompletionService<ProbeDone> cs, List<Future<ProbeDone>> futs,
                                 boolean[] done, boolean[] stalled, long[] startClock, long[] startWallNs, int[] startedBox, int[] inFlightBox,
                                 int[] usableBox, int[] wantedBox, int[] bestRankBox,
                                 long[] graceClockBox, long[] graceWallBox) {
        while (true) {
            if (cancelled != null && cancelled.getAsBoolean()) {
                say(log, "cancel seen in=probe after_ms=" + Math.max(0L, clockMs.getAsLong() - t0));
                break;
            }
            long nowClock = clockMs.getAsLong();
            long nowWallNs = System.nanoTime();
            long elapsed = Math.max(nowClock - t0, (nowWallNs - wallT0) / 1_000_000L);
            if (effCapOf(capMs) - elapsed <= 0) break;
            // SP-31d: a hanging copy frees its slot after the per-probe timeout, but only
            // when more copies remain to try (a slow last copy still hands over up to the cap).
            if ((wantedBox[0] == 0 || (effGrace <= 0L && wantedBox[0] < effStop))
                    && startedBox[0] < Math.min(order.size(), MAX_RICH_PROBES)) {
                inFlightBox[0] -= expireStalled(futs, done, stalled, startWallNs, order, sz, log, urls);
            }
            if ((wantedBox[0] == 0 || (effGrace <= 0L && wantedBox[0] < effStop))
                    && !app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff()) {
                while (inFlightBox[0] < par && startedBox[0] < Math.min(order.size(), MAX_RICH_PROBES)) {
                    if (app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff()) break;
                    if (permitReserveHit(inFlightBox[0], res, log)) break; // SP-102b
                    final int rank = startedBox[0]++;
                    final int idx = order.get(rank);
                    final String u = urls[idx];
                    startClock[rank] = clockMs.getAsLong();
                    startWallNs[rank] = System.nanoTime();
                    futs.add(cs.submit(() -> {
                        long s = clockMs.getAsLong();
                        Probe pr;
                        pr = sp349Probe(prober, u);
                        return new ProbeDone(rank, idx, pr, Math.max(0L, clockMs.getAsLong() - s));
                    }));
                    inFlightBox[0]++;
                }
            }
            if (inFlightBox[0] == 0) break;
            long wait = effCapOf(capMs) - Math.max(nowClock - t0, (nowWallNs - wallT0) / 1_000_000L);
            if (wantedBox[0] > 0) {
                if (effGrace <= 0L && wantedBox[0] >= effStop) {
                    if (effStop <= 1 && !SP172_ENABLED) break;
                    boolean betterRunning = false;
                    for (int r = 0; r < startedBox[0] && r < bestRankBox[0]; r++) {
                        if (!done[r]) { betterRunning = true; break; }
                    }
                    if (!betterRunning) break;
                    long rankElapsed = Math.max(nowClock - graceClockBox[0], (nowWallNs - graceWallBox[0]) / 1_000_000L);
                    // SP-172: one wanted row asked for: the better-ranked probe in flight may finish (the fast cap ends this loop)
                    if (rankElapsed > (effStop <= 1 ? SP172_BETTER_GRACE_MS : 200L)) break;
                    wait = Math.min(wait, 10L);
                } else if (effGrace <= 0L) {
                    wait = Math.min(wait, 10L);
                } else {
                    boolean betterRunning = false;
                    for (int r = 0; r < startedBox[0] && r < bestRankBox[0]; r++) {
                        if (!done[r]) { betterRunning = true; break; }
                    }
                    if (!betterRunning && wantedBox[0] >= effStop) break;
                    long graceElapsed = Math.max(nowClock - graceClockBox[0], (nowWallNs - graceWallBox[0]) / 1_000_000L);
                    if (effGrace - graceElapsed <= 0) break;
                    wait = Math.min(wait, effGrace - graceElapsed);
                }
            }
            Future<ProbeDone> f = cs.poll();
            if (f == null) {
                try { f = cs.poll(Math.min(wait, 10L), TimeUnit.MILLISECONDS); }
                catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                if (f == null) continue;
            }
            int idxF = futs.indexOf(f);
            if (idxF < 0 || !stalled[idxF]) {
                inFlightBox[0]--;
            }
            ProbeDone pd = null;
            try { pd = f.get(); } catch (Throwable ignored) { }
            if (pd == null || done[pd.rank]) continue;
            done[pd.rank] = true;
            Row rw;
            synchronized (res) {
                rw = recordRichProbe(pd.idx, pd.probe, pd.ms, urls, sz, targetSize, targetHash,
                        floorBytes, targetDurSec, wantNorm, log, res);
            }
            if (rw != null) {
                usableBox[0]++;
                if (!rw.otherLang && !rw.capped) {
                    wantedBox[0]++;
                    if (pd.rank < bestRankBox[0]) bestRankBox[0] = pd.rank;
                    if (graceWallBox[0] < 0) {
                        graceClockBox[0] = clockMs.getAsLong();
                        graceWallBox[0] = System.nanoTime();
                    }
                }
            }
        }
    }

    private static long effCapOf(long capMs) { return Math.max(1L, capMs); }

    /** SP-31d: cancel in-flight probes past the per-probe timeout so the next copy starts. */
    private static int expireStalled(List<Future<ProbeDone>> futs, boolean[] done, boolean[] stalled, long[] startWallNs,
                                     List<Integer> order, long[] sz,
                                     Consumer<String> log, String[] urls) {
        long nowNs = System.nanoTime();
        int expired = 0;
        for (int r = 0; r < futs.size() && r < done.length; r++) {
            if (done[r]) continue;
            Thread th = urls == null || r >= order.size() || order.get(r) >= urls.length || urls[order.get(r)] == null
                    ? null : PROBING.get(urls[order.get(r)]);
            boolean noFirstByte = th != null && WAITING_FIRST_BYTE.containsKey(th); // SP-349
            if (nowNs - startWallNs[r] <= (noFirstByte ? STANDIN_FIRST_BYTE_MS : PROBE_TIMEOUT_MS) * 1_000_000L) continue;
            try { futs.get(r).cancel(true); } catch (Throwable ignored) { }
            stalled[r] = true;
            done[r] = true;
            expired++;
            if (r < order.size()) {
                int idx = order.get(r);
                say(log, "oneahead proxy probe row=" + idx + " size="
                        + ((idx < sz.length ? sz[idx] : 0) + 500_000L) / 1_000_000L
                        + " ms=" + Math.max(0L, (nowNs - startWallNs[r]) / 1_000_000L) + " result=probe-timeout firstMs=-1");
            }
        }
        return expired;
    }

    private static void lateLoop(String[] urls, List<Integer> order, long[] sz, long targetSize, long targetHash,
                                 long floorBytes, double targetDurSec, String wantNorm, RichProber prober,
                                 LongSupplier clockMs, BooleanSupplier lateCancelled, Consumer<String> log, Result res,
                                 long t0, long wallT0, long deadlineMs, long effGrace, int effStop, int par,
                                 ExecutorService pool, CompletionService<ProbeDone> cs, List<Future<ProbeDone>> futs,
                                 boolean[] done, boolean[] stalled, long[] startClock, long[] startWallNs, int[] startedBox, int[] inFlightBox,
                                 int[] usableBox, int[] wantedBox, int[] bestRankBox,
                                 long[] graceClockBox, long[] graceWallBox, Late late, Consumer<Row> lateHandler,
                                 int splitStarted) {
        final boolean[] retried = new boolean[done.length];
        final Row[] held172 = {null}; // SP-172: a wanted row held back for a better-ranked probe in flight
        final int[] heldRank172 = {Integer.MAX_VALUE};
        while (true) {
            if (late.cutoff || (lateCancelled != null && lateCancelled.getAsBoolean())) break;
            long nowClock = clockMs.getAsLong();
            long nowWallNs = System.nanoTime();
            long elapsed = Math.max(nowClock - t0, (nowWallNs - wallT0) / 1_000_000L);
            if (deadlineMs - (t0 + elapsed) <= 0) break;
            // SP-31d: a hanging copy frees its slot after the per-probe timeout, but only
            // when more copies remain to try (a slow last copy still hands over up to the cap).
            if ((wantedBox[0] == 0 || (effGrace <= 0L && wantedBox[0] < effStop))
                    && startedBox[0] < Math.min(order.size(), MAX_RICH_PROBES)) {
                inFlightBox[0] -= expireStalled(futs, done, stalled, startWallNs, order, sz, log, urls);
            }
            // SP-41p: at most par=2 concurrent probes; halt launching new probes while gate is backed off.
            if ((wantedBox[0] == 0 || (effGrace <= 0L && wantedBox[0] < effStop))
                    && !app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff()) {
                while (inFlightBox[0] < par && startedBox[0] < Math.min(order.size(), MAX_RICH_PROBES)) {
                    if (late.cutoff || (lateCancelled != null && lateCancelled.getAsBoolean())
                            || app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff()) break;
                    if (permitReserveHit(inFlightBox[0], res, log)) break; // SP-102b
                    final int rank = startedBox[0]++;
                    final int idx = order.get(rank);
                    final String u = urls[idx];
                    startClock[rank] = clockMs.getAsLong();
                    startWallNs[rank] = System.nanoTime();
                    futs.add(cs.submit(() -> {
                        long s = clockMs.getAsLong();
                        Probe pr;
                        pr = sp349Probe(prober, u);
                        return new ProbeDone(rank, idx, pr, Math.max(0L, clockMs.getAsLong() - s));
                    }));
                    inFlightBox[0]++;
                }
            }
            if (inFlightBox[0] == 0) {
                // No in-flight and nothing more to start (or gate backed off): exit cleanly.
                boolean more = startedBox[0] < Math.min(order.size(), MAX_RICH_PROBES)
                        && (wantedBox[0] == 0 || (effGrace <= 0L && wantedBox[0] < effStop))
                        && !app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().isBackedOff()
                        && app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().budgetLeft() > PROBE_PERMIT_RESERVE;
                if (held172[0] != null) { // SP-172 (review): nothing is in flight any more: the better-ranked probe gave nothing
                    long waited172 = graceWallBox[0] < 0 ? SP172_BETTER_GRACE_MS
                            : Math.max(clockMs.getAsLong() - graceClockBox[0], (System.nanoTime() - graceWallBox[0]) / 1_000_000L);
                    say(log, "sp172 better-ranked stand-in gave nothing waited_ms=" + waited172);
                    try { if (lateHandler != null) lateHandler.accept(held172[0]); } catch (Throwable ignored) { }
                    held172[0] = null;
                }
                if (!more) break;
                try { Thread.sleep(10L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                continue;
            }
            long totalLeft = deadlineMs - (t0 + Math.max(clockMs.getAsLong() - t0, (System.nanoTime() - wallT0) / 1_000_000L));
            if (totalLeft <= 0) break;
            long wait = totalLeft;
            if (wantedBox[0] > 0) {
                if (wantedBox[0] >= effStop && effStop <= 1) {
                    if (held172[0] == null) break;
                    boolean better172 = sp172BetterRunning(startedBox[0], heldRank172[0], done);
                    long waited172 = graceWallBox[0] < 0 ? SP172_BETTER_GRACE_MS
                            : Math.max(clockMs.getAsLong() - graceClockBox[0], (System.nanoTime() - graceWallBox[0]) / 1_000_000L);
                    if (!better172 || waited172 >= SP172_BETTER_GRACE_MS) {
                        say(log, "sp172 better-ranked stand-in " + (better172 ? "not in time" : "gave nothing") + " waited_ms=" + waited172);
                        try { if (lateHandler != null) lateHandler.accept(held172[0]); } catch (Throwable ignored) { }
                        held172[0] = null;
                        break;
                    }
                }
                boolean betterRunning = false;
                for (int r = 0; r < startedBox[0] && r < bestRankBox[0]; r++) {
                    if (!done[r]) { betterRunning = true; break; }
                }
                if (!betterRunning && wantedBox[0] >= effStop) break;
                wait = Math.min(wait, 10L);
            }
            Future<ProbeDone> f = null;
            try { f = cs.poll(Math.min(wait, 10L), TimeUnit.MILLISECONDS); }
            catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
            if (f == null) continue;
            int idxF = futs.indexOf(f);
            if (idxF < 0 || !stalled[idxF]) {
                inFlightBox[0]--;
            }
            ProbeDone pd = null;
            try { pd = f.get(); } catch (Throwable ignored) { }
            if (pd == null || done[pd.rank]) continue;
            // In-flight futures were submitted with the fast prober (probeGuard). When that guard
            // cancels mid-read the probe returns null (CANCELLED) even though the job guard is live:
            // retry once under the late prober (jobGuard) so 7-9 s stand-ins still hand over.
            if (pd.probe == null && pd.rank < splitStarted && pd.rank >= 0 && pd.rank < retried.length
                    && !retried[pd.rank]) {
                if (late.cutoff || (lateCancelled != null && lateCancelled.getAsBoolean())) {
                    done[pd.rank] = true;
                    continue;
                }
                retried[pd.rank] = true;
                final int rRank = pd.rank;
                final int rIdx = pd.idx;
                final String rU = urls[rIdx];
                try {
                    startClock[rRank] = clockMs.getAsLong();
                    startWallNs[rRank] = System.nanoTime();
                    futs.set(rRank, cs.submit(() -> {
                        long s = clockMs.getAsLong();
                        Probe pr;
                        try { pr = prober.probe(rU); } catch (Throwable ignored) { pr = null; }
                        return new ProbeDone(rRank, rIdx, pr, Math.max(0L, clockMs.getAsLong() - s));
                    }));
                } catch (Throwable ignored) {
                    done[rRank] = true;
                    continue;
                }
                inFlightBox[0]++;
                continue;
            }
            done[pd.rank] = true;
            if (late.cutoff || (lateCancelled != null && lateCancelled.getAsBoolean())) continue;
            Row rw;
            synchronized (res) {
                rw = recordRichProbe(pd.idx, pd.probe, pd.ms, urls, sz, targetSize, targetHash,
                        floorBytes, targetDurSec, wantNorm, log, res);
            }
            if (rw != null) {
                usableBox[0]++;
                if (!rw.otherLang && !rw.capped) {
                    wantedBox[0]++;
                    if (pd.rank < bestRankBox[0]) bestRankBox[0] = pd.rank;
                    if (graceWallBox[0] < 0) {
                        graceClockBox[0] = clockMs.getAsLong();
                        graceWallBox[0] = System.nanoTime();
                    }
                }
                boolean wanted172 = !rw.otherLang && !rw.capped;
                if (SP172_ENABLED && effStop <= 1 && effGrace <= 0L && wanted172 && held172[0] == null
                        && sp172BetterRunning(startedBox[0], pd.rank, done)) {
                    // SP-172: a better-ranked copy is still being probed: this one waits for it (at most SP172_BETTER_GRACE_MS)
                    held172[0] = rw;
                    heldRank172[0] = pd.rank;
                    say(log, "sp172 stand-in held rank=" + pd.rank + " for a better-ranked probe in flight");
                    continue;
                }
                if (held172[0] != null) {
                    long w172 = graceWallBox[0] < 0 ? 0L
                            : Math.max(clockMs.getAsLong() - graceClockBox[0], (System.nanoTime() - graceWallBox[0]) / 1_000_000L);
                    if (wanted172 && pd.rank < heldRank172[0]) {
                        say(log, "sp172 better-ranked stand-in answered rank=" + pd.rank + " waited_ms=" + w172);
                        try { if (lateHandler != null) lateHandler.accept(rw); } catch (Throwable ignored) { }
                        try { if (lateHandler != null) lateHandler.accept(held172[0]); } catch (Throwable ignored) { } // the backup, after it
                        held172[0] = null;
                    } else if (!sp172BetterRunning(startedBox[0], heldRank172[0], done)) {
                        // review 12-03: the better-ranked probe answered with a row that is not wanted (other language,
                        // another cut): the held wanted row goes FIRST, so the job cannot settle on the lesser one
                        say(log, "sp172 better-ranked stand-in gave nothing waited_ms=" + w172);
                        try { if (lateHandler != null) lateHandler.accept(held172[0]); } catch (Throwable ignored) { }
                        held172[0] = null;
                        if (!rw.otherLang) {
                            try { if (lateHandler != null) lateHandler.accept(rw); } catch (Throwable ignored) { }
                        }
                    }
                    // else: a wanted row is held and a better-ranked probe still runs: this lesser row is not needed
                } else {
                    try { if (lateHandler != null) lateHandler.accept(rw); } catch (Throwable ignored) { }
                }
            }
        }
        if (held172[0] != null && !late.cutoff && !(lateCancelled != null && lateCancelled.getAsBoolean())) {
            try { if (lateHandler != null) lateHandler.accept(held172[0]); } catch (Throwable ignored) { } // SP-172: a held row is never lost
            held172[0] = null;
        }
        // Final deadline: cancel leftovers and log probe-timeout only now.
        boolean wasCancelled = lateCancelled != null && lateCancelled.getAsBoolean();
        long endClock = clockMs.getAsLong();
        synchronized (res) {
            try {
                for (Future<ProbeDone> q : futs) {
                    try { q.cancel(true); } catch (Throwable ignored) { }
                }
            } catch (Throwable ignored) { }
            for (int r = 0; r < startedBox[0]; r++) {
                if (r >= done.length || done[r]) continue;
                if (!wasCancelled && !late.cutoff) {
                    int idx = order.get(r);
                    long runMs = Math.max(0L, endClock - startClock[r]);
                    say(log, "oneahead proxy probe row=" + idx + " size="
                            + ((idx < sz.length ? sz[idx] : 0) + 500_000L) / 1_000_000L
                            + " ms=" + runMs + " result=probe-timeout firstMs=-1");
                    res.timedOut++;
                }
            }
            res.started = startedBox[0];
            finishFast(res, targetSize, targetHash, targetDurSec, floorBytes, log);
            res.ms = clockMs.getAsLong() - t0;
            if (usableBox[0] == 0) {
                say(log, "oneahead proxy none usable probes=" + res.probes + " ms=" + res.ms + " started=" + res.started);
            }
            say(log, "oneahead proxy probes=" + res.probes + " ms=" + res.ms + " chosen=" + (res.chosen < 0 ? "none" : String.valueOf(res.chosen))
                    + " candidates=" + res.candidates + " prefiltered=" + res.prefiltered + " started=" + res.started);
            say(log, "oneahead proxy late end reason=" + res.reason() + " started=" + res.started + " answered=" + res.probes + " ms=" + res.ms);
        }
    }

    private static void finishFast(Result res, long targetSize, long targetHash, double targetDurSec, long floorBytes,
                                   java.util.function.Consumer<String> log) {
        res.rows.sort((a, b) -> Integer.compare(a.index, b.index));
        boolean anyWant = false;
        for (Row r : res.rows) if (!r.self && !r.otherLang && !r.capped) { anyWant = true; break; }
        if (anyWant) {
            java.util.Iterator<Row> it = res.rows.iterator();
            while (it.hasNext()) {
                Row r = it.next();
                if (!r.self && r.otherLang) {
                    dropLog(log, r.index, r.size, targetDurSec, "other-lang");
                    it.remove();
                }
            }
        }
        long best = Long.MAX_VALUE, bestCapped = Long.MAX_VALUE;
        res.chosen = -1;
        int chosenCapped = -1;
        for (Row r : res.rows) {
            if (!acceptable(r.size, r.headHash, targetSize, targetHash, targetDurSec) || r.self) {
                if (!r.self) dropLog(log, r.index, r.size, targetDurSec,
                        (targetSize > 0 && !OneAheadProxy.sizeRule(r.size, targetSize, targetDurSec)) ? "too-big" : "ceiling");
                continue;
            }
            if (floorBytes > 0 && r.size < floorBytes) {
                dropLog(log, r.index, r.size, targetDurSec, "too-small");
                continue;
            }
            // A capped row is kept for the two-window path only: an exact row wins chosen.
            if (r.capped) {
                if (r.size < bestCapped) { bestCapped = r.size; chosenCapped = r.index; }
            } else if (r.size < best) { best = r.size; res.chosen = r.index; }
        }
        if (res.chosen < 0) res.chosen = chosenCapped;
    }

    private static ExecutorService probePool() {
        return Executors.newCachedThreadPool(new ThreadFactory() {
            @Override public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "proxy-probe");
                t.setDaemon(true);
                return t;
            }
        });
    }

    private static Row recordRichProbe(int idx, Probe p, long ms, String[] urls, long[] sz,
                                         long targetSize, long targetHash, long floorBytes,
                                         double targetDurSec, String wantNorm,
                                         Consumer<String> log, Result res) {
        return recordRichProbe(idx, p, ms, urls, sz, targetSize, targetHash, floorBytes,
                targetDurSec, wantNorm, log, res, false);
    }

    private static Row recordRichProbe(int idx, Probe p, long ms, String[] urls, long[] sz,
                                         long targetSize, long targetHash, long floorBytes,
                                         double targetDurSec, String wantNorm,
                                         Consumer<String> log, Result res, boolean deferCutGate) {
        res.probes++;
        long shown = idx < sz.length ? sz[idx] : 0;
        // SP-31f: every probe line carries first-byte ms (header) and total ms (full
        // header+audio-index read); ms= stays adjacent to result= so old pins still parse.
        long firstMs = p == null ? -1L : p.firstByteMs;
        if (p == null) {
            say(log, "oneahead proxy probe row=" + idx + " size=" + (shown + 500_000L) / 1_000_000L + " ms=" + ms + " result=probe-failed firstMs=" + firstMs);
            return null;
        }
        shown = p.size;
        double dropDur = p.dur > 0 ? p.dur : targetDurSec;
        if (p.unsupported) {
            say(log, "oneahead proxy probe row=" + idx + " size=" + (shown + 500_000L) / 1_000_000L + " ms=" + ms + " result=unsupported-container firstMs=" + firstMs);
            dropLog(log, idx, shown, dropDur > 0 ? dropDur : 0, "unsupported");
            return null;
        }
        if (p.size == targetSize && p.headHash != 0 && p.headHash == targetHash) {
            say(log, "oneahead proxy probe row=" + idx + " size=" + (shown + 500_000L) / 1_000_000L + " ms=" + ms + " result=same-file firstMs=" + firstMs);
            dropLog(log, idx, shown, dropDur > 0 ? dropDur : 0, "same-file");
            return null;
        }
        // SP-76s gate (a): remember any PAL/NTSC length ratio from a real probed same-episode copy
        // (including copies dropped as other-cut or too-big below; sample clips under floor excluded).
        if (!deferCutGate && targetDurSec > 0 && p.dur > 0 && !(floorBytes > 0 && p.size < floorBytes)
                && res.sp76SpeedRatio == 0) {
            double sr = Sp76SpeedRetry.matchRatio(targetDurSec, p.dur);
            if (sr != 0) res.sp76SpeedRatio = sr;
        }
        double priceDur = p.dur > 0 ? p.dur : targetDurSec;
        if (!acceptable(p.size, p.headHash, targetSize, targetHash, targetDurSec, p.dur)) {
            boolean halfFail = targetSize > 0 && !OneAheadProxy.sizeRule(p.size, targetSize, targetDurSec);
            String dropReason = halfFail ? "too-big" : "ceiling";
            if (priceDur > 0 && !halfFail) {
                say(log, OneAheadSmallRef.sp41oPriceLine("proxy", "row-" + idx,
                        OneAheadSmallRef.realMbPerMin(p.size, priceDur), "refuse"));
            }
            say(log, "oneahead proxy probe row=" + idx + " size=" + (shown + 500_000L) / 1_000_000L + " ms=" + ms + " result=too-big firstMs=" + firstMs);
            dropLog(log, idx, shown, priceDur > 0 ? priceDur : 0, dropReason);
            return null;
        }
        if (floorBytes > 0 && p.size < floorBytes) {
            say(log, "oneahead proxy probe row=" + idx + " size=" + (shown + 500_000L) / 1_000_000L + " ms=" + ms + " result=too-small firstMs=" + firstMs);
            dropLog(log, idx, shown, priceDur > 0 ? priceDur : 0, "too-small");
            return null;
        }
        // SP-50: a capped gap (over 3 s, within the cap) is refused for the fast single-window
        // path (logged other-cut-capped, satisfying the other-cut taxonomy) but handed over for
        // tryProxy's two-window check. Only a gap over the cap is dropped as other-cut.
        if (!deferCutGate && targetDurSec > 0 && p.dur > 0 && Math.abs(p.dur - targetDurSec) > OneAheadProxy.DURATION_GATE_S) {
            boolean capped = Math.abs(p.dur - targetDurSec) <= OneAheadProxy.durationCapSec(targetDurSec);
            String word = capped ? "other-cut-capped" : "other-cut";
            if (!capped) {
                say(log, "oneahead proxy probe row=" + idx + " size=" + (shown + 500_000L) / 1_000_000L + " ms=" + ms + " result=other-cut dur=" + p.dur + " firstMs=" + firstMs + bytesField(p));
                dropLog(log, idx, shown, p.dur, "other-cut");
                return null;
            }
            say(log, "oneahead proxy probe row=" + idx + " size=" + (shown + 500_000L) / 1_000_000L + " ms=" + ms + " result=" + word + " dur=" + p.dur + " firstMs=" + firstMs + bytesField(p));
            dropLog(log, idx, shown, p.dur, word);
        }
        // The wanted language is a preference, never a refusal: a candidate without it is accepted
        // as ok-other-lang and handed over only when no wanted-language row was accepted.
        boolean otherLang = false;
        String probedLang = "";
        StringBuilder allLangs = new StringBuilder();
        if (p.langs != null && !p.langs.isEmpty()) {
            String first = "";
            boolean has = false;
            for (String l : p.langs) {
                String n = normLang(l);
                allLangs.append(allLangs.length() > 0 ? "," : "").append(n.isEmpty() ? "und" : n);
                if (n.isEmpty()) continue;
                if (first.isEmpty()) first = n;
                if (!wantNorm.isEmpty() && wantNorm.equals(n)) has = true;
            }
            if (!wantNorm.isEmpty() && !first.isEmpty()) {
                otherLang = !has;
                probedLang = has ? wantNorm : first;
            } else if (!first.isEmpty()) {
                probedLang = first;
            }
        }
        Row row = new Row(idx, urls[idx], p.size, p.headHash, false);
        row.dur = p.dur;
        row.otherLang = otherLang;
        // A capped row was already refused for the fast path above (other-cut-capped): it is kept
        // for the two-window path only (never wanted, never anyWant, never preferred for chosen).
        row.capped = !deferCutGate && targetDurSec > 0 && p.dur > 0
                && Math.abs(p.dur - targetDurSec) > OneAheadProxy.DURATION_GATE_S
                && Math.abs(p.dur - targetDurSec) <= OneAheadProxy.durationCapSec(targetDurSec);
        row.probedLang = probedLang;
        row.langs = allLangs.toString();
        res.rows.add(row);
        if (priceDur > 0) {
            say(log, OneAheadSmallRef.sp41oPriceLine("proxy", "row-" + idx,
                    OneAheadSmallRef.realMbPerMin(p.size, priceDur), "use"));
        }
        // A capped row was already refused for the fast path above (other-cut-capped): its handover
        // line carries the capped word so the two lines read as refused-fast, kept-capped.
        boolean cappedRow = row.capped;
        say(log, "oneahead proxy probe row=" + idx + " size=" + (shown + 500_000L) / 1_000_000L + " ms=" + ms + " result=" + (otherLang ? "ok-other-lang" : cappedRow ? "ok-capped" : "ok") + " firstMs=" + firstMs + bytesField(p));
        return row;
    }

    /**
     * SP-41p / SP-41s: metadata pre-ranking of stand-in candidates before probing:
     * non-foreign single-language releases first (no languageClash against wantLang),
     * then same source family as target, then known-sized lightest first, then unknown-sized.
     * Pure; never touches the network.
     */
    static List<Integer> orderStandIns(String targetName, String[] names, long[] sizes, String wantLang,
                                       List<Integer> known, List<Integer> unknown) {
        final String[] nms = names == null ? new String[0] : names;
        final long[] sz = sizes == null ? new long[0] : sizes;
        final String want = wantLang == null ? "" : wantLang;
        List<Integer> goodKnown = new ArrayList<>(), foreignKnown = new ArrayList<>();
        if (known != null) {
            for (int idx : known) {
                String nm = idx >= 0 && idx < nms.length && nms[idx] != null ? nms[idx] : "";
                if (!want.isEmpty() && OneAheadGate.languageClash(nm, want)) foreignKnown.add(idx);
                else goodKnown.add(idx);
            }
        }
        List<Integer> goodUnknown = new ArrayList<>(), foreignUnknown = new ArrayList<>();
        if (unknown != null) {
            for (int idx : unknown) {
                String nm = idx >= 0 && idx < nms.length && nms[idx] != null ? nms[idx] : "";
                if (!want.isEmpty() && OneAheadGate.languageClash(nm, want)) foreignUnknown.add(idx);
                else goodUnknown.add(idx);
            }
        }
        List<Integer> out = new ArrayList<>();
        out.addAll(OneAheadProxy.orderBySource(targetName, nms, sz, goodKnown));
        out.addAll(OneAheadProxy.orderBySource(targetName, nms, sz, goodUnknown));
        out.addAll(OneAheadProxy.orderBySource(targetName, nms, sz, foreignKnown));
        out.addAll(OneAheadProxy.orderBySource(targetName, nms, sz, foreignUnknown));
        return out;
    }

    private static boolean unsupportedCandidate(String name, String url) {
        if (OneAheadGate.unsupportedContainerName(name)) return true;
        String fromUrl = urlFileName(url);
        return !fromUrl.isEmpty() && OneAheadGate.unsupportedContainerName(fromUrl);
    }

    private static String urlFileName(String url) {
        if (url == null || url.isEmpty()) return "";
        String s = url;
        int h = s.indexOf('#'); if (h >= 0) s = s.substring(0, h);
        int q = s.indexOf('?'); if (q >= 0) s = s.substring(0, q);
        int scheme = s.indexOf("://");
        if (scheme >= 0) {
            int pathSlash = s.indexOf('/', scheme + 3);
            if (pathSlash < 0) return "";
            s = s.substring(pathSlash + 1);
        }
        int slash = s.lastIndexOf('/');
        return slash >= 0 ? s.substring(slash + 1) : s;
    }

    private static String normLang(String l) {
        try { return app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(l); }
        catch (Throwable ignored) { return l == null ? "" : l.trim().toLowerCase(java.util.Locale.ROOT); }
    }

    private static void say(Consumer<String> log, String msg) {
        try { if (log != null) log.accept(msg); } catch (Throwable ignored) { /* log only */ }
    }
}
