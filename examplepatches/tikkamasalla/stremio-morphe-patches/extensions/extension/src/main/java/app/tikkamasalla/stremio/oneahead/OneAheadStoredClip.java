package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.liveear.LiveEarTemplate;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * SP-20: a theme clip for shows that are not anime, cut from the box's own stored audio.
 *
 * <p>Anime shows match downloaded songs (the anime theme library). Any other show with a fixed
 * title sequence (Dexter, Westworld, most Western series) never had a clip source, so the two
 * fastest paths never ran there: {@code ThemeLiveStage} refused with {@code not-anime} and the
 * fast pass skipped with {@code no-template}. When the box already stored the intro of earlier
 * episodes of the same season (detector results bound to their files, plus the stored heads they
 * were measured on), this cuts the agreed intro span out of one stored head, upsamples it
 * 4 kHz to 8 kHz, validates the cut against a second episode's cut audio with the house
 * matcher, and caches it in the same {@code .tfp} fingerprint format the anime path
 * uses. Both consumers (the fast-intro read-ahead and theme-live) then run the identical
 * matcher and the identical trust/trim gates as for an anime song: a skip may start late or
 * end early, never start early or end late.
 *
 * <p>Anime behaviour is unchanged: every hook below only runs when there is no Kitsu id and no
 * MAL id, i.e. where the anime path already answered nothing.
 *
 * <p>Corroboration mirrors the house neighbour rule: at least
 * {@link ListenerSource#NEIGHBOUR_MIN_EPISODES} other episodes whose stored detector intros
 * agree in length (at least {@link ListenerSource#NEIGHBOUR_MIN_LEN_S} seconds, within
 * {@link ListenerSource#NEIGHBOUR_LEN_TOL_S}). Lengths agreeing is not audio agreeing:
 * the cut is validated by whole-matching it against a second member's cut span audio
 * (house matcher + trust: the longest trusted block must cover the cut, not a fragment)
 * before anything is cached or served; one stored intro never seeds a clip and the
 * current episode never seeds its own clip. The validating build runs on background
 * threads only ({@link #load} on the live path, the deduped warm builder); the
 * latency-sensitive loader entry ({@link #feed}) serves the validated cache only and
 * never cuts. The cache, once written, is bound to the donor set that built it via a
 * sidecar: retract or correct the donor intros and the clip is deleted instead of
 * producing skips.
 */
public final class OneAheadStoredClip {
    /** Other-episode stored intros that must agree before a clip is cut (the neighbour count). */
    static final int MIN_EPISODES = ListenerSource.NEIGHBOUR_MIN_EPISODES;
    /** Cache slug: the clip lives beside the anime songs as {@code stored-<season>.tfp}. */
    static final String SLUG = "stored";

    private OneAheadStoredClip() {
    }

    /** One stored detector intro of another episode of the season, with its feature key. */
    static final class Span {
        final String vid, featKey;
        final double start, end;

        Span(String vid, String featKey, double start, double end) {
            this.vid = vid;
            this.featKey = featKey;
            this.start = start;
            this.end = end;
        }

        double length() {
            return end - start;
        }
    }

    /** Season of the video id, safe for a file name. */
    static String seasonKey(String videoId) {
        String s = LiveEarTemplate.seasonOf(videoId);
        if (s == null || s.isEmpty()) return "";
        s = s.replaceAll("[^A-Za-z0-9._-]", "_");
        return s.length() > 64 ? s.substring(0, 64) : s;
    }

    static File clipFile(File themesDir, String key) {
        return new File(themesDir, SLUG + "-" + key + ".tfp");
    }

    static String clipId(String key) {
        return SLUG + "-" + key;
    }

    /** Donor binding beside the cached clip: the two cut members that built it. */
    static File sidecarFile(File themesDir, String key) {
        return new File(themesDir, SLUG + "-" + key + ".sidecar");
    }

    /**
     * Stored detector intros of the season's other episodes: type intro, detector source only,
     * one per distinct episode, bound to the file they were measured on. Never throws.
     */
    static List<Span> storedIntros(File storeDir, String videoId) {
        return storedIntros(storeDir, videoId, PlaybackGuard.NONE);
    }

    /**
     * Same gather with a cancellation check before the scan: background builders pass
     * their guard, decision paths never call this (they use {@link #cachedFileReady}).
     * Never throws.
     */
    static List<Span> storedIntros(File storeDir, String videoId, PlaybackGuard guard) {
        List<Span> out = new ArrayList<>();
        try {
            if (storeDir == null || videoId == null || videoId.isEmpty()) return out;
            if (guard != null && (guard.isCancelled() || guard.shouldPause())) {
                notePauseAbort();
                return out;
            }
            File featureDir = new File(storeDir, "features");
            if (!featureDir.isDirectory()) return out;
            String prefix = seasonPrefix(videoId);
            if (prefix.isEmpty()) return out;
            scanCount++;
            File[] fs = featureDir.listFiles((d, n) -> n.endsWith(".oafc") && n.startsWith(prefix));
            if (fs == null) return out;
            java.util.Arrays.sort(fs, (a, b) -> a.getName().compareTo(b.getName()));
            OneAheadStores.FeatureStore features = new OneAheadStores.FeatureStore(featureDir);
            OneAheadStores.ResultStore results =
                    new OneAheadStores.ResultStore(new File(storeDir, "results"));
            java.util.Set<String> seen = new java.util.HashSet<>();
            seen.add(videoId);
            for (File f : fs) {
                if (guard != null && (guard.isCancelled() || guard.shouldPause())) {
                    notePauseAbort();
                    return new ArrayList<Span>();
                }
                if (!HeapGate.fits(HeapGate.DETECT_BYTES)) {
                    noteHeapAbort();
                    return new ArrayList<Span>();
                }
                if (out.size() >= FastIntro.NEIGHBOUR_READ_CAP) break;
                String k = f.getName().substring(0, f.getName().length() - 5);
                EpisodeFeatures e;
                try {
                    e = features.load(k);
                } catch (RuntimeException bad) {
                    continue;
                }
                if (e == null || e.id == null || seen.contains(e.id)) continue;
                OneAheadResult r;
                try {
                    r = results.load(e.id, e.fileSize, e.headHash);
                } catch (RuntimeException bad) {
                    continue;
                }
                if (r == null) continue;
                for (OneAheadResult.Segment s : r.segments) {
                    if ("intro".equals(s.type) && OneAheadResult.SOURCE.equals(s.source) && s.end > s.start) {
                        seen.add(e.id);
                        out.add(new Span(e.id, k, s.start, s.end));
                        break;
                    }
                }
            }
        } catch (RuntimeException bad) {
            // No corroboration is a safe answer.
        }
        return out;
    }

    /**
     * The agreeing cluster to cut from: the largest group of stored intros whose lengths agree
     * within the neighbour tolerance, or null when fewer than {@link #MIN_EPISODES} agree.
     * Every member must itself be cuttable-length (the anchor bound mirrors
     * {@link #spanAudio}): with the spans length-sorted, the scan breaks past
     * {@link ListenerSource#INTRO_MAX_S} and skips below
     * {@link ListenerSource#NEIGHBOUR_MIN_LEN_S}, so an over-long member can never join
     * a group {@link #spanAudio} would reject. Never throws.
     */
    static List<Span> agreeing(List<Span> spans) {
        try {
            if (spans == null || spans.size() < MIN_EPISODES) return null;
            List<Span> sorted = new ArrayList<>(spans);
            Collections.sort(sorted, new Comparator<Span>() {
                @Override public int compare(Span a, Span b) {
                    return Double.compare(a.length(), b.length());
                }
            });
            List<Span> best = null;
            for (int i = 0; i < sorted.size(); i++) {
                double anchor = sorted.get(i).length();
                if (!(anchor >= ListenerSource.NEIGHBOUR_MIN_LEN_S
                        && anchor <= ListenerSource.INTRO_MAX_S)) continue;
                List<Span> group = new ArrayList<>();
                for (int j = i; j < sorted.size(); j++) {
                    double len = sorted.get(j).length();
                    if (len > ListenerSource.INTRO_MAX_S) break;
                    if (len < ListenerSource.NEIGHBOUR_MIN_LEN_S) continue;
                    if (Math.abs(len - anchor)
                            <= ListenerSource.NEIGHBOUR_LEN_TOL_S) group.add(sorted.get(j));
                    else break;
                }
                if (group.size() >= MIN_EPISODES && (best == null || group.size() > best.size())) best = group;
            }
            return best;
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * Season prefix of the feature files this scan reads (mirrors {@link #storedIntros}).
     * Empty when the video id carries no season.
     */
    static String seasonPrefix(String videoId) {
        try {
            String season = LiveEarTemplate.seasonOf(videoId);
            if (season == null || season.isEmpty()) return "";
            String key = OneAheadStores.key(season, 0, 0);
            return key.substring(0, key.length() - 3);
        } catch (RuntimeException bad) {
            return "";
        }
    }

    /**
     * Fingerprint of everything a stored-clip scan reads: the season's {@code .oafc}
     * names with lengths, the season's {@code .oars} result names with lengths and
     * mtimes, and the season's {@code .liveinfo} partial markers. Features carry
     * length only: the name already embeds size and head hash, and
     * {@link OneAheadStores.FeatureStore#load} LRU-touches the mtime on every read,
     * so an mtime would self-invalidate. Results are never touched by their load,
     * so name:length:mtime is stable. Same-length in-place rewrites stay invisible
     * (accepted residual). Null on unreadable data (never fingerprinted, never
     * memoised, never deleted on). Never throws.
     */
    static String scanFingerprint(File storeDir, String prefix) {
        try {
            if (storeDir == null || prefix == null || prefix.isEmpty()) return "";
            File featureDir = new File(storeDir, "features");
            String[] names = featureDir.list();
            if (names == null) return null;
            java.util.Arrays.sort(names);
            StringBuilder sb = new StringBuilder();
            for (String n : names) {
                if (!n.startsWith(prefix)) continue;
                File f = new File(featureDir, n);
                if (n.endsWith(".oafc")) sb.append(n).append(':').append(f.length()).append(';');
                else if (n.endsWith(".liveinfo"))
                    sb.append(n).append(':').append(f.length()).append(':').append(f.lastModified()).append(';');
            }
            File resultsDir = new File(storeDir, "results");
            String[] rn = resultsDir.list();
            if (rn == null) return null;
            java.util.Arrays.sort(rn);
            for (String n : rn) {
                if (!n.startsWith(prefix) || !n.endsWith(".oars")) continue;
                File f = new File(resultsDir, n);
                sb.append(n).append(':').append(f.length()).append(':').append(f.lastModified()).append(';');
            }
            return sb.toString();
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /** Failed-build fingerprints per season+episode (key {@code storeDir|season|videoId}): retry only when the evidence changed. */
    private static final java.util.Map<String, String> FAILFP = new java.util.HashMap<>();

    /** Serialises cache check-to-delete and sidecar writes (in-process only; clip write itself is unique-tmp+atomic-move). */
    static final Object CACHE_LOCK = new Object();
    /** Per-call latched abort: guard pause/cancel vs heap, set at the abort site, read by load (governor state is non-monotonic, never re-polled). */
    static final ThreadLocal<Boolean> ABORT_PAUSE = new ThreadLocal<>();
    static final ThreadLocal<Boolean> ABORT_HEAP = new ThreadLocal<>();
    static void clearAbort() { ABORT_PAUSE.remove(); ABORT_HEAP.remove(); }
    static boolean aborted() {
        return Boolean.TRUE.equals(ABORT_PAUSE.get()) || Boolean.TRUE.equals(ABORT_HEAP.get());
    }
    static boolean heapAborted() { return Boolean.TRUE.equals(ABORT_HEAP.get()); }
    static void notePauseAbort() { ABORT_PAUSE.set(Boolean.TRUE); }
    static void noteHeapAbort() { ABORT_HEAP.set(Boolean.TRUE); }

    /** Full stored-intro scans executed (test hook: proves decision paths do not rescan). */
    static volatile int scanCount;

    /** Span cuts executed (test hook: proves the build cuts lazily instead of the whole group). */
    static volatile int cutCount;

    /**
     * Cheap readiness for decision paths: the validated clip and its donor sidecar are
     * both on disk. Two stats, never a scan, never a UI-thread sleep and never a
     * fast-pass stall. Never throws.
     */
    public static boolean cachedFileReady(File storeDir, String videoId) {
        try {
            if (storeDir == null || videoId == null || videoId.isEmpty()) return false;
            String key = seasonKey(videoId);
            if (key.isEmpty()) return false;
            File themesDir = new File(storeDir, "themes");
            return clipFile(themesDir, key).isFile() && sidecarFile(themesDir, key).isFile();
        } catch (Throwable bad) {
            return false;
        }
    }

    /**
     * True when a validated clip is cached and donor-bound. Post-D2 this is the cheap gate
     * ({@link #cachedFileReady}); retained for API/test compatibility — no production scanner role remains.
     * Never throws.
     */
    public static boolean available(File storeDir, String videoId) {
        return cachedFileReady(storeDir, videoId);
    }

    /**
     * The cached clip, revalidated against the donor set that built it, or null.
     * A clip whose donors were cleanly retracted, corrected, or evicted is deleted
     * with its sidecar; a malformed sidecar deletes the pair; a clip that cannot be parsed,
     * or any unreadable evidence (IO), is a safe miss with no delete (an unparsable clip is
     * still deleted once, like the theme store). Full scans never run here: at most the two
     * recorded donors and their bound results are reloaded. Never throws.
     */
    static ThemeLive.Clip cached(File storeDir, String videoId) {
        synchronized (CACHE_LOCK) {
        try {
            String key = seasonKey(videoId);
            if (storeDir == null || key.isEmpty()) return null;
            File themesDir = new File(storeDir, "themes");
            File clip = clipFile(themesDir, key);
            if (!clip.isFile()) return null;
            File sidecar = sidecarFile(themesDir, key);
            if (!sidecar.isFile()) {
                clip.delete(); // legacy cache without donors: delete once, the warm builder rebuilds
                return null;
            }
            ThemeLive.Clip c = OneAheadThemes.cachedClip(themesDir, SLUG,
                    new OneAheadThemeStore.Entry("OP", 1, key, null, ""));
            if (c == null) {
                clip.delete(); // corrupt or old-version: a miss, deleted once
                sidecar.delete();
                return null;
            }
            if (!donorsAgree(storeDir, clip, sidecar)) return null;
            return c;
        } catch (Throwable bad) {
            return null;
        }
        }
    }

    /** Donor record: featKey start end, plus the file binding the cut was measured on. */
    private static final class Donor {
        final String featKey, vid;
        final long size, hash;
        final double start, end;
        Donor(String featKey, double start, double end, String vid, long size, long hash) {
            this.featKey = featKey; this.start = start; this.end = end;
            this.vid = vid; this.size = size; this.hash = hash;
        }
    }

    /** Parses the sidecar, or null when it is missing, corrupt, oversize or unsafe. Never throws IO: callers split IO (no-delete) from parse (delete-pair). */
    private static Donor[] readSidecar(File sidecar) throws java.io.IOException {
        try {
            byte[] raw = java.nio.file.Files.readAllBytes(sidecar.toPath());
            if (raw.length > 4096) return null;
            String donor = null, donorBind = null, witness = null, witnessBind = null;
            for (String line : new String(raw, "UTF-8").split("\n")) {
                line = line.trim();
                if (line.startsWith("donor=")) donor = line.substring(6);
                else if (line.startsWith("donorBind=")) donorBind = line.substring(10);
                else if (line.startsWith("witness=")) witness = line.substring(8);
                else if (line.startsWith("witnessBind=")) witnessBind = line.substring(12);
            }
            Donor d = parseDonor(donor, donorBind), w = parseDonor(witness, witnessBind);
            if (d == null || w == null) return null;
            return new Donor[]{d, w};
        } catch (java.io.IOException io) {
            throw io;
        } catch (Throwable bad) {
            return null;
        }
    }

    private static Donor parseDonor(String span, String bind) {
        try {
            if (span == null || bind == null) return null;
            String[] s = span.split(" ");
            String[] b = bind.split(" ");
            if (s.length != 3 || b.length != 3) return null;
            if (s[0].isEmpty() || s[0].contains("/") || s[0].contains("..")) return null;
            if (b[0].isEmpty()) return null;
            double start = Double.parseDouble(s[1]), end = Double.parseDouble(s[2]);
            if (!(end > start)) return null;
            long size = Long.parseLong(b[1]);
            long hash = Long.parseUnsignedLong(b[2], 16);
            return new Donor(s[0], start, end, b[0], size, hash);
        } catch (Throwable bad) {
            return null;
        }
    }

    /**
     * True when both recorded donors still carry the recorded intro span on the
     * recorded file. Deletes the clip and sidecar only on a clean-read donor
     * loss or span change (retracted/corrected donor results); anything
     * unreadable is a safe miss with no delete. Never throws.
     */
    private static boolean donorsAgree(File storeDir, File clip, File sidecar) {
        try {
            Donor[] donors;
            try {
                donors = readSidecar(sidecar);
            } catch (java.io.IOException io) {
                return false; // unreadable evidence: safe miss, never delete
            }
            if (donors == null) {
                // Present but malformed/oversize sidecar: delete the pair under the cache lock.
                synchronized (CACHE_LOCK) {
                    clip.delete();
                    sidecar.delete();
                }
                return false;
            }
            int a = donorState(storeDir, donors[0]), b = donorState(storeDir, donors[1]);
            if (a == 1 && b == 1) return true;
            if (a == 0 || b == 0) {
                synchronized (CACHE_LOCK) {
                    clip.delete();
                    sidecar.delete();
                }
            }
            return false;
        } catch (Throwable bad) {
            return false;
        }
    }

    /**
     * The recorded donor's state: 1 still present, 0 cleanly gone or changed
     * (caller deletes), -1 unreadable (safe miss, never delete). Never throws.
     */
    private static int donorState(File storeDir, Donor d) {
        try {
            if (storeDir == null || d == null) return -1;
            File featureDir = new File(storeDir, "features");
            File featFile = new File(featureDir, d.featKey + ".oafc");
            File resFile = new File(new File(storeDir, "results"),
                    OneAheadStores.key(d.vid, 0, 0) + ".oars");
            EpisodeFeatures e;
            try {
                e = new OneAheadStores.FeatureStore(featureDir).load(d.featKey);
            } catch (RuntimeException bad) {
                e = null;
            }
            if (e != null) {
                if (!d.vid.equals(e.id) || e.fileSize != d.size || e.headHash != d.hash) return 0;
                OneAheadResult r;
                try {
                    r = new OneAheadStores.ResultStore(new File(storeDir, "results"))
                            .load(e.id, e.fileSize, e.headHash);
                } catch (RuntimeException bad) {
                    r = null;
                }
                if (r != null) {
                    for (OneAheadResult.Segment s : r.segments) {
                        if ("intro".equals(s.type) && OneAheadResult.SOURCE.equals(s.source)
                                && Math.abs(s.start - d.start) < 1e-6
                                && Math.abs(s.end - d.end) < 1e-6) return 1;
                    }
                    return 0; // the span was retracted or corrected
                }
                if (!resFile.isFile()) return 0; // the bound result was withdrawn
                // Residual: a present-but-unbound result (re-bound to another release via appliesTo) stays -1
                // (safe miss, never delete; a later load() overwrites). Only clean loss deletes.
                return -1;
            }
            if (!featFile.isFile()) return 0; // clean donor loss (evicted .oafc, even with .oars still present)
            return -1;
        } catch (Throwable bad) {
            return -1;
        }
    }

    /**
     * The cached clip, else cut, validated and cached now. Slow (a full short-clip
     * match): background loaders and tests only, never the fast first-candidate
     * path (see {@link #feed}). Null when fewer than two members are cuttable or
     * the cross-check fails. A failed build is negatively memoised per season+episode
     * fingerprint: the same evidence is not rescanned until it changes; a latched
     * pause/cancel/heap abort never memoises and stays retryable. Never throws.
     */
    public static ThemeLive.Clip load(File storeDir, String videoId) {
        return load(storeDir, videoId, PlaybackGuard.NONE);
    }

    /** Same build with a cancellation check before the scan, cuts and validation. Never throws. */
    static ThemeLive.Clip load(File storeDir, String videoId, PlaybackGuard guard) {
        clearAbort(); // remove() before build: stale latch from a previous call on this thread never leaks
        // NOTE: no clearAbort() in finally here: the warm run reads the latch in its own finally.
        // Next load() clears stale state at entry, so non-warm callers are bounded to one stale flag.
        try {
            ThemeLive.Clip c = cached(storeDir, videoId);
            if (c != null) return c;
            if (guard != null && (guard.isCancelled() || guard.shouldPause())) {
                notePauseAbort();
                return null;
            }
            if (!HeapGate.fits(HeapGate.DETECT_BYTES)) {
                noteHeapAbort();
                return null;
            }
            String key = seasonKey(videoId);
            if (storeDir == null || key.isEmpty()) return null;
            String prefix = seasonPrefix(videoId);
            String fp = prefix.isEmpty() ? "" : scanFingerprint(storeDir, prefix);
            String memoKey = storeDir.getAbsolutePath() + "|" + key + "|" + videoId;
            if (fp != null) {
                synchronized (FAILFP) {
                    if (fp.equals(FAILFP.get(memoKey))) return null;
                }
            }
            ThemeLive.Clip built = build(storeDir, videoId, guard);
            if (built != null) {
                synchronized (FAILFP) {
                    FAILFP.remove(memoKey);
                }
                return built;
            }
            if (fp != null && !aborted()) {
                synchronized (FAILFP) {
                    if (FAILFP.size() >= 64) FAILFP.clear();
                    FAILFP.put(memoKey, fp);
                }
            }
            return null;
        } catch (Throwable bad) {
            return null;
        }
    }

    /**
     * Cuts the agreed span out of one stored head and validates the cut against a
     * second member's cut span audio (house matcher + trust: the longest trusted
     * block must cover the cut, not a fragment) before caching. The span is
     * already a detector-trimmed intro, so lead/trail are 0: the matcher's own
     * trust rule and the 2 s inward trim still apply at match time. Lengths
     * agreeing is not audio agreeing: members are cut lazily (at most the
     * agreeing group, bounded by {@link FastIntro#NEIGHBOUR_READ_CAP}) and an
     * anchor that fails validation retries the next witness, then the next
     * anchor, so a length-sorted outlier anchor cannot starve a later agreeing
     * pair. Only member pairs that whole-match are cached, with their donor
     * binding; else null. Needs {@link HeapGate#DETECT_BYTES} per iteration and
     * honours the guard (pause/cancel) plus heap: background work never disturbs
     * playback, and a latched abort is visible to the caller.
     * Runs on background threads only (reads feature files). Never throws.
     */
    static ThemeLive.Clip build(File storeDir, String videoId, PlaybackGuard guard) {
        try {
            if (storeDir == null || videoId == null || videoId.isEmpty()) return null;
            if (guard != null && (guard.isCancelled() || guard.shouldPause())) {
                notePauseAbort();
                return null;
            }
            if (!HeapGate.fits(HeapGate.DETECT_BYTES)) {
                noteHeapAbort();
                return null;
            }
            String key = seasonKey(videoId);
            if (key.isEmpty()) return null;
            List<Span> group = agreeing(storedIntros(storeDir, videoId, guard));
            if (group == null) return null;
            OneAheadStores.FeatureStore features =
                    new OneAheadStores.FeatureStore(new File(storeDir, "features"));
            List<float[]> raws = new ArrayList<>();
            List<Donor> donors = new ArrayList<>();
            for (int ai = 0; ai < group.size(); ai++) {
                if (guard != null && (guard.isCancelled() || guard.shouldPause())) {
                    notePauseAbort();
                    return null;
                }
                if (!HeapGate.fits(HeapGate.DETECT_BYTES)) {
                    noteHeapAbort();
                    return null;
                }
                float[] rawA = cutAt(features, group, raws, donors, ai);
                if (rawA == null) continue;
                ThemeLive.Clip c0 = new ThemeLive.Clip(clipId(key), rawA, 0, 0);
                for (int wi = ai + 1; wi < group.size(); wi++) {
                    if (guard != null && (guard.isCancelled() || guard.shouldPause())) {
                        notePauseAbort();
                        return null;
                    }
                    if (!HeapGate.fits(HeapGate.DETECT_BYTES)) {
                        noteHeapAbort();
                        return null;
                    }
                    float[] rawW = cutAt(features, group, raws, donors, wi);
                    if (rawW == null) continue;
                    if (!crossValidates(c0, rawW)) continue;
                    writeCache(storeDir, key, c0, donors.get(ai), donors.get(wi));
                    return c0;
                }
                raws.set(ai, null); // exhausted anchor: free its cut (heads already freed by to8k copy in cutAt)
            }
            return null;
        } catch (Throwable bad) {
            return null;
        }
    }

    /** Lazily cuts member {@code i} (retained, so each member is cut at most once); records its donor binding. */
    private static float[] cutAt(OneAheadStores.FeatureStore features, List<Span> group,
            List<float[]> raws, List<Donor> donors, int i) {
        try {
            while (raws.size() <= i) {
                Span s = group.get(raws.size());
                EpisodeFeatures e = null;
                float[] up = null;
                try {
                    e = features.load(s.featKey);
                } catch (RuntimeException bad) {
                    e = null;
                }
                if (e != null) up = spanAudio(e, s);
                cutCount++;
                raws.add(up);
                Donor d = null;
                if (e != null && up != null) d = new Donor(s.featKey, s.start, s.end, e.id, e.fileSize, e.headHash);
                donors.add(d);
            }
            return raws.get(i);
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /** Writes the validated clip and, atomically after it, its donor sidecar. Best effort. */
    private static void writeCache(File storeDir, String key, ThemeLive.Clip c0,
            Donor donor, Donor witness) {
        synchronized (CACHE_LOCK) {
        try {
            if (donor == null || witness == null) return;
            File themesDir = new File(storeDir, "themes");
            themesDir.mkdirs();
            File clip = clipFile(themesDir, key), dst = sidecarFile(themesDir, key);
            dst.delete();
            OneAheadThemeStore.writeClip(clip, c0);
            String body = "v=1\n"
                    + "donor=" + donor.featKey + " " + donor.start + " " + donor.end + "\n"
                    + "donorBind=" + donor.vid + " " + donor.size + " "
                    + Long.toHexString(donor.hash) + "\n"
                    + "witness=" + witness.featKey + " " + witness.start + " " + witness.end + "\n"
                    + "witnessBind=" + witness.vid + " " + witness.size + " "
                    + Long.toHexString(witness.hash) + "\n";
            File tmp = null;
            try {
                tmp = OneAheadThemeStore.uniqueTmp(themesDir, SLUG + "-" + key + ".sidecar", "");
                java.nio.file.Files.write(tmp.toPath(), body.getBytes("UTF-8"));
                OneAheadStores.move(tmp, dst);
            } catch (Exception sidecarBad) {
                try { clip.delete(); } catch (Throwable ignored) { }
                if (tmp != null) try { tmp.delete(); } catch (Throwable ignored) { }
            }
        } catch (Exception bad) {
            // The cache is optional; the clip still matches this run.
        }
        }
    }

    /**
     * True when the cut clip whole-matches the other member's cut span audio: the longest
     * trusted block must cover the cut (not a fragment), so the audio that is cut is
     * corroborated by a second episode, not just its length. House matcher + trust; the
     * duration must match the clip length within 1.0 s (start-pad tolerant, tighter than
     * the old start/end 1.0 s pair). Cheap (both sides are the short cut, never the episode head).
     * Never throws.
     */
    static boolean crossValidates(ThemeLive.Clip clip, float[] epx) {
        try {
            if (clip == null || epx == null || epx.length <= 0) return false;
            OneAheadThemeMatcher.Match m = OneAheadThemes.matchFullClip(
                    new OneAheadThemes.Cand(clip.id, clip), epx, 0.0);
            if (m == null) return false;
            double clipLenS = clip.thpLength(0) / (double) OneAheadThemeMatcher.SR;
            return Math.abs((m.endS - m.startS) - clipLenS) <= 1.0;
        } catch (Throwable bad) {
            return false;
        }
    }

    /** The stored span as 8 kHz samples, or null when this member's head is unusable. */
    static float[] spanAudio(EpisodeFeatures e, Span s) {
        try {
            if (e == null || e.head == null || !s.vid.equals(e.id)) return null;
            double len = s.length();
            if (!(len >= ListenerSource.NEIGHBOUR_MIN_LEN_S
                    && len <= ListenerSource.INTRO_MAX_S)) return null;
            if (s.start < e.head.offset - 0.5 || s.end > e.head.end() + 0.5) return null;
            Track sub = e.head.slice(s.start - e.head.offset, s.end - e.head.offset);
            if (sub == null || Math.abs(sub.n / (double) Track.SR - len) > 1.0) return null;
            float[] up = FastIntro.to8k(sub);
            if (up == null || up.length < OneAheadThemeMatcher.SR * 10) return null;
            return up;
        } catch (RuntimeException bad) {
            return null;
        }
    }

    /**
     * Single-candidate feed over the validated stored clip, or null when there
     * is nothing cached. Called on the loader thread: serving the cache is
     * revalidation (donor loads) only, never a scan or a cut, so it stays
     * inside the fast pass's bounded grace; building and validation stay on
     * {@link #load} and the warm builder. Never throws.
     */
    static OneAheadThemes.Cands feed(File storeDir, String videoId) {
        try {
            ThemeLive.Clip c;
            try {
                c = cached(storeDir, videoId);
            } catch (Throwable bad) {
                return null;
            }
            if (c == null) return null;
            final OneAheadThemes.Cand cand = new OneAheadThemes.Cand(c.id, c);
            return new OneAheadThemes.Cands() {
                boolean once;
                @Override public OneAheadThemes.Cand next() {
                    if (once) return null;
                    once = true;
                    return cand;
                }
            };
        } catch (Throwable bad) {
            return null;
        }
    }
}
