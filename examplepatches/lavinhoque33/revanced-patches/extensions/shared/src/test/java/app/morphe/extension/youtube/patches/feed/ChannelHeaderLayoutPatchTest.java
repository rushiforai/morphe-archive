/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-19.
 */

package app.morphe.extension.youtube.patches.feed;

import app.morphe.extension.youtube.patches.utils.ProtoNode;

import androidx.annotation.Nullable;

import org.junit.Test;

import java.io.IOException;
import java.util.List;

import static app.morphe.extension.youtube.patches.utils.ProtoNode.concat;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeMessage;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeString;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.field;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.message;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class ChannelHeaderLayoutPatchTest {
    private static final String CHANNEL_NAME = "قناة المثال";
    private static final String HANDLE = "@قناة_المثال";
    private static final String LOCALIZED_COUNTS = "١٫٢ ألف مشترك، ٣ فيديوهات";
    private static final String ARABIC_COMPACT_COUNTS = "١٫٢ ألف٣";
    private static final int ARABIC_SUBSCRIBERS_LENGTH = 7;
    private static final String ENGLISH_COUNTS = "86.7K subscribers and 1.8K videos";
    private static final ChannelCountLabels.Patterns ARABIC_LABELS = patterns("المشتركون: %1$s", "%1$d فيديو");
    private static final ChannelCountLabels.Patterns ENGLISH_LABELS = patterns("%1$s subscribers", "%1$d videos");
    private static final ChannelCountLabels.Patterns NO_LABELS = patterns(null, null);
    private static final String PAGE_HEADER = "page_header.eml-js-fe|example";
    private static final int[] HEADER_PATH = {1, 168777401, 5, 413471385, 1, 508686415};

    @Test
    public void showsCompactCountsWithLocalizedLabelsWithoutReplacingChannelDataOrCommands() throws IOException {
        byte[] original = channelHeader(PAGE_HEADER, LOCALIZED_COUNTS);
        byte[] restored = ChannelHeaderLayoutPatch.rewrite(original, true, ARABIC_LABELS);
        List<ProtoNode> originalHeader = message(ProtoNode.parse(original), HEADER_PATH);
        List<ProtoNode> restoredHeader = message(ProtoNode.parse(restored), HEADER_PATH);
        List<ProtoNode> metadata = message(restoredHeader, 4, 514549827);
        List<List<ProtoNode>> rows = metadata.stream()
                .filter(node -> node.getFieldNumber() == 1)
                .map(node -> node.children)
                .toList();

        assertEquals(2, rows.size());
        assertEquals(HANDLE, field(message(rows.get(0), 1, 2), 1).getText());
        assertEquals(1, rows.get(0).stream().filter(node -> node.getFieldNumber() == 1).count());
        assertArrayEquals(field(message(originalHeader, 4, 514549827, 1), 5).getPayload(),
                field(rows.get(0), 5).getPayload());

        List<ProtoNode> counts = message(rows.get(1), 1);
        assertEquals("المشتركون: ١٫٢ ألف • ٣ فيديو", field(message(counts, 2), 1).getText());
        assertEquals(LOCALIZED_COUNTS, field(counts, 3).getText());
        assertNull(field(counts, 6));
        assertNull(field(message(counts, 2), 8));

        List<ProtoNode> title = message(restoredHeader, 2, 509603841);
        assertEquals(CHANNEL_NAME, field(message(title, 1), 1).getText());
        assertNull(field(title, 3));
        assertArrayEquals(field(originalHeader, 5).getPayload(), field(restoredHeader, 5).getPayload());
        assertArrayEquals(field(originalHeader, 6).getPayload(), field(restoredHeader, 6).getPayload());
        assertSame(restored, ChannelHeaderLayoutPatch.rewrite(restored, true, ARABIC_LABELS));
    }

    @Test
    public void joinsEnglishCompactCountsWithABullet() throws IOException {
        byte[] original = channelHeader(PAGE_HEADER, ENGLISH_COUNTS, "86.7K1.8K", 5);
        byte[] restored = ChannelHeaderLayoutPatch.rewrite(original, true, ENGLISH_LABELS);

        assertEquals("86.7K subscribers • 1.8K videos", countLine(restored));
    }

    @Test
    public void usesTheCompleteCountLabelWhenCountsCannotBeSplitOrLabelled() throws IOException {
        byte[] noRun = channelHeader(PAGE_HEADER, ENGLISH_COUNTS, "86.7K1.8K", 0);
        assertEquals(ENGLISH_COUNTS, countLine(ChannelHeaderLayoutPatch.rewrite(noRun, true, ENGLISH_LABELS)));

        byte[] unlabelled = channelHeader(PAGE_HEADER, ENGLISH_COUNTS, "86.7K1.8K", 5);
        assertEquals(ENGLISH_COUNTS, countLine(ChannelHeaderLayoutPatch.rewrite(unlabelled, true, NO_LABELS)));
    }

    @Test
    public void keepsStockWhenOffOrWhenNoLocalizedCountLabelIsAvailable() throws IOException {
        byte[] compact = channelHeader(PAGE_HEADER, LOCALIZED_COUNTS);
        assertSame(compact, ChannelHeaderLayoutPatch.rewrite(compact, false, ARABIC_LABELS));

        byte[] unlabelled = channelHeader(PAGE_HEADER, "");
        assertSame(unlabelled, ChannelHeaderLayoutPatch.rewrite(unlabelled, true, ARABIC_LABELS));
    }

    @Test
    public void leavesOtherTemplatesIncludingYouHeaderAlone() throws IOException {
        byte[] youHeader = channelHeader("page_header_slim.eml-fe|example", LOCALIZED_COUNTS);
        assertSame(youHeader, ChannelHeaderLayoutPatch.rewrite(youHeader, true, ARABIC_LABELS));
    }

    @Test
    public void preservesStockHeaderWhenCountHasAnInlineTapAction() throws IOException {
        byte[] commandRun = encodeMessage(5, concat(uint(1, 0), uint(2, 7),
                encodeMessage(3, encodeString(1, "https://www.youtube.com/@example/videos"))));
        byte[] compact = channelHeader(PAGE_HEADER, LOCALIZED_COUNTS, commandRun);
        assertSame(compact, ChannelHeaderLayoutPatch.rewrite(compact, true, ARABIC_LABELS));
    }

    private static String countLine(byte[] rewritten) {
        List<ProtoNode> header = message(ProtoNode.parse(rewritten), HEADER_PATH);
        List<ProtoNode> secondRow = message(header, 4, 514549827).stream()
                .filter(node -> node.getFieldNumber() == 1)
                .toList().get(1).children;
        return field(message(message(secondRow, 1), 2), 1).getText();
    }

    private static ChannelCountLabels.Patterns patterns(@Nullable String subscribers, @Nullable String videos) {
        return new ChannelCountLabels.Patterns() {
            @Nullable
            @Override
            public String subscribers() {
                return subscribers;
            }

            @Nullable
            @Override
            public String videos(int quantity) {
                return videos;
            }
        };
    }

    private static byte[] channelHeader(String template, String label, byte[]... additionalCountTextFields)
            throws IOException {
        return channelHeader(template, label, ARABIC_COMPACT_COUNTS, ARABIC_SUBSCRIBERS_LENGTH,
                additionalCountTextFields);
    }

    /**
     * The nested fields and row-level copy command match the 21.49.128 compact channel header: the count text
     * holds both counts, split by an inline image that starts at {@code splitIndex} (none for 0).
     */
    private static byte[] channelHeader(String template, String label, String countsText, int splitIndex,
                                        byte[]... additionalCountTextFields) throws IOException {
        byte[] handlePart = encodeMessage(1, encodeMessage(2, encodeString(1, HANDLE)));
        byte[] countContent = concat(encodeString(1, countsText),
                splitIndex == 0 ? new byte[0] : encodeMessage(8, uint(1, splitIndex)),
                concat(additionalCountTextFields));
        byte[] countPart = encodeMessage(1, concat(encodeMessage(2, countContent), encodeString(3, label),
                encodeMessage(6, uint(3, 12))));
        byte[] copyCommand = encodeMessage(5, encodeMessage(278463287, encodeString(1, HANDLE)));
        byte[] row = encodeMessage(1, concat(handlePart, countPart, copyCommand, uint(7, 2)));
        byte[] metadata = encodeMessage(4, encodeMessage(514549827, row));
        byte[] titleModel = concat(encodeMessage(1, encodeString(1, CHANNEL_NAME)), uint(2, 2),
                encodeMessage(3, uint(1, 2)));
        byte[] title = encodeMessage(2, encodeMessage(509603841, titleModel));
        byte[] actions = concat(encodeMessage(5, encodeString(1610, "Owner actions")),
                encodeMessage(6, encodeString(524902670, "Channel links")));
        byte[] model = encodeMessage(5, encodeMessage(413471385,
                encodeMessage(1, encodeMessage(508686415, concat(title, metadata, actions)))));
        byte[] uri = encodeMessage(3, encodeMessage(172035250, encodeString(1, template)));
        return encodeMessage(1, encodeMessage(168777401, concat(uri, model)));
    }

    private static byte[] uint(int field, int value) throws IOException {
        return ProtoNode.encode(out -> out.writeUInt32(field, value));
    }
}
