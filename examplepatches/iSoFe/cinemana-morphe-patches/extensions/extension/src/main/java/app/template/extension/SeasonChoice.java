package app.template.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Pure selection policy over the native episode-status snapshot; never starts playback. */
final class SeasonChoice {
    static final class Episode {
        final Object model;
        final int number;
        final boolean watched;
        final long progress;
        Episode(Object model, int number, boolean watched, long progress) {
            this.model = model; this.number = number; this.watched = watched; this.progress = progress;
        }
    }
    static Episode choose(List<Episode> episodes) {
        if (episodes == null || episodes.isEmpty()) return null;
        List<Episode> ordered = new ArrayList<>(episodes);
        Collections.sort(ordered, new Comparator<Episode>() {
            @Override public int compare(Episode a, Episode b) { return Integer.compare(a.number, b.number); }
        });
        int reached = -1;
        for (int i = 0; i < ordered.size(); i++) {
            Episode e = ordered.get(i);
            if (e.watched || e.progress > 0) reached = i;
        }
        if (reached < 0) return ordered.get(0);
        Episode last = ordered.get(reached);
        return last.watched && reached + 1 < ordered.size() ? ordered.get(reached + 1) : last;
    }
}
