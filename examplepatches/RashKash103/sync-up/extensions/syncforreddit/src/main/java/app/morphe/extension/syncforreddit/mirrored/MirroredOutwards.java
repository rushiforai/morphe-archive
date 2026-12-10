package app.morphe.extension.syncforreddit.mirrored;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.http.instagram.InstagramLinks;
import app.morphe.extension.syncforreddit.http.x.XLinks;

/**
 * Everything Sync hands out, with the mirror taken back off it.
 *
 * <p>A mirrored post is named like a Reddit thread so that Sync will open it, and that name is
 * useless to anybody else: it points at a post Reddit has never had. Its pictures, worse, point
 * at a server the reader runs — and handing that out tells whoever receives it that they run one
 * and where.
 *
 * <p>Sync offers several addresses for a post — the permalink, the comments, the link itself —
 * built in different places, but all of them end up in one of five methods on its own helper.
 * So this is asked once on each, and asks every mirror in turn.
 *
 * @noinspection unused
 */
public final class MirroredOutwards {
    private MirroredOutwards() {}

    /**
     * @return The same text with any address of ours replaced by the one the reader means.
     *         Anything else is returned untouched, which is almost always: an id of ours cannot
     *         occur by accident.
     */
    public static String outwards(@Nullable String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        try {
            return XLinks.outwards(InstagramLinks.outwards(text));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not rewrite what was shared: " + ex);
            return text;
        }
    }

    /** The same, for the places Sync hands over a {@link CharSequence} with its spans. */
    public static CharSequence outwards(@Nullable CharSequence text) {
        if (text == null || text.length() == 0) {
            return text;
        }
        try {
            String written = text.toString();
            String rewritten = outwards(written);
            return written.equals(rewritten) ? text : rewritten;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not rewrite what was copied: " + ex);
            return text;
        }
    }

    /**
     * @return An address with the reader's own instance taken out of it, and nothing else
     *         changed. This is the one that matters for privacy rather than for tidiness.
     */
    public static String outwardsToTheInstance(@Nullable String address) {
        if (address == null || address.isEmpty()) {
            return address;
        }
        try {
            return XLinks.outwardsToTheInstance(
                    InstagramLinks.outwardsToTheInstance(address));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not rewrite an address: " + ex);
            return address;
        }
    }
}
