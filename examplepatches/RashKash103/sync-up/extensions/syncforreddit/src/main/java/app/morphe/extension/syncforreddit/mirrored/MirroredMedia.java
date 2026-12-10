package app.morphe.extension.syncforreddit.mirrored;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.comments.InlineCommentMediaPatch;
import app.morphe.extension.syncforreddit.ui.comments.VideoPosters;

/**
 * Media a mirrored reply carries, and whether it can be drawn where it sits.
 *
 * <p><b>A link inside a comment is drawn as a card, and the card carries the address as its
 * text.</b> For a mirrored reply that means the reader's own server is written on the screen,
 * under words like `GIF` — measured on a real X thread, where a reply carrying a gif read
 * `(1) https://&lt;the instance&gt;/pic/video.twimg.com%2F…`. The same reasoning that keeps the
 * instance out of everything the app hands over applies to what it draws.
 *
 * <p>What draws a picture in place of the link is {@code Show media in a comment where it sits},
 * and two things had to be true before it reached a mirrored one.
 *
 * <p><b>The shape has to be known before the comment is drawn, and for a mirror nothing said
 * it.</b> Reddit sends the size of every picture beside the comments that mention them, and
 * {@code CommentMediaSizes} reads them off the reply and waits for the few it did not send — so
 * by the time a comment reaches the screen every size is in hand. A mirrored thread never
 * reaches that interceptor: ours is registered first and answers the request outright, so the
 * body it fabricates is never read by anything downstream. Measured on a device as
 * <i>the shape of …tweet_video…mp4 is not known yet, leaving it as Sync drew it</i>, six
 * replies running, with each still measured half a second later — after the text had been
 * built. Nothing draws a comment twice, so the card stood.
 *
 * <p>So the measuring is started here, as the thread is parsed, and waited for where the
 * thread is handed back: the same bargain the Reddit path strikes, one small request against
 * every picture in the thread standing as a card.
 *
 * <p><b>Where it cannot be drawn, the link is still the instance's, and that is the deliberate
 * half.</b> A build without that patch, a reader who has left it off, or a picture whose shape
 * did not arrive inside the thread's budget, all end up with Sync making a card of the link and
 * writing the address as its text — so the reader's own server is named on the screen. The
 * alternative was linking the media on the service's own site, which names nobody, and it was
 * weighed and dropped: a reader who tapped it would leave Sync for a browser every time, and
 * the mirror exists so that they do not have to. See `XThreads.mediaIn`, which is where the
 * link is actually written.
 */
public final class MirroredMedia {
    /**
     * How long a thread waits altogether for the shapes of the pictures in it.
     *
     * <p>The same figure the Reddit path uses. It is paid once per thread rather than once per
     * picture, since the requests run alongside one another.
     */
    private static final long ASKING_TIME = 2500;

    private MirroredMedia() {}

    /**
     * @return Whether a link to the reader's own instance, written into a comment, will be
     *         drawn as the media it points at rather than as a card naming where it goes.
     *
     *         <p>Both halves are asked: the patch has to be in the build for any of the hooks
     *         to exist, and the reader has to have asked for it. Where either says no, nothing
     *         here can stop a card being made, so no address of theirs is written for one to be
     *         made of.
     */
    public static boolean drawnWhereItSits() {
        try {
            return InlineCommentMediaPatch.isPatchIncluded()
                    && InlineCommentMediaPatch.inlineEverything();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not tell how a comment draws media: " + ex);
            return false;
        }
    }

    /**
     * Called as a mirrored reply's media is written into it, with where that media is.
     *
     * @param where The address the comment will link, on the reader's own instance.
     * @param still Where the opening frame of a video or a gif is, which is what is actually
     *              drawn, or null where this is a picture and so is its own still.
     */
    public static void willBeDrawn(@Nullable String where, @Nullable String still) {
        if (where == null || where.isEmpty()) {
            return;
        }
        try {
            if (still != null && !still.isEmpty()) {
                VideoPosters.note(where, still);
                InlineCommentMediaPatch.measureSoon(still);
            } else {
                InlineCommentMediaPatch.measureSoon(where);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not measure " + where + ": " + ex);
        }
    }

    /**
     * Called where a mirrored thread is handed back, so the comments in it are drawn knowing
     * how big their pictures are.
     *
     * <p>Bounded: a picture drawn as a card this once is a far better outcome than a thread
     * that does not arrive.
     */
    public static void awaitShapes() {
        try {
            InlineCommentMediaPatch.awaitMeasures(ASKING_TIME);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not wait for the shapes: " + ex);
        }
    }
}
