package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class ChatMediaRowsTest {
    private static ChatSearchIndex.Match mediaMatch(String id, int w, int h) {
        ChatSearchIndex.Message photo = new ChatSearchIndex.Message(id, "me", "Sam", 1, "trip", null,
                "room", "Room", "image", "", w, h, false);
        return new ChatSearchIndex.Match(photo, 0, Collections.emptyList());
    }

    @Test public void picturesKeepTheirHeightsAndFillTheShorterColumn() {
        int[] heights = {100, 202, 120, 193, 162};
        int[] original = heights.clone();
        int[] tops = new int[5];
        boolean[] first = new boolean[5];
        int gap = ChatMediaRows.ROW_GAP_DP;
        int height = ChatMediaRows.arrange(heights, tops, first, 5, gap);
        org.junit.Assert.assertArrayEquals(original, heights);
        int[] bottoms = {0, 0};
        for (int i = 0; i < heights.length; i++) {
            int column = first[i] ? 0 : 1;
            assertEquals(bottoms[column], tops[i]);
            bottoms[column] += heights[i] + gap;
        }
        assertEquals(height, Math.max(bottoms[0], bottoms[1]));
        int[] tail = {90, 240};
        assertEquals(240 + gap, ChatMediaRows.arrange(tail, tops, first, 2, gap));
        assertEquals(90 + gap, ChatMediaRows.arrange(tail, tops, first, 1, gap));
    }

    @Test public void tallScreenshotsShowWholeUpToTheCapThenTheirTop() {
        // A 20:9 phone screenshot fits whole, as in Reddit Search; nothing is cut to level the columns.
        assertEquals(Math.round(160 * 2400f / 1080), ChatMediaRows.height(160, 1080, 2400));
        assertFalse(ChatMediaRows.isTall(1080, 2400));
        // A long scrolling screenshot is capped and keeps its top.
        assertEquals(Math.round(160 * ChatMediaRows.TALL_RATIO), ChatMediaRows.height(160, 1080, 6000));
        assertTrue(ChatMediaRows.isTall(1080, 6000));
    }

    @Test public void labelChoicesShowSenderAboveAndMessageBelow() {
        assertFalse(ChatMediaRows.sender(ChatMediaRows.LABEL_NONE));
        assertFalse(ChatMediaRows.message(ChatMediaRows.LABEL_NONE));
        assertTrue(ChatMediaRows.message(ChatMediaRows.LABEL_MESSAGE));
        assertFalse(ChatMediaRows.sender(ChatMediaRows.LABEL_MESSAGE));
        assertTrue(ChatMediaRows.sender(ChatMediaRows.LABEL_SENDER));
        assertFalse(ChatMediaRows.message(ChatMediaRows.LABEL_SENDER));
        assertTrue(ChatMediaRows.sender(ChatMediaRows.LABEL_BOTH));
        assertTrue(ChatMediaRows.message(ChatMediaRows.LABEL_BOTH));
    }

    @Test public void ultraWideImagesSpanFullWidthAndExtremeStripsFitInside() {
        assertFalse(ChatMediaRows.isWide(1920, 1080));
        assertFalse(ChatMediaRows.isWide(1000, 500));
        assertTrue(ChatMediaRows.isWide(1200, 400));
        assertTrue(ChatMediaRows.isWide(1600, 200));

        // 3:1 and 4:1 banners keep natural proportion across full width and fill edge-to-edge.
        int h3 = ChatMediaRows.wideHeight(328, 72, 1200, 400);
        assertEquals(109, h3);
        assertFalse(ChatMediaRows.fitInside(328, h3, 1200, 400));

        int h4 = ChatMediaRows.wideHeight(328, 72, 1600, 400);
        assertEquals(82, h4);
        assertFalse(ChatMediaRows.fitInside(328, h4, 1600, 400));

        // Very thin 8:1 strip clamps to tappable minimum height and uses FIT_CENTER so edges are not cropped.
        int h8 = ChatMediaRows.wideHeight(328, 72, 1600, 200);
        assertEquals(72, h8);
        assertTrue(ChatMediaRows.fitInside(328, h8, 1600, 200));

        // Tall portrait screenshot is never fitted inside with side bars.
        assertFalse(ChatMediaRows.fitInside(158, 379, 1080, 3200));

        // Wide image flushes the preceding 2-column block and occupies its own full-width row.
        List<ChatSearchIndex.Match> mixed = Arrays.asList(
                mediaMatch("a", 800, 800),
                mediaMatch("b", 800, 1000),
                mediaMatch("banner", 1600, 300),
                mediaMatch("c", 640, 480));
        List<ChatMediaRows.Row<ChatSearchIndex.Match>> rows = ChatMediaRows.masonry(mixed);
        assertEquals(3, rows.size());
        assertFalse(rows.get(0).wide);
        assertEquals(2, rows.get(0).cells.size());
        assertTrue(rows.get(1).wide);
        assertEquals(1, rows.get(1).cells.size());
        assertFalse(rows.get(2).wide);
        assertEquals(1, rows.get(2).cells.size());
    }

    @Test public void preferDecodedCatchesExifRotationWithoutChangingMatchingTileBounds() {
        // Missing metadata -> prefer decoded.
        assertTrue(ChatMediaRows.preferDecoded(0, 0, 640, 480));
        // Matching aspect ratio -> keep metadata.
        assertFalse(ChatMediaRows.preferDecoded(1920, 1080, 640, 360));
        // EXIF 90-degree rotation (landscape metadata vs portrait decoded bitmap) -> prefer decoded.
        assertTrue(ChatMediaRows.preferDecoded(4032, 3024, 480, 640));
        assertFalse(ChatMediaRows.preferDecoded(1000, 1000, 0, 0));

        assertFalse(ChatMediaRows.fitInside(474, 843, 90, 160));
    }

    @Test public void mediaPreferencesKeepOriginalDefaultsAndMessagesExcludeMetadata() {
        assertEquals(220, ChatMediaRows.previewDp(0, false));
        assertEquals(360, ChatMediaRows.previewDp(0, true));
        assertEquals(220, ChatMediaRows.previewDp(-1, false));
        assertEquals(144, ChatMediaRows.previewDp(1, false));
        assertEquals(480, ChatMediaRows.previewDp(2, true));
        assertEquals("Real message", ChatMediaRows.message("Real message\nIMG_123.JPG"));
        assertEquals("", ChatMediaRows.message("image\nmxc://host/id\nclip.GIF"));
    }

    @Test public void neverRenderPlaceholdersInsteadOfNames() {
        assertEquals("", ChatMediaRows.caption("Images", ""));
        assertEquals("", ChatMediaRows.caption("image\nmxc://server/id", ""));
        assertEquals("Beach", ChatMediaRows.caption("Beach\nGIF", ""));
        assertEquals("beach.png", ChatMediaRows.caption(ChatMediaRows.withFilename("image", "beach.png"), ""));
        assertEquals("Beach", ChatMediaRows.overlay("Image", "Beach"));
    }

    @Test public void stableTwoColumnRowsAndPartialTail() {
        ChatSearchIndex.Match match = mediaMatch("id", 640, 480);
        List<ChatMediaRows.Row<ChatSearchIndex.Match>> rows = ChatMediaRows.masonry(Collections.nCopies(7, match));
        assertEquals(1, rows.size());
        assertEquals(7, rows.get(0).cells.size());
        rows = ChatMediaRows.masonry(Collections.nCopies(15, match));
        assertEquals(2, rows.size());
        // Blocks end where columns are level and never strand a lone picture.
        assertEquals(0, rows.get(0).cells.size() % 2);
        assertTrue(rows.get(1).cells.size() > 1);
        assertTrue(ChatMediaRows.masonry(Collections.emptyList()).isEmpty());
        assertEquals("trip\nfile.jpg", ChatMediaRows.overlay("trip", "old caption\nfile.jpg"));
        assertEquals("new caption", ChatMediaRows.overlay("new caption", "old caption"));
        assertEquals("photo.png", ChatMediaRows.overlay("photo.png", "photo.png"));
        assertEquals(90, ChatMediaRows.height(160, 1920, 1080));
        assertEquals(240, ChatMediaRows.height(160, 2, 3));
        assertEquals("file.jpg", ChatMediaRows.caption("caption\nfile.jpg", "sender"));
        assertEquals(492, ChatMediaRows.size(1000, ChatMediaRows.GUTTER_DP));
        assertEquals(1, ChatMediaRows.size(0, ChatMediaRows.GUTTER_DP));
    }

    @Test public void mediaIdentityDefaultsToConversationAndSupportsSenderOverride() {
        ChatPeople.Member dmRoom = new ChatPeople.Member("!dm:r", "alex", "https://img/alex.png", 0, true, false);
        ChatPeople.Member goneDm = ChatPeople.Member.person("!gone:r", "old_user", "", true);
        ChatPeople.Member groupRoom = new ChatPeople.Member("!grp:r", "Weekend Crew", "https://img/group.png", 0, true, true);

        ChatSearchIndex.Message selfDm = new ChatSearchIndex.Message("$1", "@me:r", "kryptobolt", 10L, "pic",
                "https://img/me.png", "!dm:r", "alex", "image", "mxc://1", 400, 300, false);
        ChatSearchIndex.Message peerDm = new ChatSearchIndex.Message("$2", "@alex:r", "alex", 11L, "pic",
                "https://img/alex.png", "!dm:r", "alex", "image", "mxc://2", 400, 300, false);
        ChatSearchIndex.Message selfGroup = new ChatSearchIndex.Message("$3", "@me:r", "kryptobolt", 12L, "pic",
                "https://img/me.png", "!grp:r", "Weekend Crew", "image", "mxc://3", 400, 300, false);
        ChatSearchIndex.Message peerGroup = new ChatSearchIndex.Message("$4", "@sam:r", "sam", 13L, "pic",
                "https://img/sam.png", "!grp:r", "Weekend Crew", "image", "mxc://4", 400, 300, false);

        // Chat mode (default): outgoing 1:1 DM shows partner, not self.
        ChatMediaRows.Identity outDmChat = ChatMediaRows.resolveIdentity(
                selfDm, dmRoom, "@me:r", ChatMediaRows.IDENTITY_CHAT, "kryptobolt", "https://img/me.png");
        assertEquals("alex", outDmChat.name);
        assertEquals("https://img/alex.png", outDmChat.avatar);
        assertFalse(outDmChat.group);
        assertFalse(outDmChat.gone);

        // Chat mode: deleted partner preserves gone flag.
        ChatMediaRows.Identity goneId = ChatMediaRows.resolveIdentity(
                selfDm, goneDm, "@me:r", ChatMediaRows.IDENTITY_CHAT, "kryptobolt", "https://img/me.png");
        assertEquals("old_user", goneId.name);
        assertEquals("", goneId.avatar);
        assertTrue(goneId.gone);

        // Chat mode: group media shows group name and group avatar regardless of sender.
        ChatMediaRows.Identity outGrpChat = ChatMediaRows.resolveIdentity(
                selfGroup, groupRoom, "@me:r", ChatMediaRows.IDENTITY_CHAT, "kryptobolt", "https://img/me.png");
        assertEquals("Weekend Crew", outGrpChat.name);
        assertEquals("https://img/group.png", outGrpChat.avatar);
        assertTrue(outGrpChat.group);

        ChatMediaRows.Identity inGrpChat = ChatMediaRows.resolveIdentity(
                peerGroup, groupRoom, "@me:r", ChatMediaRows.IDENTITY_CHAT, "sam", "https://img/sam.png");
        assertEquals("Weekend Crew", inGrpChat.name);
        assertEquals("https://img/group.png", inGrpChat.avatar);
        assertTrue(inGrpChat.group);

        // Sender mode: always shows actual sender and non-group user avatar.
        ChatMediaRows.Identity outDmSender = ChatMediaRows.resolveIdentity(
                selfDm, dmRoom, "@me:r", ChatMediaRows.IDENTITY_SENDER, "kryptobolt", "https://img/me.png");
        assertEquals("kryptobolt", outDmSender.name);
        assertEquals("https://img/me.png", outDmSender.avatar);
        assertFalse(outDmSender.group);

        ChatMediaRows.Identity inGrpSender = ChatMediaRows.resolveIdentity(
                peerGroup, groupRoom, "@me:r", ChatMediaRows.IDENTITY_SENDER, "sam", "https://img/sam.png");
        assertEquals("sam", inGrpSender.name);
        assertEquals("https://img/sam.png", inGrpSender.avatar);
        assertFalse(inGrpSender.group);

        // Incoming 1:1 DM in chat mode uses partner metadata cleanly.
        ChatMediaRows.Identity inDmChat = ChatMediaRows.resolveIdentity(
                peerDm, dmRoom, "@me:r", ChatMediaRows.IDENTITY_CHAT, "alex", "https://img/alex.png");
        assertEquals("alex", inDmChat.name);
        assertEquals("https://img/alex.png", inDmChat.avatar);
        assertFalse(inDmChat.group);

        // Only what the name leaves open gets a second line.
        assertTrue(outDmChat.sent);
        assertEquals("", outDmChat.sender);
        assertFalse(inDmChat.sent);
        assertEquals("", inDmChat.sender);
        assertTrue(outGrpChat.sent);
        assertEquals("", outGrpChat.sender);
        assertFalse(inGrpChat.sent);
        assertEquals("sam", inGrpChat.sender);
        assertFalse(outDmSender.sent);
        assertEquals("", inGrpSender.sender);
        // A chat missing from the list still names the sender when the chat's name is not theirs.
        assertEquals("sam", ChatMediaRows.resolveIdentity(
                peerGroup, null, "@me:r", ChatMediaRows.IDENTITY_CHAT, "sam", "").sender);
        assertEquals("", ChatMediaRows.resolveIdentity(
                peerDm, null, "@me:r", ChatMediaRows.IDENTITY_CHAT, "alex", "").sender);
    }

    @Test public void labelsGoWhereChosen() {
        assertFalse(ChatMediaRows.nameAbove(ChatMediaRows.PLACE_BELOW));
        assertFalse(ChatMediaRows.messageAbove(ChatMediaRows.PLACE_BELOW));
        assertTrue(ChatMediaRows.nameAbove(ChatMediaRows.PLACE_SPLIT));
        assertFalse(ChatMediaRows.messageAbove(ChatMediaRows.PLACE_SPLIT));
        assertTrue(ChatMediaRows.nameAbove(ChatMediaRows.PLACE_ABOVE));
        assertTrue(ChatMediaRows.messageAbove(ChatMediaRows.PLACE_ABOVE));
    }
}
