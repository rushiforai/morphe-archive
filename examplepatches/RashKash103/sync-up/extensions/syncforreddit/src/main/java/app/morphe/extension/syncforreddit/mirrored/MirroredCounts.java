package app.morphe.extension.syncforreddit.mirrored;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What a mirrored post carries beside itself, kept where the views can find it.
 *
 * <p>A repost is the clearest case: X has them, Reddit does not, and there is nowhere in the
 * shape Sync parses to put one. So it is kept here, beside the post rather than inside it, and
 * looked up by the same id the rest of the mirror layer works from.
 *
 * <p>The author's picture is here for a different reason. It <i>does</i> have a field, and Sync
 * does store it — but the comments screen's own toolbar draws the <b>subreddit's</b> icon
 * rather than the author's, and for a mirror there is no subreddit, so it falls back to the
 * generic letter. The toolbar is settled from the view rather than from the post, so it has
 * nothing to read a picture off: it is noted here as the thread is built and looked up by the
 * id the screen was started with.
 *
 * <p><b>Bounded and allowed to forget.</b> This is drawn into a chip, and a chip that is not
 * drawn is a far smaller matter than a map that grows for as long as the app is open. If the
 * process has been away the count is simply not known and the chip is left out, which reads as
 * a post that had no reposts rather than as anything broken.
 */
public final class MirroredCounts {
    /** How many posts' counts are worth keeping. A feed holds far fewer than this at once. */
    private static final int ENOUGH = 256;

    private static final Map<String, Integer> reposts =
            new LinkedHashMap<String, Integer>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > ENOUGH;
                }
            };

    private static final Map<String, String> pictures =
            new LinkedHashMap<String, String>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > ENOUGH;
                }
            };

    private MirroredCounts() {}

    /** Called as a mirrored post is built, with however many times it has been passed on. */
    public static synchronized void noteReposts(String id, int count) {
        if (id != null && !id.isEmpty() && count > 0) {
            reposts.put(id, count);
        }
    }

    /** Called as a mirrored post is built, with where its author's own picture is. */
    public static synchronized void notePicture(String id, String address) {
        if (id != null && !id.isEmpty() && address != null && !address.isEmpty()) {
            pictures.put(id, address);
        }
    }

    /** @return Where the author's picture is, or null where that is not known. */
    public static synchronized String pictureOf(String id) {
        return id == null ? null : pictures.get(id);
    }

    /** @return How many times it was passed on, or nought where that is not known. */
    public static synchronized int repostsOf(String id) {
        Integer held = id == null ? null : reposts.get(id);
        return held == null ? 0 : held;
    }
}
