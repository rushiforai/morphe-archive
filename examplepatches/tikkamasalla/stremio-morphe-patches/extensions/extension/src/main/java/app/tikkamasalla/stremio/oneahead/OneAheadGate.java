package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Pure decisions of the one-ahead wiring (no Android, no IO): when the detector may
 * start, which files may vote, and how a file is identified. The Android glue in
 * OneAheadTrigger supplies measured facts; everything here is unit tested.
 */
public final class OneAheadGate {
    private OneAheadGate() {}

    // ---- trigger -----------------------------------------------------------

    /**
     * Null starts the runner; otherwise one refusal word for the log. The lookup
     * gates only when TRUSTED coverage found both an intro and credits (embedded
     * chapters, own saved times, or borrowed-with-proof): a missing one is exactly
     * what the detector can still work out. Online databases never count.
     */
    public static String decide(boolean settingOn, boolean series, boolean directHttp,
                                boolean trustedIntro, boolean trustedCredits, boolean hasResult) {
        if (!settingOn) return "setting-off";
        if (!series) return "not-series";
        if (!directHttp) return "not-direct";
        if (trustedIntro && trustedCredits) return "already-known";
        if (hasResult) return "has-result";
        return null;
    }

    /**
     * SP-323: a stored audio result without an opening does not stand for the playing episode's own
     * intro search, which the app already admits for it (SP-60/SP-256: one search per episode and build).
     * A next-episode job whose opening ran past its 360 s read window (window-cut) stores the credits
     * only; the worker then refused the playing search with "has-result", so the search that reads
     * further (progressive heads to 480 s) never ran (TV 12-18: Tokyo Revengers S4E10, opening
     * 277.0-367.9 s, skipped only by the 57.5 s listener template). Only a result with no intro segment
     * at all, only the playing-audio job, never over a trusted intro. Pure.
     */
    public static boolean introSearchReopens(boolean playingAudio, boolean trustedIntro, OneAheadResult stored) {
        if (!playingAudio || trustedIntro || stored == null) return false;
        for (OneAheadResult.Segment s : stored.segments) if (s != null && "intro".equals(s.type)) return false;
        return true;
    }

    /**
     * SP-323: the runner's same-day block for that search. A file finished today without an opening
     * runs once more as the playing episode's search while it has fewer than two attempts today (the
     * next-episode job was one, this search makes two), so it can never loop. Pure.
     */
    public static boolean introSearchReopensToday(boolean playingEpisode, OneAheadResult snapshot, int attemptsToday) {
        return attemptsToday < 2 && introSearchReopens(playingEpisode, false, snapshot);
    }

    /** Which steps run for the two switches: borrow copies chapters, detection works out times. */
    public static boolean jobRuns(boolean borrowOn, boolean oneAheadOn) { return borrowOn || oneAheadOn; }
    /** The credits text scan is a third reason for a job: it needs no audio detection. */
    public static boolean jobRuns(boolean borrowOn, boolean oneAheadOn, boolean creditsTextOn) {
        return borrowOn || oneAheadOn || creditsTextOn;
    }
    /** Text scan only: the audio detector is off but the text scan is on (no audio work at all). */
    public static boolean runTextOnly(boolean oneAheadOn, boolean creditsTextOn) { return creditsTextOn && !oneAheadOn; }
    public static boolean runBorrow(boolean borrowOn) { return borrowOn; }
    /** BORROW-2: the one line of a job whose borrow step did nothing. */
    public static String borrowNoneLine(String videoId, String why) { return "borrow none vid=" + videoId + " why=" + why; }
    /** BORROW-2c: the class name only, never the message: it can hold a link. */
    public static String borrowErrorWhy(Throwable t) { return "error:" + t.getClass().getSimpleName(); }

    /**
     * True when the stored results already cover every step this job would run for the target:
     * the audio steps (borrow, detection) need the audio result, the text scan needs a text
     * result unless the credits are already trusted (chapters, own times: the text scan only
     * ever finds credits and a preview card, never an intro). An audio result without a text
     * result leaves the text scan to run on its own; a text result without an audio result
     * covers a text-only job.
     */
    public static boolean resultsCover(boolean borrowOn, boolean oneAheadOn, boolean creditsTextOn,
                                       boolean trustedCredits, boolean hasAudioResult, boolean hasTextResult) {
        boolean needAudio = borrowOn || oneAheadOn;
        boolean needText = creditsTextOn && !trustedCredits;
        return (!needAudio || hasAudioResult) && (!needText || hasTextResult);
    }
    public static boolean runDetect(boolean oneAheadOn) { return oneAheadOn; }

    /**
     * The target's refusal word before any read of its link. A link not marked cached is
     * never read by this feature: touching one can start a download in the user's account.
     */
    public static String decideTarget(boolean settingOn, boolean series, String url, boolean cached,
                                      boolean trustedIntro, boolean trustedCredits, boolean hasResult) {
        if (settingOn && series && !cached) return "not-cached";
        return decide(settingOn, series, isDirectHttp(url), trustedIntro, trustedCredits, hasResult);
    }

    /**
     * Test-mode gate: a withheld source never stops the audio job. Pure; no Android.
     */
    public static boolean testRefusalStands(String testMode, int sourceKind) {
        return !app.tikkamasalla.stremio.introskip.TestSources.withholdsKind(testMode, sourceKind);
    }

    // ---- text credits merge (IntroSkipBridge) -----------------------------------

    /** The most a text start may move a database credits start, and only later (never earlier). */
    public static final double TEXT_DB_MOVE_S = 60.0;
    /** A moved database credits range keeps at least this much after the new start. */
    private static final double TEXT_MIN_LEFT_S = 5.0;

    /** What the text credits start may do when no detector range exists: nothing, add one, or move a database start. */
    public static final class TextCredits {
        public static final int NONE = 0, ADD = 1, MOVE_DB_START = 2;
        public final int kind;
        public final double start, end;
        TextCredits(int kind, double start, double end) { this.kind = kind; this.start = start; this.end = end; }
    }

    private static final TextCredits NO_TEXT = new TextCredits(TextCredits.NONE, 0, 0);

    /**
     * The text-only credits decision, after chapters, own times, borrowed and theme ranges have
     * already been ruled out by the caller (they stand and text adds nothing). With a database
     * credits range its START may move later by at most {@link #TEXT_DB_MOVE_S}; its end is
     * kept (a bounded end is a post-credits scene, never extended to end-of-file), and it never
     * moves earlier. With no credits range text adds [start, end-of-file] only when that passes
     * the same sanity every source gets (start at 40% of the runtime or later, 600 s at most):
     * a range sanity would drop later must not be built, so nothing is removed for it. Pure.
     */
    public static TextCredits textCredits(boolean hasDb, double dbStart, double dbEnd,
                                          double textStart, double runtime) {
        if (!(runtime > 0) || !Double.isFinite(textStart) || textStart < 0 || textStart >= runtime) return NO_TEXT;
        if (hasDb) {
            if (!Double.isFinite(dbStart) || !Double.isFinite(dbEnd) || !(dbEnd > dbStart)) return NO_TEXT;
            double move = textStart - dbStart;
            if (move > 0 && move <= TEXT_DB_MOVE_S && dbEnd - textStart >= TEXT_MIN_LEFT_S)
                return new TextCredits(TextCredits.MOVE_DB_START, textStart, dbEnd);
            return NO_TEXT;
        }
        if (!OneAheadShow.sane(new OneAheadShow.Seg("credits", textStart, runtime), runtime)) return NO_TEXT;
        return new TextCredits(TextCredits.ADD, textStart, runtime);
    }

    /**
     * True when a credits range from this source must be left alone by the text scan: chapters,
     * own times, borrowed or theme ranges and anything else that is not an online database range.
     * A database range (also one the detector-first rule already replaced) is the one kind whose
     * start text may move.
     */
    public static boolean textYieldsTo(String source) {
        return source == null || !EdgeMerge.isOnlineDatabase(source);
    }

    /**
     * A text preview card may sit over a credits range only where the shared trim just ends
     * that range at the card (a gap of 10 s or more); it never drops a range, and never touches
     * an own-times range at all.
     */
    public static boolean textPreviewKeepsCredits(boolean own, double creditsStart, double previewStart) {
        return !own && previewStart - creditsStart >= 10.0;
    }

    // ---- prefetch guard (IntroSkipBridge) -------------------------------------

    /** A finished lookup is reported, never fetched again; no length never runs. */
    public static boolean prefetchFetches(long length, boolean hasDone, boolean inflight) {
        return length > 0 && !hasDone && !inflight;
    }

    /** Only a finished result is handed to the trigger; an inflight one stays silent. */
    public static boolean prefetchCallback(long length, boolean hasDone) {
        return length > 0 && hasDone;
    }

    /** The external path starts only with a known next id and a known length. */
    public static boolean externalStarts(String nextVideoId, String metaId, long lengthSec) {
        return nextVideoId != null && nextVideoId.length() > 0
                && metaId != null && metaId.length() > 0 && lengthSec > 0;
    }

    /** Own times stop the run only when every missing type is already covered. */
    public static boolean ownCovers(boolean needIntro, boolean needCredits,
                                    boolean ownIntro, boolean ownCredits) {
        return (ownIntro || ownCredits) && (!needIntro || ownIntro) && (!needCredits || ownCredits);
    }

    public static boolean isDirectHttp(String url) {
        if (url == null) return false;
        String u = url.toLowerCase(Locale.ROOT);
        if (!u.startsWith("http://") && !u.startsWith("https://")) return false;
        // The local streaming server: behind it is a torrent read from the swarm, not a file on a CDN.
        int from = u.indexOf("://") + 3, to = from;
        while (to < u.length() && "/?#".indexOf(u.charAt(to)) < 0) to++;
        String host = u.substring(from, to);
        host = host.substring(host.lastIndexOf('@') + 1);
        if (host.startsWith("[::1]")) return false;
        int port = host.indexOf(':');
        if (port >= 0) host = host.substring(0, port);
        return !(host.equals("localhost") || host.equals("0.0.0.0") || host.matches("127[.][0-9]+[.][0-9]+[.][0-9]+"));
    }

    /** Seconds in a meta runtime ("24 min", "1h 30min", "1h"); 0 when none. Only prices a plan. */
    public static double runtimeSec(String text) {
        if (text == null) return 0;
        java.util.regex.Matcher h = java.util.regex.Pattern.compile("(?i)([0-9]+)[ ]*h").matcher(text);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?i)([0-9]+)[ ]*m").matcher(text);
        long hours = h.find() ? Long.parseLong(h.group(1)) : 0, mins = m.find() ? Long.parseLong(m.group(1)) : 0;
        return (hours * 60 + mins) * 60.0;
    }

    /**
     * SP-77i: how far the catalogue runtime may be from the playing file's own length before it is
     * taken for a wrong entry. Double-length premieres and finales are common and must not flip the
     * estimate; a factor of 3 is beyond any normal episode-length spread inside one season.
     */
    public static final double RUNTIME_DISAGREE = 3.0;

    /**
     * SP-298: plausible bounds (3 min .. 3 h) for a measured/header episode duration to override a
     * plausible catalogue runtime or anchor rate/reference sanity checks. Corrupt 10x MKV headers
     * (e.g. Doctor Who S1E5: 27051.5 s = 7.5 h vs 2820 s catalogue) or truncated headers (< 3 min)
     * sit outside this band.
     */
    public static final double MIN_PLAUSIBLE_EPISODE_SEC = 180.0;
    public static final double MAX_PLAUSIBLE_EPISODE_SEC = 10_800.0;

    /** SP-298: true when {@code sec} is finite and within [{@link #MIN_PLAUSIBLE_EPISODE_SEC}, {@link #MAX_PLAUSIBLE_EPISODE_SEC}]. Pure. */
    public static boolean isPlausibleEpisodeSec(double sec) {
        return sec >= MIN_PLAUSIBLE_EPISODE_SEC && sec <= MAX_PLAUSIBLE_EPISODE_SEC
                && !Double.isNaN(sec) && !Double.isInfinite(sec);
    }

    /**
     * SP-77i + SP-298: the runtime used to price a season's files (size floor, MB per minute, duration share).
     * It is the catalogue runtime, as before, unless the playing file's own measured length is known
     * and the two differ by more than {@link #RUNTIME_DISAGREE}: then the catalogue entry is wrong and
     * the playing length is used — EXCEPT (SP-298) when the catalogue runtime is already plausible
     * and the playing length is implausible (outside 3 min .. 3 h, e.g. a 10x corrupt MKV duration
     * header of 27051.5 s vs 2820 s catalogue), in which case the plausible catalogue runtime stands.
     * Without a catalogue runtime the playing length is used, as before; 0 when neither is known.
     */
    public static double planRuntimeSec(double catalogueSec, double playingSec) {
        boolean cat = catalogueSec > 0 && !Double.isNaN(catalogueSec) && !Double.isInfinite(catalogueSec);
        boolean play = playingSec > 0 && !Double.isNaN(playingSec) && !Double.isInfinite(playingSec);
        if (!cat) return play ? playingSec : 0;
        if (!play) return catalogueSec;
        if (isPlausibleEpisodeSec(catalogueSec) && !isPlausibleEpisodeSec(playingSec)) return catalogueSec;
        double ratio = catalogueSec / playingSec;
        return ratio > RUNTIME_DISAGREE || ratio < 1.0 / RUNTIME_DISAGREE ? playingSec : catalogueSec;
    }

    /**
     * SP-298: duration used by the relative RATE_GATE guard ({@code fileSize / guardDur}) and
     * playing-file fallback byte budget so a corrupt > 3 h container header (e.g. 27051.5 s on a
     * 47 min episode) does not price a healthy read at 1/10th its true MB/min and abort it.
     * Normal and short durations (<= 3 h) are kept unchanged; only > 3 h stated durations fall
     * back to a plausible {@code planDurSec} (or 0 if uncorroborated by catalogue). Pure.
     */
    public static double rateGuardDurationSec(double planDurSec, double statedDurSec) {
        boolean stated = statedDurSec > 0 && !Double.isNaN(statedDurSec) && !Double.isInfinite(statedDurSec);
        boolean plan = planDurSec > 0 && !Double.isNaN(planDurSec) && !Double.isInfinite(planDurSec);
        if (!stated) return plan ? planDurSec : 0;
        if (statedDurSec > MAX_PLAUSIBLE_EPISODE_SEC) {
            if (isPlausibleEpisodeSec(planDurSec)) return planDurSec;
            return plan && statedDurSec <= planDurSec * RUNTIME_DISAGREE ? statedDurSec : 0;
        }
        return statedDurSec;
    }

    /**
     * SP-298: duration used to anchor reference-episode length checks ({@code expectGate},
     * {@code accepts}, {@code sp66IsClip}) so a corrupt target header (> 3 h or < 3 min against a
     * plausible catalogue runtime) does not discard every normal neighbour episode as a clip. Pure.
     */
    public static double refAnchorDurationSec(double planDurSec, double measuredTargetDurSec) {
        boolean meas = measuredTargetDurSec > 0 && !Double.isNaN(measuredTargetDurSec) && !Double.isInfinite(measuredTargetDurSec);
        if (!meas) return isPlausibleEpisodeSec(planDurSec) ? planDurSec : 0;
        if (measuredTargetDurSec > MAX_PLAUSIBLE_EPISODE_SEC) {
            if (isPlausibleEpisodeSec(planDurSec)) return planDurSec;
            boolean plan = planDurSec > 0 && !Double.isNaN(planDurSec) && !Double.isInfinite(planDurSec);
            return plan && measuredTargetDurSec <= planDurSec * RUNTIME_DISAGREE ? measuredTargetDurSec : 0;
        }
        if (measuredTargetDurSec < MIN_PLAUSIBLE_EPISODE_SEC && isPlausibleEpisodeSec(planDurSec)) {
            return planDurSec;
        }
        return measuredTargetDurSec;
    }

    /** SP-77i log line when the playing length replaced a catalogue runtime (ids only, never an address). */
    public static String runtimeFixLine(double catalogueSec, double playingSec, double usedSec, String videoId) {
        return "sp77i runtime catalogue=" + Math.round(catalogueSec) + " playing=" + Math.round(playingSec)
                + " used=" + Math.round(usedSec) + " vid=" + (videoId == null ? "" : videoId);
    }

    // ---- finale --------------------------------------------------------------

    /** Episodes at the end of a season's list that count as finales: a list can end in a recap or an OVA. */
    public static final int FINALE_TAIL = 2;

    /** SP-41v: 3-4 episode mini-seasons reserve only the final episode so 2-3 remain usable references;
     * standard seasons (>= 5 eps) and tiny lists (< 3 eps) keep {@link #FINALE_TAIL}. */
    public static int finaleTail(int seasonSize) {
        return (seasonSize >= 3 && seasonSize <= 4) ? 1 : FINALE_TAIL;
    }

    /**
     * The last {@link #finaleTail(int)} listed episodes of a season count as finales (2 for standard
     * seasons, 1 for 3-4 episode seasons). A flagged episode only loses credits without file-end
     * agreement. A missing list treats the TARGET as a finale (safety: without the flag the detector
     * can report a long false credits segment).
     */
    public static boolean isFinale(String episodeId, List<String> seasonIdsInOrder) {
        if (seasonIdsInOrder == null || seasonIdsInOrder.isEmpty()) return true;
        if (episodeId == null) return true;
        // An episode the list does not contain (not yet listed, or another
        // season's) is treated as a finale: the safe direction.
        int at = seasonIdsInOrder.indexOf(episodeId);
        return at < 0 || at >= seasonIdsInOrder.size() - finaleTail(seasonIdsInOrder.size());
    }

    /**
     * Candidate flag: with no list, a candidate is not called a finale (calling
     * every candidate one would make the planner drop them all). With a list,
     * the same rule as the target applies.
     */
    public static boolean candidateFinale(String episodeId, List<String> seasonIdsInOrder) {
        if (seasonIdsInOrder == null || seasonIdsInOrder.isEmpty()) return false;
        return isFinale(episodeId, seasonIdsInOrder);
    }

    // ---- candidates ----------------------------------------------------------

    /** SP-293: timezone + early-release grace window (24 h) before an episode is treated as unaired. */
    public static final long UNAIRED_GRACE_MS = 24L * 3600_000L;

    /**
     * SP-293: true only when {@code releasedIso} begins with a valid UTC calendar date strictly more
     * than {@link #UNAIRED_GRACE_MS} (24 h) ahead of {@code nowMs}. Blank, malformed, or invalid dates
     * (and non-positive clocks) fail open ({@code false}) so aired episodes are never skipped.
     */
    public static boolean isUnaired(String releasedIso, long nowMs) {
        if (releasedIso == null || nowMs <= 0L) return false;
        String t = releasedIso.trim();
        if (t.length() < 10) return false;
        if (t.length() > 10) {
            char sep = t.charAt(10);
            if (sep != 'T' && sep != 't' && sep != ' ') return false;
        }
        if (t.charAt(4) != '-' || t.charAt(7) != '-') return false;
        int year = parseDigits(t, 0, 4), month = parseDigits(t, 5, 2), day = parseDigits(t, 8, 2);
        if (year < 1970 || year > 2100 || month < 1 || month > 12 || day < 1 || day > 31) return false;
        try {
            java.util.GregorianCalendar cal = new java.util.GregorianCalendar(java.util.TimeZone.getTimeZone("UTC"));
            cal.setLenient(false);
            cal.set(year, month - 1, day, 0, 0, 0);
            cal.set(java.util.GregorianCalendar.MILLISECOND, 0);
            return cal.getTimeInMillis() - nowMs > UNAIRED_GRACE_MS;
        } catch (RuntimeException badDate) {
            return false;
        }
    }

    private static int parseDigits(String s, int off, int len) {
        int val = 0;
        for (int i = 0; i < len; i++) {
            char c = s.charAt(off + i);
            if (c < '0' || c > '9') return -1;
            val = val * 10 + (c - '0');
        }
        return val;
    }

    /**
     * SP-293: identifies future episodes strictly after {@code targetId} whose release date is more
     * than 24 h ahead of {@code nowMs}. Never marks {@code targetId} or any earlier episode unaired.
     * Safety guard: if {@code targetId} itself looks unaired (wrong device clock or early-leaked
     * season), returns empty so dates are ignored and the query-loop fallback handles it.
     */
    public static java.util.Set<String> unairedAfterTarget(List<String> seasonIdsInOrder,
                                                           List<String> releasedDatesInOrder,
                                                           String targetId, long nowMs) {
        if (seasonIdsInOrder == null || releasedDatesInOrder == null || targetId == null || nowMs <= 0L) {
            return java.util.Collections.emptySet();
        }
        int n = Math.min(seasonIdsInOrder.size(), releasedDatesInOrder.size());
        int at = -1;
        for (int i = 0; i < n; i++) {
            if (targetId.equals(seasonIdsInOrder.get(i))) at = i;
        }
        if (at < 0 || isUnaired(releasedDatesInOrder.get(at), nowMs)) {
            return java.util.Collections.emptySet();
        }
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        for (int i = at + 1; i < n; i++) {
            String id = seasonIdsInOrder.get(i);
            if (id != null && !id.isEmpty() && !targetId.equals(id) && isUnaired(releasedDatesInOrder.get(i), nowMs)) {
                out.add(id);
            }
        }
        return out.isEmpty() ? java.util.Collections.emptySet() : java.util.Collections.unmodifiableSet(out);
    }

    /**
     * SP-293: view of {@code seasonIdsInOrder} excluding {@code unairedIds}, used only when picking
     * extra reference episodes (never for {@link #isFinale} or {@code nextEpisodeId}). Never turns a
     * non-empty season list into an empty list.
     */
    public static List<String> airedOnly(List<String> seasonIdsInOrder, java.util.Set<String> unairedIds) {
        if (seasonIdsInOrder == null || seasonIdsInOrder.isEmpty() || unairedIds == null || unairedIds.isEmpty()) {
            return seasonIdsInOrder;
        }
        List<String> out = new ArrayList<>(seasonIdsInOrder.size());
        for (String id : seasonIdsInOrder) {
            if (id != null && !unairedIds.contains(id)) out.add(id);
        }
        return out.isEmpty() ? seasonIdsInOrder : out;
    }

    /**
     * Episodes worth a stream query for references: later ones first, then earlier ones, nearest
     * first, no finales (they cannot vote). Near a season's end the later ones run out.
     */
    public static List<String> queryOrder(List<String> seasonIdsInOrder, String targetId) {
        return queryOrder(seasonIdsInOrder, targetId, null);
    }

    /**
     * SP-293: same order as {@link #queryOrder(List, String)} while skipping episodes known to be
     * unaired ({@code unairedIds}) so currently-airing weekly shows reach earlier aired episodes
     * instead of exhausting the ask budget on empty future episodes.
     */
    public static List<String> queryOrder(List<String> seasonIdsInOrder, String targetId,
                                          java.util.Set<String> unairedIds) {
        List<String> out = new ArrayList<>();
        if (seasonIdsInOrder == null) return out;
        int at = seasonIdsInOrder.indexOf(targetId);
        if (at < 0) return out;
        int usableEnd = seasonIdsInOrder.size() - finaleTail(seasonIdsInOrder.size());
        boolean filter = unairedIds != null && !unairedIds.isEmpty();
        // The season's first episode is asked first: the detector's premiere checks need it as a reference.
        if (at > 0 && usableEnd > 0) {
            String first = seasonIdsInOrder.get(0);
            if (!filter || !unairedIds.contains(first)) out.add(first);
        }
        for (int i = at + 1; i < usableEnd; i++) {
            String id = seasonIdsInOrder.get(i);
            if (!filter || !unairedIds.contains(id)) out.add(id);
        }
        for (int i = Math.min(at, usableEnd) - 1; i >= 1; i--) {
            String id = seasonIdsInOrder.get(i);
            if (!filter || !unairedIds.contains(id)) out.add(id);
        }
        return out;
    }

    /**
     * The row to read for one reference, from {url, fileName, cached, size} rows: only rows marked
     * cached, the target's release group first (a reference only votes when it matches the target),
     * then the smallest known size.
     */
    public static String[] pickReference(List<String[]> rows, String targetGroup) {
        String[] best = null;
        long bestSize = Long.MAX_VALUE;
        boolean bestSame = false;
        for (String[] row : rows) {
            if (row == null || row.length < 4 || !"1".equals(row[2])) continue;
            long size = Long.MAX_VALUE;
            try { long v = Long.parseLong(row[3]); if (v > 0) size = v; } catch (RuntimeException unknown) { /* last */ }
            boolean same = sameGroup(releaseGroup(row.length > 1 ? row[1] : ""), targetGroup);
            if (best == null || (same && !bestSame) || (same == bestSame && size < bestSize)) {
                best = row; bestSize = size; bestSame = same;
            }
        }
        return best;
    }

    // ---- small references ---------------------------------------------------------------------

    /**
     * The detector reads only 80-1500 Hz at 4 kHz mono, and the theme is the same in a small release of the same
     * episode, so a reference may be the smallest sound release instead of the target's release group. What a small
     * release can still get wrong is the audio itself, so every guard below is about the audio the row names.
     * Below this many bytes per hour of runtime a release is a stripped or broken encode. Measured: small MP4s of
     * 85 to 190 MB per hour matched the originals to the second on Better Call Saul and The Simpsons, and the lowest
     * ones (85 to 120 MB per hour) lost the Severance intros; 150 sits inside that band, it is not a fitted number.
     */
    public static final long SMALL_REF_MIN_BYTES_PER_HOUR = 150_000_000L;
    /** Upper bound per hour of runtime and overall (matching StreamRanker.PACK_SIZE_HINT_BYTES) for an episode-sized same-pack file. */
    public static final long SMALL_REF_PACK_MAX_BYTES = 25_000_000_000L;
    public static final long SMALL_REF_PACK_MAX_BYTES_PER_HOUR = 25_000_000_000L;
    /** The least size in bytes a small reference of this runtime may have. */
    public static long smallRefFloor(double durationSec) {
        return (long) (SMALL_REF_MIN_BYTES_PER_HOUR * durationSec / 3600.0);
    }
    /** The largest size in bytes an episode-sized same-pack file of this runtime may have (refuses pack-total sizes). */
    public static long smallRefPackMax(double durationSec) {
        if (!(durationSec > 0)) return 0;
        return Math.min(SMALL_REF_PACK_MAX_BYTES, (long) (SMALL_REF_PACK_MAX_BYTES_PER_HOUR * durationSec / 3600.0));
    }
    /** What the viewer's file asks of a reference: release group, audio language (ISO 639-2, "" unknown), channels (0 unknown), runtime seconds, playing row name ("" unknown). */
    public static final class RefWant {
        public final String group, lang, targetName;
        public final int channels;
        public final double durationSec;
        public RefWant(String group, String lang, int channels, double durationSec) {
            this(group, lang, channels, durationSec, "");
        }
        public RefWant(String group, String lang, int channels, double durationSec, String targetName) {
            this.group = group == null ? "" : group; this.lang = lang == null ? "" : lang;
            this.channels = channels; this.durationSec = durationSec;
            this.targetName = targetName == null ? "" : targetName;
        }
    }

    /** Words in a release name, lower case, split on anything that is not a letter or digit. */
    private static List<String> words(String name) {
        List<String> out = new ArrayList<>();
        if (name == null) return out;
        for (String w : name.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) if (w.length() > 0) out.add(w);
        return out;
    }

    private static final java.util.Set<String> JUNK = new java.util.HashSet<>(java.util.Arrays.asList(
            "cam", "hdcam", "camrip", "ts", "hdts", "telesync", "tc", "telecine", "scr", "screener",
            "dvdscr", "workprint", "sample", "trailer"));
    /** Unambiguous bad-source tags that never appear as episode title words. */
    private static final java.util.Set<String> HARD_JUNK = new java.util.HashSet<>(java.util.Arrays.asList(
            "hdcam", "camrip", "hdts", "telesync", "telecine", "dvdscr"));
    /** Release tags that carry no title meaning (a junk tag beside only these is still junk). */
    private static final java.util.Set<String> MOD_WORDS = new java.util.HashSet<>(java.util.Arrays.asList(
            "proper", "repack", "hq"));
    private static final java.util.regex.Pattern MOD_NUM = java.util.regex.Pattern.compile("v[0-9]+|(?:19|20)[0-9]{2}");

    /**
     * PK-11 #1: source and audio-language tags carry no title meaning either ("FRENCH.CAM.720p"). WEB counts only
     * after the junk word ("SCREENER.WEB"): before it, it can be a title word ("Web Sample", see junkName).
     */
    private static final java.util.Set<String> MOD_TAGS = new java.util.HashSet<>(java.util.Arrays.asList(
            "amzn", "nf", "internal", "multi"));

    private static boolean isModifier(String w) {
        return MOD_WORDS.contains(w) || MOD_TAGS.contains(w) || LANG_WORDS.containsKey(w) || MOD_NUM.matcher(w).matches();
    }

    /** Video file extensions; one the demuxers do not open (they read MKV and MP4, see {@link #containerOf}) marks a name as junk. */
    private static final java.util.Set<String> VIDEO_EXTS = new java.util.HashSet<>(java.util.Arrays.asList(
            "mkv", "mp4", "m4v", "avi", "wmv", "mpg", "mpeg", "flv", "iso", "vob", "divx", "ogm", "rmvb", "ts",
            "m2ts", "mts", "webm", "mov", "3gp", "asf"));
    private static final java.util.regex.Pattern EPISODE_WORD = java.util.regex.Pattern.compile(
            "s\\d{1,3}e\\d{1,4}\\w*|\\d{1,2}x\\d{2,3}|ep?\\d{1,4}");
    /** Technical release tags that start release info after an episode title (resolutions, codecs, sources, audio). */
    private static final java.util.regex.Pattern TECH_WORD = java.util.regex.Pattern.compile(
            "(?:4320|2160|1440|1080)[pi]?|(?:720|576|540|480|360)[pi]|\\d{3,4}x\\d{3,4}|4k|8k|uhd|fhd"
                    + "|x264|x265|h264|h265|hevc|av1|xvid|divx|webrip|webdl|bluray|bdrip|bdremux|remux"
                    + "|hdtv|pdtv|dvdrip|brrip|10bit|8bit|aac|ac3|eac3|ddp\\d?|dd\\d|dts|dtshd|flac|truehd|atmos");

    private static boolean isTechAnchor(List<String> ws, int i) {
        String w = ws.get(i);
        if (TECH_WORD.matcher(w).matches()) return true;
        if (i + 1 >= ws.size()) return false;
        String next = ws.get(i + 1);
        return ("web".equals(w) && "dl".equals(next))
                || ("blu".equals(w) && "ray".equals(next))
                || ("h".equals(w) && ("264".equals(next) || "265".equals(next)))
                || ("e".equals(w) && "ac3".equals(next));
    }

    /** True when the file name ends with a known video extension our demuxers do not open (MKV/MP4/M4V only). */
    static boolean unsupportedContainerName(String fileName) {
        if (fileName == null) return false;
        String n = fileName.toLowerCase(Locale.ROOT);
        int dot = n.lastIndexOf('.');
        String ext = dot >= 0 && n.length() - dot <= 6 ? n.substring(dot + 1) : "";
        return VIDEO_EXTS.contains(ext) && containerOf(n) == OneAheadPlanner.Container.UNKNOWN;
    }

    /**
     * A camera, telesync or screener tag, a sample or trailer, or a container the demuxers do not read. The tags are
     * looked for after the episode token (SxxExx, 1x02, E02) only: a show called "Trailer Park Boys" is not a trailer.
     * Between the episode token and the first technical anchor (resolution, codec, source, audio), release modifiers
     * (PROPER, REPACK, HQ, v2, a year) carry no title meaning: a junk word beside only those still counts
     * ("PROPER.CAM.1080p"), while a junk word beside other title words stays an episode title ("The Trailer",
     * "Blood Sample", "Hidden Cam"). With no technical anchor, a trailing junk word reads as a clip tag
     * ("Pilot.Sample", "The Trailer") and a junk word right before the release group as a bad-source tag
     * ("SCREENER-EVO", "CAM-GROUP"); unambiguous piracy tags (HDCAM, TELESYNC, DVDSCR, ...) and any junk word
     * at or after the technical anchor always count. A name with no episode token is searched whole.
     */
    static boolean junkName(String fileName) {
        if (fileName == null) return false;
        String n = fileName.toLowerCase(Locale.ROOT);
        int dot = n.lastIndexOf('.');
        String ext = dot >= 0 && n.length() - dot <= 6 ? n.substring(dot + 1) : "";
        if (unsupportedContainerName(n)) return true;
        List<String> ws = words(ext.isEmpty() ? n : n.substring(0, dot));
        int from = 0;
        for (int i = 0; i < ws.size(); i++) if (EPISODE_WORD.matcher(ws.get(i)).matches()) { from = i + 1; break; }
        if (from == 0) {
            for (int i = 0; i < ws.size(); i++) if (JUNK.contains(ws.get(i))) return true;
            return false;
        }
        int tech = ws.size();
        for (int i = from; i < ws.size(); i++) {
            if (HARD_JUNK.contains(ws.get(i))) return true;
            if (tech == ws.size() && isTechAnchor(ws, i)) tech = i;
        }
        for (int i = tech; i < ws.size(); i++) if (JUNK.contains(ws.get(i))) return true;
        if (tech > from) {
            boolean rest = true;
            boolean any = false;
            for (int i = from; i < tech; i++) {
                String w = ws.get(i);
                if (isModifier(w) || (any && "web".equals(w))) continue;
                any = true;
                if (!JUNK.contains(w)) { rest = false; break; }
            }
            if (any && rest) return true;
        }
        if (tech == ws.size() && tech > from) {
            // No technical anchor: a trailing junk word is a clip tag, and junk right before
            // the release group is a bad-source tag.
            if (JUNK.contains(ws.get(ws.size() - 1))) return true;
            String g = releaseGroup(fileName).toLowerCase(Locale.ROOT);
            if (g.length() > 0) {
                for (int j = from + 1; j < ws.size(); j++) {
                    if (ws.get(j).equals(g) && JUNK.contains(ws.get(j - 1))) return true;
                }
            }
        }
        return false;
    }

    private static final java.util.Map<String, String> LANG_WORDS = new java.util.HashMap<>();
    static {
        String[][] t = {
            {"rus", "rus"}, {"russian", "rus"}, {"ukr", "ukr"}, {"ukrainian", "ukr"},
            {"latino", "spa"}, {"castellano", "spa"}, {"spanish", "spa"}, {"esp", "spa"}, {"spa", "spa"},
            {"french", "fra"}, {"truefrench", "fra"}, {"vff", "fra"}, {"vfq", "fra"}, {"vf", "fra"}, {"fre", "fra"},
            {"german", "deu"}, {"deutsch", "deu"}, {"ger", "deu"}, {"ita", "ita"}, {"italian", "ita"},
            {"portuguese", "por"}, {"dublado", "por"}, {"polish", "pol"}, {"lektor", "pol"}, {"pol", "pol"},
            {"hindi", "hin"}, {"tamil", "tam"}, {"telugu", "tel"}, {"thai", "tha"}, {"turkish", "tur"},
            {"arabic", "ara"}, {"czech", "ces"}, {"hungarian", "hun"}, {"dutch", "nld"},
            {"english", "eng"}, {"eng", "eng"}, {"japanese", "jpn"}, {"jpn", "jpn"}, {"jap", "jpn"},
            {"korean", "kor"}, {"kor", "kor"}, {"chinese", "zho"}, {"mandarin", "zho"}, {"cantonese", "zho"}};
        for (String[] e : t) LANG_WORDS.put(e[0], e[1]);
    }

    /**
     * True when the name declares audio languages and the wanted one is not among them (a Russian or Latino dub for an
     * English run). A name that declares none, or "multi" or "dual" audio, is not a clash: the track chooser skips a file
     * that really lacks the language, which costs one reference and never gives a wrong answer.
     */
    static boolean languageClash(String fileName, String wantLang) {
        String want = app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(wantLang);
        if (want.isEmpty()) return false;
        boolean any = false;
        for (String w : words(fileName)) {
            if (w.equals("multi") || w.equals("dual")) return false;
            String l = LANG_WORDS.get(w);
            if (l == null) continue;
            if (l.equals(want)) return false;
            any = true;
        }
        if (hasCyrillic(fileName)) {
            return !want.equals("rus") && !want.equals("ukr");
        }
        return any;
    }

    private static boolean hasCyrillic(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u0400' && c <= '\u052f' && Character.isLetter(c)) return true;
        }
        return false;
    }

    private static final java.util.regex.Pattern MULTI_CH = java.util.regex.Pattern.compile(
            "(?<![0-9])[5-9][. ]1(?![0-9])|(?<![0-9a-z])[68] ?ch(?![a-z])|atmos|truehd");
    private static final java.util.regex.Pattern STEREO_CH = java.util.regex.Pattern.compile(
            "(?<![0-9])[12][. ]0(?![0-9])|(?<![0-9a-z])[12] ?ch(?![a-z])|stereo|mono");

    /** Channel layout a name declares: 6 for 5.1 or more, 2 for stereo or mono, 0 when it says nothing. */
    static int declaredChannels(String fileName) {
        if (fileName == null) return 0;
        String n = fileName.toLowerCase(Locale.ROOT);
        if (MULTI_CH.matcher(n).find()) return 6;
        if (STEREO_CH.matcher(n).find()) return 2;
        return 0;
    }

    private static final java.util.regex.Pattern FAST_AAC_TOKEN = java.util.regex.Pattern.compile(
            "(?<![a-z0-9])aac(?:2(?:\\.?0)?)?(?![a-z0-9])");
    private static final java.util.regex.Pattern HEAVY_AUDIO_TOKEN = java.util.regex.Pattern.compile(
            "(?<![a-z0-9])(?:dts|dtshd|dts-hd|truehd|atmos|flac|ac3|eac3|e-ac3|ddp\\d?|dd\\d)(?![a-z0-9])");

    /** True when the release name indicates fast-to-decode 2ch/AAC audio (never surround or heavy codecs). */
    static boolean isFast2chAac(String fileName) {
        if (fileName == null || fileName.isEmpty()) return false;
        if (declaredChannels(fileName) == 6) return false;
        String n = fileName.toLowerCase(Locale.ROOT);
        if (HEAVY_AUDIO_TOKEN.matcher(n).find()) return false;
        return FAST_AAC_TOKEN.matcher(n).find() || declaredChannels(fileName) == 2;
    }

    /** Strictly transitive effective-size key giving 2ch/AAC copies a 25% tie-break (size * 0.80 <= other iff size <= 1.25 * other). */
    static long decodeWeightedSize(long sizeBytes, String fileName) {
        if (sizeBytes <= 0) return sizeBytes;
        return isFast2chAac(fileName) ? (sizeBytes * 4L) / 5L : sizeBytes;
    }

    /** Compares two copy sizes with the transitive 25% 2ch/AAC tie-break (raw size breaks exact weighted ties). */
    static int compareCopySize(long sizeA, String nameA, long sizeB, String nameB) {
        long wa = decodeWeightedSize(sizeA, nameA), wb = decodeWeightedSize(sizeB, nameB);
        if (wa != wb) return Long.compare(wa, wb);
        boolean fa = isFast2chAac(nameA), fb = isFast2chAac(nameB);
        if (fa != fb) return fa ? -1 : 1;
        return Long.compare(sizeA, sizeB);
    }

    /**
     * The smallest cached release of one episode that is safe to read as a reference, or null when none is (the caller
     * then keeps {@link #pickReference}). Rows are {url, fileName, cached, size}. A row must be marked cached, have a
     * known size at or above {@link #SMALL_REF_MIN_BYTES_PER_HOUR} of the runtime, carry no camera, sample or
     * unreadable-container tag, no foreign dub tag, and a channel layout the target can be compared against: the same
     * release group as the target (when the name declares no layout), or a name that declares the target's layout (a name
     * that declares the other layout never passes, same group or not; a stereo release read against a 5.1
     * file moved or lost the intro on 2 of 4 measured shows); with the viewer's channel count unknown none is safe. The real duration is checked once the container is open
     * ({@link OneAheadSmallRef#accepts}); a row cannot say it. {@code passed[0]} receives how many rows passed.
     */
    public static String[] pickSmallReference(List<String[]> rows, RefWant want, int[] passed) {
        List<String[]> ok = smallReferenceRows(rows, want);
        if (passed != null && passed.length > 0) passed[0] = ok.size();
        return ok.isEmpty() ? null : ok.get(0);
    }

    /**
     * Every row {@link #pickSmallReference} would accept, smallest first (equal sizes keep the row order). The layout
     * guard must be evaluable: with the viewer's channel count unknown nothing passes, and a row whose name declares no
     * layout passes only with the target's release group.
     */
    public static List<String[]> smallReferenceRows(List<String[]> rows, RefWant want) {
        return smallReferenceRows(rows, want, true);
    }

    /** The same rows with or without the layout guard (the caller names why none passed). */
    static List<String[]> smallReferenceRows(List<String[]> rows, RefWant want, boolean layoutGuard) {
        List<String[]> out = new ArrayList<>();
        if (rows == null || want == null || !(want.durationSec > 0)) return out;
        long floor = smallRefFloor(want.durationSec);
        final java.util.Map<String[], Long> sizes = new java.util.IdentityHashMap<>();
        final java.util.Map<String[], Boolean> altCut = new java.util.IdentityHashMap<>();
        for (String[] row : rows) {
            if (row == null || row.length < 4 || !"1".equals(row[2])) continue;
            long size;
            try { size = Long.parseLong(row[3]); } catch (RuntimeException unknown) { continue; }
            if (size < floor) continue;
            String name = row[1] == null ? "" : row[1];
            if (junkName(name) || languageClash(name, want.lang)) continue;
            if (layoutGuard) {
                if (want.channels <= 0) continue;
                int declared = declaredChannels(name);
                // A declared layout must be the viewer's, whoever released it; a name that says nothing passes with the target's group only.
                if (declared != 0 ? declared != (want.channels > 2 ? 6 : 2) : !sameGroup(releaseGroup(name), want.group)) continue;
            }
            out.add(row);
            sizes.put(row, size);
            // Shared StreamRanker alternate-cut flag (no copy): broadcast cut ranks before EXTENDED/UNCUT/...
            altCut.put(row, OneAheadSmallRef.sharedAltCut(name));
        }
        out.sort((x, y) -> {
            boolean ax = altCut.get(x), ay = altCut.get(y);
            if (ax != ay) return ax ? 1 : -1;
            return compareCopySize(sizes.get(x), x[1], sizes.get(y), y[1]);
        });
        return out;
    }

    /**
     * Why one row is not a small reference (first failing gate guard), null when it passes
     * every gate guard (identity is still checked by the caller in OneAheadSmallRef).
     * Names: not-cached, bad-size, no-duration, below-floor, junk, language, layout-unknown, layout.
     */
    static String smallRefuseReason(String[] row, RefWant want, boolean layoutGuard) {
        if (row == null || row.length < 4 || !"1".equals(row[2])) return "not-cached";
        long size;
        try { size = Long.parseLong(row[3]); } catch (RuntimeException unknown) { return "bad-size"; }
        if (want == null || !(want.durationSec > 0)) return "no-duration";
        if (size < smallRefFloor(want.durationSec)) return "below-floor";
        String name = row[1] == null ? "" : row[1];
        if (junkName(name)) return "junk";
        if (languageClash(name, want.lang)) return "language";
        if (layoutGuard) {
            if (want.channels <= 0) return "layout-unknown";
            int declared = declaredChannels(name);
            if (declared != 0 ? declared != (want.channels > 2 ? 6 : 2) : !sameGroup(releaseGroup(name), want.group)) return "layout";
        }
        return null;
    }

    public static final int KIND_CACHED_FEATURES = 0, KIND_NOW_PLAYING = 1, KIND_STREAM = 2;

    /** One reference candidate before identity is measured. sizeBytes 0 = unknown. */
    public static final class Candidate {
        public final String episodeId, fileName;
        public final int kind;
        public final long sizeBytes;
        public Candidate(String episodeId, String fileName, int kind, long sizeBytes) {
            this.episodeId = episodeId; this.fileName = fileName;
            this.kind = kind; this.sizeBytes = sizeBytes;
        }
    }

    /**
     * Reference order: cached features, the file playing now, then queried streams;
     * inside a class, the target's release group first, then smaller files.
     */
    public static List<Candidate> orderCandidates(List<Candidate> in, final String targetGroup) {
        List<Candidate> out = new ArrayList<>();
        if (in != null) for (Candidate c : in) if (c != null) out.add(c);
        out.sort(Comparator.comparingInt((Candidate c) -> c.kind)
                .thenComparing(c -> !sameGroup(releaseGroup(c.fileName), targetGroup))
                .thenComparingLong(c -> c.sizeBytes <= 0 ? Long.MAX_VALUE : c.sizeBytes));
        return out;
    }

    /**
     * The planner re-sorts by (uncached, size), so group preference is enforced by
     * selection: when at least MIN_REFS candidates share the target's release
     * group, only those are passed (at most MAX_REFS); otherwise the ordered list.
     */
    public static List<Candidate> capForPlanner(List<Candidate> ordered, String targetGroup) {
        List<Candidate> out = new ArrayList<>();
        if (ordered == null) return out;
        // Cached features cost nothing and vote best: they always survive.
        for (Candidate c : ordered) {
            if (c.kind == KIND_CACHED_FEATURES) { if (out.size() < OneAheadPlanner.MAX_REFS) out.add(c); }
        }
        if (targetGroup != null && targetGroup.length() > 0) {
            List<Candidate> same = new ArrayList<>();
            for (Candidate c : ordered) {
                if (c.kind != KIND_CACHED_FEATURES && sameGroup(releaseGroup(c.fileName), targetGroup)) same.add(c);
            }
            if (same.size() >= OneAheadPlanner.MIN_REFS) {
                for (Candidate c : same) { if (out.size() >= OneAheadPlanner.MAX_REFS) break; if (!out.contains(c)) out.add(c); }
                return keepEarliest(ordered, out);
            }
        }
        for (Candidate c : ordered) { if (out.size() >= OneAheadPlanner.MAX_REFS) break; if (!out.contains(c)) out.add(c); }
        return keepEarliest(ordered, out);
    }

    /** The earliest episode among the candidates stays in the pick (replacing the last one when full): the planner
     * pins it, and the detector's premiere checks need it. */
    static List<Candidate> keepEarliest(List<Candidate> ordered, List<Candidate> out) {
        Candidate first = null;
        for (Candidate c : ordered) {
            if (first == null || Detector.before(Detector.epOrder(c.episodeId), Detector.epOrder(first.episodeId))) first = c;
        }
        if (first == null || out.contains(first) || Detector.epOrder(first.episodeId)[0] == Integer.MAX_VALUE) return out;
        if (out.size() >= OneAheadPlanner.MAX_REFS) out.remove(out.size() - 1);
        out.add(0, first);
        return out;
    }

    private static boolean sameGroup(String group, String targetGroup) {
        return group != null && group.length() > 0 && targetGroup != null
                && group.equalsIgnoreCase(targetGroup);
    }

    /** SP-81: true when a row with this file name is of the target's release group: the test {@link #pickReference} prefers by. */
    public static boolean sameFamily(String fileName, String targetGroup) {
        return sameGroup(releaseGroup(fileName), targetGroup);
    }

    /** Release group shown by a file name ("...x264-GROUP.mkv", "[GROUP] Show - 02.mkv"), "" when none. */
    public static String releaseGroup(String name) {
        if (name == null) return "";
        String n = name.trim();
        String lower = n.toLowerCase(Locale.ROOT);
        for (String ext : new String[]{".mkv", ".mp4", ".m4v", ".avi", ".ts", ".webm"})
            if (lower.endsWith(ext)) { n = n.substring(0, n.length() - ext.length()); break; }
        if (n.startsWith("[") && n.indexOf(']') > 1) {
            String g = n.substring(1, n.indexOf(']')).trim();
            if (isGroupToken(g)) return g;
            // A spaced bracket on an episode-specific name is that episode's release
            // group ("[Lv.99 Villain] Beelzebub - 05"): a numberless name's bracket is
            // the pack's own label, matched exactly by the same-pack path instead.
            // A media descriptor is never a group, spaced or not.
            if (g.indexOf(' ') >= 0 && OneAheadSmallRef.hasEpisodeToken(n) && isSpacedGroup(g)) return g;
        }
        int dash = n.lastIndexOf('-');
        if (dash > 0 && dash < n.length() - 1) {
            String tail = n.substring(dash + 1).trim();
            int bracket = tail.indexOf('[');
            if (bracket > 0) tail = tail.substring(0, bracket).trim(); // "GROUP[rarbg]"
            String head = n.substring(0, dash);
            // A dash tail with a dot is a codec string ("WEB-DL.x264"), not a group.
            if (tail.indexOf('.') < 0 && isGroupToken(tail) && !isSourceToken(tail)
                    && (head.indexOf('.') >= 0 || head.indexOf(' ') >= 0)) return tail;
        }
        if (n.endsWith("]") && n.lastIndexOf('[') > 0) {
            String g = n.substring(n.lastIndexOf('[') + 1, n.length() - 1).trim();
            // A hex tag is a CRC32, not a group: it differs per episode. A media
            // descriptor ([FLAC], [1080p], [BDRemux 1080p]) is a tag, not a group.
            if (isGroupToken(g) && !isCrcTag(g) && !isSourceToken(g) && !isMediaTag(g)) return g;
            if (g.indexOf(' ') >= 0 && OneAheadSmallRef.hasEpisodeToken(n) && isSpacedGroup(g)
                    && !isCrcTag(g) && !isSourceToken(g)) return g;
        }
        return "";
    }

    /** Hyphenated source/codec tails ("WEB-DL", "Blu-Ray", "E-AC3") are not release groups. */
    private static boolean isSourceToken(String tail) {
        String u = tail.toUpperCase(Locale.ROOT);
        return u.equals("DL") || u.equals("RAY") || u.equals("AC3") || u.equals("DTS")
                || u.equals("AAC") || u.equals("MP3") || u.equals("FLAC") || u.equals("TRUEHD") || u.equals("ATMOS")
                || u.equals("HDR") || u.equals("DV") || u.equals("HD") || u.equals("SD") || u.equals("UHD");
    }

    private static boolean isCrcTag(String g) {
        if (g.length() < 6) return false;
        boolean digit = false;
        for (int i = 0; i < g.length(); i++) {
            char c = g.charAt(i);
            if (c >= '0' && c <= '9') digit = true;
            else if (!((c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) return false;
        }
        return digit;
    }

    private static boolean isGroupToken(String g) {
        if (g == null || g.length() < 2 || g.indexOf(' ') >= 0) return false;
        boolean letter = false;
        for (int i = 0; i < g.length(); i++) {
            char c = g.charAt(i);
            if (Character.isLetter(c)) letter = true;
            else if (!Character.isDigit(c) && c != '.' && c != '_' && c != '-') return false;
        }
        return letter; // a pure number is a year or episode, never a group
    }

    /** Words that mark a bracket as a media descriptor, never a release group. */
    private static final java.util.Set<String> MEDIA_WORDS = new java.util.HashSet<>(java.util.Arrays.asList(
            "480p", "576p", "720p", "1080p", "2160p", "4320p", "480i", "576i", "720i", "1080i",
            "4k", "8k", "uhd", "fhd", "qhd", "hd", "sd",
            "webdl", "webrip", "web", "dl", "bluray", "bdremux", "bdmux", "brrip", "bdrip",
            "dvdrip", "dvd", "hdtv", "pdtv", "remux", "bd", "ray",
            "x264", "x265", "h264", "h265", "hevc", "avc", "av1", "vp9", "divx", "xvid",
            "flac", "aac", "ac3", "eac3", "dts", "truehd", "atmos", "opus", "mp3", "alac", "ddp", "dd",
            "mkv", "mp4", "m4v", "avi",
            "10bit", "8bit", "16bit", "24bit", "hi10p", "hdr", "hdr10", "dv", "multi", "dual",
            "dub", "sub", "subs"));

    private static final java.util.regex.Pattern CHANNEL_RUN = java.util.regex.Pattern.compile("[0-9][.][0-9]");

    /**
     * True when a bracket token is a media descriptor, never a release group: any word
     * names a resolution, source, codec, container or audio tag, or a digit-dot-digit
     * run names an audio layout (5.1) or bit depth. Pure, case-insensitive.
     */
    private static boolean isMediaTag(String g) {
        if (g == null) return false;
        String n = g.toLowerCase(Locale.ROOT);
        if (CHANNEL_RUN.matcher(n).find()) return true;
        for (String w : n.split("[^a-z0-9]+")) {
            if (!w.isEmpty() && MEDIA_WORDS.contains(w)) return true;
        }
        return false;
    }

    /**
     * A spaced bracket token that may name a release group ("Lv.99 Villain"): like
     * {@link #isGroupToken} but allowing internal spaces, and never a media
     * descriptor (see {@link #isMediaTag}).
     */
    private static boolean isSpacedGroup(String g) {
        if (g == null || g.length() < 2 || g.indexOf(' ') < 0) return false;
        boolean letter = false;
        for (int i = 0; i < g.length(); i++) {
            char c = g.charAt(i);
            if (c == ' ') continue;
            if (Character.isLetter(c)) letter = true;
            else if (!Character.isDigit(c) && c != '.' && c != '_' && c != '-') return false;
        }
        return letter && !isMediaTag(g);
    }

    // ---- file identity ---------------------------------------------------------

    /** FNV-1a 64 over the first bytes of a file; never 0 (0 means "unknown" to the planner). */
    public static long headHash(byte[] b, int off, int len) {
        long h = 0xcbf29ce484222325L;
        if (b != null) {
            int end = (int) Math.min((long) b.length, (long) off + Math.max(0, len));
            for (int i = Math.max(0, off); i < end; i++) { h ^= b[i] & 0xFF; h *= 0x100000001b3L; }
        }
        return h == 0 ? 1 : h;
    }

    public static OneAheadPlanner.Container containerOf(String fileName) {
        if (fileName == null) return OneAheadPlanner.Container.UNKNOWN;
        String n = fileName.toLowerCase(Locale.ROOT);
        if (n.endsWith(".mkv")) return OneAheadPlanner.Container.MKV;
        if (n.endsWith(".mp4") || n.endsWith(".m4v")) return OneAheadPlanner.Container.MP4;
        return OneAheadPlanner.Container.UNKNOWN;
    }

    /** Exception class name only: messages can carry a link or token, so they are dropped. */
    public static String safeReason(Throwable t) {
        return t == null ? "none" : t.getClass().getSimpleName();
    }
}
