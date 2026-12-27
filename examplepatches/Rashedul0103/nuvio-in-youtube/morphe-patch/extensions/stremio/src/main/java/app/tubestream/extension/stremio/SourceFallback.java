package app.tubestream.extension.stremio;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Remembers which sources failed for the current video and when to stop switching. Plain Java. */
final class SourceFallback {
    static final int MAX_SWITCHES = 3;

    private final Set<String> failed = new HashSet<>();
    private String videoId;

    /** Records a failure; true if another source may still be tried automatically. */
    boolean fail(String id, String url) {
        if (!Objects.equals(id, videoId)) {
            failed.clear();
            videoId = id;
        }
        failed.add(url);
        return failed.size() <= MAX_SWITCHES;
    }

    boolean hasFailed(String url) { return failed.contains(url); }

    int failures() { return failed.size(); }

    /** The user chose again, so start counting afresh. */
    void reset() { failed.clear(); }
}
