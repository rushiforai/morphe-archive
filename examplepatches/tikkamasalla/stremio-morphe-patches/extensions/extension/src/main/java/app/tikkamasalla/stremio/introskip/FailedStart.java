package app.tikkamasalla.stremio.introskip;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SP-193: a start that never showed a picture. The automatic stream choice can land on a link that is not a
 * video (a debrid error page: the first player reports "none of the available extractors"); the app's second
 * player fails on it too, the viewer had to go back and choose by hand, and the next visit chose the same link.
 * <p>
 * Three small pieces, all pure decisions over one static record (no Android classes, unit tested standalone):
 * <ul>
 * <li>{@link #notePick}: the ranked rows of an automatic pick with their player links;</li>
 * <li>{@link #onError} arms a wait when a player error arrives before any picture, {@link #alive} and
 * {@link #disarm} end it, and {@link #due} (once {@link #WAIT_MS} have passed, the time the app's own second
 * player gets; asked by the playback poll of the player that is on screen) remembers the link as failed and names
 * the next ranked row to open: at most {@link #MAX_STEPS} steps per pick, never to a passed or failed row. A wait
 * nobody asked about for {@link #STALE_MS} after its end is dropped: the viewer had left;</li>
 * <li>{@link #demote}: a link that failed in the last {@link #DEMOTE_MS} ranks after every other row (demoted,
 * never refused: when nothing else is listed it is still chosen).</li>
 * </ul>
 * Two clocks: the wait runs on a monotonic clock ({@link #mono}), the memory of failed links on wall time.
 * Fail soft: any problem keeps today's behaviour.
 */
final class FailedStart {
    /** How long a start with a player error and no picture may still come alive (the app's own second player). */
    static final long WAIT_MS = 20_000L;
    /** A wait whose end nobody saw for this long is dropped without a verdict. */
    static final long STALE_MS = 20_000L;
    /** At most this many automatic steps to the next row per pick. */
    static final int MAX_STEPS = 3;
    /** A link whose start failed ranks last this long. */
    static final long DEMOTE_MS = 6L * 3600_000L;
    /** A pick (or its last step) older than this is not stepped from: the viewer has moved on. */
    static final long PICK_AGE_MS = 180_000L;
    /** Ranked rows remembered per pick. */
    static final int MAX_ROWS = 24;
    /** Failed links remembered. */
    static final int MAX_FAILED = 64;

    /** The decision at the end of the wait: open the next row (+link), or keep (+why in the log line). */
    static final class Step {
        final boolean next;
        final int fromIdx;
        final int toIdx;
        final String toLink;
        final String logLine;

        Step(boolean next, int fromIdx, int toIdx, String toLink, String logLine) {
            this.next = next;
            this.fromIdx = fromIdx;
            this.toIdx = toIdx;
            this.toLink = toLink == null ? "" : toLink;
            this.logLine = logLine;
        }
    }

    private static final Map<String, Long> FAILED = new LinkedHashMap<String, Long>();
    private static String pickVideo;
    private static List<String> pickUrls = new ArrayList<String>();
    private static List<String> pickLinks = new ArrayList<String>();
    private static long pickAt;
    private static int curIdx;
    private static int steps;
    private static String armedVideo;
    private static String armedUrl;
    private static long armedAt;
    /** A step was just named: for this long the stream list passing by is the step itself, not the viewer leaving. */
    static final long STEP_GRACE_MS = 5_000L;
    private static long stepUntil;
    /** SP-258: the own player's error code for a file it cannot open (Media3 ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED). */
    static final int CANNOT_OPEN_CODE = 3003;
    private static int lastErrorCode;
    /** SP-258: the waiting start is a file the own player cannot open; the backup player playing it does not clear it. */
    private static boolean armedCannotOpen;
    /** SP-258 (review B1): the first row the walk stepped away from as cannot-open; returned to once (-1: none). */
    private static int backIdx = -1;

    private FailedStart() {
    }

    /** The monotonic clock of the wait, in ms. */
    static long mono() {
        return System.nanoTime() / 1_000_000L;
    }

    /** Forgets everything (tests). */
    static synchronized void reset() {
        FAILED.clear();
        pickVideo = null;
        pickUrls = new ArrayList<String>();
        pickLinks = new ArrayList<String>();
        pickAt = 0;
        curIdx = 0;
        steps = 0;
        armedVideo = null;
        armedUrl = null;
        armedAt = 0;
        stepUntil = 0;
        lastErrorCode = 0;
        armedCannotOpen = false;
        backIdx = -1;
    }

    /** SP-258: the error code of the player error that is about to be reported (read once by {@link #onError}). */
    static synchronized void noteErrorCode(int code) {
        lastErrorCode = code;
    }

    /** Remembers an automatic pick: the ranked rows' urls and player links ("" = that row can never be opened). */
    static synchronized void notePick(String videoId, List<StreamRanker.Ranked> ranked, List<String> links, long nowMono) {
        try {
            pickVideo = null;
            armedVideo = null;
            armedUrl = null;
            backIdx = -1;
            if (videoId == null || videoId.isEmpty() || ranked == null || ranked.isEmpty()) return;
            int n = Math.min(ranked.size(), MAX_ROWS);
            List<String> us = new ArrayList<String>(n), ls = new ArrayList<String>(n);
            for (int i = 0; i < n; i++) {
                StreamRanker.Ranked r = ranked.get(i);
                us.add(r == null || r.stream == null || r.stream.url == null ? "" : r.stream.url);
                String l = links != null && i < links.size() ? links.get(i) : null;
                ls.add(l == null ? "" : l);
            }
            pickVideo = videoId;
            pickUrls = us;
            pickLinks = ls;
            pickAt = nowMono;
            curIdx = 0;
            steps = 0;
        } catch (Throwable ignored) {
            pickVideo = null;
        }
    }

    /** A player error: arms the wait when no picture was shown yet. True when armed. */
    static synchronized boolean onError(String videoId, String url, boolean pictureSeen, long nowMono) {
        boolean cannotOpen = lastErrorCode == CANNOT_OPEN_CODE;
        lastErrorCode = 0;
        if (pictureSeen || videoId == null || videoId.isEmpty() || url == null || url.isEmpty()) return false;
        if (videoId.equals(armedVideo) && url.equals(armedUrl)) { armedCannotOpen |= cannotOpen; return true; } // (review 2) a second error of the same start does not restart the wait
        armedCannotOpen = cannotOpen;
        armedVideo = videoId;
        armedUrl = url;
        armedAt = nowMono;
        return true;
    }

    /** True while a failed start waits for its verdict. */
    static synchronized boolean armed() {
        return armedVideo != null;
    }

    /** SP-258: true while the waiting failed start is a file the own player cannot open (decided without the wait). */
    static synchronized boolean cannotOpen() {
        return armedVideo != null && armedCannotOpen;
    }

    /** The episode of the waiting failed start, or null. */
    static synchronized String armedVideo() {
        return armedVideo;
    }

    /** The link of the waiting failed start, or null. */
    static synchronized String armedUrl() {
        return armedUrl;
    }

    /** Something plays, buffers or reports a length: no failed start. */
    static synchronized void alive(String videoId) {
        armedVideo = null;
        armedUrl = null;
        backIdx = -1; // SP-258 (B1): the start walk ended on a copy that plays
    }

    /** SP-258 (B1): a picture of another row than the remembered one ends the start walk: no return later. */
    static synchronized void pictureShown(String url) {
        if (backIdx >= 0 && url != null && !url.isEmpty() && !url.equals(pickUrls.get(backIdx))) backIdx = -1;
    }

    /** SP-258, the poll's alive rule; never for a start the own player cannot open (the backup player playing it). */
    static boolean pollAlive(boolean err, boolean cannotOpen, boolean playing, boolean picture, boolean lengthKnown, long bufMs) {
        return !err && !cannotOpen && (playing || picture || lengthKnown || bufMs > 0);
    }

    /** SP-258, the poll's verdict gate: a cannot-open start at the first error-free poll, any other after the wait. */
    static boolean pollDecidesNow(boolean err, boolean cannotOpen, boolean waitOver) {
        return (cannotOpen && !err) || waitOver;
    }

    /** The viewer moved on (another stream or episode is on screen): the wait ends without a verdict. */
    static synchronized void disarm() {
        armedVideo = null;
        armedUrl = null;
    }

    /**
     * SP-193b, the drop rule of the playback poll: true when another episode or another link is on screen. A media
     * whose episode is not known yet (cur empty: the app's own second player right after it attached) is not another
     * stream (12-11 D.Gray-man S1E2: the wait was dropped there, 1 s before the second player failed too).
     */
    static boolean otherOnScreen(String armedVid, String armedLink, String cur, String url) {
        if (armedVid == null || cur == null || cur.isEmpty()) return false;
        return !armedVid.equals(cur) || (url != null && !url.isEmpty() && armedLink != null && !url.equals(armedLink));
    }

    /**
     * SP-193b: the app released the player of this armed failed start (no picture; its poll, the only asker of
     * {@link #due}, is gone with it). The verdict is given now, without the rest of the wait. A viewer key since the
     * arm, or the app no longer on screen (home, finishing), ends the wait without a verdict and nothing is
     * remembered. Null when nothing is armed for this episode.
     */
    static synchronized Step released(String videoId, boolean viewerActed, boolean onScreen, long nowMono, long nowWall,
                                      boolean allowStep) {
        if (armedVideo == null || videoId == null || !videoId.equals(armedVideo)) return null;
        if (viewerActed || !onScreen) {
            armedVideo = null;
            armedUrl = null;
            return new Step(false, -1, -1, "", "sp193 failed start dropped at release: "
                    + (viewerActed ? "the viewer pressed a key" : "the app is not on screen"));
        }
        armedAt = Math.min(armedAt, nowMono - WAIT_MS);
        Step s = due(nowMono, nowWall, allowStep);
        return s == null ? null : new Step(s.next, s.fromIdx, s.toIdx, s.toLink, s.logLine + " on=release");
    }

    /** True once the armed wait is over; a stale one too, so that {@link #due} is asked and drops it (review 2). */
    static synchronized boolean waitOver(long nowMono) {
        return armedVideo != null && nowMono - armedAt >= WAIT_MS;
    }

    /**
     * (review 2) The viewer left the player, came back to the list, took over with a key or opened another
     * episode: the pick record and any waiting failed start are forgotten (the failed links stay remembered), so
     * a start he makes by hand is never stepped away from. Not during the few seconds after a step was named:
     * then the list passing by is the step itself.
     */
    static synchronized void clearPick(long nowMono) {
        if (nowMono < stepUntil) return;
        pickVideo = null;
        armedVideo = null;
        armedUrl = null;
    }

    /** True when this link's start failed within {@link #DEMOTE_MS}. */
    static synchronized boolean failed(String url, long nowWall) {
        if (url == null || url.isEmpty()) return false;
        Long at = FAILED.get(url);
        return at != null && nowWall - at < DEMOTE_MS && nowWall >= at;
    }

    private static void markFailed(String url, long nowWall) {
        FAILED.remove(url);
        FAILED.put(url, nowWall);
        Iterator<Map.Entry<String, Long>> it = FAILED.entrySet().iterator();
        while (FAILED.size() > MAX_FAILED && it.hasNext()) {
            it.next();
            it.remove();
        }
    }

    private static String line(int row, String action) {
        return "sp193 failed start row=" + row + " action=" + action;
    }

    /**
     * The verdict of an armed wait: null while nothing is armed or the wait is not over; null too (and the wait
     * dropped) when its end is older than {@link #STALE_MS}. Otherwise the link is remembered as failed and the
     * next ranked row with a player link that was neither passed nor failed is named; with allowStep false
     * (automatic picking is off) or no such row the answer is keep. Never throws.
     */
    static synchronized Step due(long nowMono, long nowWall, boolean allowStep) {
        try {
            if (armedVideo == null || (!armedCannotOpen && nowMono - armedAt < WAIT_MS)) return null;
            String vid = armedVideo, url = armedUrl;
            boolean co = armedCannotOpen;
            boolean stale = nowMono - armedAt > WAIT_MS + STALE_MS;
            armedVideo = null;
            armedUrl = null;
            if (stale) return null;
            markFailed(url, nowWall);
            int from = pickVideo != null && pickVideo.equals(vid) ? pickUrls.indexOf(url) : -1;
            if (from < 0) return new Step(false, -1, -1, "", line(-1, "keep:no-pick"));
            if (!allowStep) return new Step(false, from, from, "", line(from, "keep:auto-pick-off"));
            if (nowMono - pickAt > PICK_AGE_MS) return new Step(false, from, from, "", line(from, "keep:old-pick"));
            if (steps >= MAX_STEPS) return endOfWalk(from, url, co, nowMono, "keep:step-cap");
            if (from < curIdx) from = curIdx;
            for (int j = from + 1; j < pickUrls.size(); j++) {
                String cand = pickUrls.get(j);
                String link = j < pickLinks.size() ? pickLinks.get(j) : "";
                if (cand.isEmpty() || link.isEmpty() || failed(cand, nowWall)) continue;
                if (co && backIdx < 0) backIdx = pickUrls.indexOf(url); // SP-258 (B1): may come back here once
                steps++;
                curIdx = j;
                pickAt = nowMono;
                stepUntil = nowMono + STEP_GRACE_MS;
                return new Step(true, from, j, link, line(from, "next to=" + j + " step=" + steps));
            }
            return endOfWalk(from, url, co, nowMono, "keep:no-candidate");
        } catch (Throwable ignored) {
            armedVideo = null;
            armedUrl = null;
            return null;
        }
    }

    /**
     * SP-258 (review B1): the walk ends with no row to open. When it stepped away from a row the own player could not
     * open, and the start failing now is not such a row, that row's link is opened again, once, as the walk's last
     * move (its next failure keeps: the backup player plays it). Otherwise keep.
     */
    private static Step endOfWalk(int from, String url, boolean co, long nowMono, String keep) {
        int to = backIdx;
        backIdx = -1;
        String link = to >= 0 && to < pickLinks.size() ? pickLinks.get(to) : "";
        if (co || link.isEmpty() || url.equals(pickUrls.get(to))) return new Step(false, from, from, "", line(from, keep));
        steps = MAX_STEPS;
        curIdx = to;
        pickAt = nowMono;
        stepUntil = nowMono + STEP_GRACE_MS;
        return new Step(true, from, to, link, line(from, "back-to-backup to=" + to + " was=" + keep));
    }

    /**
     * The ranking with every row whose start failed lately moved behind the others (order otherwise unchanged).
     * The same list object when nothing changes.
     */
    static synchronized List<StreamRanker.Ranked> demote(List<StreamRanker.Ranked> ranked, long nowWall) {
        try {
            if (ranked == null || ranked.size() < 2 || FAILED.isEmpty()) return ranked;
            List<StreamRanker.Ranked> good = new ArrayList<StreamRanker.Ranked>(ranked.size());
            List<StreamRanker.Ranked> bad = new ArrayList<StreamRanker.Ranked>();
            for (StreamRanker.Ranked r : ranked) {
                boolean f = r != null && r.stream != null && failed(r.stream.url, nowWall);
                (f ? bad : good).add(r);
            }
            if (bad.isEmpty() || good.isEmpty()) return ranked;
            good.addAll(bad);
            return good;
        } catch (Throwable ignored) {
            return ranked;
        }
    }

    /**
     * A tie group (its first row is the winner) without the other rows whose start failed lately: a failed row must
     * not come back to the front through a tie-break. The same list object when nothing changes.
     */
    static synchronized List<StreamRanker.Ranked> withoutFailedTies(List<StreamRanker.Ranked> tie, long nowWall) {
        try {
            if (tie == null || tie.size() < 2 || FAILED.isEmpty()) return tie;
            List<StreamRanker.Ranked> out = new ArrayList<StreamRanker.Ranked>(tie.size());
            for (int i = 0; i < tie.size(); i++) {
                StreamRanker.Ranked r = tie.get(i);
                if (i > 0 && r != null && r.stream != null && failed(r.stream.url, nowWall)) continue;
                out.add(r);
            }
            return out.size() == tie.size() ? tie : out;
        } catch (Throwable ignored) {
            return tie;
        }
    }

    /** How many rows of this ranking are demoted now (log only). */
    static synchronized int demotedIn(List<StreamRanker.Ranked> ranked, long nowWall) {
        int n = 0;
        try {
            if (ranked != null) for (StreamRanker.Ranked r : ranked)
                if (r != null && r.stream != null && failed(r.stream.url, nowWall)) n++;
        } catch (Throwable ignored) {
            // 0 stands.
        }
        return n;
    }
}
