package app.template.extension.fotmob;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * The ids of the leagues or teams the user follows, as FotMob itself knows them: the set its own
 * "is this a favourite" check reads, handed over each time FotMob builds it. Until the first one of
 * a run arrives, the set of the run before answers (it is saved as plain text), so the first match
 * list of a start does not lose followed teams. Pure Java: FollowedIdsTest.
 */
final class FollowedIds {
    /** Null until FotMob or the saved text gave a set; an empty set means "follows nothing". */
    private Set<Integer> ids;
    private boolean fromApp;

    /** The ids known right now; null while nothing is known, then nobody may conclude "not followed". */
    synchronized Set<Integer> get() {
        return ids;
    }

    /** FotMob's current set. Returns the text to save when it differs from what was known, else null. */
    synchronized String update(Collection<?> fresh) {
        Set<Integer> next = new HashSet<>();
        for (Object id : fresh) {
            if (id instanceof Integer && (Integer) id > 0) next.add((Integer) id);
        }
        fromApp = true;
        if (next.equals(ids)) return null;
        ids = Collections.unmodifiableSet(next);
        return encode(next);
    }

    /** The text saved by an earlier run (null when there is none); FotMob's own set of this run wins. */
    synchronized void restore(String saved) {
        if (fromApp || saved == null) return;
        ids = Collections.unmodifiableSet(decode(saved));
    }

    private static String encode(Set<Integer> ids) {
        StringBuilder text = new StringBuilder(ids.size() * 8);
        for (Integer id : ids) {
            if (text.length() > 0) text.append(',');
            text.append(id);
        }
        return text.toString();
    }

    private static Set<Integer> decode(String text) {
        Set<Integer> ids = new HashSet<>();
        for (String part : text.split(",")) {
            int id = CountryData.parseInt(part);
            if (id > 0) ids.add(id);
        }
        return ids;
    }
}
