package app.tikkamasalla.stremio.introskip;

/**
 * Pure decision for the pre-frame skip (no Android classes), unit tested standalone
 * (standalone PreSkipTest): may an auto-skip seek fire before the first moving picture?
 *
 * <p>An auto-skip whose segment starts at 0:00 used to fire about a second into playback
 * (the poll waits for steady playing), so the viewer saw the intro start, then a frozen
 * picture while the seek re-buffered. When the segment is already known before playback
 * has ever moved - still buffering, or held paused at the start position - the same seek
 * can fire at once: the player only ever decodes from the segment end, under the loading
 * screen. Nothing ever waits for this: no prepare hold, no delay. Data that lands after
 * motion starts keeps the normal auto-skip.
 *
 * <p>Thresholds. EPISODE_START_MAX_S (5 s) is a scope limit only: a segment may
 * pre-skip at all only when it begins within the first 5 s, far below a real cold
 * open (30 s and up), which must be watched. It never lets playback at 0:00 jump
 * into a later-starting segment: LEAD_S (0.5 s) separately requires the start
 * position to sit no more than 0.5 s before the segment start, so from 0:00 only
 * a segment starting at or before 0.5 s can fire, and one starting at 2 s keeps
 * the normal auto-skip after 2 s of picture. The 5 s bound matters when playback
 * (re)starts inside the segment (a resume at or inside its start). LEAD_S exists
 * because sources disagree by about half a second at a 0:00 boundary (the engine
 * already tolerates 0.4 s at a segment end); more lead would skip content nobody
 * asked to skip. MIN_REMAIN_S mirrors the engine's 3 s guard (an auto-skip with
 * under 3 s to jump is not worth a seek).
 */
final class PreSkip {
    /** Scope: a segment may pre-skip only when it starts within this of 0:00 (LEAD_S gates firing from 0:00). */
    static final double EPISODE_START_MAX_S = 5.0;
    /** The start position may sit this far before the segment start (source jitter at 0:00). */
    static final double LEAD_S = 0.5;
    /** The segment counts as over this far before its end (same margin as segmentAt). */
    static final double END_MARGIN_S = 0.4;
    /** Under this much segment left, playing through beats a seek (the engine's 3 s guard). */
    static final double MIN_REMAIN_S = 3.0;
    /** The position may drift this far from the start position and still count as "not moved". */
    static final double STILL_TOL_S = 0.5;

    // SkipPlayer playback states (Media3 numbering), mirrored so this class stays pure.
    static final int STATE_BUFFERING = 2;
    static final int STATE_READY = 3;

    private PreSkip() {
    }

    /**
     * Null when the pre-frame seek may fire, else the reason it may not (for logs and tests).
     * Every input is a primitive snapshot taken by the caller on the main thread: the
     * settings and segment filters are evaluated by the engine's own wantsAuto/segmentAt
     * rules and passed in as {@code typeEnabled}/{@code autoWanted}, so this decision can
     * never widen what the normal auto-skip would do. {@code initialPos} < 0 = unknown.
     * {@code durationSec} <= 0 = unknown (no EOF cap then, as in segmentAt).
     */
    static String denyReason(boolean media3, boolean enabled, boolean movieOrUnresolved,
                             boolean typeEnabled, boolean autoWanted, boolean alreadySkipped,
                             boolean attempted, boolean everPlayed, boolean userSeeked, int state,
                             double segStart, double segEnd, double pos, double initialPos,
                             double durationSec) {
        if (!media3) return "engine";
        if (!enabled) return "disabled";
        if (movieOrUnresolved) return "movie";
        if (attempted) return "attempted";
        if (alreadySkipped) return "already-skipped";
        if (!typeEnabled) return "type-off";
        if (!autoWanted) return "not-auto";
        if (state != STATE_BUFFERING && state != STATE_READY) return "state";
        if (everPlayed) return "playing";
        if (userSeeked) return "user-seek";
        if (!(segEnd > segStart) || segStart < 0 || pos != pos) return "bad-segment";
        if (segStart > EPISODE_START_MAX_S) return "not-at-start";
        if (initialPos < 0) return "no-initial";
        if (Math.abs(pos - initialPos) > STILL_TOL_S) return "moved";
        if (pos < segStart - LEAD_S) return "before-segment";
        double limit = segEnd - END_MARGIN_S;
        if (durationSec > 0) limit = Math.min(limit, durationSec - 1.25);
        if (pos >= limit) return "past-segment";
        if (segEnd - pos < MIN_REMAIN_S) return "under-3s";
        return null;
    }

    /**
     * True while the Skip button for an at-start segment must stay hidden: the first
     * frame has not rendered, so the button would flash over the loading screen for a
     * segment the pre-frame skip is about to jump past (or, when the skip is denied,
     * the button simply appears with the picture instead). Pure.
     */
    static boolean holdButtonBeforeFirstFrame(boolean firstFrameRendered, double segStart) {
        return !firstFrameRendered && segStart <= EPISODE_START_MAX_S;
    }

    /** How long the button hold lasts when the first frame never renders (uptime ms). */
    static final long HOLD_MAX_MS = 10000L;

    /**
     * Time-bounded hold: the button must not stay hidden for ever when the
     * first-picture callback never arrives. elapsedMs is now - firstReadyAt
     * (or now - attachedAt when READY was never seen). Pure.
     */
    static boolean holdButtonBeforeFirstFrame(boolean firstFrameRendered, double segStart,
                                              long elapsedMs) {
        return !firstFrameRendered && segStart <= EPISODE_START_MAX_S && elapsedMs < HOLD_MAX_MS;
    }

    /** m:ss clock for the post-skip notice: 0 -> "0:00", 95 -> "1:35", 600 -> "10:00". Pure. */
    static String clock(double seconds) {
        long total = Math.max(0L, Math.round(seconds));
        long minutes = total / 60L;
        long secs = total % 60L;
        return minutes + ":" + (secs < 10L ? "0" : "") + secs;
    }

    /** The post-frame notice text: "Intro skipped (0:00 to 1:35)". Pure. */
    static String notice(String skippedText, double startSeconds, double endSeconds) {
        return skippedText + " (" + clock(startSeconds) + " to " + clock(endSeconds) + ")";
    }

    /** Suffix marking a skip notice as undoable: the pill text keeps the skip fact first. Pure. */
    static final String UNDO_SUFFIX = " \u2014 Undo";

    /** The notice text with the way back appended: "Intro skipped (0:00 to 1:35) \u2014 Undo". Pure. */
    static String undoText(String noticeText) {
        return (noticeText == null ? "" : noticeText) + UNDO_SUFFIX;
    }

    /**
     * Where an undo of an automatic skip lands (uptime ms): the watched position before the
     * skip, never forward and never negative. -1 when there is nothing valid to go back to
     * (unknown origin, or the origin is not before the skip target). Pure.
     */
    static long undoSeekMs(double fromSec, double targetSec) {
        if (fromSec != fromSec || targetSec != targetSec) return -1L;
        if (!(fromSec >= 0.0) || !(targetSec > 0.0)) return -1L;
        if (!(fromSec < targetSec)) return -1L;
        long ms = Math.round(fromSec * 1000.0);
        return ms < 0L ? -1L : ms;
    }
}
