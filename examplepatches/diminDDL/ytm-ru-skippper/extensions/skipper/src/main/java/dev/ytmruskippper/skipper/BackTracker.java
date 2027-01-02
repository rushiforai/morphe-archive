package dev.ytmruskippper.skipper;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Notices when the user goes back to a track that was just skipped, and lets the track play once
 * they did so often enough.
 * <p>
 * The app does not report how a track was reached. Going back is recognized by the order of the
 * tracks instead: the skipped track plays again right after the track that had followed it. That
 * also happens when a short queue repeats, so it does not count when that other track had time to
 * play to its end.
 */
final class BackTracker {
    /** Going back counts again from one when the previous time was longer ago than this. */
    static final long WINDOW_MS = 10 * 60 * 1000;
    private static final int MAX_TRACKS = 64;
    /** A track that ended can have played slightly shorter than its duration. */
    private static final long END_TOLERANCE_MS = 3000;

    private static final class Skip {
        String followedBy;
        int timesBack;
        long lastBack;
    }

    private final Map<String, Skip> skips = new LinkedHashMap<String, Skip>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Skip> eldest) {
            return size() > MAX_TRACKS;
        }
    };
    private final Set<String> allowed = new HashSet<>();

    private String current;
    private boolean currentSkipped;
    private long currentSince;

    /**
     * @param previousDuration Duration of the track that played until now, or 0 if unknown.
     * @param backsToAllow     How many times to go back before the track is allowed, or 0 for never.
     */
    void onTrack(String videoId, long now, long previousDuration, int backsToAllow) {
        if (videoId.equals(current)) return;
        String previous = current;
        boolean previousEnded = previousDuration > 0 && now - currentSince >= previousDuration - END_TOLERANCE_MS;
        if (currentSkipped) skips.get(previous).followedBy = videoId;
        current = videoId;
        currentSkipped = false;
        currentSince = now;

        Skip skip = skips.get(videoId);
        if (skip == null || previous == null || !previous.equals(skip.followedBy) || previousEnded) return;
        skip.timesBack = now - skip.lastBack > WINDOW_MS ? 1 : skip.timesBack + 1;
        skip.lastBack = now;
        if (backsToAllow > 0 && skip.timesBack >= backsToAllow) allowed.add(videoId);
    }

    /** Call when the current track was skipped. */
    void onSkipped() {
        if (current == null) return;
        if (!skips.containsKey(current)) skips.put(current, new Skip());
        currentSkipped = true;
    }

    /** Whether the user went back to this track often enough. Lasts until the app closes. */
    boolean isAllowed(String videoId) {
        return allowed.contains(videoId);
    }

    /** How many times the user recently went back to this track. */
    int timesBack(String videoId, long now) {
        Skip skip = skips.get(videoId);
        return skip == null || now - skip.lastBack > WINDOW_MS ? 0 : skip.timesBack;
    }
}
