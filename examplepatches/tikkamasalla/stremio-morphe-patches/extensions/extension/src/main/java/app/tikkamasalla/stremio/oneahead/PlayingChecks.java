package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.introskip.StreamRanker;

import java.util.HashSet;
import java.util.Set;

/**
 * Admission and cancel rules for the credits-text scan of the episode that is PLAYING (nothing
 * prepared for it). Pure Java: no Android, no IO. The trigger feeds the facts, this class says
 * "start now" (null) or why not, and which running playing-job must stop. The job itself is the
 * existing text-only path ({@link OneAheadRunner#runTextOnly}); its result is mark-only.
 *
 * <p>The latch ("p:" + video id) is separate from the next-episode job's STARTED set: a playing
 * scan that started never starts twice for one video id in this process, and one that could not
 * start (busy, early, buffering) is simply asked again at the next check.
 */
public final class PlayingChecks {
    private PlayingChecks() {
    }

    /** One check per this many ms (the bridge polls more often). */
    public static final long TICK_MS = 2_000L;
    /** Playback younger than this waits: past the first 15 s window plus margin. */
    public static final long MIN_SESSION_MS = 30_000L;
    /** A scan is worth starting only with at least this much of the episode left. */
    public static final double MIN_REMAINING_S = 120.0;
    /** A running playing scan stops when less than this is left (the credits are on screen). */
    public static final double CANCEL_REMAINING_S = 60.0;
    /** The player must be gone longer than this before the running scan stops. */
    public static final long GONE_CANCEL_MS = 2_000L;
    /** SP-183: a playing-episode audio job cancels once neither internal nor external playback is
     * active for longer than this grace (bridges brief re-opens / Vimu hand-offs, stops 10-min zombie reads). */
    public static final long PLAYING_AUDIO_GONE_MS = 15_000L;
    /** The playing episode must be on screen (playing or paused) this long before its audio job starts. */
    public static final long AUDIO_DWELL_MS = 0L;
    /** Quick hops must never trigger N+1 prep: the settled next-episode floor keeps the old 10 s dwell. */
    public static final long NEXT_DWELL_MS = 10_000L;
    /** SP-41h5: a playing episode settles for N+1 preparation after this long on screen even when
     * its job stored nothing (first-time show), so N+1's preparation starts instead of waiting
     * for the 85 percent rule. SP-202: 45 s (was 120 s): the next-episode job is queued while the
     * playing job still works, and a queued job is what that job's late optional steps (the
     * hopeless-search stop, the theme locate, the credits text scan) step aside for. */
    public static final long HEADS_SETTLE_MS = 45_000L;

    /** CR-27: a scan of the credits takes 30 to 150 s on the TV: with less than this left it comes too late. */
    static final double SOON_MIN_S = 240.0;
    /** CR-27: with more than this left the next episode's job and the scan behind it both finish before the credits. */
    static final double SOON_MAX_S = 720.0;

    /**
     * CR-27 (TV 12-22, Cyberpunk: Edgerunners S2E2): the playing episode's credits are soon, so its text scan goes before
     * the opening search's last steps, the neighbour tails and the next episode's job (there it was "deferred why=next-queued"
     * with 100 s left, and 100 s of names after the ending song were never read). Second half of the file only. Pure.
     */
    static boolean creditsSoon(double posSec, double durSec) {
        double left = durSec - posSec;
        return posSec > 0 && posSec >= durSec / 2.0 && left >= SOON_MIN_S && left <= SOON_MAX_S;
    }

    /** What the trigger knows at one check. */
    public static final class In {
        public String vid = "";
        public boolean textOn;
        public boolean series;
        public boolean directHttp;
        /** A credits range of any source already stands (chapter, own, database, detector, text, theme). */
        public boolean creditsSource;
        /** A text result for this file is already stored (found or finished-empty). */
        public boolean textStored;
        /** A next-episode job for the same video id is pending, queued or running: it will serve. */
        public boolean nextJobSameVid;
        /** The single worker is busy with (or has queued) another video's job. */
        public boolean workerBusy;
        /** The playback governor lets a text scan run now (no buffering or seek window). */
        public boolean governorOpen;
        public long sessionAgeMs;
        public double posSec = -1, durSec;
    }

    /** Null = admit; else a short reason word for the log. Order: cheapest and most common first. */
    public static String admit(In in) {
        if (in == null || in.vid == null || in.vid.isEmpty()) return "no-vid";
        if (!in.textOn) return "setting-off";
        if (!in.series) return "not-series";
        if (!in.directHttp) return "not-direct";
        if (!(in.durSec > 0)) return "no-duration";
        if (in.creditsSource) return "credits-known";
        if (in.textStored) return "text-stored";
        if (in.nextJobSameVid) return "next-job";
        if (in.workerBusy) return "busy";
        if (in.sessionAgeMs < MIN_SESSION_MS) return "early-session";
        if (!in.governorOpen) return "governor";
        if (in.durSec - Math.max(0.0, in.posSec) < MIN_REMAINING_S) return "near-end";
        return null;
    }

    /** CR-19: text-only admission admits movies as well as series; audio stays series-only. */
    public static String admitText(In in) {
        if (in == null || in.series) return admit(in);
        In c = new In();
        c.vid = in.vid; c.textOn = in.textOn; c.series = true; c.directHttp = in.directHttp;
        c.creditsSource = in.creditsSource; c.textStored = in.textStored; c.nextJobSameVid = in.nextJobSameVid;
        c.workerBusy = in.workerBusy; c.governorOpen = in.governorOpen; c.sessionAgeMs = in.sessionAgeMs;
        c.posSec = in.posSec; c.durSec = in.durSec;
        return admit(c);
    }

    /** What the trigger knows at one audio check of the playing episode. */
    public static final class AudioIn {
        public String vid = "";
        /** Fingerprint Lookahead (the audio detector) is on. */
        public boolean audioOn;
        public boolean series;
        public boolean directHttp;
        /** A stored audio result exists for this video id (the worker re-checks the exact file). */
        public boolean audioStored;
        /** A next-episode job for the same video id is pending, queued or running: it will serve. */
        public boolean nextJobSameVid;
        /** The single worker is busy with (or has queued) another video's job. */
        public boolean workerBusy;
        /** The playback governor lets detector work run now (no buffering or seek window). */
        public boolean governorOpen;
        /** No meta addon transport known yet: without the season list no reference can be found. */
        public boolean metaMissing;
        /** How long this video id has continuously been the playing candidate (scheduler-filled). */
        public long dwellMs;
        public double posSec = -1, durSec;
    }

    /** Null = admit the playing episode's audio job; else a short reason word for the log. */
    public static String audioAdmit(AudioIn in) {
        if (in == null || in.vid == null || in.vid.isEmpty()) return "no-vid";
        if (!in.audioOn) return "setting-off";
        if (!in.series) return "not-series";
        if (!in.directHttp) return "not-direct";
        if (!(in.durSec > 0)) return "no-duration";
        if (in.audioStored) return "audio-stored";
        if (in.nextJobSameVid) return "next-job";
        if (in.workerBusy) return "busy";
        if (in.dwellMs < AUDIO_DWELL_MS) return "dwell";
        if (in.metaMissing) return "no-meta";
        if (!in.governorOpen) return "governor";
        if (in.durSec - Math.max(0.0, in.posSec) < MIN_REMAINING_S) return "near-end";
        return null;
    }

    /**
     * Fast admission of the same playing-audio job at stream pick, before the dwell:
     * the facts {@link #audioAdmit} checks, minus the dwell (the fast pass is one short
     * head read, cancelled by the usual paths if the viewer leaves), minus the meta and
     * governor gates (references are not read yet; the worker's own guard still pauses
     * the heavy reads), plus a stored intro template for the season: without one the
     * fast pass has nothing to match and the job waits for the dwell as today.
     * Null = admit now; else a short reason word.
     */
    public static String fastAdmit(AudioIn in, boolean templateReady) {
        return fastAdmit(in, templateReady, false, false);
    }

    /** Same fast admission when either a stored season template or a theme clip is available. */
    public static String fastAdmit(AudioIn in, boolean templateReady, boolean themeReady) {
        return fastAdmit(in, templateReady, themeReady, false);
    }

    /** Same fast admission when a template, a theme clip, or cached season references are available. */
    public static String fastAdmit(AudioIn in, boolean templateReady, boolean themeReady, boolean cachedRefsReady) {
        if (in == null || in.vid == null || in.vid.isEmpty()) return "no-vid";
        if (!in.audioOn) return "setting-off";
        if (!in.series) return "not-series";
        if (!in.directHttp) return "not-direct";
        if (!(in.durSec > 0)) return "no-duration";
        if (in.audioStored) return "audio-stored";
        if (in.nextJobSameVid) return "next-job";
        if (in.workerBusy) return "busy";
        if (!templateReady && !themeReady) {
            if (!cachedRefsReady) return "no-template";
            if (in.metaMissing) return "no-meta";
            if (!in.governorOpen) return "governor";
        }
        if (in.durSec - Math.max(0.0, in.posSec) < MIN_REMAINING_S) return "near-end";
        return null;
    }

    /** Language tag for comparisons: trimmed lower-case ISO code, "" when unknown. */
    public static String normLang(String lang) {
        return lang == null ? "" : lang.trim().toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * The language a playing job is admitted with, from the player's selected track and the
     * viewer's configured preferred language (profile). The selection wins when it is readable
     * and the profile does not disagree: a disagreeing profile means the selection is still the
     * file default the player starts on, so "" defers to the worker's fallback order, whose
     * profile rule picks the preferred track only when the file has it (and the default flag
     * otherwise). "" likewise when nothing is readable (same fallback).
     */
    public static String admissionLang(String selectedLang, String profileLang) {
        String sel = normLang(selectedLang), prof = normLang(profileLang);
        return !sel.isEmpty() && (prof.isEmpty() || prof.equals(sel)) ? sel : "";
    }

    /** True when the player's selected language is now known and differs from the job's. */
    public static boolean langChanged(String jobLang, String selectedLang) {
        String sel = normLang(selectedLang);
        return !sel.isEmpty() && !sel.equals(normLang(jobLang));
    }

    /**
     * A running (or queued) playing job must restart on the selected language: the selection
     * changed after admission and no result was delivered yet. A delivered result stands:
     * stored results are per-language, so a later switch never rewrites or re-runs it here.
     */
    public static boolean shouldRestart(boolean jobActive, boolean delivered,
                                        String jobLang, String selectedLang) {
        return shouldRestart(jobActive, delivered, jobLang, "", selectedLang);
    }

    public static boolean shouldRestart(boolean jobActive, boolean delivered,
                                        String jobLang, String workerLang, String selectedLang) {
        String eff = normLang(jobLang);
        if (eff.isEmpty()) eff = normLang(workerLang);
        return jobActive && !delivered && !eff.isEmpty() && langChanged(eff, selectedLang);
    }

    /**
     * The next episode's job may start at once (no 85 percent wait): a stored audio result
     * already stood for the playing episode, or its playing job delivered one. A job that
     * was refused (nothing stored, nothing delivered) leaves the 85 percent fallback.
     */
    public static boolean nextDue(boolean audioStored, boolean playingJobDone) {
        return audioStored || playingJobDone;
    }

    /**
     * The settled fast path of next-episode preparation, with the sanity floor the 85 percent
     * rule (NextPrepCore.shouldPrepare) also keeps: a 5 min+ file, a known position, and the
     * viewer actually dwelling on this episode for {@link #NEXT_DWELL_MS} of wall time.
     * Without the floor, a stored result would fire preparation on the first poll of every
     * quick hop (position alone proves nothing: a resume lands mid-episode at once).
     * SP-41h5: the time branch ({@link #HEADS_SETTLE_MS}, 45 s since SP-202) settles a first-time
     * show on its own (intro published or not), so N+1's preparation starts within about a minute
     * instead of waiting for the 85 percent rule.
     */
    public static boolean earlyNextDue(boolean settled, double posSec, double durSec, long playingForMs) {
        return (settled || playingForMs >= HEADS_SETTLE_MS)
                && durSec >= 300.0 && posSec > 0 && playingForMs >= NEXT_DWELL_MS;
    }

    /**
     * The result-log word for a finished playing job: "delivered" when the same episode
     * still plays and can still use the result. A credits range always counts as delivered
     * (it is acted on when reached, however late the job finished); an intro counts only
     * while its end has not been passed. Checking the intro alone would call every job
     * that outlasts a short opening "too-late" even with the credits still ahead.
     */
    public static String deliveryWord(boolean sameVid, double posSec, boolean hasIntro,
                                      double introEndSec, boolean hasCredits) {
        if (!sameVid) return "too-late";
        if (hasCredits) return "delivered";
        if (hasIntro && posSec >= introEndSec) return "too-late";
        return "delivered";
    }

    /**
     * Why a running playing scan must stop, or null. {@code playerVid} empty means the player has not
     * reported yet (no cancel); {@code goneForMs} is how long the player session has been inactive.
     */
    public static String cancelReason(String jobVid, String playerVid, boolean playerActive,
                                      long goneForMs, double posSec, double durSec) {
        if (jobVid == null || jobVid.isEmpty()) return null;
        if (playerVid != null && !playerVid.isEmpty() && !jobVid.equals(playerVid)) return "vid-changed";
        if (!playerActive && goneForMs > GONE_CANCEL_MS) return "player-gone";
        if (posSec >= 0 && durSec > 0 && durSec - posSec < CANCEL_REMAINING_S) return "near-end";
        return null;
    }

    /**
     * SP-183: true when a playing-episode audio job should cancel because the viewer left the player.
     * Fires only after the player was observed active ({@code seenPlayer}), when neither internal nor
     * external playback is active, and the player has stayed gone longer than {@link #PLAYING_AUDIO_GONE_MS}.
     * Pausing inside the player keeps {@code internalActiveNow == true} and never cancels. Pure.
     */
    public static boolean playingAudioPlayerGone(boolean seenPlayer, boolean internalActiveNow,
                                                 boolean extActiveNow, long goneForMs) {
        return seenPlayer && !internalActiveNow && !extActiveNow && goneForMs > PLAYING_AUDIO_GONE_MS;
    }

    /**
     * Show key of a video id, mirroring TrackMemory.showKey: "tt1:1:2" gives "tt1",
     * "kitsu:5:3" gives "kitsu:5", anything else (tmdb, blank) gives "" (show unknown).
     */
    public static String showOf(String videoId) {
        if (videoId == null) return "";
        String t = videoId.trim();
        if (t.startsWith("tt")) {
            int colon = t.indexOf(':');
            return colon > 0 ? t.substring(0, colon) : t;
        }
        String[] parts = t.split(":");
        if (parts.length >= 2 && "kitsu".equals(parts[0]) && !parts[1].isEmpty()
                && parts[1].chars().allMatch(Character::isDigit)) return "kitsu:" + parts[1];
        return "";
    }

    /**
     * The running job to cancel because the viewer now plays a different show, or "".
     * Only a known-show mismatch cancels: same show (next episode, or the prepared file
     * itself starting) and unknown shows keep the job.
     */
    public static String staleRunningVid(String runningVid, String playingVid) {
        if (runningVid == null || runningVid.isEmpty() || playingVid == null || playingVid.isEmpty()) return "";
        if (runningVid.equals(playingVid)) return "";
        String run = showOf(runningVid), play = showOf(playingVid);
        return !run.isEmpty() && !play.isEmpty() && !run.equals(play) ? runningVid : "";
    }

    /**
     * SP-297: running job to cancel when the viewer plays {@code playingVid}, or "".
     * Cancels on a known-show change (2-arg rule) OR whenever an old episode's playing job
     * ({@code runningIsPlayingJob == true}, not a next-episode preparation) is still holding
     * the worker after the viewer already moved to a different episode (same show or not).
     * Same-video replays never cancel themselves; next-episode preparation for the same show
     * stays alive. Pure.
     */
    public static String staleRunningVid(String runningVid, boolean runningIsPlayingJob, String playingVid) {
        if (runningVid == null || runningVid.isEmpty() || playingVid == null || playingVid.isEmpty()) return "";
        if (runningVid.equals(playingVid)) return "";
        if (runningIsPlayingJob) return runningVid;
        return staleRunningVid(runningVid, playingVid);
    }

    /**
     * The running job the episode now playing displaces, or "". Same-video replays never
     * preempt themselves; the normal next-episode preparation (a next-episode job for the
     * episode right after the playing one, while its previous episode still plays) is not
     * preempted either. Anything else holding the worker yields: the viewer left it, same
     * show or not. Pure.
     *
     * @param runningIsNextJob true when the running job is a next-episode preparation
     *                         (not the playing episode's own job)
     */
    public static String playingPreemptVid(String runningVid, boolean runningIsNextJob, String playingVid) {
        if (runningVid == null || runningVid.isEmpty() || playingVid == null || playingVid.isEmpty()) return "";
        if (runningVid.equals(playingVid)) return "";
        if (runningIsNextJob && isNextEpisode(playingVid, runningVid)) return "";
        return runningVid;
    }

    /** True when {@code nextVid} is the episode right after {@code prevVid}: same known show, same season, episode + 1. Pure. */
    static boolean isNextEpisode(String prevVid, String nextVid) {
        if (prevVid == null || nextVid == null) return false;
        String ps = showOf(prevVid);
        if (ps.isEmpty() || !ps.equals(showOf(nextVid))) return false;
        int[] p = StreamRanker.requestOf(prevVid), n = StreamRanker.requestOf(nextVid);
        return p != null && n != null && p[0] == n[0] && p[1] > 0 && n[1] == p[1] + 1;
    }

    /** Worker-side preempt signal: the guard stops the job whose id the state tick armed. Pure. */
    public static boolean preempted(String jobVid, String preemptVid) {
        return jobVid != null && !jobVid.isEmpty() && jobVid.equals(preemptVid);
    }

    /**
     * Whether the preempted episode is queued again behind the playing episode's job.
     * Only when it is still useful: the next episode in order (then it is the normal
     * next-episode preparation and runs after the playing job), or nothing is stored
     * for it and the queue is otherwise empty. Pure.
     */
    public static boolean requeueAfterPreempt(String preemptedVid, String playingVid,
                                              boolean storedForPreempted, boolean queueOtherwiseEmpty) {
        if (preemptedVid == null || preemptedVid.isEmpty() || playingVid == null || playingVid.isEmpty()) return false;
        if (preemptedVid.equals(playingVid)) return false;
        if (isNextEpisode(playingVid, preemptedVid)) return true;
        return !storedForPreempted && queueOtherwiseEmpty;
    }

    /** The show id of a series video id: "tt1:1:2" gives "tt1", "kitsu:5:3" gives "kitsu:5". */
    public static String metaIdOf(String videoId) {
        if (videoId == null) return "";
        String[] parts = videoId.split(":");
        if (parts.length >= 2 && "kitsu".equals(parts[0])) return parts[0] + ":" + parts[1];
        return parts.length == 0 ? "" : parts[0];
    }

    /** Rate limit, latch and log de-duplication for the checks. Thread-safe. */
    public static final class Scheduler {
        private final Set<String> tried = new HashSet<String>();
        private long lastCheckMs = Long.MIN_VALUE / 2;
        private String loggedKey = "";

        /**
         * One check. Returns null when the scan must start now (the latch is set: a second call for the
         * same video id answers "tried"), {@code "tick"} when called again within {@link #TICK_MS}, else the
         * refusal reason of {@link #admit}.
         */
        public synchronized String decide(long nowMs, In in) { return decideWith(nowMs, in, false); }
        /** CR-19: like {@link #decide}, using {@link #admitText} so movies enter text-only scan. */
        public synchronized String decideText(long nowMs, In in) { return decideWith(nowMs, in, true); }
        private String decideWith(long nowMs, In in, boolean allowMovie) {
            if (in != null && in.vid != null && tried.contains("p:" + in.vid)) return "tried";
            if (nowMs - lastCheckMs < TICK_MS) return "tick";
            lastCheckMs = nowMs;
            String why = allowMovie ? admitText(in) : admit(in);
            if (why == null) tried.add("p:" + in.vid);
            return why;
        }

        /** True once per (vid, reason) change: the refusal line is logged, a repeat is not. */
        public synchronized boolean shouldLog(String vid, String reason) {
            if ("tick".equals(reason) || "tried".equals(reason)) return false;
            String key = vid + "|" + reason;
            if (key.equals(loggedKey)) return false;
            loggedKey = key;
            return true;
        }

        /** This video id's scan was admitted, or its audio job gave it one. */
        public synchronized boolean latched(String vid) {
            return vid != null && tried.contains("p:" + vid);
        }

        /**
         * Another job already gave this episode its text scan (the scan rides the playing
         * episode's audio job inside the runner): latch it here too, so the poll does not
         * queue a second, duplicate text job for the same episode.
         */
        public synchronized void markTried(String vid) {
            if (vid != null && !vid.isEmpty()) tried.add("p:" + vid);
        }

        /**
         * The queued scan for this video id was dropped before it ran: admit it again
         * if the episode plays. A preempted episode that is not requeued is dropped
         * the same way, so revisiting it still serves it.
         */
        public synchronized void untried(String vid) {
            if (vid != null && !vid.isEmpty()) tried.remove("p:" + vid);
        }
    }

    /**
     * Dwell, rate limit, latch and log de-duplication for the playing episode's audio job.
     * The dwell counts only while the same video id stays the playing candidate: hopping to
     * another episode restarts it, so quick hops never admit. Thread-safe.
     */
    public static final class AudioScheduler {
        private final Set<String> tried = new HashSet<String>();
        private long lastCheckMs = Long.MIN_VALUE / 2;
        private long lastFastCheckMs = Long.MIN_VALUE / 2;
        private String candVid = "";
        private long candSinceMs;
        private String loggedKey = "";

        /**
         * One check. Returns null when the audio job must start now (the latch is set: a second
         * call for the same video id answers "tried"), {@code "tick"} within {@link #TICK_MS},
         * else the refusal reason of {@link #audioAdmit} (dwell filled in here).
         */
        public synchronized String decide(long nowMs, AudioIn in) {
            // The candidate follows EVERY sighting, before the latch and tick answers: a hop
            // onto an already-tried episode (or inside the tick) must still break the dwell,
            // or the previous candidate keeps accruing dwell while another episode plays.
            if (in != null && in.vid != null && !in.vid.isEmpty() && !in.vid.equals(candVid)) {
                candVid = in.vid;
                candSinceMs = nowMs;
            }
            if (in != null && in.vid != null && tried.contains("a:" + in.vid)) return "tried";
            if (nowMs - lastCheckMs < TICK_MS) return "tick";
            if (in == null || in.vid == null || in.vid.isEmpty()) {
                if (in != null && in.durSec > 0) lastCheckMs = nowMs;
                return audioAdmit(in);
            }
            in.dwellMs = nowMs - candSinceMs;
            String why = audioAdmit(in);
            if (in.durSec > 0 && !"governor".equals(why)) lastCheckMs = nowMs;
            if (why == null) tried.add("a:" + in.vid);
            return why;
        }

        /**
         * One fast check (stream pick): null admits the audio job now under the same
         * latch as {@link #decide} (a later decide answers "tried"), {@code "tick"}
         * within its own {@link #TICK_MS} cadence, else the refusal of
         * {@link #fastAdmit}. The dwell candidate follows every sighting exactly as in
         * decide, so calling this first each poll never changes the dwell maths.
         */
        public synchronized String decideFast(long nowMs, AudioIn in, boolean templateReady) {
            return decideFast(nowMs, in, templateReady, false);
        }

        /** Same fast check when either a season template or a show theme clip is available. */
        public synchronized String decideFast(long nowMs, AudioIn in, boolean templateReady, boolean themeReady) {
            return decideFast(nowMs, in, templateReady, themeReady, false);
        }

        /** Same fast check when a template, a theme clip, or cached season references are available. */
        public synchronized String decideFast(long nowMs, AudioIn in, boolean templateReady, boolean themeReady,
                                              boolean cachedRefsReady) {
            if (in != null && in.vid != null && !in.vid.isEmpty() && !in.vid.equals(candVid)) {
                candVid = in.vid;
                candSinceMs = nowMs;
                lastFastCheckMs = Long.MIN_VALUE / 2;
            }
            if (in != null && in.vid != null && tried.contains("a:" + in.vid)) return "tried";
            if (!themeReady && nowMs - lastFastCheckMs < TICK_MS) return "tick";
            String why = fastAdmit(in, templateReady, themeReady, cachedRefsReady);
            if (in != null && in.durSec > 0 && !"governor".equals(why)) lastFastCheckMs = nowMs;
            if (why == null) tried.add("a:" + in.vid);
            return why;
        }

        /** When this video id was first sighted as the playing candidate, 0 when it is not the candidate. */
        public synchronized long candidateSinceMs(String vid) {
            return vid != null && vid.equals(candVid) ? candSinceMs : 0L;
        }

        /** True once this video id's audio job has been admitted (ran, whatever its outcome). */
        public synchronized boolean tried(String vid) {
            return vid != null && tried.contains("a:" + vid);
        }

        /** Same latch read without the `tried` name (trigger flash-IO skip keeps the settled-wiring rule clean). */
        public synchronized boolean latched(String vid) {
            return vid != null && tried.contains("a:" + vid);
        }

        /**
         * The player session ended: forget the dwell candidate. Without this, closing the
         * player and reopening the same episode counts the time away as on-screen dwell
         * and admits the job at once instead of after a fresh {@link #AUDIO_DWELL_MS}.
         */
        public synchronized void resetCandidate() {
            candVid = "";
            candSinceMs = 0;
        }

        /**
         * A language restart of this video id's audio job: forget the admission latch and
         * count the dwell as already served, so the restarted job admits at once (the single
         * worker still serializes it behind the cancelled one).
         */
        public synchronized void restartAdmission(String vid, long nowMs) {
            if (vid == null || vid.isEmpty()) return;
            tried.remove("a:" + vid);
            candVid = vid;
            candSinceMs = nowMs - AUDIO_DWELL_MS;
        }

        /**
         * A next-episode job for this episode already ran to its end while the episode
         * plays: it served as this episode's audio job, so no second one starts when it
         * ended without a stored marker.
         */
        public synchronized void markTried(String vid) {
            if (vid != null && !vid.isEmpty()) tried.add("a:" + vid);
        }

        /**
         * The queued job for this video id was dropped before it ran: admit it again
         * if the episode plays. A preempted episode that is not requeued is dropped
         * the same way, so revisiting it still serves it.
         */
        public synchronized void untried(String vid) {
            if (vid != null && !vid.isEmpty()) tried.remove("a:" + vid);
        }

        /** True once per (vid, reason) change: the refusal line is logged, a repeat is not. */
        public synchronized boolean shouldLog(String vid, String reason) {
            if ("tick".equals(reason) || "tried".equals(reason)) return false;
            String key = vid + "|" + reason;
            if (key.equals(loggedKey)) return false;
            loggedKey = key;
            return true;
        }
    }
}
