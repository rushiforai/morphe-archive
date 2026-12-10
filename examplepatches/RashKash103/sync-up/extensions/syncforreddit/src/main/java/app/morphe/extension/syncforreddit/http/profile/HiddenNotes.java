package app.morphe.extension.syncforreddit.http.profile;

import androidx.annotation.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Remembers which rows a profile was not showing, so the line under the author can say so.
 *
 * <p>A merged listing holds Reddit's own entries beside ones only the archive still has, and
 * the two are indistinguishable once drawn. Nothing removed the archive's: the author took
 * them off their profile, so the wording is <i>hidden</i> rather than <i>restored</i>.
 *
 * <p>Only the remembering is here. Where it is said is shared with everything else that has
 * something to add to that line.
 *
 * @noinspection unused
 */
public final class HiddenNotes {
    /** What is said, which has to read as the author's own doing rather than as a removal. */
    static final String SAYS = "hidden";

    /** Bounded: a few pages of one profile is all that is ever drawn at once. */
    private static final int CACHE_SIZE = 512;

    private static final Map<String, String> notes =
            new LinkedHashMap<String, String>(CACHE_SIZE, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > CACHE_SIZE;
                }
            };

    private HiddenNotes() {}

    static void remember(String id) {
        if (id == null || id.isEmpty()) {
            return;
        }
        synchronized (notes) {
            notes.put(id, SAYS);
        }
    }

    /** @return What to say about this one, or null where Reddit was listing it all along. */
    @Nullable
    public static String noteFor(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        synchronized (notes) {
            return notes.get(id);
        }
    }
}
