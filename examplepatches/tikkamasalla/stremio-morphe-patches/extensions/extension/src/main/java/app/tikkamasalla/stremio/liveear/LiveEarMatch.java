package app.tikkamasalla.stremio.liveear;

import app.tikkamasalla.stremio.oneahead.DbAudioVerify;
import app.tikkamasalla.stremio.oneahead.EpisodeFeatures;
import app.tikkamasalla.stremio.oneahead.FeatureCache;
import app.tikkamasalla.stremio.oneahead.ListenerSource;
import app.tikkamasalla.stremio.oneahead.OneAheadResult;
import app.tikkamasalla.stremio.oneahead.OneAheadStores;
import app.tikkamasalla.stremio.oneahead.Track;
import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import java.io.File;
import java.util.List;

/**
 * Listen-while-playing glue (the match is deposited for the merge): season-template builds where windows
 * are saved, and a live intro check on the existing LiveEar worker thread.
 *
 * <p>Both entry points are fail-soft and never throw into the caller. The live check runs
 * at most every {@link #CHECK_MS} (slower than the 2 s cap), only while the playhead is
 * inside the intro position window, and stops for the episode after the first reported
 * lock. It matches only actually-heard audio: when the playhead is past the heard end
 * (e.g. a resume at 40 % whose windows hold stale coverage), the check is skipped, so a
 * resume stays silent. The match itself changes nothing: it is deposited (DbAudioVerify.noteTemplate,
 * noteListener) and the merge in the bridge decides, under the trust rules of oneahead.ListenerSource,
 * whether it becomes a mark, a skip or nothing.
 */
public final class LiveEarMatch {
    private static final String TAG = "OneAhead";
    /** Live checks run at most this often (the job's cap is one per 2 s). */
    static final long CHECK_MS = 2000;
    /** How far past the intro position window checks continue (late cold opens). */
    static final double POS_MARGIN = 30.0;
    /**
     * Per-poll heard slice seconds: matcher query (Config.querySec=8.0) plus margin.
     * 12 s covers the 8 s query with 4 s for lag search (minOverlap 6 s).
     */
    static final double SLICE_SEC = 12.0;
    /**
     * Slice-end step: queries are the last 8 s of each 12 s slice. Ends spaced 4 s
     * overlap queries by 4 s; any 10 s+ core still meets some query with >=6 s overlap
     * whatever the alignment (step 4 <= 10-6+8-6 = 6), while 0-40 s fits in 8 slices
     * so a single poll still locks where the old trailing-12 s slice locked.
     */
    static final double STEP_SEC = 4.0;
    /** At most this many slices per poll; the rest waits for the next 2 s check. */
    static final int MAX_SLICES = 8;
    /** File-clock end of heard audio already offered to match (cursor). */
    static double scannedTo;
    static long scannedSegment = -1;
    static String scannedTplFp = "";
    static double creditsScannedTo, creditsCandStart = Double.NaN;
    static long creditsScannedSegment = -1;
    static String creditsScannedTplFp = "";
    /** Count of LiveEarMatcher.match calls (test seam for the normal-case parity check). */
    static int matchCallsForTest;
    /** Test seams: cursor position, per-poll call count, and isolation resets. */
    static double scannedToForTest() { return scannedTo; }
    static int matchCallsForTest() { return matchCallsForTest; }
    static void resetMatchCallsForTest() { matchCallsForTest = 0; }
    static void resetCursorForTest() {
        scannedTo = 0; scannedSegment = -1; scannedTplFp = ""; matchCallsForTest = 0;
        lockedCreditsThisTarget = false; creditsScannedTo = 0; creditsScannedSegment = -1; creditsScannedTplFp = ""; creditsCandStart = Double.NaN;
    }

    private LiveEarMatch() {
    }

    // ---- template build (runs where windows are saved, worker thread) ----

    /**
     * After a window save, try to build that season's template from this episode plus one
     * already-stored same-season episode. Intro on a head save, credits on a tail save.
     * Never throws.
     */
    public static void maybeBuildTemplates(File dir, String currentKey, String videoId,
                                           EpisodeFeatures cur, boolean head) {
        maybeBuildTemplates(dir, currentKey, videoId, cur, head,
                java.util.Collections.<double[]>emptyList());
    }

    /**
     * Gap-aware build: {@code curGaps} lists the current episode's unheard head spans
     * (file clock; empty = full coverage). Other episodes' gaps come from their
     * liveinfo sidecars. A candidate built over a gap may confirm or extend the
     * stored template, never shorten it; the longer verified core is kept.
     */
    public static void maybeBuildTemplates(File dir, String currentKey, String videoId,
                                           EpisodeFeatures cur, boolean head,
                                           java.util.List<double[]> curGaps) {
        maybeBuildTemplates(dir, currentKey, videoId, "", cur, head, curGaps);
    }

    /** As above, with the stream (item link) the verdicts of this save belong to. */
    public static void maybeBuildTemplates(File dir, String currentKey, String videoId, String stream,
                                           EpisodeFeatures cur, boolean head,
                                           java.util.List<double[]> curGaps) {
        maybeBuildTemplates(dir, currentKey, videoId, stream, cur, head, curGaps, new java.util.HashSet<String>());
    }

    /**
     * CR-2: as above; {@code compared} holds the episodes a credits build already compared in vain, kept over its retries.
     * Returns "" when a template was stored (or reused), else the reason of the "template none" line ("aborted" = try again).
     */
    static String maybeBuildTemplates(File dir, String currentKey, String videoId, String stream,
                                    EpisodeFeatures cur, boolean head,
                                    java.util.List<double[]> curGaps, java.util.Set<String> compared) {
        int stored = 0, usable = 0;
        String type = head ? "intro" : "credits";
        try {
            if (dir == null || cur == null || videoId == null || videoId.isEmpty()) return "no-input";
            LiveEarStore.ensureCurrent(dir);
            String prefix = seasonPrefix(videoId);
            if (prefix.isEmpty()) {
                return noTemplate(videoId, type, "no-season-id", 0, 0);
            }
            File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc") && n.startsWith(prefix)
                    && n.indexOf("live-") < 0);
            if (fs == null || fs.length == 0) {
                return noTemplate(videoId, type, "no-stored-episode", 0, 0);
            }
            java.util.Arrays.sort(fs, (a, b) -> a.getName().compareTo(b.getName()));
            for (File f : fs) if (!f.getName().equals(currentKey + ".oafc")) stored++; // all of them, whatever the cap reads
            OneAheadStores.FeatureStore store = new OneAheadStores.FeatureStore(dir);
            // Season context for the short-core premiere gate (up to 5 stored episodes).
            verifyStoredDbRanges(store, currentKey, videoId, stream, cur, curGaps, head);
            java.util.List<EpisodeFeatures> season = new java.util.ArrayList<>();
            season.add(cur);
            java.util.List<EpisodeFeatures> others = new java.util.ArrayList<>();
            java.util.Map<String, String> idToKey = new java.util.HashMap<String, String>();
            idToKey.put(cur.id, currentKey);
            int sameEp = 0, otherLang = 0, noWindow = 0, unreadable = 0, unheard = 0;
            java.util.Set<String> noSidecar = new java.util.HashSet<String>();
            for (File f : fs) {
                String k = f.getName().substring(0, f.getName().length() - 5);
                if (k.equals(currentKey)) continue;
                if (season.size() >= 5) break; // season holds the playing episode and every usable stored one
                EpisodeFeatures other;
                try {
                    other = store.load(k);
                    if (other == null) {
                        other = loadForBuild(dir, k);
                        // a window with no sidecar says nothing about what was heard: all of it is unheard
                        if (other != null && other.id != null && !new File(dir, k + ".liveinfo").isFile()) {
                            noSidecar.add(other.id);
                        }
                    }
                } catch (RuntimeException bad) {
                    unreadable++;
                    continue;
                }
                if (other == null) {
                    unreadable++;
                    continue;
                }
                // same audio language only: a Russian window and an English one of the same
                // season share no waveform, and a mismatched pair would only produce noise
                if (!sameLanguage(cur, other)) {
                    otherLang++;
                    continue;
                }
                if (other.id != null && idToKey.containsKey(other.id)) { // the playing episode or one loaded already
                    sameEp++;
                    continue;
                }
                Track win = head ? other.head : other.tail;
                if (win == null) {
                    noWindow++;
                    continue;
                }
                // a window nothing of which was heard is no evidence and must not take a slot of the cap
                if ((other.id != null && noSidecar.contains(other.id))
                        || entirelyUnheard(readLiveGapsFile(dir, k, head, other), win)) {
                    unheard++;
                    continue;
                }
                usable++;
                others.add(other);
                season.add(other);
                if (other.id != null) idToKey.put(other.id, k);
            }
            if (usable == 0) {
                return noTemplate(videoId, type, stored == 0 ? "no-other-episode"
                        : "no-usable-episode(sameEpisode=" + sameEp + ",otherLanguage=" + otherLang
                        + ",noWindow=" + noWindow + ",unreadable=" + unreadable + ",unheard=" + unheard + ")", stored, usable);
            }
            String seasonId = LiveEarTemplate.seasonOf(videoId);
            LiveEarTemplate.beginBuild(); try { if (head) {
                // Detector hit and pairwise best compete; longest gated wins (lenPrefer:
                // a 59 s title outranks a 12 s distributor logo sharing the premiere).
                // No fallback to shorter when the longest fails gates.
                java.util.Map<String, java.util.List<double[]>> gaps = gapsById(dir, season, idToKey, curGaps, head);
                markUnheard(gaps, season, noSidecar, head);
                String cacheKey = LiveEarTemplate.buildCacheKey(seasonId, LiveEarTemplate.TYPE_INTRO, cur.id, season, gaps);
                LiveEarTemplate.Template reused = LiveEarTemplate.findReusableTemplate(
                        dir, seasonId, LiveEarTemplate.TYPE_INTRO, cacheKey, cur, LiveEarTemplate.gapsFor(gaps, cur));
                if (reused != null) {
                    LiveEarTemplate.recordCacheReuse(dir, reused, cacheKey);
                    logTemplate(reused, reused.slot, "", 0, 0L);
                    return "";
                }
                // the premiere is the witness whatever gaps its head has; the gates test them against the core
                EpisodeFeatures prem = premiereOf(season);
                LiveEarTemplate.Template det = LiveEarTemplate.buildFromDetector(cur, season, prem, gaps);
                String whyDet = LiveEarTemplate.lastWhy;
                LiveEarTemplate.Template best = (det == null && !LiveEarTemplate.aborted)
                        ? LiveEarTemplate.bestPairwise(season, prem, gaps) : null;
                String whyBest = det == null ? LiveEarTemplate.lastWhy : "";
                EpisodeFeatures[] pair = det == null ? LiveEarTemplate.lastBestPair : null;
                LiveEarTemplate.Template tpl = det != null ? det : best;
                if (tpl != null || !LiveEarTemplate.aborted) LiveEarTemplate.clearProgress();
                LiveEarTemplate.lastWhy = "";
                tpl = LiveEarTemplate.suppressLogo(tpl, season);
                if (tpl == null) {
                    String why = LiveEarTemplate.lastWhy;
                    return noTemplate(videoId, type, why.isEmpty() ? "pair:" + whyBest + "|detector:" + whyDet : why,
                            stored, usable);
                }
                java.util.List<EpisodeFeatures> built = new java.util.ArrayList<EpisodeFeatures>();
                if (tpl == best && pair != null) {
                    built.add(pair[0]);
                    built.add(pair[1]);
                } else {
                    built.add(cur);
                    built.addAll(LiveEarTemplate.detectorRefs(cur, season));
                }
                int slot = LiveEarTemplate.store(dir, tpl, unionGaps(gaps, built));
                if (slot < 0) {
                    return noTemplate(videoId, type, "store-failed", stored, usable);
                }
                if (slot >= 0) {
                    if (tpl.lookaheadRefs == 0) LiveEarStore.writeTemplateCacheKey(dir, tpl.season, tpl.type, slot, cacheKey);
                    logTemplate(tpl, slot, "", 0, LiveEarTemplate.lastBuildMs);
                }
                return "";
            }
            java.util.Map<String, java.util.List<double[]>> credGaps = gapsById(dir, season, idToKey, curGaps, false);
            markUnheard(credGaps, season, noSidecar, false);
            String credCacheKey = LiveEarTemplate.buildCacheKey(seasonId, LiveEarTemplate.TYPE_CREDITS, cur.id, season, credGaps);
            LiveEarTemplate.Template reusedCred = LiveEarTemplate.findReusableTemplate(
                    dir, seasonId, LiveEarTemplate.TYPE_CREDITS, credCacheKey, cur, LiveEarTemplate.gapsFor(credGaps, cur));
            if (reusedCred != null) {
                LiveEarTemplate.recordCacheReuse(dir, reusedCred, credCacheKey);
                logTemplate(reusedCred, reusedCred.slot, "", 0, 0L);
                return "";
            }
            String whyCredits = "";
            for (EpisodeFeatures other : others) {
                if (other.id != null && compared.contains(idToKey.get(other.id))) continue;
                // Yield between credit builds; abort unwinds with no store.
                if (LiveEarTemplate.shouldAbort()) {
                    whyCredits = "aborted";
                    break;
                }
                java.util.Map<String, java.util.List<double[]>> gaps = gapsById(dir, season, idToKey, curGaps, false);
                markUnheard(gaps, season, noSidecar, false);
                LiveEarTemplate.Template tpl = LiveEarTemplate.buildCredits(cur, other,
                        LiveEarTemplate.gapsFor(gaps, cur), LiveEarTemplate.gapsFor(gaps, other));
                if (tpl == null) { // CR-2: a pair is compared in one piece, so a template returned here is whole and is stored
                    whyCredits = LiveEarTemplate.lastWhy;
                    if (other.id != null) compared.add(idToKey.get(other.id));
                    continue;
                }
                int slot = LiveEarTemplate.store(dir, tpl, unionGaps(gaps, java.util.Arrays.asList(cur, other)));
                if (slot < 0) {
                    whyCredits = "store-failed";
                    noTemplate(videoId, type, whyCredits, stored, usable);
                    continue;
                }
                if (tpl.lookaheadRefs == 0) LiveEarStore.writeTemplateCacheKey(dir, tpl.season, tpl.type, slot, credCacheKey);
                logTemplate(tpl, slot, "");
                return ""; // one build per save; the next save tries the next pair
            }
            return noTemplate(videoId, type, whyCredits.isEmpty() ? "no-pair" : whyCredits, stored, usable); } finally { LiveEarTemplate.endBuild(); }
        } catch (Throwable bad) {
            // fail-soft: templates are best-effort, never break window saves
            return noTemplate(videoId, type, "error=" + bad.getClass().getSimpleName(), stored, usable);
        }
    }

    /** Test seam: the last "live-ear template" line written, null when none. */
    static volatile String lastTemplateLine;
    /** Source tag of a template built only from the detector job's stored features (log line "source=detector"). */
    static final String SOURCE_DETECTOR = "detector";
    /** Source tag of a template seeded from the lookahead's head-pass neighbours ("source=lookahead-heads refs=2"). */
    static final String SOURCE_LOOKAHEAD_HEADS = "lookahead-heads";
    /**
     * Support cap of a lookahead-heads template: two neighbours alone can agree on a recurring
     * story cue that is not the title (bench, 90 real episodes: the 2-neighbour build cuts
     * 67.4 s of story over mandalorian e03-e06 where the 5-episode build abstains; wrong 4 vs
     * 0), so such a template is button-only: support 1 cannot
     * skip on its own (ListenerSource needs another source's intro agreeing on the range). The
     * normal 3-episode template replaces it, uncapped, when it exists.
     */
    static final int LOOKAHEAD_SUPPORT_CAP = 1;

    /** The log line of a stored template; {@code source} is empty for the listener's own builds. */
    static String templateLine(LiveEarTemplate.Template tpl, int slot, String source) {
        return templateLine(tpl, slot, source, 0, -1L);
    }

    /** As above; for the lookahead-heads source the neighbour count travels as " refs=N". */
    static String templateLine(LiveEarTemplate.Template tpl, int slot, String source, int refs) {
        return templateLine(tpl, slot, source, refs, -1L);
    }

    /** As above, with cumulative build time in ms when {@code buildMs >= 0}. */
    static String templateLine(LiveEarTemplate.Template tpl, int slot, String source, int refs, long buildMs) {
        return "live-ear template type=" + tpl.type + " season=" + tpl.season
                + " core=[" + fmt(tpl.start()) + "," + fmt(tpl.end()) + ") slot=" + slot
                + " support=" + tpl.support + (source == null || source.isEmpty() ? "" : " source=" + source)
                + (refs > 0 ? " refs=" + refs : "")
                + (buildMs >= 0 ? " ms=" + buildMs : "");
    }

    private static void logTemplate(LiveEarTemplate.Template tpl, int slot, String source) {
        logTemplate(tpl, slot, source, 0, -1L);
    }

    private static void logTemplate(LiveEarTemplate.Template tpl, int slot, String source, int refs, long buildMs) {
        String line = templateLine(tpl, slot, source, refs, buildMs);
        lastTemplateLine = line;
        try {
            android.util.Log.i(TAG, line);
        } catch (RuntimeException ignored) { /* logging must never lose a stored template */ }
    }

    // ---- seed from the detector job's stored features (worker thread, once per season state) ----

    /** Season episodes the detector job stored: plain .oafc of the season, no live-* template, no listener sidecar. */
    static File[] detectorEpisodes(File dir, String videoId) {
        try {
            String prefix = seasonPrefix(videoId);
            if (dir == null || prefix.isEmpty() || !dir.isDirectory()) return new File[0];
            File[] fs = dir.listFiles((d, n) -> n.endsWith(".oafc") && n.startsWith(prefix)
                    && n.indexOf("live-") < 0
                    && !new File(d, n.substring(0, n.length() - 5) + ".liveinfo").isFile());
            if (fs == null) return new File[0];
            java.util.Arrays.sort(fs, (a, b) -> a.getName().compareTo(b.getName()));
            return fs;
        } catch (RuntimeException bad) {
            return new File[0];
        }
    }

    /**
     * Builds the season's intro template from the detector job's stored features alone (no listener window,
     * so no gaps): the newest stored episode is the target and the first four others its references, through
     * the same buildFromDetector as a listener save (premiere witness, short-core gates, unwitnessed support
     * cap, logo suppression). Needs three distinct episodes of one language. {@code lang} is the playing
     * language (empty = the newest stored one's). Logs "live-ear template ... source=detector".
     * Returns the slot or -1. Never throws.
     */
    static int seedFromDetector(File dir, String videoId, String lang) {
        int stored = 0, usable = 0;
        try {
            if (dir == null || videoId == null || videoId.isEmpty()) return -1;
            LiveEarStore.ensureCurrent(dir);
            File[] fs = detectorEpisodes(dir, videoId);
            stored = fs.length;
            OneAheadStores.FeatureStore store = new OneAheadStores.FeatureStore(dir);
            // The newest stored episode is the target; its references are the first four of the others in file-name
            // order, as in maybeBuildTemplates (so a stored premiere is always among them and keeps witnessing).
            java.util.List<EpisodeFeatures> eps = new java.util.ArrayList<>();
            java.util.Set<String> ids = new java.util.HashSet<>();
            for (int i = fs.length - 1; i >= 0 && eps.isEmpty(); i--) {
                EpisodeFeatures e = seedCandidate(store, fs[i], lang, null, ids);
                if (e != null) eps.add(e);
            }
            for (int i = 0; i < fs.length - 1 && !eps.isEmpty() && eps.size() < 5; i++) {
                EpisodeFeatures e = seedCandidate(store, fs[i], lang, eps.get(0), ids);
                if (e != null) eps.add(e);
            }
            usable = eps.size();
            if (usable < 3) {
                noTemplate(videoId, "intro", "seed:detector-episodes<3", stored, usable);
                return -1;
            }
            String seedSeason = LiveEarTemplate.seasonOf(videoId);
            String seedKey = LiveEarTemplate.buildCacheKey(seedSeason, LiveEarTemplate.TYPE_INTRO, eps.get(0).id, eps, null);
            LiveEarTemplate.Template reusedSeed = LiveEarTemplate.findReusableTemplate(
                    dir, seedSeason, LiveEarTemplate.TYPE_INTRO, seedKey, eps.get(0), null);
            if (reusedSeed != null) {
                LiveEarTemplate.recordCacheReuse(dir, reusedSeed, seedKey);
                logTemplate(reusedSeed, reusedSeed.slot, SOURCE_DETECTOR, 0, 0L);
                return reusedSeed.slot;
            }
            EpisodeFeatures prem = premiereOf(eps);
            LiveEarTemplate.Template tpl = LiveEarTemplate.buildFromDetector(eps.get(0), eps, prem, null);
            String why = LiveEarTemplate.lastWhy;
            if (tpl == null && LiveEarTemplate.aborted) {
                noTemplate(videoId, "intro", "seed:aborted", stored, usable);
                return -1;
            }
            if (tpl == null) { // as the listener's own builds: the detector found nothing, so the best pair may
                tpl = LiveEarTemplate.bestPairwise(eps, prem, null);
                if (tpl == null) {
                    if (LiveEarTemplate.aborted) {
                        noTemplate(videoId, "intro", "seed:" + why + "|pair:aborted", stored, usable);
                        return -1;
                    }
                    why = why + "|pair:" + LiveEarTemplate.lastWhy;
                }
            }
            LiveEarTemplate.clearProgress();
            LiveEarTemplate.lastWhy = "";
            tpl = LiveEarTemplate.suppressLogo(tpl, eps);
            if (tpl == null) {
                String w = LiveEarTemplate.lastWhy.isEmpty() ? why : LiveEarTemplate.lastWhy;
                noTemplate(videoId, "intro", "seed:" + (w.isEmpty() ? "no-template" : w), stored, usable);
                return -1;
            }
            int slot = LiveEarTemplate.store(dir, tpl);
            if (slot < 0) {
                noTemplate(videoId, "intro", "seed:store-failed", stored, usable);
                return -1;
            }
            if (tpl.lookaheadRefs == 0) LiveEarStore.writeTemplateCacheKey(dir, tpl.season, tpl.type, slot, seedKey);
            logTemplate(tpl, slot, SOURCE_DETECTOR, 0, LiveEarTemplate.lastBuildMs);
            return slot;
        } catch (Throwable bad) {
            noTemplate(videoId, "intro", "seed:error=" + bad.getClass().getSimpleName(), stored, usable);
            return -1;
        }
    }

    /**
     * Fresh-show hand-over: build the season's intro template from the lookahead's head-pass
     * neighbour episodes alone — the stored detector features of at least two episodes OTHER
     * than the playing one, of the playing track's normalised language, through the same gated
     * pairwise build (mirror agreement within AGREE_SEC, short-core gates, premiere witness,
     * unwitnessed support cap, logo suppression). Runs only when the normal seed found nothing:
     * on a fresh show the playing episode's own features are the listener's partial window (a
     * .liveinfo sidecar, never detector material), so the neighbours the lookahead just read
     * are all that exists, and the 3-episode seed would refuse for the whole episode. The
     * features reach this process through the existing feature files (the worker caches each
     * head+tail pair as it merges, minutes into the episode); the poll notices them on its
     * next 2 s check because loadAllCached watches the directory stamp. Logs
     * "live-ear template ... source=lookahead-heads refs=2". Returns the slot or -1. Never throws.
     */
    static int seedFromLookaheadHeads(File dir, String videoId, String lang) {
        int stored = 0, usable = 0;
        try {
            if (dir == null || videoId == null || videoId.isEmpty()) return -1;
            LiveEarStore.ensureCurrent(dir);
            // A template of any other provenance already serves this season: never touch it.
            for (LiveEarTemplate.Template h : LiveEarTemplate.loadAll(dir,
                    LiveEarTemplate.seasonOf(videoId), LiveEarTemplate.TYPE_INTRO)) {
                if (h.lookaheadRefs <= 0) return -1;
            }
            File[] fs = detectorEpisodes(dir, videoId);
            stored = fs.length;
            OneAheadStores.FeatureStore store = new OneAheadStores.FeatureStore(dir);
            java.util.List<EpisodeFeatures> eps = new java.util.ArrayList<>();
            java.util.Set<String> ids = new java.util.HashSet<>();
            ids.add(videoId); // the playing episode never seeds its own template
            for (int i = 0; i < fs.length && eps.size() < 5; i++) {
                EpisodeFeatures e = seedCandidate(store, fs[i], lang, eps.isEmpty() ? null : eps.get(0), ids);
                if (e != null) eps.add(e);
            }
            usable = eps.size();
            if (usable < 2) return -1; // the normal seed already logged its <3 line for this state
            EpisodeFeatures prem = premiereOf(eps);
            LiveEarTemplate.Template tpl = LiveEarTemplate.bestPairwise(eps, prem, null);
            String why = LiveEarTemplate.lastWhy;
            EpisodeFeatures[] pair = LiveEarTemplate.lastBestPair;
            if (tpl != null || !LiveEarTemplate.aborted) LiveEarTemplate.clearProgress();
            LiveEarTemplate.lastWhy = "";
            tpl = LiveEarTemplate.suppressLogo(tpl, eps);
            if (tpl == null) {
                String w = LiveEarTemplate.lastWhy.isEmpty() ? why : LiveEarTemplate.lastWhy;
                noTemplate(videoId, "intro", "seed:lookahead-heads:" + (w.isEmpty() ? "no-template" : w),
                        stored, usable);
                return -1;
            }
            int refs = pair != null ? 2 : usable;
            tpl = tpl.withLookaheadHeads(refs).withSupportCap(LOOKAHEAD_SUPPORT_CAP);
            int slot = LiveEarTemplate.store(dir, tpl);
            if (slot < 0) {
                noTemplate(videoId, "intro", "seed:lookahead-heads:store-failed", stored, usable);
                return -1;
            }
            logTemplate(tpl, slot, SOURCE_LOOKAHEAD_HEADS, refs, LiveEarTemplate.lastBuildMs);
            return slot;
        } catch (Throwable bad) {
            noTemplate(videoId, "intro", "seed:lookahead-heads:error=" + bad.getClass().getSimpleName(),
                    stored, usable);
            return -1;
        }
    }

    /**
     * SP-201: builds and stores the season's intro template directly from the playing job's in-memory
     * 240 s neighbour heads (at t ~ +15 s, before tails are read) without persisting incomplete tail==null
     * .oafc files to FeatureStore (which would cause OneAheadTrigger to skip N+1 stream queries).
     * With >= 3 same-season neighbour heads, stores a verified detector template (support >= 2, auto-skip);
     * with 2 neighbour heads when no template exists yet, stores a capped lookahead-heads template.
     * Never throws; returns the stored slot or -1.
     */
    public static int seedFromInMemoryHeads(File dir, String videoId, String lang, List<EpisodeFeatures> heads) {
        try {
            if (dir == null || videoId == null || videoId.isEmpty() || heads == null) return -1;
            LiveEarStore.ensureCurrent(dir);
            String season = LiveEarTemplate.seasonOf(videoId);
            if (season.isEmpty()) return -1;
            List<LiveEarTemplate.Template> existing = LiveEarTemplate.loadAll(dir, season, LiveEarTemplate.TYPE_INTRO);
            boolean hasAny = false;
            if (existing != null) {
                for (LiveEarTemplate.Template h : existing) {
                    if (h == null) continue;
                    hasAny = true;
                    if (h.lookaheadRefs <= 0) return -1;
                }
            }
            String want = TrackChooser.normalize(lang);
            java.util.List<EpisodeFeatures> nonPrem = new java.util.ArrayList<>();
            java.util.List<EpisodeFeatures> premList = new java.util.ArrayList<>();
            java.util.Set<String> ids = new java.util.HashSet<>();
            ids.add(videoId);
            EpisodeFeatures langRef = null;
            for (EpisodeFeatures e : heads) {
                if (e == null || e.head == null || e.id == null || !ids.add(e.id)) continue;
                if (!season.equals(LiveEarTemplate.seasonOf(e.id))) continue;
                String have = TrackChooser.normalize(e.language);
                if (!want.isEmpty() && !have.isEmpty() && !want.equals(have)) continue;
                if (langRef != null && !sameLanguage(langRef, e)) continue;
                if (langRef == null) langRef = e;
                if (LiveEarTemplate.isPremiere(e.id)) premList.add(e);
                else nonPrem.add(e);
            }
            java.util.List<EpisodeFeatures> eps = new java.util.ArrayList<>();
            for (EpisodeFeatures e : nonPrem) {
                if (eps.size() >= 4 && !premList.isEmpty()) break;
                if (eps.size() >= 5) break;
                eps.add(e);
            }
            for (EpisodeFeatures e : premList) {
                if (eps.size() >= 5) break;
                eps.add(e);
            }
            int usable = eps.size();
            if (usable >= 3) {
                EpisodeFeatures prem = premiereOf(eps);
                LiveEarTemplate.Template tpl = LiveEarTemplate.buildFromDetector(eps.get(0), eps, prem, null);
                if (tpl == null && !LiveEarTemplate.aborted) {
                    tpl = LiveEarTemplate.bestPairwise(eps, prem, null);
                }
                LiveEarTemplate.clearProgress();
                LiveEarTemplate.lastWhy = "";
                tpl = LiveEarTemplate.suppressLogo(tpl, eps);
                if (tpl == null) return -1;
                int slot = LiveEarTemplate.store(dir, tpl);
                if (slot < 0) return -1;
                logTemplate(tpl, slot, SOURCE_DETECTOR, 0, LiveEarTemplate.lastBuildMs);
                return slot;
            }
            if (usable == 2 && !hasAny) {
                EpisodeFeatures prem = premiereOf(eps);
                LiveEarTemplate.Template tpl = LiveEarTemplate.bestPairwise(eps, prem, null);
                EpisodeFeatures[] pair = LiveEarTemplate.lastBestPair;
                LiveEarTemplate.clearProgress();
                LiveEarTemplate.lastWhy = "";
                tpl = LiveEarTemplate.suppressLogo(tpl, eps);
                if (tpl == null) return -1;
                int refs = pair != null ? 2 : usable;
                tpl = tpl.withLookaheadHeads(refs).withSupportCap(LOOKAHEAD_SUPPORT_CAP);
                int slot = LiveEarTemplate.store(dir, tpl);
                if (slot < 0) return -1;
                logTemplate(tpl, slot, SOURCE_LOOKAHEAD_HEADS, refs, LiveEarTemplate.lastBuildMs);
                return slot;
            }
            return -1;
        } catch (Throwable bad) {
            return -1;
        }
    }

    /** True when every stored intro template of the season came from the lookahead hand-over. */
    static boolean allLookaheadHeads(List<LiveEarTemplate.Template> tpls) {
        if (tpls == null || tpls.isEmpty()) return false;
        for (LiveEarTemplate.Template t : tpls) if (t.lookaheadRefs <= 0) return false;
        return true;
    }

    /** One stored detector episode usable for a seed: readable, with a head, a new id, the playing language. */
    private static EpisodeFeatures seedCandidate(OneAheadStores.FeatureStore store, File f, String lang,
                                                 EpisodeFeatures target, java.util.Set<String> ids) {
        EpisodeFeatures e = store.load(f.getName().substring(0, f.getName().length() - 5));
        if (e == null || e.head == null || e.id == null || ids.contains(e.id)) return null;
        String want = TrackChooser.normalize(lang);
        String have = TrackChooser.normalize(e.language);
        if (!want.isEmpty() && !have.isEmpty() && !want.equals(have)) return null;
        if (target != null && !sameLanguage(target, e)) return null;
        ids.add(e.id);
        return e;
    }

    /** Most neighbour episodes read for one match deposit (the rule needs two; a few spare cost little). */
    static final int NEIGHBOUR_READ_CAP = 8;

    /**
     * Stored detector intros of the season's other episodes, for the neighbour-agreement rule in
     * ListenerSource: one {start, end} per distinct episode (its own file clock), from the result
     * the detector job stored for that exact file (the feature key's episode carries its identity).
     * Only plain detector results count (source {@link OneAheadResult#SOURCE}: borrowed, theme and
     * text ranges are themselves derived, never corroboration), only episodes of the playing
     * language, never the playing episode. Worker-thread IO at match time. Never throws.
     */
    static java.util.List<double[]> neighbourDetectorIntros(File featureDir, String videoId, String lang) {
        java.util.List<double[]> out = new java.util.ArrayList<double[]>();
        try {
            if (featureDir == null || videoId == null || videoId.isEmpty()) return out;
            File parent = featureDir.getParentFile();
            if (parent == null) return out;
            OneAheadStores.FeatureStore store = new OneAheadStores.FeatureStore(featureDir);
            OneAheadStores.ResultStore results = new OneAheadStores.ResultStore(new File(parent, "results"));
            java.util.Set<String> seen = new java.util.HashSet<String>();
            seen.add(videoId);
            String want = TrackChooser.normalize(lang);
            for (File f : detectorEpisodes(featureDir, videoId)) {
                if (out.size() >= NEIGHBOUR_READ_CAP) break;
                EpisodeFeatures e = store.load(f.getName().substring(0, f.getName().length() - 5));
                if (e == null || e.id == null || seen.contains(e.id)) continue;
                String have = TrackChooser.normalize(e.language);
                if (!want.isEmpty() && !have.isEmpty() && !want.equals(have)) continue;
                OneAheadResult r = results.load(e.id, e.fileSize, e.headHash);
                if (r == null) continue;
                for (OneAheadResult.Segment s : r.segments) {
                    if ("intro".equals(s.type) && OneAheadResult.SOURCE.equals(s.source) && s.end > s.start) {
                        // one span per distinct episode: another stored copy of it adds nothing
                        seen.add(e.id);
                        out.add(new double[]{s.start, s.end});
                        break;
                    }
                }
            }
        } catch (Throwable bad) {
            // fail-soft: no corroboration is a safe answer
        }
        return out;
    }

    private static String lastSeedKey = "";

    /**
     * The live check has no intro template for this season: seed one from the detector job's stored features,
     * once per season state (file stamps + language). A head-only upgrade to head+tail
     * (same file count, new mtime/length) or a language change retries. True when a template
     * was stored. Never throws.
     */
    static boolean trySeed(File dir, LiveEar.Target t) {
        try {
            try { LiveEarStore.ensureCurrent(dir); } catch (Throwable ignored) { /* fail-soft */ }
            File[] eps = detectorEpisodes(dir, t.videoId);
            StringBuilder sb = new StringBuilder();
            try {
                // (name:length) + lang: length is stable across FeatureStore.load LRU
                // touches (which rewrite mtime on every read), while still changing
                // when a head-less file is rewritten in place with valid heads
                // (different content length) at the same file count. mtime is
                // intentionally not used: load() touches it, so it would retry
                // every poll.
                sb.append(dir.getPath()).append("|").append(LiveEarTemplate.seasonOf(t.videoId)).append("|");
                for (File f : eps) {
                    sb.append(f.getName()).append(':').append(f.length()).append(';');
                }
                sb.append('|').append(TrackChooser.normalize(t.lang));
            } catch (Throwable bad) {
                sb.append(dir.getPath()).append("|").append(LiveEarTemplate.seasonOf(t.videoId)).append("|")
                        .append(eps.length);
            }
            String key = sb.toString();
            if (key.equals(lastSeedKey)) return false;
            lastSeedKey = key;
            // The normal multi-episode seed always wins; the lookahead hand-over only fills
            // the fresh-show gap it leaves (and its template is replaced by the normal one
            // on a later state, because the poll keeps seeding while only it exists).
            // An aborted build is not a failure: drop the key so the next poll retries.
            if (seedFromDetector(dir, t.videoId, t.lang) >= 0) return true;
            if (LiveEarTemplate.aborted) {
                lastSeedKey = "";
                return false;
            }
            boolean ok = seedFromLookaheadHeads(dir, t.videoId, t.lang) >= 0;
            if (!ok && LiveEarTemplate.aborted) lastSeedKey = "";
            return ok;
        } catch (Throwable bad) {
            return false;
        }
    }

    /** Test seam: forget which season states were already tried. */
    static void resetSeedForTest() {
        lastSeedKey = "";
        LiveEarTemplate.clearProgress();
    }

    /** Test seam: the last season-state key tried. */
    static String lastSeedKeyForTest() {
        return lastSeedKey;
    }

    // ---- the build that found nothing says why (one line per item and reason) ----

    private static final java.util.Set<String> noTemplateLogged = new java.util.HashSet<>();
    /** Test seam: the last line written by {@link #noTemplate}, null when none. */
    static volatile String lastNoTemplateLine;

    /** The log line of a rejected build; the reason has no whitespace so the line splits on spaces. */
    static String noTemplateLine(String type, String reason, int stored, int usable) {
        String r = reason == null || reason.trim().isEmpty() ? "unknown" : reason.trim().replaceAll("[ \t\r\n]+", "_");
        return "live-ear template none reason=" + ("credits".equals(type) ? "credits:" : "") + r
                + " stored=" + stored + " usable=" + usable;
    }

    /** Test seam: the last line actually logged by {@link #noTemplate}: the same with the item's video id. */
    static volatile String lastNoTemplateLogLine;

    /** As {@link #noTemplateLine(String, String, int, int)}, naming the item (video id) the build was for. */
    static String noTemplateLine(String videoId, String type, String reason, int stored, int usable) {
        return noTemplateLine(type, reason, stored, usable).replace("template none reason=",
                "template none vid=" + (videoId == null || videoId.isEmpty() ? "-" : videoId) + " reason=");
    }

    /**
     * Logs a rejected build once per item (video id), reason and counts (a later save with more stored
     * episodes is a new line), so a device run is never silent. Never throws.
     */
    static String noTemplate(String videoId, String type, String reason, int stored, int usable) {
        try {
            String line = noTemplateLine(type, reason, stored, usable);
            synchronized (noTemplateLogged) {
                if (noTemplateLogged.size() > 500) noTemplateLogged.clear();
                if (!noTemplateLogged.add(videoId + "|" + type + "|" + reason + "|" + stored + "|" + usable)) return reason;
            }
            lastNoTemplateLine = line;
            lastNoTemplateLogLine = noTemplateLine(videoId, type, reason, stored, usable);
            android.util.Log.i(TAG, lastNoTemplateLogLine);
        } catch (Throwable ignored) {
        }
        return reason;
    }

    /** Test seam: forget which rejections were logged. */
    static void resetNoTemplateLogForTest() {
        synchronized (noTemplateLogged) {
            noTemplateLogged.clear();
        }
        lastNoTemplateLine = null;
        lastNoTemplateLogLine = null;
    }

    /**
     * Feed (a): verify pending database ranges against the target episode's stored
     * detector windows when they exist. Log-only; one line per range. Never throws.
     */
    static void verifyStoredDbRanges(OneAheadStores.FeatureStore store, String currentKey,
                                     String videoId) {
        verifyStoredDbRanges(store, currentKey, videoId, null, null, true);
    }

    /**
     * Same, with the in-memory episode just saved as the fallback: a live-partial save
     * is "not cached" for {@code store.load}, so without it feed (a) never ran for the
     * windows LiveEar itself had just written. The fallback only judges ranges whose
     * edge windows lie inside the saved window ({@code head} selects which) and touch
     * no unheard gap: a gap is zero-filled in the track and would read as silence, i.e.
     * as a false edge dip. Returns the number of ranges judged. Never throws.
     */
    static int verifyStoredDbRanges(OneAheadStores.FeatureStore store, String currentKey,
                                    String videoId, EpisodeFeatures cur,
                                    java.util.List<double[]> curGaps, boolean head) {
        return verifyStoredDbRanges(store, currentKey, videoId, "", cur, curGaps, head);
    }

    static int verifyStoredDbRanges(OneAheadStores.FeatureStore store, String currentKey,
                                    String videoId, String stream, EpisodeFeatures cur,
                                    java.util.List<double[]> curGaps, boolean head) {
        int judged = 0;
        try {
            java.util.List<DbAudioVerify.Range> rs = DbAudioVerify.pendingFor(videoId, stream);
            if (rs.isEmpty()) return 0;
            EpisodeFeatures stored = null;
            try {
                stored = store.load(currentKey);
            } catch (RuntimeException bad) {
                stored = null;
            }
            boolean fromCur = false;
            if (stored == null && cur != null) {
                stored = cur;
                fromCur = true;
            }
            if (stored == null) return 0;
            double w = DbAudioVerify.EDGE_WIN_SEC;
            for (DbAudioVerify.Range r : rs) {
                try {
                    if (fromCur) {
                        boolean inWindow = head
                                ? (cur.head != null && r.end + w <= cur.head.end())
                                : (cur.tail != null && r.start - w >= cur.tail.offset);
                        if (!inWindow || LiveEarTemplate.gapOverlaps(curGaps, r.start - w, r.end + w)) continue;
                    }
                    DbAudioVerify.Result v = DbAudioVerify.verifyStored(stored, r.kind, r.start,
                            r.end, r.src);
                    android.util.Log.i(TAG, DbAudioVerify.logLine(r.kind, r.start, r.end, r.src,
                            v));
                    judged++;
                } catch (Throwable bad) {
                }
            }
        } catch (Throwable ignored) {
        }
        return judged;
    }

    static String seasonPrefix(String videoId) {
        String season = LiveEarTemplate.seasonOf(videoId);
        if (season.isEmpty()) return "";
        String k = OneAheadStores.key(season, 0, 0);
        return k.substring(0, k.length() - 3);
    }

    /**
     * Both languages known and different = false; an unknown language never excludes.
     * Compared after TrackChooser.normalize on both sides: the playing track's language
     * is normalised (kor) while stored episodes keep the raw container tag (ko), and a
     * raw comparison refused every stored episode of such a show.
     */
    static boolean sameLanguage(EpisodeFeatures a, EpisodeFeatures b) {
        try {
            String x = TrackChooser.normalize(a == null ? null : a.language);
            String y = TrackChooser.normalize(b == null ? null : b.language);
            if (x.isEmpty() || y.isEmpty()) return true;
            return x.equals(y);
        } catch (RuntimeException bad) {
            return true;
        }
    }

    static EpisodeFeatures premiereOf(java.util.List<EpisodeFeatures> season) {
        return premiereOf(season, null);
    }

    /**
     * The season premiere, strict form: one with ANY unheard gap in its head does not count. The template
     * build uses {@link #premiereOf(java.util.List)} instead; the gates test the premiere's gaps against the core.
     */
    static EpisodeFeatures premiereOf(java.util.List<EpisodeFeatures> season,
                                      java.util.Map<String, java.util.List<double[]>> gapsById) {
        if (season == null) return null;
        for (EpisodeFeatures e : season) {
            if (e != null && LiveEarTemplate.isPremiere(e.id)
                    && LiveEarTemplate.gapsFor(gapsById, e).isEmpty()) return e;
        }
        return null;
    }

    /**
     * A stored window read for a template build whatever its sidecar says: live-ear saves are
     * partial by design (FeatureStore.load hides them), and a viewer who jumped around leaves
     * nothing else. Their unheard spans come from the sidecar as gaps. Null when unreadable.
     */
    static EpisodeFeatures loadForBuild(File dir, String key) {
        try (java.io.InputStream in = new java.io.FileInputStream(new File(dir, key + ".oafc"))) {
            return FeatureCache.read(in);
        } catch (java.io.IOException | RuntimeException bad) {
            return null;
        }
    }

    // ---- live check (existing LiveEar worker thread, log-only) ----

    private static long lastCheckMs = 0;
    /** Test seam: reopen the 2 s poll gate. */
    static void lastCheckMsForTest(long v) { lastCheckMs = v; }
    private static LiveEar.Target lastTarget;
    static boolean lockedThisTarget;
    static boolean lockedCreditsThisTarget;
    // Pending database ranges to verify (log-only, deposited by the database layer via
    // DbAudioVerify.noteRanges; empty by default, so this path is a no-op otherwise).
    // Heard-path verdicts log once per target+range; transient waits stay silent.
    static final java.util.Set<String> heardLogged = new java.util.HashSet<>();
    private static String cachedPrepKey = "";
    private static LiveEarMatcher.Prepared cachedPrep;
    // Pending stage-2 end extension after a core lock (log-only): resolved on later
    // polls once heard covers the post, or ruled out. Never extends past heard.
    private static LiveEarMatcher.Prepared extPrep;
    private static double extStart, extEnd, extPlayhead;
    private static boolean extPending, extDone;

    /** Called from LiveEar's worker loop (inside its 2 s gate). Never throws. */
    public static void poll() {
        try {
            LiveEar.Target t = LiveEar.target;
            // The file-size/hash probe (t.key) never gates live matching: the poll
            // never reads t.key, and an identified target with a refused/slow probe
            // (t.key empty) must still seed and match. Gate on identity, but keep
            // the historical key gate as an OR so pre-identity unit tests that set
            // a key without identified still proceed (no existing test changes).
            if (t == null || t.windows == null || t.dur <= 0
                    || t.videoId.isEmpty()) return;
            if (t.key.isEmpty() && !t.identified) return;
            if (t != lastTarget) {
                if (lastTarget != null && lastTarget.videoId != null
                        && !lastTarget.videoId.equals(t.videoId)) {
                    DbAudioVerify.clearPending(lastTarget.videoId);
                    ListenerSource.clearNeighbours(lastTarget.videoId, null);
                } else if (lastTarget != null) {
                    // the same episode id again: a template or verdict of another stream must not carry over
                    // (a replay of the same stream keeps its own)
                    DbAudioVerify.clearStreams(t.videoId, t.url);
                    ListenerSource.clearNeighbours(t.videoId, t.url);
                }
                lastTarget = t;
                lockedThisTarget = false;
                lockedCreditsThisTarget = false;
                heardLogged.clear();
                cachedPrepKey = "";
                cachedPrep = null;
                extPrep = null;
                extPending = false;
                extDone = true;
                lastCheckMs = 0;
                scannedTo = 0;
                scannedSegment = t.segment;
                scannedTplFp = "";
                creditsScannedTo = 0; creditsScannedSegment = t.segment; creditsScannedTplFp = ""; creditsCandStart = Double.NaN;
            }
            if (t.segment != scannedSegment) {
                scannedTo = 0;
                scannedSegment = t.segment;
            }
            if (t.segment != creditsScannedSegment) { creditsScannedTo = 0; creditsScannedSegment = t.segment; creditsCandStart = Double.NaN; }
            boolean locked = lockedThisTarget;
            if (locked) followUpExtension();
            long nowMs = System.currentTimeMillis();
            if (nowMs - lastCheckMs < CHECK_MS) return;
            lastCheckMs = nowMs;
            double playhead = LiveEar.resolvePlayheadSec();
            if (playhead < 0) return;
            pollCredits(t, playhead);
            double heardEnd = t.windows.heardEndSec();
            if (heardEnd < 9) return;
            if (heardEnd < playhead + 2) return; // resume guard: match heard audio only
            // Log-only feed (b) runs before the lock and position-window returns: a locked
            // early match or a late playhead must not silence the database verification.
            verifyHeardDbRanges(t, heardEnd, playhead);
            if (locked) return;
            double posMax = Math.min(600.0, 0.25 * t.dur);
            if (playhead > posMax + POS_MARGIN || t.videoId.isEmpty()) return;
            File base;
            try {
                base = LiveEar.settings.filesDir();
            } catch (Throwable bad) {
                return;
            }
            if (base == null) return;
            File dir = new File(base, "oneahead/features");
            LiveEarStore.ensureCurrent(dir);
            String season = LiveEarTemplate.seasonOf(t.videoId);
            List<LiveEarTemplate.Template> tpls;
            try {
                tpls = LiveEarTemplate.loadAllCached(dir, season, LiveEarTemplate.TYPE_INTRO);
            } catch (Throwable bad) {
                return;
            }
            if (tpls == null || tpls.isEmpty() || allLookaheadHeads(tpls)) {
                // No template yet, or only the lookahead hand-over's: (re)seed on a new season
                // state, so the normal multi-episode template replaces the hand-over's mid-episode.
                if (trySeed(dir, t)) {
                    tpls = LiveEarTemplate.loadAllCached(dir, season, LiveEarTemplate.TYPE_INTRO);
                }
                if (tpls == null || tpls.isEmpty()) return;
            }
            String fp = tplFingerprint(tpls);
            if (!fp.equals(scannedTplFp)) {
                scannedTo = 0;
                scannedTplFp = fp;
            }
            if (scannedTo > heardEnd) scannedTo = 0;
            // Cursor walk: slices of SLICE_SEC from scannedTo to heardEnd, ends spaced
            // STEP_SEC (queries overlap 6 s = minOverlap). Each slice is offered with its
            // own end as "heard up to"; at most MAX_SLICES per poll, the rest next check.
            // 12 s is 48k samples (64k FFT) vs 600 s at 2.4M (4M FFT); spectra reused.
            LiveEarMatcher.Config cfg = new LiveEarMatcher.Config();
            double startBase = scannedTo <= 0 ? firstHeardStart(t.windows.headSpans()) : 0.0;
            double e = scannedTo <= 0 ? Math.min(startBase + SLICE_SEC, heardEnd) : Math.min(scannedTo + STEP_SEC, heardEnd);
            int slices = 0;
            while (e <= heardEnd + 1e-9 && slices < MAX_SLICES) {
                double s = Math.max(0.0, e - SLICE_SEC);
                Track headSlice;
                try {
                    headSlice = t.windows.buildHeadTailSlice(s, e);
                } catch (Throwable bad) {
                    return;
                }
                for (LiveEarTemplate.Template tpl : tpls) {
                LiveEarMatcher.Decision d;
                LiveEarMatcher.Prepared prep;
                try {
                    prep = prepared(dir, season, tpl);
                    matchCallsForTest++;
                    d = LiveEarMatcher.match(prep, headSlice, e, t.dur, playhead, cfg);
                } catch (Throwable bad) {
                    continue;
                }
                if (d == null) continue;
                // The initial core lock's offset: the edge extension below reuses the same query,
                // so the late path judges the lock (never a projected start).
                double lockToff = d.templateOff;
                // One full-prefix build after the lock when edges may extend (pre/post/suffix):
                // verifies the sides against actually-heard audio, never past heard.
                if (tpl.hasPre() || tpl.hasPost() || tpl.hasSuffix()) {
                    try {
                        Track full = t.windows.buildHeadPrefix(heardEnd);
                        LiveEarMatcher.Decision ext = LiveEarMatcher.matchExtended(prep, full, heardEnd,
                                t.dur, playhead, cfg);
                        if (ext != null) d = ext;
                    } catch (Throwable bad) {
                    }
                }
                android.util.Log.i(TAG, "live-ear match slice=[" + fmt(s) + "-" + fmt(e)
                        + ") heardEnd=" + fmt(heardEnd) + " behind=" + fmt(heardEnd - e));
                android.util.Log.i(TAG, "live-ear match intro=[" + fmt(d.start) + "," + fmt(d.end)
                        + ") conf=" + fmtConf(d.conf) + " lead=" + fmt(d.lead));
                // The detector's stored intros of the season's other episodes travel with every
                // match: their lengths corroborate a support-1 match and, via the stored TV-edit
                // length, cap an over-long end at skip-decision time (any support). The template
                // handed to the audio verify is capped to the stored length first, so an over-long
                // live end cannot demote the database range it should confirm.
                List<double[]> neigh = neighbourDetectorIntros(dir, t.videoId, t.lang);
                ListenerSource.noteNeighbours(t.videoId, t.url, neigh);
                double storedLen = ListenerSource.storedThemeLen(neigh);
                double tplEnd = (storedLen > 0 && Double.isFinite(storedLen))
                        ? Math.min(d.end, d.start + storedLen)
                        : d.end;
                DbAudioVerify.noteTemplate(t.videoId, t.url, d.start, tplEnd);
                // The same match, offered to the merge as a skip source (trust rules in ListenerSource):
                // the support of the template behind it travels with it.
                DbAudioVerify.noteListenerHeard(t.videoId, t.url, d.start, d.heardEnd, lockToff);
                DbAudioVerify.noteListener(t.videoId, t.url, d.start, d.end, tpl.support, d.conf, d.lead);
                scannedTo = e;
                lockedThisTarget = true;
                LiveEarTemplate.clearCache();
                // Stage-2 follow-up: verify the post once heard covers it (no new core logs).
                if (tpl.hasPost()) {
                    extPrep = prep;
                    extStart = d.start;
                    extEnd = d.end;
                    extPlayhead = d.playhead;
                    extPending = true;
                    extDone = false;
                } else {
                    extPending = false;
                    extDone = true;
                }
                return;
                }
                scannedTo = e;
                slices++;
                if (e >= heardEnd - 1e-9) break;
                e = Math.min(e + STEP_SEC, heardEnd);
            }
        } catch (Throwable ignored) {
            // fail-soft: never break the worker loop
        }
    }

    /** Tail credits poll: matches heard tail audio against stored TYPE_CREDITS templates. Never throws. */
    private static void pollCredits(LiveEar.Target t, double playhead) {
        try {
            if (lockedCreditsThisTarget || t.videoId.isEmpty()) return;
            double tailHeardEnd = t.windows.tailHeardEndSec();
            if (tailHeardEnd - t.windows.tailStartSec < 9.0 || tailHeardEnd < playhead + 2.0) return;
            File base = LiveEar.settings.filesDir();
            if (base == null) return;
            File dir = new File(base, "oneahead/features"); LiveEarStore.ensureCurrent(dir);
            String season = LiveEarTemplate.seasonOf(t.videoId);
            List<LiveEarTemplate.Template> tpls = LiveEarTemplate.loadAllCached(dir, season, LiveEarTemplate.TYPE_CREDITS);
            if (tpls == null || tpls.isEmpty()) return;
            String fp = tplFingerprint(tpls);
            if (!fp.equals(creditsScannedTplFp)) { creditsScannedTo = 0; creditsScannedTplFp = fp; creditsCandStart = Double.NaN; }
            if (creditsScannedTo > tailHeardEnd) { creditsScannedTo = 0; creditsCandStart = Double.NaN; }
            if (creditsScannedTo >= tailHeardEnd - 1e-9) return;
            LiveEarMatcher.Config cfg = new LiveEarMatcher.Config();
            double startBase = creditsScannedTo <= 0 ? Math.max(t.windows.tailStartSec, firstHeardStart(t.windows.tailSpans())) : 0.0;
            if (creditsScannedTo <= 0 && tailHeardEnd - startBase < cfg.querySec + 1.0) return;
            double e = creditsScannedTo <= 0 ? Math.min(startBase + SLICE_SEC, tailHeardEnd) : Math.min(creditsScannedTo + 2.0, tailHeardEnd);
            for (int slices = 0; e <= tailHeardEnd + 1e-9 && slices < MAX_SLICES; slices++) {
                Track tailSlice = t.windows.buildTailSlice(Math.max(t.windows.tailStartSec, e - SLICE_SEC), e);
                boolean matched = false;
                for (LiveEarTemplate.Template tpl : tpls) {
                    LiveEarMatcher.Decision d = LiveEarMatcher.match(prepared(dir, season, tpl), tailSlice, e, t.dur, playhead, cfg);
                    if (d == null || d.start < t.windows.tailStartSec) continue;
                    if (Double.isNaN(creditsCandStart)) {
                        if (d.templateOff > ListenerSource.LOCK_TOFF_MAX_S) continue;
                        creditsCandStart = d.start; matched = true; break;
                    }
                    if (Math.abs(d.start - creditsCandStart) <= 1.0 && d.start >= creditsCandStart - 0.5) { // SP-334 (real-audio review): within 1 s, never earlier than slice 1
                        matched = true;
                        if (tailHeardEnd < d.end - 0.05) return; // wait for the heard tail to cover the whole projected end
                        for (double[] g : t.windows.tailGaps()) if (g[1] > d.start && g[0] < d.end) return; // an unheard hole inside the credits: never verified, never skipped
                        if (LiveEarMatcher.verifyCore(tpl.core, t.windows.buildTailSlice(d.start, Math.min(d.end, tailHeardEnd)), d.start, d.end, cfg)) {
                            android.util.Log.i(TAG, "live-ear match credits=[" + fmt(d.start) + "," + fmt(d.end) + ") conf=" + fmtConf(d.conf) + " lead=" + fmt(d.lead));
                            DbAudioVerify.noteListenerCredits(t.videoId, t.url, Math.max(d.start, creditsCandStart), d.end, tpl.support, d.conf, d.lead);
                            creditsScannedTo = e; lockedCreditsThisTarget = true; creditsCandStart = Double.NaN; LiveEarTemplate.clearCache();
                            return;
                        }
                        creditsCandStart = Double.NaN; break;
                    }
                    if (d.templateOff <= ListenerSource.LOCK_TOFF_MAX_S) { creditsCandStart = d.start; matched = true; break; }
                }
                if (!matched) creditsCandStart = Double.NaN;
                creditsScannedTo = e;
                if (e >= tailHeardEnd - 1e-9) break;
                e = Math.min(e + 2.0, tailHeardEnd);
            }
        } catch (Throwable ignored) { }
    }

    /**
     * Unheard head spans per season episode: the current episode's live gaps plus each
     * stored episode's sidecar gaps (a missing/unparsable sidecar means full coverage).
     * The union feeds the never-shorten store rule. Never null, never throws.
     */
    static java.util.Map<String, java.util.List<double[]>> gapsById(
            File dir, java.util.List<EpisodeFeatures> season,
            java.util.Map<String, String> idToKey, java.util.List<double[]> curGaps, boolean head) {
        java.util.Map<String, java.util.List<double[]>> out = new java.util.HashMap<String, java.util.List<double[]>>();
        try {
            if (season == null || season.isEmpty()) return out;
            EpisodeFeatures cur = season.get(0);
            out.put(cur.id, curGaps == null
                    ? java.util.Collections.<double[]>emptyList() : curGaps);
            for (int i = 1; i < season.size(); i++) {
                EpisodeFeatures e = season.get(i);
                if (e == null || e.id == null || out.containsKey(e.id)) continue;
                String k = idToKey == null ? null : idToKey.get(e.id);
                out.put(e.id, readLiveGapsFile(dir, k, head, e));
            }
        } catch (RuntimeException bad) { /* fail-soft: unknown gaps, not wrong ones */ }
        return out;
    }

    /** The whole stored window of each listed episode id is an unheard gap (no sidecar: nothing says it was heard). */
    static void markUnheard(java.util.Map<String, java.util.List<double[]>> gaps,
                            java.util.List<EpisodeFeatures> season, java.util.Set<String> ids, boolean head) {
        for (EpisodeFeatures e : season) {
            Track win = e == null ? null : (head ? e.head : e.tail);
            if (win == null || e.id == null || !ids.contains(e.id)) continue;
            gaps.put(e.id, java.util.Collections.singletonList(new double[]{win.offset, win.end()}));
        }
    }

    /** True when one gap covers the whole window (within half a second at each end). */
    static boolean entirelyUnheard(java.util.List<double[]> gaps, Track win) {
        for (double[] g : gaps) {
            if (g[0] <= win.offset + 0.5 && g[1] >= win.end() - 0.5) return true;
        }
        return false;
    }

    /** Union of the unheard spans of just these episodes (the ones that built a template). */
    static java.util.List<double[]> unionGaps(java.util.Map<String, java.util.List<double[]>> gaps,
                                              java.util.List<EpisodeFeatures> eps) {
        java.util.List<double[]> out = new java.util.ArrayList<double[]>();
        for (EpisodeFeatures e : eps) out.addAll(LiveEarTemplate.gapsFor(gaps, e));
        return out;
    }

    /** Union of all episodes' unheard spans (for the store rule). Never null. */
    static java.util.List<double[]> unionGaps(java.util.Map<String, java.util.List<double[]>> gaps) {
        java.util.List<double[]> out = new java.util.ArrayList<double[]>();
        try {
            if (gaps == null) return out;
            for (java.util.List<double[]> g : gaps.values()) {
                if (g == null) continue;
                out.addAll(g);
            }
        } catch (RuntimeException bad) { /* fail-soft */ }
        return out;
    }

    /**
     * Unheard interior spans of a stored episode from its own liveinfo sidecar
     * ({@code head=a-b,c-d} or {@code tail=...} heard ranges; the gaps are the holes between them). A missing or
     * unparsable sidecar means full coverage (empty list). Never null, never throws.
     */
    static java.util.List<double[]> readLiveGapsFile(File dir, String key, boolean head) {
        return readLiveGapsFile(dir, key, head, null);
    }

    /**
     * As above; with the stored episode the gaps also include what lies before the first and
     * after the last heard span inside its window (a viewer who jumped in, or stopped early),
     * and a sidecar with no heard span at all means the whole window is unheard.
     */
    static java.util.List<double[]> readLiveGapsFile(File dir, String key, boolean head, EpisodeFeatures ep) {
        java.util.List<double[]> none = java.util.Collections.<double[]>emptyList();
        try {
            if (dir == null || key == null || key.isEmpty()) return none;
            File f = new File(dir, key + ".liveinfo");
            if (!f.isFile()) return none;
            java.util.List<double[]> spans = new java.util.ArrayList<double[]>();
            boolean sawLine = false;
            java.io.BufferedReader r = null;
            try {
                r = new java.io.BufferedReader(new java.io.FileReader(f));
                String line;
                while ((line = r.readLine()) != null) {
                    line = line.trim();
                    if (!line.startsWith(head ? "head=" : "tail=")) continue;
                    sawLine = true;
                    for (String part : line.substring(5).split(",")) {
                        String[] se = part.split("-");
                        if (se.length != 2) continue;
                        double a = Double.parseDouble(se[0]), b = Double.parseDouble(se[1]);
                        if (b > a) spans.add(new double[]{a, b});
                    }
                }
            } catch (Exception bad) {
                return none;
            } finally {
                if (r != null) try { r.close(); } catch (java.io.IOException ignored) { /* best effort */ }
            }
            Track win = ep == null ? null : (head ? ep.head : ep.tail);
            if (spans.isEmpty()) {
                if (!sawLine || win == null || win.n <= 0) return none;
                java.util.List<double[]> all = new java.util.ArrayList<double[]>();
                all.add(new double[]{win.offset, win.end()});
                return all;
            }
            java.util.List<double[]> gaps = new java.util.ArrayList<double[]>();
            // Without the episode: interior holes only (what lies outside the first and last span is
            // outside the window). With it: the whole stored window, edges included.
            double at = win == null ? spans.get(0)[0] : win.offset;
            for (double[] s : spans) {
                if (s[0] > at + 0.5) gaps.add(new double[]{at, s[0]});
                at = Math.max(at, s[1]);
            }
            if (win != null && win.end() > at + 0.5) gaps.add(new double[]{at, win.end()});
            return gaps;
        } catch (RuntimeException bad) {
            return none;
        }
    }

    /**
     * Feed (b): verify pending database ranges against heard audio during playback.
     * A range is evaluated only when it lies ahead of the playhead and inside what
     * has been heard; transient waits stay silent, terminal verdicts log once per
     * target+range. Log-only; never throws, never skips or marks.
     */
    static void verifyHeardDbRanges(LiveEar.Target t, double heardEnd, double playhead) {
        try {
            java.util.List<DbAudioVerify.Range> rs = DbAudioVerify.pendingFor(t.videoId, t.url);
            if (rs.isEmpty()) return;
            for (DbAudioVerify.Range r : rs) {
                try {
                    String key = t.videoId + "|" + r.kind + "|" + r.start + "|" + r.end;
                    if (heardLogged.contains(key)) continue;
                    if (!(playhead <= r.start)) continue;
                    if (!(heardEnd >= r.end + DbAudioVerify.EDGE_WIN_SEC)) continue;
                    Track slice = t.windows.buildHeadTailSlice(r.start - 15.0, r.end + 15.0);
                    DbAudioVerify.Result v = DbAudioVerify.verifyHeard(slice, heardEnd, playhead,
                            r.kind, r.start, r.end, r.src);
                    if ("waiting-heard".equals(v.why) || "not-ahead".equals(v.why)) continue;
                    heardLogged.add(key);
                    android.util.Log.i(TAG, DbAudioVerify.logLine(r.kind, r.start, r.end, r.src,
                            v));
                } catch (Throwable bad) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Stage-2 end follow-up on later polls (log-only, at most one extend line). Never throws. */
    static void followUpExtension() {
        try {
            if (!extPending || extDone || extPrep == null) return;
            LiveEar.Target t = LiveEar.target;
            if (t == null || t.windows == null || t.dur <= 0) return;
            double heardEnd = t.windows.heardEndSec();
            double playhead = LiveEar.resolvePlayheadSec();
            double posMax = Math.min(600.0, 0.25 * t.dur);
            if (playhead > posMax + POS_MARGIN) {
                extDone = true;
                return;
            }
            double postSec = extPrep.template.postSec();
            if (postSec < 3.0) {
                extDone = true;
                return;
            }
            if (heardEnd + 1e-9 < extEnd + postSec) return; // wait for coverage; never past heard
            // Slice for the post verify: only [extEnd, heardEnd) is read (postSec <= 65 s),
            // not the full prefix. Same file-clock alignment as the full build (k compensates).
            Track head;
            try {
                head = t.windows.buildHeadTailSlice(extEnd, heardEnd);
            } catch (Throwable bad) {
                return;
            }
            double ne;
            try {
                ne = LiveEarMatcher.verifyPostEnd(extPrep, head, heardEnd, extStart, extEnd,
                        new LiveEarMatcher.Config());
            } catch (Throwable bad) {
                return;
            }
            if (ne > extEnd + 1e-9) {
                extDone = true;
                // SP-36b: same stored-length cap as the lock (raw start + stored length -
                // pad, min-only), never past the earlier capped end.
                double storedLen = ListenerSource.storedThemeLen(
                        ListenerSource.neighboursFor(t.videoId, t.url));
                if (!(storedLen > 0 && Double.isFinite(storedLen))) {
                    try {
                        java.io.File base = LiveEar.settings.filesDir();
                        if (base != null) storedLen = ListenerSource.storedThemeLen(
                                neighbourDetectorIntros(new java.io.File(base, "oneahead/features"),
                                        t.videoId, t.lang));
                    } catch (Throwable bad) { /* fail-soft: no stored length */ }
                }
                double tplEnd = (storedLen > 0 && Double.isFinite(storedLen))
                        ? Math.min(ne, extStart + storedLen - ListenerSource.END_CAP_PAD_S)
                        : ne;
                double[] cur = DbAudioVerify.templateFor(t.videoId, t.url);
                if (cur != null && Math.abs(cur[0] - extStart) <= 1e-6 && Double.isFinite(cur[1])
                        && cur[1] > extStart + 1e-9 && cur[1] < extEnd - 1e-9
                        && cur[1] < tplEnd) tplEnd = cur[1];
                android.util.Log.i(TAG, "live-ear match extend intro=[" + fmt(extStart) + "," + fmt(tplEnd)
                        + ") lead=" + fmt(extStart - extPlayhead));
                DbAudioVerify.noteTemplate(t.videoId, t.url, extStart, tplEnd);
                DbAudioVerify.extendListener(t.videoId, t.url, extStart, ne);
                return;
            }
            // Covered this far but unverified: keep waiting while the scan range can
            // still grow (up to core end + 25 s); rule out only once fully scanned.
            if (heardEnd >= extEnd + 25.0 || playhead > posMax + POS_MARGIN) extDone = true;
        } catch (Throwable ignored) {
            // fail-soft
        }
    }

    private static LiveEarMatcher.Prepared prepared(File dir, String season, LiveEarTemplate.Template tpl) {
        String key = dir.getPath() + "|" + season + "|" + tpl.type + "|" + tpl.slot + "|" + tpl.start();
        if (key.equals(cachedPrepKey) && cachedPrep != null) return cachedPrep;
        cachedPrep = LiveEarMatcher.prepare(tpl);
        cachedPrepKey = key;
        return cachedPrep;
    }

    /** Earliest positive heard-span start (0 when null, empty, or starting at 0). Never throws. */
    static double firstHeardStart(List<double[]> hs) {
        if (hs == null || hs.isEmpty()) return 0.0;
        double minStart = Double.POSITIVE_INFINITY;
        for (double[] sp : hs) {
            if (sp != null && sp.length > 0 && sp[0] < minStart) minStart = sp[0];
        }
        return (minStart > 0 && minStart < Double.POSITIVE_INFINITY) ? minStart : 0.0;
    }

    /** Fingerprint of the template set: slot+start per template, so a new template rescans. */
    static String tplFingerprint(java.util.List<LiveEarTemplate.Template> tpls) {
        try {
            StringBuilder b = new StringBuilder();
            for (LiveEarTemplate.Template t : tpls) {
                if (t == null) continue;
                if (b.length() > 0) b.append(';');
                b.append(t.slot).append(':').append(String.format(java.util.Locale.US, "%.2f", t.start()));
            }
            return b.toString();
        } catch (RuntimeException bad) {
            return "";
        }
    }

    private static String fmt(double v) {
        return String.format(java.util.Locale.US, "%.2f", v);
    }

    private static String fmtConf(double v) {
        return String.format(java.util.Locale.US, "%.2f", v);
    }
}
