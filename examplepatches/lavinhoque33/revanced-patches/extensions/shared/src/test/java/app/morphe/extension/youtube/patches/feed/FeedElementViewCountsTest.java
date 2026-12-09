/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08
 */

package app.morphe.extension.youtube.patches.feed;

import static app.morphe.extension.youtube.patches.feed.FeedElementViewCounts.get;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.concat;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeMessage;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.annotation.Nullable;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.IOException;

import app.morphe.extension.youtube.patches.utils.ProtoNode;

/**
 * The view count of the cards of YouTube 21.45 is a text of its own, "171K", with the play icon as a component next to
 * it, so only the element of the video tells it from other numbers. The element has its metadata as
 * 514549827 / row 1 / part 1 / text 2 / content 1, and the icon of the part as 6 / name 1.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class FeedElementViewCountsTest {
    private static final String PLAY_ICON = "yt_outline_experimental_play_black_24";
    private static final String LIKE_ICON = "yt_outline_experimental_thumb_up_black_24";
    private static final int CONTENT_METADATA = 514549827;

    @Test
    public void aCountNeverMigratesBetweenVideosWhoseNumbersCollide() throws IOException {
        register("ZSn3Tvc7jQU", row(part("@Q36BN", null, null)),
                row(part("171K", "171 thousand views", PLAY_ICON), part("12y ago", "12 years ago", null)));
        // The same text on another card that is not a view count, such as a count with another icon or none.
        register("Vpg9yizPP_g", row(part("171K", "171 thousand subscribers", null)));
        register("kXnQ4mGpR7a", row(part("171K", "171 thousand likes", LIKE_ICON)));

        assertEquals("171K", get("ZSn3Tvc7jQU"));
        assertNull(get("Vpg9yizPP_g"));
        assertNull(get("kXnQ4mGpR7a"));

        // An unrelated duplicate that comes later does not remove the count of the video.
        register("sAmEcOuNt_1", row(part("171K", "171 thousand subscribers", null)));
        assertEquals("171K", get("ZSn3Tvc7jQU"));

        // Another video with the same number has its own count, and a change of it stays with its video.
        register("oRdxUFDoQe0", row(part("171K", "171 thousand views", PLAY_ICON)));
        assertEquals("171K", get("oRdxUFDoQe0"));
        register("oRdxUFDoQe0", row(part("172K", "172 thousand views", PLAY_ICON)));
        assertEquals("172K", get("oRdxUFDoQe0"));
        assertEquals("171K", get("ZSn3Tvc7jQU"));
        assertNull(get("Vpg9yizPP_g"));
    }

    @Test
    public void liveMixAndOtherCardsWithoutAPlayIconPartHaveNoCountAndDoNotChangeOthers() throws IOException {
        register("p-N1-pRNWjk", row(part("@AG_Sep_T05", null, null)), row(part("940", "940 watching", null)));
        register("mixFirst001", row(part("Christina Aguilera, The Weeknd, Ranbir Kapoor, and more", null, null)));
        register("coursePl01", row(part("26", "26 episodes", "yt_outline_experimental_playlist_black_24")));

        assertNull(get("p-N1-pRNWjk"));
        assertNull(get("mixFirst001"));
        assertNull(get("coursePl01"));

        // A mix shows the thumbnail of its first video, which is also a video with its own card.
        register("firstOfMix1", row(part("5.2M", "5.2 million views", PLAY_ICON)));
        register("firstOfMix1", row(part("Replay Mix", null, null)));
        assertEquals("5.2M", get("firstOfMix1"));
    }

    @Test
    public void onlyTheMetadataOfTheCardAndOnlyOneCountPerVideoAreKept() throws IOException {
        // Two counts with different texts in one element: it is not known which one is the video's.
        register("twoCounts001", row(part("1.1M", null, PLAY_ICON)), row(part("2.2M", null, PLAY_ICON)));
        assertNull(get("twoCounts001"));
        register("sameCount001", row(part("5K", null, PLAY_ICON)), row(part("5K", null, PLAY_ICON)));
        assertEquals("5K", get("sameCount001"));

        // The same part in another field of the element is not the metadata of the card.
        byte[] elsewhere = encodeMessage(7, encodeMessage(CONTENT_METADATA + 1,
                row(part("77K", "77 thousand views", PLAY_ICON))));
        FeedElementViewCounts.register("elsewhere001", ProtoNode.textNodes(ProtoNode.parse(
                concat(thumbnail("elsewhere001"), elsewhere))));
        assertNull(get("elsewhere001"));

        // Direction marks around the text are not part of the count.
        register("marked00001", row(part("\u200e88K\u200e", "88 thousand views", PLAY_ICON)));
        assertEquals("88K", get("marked00001"));
    }

    private static void register(String videoId, byte[]... rows) throws IOException {
        byte[] metadata = encodeMessage(CONTENT_METADATA, concat(rows));
        byte[] element = concat(thumbnail(videoId), encodeMessage(3, encodeMessage(1, metadata)));
        FeedElementViewCounts.register(videoId, ProtoNode.textNodes(ProtoNode.parse(element)));
    }

    /** The identity of the element: the url of its thumbnail, which has the video id. */
    private static byte[] thumbnail(String videoId) throws IOException {
        return encodeMessage(1, encodeString(1, "https://i.ytimg.com/vi/" + videoId + "/hq720.jpg"));
    }

    private static byte[] row(byte[]... parts) throws IOException {
        return encodeMessage(1, concat(parts));
    }

    private static byte[] part(String text, @Nullable String label, @Nullable String icon) throws IOException {
        byte[] labelField = label == null ? new byte[0] : encodeString(3, label);
        // The icon has more fields than its name.
        byte[] iconField = icon == null ? new byte[0] : encodeMessage(6, ProtoNode.encode(output -> {
            output.writeString(1, icon);
            output.writeInt32(2, 24);
        }));
        return encodeMessage(1, concat(encodeMessage(2, encodeString(1, text)), labelField, iconField));
    }
}
