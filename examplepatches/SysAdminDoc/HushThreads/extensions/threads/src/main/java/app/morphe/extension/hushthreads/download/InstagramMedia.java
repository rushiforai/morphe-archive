/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 539b646 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.morphe.extension.hushthreads.download;

import java.util.List;

/**
 * Instagram's media model, which Threads posts are built on, read for a save. Its getters have
 * shortened names that change with every release, so none is named here: the save patch fills
 * in the field reads and getter calls at patch time. Unpatched reads answer null or 0.
 *
 * <p>Every argument is the app's own object, handed over as an Object, of the type the method
 * names. The written bodies cast it, so a wrong type throws, and the callers catch that.
 */
@SuppressWarnings({"unused", "SameReturnValue"})
public final class InstagramMedia {
    private InstagramMedia() {
    }

    /** A Media's {@code video_versions}: the single MP4 files Threads lists for its video. */
    public static List<?> videoVersions(Object media) {
        return null;
    }

    /** A Media's {@code video_dash_manifest}: the DASH manifest its player streams, as text. */
    public static String dashManifest(Object media) {
        return null;
    }

    /** A Media's id, {@code <media pk>_<owner's pk>}. */
    public static String mediaId(Object media) {
        return null;
    }

    /** A Media's {@code user}: who posted it. */
    public static Object owner(Object media) {
        return null;
    }

    /**
     * The count already loaded for this post or reply, or -1 when hidden or unavailable.
     * Threads checks the disabled flag for true; a missing flag does not hide a present count.
     */
    public static long likeCount(Object media) {
        if (media == null) return -1;
        try {
            if (Boolean.TRUE.equals(likeCountsDisabled(media))) return -1;
            Integer count = storedLikeCount(media);
            return count == null || count < 0 ? -1L : count.longValue();
        } catch (ClassCastException notMedia) {
            return -1;
        }
    }

    private static Boolean likeCountsDisabled(Object media) {
        return null;
    }

    private static Integer storedLikeCount(Object media) {
        return null;
    }

    /** The Threads paper-plane count on this post, not the sum of reposts and quotes. */
    public static long forwardCount(Object media) {
        if (media == null) return -1;
        try {
            if (Boolean.TRUE.equals(shareCountDisabled(media)) || Boolean.TRUE.equals(likeCountsDisabled(media))) return -1;
            Object info = textPostInfo(media);
            Integer count = info == null ? null : storedForwardCount(info);
            return count == null || count < 0 ? -1L : count.longValue();
        } catch (ClassCastException notMedia) {
            return -1;
        }
    }

    private static Boolean shareCountDisabled(Object media) {
        return null;
    }

    /** text_post_app_info.reshare_count, which is separate from the outer media's reshare_count. */
    private static Integer storedForwardCount(Object info) {
        return null;
    }

    /**
     * Threads' repost button combines repost_count and quote_count on this post's text_post_app_info.
     * A single loaded component contributes the whole visible total; no components is unknown, not zero.
     */
    public static long repostCount(Object media) {
        if (media == null) return -1;
        try {
            if (Boolean.TRUE.equals(likeCountsDisabled(media)) || Boolean.TRUE.equals(shareCountDisabled(media))) return -1;
            Object info = textPostInfo(media);
            if (info == null) return -1;
            Integer reposts = storedRepostCount(info), quotes = storedQuoteCount(info);
            if (reposts == null && quotes == null) return -1;
            if ((reposts != null && reposts < 0) || (quotes != null && quotes < 0)) return -1;
            return (reposts == null ? 0L : reposts.longValue()) + (quotes == null ? 0L : quotes.longValue());
        } catch (ClassCastException notMedia) {
            return -1;
        }
    }

    private static Integer storedRepostCount(Object info) {
        return null;
    }

    private static Integer storedQuoteCount(Object info) {
        return null;
    }

    /** A Media's {@code taken_at}: when it was posted, in seconds since 1970. */
    public static Long takenAt(Object media) {
        return null;
    }

    /** A User's {@code username}. */
    public static String username(Object user) {
        return null;
    }

    /** A Media's own text, with its mentions and links, as the schema keeps it: read with {@link #textBody}. */
    public static Object postText(Object media) {
        return null;
    }

    /** What a post's text from {@link #postText} says. */
    public static String textBody(Object text) {
        return null;
    }

    /** A Media's {@code caption}: read with {@link #captionText}. */
    public static Object postCaption(Object media) {
        return null;
    }

    /** What a caption from {@link #postCaption} says: its {@code text}. */
    public static String captionText(Object caption) {
        return null;
    }

    /** A video version's {@code url}. */
    public static String versionUrl(Object version) {
        return null;
    }

    /** A video version's {@code width}, in pixels. */
    public static Integer versionWidth(Object version) {
        return null;
    }

    /** A video version's {@code height}, in pixels. */
    public static Integer versionHeight(Object version) {
        return null;
    }

    /** A Media's {@code carousel_media}: the pages of a carousel post, in order, or null for any other post. */
    public static List<?> carouselMedia(Object media) {
        return null;
    }

    /**
     * The URL of this reply's native GIPHY animation, without requesting it. Threads builds its
     * GifUrl from images.fixed_height.url and .webp, not from image_versions2 or the MP4 field.
     * Prefer the provider's rendition to the first-party CDN proxy, whose link may expire.
     */
    public static String replyGifUrl(Object media) {
        if (media == null) return null;
        try {
            Object info = giphyInfo(media);
            if (info == null) return null;
            for (int source = 0; source < 2; source++) {
                Object images = source == 0 ? giphyImages(info) : proxiedGiphyImages(info);
                if (images == null) continue;
                Object rendition = giphyFixedHeight(images);
                if (rendition == null) continue;
                String url = giphyUrl(rendition);
                if (url != null && MediaUrlPolicy.isGifLink(url)) return url;
                String webp = giphyWebp(rendition);
                if (webp != null && MediaUrlPolicy.isGifLink(webp)) return webp;
            }
        } catch (ClassCastException notMedia) {
            return null;
        }
        return null;
    }

    private static Object giphyInfo(Object media) {
        return null;
    }

    private static Object giphyImages(Object info) {
        return null;
    }

    private static Object proxiedGiphyImages(Object info) {
        return null;
    }

    private static Object giphyFixedHeight(Object images) {
        return null;
    }

    private static String giphyUrl(Object rendition) {
        return null;
    }

    private static String giphyWebp(Object rendition) {
        return null;
    }

    /** A Media's {@code image_versions2}: the sizes Threads lists for its picture. */
    public static Object imageVersions(Object media) {
        return null;
    }

    /** The {@code candidates} of a picture's sizes, one per size. */
    public static List<?> imageCandidates(Object imageVersions) {
        return null;
    }

    /** A candidate's address. */
    public static String candidateUrl(Object candidate) {
        return null;
    }

    /** A candidate's width in pixels, or 0 as built. */
    public static int candidateWidth(Object candidate) {
        return 0;
    }

    /** A candidate's height in pixels, or 0 as built. */
    public static int candidateHeight(Object candidate) {
        return 0;
    }

    /** A Media's {@code text_post_app_info}: what a Threads post carries besides its own media. */
    public static Object textPostInfo(Object media) {
        return null;
    }

    /** That info's {@code linked_inline_media}: the Instagram post the Threads post plays in its body. */
    public static Object linkedInlineMedia(Object info) {
        return null;
    }

    /** That info's {@code share_info}: the post this one attaches, reposts or quotes. */
    public static Object shareInfo(Object info) {
        return null;
    }

    /** A share info's {@code quoted_attachment_post}: the post whose media this one shows as its own. */
    public static Object quotedAttachmentPost(Object share) {
        return null;
    }

    /** A share info's {@code reposted_post}: the post this one reposts. */
    public static Object repostedPost(Object share) {
        return null;
    }

    /** A share info's {@code quoted_post}: the post this one quotes. */
    public static Object quotedPost(Object share) {
        return null;
    }
}
