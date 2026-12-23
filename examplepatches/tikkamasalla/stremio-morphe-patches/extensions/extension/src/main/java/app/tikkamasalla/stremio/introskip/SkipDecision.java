package app.tikkamasalla.stremio.introskip;

/**
 * Pure extraction of the poll-loop automatic-skip decision from
 * introskip/IntroSkipBridge.java:915-1094, 1883-1952, 5456-5555.
 */
public final class SkipDecision {

    public enum Action {
        SKIP,
        BUTTON,
        NOTHING
    }

    /** GUESS: ExoPlayer Player.STATE_BUFFERING constant value, read at introskip/IntroSkipBridge.java:1006. */
    public static final int STATE_BUFFERING = 2;
    /** Forward lag threshold (15 s comment at introskip/IntroSkipBridge.java:1053,1914), read at 1064,1916. */
    public static final double SEEK_HOLD_FORWARD_LAG_S = 15.0;
    /** GUESS: Rewind lead threshold (> 2 s comment at introskip/IntroSkipBridge.java:972,976,1908), read at 1926,1940. */
    public static final double SEEK_HOLD_LEAD_S = 2.0;

    public final Action action;
    public final String reason;
    public final boolean currentBySeek;
    public final boolean currentByJump;
    public final String seekHoldKey;

    public SkipDecision(Action action, String reason,
            boolean currentBySeek, boolean currentByJump, String seekHoldKey) {
        this.action = action;
        this.reason = reason;
        this.currentBySeek = currentBySeek;
        this.currentByJump = currentByJump;
        this.seekHoldKey = seekHoldKey;
    }

    /**
     * Plain snapshot of every input read by the skip decision in introskip/IntroSkipBridge.java.
     */
    public static final class Snapshot {
        /** state: introskip/IntroSkipBridge.java:880,1006 */
        public int state;
        /** playing: introskip/IntroSkipBridge.java:881,1029,1090 */
        public boolean playing;
        /** pos: introskip/IntroSkipBridge.java:883,1032,1059,1901 */
        public double pos;
        /** durationMs: introskip/IntroSkipBridge.java:884,1032,1889,1893 */
        public long durationMs;
        /** now: introskip/IntroSkipBridge.java:892,1006,1007,1033,1066,1067,1089 */
        public long now;
        /** IntroSkipPrefs.isEnabled(activity): introskip/IntroSkipBridge.java:915 */
        public boolean enabled;
        /** movie: introskip/IntroSkipBridge.java:935 */
        public boolean movie;
        /** jumpedBack: introskip/IntroSkipBridge.java:961,1027,1040,1066 */
        public boolean jumpedBack;
        /** jumpedForward: introskip/IntroSkipBridge.java:962,1028,1067 */
        public boolean jumpedForward;
        /** jumped: introskip/IntroSkipBridge.java:963,1026,1039,1058 */
        public boolean jumped;
        /** flowTicks: introskip/IntroSkipBridge.java:967,969,1029,1088 */
        public int flowTicks;
        /** steadyTicks: introskip/IntroSkipBridge.java:970,1088 */
        public int steadyTicks;
        /** firstPlayingAt: introskip/IntroSkipBridge.java:986,1033,1089 */
        public long firstPlayingAt;
        /** guardUntil: introskip/IntroSkipBridge.java:1001,1007,1024 */
        public long guardUntil;
        /** skippedAt: introskip/IntroSkipBridge.java:1006,2050 */
        public long skippedAt;
        /** seekHoldKey: introskip/IntroSkipBridge.java:1038,1041,1070,1939 */
        public String seekHoldKey;
        /** Held segment s.startSeconds (NaN if absent): introskip/IntroSkipBridge.java:1939-1940 */
        public double seekHoldStartSeconds = Double.NaN;
        /** Held segment s.endSeconds (NaN if absent): introskip/IntroSkipBridge.java:1939-1940 */
        public double seekHoldEndSeconds = Double.NaN;
        /** segment == current: introskip/IntroSkipBridge.java:1049,1050 */
        public boolean sameCurrent;
        /** currentBySeek: introskip/IntroSkipBridge.java:1049,1069,1084 */
        public boolean currentBySeek;
        /** currentByJump: introskip/IntroSkipBridge.java:1058,1083,1091 */
        public boolean currentByJump;
        /** lastSeekKeyAt: introskip/IntroSkipBridge.java:1066,1067 */
        public long lastSeekKeyAt;
        /** inheritSeek: introskip/IntroSkipBridge.java:1069 */
        public boolean inheritSeek;
        /** jumpCount (jumpSkips.get(segment.key()), 0 if null): introskip/IntroSkipBridge.java:1080,1083 */
        public int jumpCount;
        /** skippedAlready / wasSkipped(segment): introskip/IntroSkipBridge.java:1068,1082,1883 */
        public boolean skippedAlready;
        /** recaps (IntroSkipPrefs.isRecapsEnabled): introskip/IntroSkipBridge.java:1890,1897 */
        public boolean recaps;
        /** creditsOff (IntroSkipPrefs.isCreditsOff): introskip/IntroSkipBridge.java:1891,1898 */
        public boolean creditsOff;
        /** previews (IntroSkipPrefs.isPreviewsEnabled): introskip/IntroSkipBridge.java:1892,1899,1949 */
        public boolean previews;
        /** creditsAuto (IntroSkipPrefs.isCreditsAuto): introskip/IntroSkipBridge.java:1950 */
        public boolean creditsAuto;
        /** manualMode (IntroSkipPrefs.isManualMode): introskip/IntroSkipBridge.java:1949,1951 */
        public boolean manualMode;
        /** segment.startSeconds: introskip/IntroSkipBridge.java:5457,1901 */
        public double startSeconds;
        /** segment.endSeconds: introskip/IntroSkipBridge.java:5458,1900 */
        public double endSeconds;
        /** segment.label (null when no candidate segment): introskip/IntroSkipBridge.java:5460,5525-5539 */
        public String label;
        /** segment.source: introskip/IntroSkipBridge.java:5461,5548 */
        public String source;
        /** segment.toEnd: introskip/IntroSkipBridge.java:5463 */
        public boolean toEnd;
        /** segment.groupDurationSeconds: introskip/IntroSkipBridge.java:5465 */
        public double groupDurationSeconds;
        /** segment.buttonOnly: introskip/IntroSkipBridge.java:5467,1947 */
        public boolean buttonOnly;
    }

    public static SkipDecision decide(Snapshot s) {
        if (!s.enabled) { // introskip/IntroSkipBridge.java:915
            return new SkipDecision(Action.NOTHING, "disabled", false, false, s.seekHoldKey);
        }
        if (s.movie) { // introskip/IntroSkipBridge.java:935
            return new SkipDecision(Action.NOTHING, "movie", false, false, s.seekHoldKey);
        }
        boolean jumped = s.jumped;
        boolean jumpedBack = s.jumpedBack;
        boolean jumpedForward = s.jumpedForward;
        int flowTicks = s.flowTicks;
        if (s.guardUntil != 0L) { // introskip/IntroSkipBridge.java:1001-1030
            boolean seekBuffering = s.state == STATE_BUFFERING && s.now - s.skippedAt < 6000L;
            if (s.now < s.guardUntil || seekBuffering) {
                return new SkipDecision(Action.NOTHING, "guard", s.currentBySeek, s.currentByJump, s.seekHoldKey);
            }
            jumped = false;
            jumpedBack = false;
            jumpedForward = false;
            if (s.playing) flowTicks = 3;
        }
        if (s.label == null) { // introskip/IntroSkipBridge.java:1032,1903
            return new SkipDecision(Action.NOTHING, "no_segment", false, false, releaseHold(s));
        }
        boolean postCredits = "post_credits".equals(s.label); // introskip/IntroSkipBridge.java:5526
        boolean recap = "recap".equals(s.label); // introskip/IntroSkipBridge.java:5530
        boolean credits = "credits".equals(s.label); // introskip/IntroSkipBridge.java:5534
        boolean preview = "preview".equals(s.label); // introskip/IntroSkipBridge.java:5538
        if (postCredits) { // introskip/IntroSkipBridge.java:1896
            return new SkipDecision(Action.NOTHING, "post_credits", false, false, releaseHold(s));
        }
        if (!s.recaps && recap) { // introskip/IntroSkipBridge.java:1897
            return new SkipDecision(Action.NOTHING, "recaps_off", false, false, releaseHold(s));
        }
        if (s.creditsOff && credits) { // introskip/IntroSkipBridge.java:1898
            return new SkipDecision(Action.NOTHING, "credits_off", false, false, releaseHold(s));
        }
        if (!s.previews && preview) { // introskip/IntroSkipBridge.java:1899
            return new SkipDecision(Action.NOTHING, "previews_off", false, false, releaseHold(s));
        }
        double eofSeekCap = s.durationMs > 0L
                ? (s.durationMs - 1000.0) / 1000.0 - 0.25 : Double.MAX_VALUE; // introskip/IntroSkipBridge.java:1893-1894
        double endLimit = Math.min(s.endSeconds - 0.4, eofSeekCap); // introskip/IntroSkipBridge.java:1900
        if (s.pos < s.startSeconds || s.pos >= endLimit) { // introskip/IntroSkipBridge.java:1901
            return new SkipDecision(Action.NOTHING, "outside_segment", false, false, releaseHold(s));
        }
        String key = s.label + "@" + s.startSeconds + "-" + s.endSeconds; // introskip/IntroSkipBridge.java:5554
        boolean autoWanted = !s.buttonOnly && (preview ? (s.previews && !s.manualMode)
                : credits ? s.creditsAuto : !s.manualMode); // introskip/IntroSkipBridge.java:1946-1952
        boolean warm = s.firstPlayingAt != 0L && s.now - s.firstPlayingAt > 3000L; // introskip/IntroSkipBridge.java:1033
        String holdKey = releaseHold(s); // introskip/IntroSkipBridge.java:1038,1937-1944
        boolean holdNow = false;
        if (jumped && warm) { // introskip/IntroSkipBridge.java:1039-1048,1912-1934
            boolean exempt = preview || (credits && autoWanted);
            boolean held = !exempt && (jumpedBack || (s.pos - s.startSeconds >= SEEK_HOLD_FORWARD_LAG_S));
            holdKey = held ? key : null;
            holdNow = held;
        }
        boolean byJump = s.sameCurrent ? s.currentByJump : jumped; // introskip/IntroSkipBridge.java:1050,1058
        boolean bySeek;
        if (s.sameCurrent) { // introskip/IntroSkipBridge.java:1049-1050
            bySeek = s.currentBySeek || holdNow;
        } else { // introskip/IntroSkipBridge.java:1059-1070
            double lag = s.pos - s.startSeconds;
            boolean forwardLagBlocked = !preview && !(credits && autoWanted) && lag >= SEEK_HOLD_FORWARD_LAG_S;
            boolean deliberateSeek = warm
                    && ((jumpedBack && s.now - s.lastSeekKeyAt < 3000L)
                    || (jumpedForward && s.now - s.lastSeekKeyAt < 1200L
                    && (s.skippedAlready || forwardLagBlocked)));
            bySeek = deliberateSeek || s.inheritSeek || key.equals(holdKey);
        }
        boolean jumpAllowed = !byJump || s.jumpCount < 3; // introskip/IntroSkipBridge.java:1083
        boolean flowReady = flowTicks >= 3 || s.steadyTicks >= 3
                || (s.firstPlayingAt != 0L && s.now - s.firstPlayingAt > 1500L); // introskip/IntroSkipBridge.java:1088-1089
        if (bySeek) return new SkipDecision(Action.BUTTON, "user_seek", bySeek, byJump, holdKey); // introskip/IntroSkipBridge.java:1084
        if (!autoWanted) { // introskip/IntroSkipBridge.java:1081,1946-1952
            String r = s.buttonOnly ? "button_only" : (credits ? "credits_manual" : "manual_mode");
            return new SkipDecision(Action.BUTTON, r, bySeek, byJump, holdKey);
        }
        if (s.skippedAlready) return new SkipDecision(Action.BUTTON, "already_skipped", bySeek, byJump, holdKey); // introskip/IntroSkipBridge.java:1082
        if (!jumpAllowed) return new SkipDecision(Action.BUTTON, "jump_limit", bySeek, byJump, holdKey); // introskip/IntroSkipBridge.java:1083
        if (!s.playing) return new SkipDecision(Action.BUTTON, "paused", bySeek, byJump, holdKey); // introskip/IntroSkipBridge.java:1090
        if (!flowReady) return new SkipDecision(Action.BUTTON, "flow_not_ready", bySeek, byJump, holdKey); // introskip/IntroSkipBridge.java:1090
        return new SkipDecision(Action.SKIP, "auto_skip", bySeek, byJump, holdKey); // introskip/IntroSkipBridge.java:1090-1092
    }

    private static String releaseHold(Snapshot s) { // introskip/IntroSkipBridge.java:1038,1937-1944
        if (s.seekHoldKey == null) return null;
        double start = Double.isNaN(s.seekHoldStartSeconds) ? s.startSeconds : s.seekHoldStartSeconds;
        double end = Double.isNaN(s.seekHoldEndSeconds) ? s.endSeconds : s.seekHoldEndSeconds;
        if (Double.isNaN(start) || Double.isNaN(end)) return null;
        return (s.pos >= end || s.pos < start - SEEK_HOLD_LEAD_S) ? null : s.seekHoldKey;
    }
}
