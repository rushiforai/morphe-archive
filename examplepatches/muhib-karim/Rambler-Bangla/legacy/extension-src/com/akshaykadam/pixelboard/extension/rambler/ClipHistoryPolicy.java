package com.akshaykadam.pixelboard.extension.rambler;

/** Android InputType/EditorInfo constants, kept SDK-free for host tests. */
public final class ClipHistoryPolicy {
    static final long FRESH_AFTER_MS = 10_000, FRESH_BEFORE_MS = 1_000;
    private ClipHistoryPolicy() {}

    public static boolean privateEditor(int inputType, int imeOptions) {
        int kind = inputType & 0xf, variation = inputType & 0xff0;
        boolean pw = (kind == 1 && (variation == 0x80 || variation == 0x90 || variation == 0xe0)) || (kind == 2 && variation == 0x10);
        return pw || (imeOptions & 0x1000000) != 0;
    }

    public static boolean showHistory(int inputType, int imeOptions, boolean enabled, boolean incognito) {
        return (inputType & 0xf) != 0 && !privateEditor(inputType, imeOptions) && enabled && !incognito;
    }

    public static boolean recordClip(boolean inputStarted, int inputType, int imeOptions, boolean enabled, boolean incognito, boolean sensitive, boolean masked) {
        return enabled && !incognito && !sensitive && !masked && !(inputStarted && privateEditor(inputType, imeOptions));
    }

    public static boolean fresh(long clipTimestamp, long now) {
        return clipTimestamp > 0 && now - clipTimestamp <= FRESH_AFTER_MS && clipTimestamp - now <= FRESH_BEFORE_MS;
    }

    /** Tracks monotonic elapsedRealtime private windows across focus changes. Main thread only. */
    public static final class PrivateWindow {
        static final long SLACK_MS = 1_000, MERGE_MS = 20_000;
        private long start = -1, end = -1;
        private boolean open;

        public void enter(long elapsed) { if (!open && (start < 0 || elapsed - end > MERGE_MS)) start = elapsed; open = true; }
        public void leave(long elapsed) { if (!open) return; open = false; end = elapsed; }
        public boolean covers(long clipWall, long nowWall, long nowElapsed) {
            long clip = clipWall - (nowWall - nowElapsed);
            return start >= 0 && clip >= start - SLACK_MS && (open || clip <= end + SLACK_MS);
        }
    }

    public static boolean sameClip(long embeddedTimestamp, long fetchedTimestamp) { return embeddedTimestamp > 0 && embeddedTimestamp == fetchedTimestamp; }
}
