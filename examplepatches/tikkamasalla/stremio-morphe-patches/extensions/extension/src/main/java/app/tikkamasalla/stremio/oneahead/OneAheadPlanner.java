package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Decides what to fetch for one target episode, or refuses with one reason word.
 * The viewer's own file is always the target; references only vote (times are read
 * on the target by Detector, never copied). All limits are enforced here and again
 * by ByteBudget in the runner, so a stale plan cannot overspend.
 */
public final class OneAheadPlanner {
    /**
     * Data is not a limit (even the cheapest debrid plan has 10 TB). Per-file cap: a 106 Mbit/s 4K remux
     * reads about 8 GB for its full windows. The day cap is only a fuse against a bug.
     */
    public static final long FILE_CAP = 10_000_000_000L;
    public static final long DAY_CAP = 100_000_000_000L;
    public static final int MAX_SHOW_EPS_PER_DAY = 24;
    public static final int MIN_REFS = 2, MAX_REFS = 5;
    /** Read pace while Stremio's own player runs, and with an external player. The stress test sets the real values. */
    public static final long PACE_INTERNAL_BPS = 4_000_000L, PACE_EXTERNAL_BPS = 2_000_000L;
    /**
     * Top of the adaptive internal pace (AdaptivePace): the link carried 10.2-11.2 MB/s next to a
     * 1.9 MB/s 4K stream, so a higher cap is a guess. PACE_INTERNAL_BPS stays the floor.
     */
    public static final long PACE_CEILING_BPS = 10_000_000L;
    public static final int MP4_MAX_REQUESTS = 20000;
    public static final double HEAD_SEC = 360, TAIL_SEC = 240;
    /** Runtime-proportional windows: head min(360 s, 0.25 of runtime), tail min(480 s, 0.15).
     * Heads stay at 360: wider heads admit unfixable audio-only composites (a replayed
     * premiere and an in-score motif both tighten into title doppelgangers with more
     * context); the 600-head gains (BCS e02, Lost e03) stay an AWS-service pass with
     * truth vetoes. Tails reach Kingdom's late credits (275 s out). Short sitcoms
     * (1300 s: head 325, tail 195) cost less than half the fixed 600/300 bytes. */
    public static double headSec(double durationSec) {
        return Math.min(360.0, 0.25 * durationSec);
    }
    /**
     * Progressive head for playing-episode jobs: the first read is HEAD_FIRST_SEC (86.1 percent of
     * 425 labelled intros end inside 240 s; job-intro-window measurement), extended to
     * HEAD_EXTENDED_SEC when the early detect cannot settle the intro inside the first window.
     * An intro ending within HEAD_END_MARGIN_SEC of the window end may be cut by the window, so it
     * is never delivered from that window. One switch restores today's single 360 s head.
     */
    public static final boolean HEAD_PROGRESSIVE = true;
    public static final double HEAD_FIRST_SEC = 240, HEAD_EXTENDED_SEC = 480, HEAD_END_MARGIN_SEC = 10;
    /** Further progressive head step on long episodes: 20% of duration, hard ceiling 720 s
     * (<= 480 s up to 40 min, so 24-min episodes are unchanged; on a 3857 s / 9.7 GB file the
     * unread [480,720) step is 240 s = ~604 MB, total head ~1.81 GB). */
    public static final double HEAD_LATE_FRAC = 0.20, HEAD_LATE_MAX_SEC = 720;
    /** Extra room past the latest stored season intro end when sizing the first window. */
    public static final double SEASON_WINDOW_EXTRA_SEC = 30;
    /** First head read of a playing job: 240 s, still under the runtime-proportional cap. */
    public static double firstHeadSec(double durationSec) {
        return HEAD_PROGRESSIVE ? Math.min(HEAD_FIRST_SEC, headSec(durationSec)) : headSec(durationSec);
    }
    /**
     * Season-sized first window from stored intro ends (no duration involved):
     * max(240, maxStoredIntroEnd + 30), capped at 480; no stored intro (-1) stays 240.
     * Pure geometry (the touchesHeadEnd margin is applied by the caller: covered iff
     * introEnd &lt;= window - HEAD_END_MARGIN_SEC).
     */
    public static double seasonFirstWindow(double maxStoredIntroEnd) {
        if (!(maxStoredIntroEnd >= 0)) return HEAD_FIRST_SEC;
        double w = Math.max(HEAD_FIRST_SEC, maxStoredIntroEnd + SEASON_WINDOW_EXTRA_SEC);
        return Math.min(w, HEAD_EXTENDED_SEC);
    }
    /** Same window from a list of stored intro ends (max wins; null/empty stays 240). */
    public static double seasonFirstWindowForEnds(java.util.List<Double> storedEnds) {
        double m = -1;
        if (storedEnds != null) for (Double d : storedEnds)
            if (d != null && d >= 0 && d > m) m = d;
        return seasonFirstWindow(m);
    }
    /**
     * Season-sized first head read of a playing job: the season window above, at least
     * the default first read and at most the extended head length (never past the file).
     * With no stored intro it equals {@link #firstHeadSec}.
     */
    public static double seasonFirstHeadSec(double durationSec, double maxStoredIntroEnd) {
        if (!(maxStoredIntroEnd >= 0)) return firstHeadSec(durationSec);
        double w = seasonFirstWindow(maxStoredIntroEnd);
        if (!(durationSec > 0)) return w;
        double base = firstHeadSec(durationSec);
        double cap = HEAD_PROGRESSIVE ? Math.min(HEAD_EXTENDED_SEC, durationSec) : headSec(durationSec);
        if (!(cap > 0)) return base;
        return Math.max(base, Math.min(w, cap));
    }
    /** Maximum head length after extension: 480 s up to 40-minute episodes, and up to
     * min(720 s, 0.20 * duration) on longer episodes (never past the file). */
    public static double extendedHeadSec(double durationSec) {
        if (!HEAD_PROGRESSIVE) return headSec(durationSec);
        double limit = Math.max(HEAD_EXTENDED_SEC, Math.min(HEAD_LATE_MAX_SEC, HEAD_LATE_FRAC * durationSec));
        return Math.min(limit, durationSec);
    }
    /** End of the next progressive head-extension step past currentHeadEndSec: 480 s first,
     * then one further step to extendedHeadSec on long episodes. */
    /** SP-308: if the final cap past 480 s is within 30 s (e.g. 40-42 min shows -> 491 s), snap in one pass. */
    public static final double HEAD_MICRO_EXTEND_SNAP_SEC = 30.0;

    public static double nextHeadSec(double durationSec, double currentHeadEndSec) {
        double max = extendedHeadSec(durationSec);
        if (!HEAD_PROGRESSIVE) return max;
        double firstExt = Math.min(HEAD_EXTENDED_SEC, durationSec);
        return currentHeadEndSec < firstExt - HEAD_END_MARGIN_SEC && max - firstExt > HEAD_MICRO_EXTEND_SNAP_SEC
                ? firstExt : max;
    }

    /** SP-39: live-action gate (42-60-min episodes; 24-min anime ~1400 s and sitcoms excluded). */
    public static boolean isLiveAction(double durationSec) {
        return durationSec >= 1800.0;
    }

    /** SP-39: live-action head ceiling: min(720, max(600, 0.20 * dur)), never past the file. */
    public static double liveMaxHeadSec(double durationSec) {
        if (!(durationSec > 0)) return 600.0;
        double m = Math.min(720.0, Math.max(600.0, HEAD_LATE_FRAC * durationSec));
        return Math.min(m, durationSec);
    }

    /** SP-39: next live-action head step past curEnd over [360, 480, 600] (each capped at
     * the live ceiling and the file). Returns curEnd when no room is left. Pure. */
    public static double nextLiveStepEnd(double durationSec, double curEnd) {
        double max = liveMaxHeadSec(durationSec);
        double[] steps = new double[]{360.0, 480.0, 600.0};
        for (double s : steps) {
            double c = Math.min(s, max);
            if (c > curEnd + 0.5 && c <= durationSec + 0.001) return Math.min(c, durationSec);
        }
        return curEnd;
    }
    public static double tailSec(double durationSec) {
        return Math.min(480.0, 0.15 * durationSec);
    }
    public static double coreHeadSec(double durationSec) {
        return 0.12 * durationSec;
    }
    public static double coreTailSec(double durationSec) {
        return 0.06 * durationSec;
    }
    public enum Container { MKV, MP4, UNKNOWN }
    /** FULL reads both windows. HEAD/TAIL read one window only (a playing-episode job reads every
     * head first and delivers the intro before any tail). Sparse probing exists in Detector but
     * is not used for fetched targets. */
    public enum Mode { FULL, HEAD, TAIL }

    /** Refusal reasons, most actionable first (a caller can fix the top ones today). */
    public enum Refusal {
        ALREADY_ATTEMPTED, INVALID_TARGET, NO_REFS, EPISODE_BUDGET,
        SHOW_DAILY_LIMIT, DAY_BUDGET, REQUEST_BUDGET
    }

    /** One file the planner may use. urlHash only: a raw URL is never stored or logged. */
    public static final class FileRef {
        public final String episodeId, videoId, language;
        /** What listen-while-playing heard on this show, "" when none: rule 1b of the chooser. */
        public final String playedLang;
        /** The show's remembered audio language (TrackMemory), "" when none: rule 2 of the chooser. */
        public final String remembered;
        /** The detector's own remembered language for the show, "" when none: rule 2b. */
        public final String detectorLang;
        /** The app's configured preferred audio language, "" when unreadable: rule 3. */
        public final String profileLang;
        public final long urlHash, fileSize, headHash;
        public final double durationSec;
        public final Container container;
        public final boolean finale, cached;
        /** Channels of the audio the viewer plays (0 when unknown): references read the same layout. */
        public final int channels;
        /** Demuxer-priced full-window bytes, or -1 when not yet priced. */
        public final long estimatedFullBytes;
        /** True when a stand-in's probed header listed audio languages and none matched the playing language. */
        public final boolean otherLang;
        /** Normalized audio language seen on a stand-in's header probe, "" when unknown. */
        public final String probedLang;
        /** SP-114: every normalized audio language the stand-in's header listed, comma-joined ("und" for an unreadable track); "" when unknown. */
        public final String probedLangs;
        /** SP-114: the stand-in's release name is of the playing file's release family. */
        public final boolean sameFamily;
        public FileRef(String episodeId, String videoId, long urlHash, long fileSize, long headHash,
                       double durationSec, Container container, boolean finale, boolean cached,
                       String language, long estimatedFullBytes) {
            this(episodeId, videoId, urlHash, fileSize, headHash, durationSec, container, finale, cached,
                    language, 0, estimatedFullBytes, "");
        }
        public FileRef(String episodeId, String videoId, long urlHash, long fileSize, long headHash,
                       double durationSec, Container container, boolean finale, boolean cached,
                       String language, int channels, long estimatedFullBytes) {
            this(episodeId, videoId, urlHash, fileSize, headHash, durationSec, container, finale, cached,
                    language, channels, estimatedFullBytes, "");
        }
        public FileRef(String episodeId, String videoId, long urlHash, long fileSize, long headHash,
                       double durationSec, Container container, boolean finale, boolean cached,
                       String language, int channels, long estimatedFullBytes, String remembered) {
            this(episodeId, videoId, urlHash, fileSize, headHash, durationSec, container, finale, cached,
                    language, channels, estimatedFullBytes, remembered, "", "");
        }
        public FileRef(String episodeId, String videoId, long urlHash, long fileSize, long headHash,
                       double durationSec, Container container, boolean finale, boolean cached,
                       String language, int channels, long estimatedFullBytes,
                       String remembered, String detectorLang, String profileLang) {
            this(episodeId, videoId, urlHash, fileSize, headHash, durationSec, container, finale, cached,
                    language, channels, estimatedFullBytes, "", remembered, detectorLang, profileLang);
        }
        public FileRef(String episodeId, String videoId, long urlHash, long fileSize, long headHash,
                       double durationSec, Container container, boolean finale, boolean cached,
                       String language, int channels, long estimatedFullBytes,
                       String playedLang, String remembered, String detectorLang, String profileLang) {
            this(episodeId, videoId, urlHash, fileSize, headHash, durationSec, container, finale, cached,
                    language, channels, estimatedFullBytes, playedLang, remembered, detectorLang, profileLang,
                    false, "", "", false);
        }
        private FileRef(String episodeId, String videoId, long urlHash, long fileSize, long headHash,
                        double durationSec, Container container, boolean finale, boolean cached,
                        String language, int channels, long estimatedFullBytes,
                        String playedLang, String remembered, String detectorLang, String profileLang,
                        boolean otherLang, String probedLang, String probedLangs, boolean sameFamily) {
            this.episodeId = episodeId; this.videoId = videoId; this.urlHash = urlHash;
            this.fileSize = fileSize; this.headHash = headHash; this.durationSec = durationSec;
            this.container = container; this.finale = finale; this.cached = cached;
            this.language = language; this.channels = channels; this.estimatedFullBytes = estimatedFullBytes;
            this.playedLang = playedLang == null ? "" : playedLang;
            this.remembered = remembered == null ? "" : remembered;
            this.detectorLang = detectorLang == null ? "" : detectorLang;
            this.profileLang = profileLang == null ? "" : profileLang;
            this.otherLang = otherLang;
            this.probedLang = probedLang == null ? "" : probedLang;
            this.probedLangs = probedLangs == null ? "" : probedLangs;
            this.sameFamily = sameFamily;
        }
        /** Returns a copy carrying the stand-in's probed language metadata. */
        public FileRef withStandInLang(boolean otherLang, String probedLang) {
            return new FileRef(episodeId, videoId, urlHash, fileSize, headHash, durationSec,
                    container, finale, cached, language, channels, estimatedFullBytes,
                    playedLang, remembered, detectorLang, profileLang, otherLang, probedLang, probedLangs, sameFamily);
        }
        /** SP-114: a copy carrying the stand-in's full probed language list and release-family flag. */
        public FileRef withStandInInfo(String probedLangs, boolean sameFamily) {
            return new FileRef(episodeId, videoId, urlHash, fileSize, headHash, durationSec,
                    container, finale, cached, language, channels, estimatedFullBytes,
                    playedLang, remembered, detectorLang, profileLang, otherLang, probedLang, probedLangs, sameFamily);
        }
        /** SP-114: the same file once the playing language is known. */
        public FileRef withLanguage(String language) {
            return new FileRef(episodeId, videoId, urlHash, fileSize, headHash, durationSec,
                    container, finale, cached, language, channels, estimatedFullBytes,
                    playedLang, remembered, detectorLang, profileLang, otherLang, probedLang, probedLangs, sameFamily);
        }
        /** SP-168: the same file with another 'played' hint (rule 1b of the track choice: preferred, never required). */
        public FileRef withPlayed(String played) {
            return new FileRef(episodeId, videoId, urlHash, fileSize, headHash, durationSec,
                    container, finale, cached, language, channels, estimatedFullBytes,
                    played == null ? "" : played, remembered, detectorLang, profileLang, otherLang, probedLang, probedLangs, sameFamily);
        }
        /** Channels of the wanted audio layout, 0 when unknown. */
        public int channels() { return channels; }
        boolean sameFile(FileRef o) {
            if (o == null) return false;
            return fileSize != 0 && fileSize == o.fileSize && headHash != 0 && headHash == o.headHash;
        }
    }

    /** Today's usage, supplied by the caller from its persistent ledger. */
    public static final class Usage {
        public int showEpisodesToday;
        public long bytesToday;
        public boolean targetAttemptedToday;
        public int targetAttemptsToday;
        public boolean targetFinishedToday;
    }

    public static final class FilePlan {
        public final FileRef ref;
        public final Mode mode;
        public final List<double[]> slices; // [start,end) file-clock seconds, head then tail
        public final long estimatedBytes;
        public final int estimatedRequests;
        FilePlan(FileRef ref, Mode mode, List<double[]> slices, long est, int req) {
            this.ref = ref; this.mode = mode; this.slices = slices;
            this.estimatedBytes = est; this.estimatedRequests = req;
        }
    }

    public static final class Plan {
        public final FilePlan target;
        public final List<FilePlan> refs;
        public final long estimatedBytes;
        public final int estimatedRequests;
        Plan(FilePlan target, List<FilePlan> refs, long est, int req) {
            this.target = target; this.refs = refs; this.estimatedBytes = est; this.estimatedRequests = req;
        }
    }

    public static final class Outcome {
        public final Plan plan;
        public final Refusal refusal;
        private Outcome(Plan p, Refusal r) { plan = p; refusal = r; }
        public boolean ok() { return plan != null; }
    }

    /** Cour-local episode distance: same season prefix, last element within 4-episode bands
     * (dist 1..4 -> 0, 5..8 -> 1, ...); cross-season 1000+; unnumbered target 0 (legacy order kept);
     * an unnumbered/mismatched/episode-0 reference against a numbered target sorts behind
     * numbered same-season episodes (500) but ahead of cross-season (1000+). */
    static boolean isNumberedTarget(int[] te) {
        if (te == null || te.length == 0) return false;
        for (int v : te) if (v < 0 || v == Integer.MAX_VALUE) return false;
        return te[te.length - 1] > 0;
    }

    static int epBand(int[] te, int[] re) {
        if (!isNumberedTarget(te)) return 0;
        if (!isNumberedTarget(re) || re.length != te.length) return 500;
        for (int i = 0; i < te.length - 1; i++)
            if (te[i] != re[i]) return 1000 + (int) Math.min(1_000_000L, Math.abs((long) te[i] - re[i]));
        int a = te[te.length - 1], b = re[re.length - 1];
        return Math.max(0, Math.abs(a - b) - 1) / 4;
    }

    /** SP-41w: target-only refusal checks (no candidate access), so a playing job can start reading
     * its target or stand-in head while AsyncRefs resolves references in the background. */
    Refusal targetOnlyRefusal(FileRef target, Usage usage) {
        if (usage != null && (usage.targetFinishedToday || usage.targetAttemptsToday >= 2
                || usage.targetAttemptedToday)) return Refusal.ALREADY_ATTEMPTED;
        if (target == null || target.durationSec <= 0 || target.fileSize <= 0 || target.headHash == 0)
            return Refusal.INVALID_TARGET;
        if (usage != null && usage.showEpisodesToday >= MAX_SHOW_EPS_PER_DAY) return Refusal.SHOW_DAILY_LIMIT;
        long dayLeft = DAY_CAP - (usage == null ? 0 : usage.bytesToday);
        FilePlan tp = price(target, Mode.FULL);
        if (tp.estimatedBytes > FILE_CAP) return Refusal.EPISODE_BUDGET;
        if (tp.estimatedBytes > dayLeft) return Refusal.DAY_BUDGET;
        if (target.container == Container.MP4 && tp.estimatedRequests > MP4_MAX_REQUESTS) return Refusal.REQUEST_BUDGET;
        return null;
    }

    public Outcome plan(FileRef target, List<FileRef> candidates, Usage usage) {
        if (usage != null && (usage.targetFinishedToday || usage.targetAttemptsToday >= 2
                || usage.targetAttemptedToday)) return no(Refusal.ALREADY_ATTEMPTED);
        if (target == null || target.durationSec <= 0 || target.fileSize <= 0 || target.headHash == 0)
            return no(Refusal.INVALID_TARGET); // a result must bind to a measured file identity
        // Usable references: never a finale, never the target's file, no duplicates. Another audio
        // language no longer drops a reference: same-language references sort first, other-language
        // ones compare after them (a theme song survives a dub; the detector's own guards decide).
        List<FileRef> usable = new ArrayList<>();
        for (FileRef c : candidates == null ? Collections.<FileRef>emptyList() : candidates) {
            if (c == null || c.finale || c.durationSec <= 0) continue;
            if (c.sameFile(target)) continue;
            boolean dup = false;
            for (FileRef u : usable) // size alone already duplicates when a hash is unknown
                if (c.fileSize != 0 && c.fileSize == u.fileSize && (c.headHash == 0 || u.headHash == 0 || c.headHash == u.headHash)) { dup = true; break; }
            if (!dup) usable.add(c);
        }
        // Same-language references first, then nearby cour band, then cached (no bytes), then smaller files. An unknown
        // language on either side counts as same (no preference to enforce).
        // Reference speed rule (SP-07, int/p56): cached files cost no bytes, so they come
        // first; among uncached files a fast copy (at most FAST_REF_MAX_BPS mean
        // bitrate) is read before a slow one even across languages; same-language
        // still wins within each speed band, then the smaller file.
        // Cour-local episode distance (OP-21, this branch): nearby-cour refs sort ahead
        // of far cached ones, so a multi-cour plan loads the current cour, not s01e01..05.
        // Combined INT: cour band first (all of SP-07's planner-test refs tie at band 0,
        // so its cached -> fast/slow -> same-language order is intact), then SP-07's
        // cached -> slow -> same-language triple, then size.
        final String targetLang = TrackChooser.normalize(target.language);
        final int[] te0 = Detector.epOrder(target.episodeId);
        usable.sort(Comparator.comparingInt((FileRef f) -> epBand(te0, Detector.epOrder(f.episodeId)))
                .thenComparing(f -> !f.cached).thenComparing(OneAheadPlanner::isSlowUncached)
                .thenComparing(f -> otherLang(targetLang, f.language)).thenComparingLong(f -> f.fileSize));
        // A reference is correlated in full: one whose full windows exceed the per-file cap is unusable.
        usable.removeIf(f -> !f.cached && price(f, Mode.FULL).estimatedBytes > FILE_CAP);
        // The earliest episode before the target votes in every plan, ahead of the cap and the day-budget drop: the
        // detector's premiere checks (a replayed cold open, a recap sting that later episodes share and the premiere
        // lacks) read it. Bench: with it pinned, 3 and 4 references lost the Mandalorian recap cut (106 s summed).
        FileRef first = null;
        int[] te = Detector.epOrder(target.episodeId);
        for (FileRef f : usable) {
            int[] e = Detector.epOrder(f.episodeId);
            if (Detector.before(e, te) && (first == null || Detector.before(e, Detector.epOrder(first.episodeId)))) first = f;
        }
        if (first != null) {
            usable.remove(first);
            usable.add(0, first);
        }
        if (usable.size() > MAX_REFS) usable = new ArrayList<>(usable.subList(0, MAX_REFS));
        if (usage != null && usage.showEpisodesToday >= MAX_SHOW_EPS_PER_DAY) return no(Refusal.SHOW_DAILY_LIMIT);
        long dayLeft = DAY_CAP - (usage == null ? 0 : usage.bytesToday);
        // Full windows only. Sparse targets were measured to lose half the segments and
        // produce wrong skips (J22b step 6), so a target over the per-file cap is refused.
        FilePlan tp = price(target, Mode.FULL);
        if (tp.estimatedBytes > FILE_CAP) return no(Refusal.EPISODE_BUDGET);
        if (usable.size() < MIN_REFS) return no(Refusal.NO_REFS);
        List<FilePlan> rps = new ArrayList<>();
        long total = tp.estimatedBytes;
        int reqs = tp.estimatedRequests;
        for (FileRef r : usable) {
            FilePlan rp = r.cached ? new FilePlan(r, Mode.FULL, slices(r.durationSec, Mode.FULL), 0, 0)
                    : price(r, Mode.FULL);
            rps.add(rp); total += rp.estimatedBytes; reqs += rp.estimatedRequests;
        }
        // References are smallest first: drop the largest until the plan fits the day, keeping the floor.
        // The pinned earliest reference at slot 0 is kept (only when a premiere was actually pinned:
        // with no earlier episode slot 0 is best-ranked, not a pin, and may go). Byte ties drop the
        // worst-ranked tail slot (rps stays best-first past the pin, so >= walks to the tail).
        boolean pinned = (first != null);
        while (total > dayLeft && rps.size() > MIN_REFS) {
            int start = pinned ? 1 : 0;
            int drop = start;
            for (int i = start + 1; i < rps.size(); i++)
                if (rps.get(i).estimatedBytes >= rps.get(drop).estimatedBytes) drop = i;
            FilePlan dropped = rps.remove(drop);
            total -= dropped.estimatedBytes; reqs -= dropped.estimatedRequests;
        }
        if (total > dayLeft) return no(Refusal.DAY_BUDGET);
        boolean anyMp4 = target.container == Container.MP4;
        for (FilePlan rp : rps) anyMp4 |= rp.ref.container == Container.MP4;
        if (anyMp4 && reqs > MP4_MAX_REQUESTS) return no(Refusal.REQUEST_BUDGET);
        return new Outcome(new Plan(tp, rps, total, reqs), null);
    }

    /** True when both sides name a language and they differ: the reference compares across languages. */
    private static boolean otherLang(String targetNorm, String refLang) {
        String r = TrackChooser.normalize(refLang);
        return !targetNorm.isEmpty() && !r.isEmpty() && !targetNorm.equals(r);
    }

    /** True for a slow uncached file: it costs bytes at over FAST_REF_MAX_BPS. Cached files are never slow. */
    static boolean isSlowUncached(FileRef f) {
        if (f == null || f.cached) return false;
        if (!(f.durationSec > 0) || f.fileSize <= 0) return true;
        return (double) f.fileSize / f.durationSec > OneAheadSmallRef.FAST_REF_MAX_BPS;
    }

    private static Outcome no(Refusal r) { return new Outcome(null, r); }

    static FilePlan price(FileRef f, Mode mode) {
        double winFrac = (headSec(f.durationSec) + tailSec(f.durationSec)) / f.durationSec;
        int winSec = (int) (headSec(f.durationSec) + tailSec(f.durationSec));
        if (mode != Mode.FULL) {
            double secs = 0;
            for (double[] s : slices(f.durationSec, mode)) secs += s[1] - s[0];
            winFrac = secs / f.durationSec;
            winSec = (int) secs;
        }
        long est = f.estimatedFullBytes >= 0 ? f.estimatedFullBytes
                : Math.round(f.fileSize * Math.min(1.0, winFrac));
        // MP4 with a 256 KB gap costs at most ~4 requests per media second (measured on a real file: 1931 GETs for 600 s).
        // At that rate a full plan of 6 MP4 files stays under MP4_MAX_REQUESTS, which is left as a fuse.
        int reqs = f.container == Container.MP4 ? winSec * 4
                : (int) Math.max(4, est / 1_048_576 + 4);
        return new FilePlan(f, mode, slices(f.durationSec, mode), est, reqs);
    }

    static List<double[]> slices(double duration, Mode mode) {
        List<double[]> out = new ArrayList<>();
        double tailStart = Math.max(0, duration - tailSec(duration));
        if (mode != Mode.TAIL) out.add(new double[]{0, Math.min(mode == Mode.HEAD ? firstHeadSec(duration) : headSec(duration), duration)});
        if (mode == Mode.TAIL) out.add(new double[]{tailStart, duration});
        else if (mode == Mode.FULL && tailStart > 0) out.add(new double[]{tailStart, duration});
        return out;
    }

    /** Head-only plan of the same file (the fetcher re-derives its slices from the measured duration). */
    public static FilePlan headPlan(FilePlan p) {
        FilePlan q = price(p.ref, Mode.HEAD);
        return new FilePlan(p.ref, Mode.HEAD, q.slices, q.estimatedBytes, q.estimatedRequests);
    }

    /**
     * Season-sized head-only plan: [0, windowSec) (capped at the file length).
     * With no benefit (window at or below the default first read) it returns
     * {@link #headPlan} unchanged, so jobs without stored season intros are
     * byte-identical to today. A 240 s stored head stays usable through the
     * normal path: it satisfies a 240 s plan outright (headLengthOk), and for a
     * longer season window the fetch reads the full first window once and the
     * extension still reads only the unread part (concatHead join).
     */
    public static FilePlan seasonHeadPlan(FilePlan p, double windowSec) {
        double base = firstHeadSec(p.ref.durationSec);
        double w = windowSec;
        if (!(w > 0)) w = base;
        if (w <= base + 0.001) return headPlan(p);
        double to = p.ref.durationSec > 0 ? Math.min(w, p.ref.durationSec) : w;
        if (to <= base + 0.001) return headPlan(p);
        List<double[]> s = new ArrayList<>();
        s.add(new double[]{0, to});
        FilePlan q = price(p.ref, Mode.HEAD);
        double first = Math.max(1.0, base);
        long est = Math.round(q.estimatedBytes * to / first);
        return new FilePlan(p.ref, Mode.HEAD, s, est, q.estimatedRequests);
    }

    /** Extension read of the same file: only [fromSec,toSec) of the head, never the part already read.
     * The byte estimate scales the first-window price by length; the fetcher re-prices from the index. */
    public static FilePlan headExtendPlan(FilePlan p, double fromSec, double toSec) {
        List<double[]> s = new ArrayList<>();
        s.add(new double[]{fromSec, toSec});
        FilePlan q = price(p.ref, Mode.HEAD);
        double first = Math.max(1.0, firstHeadSec(p.ref.durationSec));
        long est = Math.round(q.estimatedBytes * Math.max(0.0, toSec - fromSec) / first);
        return new FilePlan(p.ref, Mode.HEAD, s, est, q.estimatedRequests);
    }

    /** Tail-only plan of the same file (the fetcher re-derives its slices from the measured duration). */
    public static FilePlan tailPlan(FilePlan p) {
        FilePlan q = price(p.ref, Mode.TAIL);
        return new FilePlan(p.ref, Mode.TAIL, q.slices, q.estimatedBytes, q.estimatedRequests);
    }

    /** Cost of this plan's mode for one file, for reports. */
    public static long estimate(FileRef f, Mode mode) { return price(f, mode).estimatedBytes; }

    /** A file plan with explicit slices (the runner's fetcher re-prices it from the real index). */
    public static FilePlan filePlan(FileRef ref, Mode mode, List<double[]> slices) {
        FilePlan p = price(ref, mode);
        return new FilePlan(ref, mode, slices, p.estimatedBytes, p.estimatedRequests);
    }
}
