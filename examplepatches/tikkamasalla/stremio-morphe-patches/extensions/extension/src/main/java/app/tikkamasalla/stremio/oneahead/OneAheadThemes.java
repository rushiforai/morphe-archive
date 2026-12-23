package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader;
import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.DemuxLog;
import app.tikkamasalla.stremio.oneahead.demux.PcmSink;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;
import app.tikkamasalla.stremio.oneahead.demux.RangeSource;
import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Theme-song backup inside the one-ahead job. It runs only with the "Work out
 * missing skip times" setting on, only for anime with a certain show mapping,
 * and only when the audio run ends without a segment type: NO_REFS, refs-lost,
 * no-segments, or a result missing intro or credits. It only fills a missing
 * type; it never overrides or extends any other result.
 *
 * Show lookup is by exact id (the app's Kitsu id to MAL to AniList to the
 * AnimeThemes slug). An uncertain mapping resolves to nothing and nothing runs.
 * Episode windows come from the job's own reader, decoder, budget, heap gate
 * and pace in the worker process; only the show's songs are fetched, cached on
 * the device under a size cap with the oldest evicted.
 */
public final class OneAheadThemes {
    /** One theme job reads episode windows plus a few songs; far under the day cap. */
    static final long THEME_CAP = 3_000_000_000L;

    /**
     * Loose high-window threshold (0.65) for theme matching: over 80,000 samples
     * (80-1500 Hz, ~28,400 DOF) this sits &gt;100&sigma; above chance
     * (&sigma; &approx; 0.006). Carbon's whole-design names it
     * {@code OneAheadThemeMatcher.LOOSE_HI_NCC}; that constant does not exist on this
     * tree, so the identical value lives here (and in {@link FastIntro}) without
     * editing the matcher. See REPORT.md.
     */
    static final double LOOSE_HI_NCC = 0.65;

    private OneAheadThemes() {}

    private static void log(String msg) {
        try { android.util.Log.i("OneAhead", msg); } catch (Throwable ignored) { /* PC tests have no Log */ }
    }

    /** Kitsu anime id behind a meta or video id, or "" when the show is not certainly anime. */
    static String kitsuOf(String metaId, String videoId) {
        if (videoId != null && videoId.startsWith("kitsu:")) {
            String[] parts = videoId.split(":");
            if (parts.length >= 2 && parts[1].matches("[0-9]+")) return parts[1];
        }
        if (metaId != null && metaId.startsWith("kitsu:")) {
            String id = metaId.substring("kitsu:".length()).split(":")[0];
            if (id.matches("[0-9]+")) return id;
        }
        return "";
    }

    /** Stremio season of a video id (tt...:S:E only); 0 when it does not parse. */
    static int seasonOf(String videoId) {
        try {
            int[] se = app.tikkamasalla.stremio.introskip.StreamRanker.requestOf(videoId);
            return se == null || se.length < 1 ? 0 : Math.max(0, se[0]);
        } catch (Throwable bad) {
            return 0;
        }
    }

    /**
     * Directory of the shared theme-ids.json file (the same path in both
     * processes). Set by the player when it shares ids and by the worker
     * from its store dir before it reads them.
     */
    private static volatile File themeIdsDir;

    /** Points the themeIdsOf fallback at the shared directory. Never throws. */
    public static void setThemeIdDir(File themesDir) { themeIdsDir = themesDir; }

    /**
     * Shares resolved ids with the worker process (call on the resolving
     * thread, never the main thread). Also points this process's fallback at
     * the directory. Never throws: the share is optional.
     */
    public static void shareThemeIds(File themesDir, String metaId, int season, int episode,
            int malId, int themeEpisode) {
        try {
            if (themesDir == null || metaId == null || season < 1 || episode < 1 || malId <= 0) return;
            themeIdsDir = themesDir;
            new ThemeIdStore(themesDir).put(ThemeIdStore.key(metaId, season, episode), malId, themeEpisode);
        } catch (Throwable ignored) {
            // This process still uses the in-memory cache.
        }
    }

    /**
     * Cross-process anime hint for {@code tt...} shows: the player records whether the
     * show is anime so the {@code :oneahead} worker (whose {@code IntroSkipBridge} memory
     * cache is always empty) can start the theme loader without waiting for
     * {@code theme-ids.json}. Backed by {@code themes/anime-meta.json}
     * ({@code {metaId: true/false}}), written via a unique {@code .tmp} rename so two
     * processes never collide. Never throws; the share is optional.
     */
    public static void noteAnimeKnown(File themesDir, String metaId, boolean anime) {
        try {
            if (themesDir == null || metaId == null || metaId.isEmpty()) return;
            if (!metaId.startsWith("tt")) return;
            themesDir.mkdirs();
            File f = new File(themesDir, "anime-meta.json");
            String cur = "";
            try {
                if (f.isFile() && f.length() < 262144L)
                    cur = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            } catch (Exception ignored) { cur = ""; }
            // Minimal JSON merge: keep other keys, replace this one.
            java.util.Map<String, Boolean> map = new java.util.LinkedHashMap<String, Boolean>();
            try {
                int i = 0, n = cur.length();
                while (i < n) {
                    int k0 = cur.indexOf('"', i);
                    if (k0 < 0) break;
                    int k1 = cur.indexOf('"', k0 + 1);
                    if (k1 < 0) break;
                    String k = cur.substring(k0 + 1, k1);
                    int c = cur.indexOf(':', k1 + 1);
                    if (c < 0) break;
                    int v = c + 1;
                    while (v < n && (cur.charAt(v) == ' ' || cur.charAt(v) == '\t'
                            || cur.charAt(v) == '\n' || cur.charAt(v) == '\r')) v++;
                    boolean b;
                    if (cur.startsWith("true", v)) { b = true; v += 4; }
                    else if (cur.startsWith("false", v)) { b = false; v += 5; }
                    else { i = k1 + 1; continue; }
                    if (!k.isEmpty()) map.put(k, b);
                    i = v;
                }
            } catch (Exception ignored) { }
            map.put(metaId, anime);
            StringBuilder sb = new StringBuilder(map.size() * 24 + 2);
            sb.append('{');
            boolean first = true;
            for (java.util.Map.Entry<String, Boolean> e : map.entrySet()) {
                if (!first) sb.append(',');
                first = false;
                sb.append('"').append(e.getKey()).append("\":").append(e.getValue() ? "true" : "false");
            }
            sb.append('}');
            byte[] raw = sb.toString().getBytes("UTF-8");
            long nano = System.nanoTime();
            long tid = Thread.currentThread().getId();
            int rnd = (int) (Math.random() * 0xFFFFFF);
            File tmp = new File(themesDir, "anime-meta.json." + Long.toHexString(nano)
                    + "." + tid + "." + Integer.toHexString(rnd) + ".tmp");
            java.nio.file.Files.write(tmp.toPath(), raw);
            if (!tmp.renameTo(f)) {
                try {
                    java.io.InputStream in = new java.io.FileInputStream(tmp);
                    try {
                        java.io.OutputStream out = new java.io.FileOutputStream(f);
                        try {
                            byte[] buf = new byte[8192];
                            int r;
                            while ((r = in.read(buf)) > 0) out.write(buf, 0, r);
                        } finally { out.close(); }
                    } finally { in.close(); tmp.delete(); }
                } catch (Exception ignored) { try { tmp.delete(); } catch (Exception e2) { } }
            }
        } catch (Throwable ignored) {
            // The share is optional; playback never depends on it.
        }
    }

    /**
     * The shared anime hint for one {@code tt...} show, or null when no process has
     * recorded one yet (unknown). Reads {@code themes/anime-meta.json} written by
     * {@link #noteAnimeKnown}. Never throws.
     */
    static Boolean sharedAnimeKnown(File themesDir, String metaId) {
        try {
            if (themesDir == null || metaId == null || metaId.isEmpty()) return null;
            File f = new File(themesDir, "anime-meta.json");
            if (!f.isFile() || f.length() > 262144L) return null;
            String s = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            String key = "\"" + metaId + "\"";
            int k = s.indexOf(key);
            if (k < 0) return null;
            int c = s.indexOf(':', k + key.length());
            if (c < 0) return null;
            int v = c + 1, n = s.length();
            while (v < n && (s.charAt(v) == ' ' || s.charAt(v) == '\t'
                    || s.charAt(v) == '\n' || s.charAt(v) == '\r')) v++;
            if (s.startsWith("true", v)) return Boolean.TRUE;
            if (s.startsWith("false", v)) return Boolean.FALSE;
            return null;
        } catch (Throwable bad) {
            return null;
        }
    }

    /**
     * {MAL id, episode within that MAL entry} the intro-skip lookup chose for this
     * exact episode, or null when it has not chosen one (not anime, or not finished).
     * Read from its cache only: no search of our own, so a wrong id cannot sneak in.
     * When this process's cache is empty (the :oneahead worker), the file the
     * player process shared is read instead.
     */
    static int[] themeIdsOf(String metaId, String videoId) {
        try {
            String effMeta = (metaId != null && metaId.startsWith("tt"))
                    ? metaId : PlayingChecks.metaIdOf(videoId);
            if (effMeta == null || !effMeta.startsWith("tt")) return null;
            int season = seasonOf(videoId), episode = episodeOf(videoId);
            if (season < 1 || episode < 1) return null;
            int[] hit = null;
            try {
                hit = app.tikkamasalla.stremio.introskip.IntroSkipBridge.cachedThemeIds(effMeta, season, episode);
            } catch (Throwable ignored) {
                // No in-memory cache here: fall through to the shared file.
            }
            if (hit != null) return hit;
            int[] live = ThemeLiveStage.themeIdsFor(videoId);
            if (live != null) return live;
            File dir = themeIdsDir;
            if (dir == null) return null;
            int[] exact = new ThemeIdStore(dir).get(ThemeIdStore.key(effMeta, season, episode));
            if (exact != null) return exact;
            return sameSeasonThemeIds(dir, effMeta, season, episode);
        } catch (Throwable bad) {
            return null;
        }
    }

    /**
     * Resolves {malId, themeEpisode} from an earlier episode of the same IMDb show and season in
     * theme-ids.json when the current episode's AniSkip lookup has not finished yet. Never crosses
     * seasons (season 2+ has its own MAL entry).
     */
    private static int[] sameSeasonThemeIds(File themesDir, String metaId, int season, int episode) {
        try {
            File f = new File(themesDir, "theme-ids.json");
            if (!f.isFile() || f.length() > ThemeIdStore.MAX_BYTES) return null;
            String s = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            String prefix = "\"" + metaId + ":" + season + ":";
            int pos = 0, bestMal = 0, bestOffset = 0, bestDist = Integer.MAX_VALUE;
            while ((pos = s.indexOf(prefix, pos)) >= 0) {
                int q1 = s.indexOf('"', pos + prefix.length());
                if (q1 < 0) break;
                int refEp;
                try { refEp = Integer.parseInt(s.substring(pos + prefix.length(), q1)); }
                catch (RuntimeException bad) { pos = q1 + 1; continue; }
                pos = q1 + 1;
                int b0 = s.indexOf('[', q1), b1 = b0 < 0 ? -1 : s.indexOf(']', b0);
                if (b0 < 0 || b1 < 0) continue;
                String[] parts = s.substring(b0 + 1, b1).split(",");
                if (parts.length < 2) continue;
                int mal = Integer.parseInt(parts[0].trim()), tep = Integer.parseInt(parts[1].trim());
                if (mal <= 0 || refEp <= 0) continue;
                int dist = Math.abs(episode - refEp);
                if (dist < bestDist) { bestDist = dist; bestMal = mal; bestOffset = tep > 0 ? (tep - refEp) : 0; }
            }
            return bestMal > 0 && episode + bestOffset > 0 ? new int[]{bestMal, episode + bestOffset} : null;
        } catch (Throwable bad) { return null; }
    }

    /** Episode number for theme ranking: the MAL entry's own numbering when known. */
    static int themeEpisodeOf(String videoId, int[] themeIds) {
        if (themeIds != null && themeIds.length > 1 && themeIds[1] > 0) return themeIds[1];
        return episodeOf(videoId);
    }

    /** Episode number from the Stremio video id; 0 when it does not parse. */
    static int episodeOf(String videoId) {
        try {
            int[] se = app.tikkamasalla.stremio.introskip.StreamRanker.requestOf(videoId);
            return se == null || se.length < 2 ? 0 : Math.max(0, se[1]);
        } catch (Throwable bad) {
            return 0;
        }
    }

    /** Types the theme stage may still fill: absent from the lookup and from the audio result. */
    static List<String> missingTypes(boolean hasIntro, boolean hasCredits, Set<String> resultTypes) {
        List<String> out = new ArrayList<>();
        if (!hasIntro && (resultTypes == null || !resultTypes.contains("intro"))) out.add("intro");
        if (!hasCredits && (resultTypes == null || !resultTypes.contains("credits"))) out.add("credits");
        return out;
    }

    /**
     * CR-3 (TV 12-20, The Apothecary Diaries S3E12: 21 s of credits stored, episode 11's had 85 s): stored detector
     * credits more than CR3_MARGIN_S shorter than the show's ending song may be only a part of it, so they do not stop
     * the ending-song check. Margin from 9 anime seasons on the box: whole detector spans are 2-9 s shorter than
     * the clip, partial ones 20 s and more. CR3_TV_ED_S: a TV ending song, used before a clip is on disk.
     */
    static final double CR3_MARGIN_S = 15.0, CR3_TV_ED_S = 90.0;

    static boolean cr3Short(double creditsS, double songS) {
        return creditsS > 0 && creditsS < songS - CR3_MARGIN_S;
    }

    /** The run's own detector credits when short of a TV ending song, else null. */
    private static OneAheadResult.Segment cr3Credits(OneAheadRunner.Outcome o) {
        if (o.status == OneAheadRunner.Status.DONE && o.result != null) for (OneAheadResult.Segment s : o.result.segments)
            if ("credits".equals(s.type)) return OneAheadResult.SOURCE.equals(s.source) && cr3Short(s.end - s.start, CR3_TV_ED_S) ? s : null;
        return null;
    }

    /** Length (s) of the longest ending song on disk among this episode's candidates; the TV length when none is. */
    private static double cr3SongLen(File themesDir, String slug, OneAheadThemeStore.Show show, int ep) {
        List<OneAheadThemeMatcher.Theme> themes = new ArrayList<>();
        for (OneAheadThemeStore.Entry e : show.themes) themes.add(e.theme());
        List<OneAheadThemeMatcher.Theme> ranked = OneAheadThemeMatcher.rank(themes, ep, "ED");
        double len = 0;
        for (int i = 0; i < ranked.size() && i < OneAheadThemeMatcher.MAX_CAND; i++) {
            OneAheadThemeStore.Entry e = OneAheadThemeStore.entryFor(ranked.get(i), show.themes);
            OneAheadThemeStore.Core c = e == null ? null : cachedCore(themesDir, slug, e);
            ThemeLive.Clip t = e == null || c != null ? null : cachedClip(themesDir, slug, e);
            if (c != null) len = Math.max(len, (c.pcm.length + c.lead + c.trail) / (double) OneAheadThemeMatcher.SR);
            else if (t != null) len = Math.max(len, t.songS());
        }
        return len > 0 ? len : CR3_TV_ED_S;
    }

    private static String safeReason(Throwable t) {
        return t == null ? "none" : t.getClass().getSimpleName();
    }

    /**
     * Gap-only theme fill after the audio run. Returns the audio outcome unchanged
     * unless at least one theme segment was found and saved; then the outcome is
     * DONE with the merged result. Never throws.
     */
    public static OneAheadRunner.Outcome maybeFill(File storeDir, String videoId, String metaId, String url,
            boolean hasIntro, boolean hasCredits, long fileSize, long headHash,
            OneAheadRunner runner, OneAheadRunner.Outcome o, PlaybackGuard guard, long pace) {
        String vid = videoId == null ? "" : videoId;
        try {
            if (guard.isCancelled()) return o;
            setThemeIdDir(storeDir == null ? null : new File(storeDir, "themes"));
            String kitsu = kitsuOf(metaId, videoId);
            int[] themeIds = kitsu.isEmpty() ? themeIdsOf(metaId, videoId) : null;
            int mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
            if (kitsu.isEmpty() && mal <= 0) {
                // SP-75 P1 live-action: fetch+store published theme songs (no matching
                // yet). Anime keeps its path above and below; this branch never runs for it.
                File sp75Dir = storeDir == null ? null : new File(storeDir, "themes");
                String imdb = OneAheadSp75.imdbOf(metaId, videoId);
                if (!imdb.isEmpty() && seasonOf(videoId) >= 1 && episodeOf(videoId) > 0) {
                    ByteBudget sp75b = runner.themeBudget();
                    try {
                        OneAheadSp75.Result sp75 = OneAheadSp75.ensureForShow(sp75Dir, imdb, guard, sp75b, pace);
                        if (sp75 != null) return keepBytes(runner, vid, metaId, fileSize, headHash, o, sp75b, guard);
                    } catch (Throwable bad) {
                        log("themes skip vid=" + vid + " why=" + safeReason(bad));
                    } finally {
                        runner.themeSpent(sp75b.used());
                    }
                }
                log("themes skip vid=" + vid + " why=uncertain-show"); return o;
            }
            int ep = themeEpisodeOf(videoId, themeIds);
            if (ep <= 0) { log("themes skip vid=" + vid + " why=no-episode"); return o; }
            String reason = o.reason == null ? "" : o.reason;
            boolean audioFailed = (o.status == OneAheadRunner.Status.REFUSED && "NO_REFS".equals(reason))
                    || (o.status == OneAheadRunner.Status.NO_TIMES
                        && ("refs-lost".equals(reason) || reason.startsWith("refs-lost:")
                            || "no-segments".equals(reason)));
            if (!audioFailed && o.status != OneAheadRunner.Status.DONE) return o;
            Set<String> have = new HashSet<>();
            if (o.status == OneAheadRunner.Status.DONE && o.result != null)
                for (OneAheadResult.Segment s : o.result.segments) have.add(s.type);
            List<String> missing = missingTypes(hasIntro, hasCredits, have);
            OneAheadResult.Segment shortCr = hasCredits ? null : cr3Credits(o); // CR-3
            if (missing.isEmpty() && shortCr == null) { log("themes skip vid=" + vid + " why=nothing-missing"); return o; }
            if (!HeapGate.fits(HeapGate.FETCH_BYTES)) { log("themes skip vid=" + vid + " why=low-heap"); return o; }
            ByteBudget tb = runner.themeBudget();
            try {
                OneAheadThemeStore store = new OneAheadThemeStore(new File(storeDir, "themes"));
                String slug = kitsu.isEmpty() ? store.resolveShowFromMal(mal, guard, tb) : store.resolveShow(kitsu, guard, tb);
                if (slug.isEmpty()) { log("themes skip vid=" + vid + " why=no-show-map " + (kitsu.isEmpty() ? "mal=" + mal : "kitsu=" + kitsu)); return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard); }
                OneAheadThemeStore.Show show;
                try {
                    show = store.show(slug, guard, tb);
                } catch (Exception bad) {
                    log("themes skip vid=" + vid + " why=show-fetch-failed " + safeReason(bad));
                    return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard);
                }
                if (show.themes.isEmpty()) { log("themes skip vid=" + vid + " why=no-songs slug=" + slug); return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard); }
                if (shortCr != null && cr3Short(shortCr.end - shortCr.start, cr3SongLen(store.dir(), slug, show, ep))) missing.add("credits");
                else if (missing.isEmpty()) { log("themes skip vid=" + vid + " why=nothing-missing"); return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard); }
                else shortCr = null;
                // Only types with at least one ranked candidate are worth any episode bytes.
                List<String> workable = new ArrayList<>();
                for (String want : missing) {
                    String kind = "intro".equals(want) ? "OP" : "ED";
                    List<OneAheadThemeMatcher.Theme> themes = new ArrayList<>();
                    for (OneAheadThemeStore.Entry e : show.themes) themes.add(e.theme());
                    if (!OneAheadThemeMatcher.rank(themes, ep, kind).isEmpty()) workable.add(want);
                }
                if (workable.isEmpty()) { log("themes skip vid=" + vid + " why=no-candidates"); return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard); }
                if (guard.isCancelled()) return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard);
                Windows win;
                try {
                    win = readWindows(url, guard, tb, pace, workable.contains("intro"), workable.contains("credits"));
                } catch (DemuxException bad) {
                    log("themes skip vid=" + vid + " why=audio-failed " + bad.kind);
                    return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard);
                }
                log("themes show vid=" + vid + (kitsu.isEmpty() ? " mal=" + mal : " kitsu=" + kitsu) + " ep=" + ep + " slug=" + slug);
                if (guard.isCancelled()) return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard);
                if (!HeapGate.fits(HeapGate.DETECT_BYTES)) { log("themes skip vid=" + vid + " why=low-heap"); return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard); }
                List<OneAheadResult.Segment> added = new ArrayList<>();
                for (String want : workable) added.addAll(fillType(store, slug, show, want, ep, win, vid, guard, tb, pace, shortCr != null && "credits".equals(want)));
                String cr3Why = shortCr == null ? null : cr3Decide(vid, shortCr, added);
                if (added.isEmpty()) return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard);
                // A fresh result: the audio one is never mutated, so a failed save
                // cannot leak unsaved segments into the reported outcome.
                OneAheadResult result;
                if (o.status == OneAheadRunner.Status.DONE && o.result != null) {
                    result = new OneAheadResult(o.result.videoId, o.result.fileSize,
                            o.result.headHash, OneAheadResult.DETECTOR_VERSION);
                    result.fileDurationSec = o.result.fileDurationSec > 0
                            ? o.result.fileDurationSec : win.duration;
                    for (OneAheadResult.Segment s : o.result.segments) if (cr3Why == null || s != shortCr) result.segments.add(s);
                } else {
                    result = new OneAheadResult(vid, fileSize, headHash, OneAheadResult.DETECTOR_VERSION);
                    result.fileDurationSec = win.duration;
                }
                result.segments.addAll(added);
                try {
                    runner.results().saveMerged(result);
                } catch (java.io.IOException bad) {
                    log("themes skip vid=" + vid + " why=save-failed");
                    return keepBytes(runner, vid, metaId, fileSize, headHash, o, tb, guard);
                }
                log("themes done vid=" + vid + " segs=" + result.segments.size() + " bytes=" + tb.used());
                return new OneAheadRunner.Outcome(OneAheadRunner.Status.DONE, "ok",
                        result, o.bytesFetched + tb.used(), o.requests);
            } finally {
                runner.themeSpent(tb.used());
            }
        } catch (Throwable t) {
            log("themes skip vid=" + vid + " why=" + safeReason(t));
            return o;
        }
    }

    /**
     * The audio outcome with the theme bytes added. A REFUSED file never
     * recorded an attempt (the planner refused before marking), so spending
     * theme bytes on one converts it to NO_TIMES and records the attempt: the
     * next trigger will not re-download. A cancelled run keeps its attempt.
     */
    private static OneAheadRunner.Outcome keepBytes(OneAheadRunner runner, String vid, String showId,
            long fileSize, long headHash, OneAheadRunner.Outcome o, ByteBudget tb, PlaybackGuard guard) {
        long spent = tb.used();
        if (spent <= 0) return o;
        if (o.status == OneAheadRunner.Status.REFUSED) {
            runner.markThemed(vid, fileSize, headHash, showId);
            if (guard.isCancelled()) return o;
            return new OneAheadRunner.Outcome(OneAheadRunner.Status.NO_TIMES, "no-themes",
                    null, o.bytesFetched + spent, o.requests);
        }
        return new OneAheadRunner.Outcome(o.status, o.reason, o.result,
                o.bytesFetched + spent, o.requests);
    }

    /** Decoded episode windows at 8 kHz: head 0..360 s and tail D-300..D. */
    static final class Windows {
        final double duration;
        final float[] head, tail;
        final double tailOff;
        final boolean tailFull;
        Windows(double duration, float[] head, float[] tail, double tailOff, boolean tailFull) {
            this.duration = duration; this.head = head; this.tail = tail;
            this.tailOff = tailOff; this.tailFull = tailFull;
        }
    }

    private static final class Win implements PcmSink {
        final float[] buf;
        final double base;
        int last, contig;
        /** A decoded block landing past the contiguous prefix: the window has a hole. */
        boolean gap;
        Win(int n, double base) { buf = new float[n]; this.base = base; }
        @Override
        public void onPcm(short[] mono, int count, int sampleRate, long ptsUs) {
            int at = (int) Math.round(ptsUs / 1e6 * OneAheadThemeMatcher.SR - base * OneAheadThemeMatcher.SR);
            // 1-sample PTS rounding jitter must not freeze the contiguous prefix.
            if (at > contig + 2) gap = true;
            for (int i = 0; i < count; i++) {
                int j = at + i;
                if (j < 0 || j >= buf.length) continue;
                buf[j] = mono[i] / 32768f;
                if (j >= last) last = j + 1;
            }
            if (!gap && at <= contig + 2) contig = Math.max(contig, Math.min(at + count, buf.length));
        }
    }

    static Windows readWindows(String url, PlaybackGuard guard, ByteBudget budget, long pace,
            boolean needHead, boolean needTail) throws DemuxException {
        RangeSource source = OneAheadAndroid.source(url, guard, budget, pace);
        AudioWindowReader reader = new AudioWindowReader(source,
                OneAheadAndroid.decoders(new DemuxLog() {
                    @Override public void log(String msg) { OneAheadThemes.log(msg); }
                }), guard, budget, OneAheadThemeMatcher.SR, new DemuxLog() {
                    @Override public void log(String msg) { OneAheadThemes.log(msg); }
                });
        try {
            reader.prepare(new TrackChooser.Request(null, 0));
            double dur = reader.statedDurationSec();
            if (dur <= 0) throw new DemuxException(DemuxException.Kind.MALFORMED, "no duration");
            double headEnd = Math.min(OneAheadThemeMatcher.HEAD_S, dur);
            double tailStart = Math.max(0, dur - OneAheadThemeMatcher.TAIL_S);
            double[][] slices = needHead && needTail ? new double[][]{{0, headEnd}, {tailStart, dur}}
                    : needHead ? new double[][]{{0, headEnd}} : new double[][]{{tailStart, dur}};
            long est = reader.estimateBytes(slices);
            if (est > 0) budget.check(est);
            float[] head = new float[0];
            if (needHead) {
                Win h = new Win((int) (headEnd * OneAheadThemeMatcher.SR), 0);
                AudioWindowReader.SliceResult hr = reader.read(0, headEnd, h);
                // An ok() slice the pts check trusts; a gap would shift everything after it.
                if (!hr.ok() || h.gap) throw new DemuxException(DemuxException.Kind.MALFORMED, "untrusted head");
                head = h.buf;
            }
            float[] tail = new float[0];
            boolean tailFull = false;
            if (needTail) {
                Win t = new Win((int) ((dur - tailStart) * OneAheadThemeMatcher.SR), tailStart);
                AudioWindowReader.SliceResult tr = reader.read(tailStart, dur, t);
                tailFull = tr.ok() && !t.gap;
                if (!tailFull && t.contig < 60 * OneAheadThemeMatcher.SR)
                    throw new DemuxException(DemuxException.Kind.MALFORMED, "untrusted tail");
                tail = tailFull ? t.buf : java.util.Arrays.copyOf(t.buf, t.contig);
            }
            return new Windows(dur, head, tail, tailStart, tailFull);
        } finally {
            reader.release();
        }
    }

    /** CR-3: the found ending song against the run's short credits (the store's rule); a song that does not win leaves {@code added}. */
    static String cr3Decide(String vid, OneAheadResult.Segment held, List<OneAheadResult.Segment> added) {
        for (OneAheadResult.Segment s : new ArrayList<>(added)) {
            if (!"credits".equals(s.type)) continue;
            String why = OneAheadStores.ResultStore.songOver(held.start, held.end, s.start, s.end);
            if (why == null) added.remove(s);
            log("cr3 store vid=" + vid + " credits=" + r2(s.start) + "-" + r2(s.end) + " held=" + r2(held.start) + "-" + r2(held.end)
                    + " kept=" + (why == null ? "worker" : "theme") + " why=" + (why != null ? why : s.start < held.end && held.start < s.end ? "stored-longer" : "disagree"));
            return why;
        }
        return null;
    }

    static List<OneAheadResult.Segment> fillType(OneAheadThemeStore store, String slug,
            OneAheadThemeStore.Show show, String want, int ep, Windows win, String vid,
            PlaybackGuard guard, ByteBudget budget, long pace) {
        return fillType(store, slug, show, want, ep, win, vid, guard, budget, pace, false);
    }

    /** Ranked candidates of one type; the first loose-gate pass the trust rule accepts wins, trimmed. CR-3: with
     *  {@code wholeOnly} only a song VERIFIED WHOLE (all windows good) is given. */
    static List<OneAheadResult.Segment> fillType(OneAheadThemeStore store, String slug,
            OneAheadThemeStore.Show show, String want, int ep, Windows win, String vid,
            PlaybackGuard guard, ByteBudget budget, long pace, boolean wholeOnly) {
        List<OneAheadResult.Segment> out = new ArrayList<>();
        String kind = "intro".equals(want) ? "OP" : "ED";
        float[] epx;
        double off;
        if ("intro".equals(want)) {
            int keep = Math.max(0, win.head.length - (int) (OneAheadThemeMatcher.MASK_TAIL_OP_S * OneAheadThemeMatcher.SR));
            epx = java.util.Arrays.copyOf(win.head, keep);
            off = 0.0;
        } else {
            epx = win.tail;
            off = win.tailOff;
        }
        List<OneAheadThemeMatcher.Theme> themes = new ArrayList<>();
        for (OneAheadThemeStore.Entry e : show.themes) themes.add(e.theme());
        List<OneAheadThemeMatcher.Theme> ranked = OneAheadThemeMatcher.rank(themes, ep, kind);
        Feed feed = new Feed(store, store.dir(), slug, show, ranked, guard, budget, pace);
        Replay cands = new Replay(feed);
        Pick pk = pick(cands, epx, off, want, vid);
        int tried = pk.tried;
        // SP-276: the live matcher's rule (ThemeLiveStage.endsFarFromFileEnd; win.duration = the container's stated
        // length): a copy of the ending song ending more than ENDING_END_GAP_S before the file's end is an insert over
        // story and is refused. SP-276b: every non-touching copy of the matched song in the tail is found. Exactly one
        // near copy is delivered. Two or more near copies cannot be told apart (insert + ending, or ending + a
        // post-credits scene over the melody): nothing is delivered (this path has no button-only form). With none,
        // the tail after the last copy is searched again with the candidates already loaded (no refetch).
        while ("credits".equals(want) && !feed.stopped && pk.span != null) {
            List<double[]> near = new ArrayList<>(), all = copiesOf(pk, epx, off, win.duration, want, vid);
            for (double[] c : all) {
                if (!ThemeLiveStage.endsFarFromFileEnd(win.duration, Math.min(win.duration, c[1]))) near.add(c);
                else log("themes " + want + " vid=" + vid + " tried=" + tried + " pass " + pk.base
                        + " refused why=ends-far-from-file-end at=" + r2(c[0]) + "-" + r2(c[1]));
            }
            if (near.size() == 1) { pk.span = near.get(0); break; }
            if (near.size() > 1) {
                log("themes " + want + " vid=" + vid + " tried=" + tried + " pass " + pk.base + " refused why=two-copies-near-end at=" + r2(near.get(0)[0])
                        + "-" + r2(near.get(0)[1]) + " later=" + r2(near.get(near.size() - 1)[0]) + "-" + r2(near.get(near.size() - 1)[1]));
                // binding for the file: ThemeLiveStage closes its ending side on it (endingHeld), no automatic skip
                if (!writeHeld(store.dir(), vid, win.duration)) log("themes " + want + " vid=" + vid + " hold-write-failed");
                return out;
            }
            int cut = (int) Math.ceil((all.get(all.size() - 1)[1] - off) * OneAheadThemeMatcher.SR); // copies do not overlap
            if (cut <= 0 || cut >= epx.length) { pk = new Pick(); break; }
            epx = java.util.Arrays.copyOfRange(epx, cut, epx.length);
            off += cut / (double) OneAheadThemeMatcher.SR;
            cands.at = 0;
            pk = pick(cands, epx, off, want, vid);
            tried += pk.tried;
        }
        if (feed.stopped) return out;
        if (pk.span == null) {
            log("themes " + want + " vid=" + vid + " tried=" + tried + " fail"
                    + (pk.best == null ? "" : " lag=" + pk.best.lagNcc + " med=" + pk.best.median + " hi=" + pk.best.hiN));
            return out;
        }
        if (wholeOnly && !(pk.span[2] > 0)) { log("themes " + want + " vid=" + vid + " refused why=not-whole"); return out; }
        OneAheadThemeMatcher.Match best = pk.m;
        String bestBase = pk.base;
        double[] te = OneAheadThemeMatcher.trimmed(
                Math.max(0.0, pk.span[0]), Math.min(win.duration, pk.span[1]));
        if (te == null) {
            log("themes " + want + " vid=" + vid + " tried=" + tried + " pass " + bestBase
                    + " dropped-after-trim lag=" + best.lagNcc + " med=" + best.median + " hi=" + best.hiN);
            return out;
        }
        out.add(new OneAheadResult.Segment(want, te[0], te[1], false, OneAheadResult.THEME));
        // SP-276d: only a delivered ending of this file (its length matches the marker's) lifts an older two-copies verdict
        if ("credits".equals(want) && heldState(store.dir(), vid, win.duration) > 0 && heldFile(store.dir(), vid).delete())
            log("themes " + want + " vid=" + vid + " hold-cleared");
        log("themes " + want + " vid=" + vid + " tried=" + tried + " pass " + bestBase
                + " lag=" + best.lagNcc + " med=" + best.median + " hi=" + best.hiN
                + " edges=" + te[0] + "-" + te[1]);
        return out;
    }

    /** One candidate recording: its log base and decoded core, with lazy per-speed prepared arrays. */
    static final class Cand {
        final String base;
        final OneAheadThemeStore.Core core;
        private final ThemeLive.Clip clip;
        private final float[][] th = new float[OneAheadThemeMatcher.SPEEDS.length][];
        private final float[][] thp = new float[OneAheadThemeMatcher.SPEEDS.length][];
        Cand(String base, OneAheadThemeStore.Core core) { this.base = base; this.core = core; this.clip = null; }
        Cand(String base, ThemeLive.Clip clip) {
            this.base = base;
            this.clip = clip;
            float[] c0 = clip == null ? null : clip.thp(0);
            this.core = c0 == null ? null : new OneAheadThemeStore.Core(c0, clip.lead, clip.trail);
            if (c0 != null) {
                this.th[0] = c0;
                this.thp[0] = c0;
            }
        }
        synchronized float[] th(int k) {
            if (k < 0 || k >= OneAheadThemeMatcher.SPEEDS.length) return null;
            if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) return null;
            if (th[k] == null && clip != null) th[k] = clip.thp(k);
            if (th[k] == null && core != null && core.pcm != null)
                th[k] = OneAheadThemeMatcher.resample(core.pcm, OneAheadThemeMatcher.SPEEDS[k]);
            return th[k];
        }
        synchronized float[] thp(int k) {
            if (thp[k] == null && clip != null) thp[k] = clip.thp(k);
            if (thp[k] == null) {
                float[] r = th(k);
                if (r != null) thp[k] = OneAheadThemeMatcher.prep(r);
            }
            return thp[k];
        }

        /** SP-276b: drops the per-speed arrays of a core-backed candidate (rebuilt from the core on the next use). */
        synchronized void shed() {
            if (clip != null) return;
            java.util.Arrays.fill(th, null);
            java.util.Arrays.fill(thp, null);
            java.util.Arrays.fill(feat, null);
        }

        private final ThemeCoarse.Feats[] feat = new ThemeCoarse.Feats[OneAheadThemeMatcher.SPEEDS.length];

        /**
         * SP-23b band-energy clip features from the exact per-speed raw audio (E: log +
         * per-frame mean + temporal centering, no prep FFT). Exact per speed (not
         * interpolated): pinned f4-2 needs divergent thp lengths to resolve to own audio.
         */
        synchronized ThemeCoarse.Feats coarseFeat(int k) {
            if (k < 0 || k >= feat.length) return null;
            if (feat[k] == null) {
                float[] r = th(k);
                if (r != null) feat[k] = ThemeCoarse.featsRaw(r);
            }
            return feat[k];
        }
    }

    /** Candidates in rank order; next() is null when the list or the cap is spent. */
    interface Cands { Cand next(); }

    /** Result of the walk: the first trusted pass (span set) or the best failed match. */
    static final class Pick {
        OneAheadThemeMatcher.Match m, best;
        Cand c;
        String base;
        double[] span;
        int tried;
    }

    /** Per-source pace when a clip races its mirrors: the caller pace split across the capped race. */
    static long perPace(OneAheadThemeStore.Entry entry, long pace) {
        int total = 1;
        if (entry != null && entry.mirrors != null) {
            for (String m : entry.mirrors) {
                if (m == null || m.isEmpty() || m.equals(entry.audio)) continue;
                total++;
                if (total >= OneAheadThemeStore.MAX_RACE_MIRRORS) break;
            }
        }
        return Math.max(512_000L, pace / Math.min(total, OneAheadThemeStore.MAX_RACE_MIRRORS));
    }

    /** Loads the ranked candidates one by one (cap MAX_CAND); stopped = cancelled, budget or heap gone. */
    private static final class Feed implements Cands {
        final OneAheadThemeStore store;
        final File themesDir;
        final String slug;
        final OneAheadThemeStore.Show show;
        final List<OneAheadThemeMatcher.Theme> ranked;
        final PlaybackGuard guard;
        final ByteBudget budget;
        final long pace;
        final Set<String> heard = new HashSet<>();
        int i, tried;
        boolean stopped;
        Feed(OneAheadThemeStore store, String slug, OneAheadThemeStore.Show show,
                List<OneAheadThemeMatcher.Theme> ranked, PlaybackGuard guard, ByteBudget budget, long pace) {
            this(store, null, slug, show, ranked, guard, budget, pace);
        }
        Feed(OneAheadThemeStore store, File themesDir, String slug, OneAheadThemeStore.Show show,
                List<OneAheadThemeMatcher.Theme> ranked, PlaybackGuard guard, ByteBudget budget, long pace) {
            this.store = store; this.themesDir = themesDir; this.slug = slug; this.show = show;
            this.ranked = ranked; this.guard = guard; this.budget = budget; this.pace = pace;
        }
        boolean hasMore() { return !stopped && i < ranked.size() && tried < OneAheadThemeMatcher.MAX_CAND; }
        @Override
        public Cand next() {
            long nextStartMs = System.currentTimeMillis();
            while (hasMore()) {
                if (guard.isCancelled() || !HeapGate.fits(HeapGate.DETECT_BYTES)) {
                    if (guard.isCancelled()) log("cancel seen in=theme after_ms=" + Math.max(0L, System.currentTimeMillis() - nextStartMs));
                    stopped = true;
                    break;
                }
                OneAheadThemeMatcher.Theme t = ranked.get(i++);
                OneAheadThemeStore.Entry entry = OneAheadThemeStore.entryFor(t, show.themes);
                if (entry == null) continue;
                // Two entries can share one recording (odd/even episode splits): match it once.
                if (!heard.add(entry.audio)) continue;
                tried++;
                String id = slug + "-" + t.slug;
                try {
                    OneAheadThemeStore.Core core = themesDir == null ? null : cachedCore(themesDir, slug, entry);
                    if (core != null) return new Cand(id, core);
                    ThemeLive.Clip clip = themesDir == null ? null : cachedClip(themesDir, slug, entry);
                    if (clip != null) return new Cand(id, clip);
                    if (themesDir != null) {
                        // SP-25: brief dedup wait only (a concurrent loader's fresh file
                        // lands in ~500 ms when cached): past this our own mirror race
                        // fetches instead of queueing ~30 s behind another job.
                        long waitUntil = System.currentTimeMillis() + 3_000L;
                        while (OneAheadThemeStore.hasInflightOgg(themesDir, id)
                                && System.currentTimeMillis() < waitUntil && !guard.isCancelled()) {
                            try { Thread.sleep(50L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                        }
                        core = cachedCore(themesDir, slug, entry);
                        if (core != null) return new Cand(id, core);
                        clip = cachedClip(themesDir, slug, entry);
                        if (clip != null) return new Cand(id, clip);
                    }
                    RangeSource ogg = OneAheadAndroid.source(entry.audio, guard, budget, perPace(entry, pace));
                    core = store.core(slug, entry, ogg, budget, guard, pace);
                    if (core != null) return new Cand(id, core);
                } catch (DemuxException bad) {
                    if (bad.kind == DemuxException.Kind.CANCELLED || bad.kind == DemuxException.Kind.BUDGET) stopped = true;
                } catch (Exception bad) {
                    // next candidate (or live stage just finished writing .tfp)
                }
                if (themesDir != null) {
                    ThemeLive.Clip clip = cachedClip(themesDir, slug, entry);
                    if (clip != null) return new Cand(id, clip);
                    OneAheadThemeStore.Core core = cachedCore(themesDir, slug, entry);
                    if (core != null) return new Cand(id, core);
                }
            }
            return null;
        }
    }

    /**
     * Walks the candidates in order: the first loose-gate pass the trust rule accepts wins; a pass
     * the rule rejects goes on to the next candidate.
     */
    static Pick pick(Cands feed, float[] epx, double off, String want, String vid) {
        Pick p = new Pick();
        for (Cand c; (c = feed.next()) != null; ) {
            p.tried++;
            OneAheadThemeMatcher.Match m = matchCandEpx(c, epx, off, "credits".equals(want));
            if (p.best == null || m.lagNcc > p.best.lagNcc) p.best = m;
            if (!m.pass) continue;
            double[] span = trusted(m, epx, off, c.core, c.base, want, vid);
            if (span != null) { p.m = m; p.c = c; p.base = c.base; p.span = span; break; }
        }
        return p;
    }

    /** SP-276b: pk's copy plus every further trusted copy that could end within ENDING_END_GAP_S of the file's end, in
     *  file order. The further copies are the peaks pk's own whole-tail correlation already found (Match.peaks): a peak
     *  under the loose gate or too far from the end costs nothing; a candidate one costs one prep and one trust check,
     *  no new correlation, no read and no fetch. */
    static List<double[]> copiesOf(Pick pk, float[] epx, double off, double fileEnd, String want, String vid) {
        List<double[]> out = new ArrayList<>(java.util.Collections.singletonList(pk.span));
        double[] pe = pk.m.peaks;
        float[] thp = pk.c.thp(pk.m.speedK), epp = null;
        double trailS = pk.c.core == null ? 0 : pk.c.core.trail / (double) OneAheadThemeMatcher.SR / pk.m.speed;
        for (int p = 3; pe != null && thp != null && p + 1 < pe.length; p += 2) {
            if (Double.isNaN(pe[p]) || pe[p + 1] < OneAheadThemeMatcher.LOOSE_LAG) continue;
            double end = off + (thp.length - pe[p]) / OneAheadThemeMatcher.SR + trailS;
            if (ThemeLiveStage.endsFarFromFileEnd(fileEnd, Math.min(fileEnd, end))) continue; // far: the refusal loop's case
            if (epp == null) epp = OneAheadThemeMatcher.prep(epx);
            OneAheadThemeMatcher.Match m = matchCandEpp(pk.c, epp, off, true, new double[]{pe[p], pe[p + 1], pk.m.speedK});
            double[] s = m.pass ? trusted(m, epx, off, pk.c.core, pk.c.base, want, vid) : null;
            if (s != null) out.add(s);
        }
        out.sort((x, y) -> Double.compare(x[0], y[0]));
        return out;
    }

    /** SP-276b: the job's two-copies verdict for one file, read by ThemeLiveStage in the player process (same themes dir). */
    static File heldFile(File themesDir, String vid) {
        return new File(themesDir, "ending-held-" + vid.replaceAll("[^A-Za-z0-9._-]", "_"));
    }

    /** True when the job found two copies near the end of this file (same video, stated length within 2 s). */
    public static boolean endingHeld(File storeDir, String vid, double durSec) {
        return heldState(new File(storeDir, "themes"), vid, durSec) > 0;
    }

    /** SP-276d: 1 held for this length, 0 not (no marker, or another length), -1 a marker that cannot be read. */
    static int heldState(File themesDir, String vid, double durSec) {
        File f = heldFile(themesDir, vid);
        if (!f.isFile()) return 0;
        try {
            return OneAheadShow.durationOk(Double.parseDouble(new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8").trim()), durSec) ? 1 : 0;
        } catch (Throwable bad) {
            return -1;
        }
    }

    /** SP-276d: the atomic step of writeHeld (a seam: the self-test makes it fail to exercise the plain-move fallback). */
    interface HeldMove { void move(java.nio.file.Path from, java.nio.file.Path to) throws java.io.IOException; }
    static HeldMove heldAtomicMove = (a, b) -> java.nio.file.Files.move(a, b,
            java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);

    /** SP-276d: the verdict is written whole: a temporary file moved over the marker, atomically or else by a plain
     *  replace; the temporary file never stays. False only when both moves (or the write) failed. */
    static boolean writeHeld(File themesDir, String vid, double durSec) {
        File held = heldFile(themesDir, vid), tmp = new File(themesDir, held.getName() + ".tmp");
        try {
            java.nio.file.Files.write(tmp.toPath(), String.valueOf(durSec).getBytes("UTF-8"));
            try {
                heldAtomicMove.move(tmp.toPath(), held.toPath());
            } catch (java.io.IOException | UnsupportedOperationException atomicFailed) {
                java.nio.file.Files.move(tmp.toPath(), held.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (Throwable bad) {
            return false;
        } finally {
            tmp.delete();
        }
    }

    private static double r2(double v) { return Math.round(v * 100) / 100.0; }

    /** SP-276 (F1): candidates already loaded, served again in rank order (at = 0) before the feed's untried ones. */
    static final class Replay implements Cands {
        final Cands src; final List<Cand> got = new ArrayList<>(); int at;
        Replay(Cands src) { this.src = src; }
        @Override public Cand next() {
            if (at > 0 && at <= got.size()) got.get(at - 1).shed(); // pick asks again only when the last one failed
            if (at < got.size()) return got.get(at++);
            Cand c = src.next();
            if (c != null) { got.add(c); at++; }
            return c;
        }
    }

    /**
     * Window trust rule on a loose-gate pass: whole-song edges only when every 10 s window of the
     * song matches, else the longest unbroken good block, else nothing. Returns raw {start, end}
     * plus 1 when the whole song matched (else 0), or null; logs which case applied.
     */
    static double[] trusted(OneAheadThemeMatcher.Match best, float[] epx, double off,
            OneAheadThemeStore.Core core, String base, String want, String vid) {
        ThemeLive.Trust t = ThemeLive.trust(best, epx, off, core.pcm, core.lead);
        String tag = "themes " + want + " vid=" + vid + " " + base + " trust=" + t.kase
                + " minWin=" + Math.round(t.minWin * 100) / 100.0;
        if (t.rejected()) {
            log(tag + " block=" + t.blockWins + "/" + t.wins + " no-trusted-span");
            return null;
        }
        if ("trimmed".equals(t.kase))
            log(tag + " trimmed to block " + Math.round(t.startS * 10) / 10.0 + "-" + Math.round(t.endS * 10) / 10.0
                    + " (" + t.blockWins + "/" + t.wins + " windows)");
        else log(tag + " all windows good (" + t.wins + ")");
        return new double[]{t.startS, t.endS, "all-good".equals(t.kase) ? 1 : 0};
    }

    private static boolean animeKnown(String metaId) {
        if (metaId == null || !metaId.startsWith("tt")) return false;
        try {
            return app.tikkamasalla.stremio.introskip.IntroSkipBridge.themeAnimeKnown(metaId);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** True when this episode has a known anime id (Kitsu or resolved MAL) and episode number for theme lookup. */
    public static boolean fastThemeReady(File storeDir, String metaId, String videoId) {
        return fastThemeReady(storeDir, metaId, videoId, 1_500L);
    }

    /**
     * Same check with a bounded wait for a still-resolving cross-process lookup. Decision paths
     * (the player poll in {@link OneAheadTrigger}, the fast pass in {@link OneAheadRunner}) pass
     * {@code 0}: an unknown show is fast-{@code false} there, never a UI-thread sleep and never a
     * fast-pass stall. Background callers may pass a positive budget to see a marker the player
     * process shares a moment later. Never throws.
     */
    public static boolean fastThemeReady(File storeDir, String metaId, String videoId, long maxWaitMs) {
        try {
            File themesDir = storeDir == null ? null : new File(storeDir, "themes");
            if (storeDir != null) setThemeIdDir(themesDir);
            String effMeta = (metaId != null && (metaId.startsWith("kitsu:") || metaId.startsWith("tt")))
                    ? metaId : PlayingChecks.metaIdOf(videoId);
            String kitsu = kitsuOf(effMeta, videoId);
            int[] themeIds = kitsu.isEmpty() ? themeIdsOf(effMeta, videoId) : null;
            int mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
            if (!kitsu.isEmpty()) return themeEpisodeOf(videoId, themeIds) > 0;
            if (mal > 0) return themeEpisodeOf(videoId, themeIds) > 0;
            // tt path with no resolved MAL: shared cross-process hint first (proven
            // anime keeps the anime path; the stored clip below is non-anime only).
            Boolean shared = sharedAnimeKnown(themesDir, effMeta);
            if (Boolean.TRUE.equals(shared))
                return seasonOf(videoId) >= 1 && episodeOf(videoId) >= 1;
            // SP-20: a non-anime show with a validated stored clip of earlier episodes
            // uses that audio; episode-gated like the anime branches above, and never
            // for a proven-anime show (which retries its song lookup instead).
            if (themeEpisodeOf(videoId, themeIds) > 0
                    && !animeKnown(effMeta)
                    && OneAheadStoredClip.cachedFileReady(storeDir, videoId)) return true;
            if (Boolean.FALSE.equals(shared)) return false;
            // Unknown: on a tt...:S:E id with a themes dir, poll briefly for the player
            // process sharing theme-ids.json or anime-meta.json (player resolves ~1 s later).
            // Never on the main thread: the UI must not sleep for a worker lookup.
            boolean onMain = false;
            try {
                android.os.Looper ml = android.os.Looper.getMainLooper();
                onMain = ml != null && android.os.Looper.myLooper() == ml;
            } catch (Throwable ignored) { }
            boolean pollable = effMeta != null && effMeta.startsWith("tt") && videoId != null
                    && videoId.startsWith("tt") && themesDir != null && themesDir.isDirectory()
                    && seasonOf(videoId) >= 1 && episodeOf(videoId) >= 1;
            if (pollable && !onMain && maxWaitMs > 0) {
                long deadline = System.currentTimeMillis() + maxWaitMs;
                while (System.currentTimeMillis() < deadline) {
                    try { Thread.sleep(50L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                    try { themeIds = themeIdsOf(effMeta, videoId); } catch (Throwable ignored) { }
                    mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
                    if (mal > 0) return themeEpisodeOf(videoId, themeIds) > 0;
                    try { shared = sharedAnimeKnown(themesDir, effMeta); } catch (Throwable ignored) { }
                    if (Boolean.FALSE.equals(shared)) return false;
                    if (Boolean.TRUE.equals(shared)) return true;
                }
            }
            return seasonOf(videoId) >= 1 && episodeOf(videoId) >= 1 && animeKnown(effMeta);
        } catch (Throwable bad) {
            return false;
        }
    }

    /**
     * True when at least one ranked OP theme song for this episode is already stored on disk
     * ({@code .tfp} clip or {@code .f32}+{@code .json} core). Pure local file check: no network,
     * no decoding, no sleeps, never throws.
     */
    public static boolean hasStoredTheme(File storeDir, String metaId, String videoId) {
        try {
            if (storeDir == null || videoId == null || videoId.isEmpty()) return false;
            File themesDir = new File(storeDir, "themes");
            if (!themesDir.isDirectory()) return false;
            setThemeIdDir(themesDir);
            String effMeta = (metaId != null && (metaId.startsWith("kitsu:") || metaId.startsWith("tt")))
                    ? metaId : PlayingChecks.metaIdOf(videoId);
            String kitsu = kitsuOf(effMeta, videoId);
            int[] themeIds = kitsu.isEmpty() ? themeIdsOf(effMeta, videoId) : null;
            int mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
            if (kitsu.isEmpty() && mal <= 0) return false;
            int ep = themeEpisodeOf(videoId, themeIds);
            if (ep <= 0) return false;
            String slug = cachedSlug(themesDir, kitsu.isEmpty() ? "mal:" + mal : "kitsu:" + kitsu);
            if (slug.isEmpty()) return false;
            OneAheadThemeStore.Show show = cachedShow(themesDir, slug);
            if (show == null || show.themes.isEmpty()) return false;
            List<OneAheadThemeMatcher.Theme> themes = new ArrayList<>();
            for (OneAheadThemeStore.Entry e : show.themes) themes.add(e.theme());
            int checked = 0;
            for (OneAheadThemeMatcher.Theme t : OneAheadThemeMatcher.rank(themes, ep, "OP")) {
                if (checked >= OneAheadThemeMatcher.MAX_CAND) break;
                OneAheadThemeStore.Entry entry = OneAheadThemeStore.entryFor(t, show.themes);
                if (entry == null) continue;
                checked++;
                String base = slug + "-" + entry.slug;
                File tfp = new File(themesDir, base + ".tfp");
                if (tfp.isFile() && tfp.length() > 0) return true;
                File f32 = new File(themesDir, base + ".f32");
                File meta = new File(themesDir, base + ".json");
                if (f32.isFile() && f32.length() > 0 && meta.isFile() && meta.length() > 0) return true;
            }
            return false;
        } catch (Throwable bad) {
            return false;
        }
    }

    private static String jsonVal(String s, String key) {
        if (s == null) return null;
        int k = s.indexOf("\"" + key + "\"");
        int c = k < 0 ? -1 : s.indexOf(':', k + key.length() + 2);
        if (c < 0) return null;
        int i = c + 1, n = s.length();
        while (i < n && s.charAt(i) <= ' ') i++;
        if (i >= n) return null;
        if (s.charAt(i) == '"') {
            StringBuilder sb = new StringBuilder();
            for (int p = i + 1; p < n; p++) {
                char ch = s.charAt(p);
                if (ch == '\\') {
                    if (++p >= n) return null;
                    char esc = s.charAt(p);
                    if (esc == 'n') sb.append('\n');
                    else if (esc == 'r') sb.append('\r');
                    else if (esc == 't') sb.append('\t');
                    else sb.append(esc);
                } else if (ch == '"') {
                    return sb.toString();
                } else {
                    sb.append(ch);
                }
            }
            return null;
        }
        int j = i + (s.charAt(i) == '-' ? 1 : 0);
        while (j < n && s.charAt(j) >= '0' && s.charAt(j) <= '9') j++;
        return j > i && (s.charAt(i) != '-' || j > i + 1) ? s.substring(i, j) : null;
    }

    private static int jsonInt(String s, String key, int def) {
        String v = jsonVal(s, key);
        if (v == null) return def;
        try { return Integer.parseInt(v); } catch (RuntimeException bad) { return def; }
    }

    private static List<String> jsonStrList(String s, String key) {
        if (s == null) return java.util.Collections.emptyList();
        int k = s.indexOf("\"" + key + "\"");
        int a0 = k < 0 ? -1 : s.indexOf('[', k + key.length() + 2);
        int a1 = a0 < 0 ? -1 : s.indexOf(']', a0);
        if (a1 < 0) return java.util.Collections.emptyList();
        List<String> out = new ArrayList<>();
        String sub = s.substring(a0 + 1, a1);
        for (int p = 0; ; ) {
            int q = sub.indexOf('"', p);
            if (q < 0) break;
            String v = jsonVal("{\"v\":" + sub.substring(q) + "}", "v");
            if (v == null) break;
            if (!v.isEmpty()) out.add(v);
            int next = q + 1;
            while (next < sub.length() && (sub.charAt(next) != '"' || sub.charAt(next - 1) == '\\')) next++;
            p = next + 1;
        }
        return out;
    }

    private static String cachedSlug(File themesDir, String key) {
        try {
            File f = new File(themesDir, "ids.json");
            if (!f.isFile()) return "";
            String s = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            int k = s.indexOf("\"" + key + "\""), b0 = k < 0 ? -1 : s.indexOf('{', k);
            int b1 = b0 < 0 ? -1 : s.indexOf('}', b0);
            String slug = b1 < 0 ? null : jsonVal(s.substring(b0, b1 + 1), "slug");
            return slug == null ? "" : slug;
        } catch (Throwable bad) { return ""; }
    }

    private static OneAheadThemeStore.Show cachedShow(File themesDir, String slug) {
        try {
            File f = new File(themesDir, slug + ".manifest.json");
            if (!f.isFile()) return null;
            String s = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            int tKey = s.indexOf("\"themes\""), a0 = tKey < 0 ? -1 : s.indexOf('[', tKey);
            int a1 = a0 < 0 ? -1 : s.lastIndexOf(']');
            if (a1 < a0) return null;
            List<OneAheadThemeStore.Entry> list = new ArrayList<>();
            for (int i = a0 + 1; ; ) {
                int o0 = s.indexOf('{', i), o1 = o0 < 0 ? -1 : s.indexOf('}', o0);
                if (o0 < 0 || o1 < 0 || o1 > a1) break;
                String obj = s.substring(o0, o1 + 1);
                int seq = jsonInt(obj, "sequence", Integer.MIN_VALUE);
                String type = jsonVal(obj, "type"), eslug = jsonVal(obj, "slug"), audio = jsonVal(obj, "audio");
                list.add(new OneAheadThemeStore.Entry(type == null ? "" : type,
                        seq == Integer.MIN_VALUE ? null : Integer.valueOf(seq),
                        eslug == null ? "" : eslug, jsonVal(obj, "episodes"), audio == null ? "" : audio,
                        jsonStrList(obj, "mirrors")));
                i = o1 + 1;
            }
            String outside = (tKey > 0 ? s.substring(0, tKey) : "") + (a1 + 1 < s.length() ? s.substring(a1 + 1) : "");
            String name = jsonVal(outside, "name");
            return new OneAheadThemeStore.Show(slug, name == null ? "" : name, list);
        } catch (Throwable bad) { return null; }
    }

    static OneAheadThemeStore.Core cachedCore(File themesDir, String slug, OneAheadThemeStore.Entry t) {
        try {
            File f32 = new File(themesDir, slug + "-" + t.slug + ".f32");
            File meta = new File(themesDir, slug + "-" + t.slug + ".json");
            if (!f32.isFile() || !meta.isFile()) return null;
            String m = new String(java.nio.file.Files.readAllBytes(meta.toPath()), "UTF-8");
            int coreLen = jsonInt(m, "core", -1), lead = jsonInt(m, "lead", -1), trail = jsonInt(m, "trail", -1);
            byte[] raw = java.nio.file.Files.readAllBytes(f32.toPath());
            if (coreLen <= 0 || lead < 0 || trail < 0 || raw.length != coreLen * 4) return null;
            float[] pcm = new float[coreLen];
            java.nio.ByteBuffer.wrap(raw).order(java.nio.ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(pcm);
            return new OneAheadThemeStore.Core(pcm, lead, trail);
        } catch (Throwable bad) { return null; }
    }

    /** Reads the live stage's quantized fingerprint cache (<slug>-<entry>.tfp) when present. */
    static ThemeLive.Clip cachedClip(File themesDir, String slug, OneAheadThemeStore.Entry t) {
        try {
            if (themesDir == null || t == null) return null;
            String id = slug + "-" + t.slug;
            return OneAheadThemeStore.readClip(new File(themesDir, id + ".tfp"), id);
        } catch (Throwable bad) { return null; }
    }

    /**
     * Background loader for fast-pass opening theme clips: resolves the show and loads ranked OP
     * candidates one by one on its own normal-priority thread without waiting on the playback
     * governor, pausing after the best-ranked clip until the matcher asks for a fallback candidate.
     */
    static final class IntroLoader implements Runnable {
        private final File storeDir;
        private final String metaId, videoId;
        private final PlaybackGuard baseGuard;
        private final ByteBudget budget;
        private final long pace;
        private final Cands customFeed;
        private final List<Cand> ready = new ArrayList<>();
        private int wanted = 1;
        private boolean done, closed, prepping;
        private int fetchSeq, slowFetchSeq = -1;
        private Thread thread;

        IntroLoader(File storeDir, String metaId, String videoId,
                PlaybackGuard baseGuard, ByteBudget budget, long pace, Cands customFeed) {
            this.storeDir = storeDir; this.metaId = metaId; this.videoId = videoId;
            this.baseGuard = baseGuard; this.budget = budget; this.pace = pace;
            this.customFeed = customFeed;
        }

        IntroLoader start() {
            thread = new Thread(this, "fast-intro-theme");
            thread.setDaemon(true);
            thread.setPriority(Thread.NORM_PRIORITY);
            thread.start();
            return this;
        }

        boolean isAlive() { Thread t = thread; return t != null && t.isAlive(); }

        synchronized boolean hasPending(int nextCi) { return nextCi < ready.size() || (!done && !closed); }

        synchronized void requestUpTo(int maxCand) {
            if (maxCand > wanted) { wanted = maxCand; notifyAll(); }
        }

        /** Non-blocking read-only snapshot of already-decoded candidates from {@code fromIdx} (never bumps wanted). */
        synchronized List<Cand> readyFrom(int fromIdx, int maxCand) {
            int end = Math.min(ready.size(), maxCand);
            if (fromIdx < 0 || fromIdx >= end) return java.util.Collections.emptyList();
            return new ArrayList<>(ready.subList(fromIdx, end));
        }

        @Override
        public void run() {
            try {
                final PlaybackGuard g = new PlaybackGuard() {
                    @Override public boolean shouldPause() { return false; }
                    @Override public boolean isCancelled() {
                        synchronized (IntroLoader.this) { if (closed) return true; }
                        return baseGuard != null && baseGuard.isCancelled();
                    }
                };
                Cands feed = customFeed != null ? customFeed : openIntroFeed(g);
                if (feed == null) {
                    if (g.isCancelled()) log("cancel seen in=theme after_ms=0");
                    return;
                }
                long themeStartMs = System.currentTimeMillis();
                for (;;) {
                    synchronized (this) {
                        while (!closed && ready.size() >= wanted) {
                            try { wait(); } catch (InterruptedException e) { closed = true; break; }
                        }
                        if (closed) break;
                        fetchSeq++;
                    }
                    if (g.isCancelled()) {
                        log("cancel seen in=theme after_ms=" + Math.max(0L, System.currentTimeMillis() - themeStartMs));
                        break;
                    }
                    Cand c = feed.next();
                    if (c == null || g.isCancelled()) {
                        if (g.isCancelled()) log("cancel seen in=theme after_ms=" + Math.max(0L, System.currentTimeMillis() - themeStartMs));
                        break;
                    }
                    synchronized (this) { prepping = true; notifyAll(); }
                    c.thp(0);
                    c.coarseFeat(0);
                    boolean more = !(feed instanceof Feed) || ((Feed) feed).hasMore();
                    synchronized (this) {
                        prepping = false;
                        if (closed) break;
                        ready.add(c);
                        if (!more) done = true;
                        notifyAll();
                        if (!more) break;
                    }
                }
            } catch (Throwable ignored) {
                // Fast theme lookup is optional.
            } finally {
                synchronized (this) { prepping = false; done = true; notifyAll(); }
            }
        }

        private Cands openIntroFeed(PlaybackGuard g) throws Exception {
            if (storeDir == null || videoId == null || videoId.isEmpty() || g.isCancelled()) return null;
            File themesDir = new File(storeDir, "themes");
            setThemeIdDir(themesDir);
            String effMeta = (metaId != null && (metaId.startsWith("kitsu:") || metaId.startsWith("tt")))
                    ? metaId : PlayingChecks.metaIdOf(videoId);
            String kitsu = kitsuOf(effMeta, videoId);
            int[] themeIds = kitsu.isEmpty() ? themeIdsOf(effMeta, videoId) : null;
            int mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
            if (kitsu.isEmpty() && mal <= 0
                    && (animeKnown(effMeta) || Boolean.TRUE.equals(sharedAnimeKnown(themesDir, effMeta)))) {
                long waitUntil = System.currentTimeMillis() + 6_000L;
                while (mal <= 0 && System.currentTimeMillis() < waitUntil && !g.isCancelled()) {
                    try { Thread.sleep(50L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                    themeIds = themeIdsOf(effMeta, videoId);
                    mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
                }
            }
            if (kitsu.isEmpty() && mal <= 0) {
                // A show proven anime but still awaiting its MAL id retries the proper
                // song lookup later; it never takes the detector-seeded stored clip.
                if (animeKnown(effMeta) || Boolean.TRUE.equals(sharedAnimeKnown(themesDir, effMeta)))
                    return null;
                // Fast-pass gates, like the anime path below: no episode, a cancelled
                // prep, or a tight heap means no feed (the show keeps today's
                // not-anime behaviour for this episode).
                if (episodeOf(videoId) <= 0 || g.isCancelled()
                        || !HeapGate.fits(HeapGate.DETECT_BYTES)) return null;
                // SP-20: no anime ids: a clip cut from the season's stored intros, if any.
                Cands stored = OneAheadStoredClip.feed(storeDir, videoId);
                return stored;
            }
            int ep = themeEpisodeOf(videoId, themeIds);
            if (ep <= 0 || !HeapGate.fits(HeapGate.FETCH_BYTES)) return null;
            OneAheadThemeStore store = new OneAheadThemeStore(themesDir);
            String slug = cachedSlug(themesDir, kitsu.isEmpty() ? "mal:" + mal : "kitsu:" + kitsu);
            if (slug.isEmpty()) {
                slug = kitsu.isEmpty() ? store.resolveShowFromMal(mal, g, budget) : store.resolveShow(kitsu, g, budget);
            }
            if (slug.isEmpty() || g.isCancelled()) return null;
            OneAheadThemeStore.Show show = cachedShow(themesDir, slug);
            if (show == null) show = store.show(slug, g, budget);
            if (show == null || show.themes.isEmpty()) return null;
            List<OneAheadThemeMatcher.Theme> themes = new ArrayList<>();
            for (OneAheadThemeStore.Entry e : show.themes) themes.add(e.theme());
            List<OneAheadThemeMatcher.Theme> ranked = OneAheadThemeMatcher.rank(themes, ep, "OP");
            return ranked.isEmpty() ? null : new Feed(store, themesDir, slug, show, ranked, g, budget, pace);
        }

        synchronized Cand candAt(int idx, long waitMs, PlaybackGuard g) {
            if (idx + 1 > wanted) { wanted = idx + 1; notifyAll(); }
            long startMs = System.currentTimeMillis();
            long deadline = waitMs > 0 ? startMs + waitMs : 0L;
            while (ready.size() <= idx && !done && !closed) {
                if (g != null && g.isCancelled()) {
                    log("cancel seen in=theme after_ms=" + Math.max(0L, System.currentTimeMillis() - startMs));
                    return null;
                }
                if (waitMs <= 0) {
                    // Bounded grace for a locally-cached loader to finish starting up or
                    // preparing a clip (never a download wait): at most ~150 ms while the
                    // loader is still resolving the show (fetch generation 0, local file
                    // reads only), ~250 ms while it is preparing audio, ~50 ms once per
                    // later fetch generation, so a slow/hanging feed costs the fast pass
                    // about one grace per candidate, not 2,000 ms per candidate per step.
                    if (fetchSeq == slowFetchSeq) return null;
                    long cap = startMs + (fetchSeq == 0 ? 150L : prepping ? 250L : 50L);
                    long rem = cap - System.currentTimeMillis();
                    if (rem <= 0) {
                        slowFetchSeq = fetchSeq;
                        return null;
                    }
                    try { wait(Math.min(rem, 10L)); }
                    catch (InterruptedException e) { Thread.currentThread().interrupt(); return null; }
                    continue;
                }
                long left = deadline - System.currentTimeMillis();
                if (left <= 0) return null;
                try { wait(Math.min(left, 50L)); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); return null; }
            }
            return idx < ready.size() ? ready.get(idx) : null;
        }

        void close() {
            Thread t;
            synchronized (this) { closed = true; t = thread; notifyAll(); }
            if (t != null) {
                t.interrupt();
                try { t.join(2000L); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }
    }

    /**
     * Fast-pass poll for the clip at idx: the clip when already decoded, else null
     * after a short bounded grace (about 150 ms while the loader is still resolving
     * the show, 250 ms while it is preparing audio, 50 ms once per later fetch
     * generation) so a locally cached loader that is milliseconds away still
     * delivers. Never takes the 2,000 ms blocking wait. A clip not ready now is
     * simply absent from this step and is searched whole-head at the next step
     * where it appears. The loader itself is unchanged.
     */
    static Cand pollReady(IntroLoader loader, int idx, PlaybackGuard g) {
        if (loader == null) return null;
        return loader.candAt(idx, 0L, g);
    }

    /**
     * Matches one candidate clip against episode audio {@code epx} at offset {@code off} when
     * the read audio already covers the clip's end. Accepts any trusted span from
     * {@link ThemeLive#trust}: whole-song edges on {@code "all-good"}, the longest good
     * block on {@code "trimmed"} (cold-open/outro bleed into an edge window), so a verified
     * trimmed opening still delivers its safe interior span. Works on both raw .f32 cores and
     * pre-prepared .tfp clips from the live stage. Null when not verified.
     */
    static OneAheadThemeMatcher.Match matchFullClip(Cand c, float[] epx, double off) {
        if (c == null || c.thp(0) == null || epx == null) return null;
        OneAheadThemeMatcher.Match m = matchCandEpx(c, epx, off, false);
        if (!m.pass) return null;
        ThemeLive.Trust t = ThemeLive.trust(m, epx, off, c.core == null ? null : c.core.pcm, c.core == null ? 0 : c.core.lead);
        if (t.rejected()) return null;
        m.startS = t.startS;
        m.endS = t.endS;
        return m;
    }

    private static OneAheadThemeMatcher.Match matchCandEpx(Cand c, float[] epx, double off, boolean whole) {
        return matchCandEpp(c, OneAheadThemeMatcher.prep(epx), off, whole, null);
    }

    /** fixed = {lag, ncc, speed index}: that peak only, no correlation (SP-276b, copiesOf). */
    private static OneAheadThemeMatcher.Match matchCandEpp(Cand c, float[] eppFull, double off, boolean whole, double[] fixed) {
        OneAheadThemeMatcher.Match out = new OneAheadThemeMatcher.Match(c.base);
        double bestNcc = Double.NEGATIVE_INFINITY, bestMed = 0, bestSpeed = 1;
        int bestLag = 0, bestHi = 0, bestWins = 0, bestThLen = 0;
        double[] bestWin = null;
        for (int k = 0; k < OneAheadThemeMatcher.SPEEDS.length; k++) {
            if (!Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[k])) { System.out.println("sp59 speed refused f=" + OneAheadThemeMatcher.SPEEDS[k]); continue; }
            if (fixed != null && k != (int) fixed[2]) continue;
            float[] thp = c.thp(k);
            if (thp == null) continue;
            double[] lag = fixed != null ? fixed : OneAheadThemeMatcher.topLag(thp, eppFull, whole);
            if (lag == null) continue;
            int epCore = -(int) lag[0];
            if (epCore < 0 || epCore + thp.length > eppFull.length) continue;
            List<double[]> wins = OneAheadThemeMatcher.winNccs(thp, eppFull, epCore);
            if (wins.isEmpty()) continue;
            double[] raw = new double[wins.size()];
            int hi = 0;
            for (int i = 0; i < raw.length; i++) { raw[i] = wins.get(i)[1]; if (raw[i] >= LOOSE_HI_NCC) hi++; }
            double[] sorted = raw.clone();
            java.util.Arrays.sort(sorted);
            if (lag[1] > bestNcc) {
                bestNcc = lag[1]; bestMed = sorted[sorted.length / 2]; bestSpeed = OneAheadThemeMatcher.SPEEDS[k];
                bestLag = (int) lag[0]; bestHi = hi; bestWins = wins.size(); bestThLen = thp.length; bestWin = raw;
                out.peaks = lag; out.speedK = k;
            }
        }
        if (bestNcc == Double.NEGATIVE_INFINITY) return out;
        out.pass = bestNcc >= OneAheadThemeMatcher.LOOSE_LAG && bestMed >= OneAheadThemeMatcher.LOOSE_MED
                && bestHi >= OneAheadThemeMatcher.LOOSE_HI;
        int leadSamp = c.core == null ? 0 : c.core.lead;
        int trailSamp = c.core == null ? 0 : c.core.trail;
        double leadS = leadSamp / (double) OneAheadThemeMatcher.SR / bestSpeed;
        double trailS = trailSamp / (double) OneAheadThemeMatcher.SR / bestSpeed;
        double coreStart = off + (-bestLag) / (double) OneAheadThemeMatcher.SR;
        out.startS = Math.round((coreStart - leadS) * 1000.0) / 1000.0;
        out.endS = Math.round((coreStart + bestThLen / (double) OneAheadThemeMatcher.SR + trailS) * 1000.0) / 1000.0;
        out.lagNcc = Math.round(bestNcc * 1000.0) / 1000.0;
        out.median = Math.round(bestMed * 1000.0) / 1000.0;
        out.speed = bestSpeed; out.hiN = bestHi; out.wins = bestWins; out.winNcc = bestWin; out.coreStartS = coreStart;
        return out;
    }

    /** SP-309: background prewarm of live-action Plex/TelevisionTunes clips at job start. */
    public static void sp309PrewarmAsync(File storeDir, String metaId, String videoId,
                                         PlaybackGuard guard, long pace) {
        if (storeDir == null) return;
        OneAheadSp75.sp309PrewarmAsync(new File(storeDir, "themes"), metaId, videoId, guard, pace);
    }

    public static void sp309PrewarmScreen(android.content.Context ctx, String imdb, String videoId) {
        if (ctx == null) return;
        android.content.Context app = ctx.getApplicationContext();
        if (app == null) return;
        File dir = new File(new File(app.getFilesDir(), "oneahead"), "themes");
        OneAheadSp75.sp309PrewarmScreen(dir, imdb, videoId);
    }



    /** SP-309: unstarved live-action theme rescue (Plex+TVT full span or strict solo TVT) when clips are cached. */
    public static OneAheadRunner.Outcome sp309LocateIfMissing(File storeDir, String videoId, String metaId,
            String url, long fileSize, long headHash, double durationSec, double playheadSec,
            java.util.function.DoubleSupplier livePlayhead, boolean hasIntro, OneAheadRunner runner,
            OneAheadRunner.Outcome o, PlaybackGuard guard, long pace) {
        if (storeDir == null || hasIntro || OneAheadSp75.hasStoredIntro(o)) return o;
        File sp309Dir = new File(storeDir, "themes");
        if (!OneAheadSp75.sp309HasCachedClips(sp309Dir, metaId, videoId)) return o;
        return OneAheadSp75.sp309LocateSoloTvt(sp309Dir, videoId, metaId, url, fileSize, headHash,
                durationSec, playheadSec, livePlayhead, false, runner, o, guard, pace);
    }
}
